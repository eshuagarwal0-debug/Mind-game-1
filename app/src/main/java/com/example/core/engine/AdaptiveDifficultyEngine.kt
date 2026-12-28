package com.example.core.engine

import com.example.core.data.db.GameScoreEntity
import com.example.core.model.Difficulty

/**
 * Pure local adaptive difficulty calculator based strictly on gameplay accuracy,
 * completion rate, response pace, and recent performance history.
 * Does NOT claim to measure IQ or diagnose cognitive abilities.
 */
object AdaptiveDifficultyEngine {

    fun recommendNextDifficulty(
        current: Difficulty,
        latestAccuracy: Float,
        latestCompleted: Boolean,
        latestAvgResponseMs: Long,
        recentScores: List<GameScoreEntity>,
    ): Difficulty {
        val window = recentScores.take(4)
        val combinedAcc = if (window.isEmpty()) {
            latestAccuracy
        } else {
            (latestAccuracy * 0.55f) + (window.map { it.accuracy }.average().toFloat() * 0.45f)
        }
        val completionRate = if (window.isEmpty()) {
            if (latestCompleted) 1f else 0f
        } else {
            val completedCount = window.count { it.completed } + if (latestCompleted) 1 else 0
            completedCount.toFloat() / (window.size + 1)
        }
        val quickPaceBonus = latestAvgResponseMs in 1..2800L

        return when {
            combinedAcc >= 0.88f && completionRate >= 0.8f && (quickPaceBonus || latestAccuracy >= 0.94f) -> {
                Difficulty.fromLevel((current.level + 1).coerceAtMost(4))
            }
            combinedAcc < 0.52f || (!latestCompleted && window.count { !it.completed } >= 1) -> {
                Difficulty.fromLevel((current.level - 1).coerceAtLeast(1))
            }
            else -> current
        }
    }

    fun calculateXp(
        score: Int,
        accuracy: Float,
        difficulty: Difficulty,
        completed: Boolean,
        isNewBest: Boolean,
    ): Int {
        val base = 22
        val accuracyBonus = (accuracy.coerceIn(0f, 1f) * 30f).toInt()
        val scoreBonus = (score / 25).coerceIn(0, 60)
        val completionBonus = if (completed) 15 else 0
        val bestBonus = if (isNewBest) 18 else 0
        return ((base + accuracyBonus + scoreBonus + completionBonus) * difficulty.xpMultiplier).toInt() + bestBonus
    }
}
