package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LearningDao {
    @Query("SELECT * FROM learning_profile WHERE id = 1 LIMIT 1")
    fun getProfile(): Flow<LearningProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveProfile(profile: LearningProfile)

    @Query("UPDATE learning_profile SET totalStars = totalStars + :stars WHERE id = 1")
    suspend fun addStars(stars: Int)

    @Query("UPDATE learning_profile SET soundEffectsEnabled = :sound, backgroundMusicEnabled = :music WHERE id = 1")
    suspend fun updateAudioSettings(sound: Boolean, music: Boolean)
}
