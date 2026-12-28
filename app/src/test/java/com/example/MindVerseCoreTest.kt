package com.example

import com.example.core.data.db.BackupPayload
import com.example.core.data.db.BackupSerializer
import com.example.core.data.db.GameScoreEntity
import com.example.core.data.db.LocalProfileEntity
import com.example.core.engine.AdaptiveDifficultyEngine
import com.example.core.engine.DailyWorkoutGenerator
import com.example.core.engine.GamificationEngine
import com.example.core.model.Difficulty
import com.example.core.model.GameCatalog
import com.example.core.model.GameCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MindVerseCoreTest {

    @Test
    fun catalogHasExactly100UniqueGamesAcross10Categories() {
        val all = GameCatalog.allGames
        assertEquals(100, all.size)
        assertEquals(100, all.map { it.id }.toSet().size)
        assertEquals(100, all.map { it.titleEn }.toSet().size)
        for (cat in GameCategory.entries) {
            assertEquals("Category ${cat.name} must have 10 games", 10, GameCatalog.getByCategory(cat).size)
        }
    }

    @Test
    fun adaptiveDifficultyScalesUpAndDownCorrectly() {
        val up = AdaptiveDifficultyEngine.recommendNextDifficulty(
            current = Difficulty.EASY,
            latestAccuracy = 0.96f,
            latestCompleted = true,
            latestAvgResponseMs = 1500L,
            recentScores = emptyList(),
        )
        assertEquals(Difficulty.MEDIUM, up)

        val down = AdaptiveDifficultyEngine.recommendNextDifficulty(
            current = Difficulty.HARD,
            latestAccuracy = 0.35f,
            latestCompleted = false,
            latestAvgResponseMs = 4500L,
            recentScores = emptyList(),
        )
        assertEquals(Difficulty.MEDIUM, down)
    }

    @Test
    fun dailyWorkoutGenerates6DistinctCategoriesDeterministically() {
        val (ids1, diffs1) = DailyWorkoutGenerator.generateWorkout("2026-12-28", emptyMap(), count = 6)
        val (ids2, diffs2) = DailyWorkoutGenerator.generateWorkout("2026-12-28", emptyMap(), count = 6)
        assertEquals(6, ids1.size)
        assertEquals(ids1, ids2)
        assertEquals(diffs1, diffs2)
        val cats = ids1.map { GameCatalog.getById(it).category }.toSet()
        assertEquals(6, cats.size)
    }

    @Test
    fun gamificationLevelsAndAchievementsUnlock() {
        assertEquals(1, GamificationEngine.levelFromXp(0))
        assertTrue(GamificationEngine.levelFromXp(1500) > 2)
        val sampleScores = listOf(
            GameScoreEntity(
                gameId = 1,
                categoryId = 1,
                difficultyLevel = 4,
                score = 350,
                accuracy = 1.0f,
                avgResponseMs = 900L,
                durationMs = 8000L,
                completed = true,
                xpEarned = 180,
                playedAt = 1000L,
                dateKey = "2026-12-28",
            )
        )
        val unlocks = GamificationEngine.evaluateNewUnlocks(
            alreadyUnlocked = emptySet(),
            allScores = sampleScores,
            currentStreak = 3,
            totalXp = 1050,
            dailyWorkoutJustCompleted = true,
        ).map { it.id }.toSet()
        assertTrue("first_step" in unlocks)
        assertTrue("perfect_score" in unlocks)
        assertTrue("expert_clear" in unlocks)
        assertTrue("streak_3" in unlocks)
        assertTrue("daily_done" in unlocks)
        assertTrue("xp_1000" in unlocks)
    }

    @Test
    fun backupSerializerRoundTripsCleanly() {
        val payload = BackupPayload(
            profile = LocalProfileEntity(id = 1, name = "Aria", avatarId = 2, totalXp = 540, currentStreak = 4, longestStreak = 7, lastActiveDate = "2026-12-28"),
            scores = listOf(
                GameScoreEntity(gameId = 31, categoryId = 4, difficultyLevel = 2, score = 480, accuracy = 0.9f, avgResponseMs = 1100L, durationMs = 12000L, completed = true, xpEarned = 95, playedAt = 12345L, dateKey = "2026-12-28")
            ),
            bests = emptyList(),
            workouts = emptyList(),
            achievements = emptyList(),
            favorites = emptyList(),
        )
        val json = BackupSerializer.toJson(payload)
        val restored = BackupSerializer.fromJson(json)
        assertEquals("Aria", restored.profile?.name)
        assertEquals(540, restored.profile?.totalXp)
        assertEquals(1, restored.scores.size)
        assertEquals(31, restored.scores.first().gameId)
    }
}
