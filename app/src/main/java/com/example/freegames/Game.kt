package com.example.freegames

data class SystemRequirements(
    val os: String,
    val processor: String,
    val memory: String,
    val graphics: String,
    val storage: String
)

data class Game(
    val id: Int,
    val title: String,
    val thumbnail: String,
    val shortDescription: String,
    val description: String,
    val genre: String,
    val platform: String,
    val publisher: String,
    val developer: String,
    val releaseDate: String,
    val gameUrl: String,
    val minimumSystemRequirements: SystemRequirements?
)

val gameGenres = listOf("Усі", "Shooter", "Action RPG", "MMORPG", "MOBA", "Strategy")

fun genreToApiCategory(genre: String): String? = when (genre) {
    "Shooter" -> "shooter"
    "Action RPG" -> "action-rpg"
    "MMORPG" -> "mmorpg"
    "MOBA" -> "moba"
    "Strategy" -> "strategy"
    else -> null
}