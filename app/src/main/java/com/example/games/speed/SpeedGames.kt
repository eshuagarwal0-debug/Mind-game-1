package com.example.games.speed

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.games.engine.GameFinishPayload
import com.example.games.engine.GamePromptCard
import com.example.games.engine.GameRuntime
import com.example.games.engine.OptionButtonGrid
import com.example.games.engine.StatusPill
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.RoseError
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
fun SpeedGameDispatcher(runtime: GameRuntime, seed: Int) {
    when (runtime.game.id) {
        41 -> ReactionTestGame(runtime, seed)
        42 -> TapRushGame(runtime, seed)
        43 -> ColorReactionGame(runtime, seed)
        44 -> FastMatchGame(runtime, seed)
        45 -> NumberFlashGame(runtime, seed)
        46 -> QuickDecisionGame(runtime, seed)
        47 -> ReflexMasterGame(runtime, seed)
        48 -> RapidSortingGame(runtime, seed)
        49 -> GoNoGoGame(runtime, seed)
        50 -> SpeedSwitchGame(runtime, seed)
        else -> ReactionTestGame(runtime, seed)
    }
}

// 41. REACTION TEST — Millisecond reflex pad
@Composable
private fun ReactionTestGame(runtime: GameRuntime, seed: Int) {
    val total = 5
    var round by remember(seed) { mutableIntStateOf(1) }
    var phase by remember(seed) { mutableStateOf("WAIT") } // WAIT, GO, EARLY
    var goAt by remember(seed) { mutableLongStateOf(0L) }
    var rts by remember(seed) { mutableStateOf(listOf<Long>()) }

    LaunchedEffect(round, seed) {
        phase = "WAIT"
        val waitMs = Random(seed * 29 + round * 17).nextLong(1100L, 2800L)
        delay(waitMs)
        while (runtime.isPaused) delay(100)
        if (phase == "WAIT") {
            phase = "GO"
            goAt = System.currentTimeMillis()
            runtime.playTap()
        }
    }

    LaunchedEffect(rts.size) {
        val avg = if (rts.isEmpty()) 0L else rts.average().toLong()
        runtime.updateHud((rts.size * 80 + (600 - avg).coerceAtLeast(0).toInt()), "$round/$total", rts.size.toFloat() / total)
    }

    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp)) {
        GamePromptCard(
            title = when (phase) {
                "GO" -> runtime.t("TAP NOW!", "अभी टैप करें!")
                "EARLY" -> runtime.t("Too early! Wait for green", "बहुत जल्दी! हरे का इंतजार करें")
                else -> runtime.t("Wait for Emerald…", "हरे रंग की प्रतीक्षा करें…")
            },
            subtitle = if (rts.isNotEmpty()) "Last: ${rts.last()} ms" else null,
            accent = if (phase == "GO") EmeraldSuccess else runtime.game.category.accent,
        )
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = when (phase) {
                "GO" -> EmeraldSuccess
                "EARLY" -> RoseError.copy(alpha = 0.7f)
                else -> MaterialTheme.colorScheme.surfaceContainerHigh
            },
            modifier = Modifier.fillMaxWidth().height(230.dp).clickable(enabled = !runtime.isPaused) {
                if (phase == "GO") {
                    val rt = (System.currentTimeMillis() - goAt).coerceAtLeast(80L)
                    runtime.playCorrect()
                    val next = rts + rt
                    rts = next
                    if (next.size >= total) {
                        val avg = next.average().toLong()
                        val score = ((800 - avg).coerceAtLeast(80) * 1.1).toInt()
                        runtime.finish(GameFinishPayload(score, total, total, avg))
                    } else round++
                } else if (phase == "WAIT") {
                    runtime.playIncorrect()
                    phase = "EARLY"
                } else {
                    round++
                }
            },
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = if (phase == "GO") "TAP!" else if (phase == "EARLY") "Tap to retry" else "…",
                    style = MaterialTheme.typography.displayMedium,
                    color = if (phase == "GO") Color(0xFF0B1120) else MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

// 42. TAP RUSH — Hit hopping glowing target across 4x4 arena
@Composable
private fun TapRushGame(runtime: GameRuntime, seed: Int) {
    val totalTargets = 10 + runtime.difficulty.level * 3
    var hit by remember(seed) { mutableIntStateOf(0) }
    var targetCell by remember(seed) { mutableIntStateOf(Random(seed).nextInt(16)) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var lastHitAt by remember(seed) { mutableLongStateOf(System.currentTimeMillis()) }
    var totalRt by remember(seed) { mutableLongStateOf(0L) }

    LaunchedEffect(hit) { runtime.updateHud(score, "$hit/$totalTargets", hit.toFloat() / totalTargets) }

    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        GamePromptCard(title = runtime.t("Tap Every Glowing Node", "हर चमकते बिंदु को टैप करें"), accent = runtime.game.category.accent)
        Column(Modifier.fillMaxWidth().widthIn(max = 350.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for (r in 0 until 4) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (c in 0 until 4) {
                        val idx = r * 4 + c
                        val active = idx == targetCell
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (active) runtime.game.category.accent else MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier.weight(1f).aspectRatio(1f).clickable(enabled = !runtime.isPaused) {
                                if (active) {
                                    val now = System.currentTimeMillis()
                                    val rt = (now - lastHitAt).coerceAtLeast(100L)
                                    totalRt += rt
                                    lastHitAt = now
                                    runtime.playTap()
                                    val nextHit = hit + 1
                                    hit = nextHit
                                    score += ((1200 - rt.coerceAtMost(1000)) / 10).toInt() + 20
                                    if (nextHit >= totalTargets) {
                                        runtime.finish(GameFinishPayload(score, totalTargets, totalTargets, totalRt / totalTargets))
                                    } else {
                                        targetCell = (0..15).filter { it != targetCell }.random(Random(seed + nextHit * 31))
                                    }
                                }
                            },
                        ) {
                            if (active) Box(contentAlignment = Alignment.Center) { Text("◉", fontSize = 28.sp, color = Color(0xFF0B1120)) }
                        }
                    }
                }
            }
        }
    }
}

