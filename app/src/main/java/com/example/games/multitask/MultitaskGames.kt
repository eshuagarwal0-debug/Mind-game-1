package com.example.games.multitask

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
fun MultitaskGameDispatcher(runtime: GameRuntime, seed: Int) {
    when (runtime.game.id) {
        81 -> DualNBackGame(runtime, seed)
        82 -> NumberAndColorGame(runtime, seed)
        83 -> ListenAndTapGame(runtime, seed)
        84 -> TrackMultipleObjectsGame(runtime, seed)
        85 -> DualTaskChallengeGame(runtime, seed)
        86 -> SequenceAndMathGame(runtime, seed)
        87 -> VisualAudioMatchGame(runtime, seed)
        88 -> TaskSwitchGame(runtime, seed)
        89 -> MemoryUnderPressureGame(runtime, seed)
        90 -> MultitaskMasterGame(runtime, seed)
        else -> DualNBackGame(runtime, seed)
    }
}

// 81. DUAL N-BACK — Position + Letter matching N steps ago
@Composable
private fun DualNBackGame(runtime: GameRuntime, seed: Int) {
    val n = if (runtime.difficulty.level <= 2) 1 else 2
    val totalTrials = 8 + runtime.difficulty.level * 2
    val letters = listOf("C", "H", "K", "L", "Q", "R")
    var trial by remember(seed) { mutableIntStateOf(0) }
    var posHistory by remember(seed) { mutableStateOf(listOf<Int>()) }
    var letHistory by remember(seed) { mutableStateOf(listOf<String>()) }
    var pressedPos by remember(seed) { mutableStateOf(false) }
    var pressedLet by remember(seed) { mutableStateOf(false) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var correct by remember(seed) { mutableIntStateOf(0) }

    LaunchedEffect(seed) {
        val rng = Random(seed * 47 + runtime.difficulty.level)
        val pHist = mutableListOf<Int>()
        val lHist = mutableListOf<String>()
        for (i in 0 until totalTrials) {
            while (runtime.isPaused) delay(100)
            pressedPos = false; pressedLet = false
            val nextPos = if (i >= n && rng.nextFloat() < 0.35f) pHist[i - n] else rng.nextInt(9)
            val nextLet = if (i >= n && rng.nextFloat() < 0.35f) lHist[i - n] else letters.random(rng)
            pHist.add(nextPos); lHist.add(nextLet)
            posHistory = pHist.toList(); letHistory = lHist.toList()
            trial = i + 1
            runtime.updateHud(score, "${i + 1}/$totalTrials", (i + 1f) / totalTrials)
            delay(2000L)
            if (i >= n) {
                val posMatch = pHist[i] == pHist[i - n]
                val letMatch = lHist[i] == lHist[i - n]
                if (pressedPos == posMatch) { correct++; score += 30 }
                if (pressedLet == letMatch) { correct++; score += 30 }
            }
        }
        val checks = ((totalTrials - n) * 2).coerceAtLeast(1)
        runtime.finish(GameFinishPayload(score, correct.coerceAtLeast(1), checks))
    }

    val curPos = posHistory.lastOrNull() ?: -1
    val curLet = letHistory.lastOrNull() ?: ""
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
        GamePromptCard(title = runtime.t("Dual $n-Back", "ड्यूअल $n-बैक"), subtitle = runtime.t("Match Position or Letter from $n step(s) ago", "$n कदम पहले की स्थिति या अक्षर मिलाएँ"), accent = runtime.game.category.accent)
        Column(Modifier.width(230.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            for (r in 0 until 3) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (c in 0 until 3) {
                        val idx = r * 3 + c
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (idx == curPos) runtime.game.category.accent else MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.weight(1f).aspectRatio(1f),
                        ) {
                            if (idx == curPos) Box(contentAlignment = Alignment.Center) {
                                Text(curLet, style = MaterialTheme.typography.headlineSmall, color = Color(0xFF0B1120))
                            }
                        }
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = { runtime.playTap(); pressedPos = true },
                enabled = !pressedPos && trial > n,
                colors = ButtonDefaults.buttonColors(containerColor = if (pressedPos) EmeraldSuccess else MaterialTheme.colorScheme.primary),
                modifier = Modifier.weight(1f).height(52.dp),
            ) { Text(runtime.t("POS MATCH", "स्थिति समान")) }
            Button(
                onClick = { runtime.playTap(); pressedLet = true },
                enabled = !pressedLet && trial > n,
                colors = ButtonDefaults.buttonColors(containerColor = if (pressedLet) EmeraldSuccess else MaterialTheme.colorScheme.secondary),
                modifier = Modifier.weight(1f).height(52.dp),
            ) { Text(runtime.t("LETTER MATCH", "अक्षर समान")) }
        }
    }
}

