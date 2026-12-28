package com.example.games.engine

import androidx.compose.runtime.Composable
import com.example.core.model.GameCategory
import com.example.games.focus.FocusGameDispatcher
import com.example.games.language.LanguageGameDispatcher
import com.example.games.logic.LogicGameDispatcher
import com.example.games.math.MathGameDispatcher
import com.example.games.memory.MemoryGameDispatcher
import com.example.games.multitask.MultitaskGameDispatcher
import com.example.games.pattern.PatternGameDispatcher
import com.example.games.spatial.SpatialGameDispatcher
import com.example.games.speed.SpeedGameDispatcher
import com.example.games.strategy.StrategyGameDispatcher

/**
 * Central router dispatching every game ID (1..100) to its genuine playable engine.
 */
@Composable
fun GameRouter(runtime: GameRuntime, sessionSeed: Int) {
    when (runtime.game.category) {
        GameCategory.MEMORY -> MemoryGameDispatcher(runtime, sessionSeed)
        GameCategory.LOGIC -> LogicGameDispatcher(runtime, sessionSeed)
        GameCategory.FOCUS -> FocusGameDispatcher(runtime, sessionSeed)
        GameCategory.MATH -> MathGameDispatcher(runtime, sessionSeed)
        GameCategory.SPEED -> SpeedGameDispatcher(runtime, sessionSeed)
        GameCategory.PATTERN -> PatternGameDispatcher(runtime, sessionSeed)
        GameCategory.LANGUAGE -> LanguageGameDispatcher(runtime, sessionSeed)
        GameCategory.SPATIAL -> SpatialGameDispatcher(runtime, sessionSeed)
        GameCategory.MULTITASK -> MultitaskGameDispatcher(runtime, sessionSeed)
        GameCategory.STRATEGY -> StrategyGameDispatcher(runtime, sessionSeed)
    }
}