// 43. COLOR REACTION — Match live color banner rapidly
@Composable
private fun ColorReactionGame(runtime: GameRuntime, seed: Int) {
    val colors = listOf("Sky" to Color(0xFF38BDF8), "Violet" to Color(0xFFA78BFA), "Emerald" to Color(0xFF10B981), "Amber" to Color(0xFFF59E0B))
    val total = 10
    var round by remember(seed) { mutableIntStateOf(1) }
    var target by remember(seed) { mutableIntStateOf(0) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var correct by remember(seed) { mutableIntStateOf(0) }
    LaunchedEffect(round, seed) {
        target = Random(seed * 19 + round * 41).nextInt(4)
        runtime.updateHud(score, "$round/$total", (round - 1f) / total)
    }
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Surface(shape = RoundedCornerShape(24.dp), color = colors[target].second, modifier = Modifier.fillMaxWidth().height(120.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Text(runtime.t("Match This Color!", "इस रंग से मिलाएँ!"), style = MaterialTheme.typography.headlineSmall, color = Color(0xFF0B1120))
            }
        }
        OptionButtonGrid(colors.map { it.first }) { idx ->
            if (idx == target) { runtime.playCorrect(); correct++; score += 60 }
            else runtime.playIncorrect()
            if (round >= total) runtime.finish(GameFinishPayload(score, correct, total))
            else round++
        }
    }
}

