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

data class GamesUiState(
    val games: List<Game> = emptyList(),
    val genres: List<String> = gameGenres,
    val selectedGenre: String = "Усі",
    val defaultPlatform: String = PlatformOption.ALL,
    val isLoading: Boolean = true,
    val selectedGame: Game? = null,
    val isDetailsLoading: Boolean = false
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
            _uiState.update { it.copy(isLoading = true) }
            try {
                val response = api.getGames(
                    platform = platform,
                    category = genreToApiCategory(genre),
                    sortBy = "popularity"
                )
                _uiState.update {
                    it.copy(
                        games = response.map { dto -> dto.toGame() },
                        isLoading = false
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        games = emptyList(),
                        isLoading = false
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

    fun onPlatformSelected(platform: String) {
        viewModelScope.launch {
            settingsRepository.saveDefaultPlatform(platform)
        }
    }

    fun loadGameDetails(id: Int) {
        detailsJob?.cancel()
        detailsJob = viewModelScope.launch {
            _uiState.update { it.copy(isDetailsLoading = true, selectedGame = null) }
            try {
                val details = api.getGameDetails(id).toGame()
                _uiState.update {
                    it.copy(
                        selectedGame = details,
                        isDetailsLoading = false
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val fallbackFromList = _uiState.value.games.find { it.id == id }
                _uiState.update {
                    it.copy(
                        selectedGame = fallbackFromList,
                        isDetailsLoading = false
                    )
                }
            }
        }
    }
}