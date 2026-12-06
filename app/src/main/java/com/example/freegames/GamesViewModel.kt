package com.example.freegames

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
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
    val errorMessage: String? = null,
    val selectedGame: Game? = null,
    val isDetailsLoading: Boolean = false,
    val detailsErrorMessage: String? = null
)

class GamesViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsRepository = SettingsRepository(application.applicationContext)
    private val api = RetrofitInstance.api

    private val _uiState = MutableStateFlow(GamesUiState())
    val uiState: StateFlow<GamesUiState> = _uiState.asStateFlow()

    private var gamesJob: Job? = null
    private var detailsJob: Job? = null

    init {
        viewModelScope.launch {
            settingsRepository.defaultPlatformFlow.collect { savedPlatform ->
                _uiState.update { it.copy(defaultPlatform = savedPlatform) }
                loadGames(
                    platform = savedPlatform,
                    genre = _uiState.value.selectedGenre
                )
            }
        }
    }

    private fun loadGames(platform: String, genre: String) {
        gamesJob?.cancel()
        gamesJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val response = api.getGames(
                    platform = platform,
                    category = genreToApiCategory(genre),
                    sortBy = "popularity"
                )
                _uiState.update {
                    it.copy(
                        games = response.map { dto -> dto.toGame() }.distinctBy { it.id },
                        isLoading = false,
                        errorMessage = null
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        games = emptyList(),
                        isLoading = false,
                        errorMessage = mapErrorToMessage(e)
                    )
                }
            }
        }
    }

    fun onGenreSelected(genre: String) {
        _uiState.update { it.copy(selectedGenre = genre) }
        loadGames(
            platform = _uiState.value.defaultPlatform,
            genre = genre
        )
    }

    fun onResetFilter() {
        onGenreSelected("Усі")
    }

    fun onRetry() {
        loadGames(
            platform = _uiState.value.defaultPlatform,
            genre = _uiState.value.selectedGenre
        )
    }

    fun onPlatformSelected(platform: String) {
        viewModelScope.launch {
            settingsRepository.saveDefaultPlatform(platform)
        }
    }

    fun loadGameDetails(id: Int) {
        detailsJob?.cancel()
        detailsJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isDetailsLoading = true,
                    selectedGame = null,
                    detailsErrorMessage = null
                )
            }
            try {
                val details = api.getGameDetails(id).toGame()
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