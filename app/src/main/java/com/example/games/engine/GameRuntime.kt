package com.example.games.engine

import androidx.compose.runtime.Immutable
import com.example.core.audio.OfflineAudioEngine
import com.example.core.model.AppLanguage
import com.example.core.model.Difficulty
import com.example.core.model.GameDefinition
import com.example.core.model.GameSessionResult

enum class GamePhase {
    BRIEFING,
    PLAYING,
    PAUSED,
    RESULTS,
}

@Immutable
data class GameFinishPayload(
    val score: Int,
    val correctCount: Int,
    val totalCount: Int,
    val avgResponseMs: Long = 0L,
    val completed: Boolean = true,
) {
    val accuracy: Float
        get() = if (totalCount <= 0) 0f else (correctCount.toFloat() / totalCount).coerceIn(0f, 1f)
}

/**
 * Runtime contract passed to every individual game engine (Games 1..100).
 * Centralizes scoring, audio/haptics, pause awareness, and result reporting.
 */
class GameRuntime(
    val game: GameDefinition,
    val difficulty: Difficulty,
    val language: AppLanguage,
    val audio: OfflineAudioEngine,
    val isPaused: Boolean,
    private val elapsedMsProvider: () -> Long,
    private val onScoreUpdate: (score: Int, roundText: String, progress: Float) -> Unit,
    private val onFinishCallback: (GameSessionResult) -> Unit,
) {
    private var finished = false

    fun updateHud(score: Int, roundText: String = "", progress: Float = 0f) {
        onScoreUpdate(score, roundText, progress.coerceIn(0f, 1f))
    }

    fun playTap() = audio.playTap()
    fun playCorrect() = audio.playCorrect()
    fun playIncorrect() = audio.playIncorrect()
    fun playNote(freqHz: Double, durationMs: Int = 260) = audio.playNote(freqHz, durationMs)

    fun finish(payload: GameFinishPayload) {
        if (finished) return
        finished = true
        val elapsed = elapsedMsProvider().coerceAtLeast(500L)
        val computedAvg = if (payload.avgResponseMs > 0L) {
            payload.avgResponseMs
        } else if (payload.totalCount > 0) {
            elapsed / payload.totalCount
        } else {
            elapsed
        }
        onFinishCallback(
            GameSessionResult(
                gameId = game.id,
                categoryId = game.category.id,
                difficulty = difficulty,
                score = payload.score.coerceAtLeast(0),
                accuracy = payload.accuracy,
                avgResponseMs = computedAvg,
                durationMs = elapsed,
                completed = payload.completed,
            )
        )
    }

    fun t(en: String, hi: String): String = if (language == AppLanguage.HINDI) hi else en
}