// 44. FAST MATCH — Does current symbol match previous symbol?
@Composable
private fun FastMatchGame(runtime: GameRuntime, seed: Int) {
    val symbols = listOf("◈", "⬡", "✦", "△", "◆")
    val total = 12
    var round by remember(seed) { mutableIntStateOf(1) }
    var prev by remember(seed) { mutableStateOf(symbols[0]) }
    var curr by remember(seed) { mutableStateOf(symbols[0]) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var correct by remember(seed) { mutableIntStateOf(0) }

    LaunchedEffect(round, seed) {
        val rng = Random(seed * 43 + round * 17)
        if (round == 1) { prev = symbols.random(rng); curr = symbols.random(rng) }
        runtime.updateHud(score, "$round/$total", (round - 1f) / total)
    }

    fun answer(same: Boolean) {
        val actual = prev == curr
        if (same == actual) { runtime.playCorrect(); correct++; score += 55 }
        else runtime.playIncorrect()
        if (round >= total) {
            runtime.finish(GameFinishPayload(score, correct, total))
        } else {
            prev = curr
            val rng = Random(seed * 71 + round * 29)
            curr = if (rng.nextFloat() < 0.45f) prev else symbols.filter { it != prev }.random(rng)
            round++
        }
    }

    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(24.dp)) {
        GamePromptCard(title = runtime.t("Same as previous symbol?", "क्या पिछला प्रतीक समान था?"), accent = runtime.game.category.accent) {
            Text(curr, fontSize = 68.sp, color = runtime.game.category.accent)
        }
        OptionButtonGrid(listOf(runtime.t("NO  (≠)", "नहीं (≠)"), runtime.t("YES  (=)", "हाँ (=)"))) { idx ->
            answer(idx == 1)
        }
    }
}

// 45. NUMBER FLASH — Briefly flashed 2–4 digit number recall
@Composable
private fun NumberFlashGame(runtime: GameRuntime, seed: Int) {
    val total = 6
    var round by remember(seed) { mutableIntStateOf(1) }
    var showing by remember(seed) { mutableStateOf(true) }
    var number by remember(seed) { mutableIntStateOf(0) }
    var opts by remember(seed) { mutableStateOf(listOf<Int>()) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var correct by remember(seed) { mutableIntStateOf(0) }

    LaunchedEffect(round, seed) {
        showing = true
        val rng = Random(seed * 61 + round * 31)
        val n = when (runtime.difficulty.level) {
            1 -> rng.nextInt(10, 99)
            2 -> rng.nextInt(100, 999)
            else -> rng.nextInt(1000, 9999)
        }
        number = n
        opts = listOf(n, n + 10, n - 7, n + 3).distinct().take(4).shuffled(rng)
        runtime.updateHud(score, "$round/$total", (round - 1f) / total)
        delay((650L - runtime.difficulty.level * 100L).coerceAtLeast(280L))
        showing = false
    }

    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(24.dp)) {
        GamePromptCard(title = if (showing) runtime.t("Focus!", "ध्यान दें!") else runtime.t("What flashed?", "कौन सी संख्या चमकी?"), accent = runtime.game.category.accent) {
            Text(if (showing) number.toString() else "???", style = MaterialTheme.typography.displayLarge, color = runtime.game.category.accent)
        }
        if (!showing) {
            OptionButtonGrid(opts.map { it.toString() }) { idx ->
                if (opts[idx] == number) { runtime.playCorrect(); correct++; score += 80 }
                else runtime.playIncorrect()
                if (round >= total) runtime.finish(GameFinishPayload(score, correct, total))
                else round++
            }
        }
    }
}

// 46. QUICK DECISION — Rapid Even/Odd classification
@Composable
private fun QuickDecisionGame(runtime: GameRuntime, seed: Int) {
    val total = 12
    var round by remember(seed) { mutableIntStateOf(1) }
    var value by remember(seed) { mutableIntStateOf(12) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var correct by remember(seed) { mutableIntStateOf(0) }
    LaunchedEffect(round, seed) {
        value = Random(seed * 37 + round * 19).nextInt(11, 200 + runtime.difficulty.level * 100)
        runtime.updateHud(score, "$round/$total", (round - 1f) / total)
    }
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(24.dp)) {
        GamePromptCard(title = runtime.t("Even or Odd?", "सम या विषम?"), accent = runtime.game.category.accent) {
            Text(value.toString(), style = MaterialTheme.typography.displayLarge, color = runtime.game.category.accent)
        }
        OptionButtonGrid(listOf(runtime.t("EVEN", "सम"), runtime.t("ODD", "विषम"))) { idx ->
            val isEven = value % 2 == 0
            if ((idx == 0) == isEven) { runtime.playCorrect(); correct++; score += 50 }
            else runtime.playIncorrect()
            if (round >= total) runtime.finish(GameFinishPayload(score, correct, total))
            else round++
        }
    }
}

