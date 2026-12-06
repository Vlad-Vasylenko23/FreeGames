package com.example.freegames

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SystemRequirementsDto(
    val os: String? = null,
    val processor: String? = null,
    val memory: String? = null,
    val graphics: String? = null,
    val storage: String? = null
)

@Serializable
data class GameListItemDto(
    val id: Int,
    val title: String? = null,
    val thumbnail: String? = null,
    @SerialName("short_description") val shortDescription: String? = null,
    val genre: String? = null,
    val platform: String? = null,
    val publisher: String? = null,
    val developer: String? = null,
    @SerialName("release_date") val releaseDate: String? = null,
    @SerialName("game_url") val gameUrl: String? = null
)

@Serializable
data class GameDetailsDto(
    val id: Int,
    val title: String? = null,
    val thumbnail: String? = null,
    @SerialName("short_description") val shortDescription: String? = null,
    val description: String? = null,
    val genre: String? = null,
    val platform: String? = null,
    val publisher: String? = null,
    val developer: String? = null,
    @SerialName("release_date") val releaseDate: String? = null,
    @SerialName("game_url") val gameUrl: String? = null,
    @SerialName("minimum_system_requirements")
    val minimumSystemRequirements: SystemRequirementsDto? = null
)

private fun String?.orFallback(fallback: String = "Не вказано"): String {
    val trimmed = this?.trim()
    return if (trimmed.isNullOrEmpty() || trimmed == "?") fallback else trimmed
}

private fun String?.normalizeImageUrl(): String {
    val trimmed = this?.trim().orEmpty()
    if (trimmed.isEmpty()) return ""
    return when {
        trimmed.startsWith("https://", ignoreCase = true) -> trimmed
        trimmed.startsWith("http://", ignoreCase = true) ->
            "https://" + trimmed.removePrefix("http://").removePrefix("HTTP://")
        trimmed.startsWith("//") -> "https:$trimmed"
        else -> "https://www.freetogame.com/${trimmed.trimStart('/')}"
    }
}

fun GameListItemDto.toGame(): Game = Game(
    id = id,
    title = title.orFallback("Без назви"),
    thumbnail = thumbnail.normalizeImageUrl(),
    shortDescription = shortDescription.orFallback("Опис відсутній"),
    description = shortDescription.orFallback("Опис відсутній"),
    genre = genre.orFallback("Інше"),
    platform = platform.orFallback(),
    publisher = publisher.orFallback(),
    developer = developer.orFallback(),
    releaseDate = releaseDate.orFallback(),
    gameUrl = gameUrl.orFallback(),
    minimumSystemRequirements = null
)

fun GameDetailsDto.toGame(): Game = Game(
    id = id,
    title = title.orFallback("Без назви"),
    thumbnail = thumbnail.normalizeImageUrl(),
    shortDescription = shortDescription.orFallback("Опис відсутній"),
    description = description.orFallback(shortDescription.orFallback("Опис відсутній")),
    genre = genre.orFallback("Інше"),
    platform = platform.orFallback(),
    publisher = publisher.orFallback(),
    developer = developer.orFallback(),
    releaseDate = releaseDate.orFallback(),
    gameUrl = gameUrl.orFallback(),
    minimumSystemRequirements = minimumSystemRequirements?.let { req ->
        SystemRequirements(
            os = req.os.orFallback(),
            processor = req.processor.orFallback(),
            memory = req.memory.orFallback(),
            graphics = req.graphics.orFallback(),
            storage = req.storage.orFallback()
        )
    }
)