package com.example.myapplication.data

import com.example.myapplication.data.local.ProgressDao
import com.example.myapplication.data.local.UserProgress
import kotlinx.coroutines.flow.Flow

class ProgressRepository(private val progressDao: ProgressDao) {
    val allProgress: Flow<List<UserProgress>> = progressDao.getAllProgress()

    suspend fun saveProgress(levelId: Int, stars: Int) {
        progressDao.saveProgress(UserProgress(levelId, stars, true))
    }

    suspend fun getProgressForLevel(levelId: Int): UserProgress? {
        return progressDao.getProgressForLevel(levelId)
    }
}
