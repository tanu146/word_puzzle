package com.example.myapplication.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ProgressDao {
    @Query("SELECT * FROM user_progress")
    fun getAllProgress(): Flow<List<UserProgress>>

    @Query("SELECT * FROM user_progress WHERE levelId = :levelId")
    suspend fun getProgressForLevel(levelId: Int): UserProgress?

    @Upsert
    suspend fun saveProgress(progress: UserProgress)
}
