package com.example.freegames

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

interface FreeToGameApi {

    @GET("games")
    suspend fun getGames(
        @Query("platform") platform: String = "all",
        @Query("category") category: String? = null,
        @Query("sort-by") sortBy: String = "popularity"
    ): List<GameListItemDto>

    @GET("game")
    suspend fun getGameDetails(
        @Query("id") id: Int
    ): GameDetailsDto
}

object RetrofitInstance {

    private const val BASE_URL = "https://www.freetogame.com/api/"

    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    val api: FreeToGameApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(FreeToGameApi::class.java)
    }
}