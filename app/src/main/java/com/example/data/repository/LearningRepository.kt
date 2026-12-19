package com.example.data.repository

import com.example.data.db.LearningDao
import com.example.data.db.LearningProfile
import kotlinx.coroutines.flow.Flow

class LearningRepository(private val dao: LearningDao) {

    val profileFlow: Flow<LearningProfile?> = dao.getProfile()

    suspend fun saveProfile(profile: LearningProfile) {
        dao.saveProfile(profile)
    }

    suspend fun addStars(stars: Int) {
        dao.addStars(stars)
    }

    suspend fun updateAudioSettings(sound: Boolean, music: Boolean) {
        dao.updateAudioSettings(sound, music)
    }
}
