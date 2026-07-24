package com.example.myapplication.data

data class Level(
    val id: Int,
    val wheelLetters: String,
    val words: List<String>,
    val bonusWords: List<String> = emptyList()
)

data class GridWord(
    val word: String,
    val startRow: Int,
    val startCol: Int,
    val isVertical: Boolean
)
