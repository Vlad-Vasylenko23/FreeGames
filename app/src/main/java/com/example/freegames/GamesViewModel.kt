package com.example.freegames

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class GamesUiState(
    val games: List<Game> = sampleGames,
    val genres: List<String> = gameGenres,
    val selectedGenre: String = "Усі"
) {
    val filteredGames: List<Game>
        get() = if (selectedGenre == "Усі") {
            games
        } else {
            games.filter { it.genre == selectedGenre }
        }
}

class GamesViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(GamesUiState())
    val uiState: StateFlow<GamesUiState> = _uiState.asStateFlow()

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

    fun getGameById(id: Int): Game? {
        return _uiState.value.games.find { it.id == id }
    }
}