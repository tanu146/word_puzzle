package com.example.myapplication.data

object LevelRepository {
    val levels = listOf(
        Level(id = 1, wheelLetters = "ACT", words = listOf("CAT", "ACT"), bonusWords = listOf("TAT")),
        Level(id = 2, wheelLetters = "DOG", words = listOf("DOG", "GOD"), bonusWords = listOf("DO")),
        Level(id = 3, wheelLetters = "BIRD", words = listOf("BIRD", "RID"), bonusWords = listOf("BID")),
        Level(id = 4, wheelLetters = "STAR", words = listOf("STAR", "RAT", "ART"), bonusWords = listOf("TAR", "SAT")),
        Level(id = 5, wheelLetters = "PLAY", words = listOf("PLAY", "LAP", "PAY"), bonusWords = listOf("PAL", "LAY")),
        Level(id = 6, wheelLetters = "FLOW", words = listOf("FLOW", "WOLF", "LOW"), bonusWords = listOf("OWL")),
        Level(id = 7, wheelLetters = "EATS", words = listOf("EATS", "TEA", "ATE", "SEA"), bonusWords = listOf("EAT", "SAT")),
        Level(id = 8, wheelLetters = "MOON", words = listOf("MOON", "MONO"), bonusWords = listOf("MOO", "ON")),
        Level(id = 9, wheelLetters = "BLUE", words = listOf("BLUE", "BEL"), bonusWords = listOf("BE")),
        Level(id = 10, wheelLetters = "READ", words = listOf("READ", "DARE", "ARE", "RED"), bonusWords = listOf("EAR", "DEAR")),
        Level(id = 11, wheelLetters = "LAMP", words = listOf("LAMP", "PALM", "MAP"), bonusWords = listOf("LAP", "AM")),
        Level(id = 12, wheelLetters = "KING", words = listOf("KING", "GIN", "INK"), bonusWords = listOf("KIN")),
        Level(id = 13, wheelLetters = "SMILE", words = listOf("SMILE", "MILE", "SLIM", "LIME"), bonusWords = listOf("LIE", "SLIM")),
        Level(id = 14, wheelLetters = "BREAD", words = listOf("BREAD", "BEAR", "READ", "DARE"), bonusWords = listOf("BED", "RED", "BAD")),
        Level(id = 15, wheelLetters = "SPACE", words = listOf("SPACE", "PACE", "CAPE", "ACE"), bonusWords = listOf("CAP", "SEA", "APE")),
        Level(id = 16, wheelLetters = "HEART", words = listOf("HEART", "EARTH", "ART", "HATER"), bonusWords = listOf("HAT", "HER", "EAR")),
        Level(id = 17, wheelLetters = "DREAM", words = listOf("DREAM", "READ", "MARE", "DEAR", "DARE"), bonusWords = listOf("MAD", "RED", "ARM")),
        Level(id = 18, wheelLetters = "NIGHT", words = listOf("NIGHT", "THIN", "HINT", "TIN"), bonusWords = listOf("HIT", "NIT", "IT")),
        Level(id = 19, wheelLetters = "LIGHT", words = listOf("LIGHT", "HILT", "LIT", "GILT"), bonusWords = listOf("HIT", "IT")),
        Level(id = 20, wheelLetters = "WATER", words = listOf("WATER", "TEAR", "WEAR", "RATE", "WART"), bonusWords = listOf("WAR", "TEA", "ATE", "RAW"))
    )

    fun getLevel(id: Int): Level? = levels.find { it.id == id }
}