// 47. REFLEX MASTER — Tap cyan orb, dodge rose hazard orb
@Composable
private fun ReflexMasterGame(runtime: GameRuntime, seed: Int) {
    val totalTicks = 12
    var tick by remember(seed) { mutableIntStateOf(0) }
    var cell by remember(seed) { mutableIntStateOf(0) }
    var isHazard by remember(seed) { mutableStateOf(false) }
    var tapped by remember(seed) { mutableStateOf(false) }
    var hits by remember(seed) { mutableIntStateOf(0) }
    var fouls by remember(seed) { mutableIntStateOf(0) }

    LaunchedEffect(seed) {
        val rng = Random(seed * 53 + runtime.difficulty.level)
        for (i in 1..totalTicks) {
            while (runtime.isPaused) delay(100)
            tick = i; tapped = false
            cell = rng.nextInt(9)
            isHazard = rng.nextFloat() < 0.35f
            runtime.updateHud((hits * 45 - fouls * 25).coerceAtLeast(0), "$i/$totalTicks", i.toFloat() / totalTicks)
            delay((1050L - runtime.difficulty.level * 120L).coerceAtLeast(580L))
        }
        runtime.finish(GameFinishPayload((hits * 50 - fouls * 25).coerceAtLeast(20), hits.coerceAtLeast(1), totalTicks))
    }

    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        GamePromptCard(title = runtime.t("Tap BLUE, Dodge RED!", "नीले पर टैप करें, लाल से बचें!"), subtitle = "Hits: $hits · Fouls: $fouls", accent = runtime.game.category.accent)
        Column(Modifier.fillMaxWidth().widthIn(max = 330.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for (r in 0 until 3) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (c in 0 until 3) {
                        val idx = r * 3 + c
                        val active = idx == cell && tick > 0 && !tapped
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = if (active) { if (isHazard) RoseError else Color(0xFF38BDF8) } else MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier.weight(1f).aspectRatio(1f).clickable(enabled = active && !runtime.isPaused) {
                                tapped = true
                                if (isHazard) { runtime.playIncorrect(); fouls++ }
                                else { runtime.playCorrect(); hits++ }
                            },
                        ) {
                            if (active) Box(contentAlignment = Alignment.Center) { Text(if (isHazard) "✕" else "◉", fontSize = 28.sp, color = Color(0xFF0B1120)) }
                        }
                    }
                }
            }
        }
    }
}

// 48. RAPID SORTING — Sort items into Nature vs Tech bins
@Composable
private fun RapidSortingGame(runtime: GameRuntime, seed: Int) {
    val nature = listOf("Leaf", "River", "Cloud", "Pine", "Coral", "Rain")
    val tech = listOf("Chip", "Laser", "Radar", "Pixel", "Fiber", "Drone")
    val items = remember(seed) {
        val rng = Random(seed * 67)
        (nature.map { it to 0 } + tech.map { it to 1 }).shuffled(rng).take(10)
    }
    var round by remember(seed) { mutableIntStateOf(0) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var correct by remember(seed) { mutableIntStateOf(0) }
    LaunchedEffect(round) { runtime.updateHud(score, "${round + 1}/${items.size}", round.toFloat() / items.size) }

    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(24.dp)) {
        GamePromptCard(title = runtime.t("Sort the Item", "सही श्रेणी में भेजें"), accent = runtime.game.category.accent) {
            Text(items[round].first, style = MaterialTheme.typography.displayMedium, color = runtime.game.category.accent)
        }
        OptionButtonGrid(listOf(runtime.t("← NATURE", "← प्रकृति"), runtime.t("TECH →", "तकनीक →"))) { idx ->
            if (idx == items[round].second) { runtime.playCorrect(); correct++; score += 60 }
            else runtime.playIncorrect()
            if (round + 1 >= items.size) runtime.finish(GameFinishPayload(score, correct, items.size))
            else round++
        }
    }
}