// 82. NUMBER & COLOR — Check BOTH Even/Odd AND Cyan/Rose
@Composable
private fun NumberAndColorGame(runtime: GameRuntime, seed: Int) {
    val total = 10
    var round by remember(seed) { mutableIntStateOf(1) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var correct by remember(seed) { mutableIntStateOf(0) }
    val rng = remember(round, seed) { Random(seed * 31 + round * 19) }
    val num = remember(round, seed) { rng.nextInt(1, 50) }
    val isCyan = remember(round, seed) { rng.nextBoolean() }
    val bothTrue = (num % 2 == 0) && isCyan

    LaunchedEffect(round) { runtime.updateHud(score, "$round/$total", (round - 1f) / total) }
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(22.dp)) {
        GamePromptCard(title = runtime.t("Is it EVEN  AND  CYAN?", "क्या यह सम और नीला दोनों है?"), accent = runtime.game.category.accent) {
            Box(Modifier.size(110.dp).clip(RoundedCornerShape(22.dp)).background(if (isCyan) Color(0xFF38BDF8) else Color(0xFFF43F5E)), contentAlignment = Alignment.Center) {
                Text(num.toString(), style = MaterialTheme.typography.displayMedium, color = Color(0xFF0B1120))
            }
        }
        OptionButtonGrid(listOf(runtime.t("NO", "नहीं"), runtime.t("YES (BOTH)", "हाँ (दोनों)"))) { idx ->
            if ((idx == 1) == bothTrue) { runtime.playCorrect(); correct++; score += 70 }
            else runtime.playIncorrect()
            if (round >= total) runtime.finish(GameFinishPayload(score, correct, total))
            else round++
        }
    }
}

// 83. LISTEN & TAP — Identify Low / Mid / High tone pitch
@Composable
private fun ListenAndTapGame(runtime: GameRuntime, seed: Int) {
    val freqs = listOf(220.0, 440.0, 784.0)
    val labels = listOf("LOW", "MID", "HIGH")
    val total = 6
    var round by remember(seed) { mutableIntStateOf(1) }
    var target by remember(seed) { mutableIntStateOf(0) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var correct by remember(seed) { mutableIntStateOf(0) }
    LaunchedEffect(round, seed) {
        target = Random(seed * 53 + round * 13).nextInt(3)
        runtime.updateHud(score, "$round/$total", (round - 1f) / total)
        delay(250)
        runtime.playNote(freqs[target], 320)
    }
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp)) {
        GamePromptCard(title = runtime.t("Pitch Height?", "स्वर की ऊँचाई?"), subtitle = runtime.t("Listen carefully or replay", "ध्यान से सुनें"), accent = runtime.game.category.accent) {
            Row(Modifier.height(48.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Bottom) {
                Box(Modifier.width(20.dp).height(18.dp + (target * 14).dp).background(runtime.game.category.accent, RoundedCornerShape(6.dp)))
            }
            OutlinedButton(onClick = { runtime.playNote(freqs[target], 320) }) { Text("♪ Replay Tone") }
        }
        OptionButtonGrid(labels, columns = 3) { idx ->
            if (idx == target) { runtime.playCorrect(); correct++; score += 90 }
            else runtime.playIncorrect()
            if (round >= total) runtime.finish(GameFinishPayload(score, correct, total))
            else round++
        }
    }
}

