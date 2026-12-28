package com.example.core.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MindVerseDao {
    // Profile
    @Query("SELECT * FROM local_profile WHERE id = 1")
    fun observeProfile(): Flow<LocalProfileEntity?>

    @Query("SELECT * FROM local_profile WHERE id = 1")
    suspend fun getProfileOnce(): LocalProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: LocalProfileEntity)

    // Scores
    @Insert
    suspend fun insertScore(score: GameScoreEntity): Long

    @Query("SELECT * FROM game_scores ORDER BY playedAt DESC")
    fun observeAllScores(): Flow<List<GameScoreEntity>>

    @Query("SELECT * FROM game_scores ORDER BY playedAt DESC")
    suspend fun getAllScoresOnce(): List<GameScoreEntity>

    @Query("SELECT * FROM game_scores WHERE gameId = :gameId ORDER BY playedAt DESC LIMIT 20")
    fun observeGameHistory(gameId: Int): Flow<List<GameScoreEntity>>

    @Query("SELECT * FROM game_scores WHERE gameId = :gameId ORDER BY playedAt DESC LIMIT 10")
    suspend fun getRecentScoresForGame(gameId: Int): List<GameScoreEntity>

    @Query("SELECT * FROM game_scores WHERE dateKey = :dateKey")
    suspend fun getScoresForDate(dateKey: String): List<GameScoreEntity>

    // Bests
    @Query("SELECT * FROM game_bests")
    fun observeAllBests(): Flow<List<GameBestEntity>>

    @Query("SELECT * FROM game_bests")
    suspend fun getAllBestsOnce(): List<GameBestEntity>

    @Query("SELECT * FROM game_bests WHERE gameId = :gameId")
    suspend fun getBestForGame(gameId: Int): GameBestEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBest(best: GameBestEntity)

    // Daily workouts
    @Query("SELECT * FROM daily_workouts WHERE dateKey = :dateKey")
    fun observeDailyWorkout(dateKey: String): Flow<DailyWorkoutEntity?>

    @Query("SELECT * FROM daily_workouts WHERE dateKey = :dateKey")
    suspend fun getDailyWorkoutOnce(dateKey: String): DailyWorkoutEntity?

    @Query("SELECT * FROM daily_workouts")
    suspend fun getAllDailyWorkoutsOnce(): List<DailyWorkoutEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyWorkout(workout: DailyWorkoutEntity)

    // Achievements
    @Query("SELECT * FROM achievements")
    fun observeAchievements(): Flow<List<AchievementEntity>>

    @Query("SELECT * FROM achievements")
    suspend fun getAchievementsOnce(): List<AchievementEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAchievement(achievement: AchievementEntity)

    // Favorites
    @Query("SELECT * FROM favorite_games ORDER BY addedAt DESC")
    fun observeFavorites(): Flow<List<FavoriteGameEntity>>

    @Query("SELECT * FROM favorite_games")
    suspend fun getFavoritesOnce(): List<FavoriteGameEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(favorite: FavoriteGameEntity)

    @Query("DELETE FROM favorite_games WHERE gameId = :gameId")
    suspend fun removeFavorite(gameId: Int)

    // Clear all local data (Reset)
    @Query("DELETE FROM game_scores")
    suspend fun clearScores()

    @Query("DELETE FROM game_bests")
    suspend fun clearBests()

    @Query("DELETE FROM daily_workouts")
    suspend fun clearDailyWorkouts()

    @Query("DELETE FROM achievements")
    suspend fun clearAchievements()

    @Query("DELETE FROM favorite_games")
    suspend fun clearFavorites()

    @Query("DELETE FROM local_profile")
    suspend fun clearProfile()
}