// 49. GO NO-GO — Impulse control test
@Composable
private fun GoNoGoGame(runtime: GameRuntime, seed: Int) {
    val total = 10
    var round by remember(seed) { mutableIntStateOf(0) }
    var isGo by remember(seed) { mutableStateOf(true) }
    var responded by remember(seed) { mutableStateOf(false) }
    var correct by remember(seed) { mutableIntStateOf(0) }
    var score by remember(seed) { mutableIntStateOf(0) }

    LaunchedEffect(seed) {
        val rng = Random(seed * 101 + runtime.difficulty.level)
        for (i in 1..total) {
            while (runtime.isPaused) delay(100)
            round = i; responded = false
            isGo = rng.nextFloat() < 0.65f
            runtime.updateHud(score, "$i/$total", i.toFloat() / total)
            delay((1250L - runtime.difficulty.level * 140L).coerceAtLeast(650L))
            if (!responded && !isGo) { correct++; score += 60 }
        }
        runtime.finish(GameFinishPayload(score, correct, total))
    }

    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(24.dp)) {
        GamePromptCard(title = runtime.t("GO = Tap  ·  NO-GO = Hold Still", "GO = टैप करें · NO-GO = रुकें"), accent = if (isGo) EmeraldSuccess else RoseError)
        Surface(
            shape = if (isGo) CircleShape else RoundedCornerShape(24.dp),
            color = if (isGo) EmeraldSuccess else RoseError,
            modifier = Modifier.size(190.dp).clickable(enabled = !responded && round > 0 && !runtime.isPaused) {
                responded = true
                if (isGo) { runtime.playCorrect(); correct++; score += 65 }
                else { runtime.playIncorrect(); score = (score - 20).coerceAtLeast(0) }
            },
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(if (isGo) "GO" else "STOP", style = MaterialTheme.typography.displayMedium, color = Color(0xFF0B1120))
            }
        }
    }
}

// 50. SPEED SWITCH — Fast cue switching between <50 and >50
@Composable
private fun SpeedSwitchGame(runtime: GameRuntime, seed: Int) {
    val total = 12
    var round by remember(seed) { mutableIntStateOf(1) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var correct by remember(seed) { mutableIntStateOf(0) }
    val rng = remember(round, seed) { Random(seed * 89 + round * 13) }
    val askHighLow = remember(round, seed) { rng.nextBoolean() }
    val value = remember(round, seed) { rng.nextInt(10, 95).let { if (it == 50) 51 else it } }

    LaunchedEffect(round) { runtime.updateHud(score, "$round/$total", (round - 1f) / total) }
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp)) {
        GamePromptCard(title = if (askHighLow) runtime.t("Below or Above 50?", "50 से छोटा या बड़ा?") else runtime.t("Divisible by 3?", "क्या 3 से विभाज्य है?"), accent = runtime.game.category.accent) {
            StatusPill(if (askHighLow) "HIGH/LOW" else "DIV BY 3", runtime.game.category.accent)
            Text(value.toString(), style = MaterialTheme.typography.displayLarge)
        }
        OptionButtonGrid(
            if (askHighLow) listOf("< 50", "> 50") else listOf("NO", "YES")
        ) { idx ->
            val ok = if (askHighLow) (idx == 0) == (value < 50) else (idx == 1) == (value % 3 == 0)
            if (ok) { runtime.playCorrect(); correct++; score += 65 }
            else runtime.playIncorrect()
            if (round >= total) runtime.finish(GameFinishPayload(score, correct, total))
            else round++
        }
    }
}
