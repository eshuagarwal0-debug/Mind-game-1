package com.example.core.engine

import com.example.core.data.db.GameBestEntity
import com.example.core.model.Difficulty
import com.example.core.model.GameCatalog
import com.example.core.model.GameCategory
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.random.Random

/**
 * Deterministic offline daily workout generator seeded by the device's local date.
 * Selects 6 games from distinct categories, prioritizing underplayed categories
 * and avoiding excessive repetition while adapting difficulty per game.
 */
object DailyWorkoutGenerator {

    fun todayDateKey(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Date())
    }

    fun dateKeyDaysAgo(daysAgo: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -daysAgo)
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }

    fun dayShortLabel(daysAgo: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -daysAgo)
        return SimpleDateFormat("EEE", Locale.getDefault()).format(cal.time)
    }

    fun generateWorkout(
        dateKey: String,
        bests: Map<Int, GameBestEntity>,
        count: Int = 6,
    ): Pair<List<Int>, List<Int>> {
        val seed = dateKey.hashCode().toLong() * 31L + 7919L
        val rng = Random(seed)

        // Prioritize categories with fewer total plays while rotating by date
        val catOrder = GameCategory.entries.shuffled(rng)
            .sortedBy { cat ->
                val catPlays = GameCatalog.getByCategory(cat).sumOf { bests[it.id]?.playCount ?: 0 }
                catPlays / 3 // bucketed so rotation still varies nicely
            }
            .take(count.coerceIn(5, 7))

        val pickedGames = mutableListOf<Int>()
        val pickedDiffs = mutableListOf<Int>()

        for (cat in catOrder) {
            val candidates = GameCatalog.getByCategory(cat)
            // Pick least recently played among shuffled candidates
            val chosen = candidates.shuffled(rng)
                .minByOrNull { bests[it.id]?.lastPlayedAt ?: 0L }
                ?: candidates.first()
            pickedGames += chosen.id
            val diff = (bests[chosen.id]?.currentDifficultyLevel ?: Difficulty.EASY.level).coerceIn(1, 4)
            pickedDiffs += diff
        }
        return pickedGames to pickedDiffs
    }

    fun computeNewStreak(
        currentStreak: Int,
        lastActiveDate: String,
        today: String,
    ): Int {
        if (lastActiveDate == today) return currentStreak.coerceAtLeast(1)
        val yesterday = dateKeyDaysAgo(1)
        return if (lastActiveDate == yesterday) currentStreak + 1 else 1
    }

    fun dailyChallengeGameId(dateKey: String): Int {
        val idx = kotlin.math.abs(dateKey.hashCode() * 17 + 13) % GameCatalog.allGames.size
        return GameCatalog.allGames[idx].id
    }

    fun weeklyChallengeGoal(): Int = 12
}
