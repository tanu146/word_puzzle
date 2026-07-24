package com.example.myapplication.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.myapplication.data.GridWord

@Entity(tableName = "levels")
data class LevelEntity(
    @PrimaryKey val id: Int,
    val wheelLetters: String,
    val gridWordsJson: String, // Store as JSON string for simplicity with Room
    val bonusWordsJson: String
)
