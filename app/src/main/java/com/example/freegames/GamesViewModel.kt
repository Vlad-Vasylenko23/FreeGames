package com.example.freegames

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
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
    val searchQuery: String = "",
    val appliedSearchQuery: String = "",
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val selectedGame: Game? = null,
    val isDetailsLoading: Boolean = false,
    val detailsErrorMessage: String? = null,
    val favoriteIds: Set<Int> = emptySet(),
    val favoriteGames: List<Game> = emptyList(),
    val isFavoritesLoading: Boolean = false,
    val favoritesErrorMessage: String? = null
)

class GamesViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsRepository = SettingsRepository(application.applicationContext)
    private val api = RetrofitInstance.api

    // Обмеження одночасних запитів (ліміт FreeToGame API — 10 запитів/сек)
    private val apiSemaphore = Semaphore(permits = 3)
    private val detailsCache = mutableMapOf<Int, Game>()

    private var cachedCatalogKey: Pair<String, String>? = null
    private var cachedCatalogGames: List<Game> = emptyList()

    private val _uiState = MutableStateFlow(GamesUiState())
    val uiState: StateFlow<GamesUiState> = _uiState.asStateFlow()

    private var gamesJob: Job? = null
    private var detailsJob: Job? = null
    private var prefetchJob: Job? = null
    private var favoritesJob: Job? = null

    init {
        viewModelScope.launch {
            settingsRepository.defaultPlatformFlow.collect { savedPlatform ->
                _uiState.update { it.copy(defaultPlatform = savedPlatform) }
                loadGames(
                    platform = savedPlatform,
                    genre = _uiState.value.selectedGenre,
                    query = _uiState.value.searchQuery,
                    isRefresh = false,
                    debounceMs = 0L
                )
            }
        }

        viewModelScope.launch {
            settingsRepository.favoriteIdsFlow.collect { savedIds ->
                _uiState.update { state ->
                    state.copy(
                        favoriteIds = savedIds,
                        favoriteGames = state.favoriteGames.filter { it.id in savedIds }
                    )
                }
            }
        }
    }

    private fun loadGames(
        platform: String,
        genre: String,
        query: String,
        isRefresh: Boolean,
        debounceMs: Long
    ) {
        gamesJob?.cancel()
        prefetchJob?.cancel()

        gamesJob = viewModelScope.launch {
            if (debounceMs > 0L) {
                delay(debounceMs)
            }

            val trimmedQuery = query.trim()
            val catalogKey = platform to genre
            val hasFreshCache = !isRefresh &&
                    cachedCatalogKey == catalogKey &&
                    cachedCatalogGames.isNotEmpty()

            if (hasFreshCache) {
                val result = filterByQuery(cachedCatalogGames, trimmedQuery)
                _uiState.update {
                    it.copy(
                        games = result,
                        appliedSearchQuery = trimmedQuery,
                        isLoading = false,
                        isRefreshing = false,
                        errorMessage = null
                    )
                }
                return@launch
            }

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

                cachedCatalogKey = catalogKey
                cachedCatalogGames = loadedGames

                val result = filterByQuery(loadedGames, trimmedQuery)

                _uiState.update {
                    it.copy(
                        games = result,
                        appliedSearchQuery = trimmedQuery,
                        isLoading = false,
                        isRefreshing = false,
                        errorMessage = null
                    )
                }

                prefetchTopGameDetails(result.take(6))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        games = if (isRefresh) it.games else emptyList(),
                        appliedSearchQuery = trimmedQuery,
                        isLoading = false,
                        isRefreshing = false,
                        errorMessage = mapErrorToMessage(e)
                    )
                }
            }
        }
    }

    private fun filterByQuery(games: List<Game>, query: String): List<Game> {
        if (query.isBlank()) return games
        return games.filter { game ->
            game.title.contains(query, ignoreCase = true) ||
                    game.shortDescription.contains(query, ignoreCase = true) ||
                    game.publisher.contains(query, ignoreCase = true)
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
                cachedCatalogGames = cachedCatalogGames.map { game -> fetchedById[game.id] ?: game }
                _uiState.update { state ->
                    state.copy(
                        games = state.games.map { game -> fetchedById[game.id] ?: game }
                    )
                }
            }
        }
    }

    fun onToggleFavorite(gameId: Int) {
        viewModelScope.launch {
            settingsRepository.toggleFavorite(gameId)
        }
    }

    fun loadFavoriteGames() {
        favoritesJob?.cancel()
        val ids = _uiState.value.favoriteIds.toList()

        if (ids.isEmpty()) {
            _uiState.update {
                it.copy(
                    favoriteGames = emptyList(),
                    isFavoritesLoading = false,
                    favoritesErrorMessage = null
                )
            }
            return
        }

        favoritesJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isFavoritesLoading = true,
                    favoritesErrorMessage = null
                )
            }

            var firstError: Throwable? = null
            val loaded = supervisorScope {
                ids.map { id ->
                    async {
                        apiSemaphore.withPermit {
                            try {
                                api.getGameDetails(id).toGame().also { detailsCache[it.id] = it }
                            } catch (e: CancellationException) {
                                throw e
                            } catch (e: Exception) {
                                if (firstError == null) firstError = e
                                null
                            }
                        }
                    }
                }.awaitAll().filterNotNull()
            }

            if (loaded.isEmpty() && firstError != null) {
                _uiState.update {
                    it.copy(
                        favoriteGames = emptyList(),
                        isFavoritesLoading = false,
                        favoritesErrorMessage = mapErrorToMessage(firstError!!)
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        favoriteGames = loaded,
                        isFavoritesLoading = false,
                        favoritesErrorMessage = null
                    )
                }
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        val debounce = if (query.isBlank()) 0L else 350L
        loadGames(
            platform = _uiState.value.defaultPlatform,
            genre = _uiState.value.selectedGenre,
            query = query,
            isRefresh = false,
            debounceMs = debounce
        )
    }

    fun onClearSearch() {
        onSearchQueryChanged("")
    }

    fun onGenreSelected(genre: String) {
        _uiState.update { it.copy(selectedGenre = genre) }
        loadGames(
            platform = _uiState.value.defaultPlatform,
            genre = genre,
            query = _uiState.value.searchQuery,
            isRefresh = false,
            debounceMs = 0L
        )
    }

    fun onResetFilter() {
        onGenreSelected("Усі")
    }

    fun onRetry() {
        loadGames(
            platform = _uiState.value.defaultPlatform,
            genre = _uiState.value.selectedGenre,
            query = _uiState.value.searchQuery,
            isRefresh = false,
            debounceMs = 0L
        )
    }

    fun onRefresh() {
        detailsCache.clear()
        cachedCatalogKey = null
        loadGames(
            platform = _uiState.value.defaultPlatform,
            genre = _uiState.value.selectedGenre,
            query = _uiState.value.searchQuery,
            isRefresh = true,
            debounceMs = 0L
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