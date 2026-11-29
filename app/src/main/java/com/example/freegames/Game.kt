package com.example.freegames

import androidx.annotation.DrawableRes

data class Game(
    val id: Int,
    val title: String,
    val thumbnail: String,
    val short_description: String,
    val genre: String,
    val platform: String,
    val publisher: String,
    val release_date: String,
    @DrawableRes val thumbnailRes: Int
)

val gameGenres = listOf("Усі", "Shooter", "Action RPG", "MMORPG", "MOBA", "Strategy")

val sampleGames = listOf(
    Game(
        id = 1,
        title = "Warframe",
        thumbnail = "https://www.freetogame.com/g/3/thumbnail.jpg",
        short_description = "Кооперативний науково-фантастичний екшен від третьої особи з динамічними місіями.",
        genre = "Shooter",
        platform = "PC (Windows)",
        publisher = "Digital Extremes",
        release_date = "2013-03-25",
        thumbnailRes = R.drawable.game_1
    ),
    Game(
        id = 2,
        title = "Genshin Impact",
        thumbnail = "https://www.freetogame.com/g/475/thumbnail.jpg",
        short_description = "Пригодницька екшен-RPG у відкритому фентезійному світі Тейват.",
        genre = "Action RPG",
        platform = "PC (Windows)",
        publisher = "miHoYo",
        release_date = "2020-09-28",
        thumbnailRes = R.drawable.game_2
    ),
    Game(
        id = 3,
        title = "Valorant",
        thumbnail = "https://www.freetogame.com/g/466/thumbnail.jpg",
        short_description = "Тактичний командний шутер 5 на 5 з унікальними здібностями агентів.",
        genre = "Shooter",
        platform = "PC (Windows)",
        publisher = "Riot Games",
        release_date = "2020-06-02",
        thumbnailRes = R.drawable.game_3
    ),
    Game(
        id = 4,
        title = "Lost Ark",
        thumbnail = "https://www.freetogame.com/g/517/thumbnail.jpg",
        short_description = "Масова багатокористувацька рольова гра з динамічною бойовою системою та рейдами.",
        genre = "MMORPG",
        platform = "PC (Windows)",
        publisher = "Amazon Games",
        release_date = "2022-02-11",
        thumbnailRes = R.drawable.game_4
    ),
    Game(
        id = 5,
        title = "Dota 2",
        thumbnail = "https://www.freetogame.com/g/229/thumbnail.jpg",
        short_description = "Командна змагальна MOBA-арена 5 на 5 із понад сотнею унікальних героїв.",
        genre = "MOBA",
        platform = "PC (Windows)",
        publisher = "Valve",
        release_date = "2013-07-09",
        thumbnailRes = R.drawable.game_5
    ),
    Game(
        id = 6,
        title = "Albion Online",
        thumbnail = "https://www.freetogame.com/g/449/thumbnail.jpg",
        short_description = "Кросплатформна пісочниця MMORPG з економікою, яку повністю формують гравці.",
        genre = "MMORPG",
        platform = "PC (Windows)",
        publisher = "Sandbox Interactive",
        release_date = "2017-07-17",
        thumbnailRes = R.drawable.game_6
    )
)