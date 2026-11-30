package com.example.freegames

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GamesUiState(
    val games: List<Game> = sampleGames,
    val genres: List<String> = gameGenres,
    val selectedGenre: String = "Усі",
    val defaultPlatform: String = PlatformOption.ALL
) {
    val filteredGames: List<Game>
        get() = games.filter { game ->
            val matchesPlatform = when (defaultPlatform) {
                PlatformOption.PC -> game.platform.contains("PC", ignoreCase = true)
                PlatformOption.BROWSER -> game.platform.contains("Browser", ignoreCase = true)
                else -> true
            }
            val matchesGenre = selectedGenre == "Усі" || game.genre == selectedGenre
            matchesPlatform && matchesGenre
        }
}

class GamesViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsRepository = SettingsRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(GamesUiState())
    val uiState: StateFlow<GamesUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            settingsRepository.defaultPlatformFlow.collect { savedPlatform ->
                _uiState.update { currentState ->
                    currentState.copy(defaultPlatform = savedPlatform)
                }
            }
        }
    }

    fun onGenreSelected(genre: String) {
        _uiState.update { currentState ->
            currentState.copy(selectedGenre = genre)
        }
    }

    fun onResetFilter() {
        _uiState.update { currentState ->
            currentState.copy(selectedGenre = "Усі")
        }
    }

    fun onPlatformSelected(platform: String) {
        viewModelScope.launch {
            settingsRepository.saveDefaultPlatform(platform)
        }
    }

    fun getGameById(id: Int): Game? {
        return _uiState.value.games.find { it.id == id }
    }
}