// 84. TRACK MULTIPLE OBJECTS — Remember highlighted cells after brief shuffle flicker
@Composable
private fun TrackMultipleObjectsGame(runtime: GameRuntime, seed: Int) {
    val size = 3
    val count = if (runtime.difficulty.level <= 2) 3 else 4
    val totalRounds = 4
    var round by remember(seed) { mutableIntStateOf(1) }
    var targets by remember(seed) { mutableStateOf(setOf<Int>()) }
    var picked by remember(seed) { mutableStateOf(setOf<Int>()) }
    var stage by remember(seed) { mutableStateOf("SHOW") } // SHOW, TRACK, PICK
    var score by remember(seed) { mutableIntStateOf(0) }
    var correct by remember(seed) { mutableIntStateOf(0) }

    LaunchedEffect(round, seed) {
        picked = emptySet(); stage = "SHOW"
        val rng = Random(seed * 71 + round * 29)
        targets = (0 until size * size).shuffled(rng).take(count).toSet()
        runtime.updateHud(score, "$round/$totalRounds", (round - 1f) / totalRounds)
        delay(1500)
        stage = "TRACK"
        delay(1000)
        stage = "PICK"
    }

    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        GamePromptCard(
            title = when (stage) {
                "SHOW" -> runtime.t("Track the $count Glowing Orbs", "$count चमकते गोलों को ट्रैक करें")
                "TRACK" -> runtime.t("Hold their positions…", "उनकी स्थिति याद रखें…")
                else -> runtime.t("Tap all $count Original Orbs", "सभी $count मूल गोले चुनें")
            },
            accent = runtime.game.category.accent,
        )
        Column(Modifier.width(260.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            for (r in 0 until size) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    for (c in 0 until size) {
                        val idx = r * size + c
                        val lit = (stage == "SHOW" && idx in targets) || (stage == "PICK" && idx in picked)
                        Surface(
                            shape = CircleShape,
                            color = if (lit) runtime.game.category.accent else MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(1.5.dp, if (lit) Color.White else MaterialTheme.colorScheme.outline),
                            modifier = Modifier.weight(1f).aspectRatio(1f).clickable(enabled = stage == "PICK") {
                                runtime.playTap()
                                val next = if (idx in picked) picked - idx else picked + idx
                                picked = next
                                if (next.size == count) {
                                    if (next == targets) { runtime.playCorrect(); correct++; score += 130 }
                                    else runtime.playIncorrect()
                                    if (round >= totalRounds) runtime.finish(GameFinishPayload(score, correct, totalRounds))
                                    else round++
                                }
                            },
                        ) {}
                    }
                }
            }
        }
    }
}

// 85. DUAL TASK CHALLENGE — Solve quick math while keeping energy bar topped up
@Composable
private fun DualTaskChallengeGame(runtime: GameRuntime, seed: Int) {
    val total = 6
    var round by remember(seed) { mutableIntStateOf(1) }
    var bar by remember(seed) { mutableFloatStateOf(0.85f) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var correct by remember(seed) { mutableIntStateOf(0) }

    LaunchedEffect(seed) {
        while (round <= total) {
            while (runtime.isPaused) delay(100)
            delay(180)
            bar = (bar - 0.025f * (1f + runtime.difficulty.level * 0.15f)).coerceAtLeast(0f)
            if (bar <= 0f) {
                runtime.finish(GameFinishPayload(score, correct, total, completed = false))
                break
            }
        }
    }

    val (q, ans, opts) = remember(round, seed) {
        val rng = Random(seed * 41 + round * 17)
        val a = rng.nextInt(4, 18); val b = rng.nextInt(3, 15)
        val s = a + b
        Triple("$a + $b = ?", s, listOf(s, s + 2, s - 1, s + 4).distinct().take(4).shuffled(rng))
    }
    LaunchedEffect(round) { runtime.updateHud(score, "$round/$total", (round - 1f) / total) }

    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        GamePromptCard(title = runtime.t("Keep Bar Alive + Solve!", "बार भरते रहें और हल करें!"), accent = if (bar < 0.3f) RoseError else runtime.game.category.accent) {
            LinearProgressIndicator(progress = { bar }, modifier = Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(6.dp)), color = if (bar < 0.3f) RoseError else EmeraldSuccess)
            Spacer(Modifier.height(6.dp))
            Button(onClick = { runtime.playTap(); bar = (bar + 0.35f).coerceAtMost(1f) }) { Text(runtime.t("BOOST BAR +", "बार बढ़ाएँ +")) }
        }
        GamePromptCard(title = q, accent = runtime.game.category.accent)
        OptionButtonGrid(opts.map { it.toString() }) { idx ->
            if (opts[idx] == ans) { runtime.playCorrect(); correct++; score += 90 }
            else runtime.playIncorrect()
            if (round >= total) runtime.finish(GameFinishPayload(score, correct, total))
            else round++
        }
    }
}

