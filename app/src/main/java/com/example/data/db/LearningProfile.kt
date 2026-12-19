package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "learning_profile")
data class LearningProfile(
    @PrimaryKey val id: Int = 1,
    val totalStars: Int = 10,
    val completedLetters: String = "",
    val completedWords: String = "",
    val completedNumbers: String = "",
    val unlockedStickers: String = "star_novice,happy_lion",
    val dailyStreak: Int = 1,
    val lastActiveTimestamp: Long = System.currentTimeMillis(),
    val soundEffectsEnabled: Boolean = true,
    val backgroundMusicEnabled: Boolean = true
)
