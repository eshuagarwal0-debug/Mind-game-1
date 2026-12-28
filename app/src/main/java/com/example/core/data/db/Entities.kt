package com.example.core.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "local_profile")
data class LocalProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String = "Explorer",
    val avatarId: Int = 0,
    val totalXp: Int = 0,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val lastActiveDate: String = "",
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "game_scores")
data class GameScoreEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val gameId: Int,
    val categoryId: Int,
    val difficultyLevel: Int,
    val score: Int,
    val accuracy: Float,
    val avgResponseMs: Long,
    val durationMs: Long,
    val completed: Boolean,
    val xpEarned: Int,
    val playedAt: Long,
    val dateKey: String, // yyyy-MM-dd local date
)

@Entity(tableName = "game_bests")
data class GameBestEntity(
    @PrimaryKey val gameId: Int,
    val categoryId: Int,
    val bestScore: Int,
    val bestAccuracy: Float,
    val fastestResponseMs: Long,
    val playCount: Int,
    val currentDifficultyLevel: Int,
    val lastPlayedAt: Long,
)

@Entity(tableName = "daily_workouts")
data class DailyWorkoutEntity(
    @PrimaryKey val dateKey: String,
    val gameIdsCsv: String,
    val difficultiesCsv: String,
    val completedGameIdsCsv: String,
    val bonusClaimed: Boolean = false,
)

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey val id: String,
    val unlockedAt: Long,
)

@Entity(tableName = "favorite_games")
data class FavoriteGameEntity(
    @PrimaryKey val gameId: Int,
    val addedAt: Long = System.currentTimeMillis(),
)
