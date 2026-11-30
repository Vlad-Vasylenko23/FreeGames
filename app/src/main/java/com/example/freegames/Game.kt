package com.example.freegames

import androidx.annotation.DrawableRes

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
    val short_description: String,
    val description: String,
    val genre: String,
    val platform: String,
    val publisher: String,
    val developer: String,
    val release_date: String,
    val game_url: String,
    val minimum_system_requirements: SystemRequirements,
    @DrawableRes val thumbnailRes: Int
)

val gameGenres = listOf("Усі", "Shooter", "Action RPG", "MMORPG", "MOBA", "Strategy")

val sampleGames = listOf(
    Game(
        id = 1,
        title = "Warframe",
        thumbnail = "https://www.freetogame.com/g/3/thumbnail.jpg",
        short_description = "Кооперативний науково-фантастичний екшен від третьої особи з динамічними місіями.",
        description = "Warframe — це швидкий кооперативний екшен у науково-фантастичному всесвіті. Гравці керують біомеханічними костюмами Тенно, відкривають десятки унікальних варфреймів, прокачують зброю та виконують сюжетні квести й відкриті місії на різних планетах Сонячної системи.",
        genre = "Shooter",
        platform = "PC (Windows)",
        publisher = "Digital Extremes",
        developer = "Digital Extremes",
        release_date = "2013-03-25",
        game_url = "https://www.freetogame.com/open/warframe",
        minimum_system_requirements = SystemRequirements(
            os = "Windows 7 64-Bit",
            processor = "Intel Core i7 860 / AMD FX-4100",
            memory = "4 GB RAM",
            graphics = "DirectX 11+ сумісна відеокарта",
            storage = "50 GB вільного місця"
        ),
        thumbnailRes = R.drawable.game_1
    ),
    Game(
        id = 2,
        title = "Genshin Impact",
        thumbnail = "https://www.freetogame.com/g/475/thumbnail.jpg",
        short_description = "Пригодницька екшен-RPG у відкритому фентезійному світі Тейват.",
        description = "Genshin Impact переносить гравців у яскравий відкритий світ Тейват, поділений на сім королівств стихій. Збирай загін із персонажів із різними елементальними здібностями, комбінуй стихії в бою, розгадуй головоломки та досліджуй підземелля сам або з друзями.",
        genre = "Action RPG",
        platform = "PC (Windows), Web Browser",
        publisher = "miHoYo",
        developer = "miHoYo",
        release_date = "2020-09-28",
        game_url = "https://www.freetogame.com/open/genshin-impact",
        minimum_system_requirements = SystemRequirements(
            os = "Windows 7 SP1 64-bit",
            processor = "Intel Core i5 або еквівалент",
            memory = "8 GB RAM",
            graphics = "NVIDIA GeForce GT 1030",
            storage = "60 GB вільного місця"
        ),
        thumbnailRes = R.drawable.game_2
    ),
    Game(
        id = 3,
        title = "Valorant",
        thumbnail = "https://www.freetogame.com/g/466/thumbnail.jpg",
        short_description = "Тактичний командний шутер 5 на 5 з унікальними здібностями агентів.",
        description = "Valorant поєднує точну стрільбу класичних тактичних шутерів із навичками агентів. Команди атакують і захищають точки встановлення Spike, планують економіку раундів і використовують тактичні вміння для контролю мапи.",
        genre = "Shooter",
        platform = "PC (Windows)",
        publisher = "Riot Games",
        developer = "Riot Games",
        release_date = "2020-06-02",
        game_url = "https://www.freetogame.com/open/valorant",
        minimum_system_requirements = SystemRequirements(
            os = "Windows 10 64-bit",
            processor = "Intel Core 2 Duo E8400 / AMD Athlon 200GE",
            memory = "4 GB RAM",
            graphics = "Intel HD 4000 / Radeon R5 200",
            storage = "30 GB вільного місця"
        ),
        thumbnailRes = R.drawable.game_3
    ),
    Game(
        id = 4,
        title = "Lost Ark",
        thumbnail = "https://www.freetogame.com/g/517/thumbnail.jpg",
        short_description = "Масова багатокористувацька рольова гра з динамічною бойовою системою та рейдами.",
        description = "Lost Ark — ізометрична MMORPG із видовищними боями, морськими подорожами між островами та складними кооперативними рейдами проти легіонів. Гравці можуть обирати з десятків класів і налаштовувати власний стиль гри.",
        genre = "MMORPG",
        platform = "PC (Windows)",
        publisher = "Amazon Games",
        developer = "Smilegate RPG",
        release_date = "2022-02-11",
        game_url = "https://www.freetogame.com/open/lost-ark",
        minimum_system_requirements = SystemRequirements(
            os = "Windows 10 64-bit",
            processor = "Intel i3 / AMD Ryzen 3",
            memory = "8 GB RAM",
            graphics = "NVIDIA GeForce GTX 460",
            storage = "70 GB вільного місця"
        ),
        thumbnailRes = R.drawable.game_4
    ),
    Game(
        id = 5,
        title = "Dota 2",
        thumbnail = "https://www.freetogame.com/g/229/thumbnail.jpg",
        short_description = "Командна змагальна MOBA-арена 5 на 5 із понад сотнею унікальних героїв.",
        description = "Dota 2 — одна з найпопулярніших кіберспортивних MOBA-ігор. Дві команди по п'ять гравців змагаються за знищення головної фортеці суперника. Усі герої доступні безкоштовно з першої хвилини, а результат матчу визначають тактика й командна гра.",
        genre = "MOBA",
        platform = "PC (Windows)",
        publisher = "Valve",
        developer = "Valve",
        release_date = "2013-07-09",
        game_url = "https://www.freetogame.com/open/dota-2",
        minimum_system_requirements = SystemRequirements(
            os = "Windows 7 або новіша",
            processor = "Dual core від Intel або AMD 2.8 GHz",
            memory = "4 GB RAM",
            graphics = "NVIDIA GeForce 8600/9600GT або Radeon HD 2600/3600",
            storage = "60 GB вільного місця"
        ),
        thumbnailRes = R.drawable.game_5
    ),
    Game(
        id = 6,
        title = "Albion Online",
        thumbnail = "https://www.freetogame.com/g/449/thumbnail.jpg",
        short_description = "Кросплатформна пісочниця MMORPG з економікою, яку повністю формують гравці.",
        description = "Albion Online — фентезійна пісочниця без жорстких класів: твої вміння залежать від спорядження, яке ти носиш. Майже кожен предмет у грі створений самими гравцями, а гільдії борються за території у відкритому світі.",
        genre = "MMORPG",
        platform = "Web Browser",
        publisher = "Sandbox Interactive",
        developer = "Sandbox Interactive",
        release_date = "2017-07-17",
        game_url = "https://www.freetogame.com/open/albion-online",
        minimum_system_requirements = SystemRequirements(
            os = "Windows 10 64-bit",
            processor = "Intel/AMD CPU з підтримкою SSE2",
            memory = "4 GB RAM",
            graphics = "Відеокарта з підтримкою DirectX 10",
            storage = "5 GB вільного місця"
        ),
        thumbnailRes = R.drawable.game_6
    )
)