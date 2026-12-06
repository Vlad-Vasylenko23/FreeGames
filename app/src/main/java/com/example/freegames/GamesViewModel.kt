package com.example.freegames

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException

data class GamesUiState(
    val games: List<Game> = emptyList(),
    val genres: List<String> = gameGenres,
    val selectedGenre: String = "Усі",
    val defaultPlatform: String = PlatformOption.ALL,
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val selectedGame: Game? = null,
    val isDetailsLoading: Boolean = false,
    val detailsErrorMessage: String? = null
)

class GamesViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsRepository = SettingsRepository(application.applicationContext)
    private val api = RetrofitInstance.api

    // Обмеження одночасних запитів (ліміт FreeToGame API — 10 запитів/сек)
    private val apiSemaphore = Semaphore(permits = 3)
    private val detailsCache = mutableMapOf<Int, Game>()

    private val _uiState = MutableStateFlow(GamesUiState())
    val uiState: StateFlow<GamesUiState> = _uiState.asStateFlow()

    private var gamesJob: Job? = null
    private var detailsJob: Job? = null
    private var prefetchJob: Job? = null

    init {
        viewModelScope.launch {
            settingsRepository.defaultPlatformFlow.collect { savedPlatform ->
                _uiState.update { it.copy(defaultPlatform = savedPlatform) }
                loadGames(
                    platform = savedPlatform,
                    genre = _uiState.value.selectedGenre,
                    isRefresh = false
                )
            }
        }
    }

    private fun loadGames(platform: String, genre: String, isRefresh: Boolean) {
        gamesJob?.cancel()
        prefetchJob?.cancel()
        gamesJob = viewModelScope.launch {
            _uiState.update {
                if (isRefresh) {
                    it.copy(isRefreshing = true, errorMessage = null)
                } else {
                    it.copy(isLoading = true, errorMessage = null)
                }
            }
            try {
                val response = api.getGames(
                    platform = platform,
                    category = genreToApiCategory(genre),
                    sortBy = "popularity"
                )
                val loadedGames = response
                    .map { dto -> dto.toGame() }
                    .distinctBy { it.id }
                    .map { game -> detailsCache[game.id] ?: game }

                _uiState.update {
                    it.copy(
                        games = loadedGames,
                        isLoading = false,
                        isRefreshing = false,
                        errorMessage = null
                    )
                }

                // Одночасно довантажуємо деталі (системні вимоги) для перших 6 ігор
                prefetchTopGameDetails(loadedGames.take(6))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        games = if (isRefresh) it.games else emptyList(),
                        isLoading = false,
                        isRefreshing = false,
                        errorMessage = mapErrorToMessage(e)
                    )
                }
            }
        }
    }

    private fun prefetchTopGameDetails(topGames: List<Game>) {
        val idsToFetch = topGames
            .map { it.id }
            .filter { !detailsCache.containsKey(it) }

        if (idsToFetch.isEmpty()) return

        prefetchJob = viewModelScope.launch {
            val fetched = supervisorScope {
                idsToFetch.map { id ->
                    async {
                        apiSemaphore.withPermit {
                            try {
                                api.getGameDetails(id).toGame()
                            } catch (e: CancellationException) {
                                throw e
                            } catch (_: Exception) {
                                null
                            }
                        }
                    }
                }.awaitAll().filterNotNull()
            }

            if (fetched.isNotEmpty()) {
                fetched.forEach { detailsCache[it.id] = it }
                val fetchedById = fetched.associateBy { it.id }
                _uiState.update { state ->
                    state.copy(
                        games = state.games.map { game -> fetchedById[game.id] ?: game }
                    )
                }
            }
        }
    }

    fun onGenreSelected(genre: String) {
        _uiState.update { it.copy(selectedGenre = genre) }
        loadGames(
            platform = _uiState.value.defaultPlatform,
            genre = genre,
            isRefresh = false
        )
    }

    fun onResetFilter() {
        onGenreSelected("Усі")
    }

    fun onRetry() {
        loadGames(
            platform = _uiState.value.defaultPlatform,
            genre = _uiState.value.selectedGenre,
            isRefresh = false
        )
    }

    fun onRefresh() {
        detailsCache.clear()
        loadGames(
            platform = _uiState.value.defaultPlatform,
            genre = _uiState.value.selectedGenre,
            isRefresh = true
        )
    }

    fun onPlatformSelected(platform: String) {
        viewModelScope.launch {
            settingsRepository.saveDefaultPlatform(platform)
        }
    }

    fun loadGameDetails(id: Int) {
        detailsJob?.cancel()

        val cached = detailsCache[id]
        if (cached != null) {
            _uiState.update {
                it.copy(
                    selectedGame = cached,
                    isDetailsLoading = false,
                    detailsErrorMessage = null
                )
            }
            return
        }

        detailsJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isDetailsLoading = true,
                    selectedGame = null,
                    detailsErrorMessage = null
                )
            }
            try {
                val details = apiSemaphore.withPermit {
                    api.getGameDetails(id).toGame()
                }
                detailsCache[id] = details
                _uiState.update {
                    it.copy(
                        selectedGame = details,
                        isDetailsLoading = false,
                        detailsErrorMessage = null
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        selectedGame = null,
                        isDetailsLoading = false,
                        detailsErrorMessage = mapErrorToMessage(e)
                    )
                }
            }
        }
    }

    private fun mapErrorToMessage(error: Throwable): String = when (error) {
        is SocketTimeoutException ->
            "Перевищено час очікування. Перевірте інтернет-з'єднання та спробуйте ще раз."
        is IOException ->
            "Немає підключення до інтернету. Перевірте мережу або вимкніть авіарежим."
        is HttpException -> when (error.code()) {
            in 500..599 -> "Сервер FreeToGame тимчасово недоступний (помилка ${error.code()}). Спробуйте пізніше."
            429 -> "Забагато запитів до сервера. Зачекайте кілька секунд і спробуйте ще раз."
            else -> "Помилка сервера (код ${error.code()}). Не вдалося отримати дані."
        }
        is SerializationException ->
            "Відповідь сервера не відповідає очікуваному формату. Спробуйте пізніше."
        else ->
            "Не вдалося завантажити дані. Спробуйте ще раз."
    }
}