// 86. SEQUENCE & MATH — Hold code, solve sum, recall code
@Composable
private fun SequenceAndMathGame(runtime: GameRuntime, seed: Int) {
    val total = 4
    var round by remember(seed) { mutableIntStateOf(1) }
    var phase by remember(seed) { mutableStateOf("MEM") } // MEM, MATH, RECALL
    var score by remember(seed) { mutableIntStateOf(0) }
    var correct by remember(seed) { mutableIntStateOf(0) }
    val rng = remember(round, seed) { Random(seed * 67 + round * 19) }
    val code = remember(round, seed) { "${rng.nextInt(10, 99)}${rng.nextInt(1, 9)}" }
    val a = remember(round, seed) { rng.nextInt(5, 19) }
    val b = remember(round, seed) { rng.nextInt(5, 19) }
    val sum = a + b
    val mathOpts = remember(round, seed) { listOf(sum, sum + 2, sum - 1, sum + 4).distinct().take(4).shuffled(rng) }
    val codeOpts = remember(round, seed) { listOf(code, (code.toInt() + 10).toString(), (code.toInt() - 7).toString(), (code.toInt() + 3).toString()).distinct().take(4).shuffled(rng) }

    LaunchedEffect(round, seed) {
        phase = "MEM"
        runtime.updateHud(score, "$round/$total", (round - 1f) / total)
        delay(2000)
        phase = "MATH"
    }

    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp)) {
        when (phase) {
            "MEM" -> GamePromptCard(title = runtime.t("Hold This Code:", "यह कोड याद रखें:"), subtitle = code, accent = runtime.game.category.accent)
            "MATH" -> {
                GamePromptCard(title = runtime.t("Solve First:", "पहले यह हल करें:"), subtitle = "$a + $b = ?", accent = runtime.game.category.accent)
                OptionButtonGrid(mathOpts.map { it.toString() }) { idx ->
                    if (mathOpts[idx] == sum) { runtime.playCorrect(); score += 40 } else runtime.playIncorrect()
                    phase = "RECALL"
                }
            }
            else -> {
                GamePromptCard(title = runtime.t("Now Recall the Code!", "अब वह कोड बताएं!"), accent = runtime.game.category.accent)
                OptionButtonGrid(codeOpts) { idx ->
                    if (codeOpts[idx] == code) { runtime.playCorrect(); correct++; score += 110 } else runtime.playIncorrect()
                    if (round >= total) runtime.finish(GameFinishPayload(score, correct, total))
                    else round++
                }
            }
        }
    }
}

// 87. VISUAL AUDIO MATCH — Does pitch height match dot vertical position?
@Composable
private fun VisualAudioMatchGame(runtime: GameRuntime, seed: Int) {
    val total = 6
    var round by remember(seed) { mutableIntStateOf(1) }
    var dotHigh by remember(seed) { mutableStateOf(true) }
    var pitchHigh by remember(seed) { mutableStateOf(true) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var correct by remember(seed) { mutableIntStateOf(0) }
    LaunchedEffect(round, seed) {
        val rng = Random(seed * 73 + round * 17)
        dotHigh = rng.nextBoolean()
        pitchHigh = if (rng.nextFloat() < 0.5f) dotHigh else !dotHigh
        runtime.updateHud(score, "$round/$total", (round - 1f) / total)
        delay(220)
        runtime.playNote(if (pitchHigh) 660.0 else 220.0, 280)
    }
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp)) {
        GamePromptCard(title = runtime.t("Does Tone Match Dot Height?", "क्या स्वर और बिंदु की ऊँचाई समान है?"), accent = runtime.game.category.accent) {
            Box(Modifier.fillMaxWidth().height(110.dp), contentAlignment = if (dotHigh) Alignment.TopCenter else Alignment.BottomCenter) {
                Box(Modifier.size(32.dp).clip(CircleShape).background(runtime.game.category.accent))
            }
            OutlinedButton(onClick = { runtime.playNote(if (pitchHigh) 660.0 else 220.0, 280) }) { Text("♪ Replay") }
        }
        OptionButtonGrid(listOf(runtime.t("NO (Mismatch)", "नहीं"), runtime.t("YES (Match)", "हाँ"))) { idx ->
            val matches = dotHigh == pitchHigh
            if ((idx == 1) == matches) { runtime.playCorrect(); correct++; score += 85 }
            else runtime.playIncorrect()
            if (round >= total) runtime.finish(GameFinishPayload(score, correct, total))
            else round++
        }
    }
}

