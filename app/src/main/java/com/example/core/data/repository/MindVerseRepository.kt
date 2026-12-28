package com.example.core.data.repository

import com.example.core.data.db.*
import com.example.core.data.prefs.UserPreferencesStore
import com.example.core.data.prefs.UserSettings
import com.example.core.engine.AdaptiveDifficultyEngine
import com.example.core.engine.DailyWorkoutGenerator
import com.example.core.engine.GamificationEngine
import com.example.core.model.AppLanguage
import com.example.core.model.Difficulty
import com.example.core.model.GameSessionResult
import com.example.core.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class MindVerseRepository(
    private val dao: MindVerseDao,
    private val prefs: UserPreferencesStore,
) {
    val profileFlow: Flow<LocalProfileEntity> = dao.observeProfile().map { it ?: LocalProfileEntity() }
    val allScoresFlow: Flow<List<GameScoreEntity>> = dao.observeAllScores()
    val allBestsFlow: Flow<Map<Int, GameBestEntity>> = dao.observeAllBests().map { list -> list.associateBy { it.gameId } }
    val favoritesFlow: Flow<Set<Int>> = dao.observeFavorites().map { list -> list.map { it.gameId }.toSet() }
    val achievementsFlow: Flow<Set<String>> = dao.observeAchievements().map { list -> list.map { it.id }.toSet() }
    val settingsFlow: Flow<UserSettings> = prefs.settingsFlow

    fun observeTodayWorkout(): Flow<DailyWorkoutEntity?> =
        dao.observeDailyWorkout(DailyWorkoutGenerator.todayDateKey())

    fun observeGameHistory(gameId: Int): Flow<List<GameScoreEntity>> = dao.observeGameHistory(gameId)

    suspend fun ensureTodayWorkout(): DailyWorkoutEntity {
        val today = DailyWorkoutGenerator.todayDateKey()
        val existing = dao.getDailyWorkoutOnce(today)
        if (existing != null) return existing

        val bests = dao.getAllBestsOnce().associateBy { it.gameId }
        val (ids, diffs) = DailyWorkoutGenerator.generateWorkout(today, bests, count = 6)
        val created = DailyWorkoutEntity(
            dateKey = today,
            gameIdsCsv = ids.joinToString(","),
            difficultiesCsv = diffs.joinToString(","),
            completedGameIdsCsv = "",
            bonusClaimed = false,
        )
        dao.upsertDailyWorkout(created)
        return created
    }

    suspend fun recordSession(result: GameSessionResult): GameSessionResult {
        val now = System.currentTimeMillis()
        val today = DailyWorkoutGenerator.todayDateKey()
        val existingBest = dao.getBestForGame(result.gameId)
        val isNewBest = existingBest == null || result.score > existingBest.bestScore
        val xp = AdaptiveDifficultyEngine.calculateXp(
            score = result.score,
            accuracy = result.accuracy,
            difficulty = result.difficulty,
            completed = result.completed,
            isNewBest = isNewBest,
        )

        val recentScores = dao.getRecentScoresForGame(result.gameId)
        val nextDiff = AdaptiveDifficultyEngine.recommendNextDifficulty(
            current = result.difficulty,
            latestAccuracy = result.accuracy,
            latestCompleted = result.completed,
            latestAvgResponseMs = result.avgResponseMs,
            recentScores = recentScores,
        )

        val scoreEntity = GameScoreEntity(
            gameId = result.gameId,
            categoryId = result.categoryId,
            difficultyLevel = result.difficulty.level,
            score = result.score,
            accuracy = result.accuracy,
            avgResponseMs = result.avgResponseMs,
            durationMs = result.durationMs,
            completed = result.completed,
            xpEarned = xp,
            playedAt = now,
            dateKey = today,
        )
        dao.insertScore(scoreEntity)

        val newFastest = if (existingBest == null || existingBest.fastestResponseMs == 0L) {
            result.avgResponseMs
        } else if (result.avgResponseMs > 0L) {
            minOf(existingBest.fastestResponseMs, result.avgResponseMs)
        } else {
            existingBest.fastestResponseMs
        }

        dao.upsertBest(
            GameBestEntity(
                gameId = result.gameId,
                categoryId = result.categoryId,
                bestScore = maxOf(existingBest?.bestScore ?: 0, result.score),
                bestAccuracy = maxOf(existingBest?.bestAccuracy ?: 0f, result.accuracy),
                fastestResponseMs = newFastest,
                playCount = (existingBest?.playCount ?: 0) + 1,
                currentDifficultyLevel = nextDiff.level,
                lastPlayedAt = now,
            )
        )

        // Update daily workout completion if this game is in today's plan
        var workoutJustCompleted = false
        var workoutBonusXp = 0
        val workout = ensureTodayWorkout()
        val planIds = workout.gameIdsCsv.split(",").mapNotNull { it.toIntOrNull() }
        val completedIds = workout.completedGameIdsCsv.split(",").mapNotNull { it.toIntOrNull() }.toMutableSet()
        if (result.gameId in planIds && result.completed && completedIds.add(result.gameId)) {
            val allDone = planIds.all { it in completedIds }
            var claimed = workout.bonusClaimed
            if (allDone && !claimed) {
                workoutJustCompleted = true
                workoutBonusXp = 150
                claimed = true
            }
            dao.upsertDailyWorkout(
                workout.copy(
                    completedGameIdsCsv = completedIds.joinToString(","),
                    bonusClaimed = claimed,
                )
            )
        }

        // Update local profile XP & streak
        val profile = dao.getProfileOnce() ?: LocalProfileEntity()
        val newStreak = DailyWorkoutGenerator.computeNewStreak(profile.currentStreak, profile.lastActiveDate, today)
        val totalXpBeforeAch = profile.totalXp + xp + workoutBonusXp

        // Evaluate achievements
        val already = dao.getAchievementsOnce().map { it.id }.toSet()
        val allScores = dao.getAllScoresOnce()
        val newUnlocks = GamificationEngine.evaluateNewUnlocks(
            alreadyUnlocked = already,
            allScores = allScores,
            currentStreak = newStreak,
            totalXp = totalXpBeforeAch,
            dailyWorkoutJustCompleted = workoutJustCompleted,
        )
        val achBonus = newUnlocks.sumOf { it.xpBonus }
        for (a in newUnlocks) {
            dao.insertAchievement(AchievementEntity(a.id, now))
        }

        dao.upsertProfile(
            profile.copy(
                totalXp = totalXpBeforeAch + achBonus,
                currentStreak = newStreak,
                longestStreak = maxOf(profile.longestStreak, newStreak),
                lastActiveDate = today,
            )
        )

        return result.copy(
            xpEarned = xp + workoutBonusXp + achBonus,
            isNewBest = isNewBest,
            recommendedNextDifficulty = nextDiff,
            unlockedAchievementIds = newUnlocks.map { it.id },
        )
    }

    suspend fun toggleFavorite(gameId: Int, currentlyFavorite: Boolean) {
        if (currentlyFavorite) dao.removeFavorite(gameId)
        else dao.addFavorite(FavoriteGameEntity(gameId))
    }

    suspend fun updateProfile(name: String, avatarId: Int) {
        val existing = dao.getProfileOnce() ?: LocalProfileEntity()
        val cleanName = name.trim().ifBlank { "Explorer" }.take(24)
        dao.upsertProfile(existing.copy(name = cleanName, avatarId = avatarId))
    }

    suspend fun setThemeMode(mode: ThemeMode) = prefs.setThemeMode(mode)
    suspend fun setLanguage(language: AppLanguage) = prefs.setLanguage(language)
    suspend fun setSoundEnabled(enabled: Boolean) = prefs.setSoundEnabled(enabled)
    suspend fun setMusicEnabled(enabled: Boolean) = prefs.setMusicEnabled(enabled)
    suspend fun setHapticsEnabled(enabled: Boolean) = prefs.setHapticsEnabled(enabled)

    suspend fun exportBackupJson(): String {
        val payload = BackupPayload(
            profile = dao.getProfileOnce(),
            scores = dao.getAllScoresOnce(),
            bests = dao.getAllBestsOnce(),
            workouts = dao.getAllDailyWorkoutsOnce(),
            achievements = dao.getAchievementsOnce(),
            favorites = dao.getFavoritesOnce(),
        )
        return BackupSerializer.toJson(payload)
    }

    suspend fun importBackupJson(json: String) {
        val payload = BackupSerializer.fromJson(json)
        clearRoomData()
        payload.profile?.let { dao.upsertProfile(it) }
        payload.scores.forEach { dao.insertScore(it) }
        payload.bests.forEach { dao.upsertBest(it) }
        payload.workouts.forEach { dao.upsertDailyWorkout(it) }
        payload.achievements.forEach { dao.insertAchievement(it) }
        payload.favorites.forEach { dao.addFavorite(it) }
    }

    suspend fun resetAllData() {
        clearRoomData()
        prefs.clearAll()
    }

    private suspend fun clearRoomData() {
        dao.clearScores()
        dao.clearBests()
        dao.clearDailyWorkouts()
        dao.clearAchievements()
        dao.clearFavorites()
        dao.clearProfile()
    }

    suspend fun getSuggestedDifficulty(gameId: Int): Difficulty {
        val best = dao.getBestForGame(gameId)
        return Difficulty.fromLevel(best?.currentDifficultyLevel ?: Difficulty.EASY.level)
    }
}