// 88. TASK SWITCH — Alternating top/bottom rule lane
@Composable
private fun TaskSwitchGame(runtime: GameRuntime, seed: Int) {
    val total = 10
    var round by remember(seed) { mutableIntStateOf(1) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var correct by remember(seed) { mutableIntStateOf(0) }
    val topLane = (round + seed) % 2 == 0
    val num = remember(round, seed) { Random(seed * 37 + round * 13).nextInt(1, 100) }
    LaunchedEffect(round) { runtime.updateHud(score, "$round/$total", (round - 1f) / total) }

    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Surface(shape = RoundedCornerShape(16.dp), color = if (topLane) runtime.game.category.accent.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceContainer, border = BorderStroke(1.5.dp, if (topLane) runtime.game.category.accent else MaterialTheme.colorScheme.outlineVariant), modifier = Modifier.fillMaxWidth()) {
            Box(Modifier.padding(16.dp), contentAlignment = Alignment.Center) { Text("TOP: ODD or EVEN  →  ${if (topLane) num else "—"}", style = MaterialTheme.typography.titleLarge) }
        }
        Surface(shape = RoundedCornerShape(16.dp), color = if (!topLane) EmeraldSuccess.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceContainer, border = BorderStroke(1.5.dp, if (!topLane) EmeraldSuccess else MaterialTheme.colorScheme.outlineVariant), modifier = Modifier.fillMaxWidth()) {
            Box(Modifier.padding(16.dp), contentAlignment = Alignment.Center) { Text("BOTTOM: <50 or ≥50  →  ${if (!topLane) num else "—"}", style = MaterialTheme.typography.titleLarge) }
        }
        OptionButtonGrid(if (topLane) listOf("ODD", "EVEN") else listOf("< 50", "≥ 50")) { idx ->
            val ok = if (topLane) (idx == 1) == (num % 2 == 0) else (idx == 1) == (num >= 50)
            if (ok) { runtime.playCorrect(); correct++; score += 70 } else runtime.playIncorrect()
            if (round >= total) runtime.finish(GameFinishPayload(score, correct, total))
            else round++
        }
    }
}

// 89. MEMORY UNDER PRESSURE — Timed digit recall with distraction badges
@Composable
private fun MemoryUnderPressureGame(runtime: GameRuntime, seed: Int) {
    val total = 5
    var round by remember(seed) { mutableIntStateOf(1) }
    var showing by remember(seed) { mutableStateOf(true) }
    var timeLeft by remember(seed) { mutableFloatStateOf(1f) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var correct by remember(seed) { mutableIntStateOf(0) }
    val rng = remember(round, seed) { Random(seed * 97 + round * 31) }
    val target = remember(round, seed) { rng.nextInt(100, 999) }
    val opts = remember(round, seed) { listOf(target, target + 10, target - 9, target + 21).distinct().take(4).shuffled(rng) }

    LaunchedEffect(round, seed) {
        showing = true; timeLeft = 1f
        runtime.updateHud(score, "$round/$total", (round - 1f) / total)
        delay(950L)
        showing = false
        while (timeLeft > 0f) {
            while (runtime.isPaused) delay(100)
            delay(100)
            timeLeft = (timeLeft - 0.03f).coerceAtLeast(0f)
        }
    }
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(18.dp)) {
        GamePromptCard(title = if (showing) runtime.t("Memorize FAST!", "जल्दी याद करें!") else runtime.t("Select the Number!", "संख्या चुनें!"), accent = if (timeLeft < 0.3f) RoseError else runtime.game.category.accent) {
            if (showing) {
                Text(target.toString(), style = MaterialTheme.typography.displayLarge, color = runtime.game.category.accent)
            } else {
                StatusPill("Distraction: ${rng.nextInt(10, 99)} · ${rng.nextInt(10, 99)}", RoseError)
                LinearProgressIndicator(progress = { timeLeft }, modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)), color = if (timeLeft < 0.3f) RoseError else runtime.game.category.accent)
            }
        }
        if (!showing) {
            OptionButtonGrid(opts.map { it.toString() }) { idx ->
                if (opts[idx] == target && timeLeft > 0f) { runtime.playCorrect(); correct++; score += 100 }
                else runtime.playIncorrect()
                if (round >= total) runtime.finish(GameFinishPayload(score, correct, total))
                else round++
            }
        }
    }
}

// 90. MULTITASK MASTER — Mix of dual tasks
@Composable
private fun MultitaskMasterGame(runtime: GameRuntime, seed: Int) {
    when (seed % 3) {
        0 -> NumberAndColorGame(runtime, seed + 7)
        1 -> TaskSwitchGame(runtime, seed + 19)
        else -> SequenceAndMathGame(runtime, seed + 29)
    }
}
