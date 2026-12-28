package com.example.games.memory

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.model.Difficulty
import com.example.games.engine.GameFinishPayload
import com.example.games.engine.GamePromptCard
import com.example.games.engine.GameRuntime
import com.example.games.engine.NumberPad
import com.example.games.engine.OptionButtonGrid
import com.example.games.engine.StatusPill
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.RoseError
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
fun MemoryGameDispatcher(runtime: GameRuntime, seed: Int) {
    when (runtime.game.id) {
        1 -> MemoryCardsGame(runtime, seed)
        2 -> SequenceRecallGame(runtime, seed)
        3 -> NumberMemoryGame(runtime, seed)
        4 -> PatternMemoryGame(runtime, seed)
        5 -> FaceRecallGame(runtime, seed)
        6 -> WordRecallGame(runtime, seed)
        7 -> ObjectRecallGame(runtime, seed)
        8 -> GridMemoryGame(runtime, seed)
        9 -> AudioMemoryGame(runtime, seed)
        10 -> DualMemoryGame(runtime, seed)
        else -> MemoryCardsGame(runtime, seed)
    }
}

// 1. MEMORY CARDS — Flip and match pairs
@Composable
private fun MemoryCardsGame(runtime: GameRuntime, seed: Int) {
    val pairCount = when (runtime.difficulty) {
        Difficulty.EASY -> 4
        Difficulty.MEDIUM -> 6
        Difficulty.HARD -> 8
        Difficulty.EXPERT -> 10
    }
    val cols = if (pairCount <= 4) 2 else 4
    val symbols = remember { listOf("◈", "⬡", "✦", "◉", "△", "❖", "◐", "⬢", "◆", "★", "⟁", "◎") }
    val deck = remember(seed, runtime.difficulty) {
        val rng = Random(seed * 97 + runtime.difficulty.level)
        val picks = symbols.shuffled(rng).take(pairCount)
        (picks + picks).shuffled(rng)
    }
    var matched by remember(seed) { mutableStateOf(setOf<Int>()) }
    var flipped by remember(seed) { mutableStateOf(listOf<Int>()) }
    var moves by remember(seed) { mutableIntStateOf(0) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var locked by remember(seed) { mutableStateOf(false) }

    LaunchedEffect(moves, matched.size) {
        runtime.updateHud(score, "${matched.size / 2}/$pairCount", matched.size.toFloat() / deck.size)
    }

    LaunchedEffect(flipped) {
        if (flipped.size == 2) {
            locked = true
            delay(480)
            val (a, b) = flipped
            if (deck[a] == deck[b]) {
                runtime.playCorrect()
                matched = matched + a + b
                score += (40 * runtime.difficulty.xpMultiplier).toInt()
                if (matched.size == deck.size) {
                    val efficiency = (pairCount.toFloat() / moves.coerceAtLeast(pairCount)).coerceIn(0.25f, 1f)
                    runtime.finish(GameFinishPayload(score + (efficiency * 100).toInt(), (efficiency * pairCount).toInt().coerceAtLeast(1), pairCount))
                }
            } else {
                runtime.playIncorrect()
            }
            flipped = emptyList()
            locked = false
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        GamePromptCard(
            title = runtime.t("Match All Pairs", "सभी जोड़े मिलाएँ"),
            subtitle = runtime.t("Moves: $moves", "चालें: $moves"),
            accent = runtime.game.category.accent,
        )
        deck.chunked(cols).forEachIndexed { r, row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEachIndexed { c, sym ->
                    val idx = r * cols + c
                    val isOpen = idx in matched || idx in flipped
                    val bg by animateColorAsState(
                        when {
                            idx in matched -> EmeraldSuccess.copy(alpha = 0.22f)
                            idx in flipped -> runtime.game.category.accent.copy(alpha = 0.25f)
                            else -> MaterialTheme.colorScheme.surfaceContainerHigh
                        }, label = "card_bg"
                    )
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = bg,
                        border = BorderStroke(1.2.dp, if (idx in matched) EmeraldSuccess else if (idx in flipped) runtime.game.category.accent else MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(if (cols == 2) 1.35f else 0.92f)
                            .clickable(enabled = !locked && !isOpen && !runtime.isPaused) {
                                runtime.playTap()
                                flipped = flipped + idx
                                if (flipped.size == 2) moves++
                            },
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = if (isOpen) sym else "?",
                                fontSize = if (cols == 2) 34.sp else 26.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isOpen) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

// 2. SEQUENCE RECALL — Simon-style flashing tile order
@Composable
private fun SequenceRecallGame(runtime: GameRuntime, seed: Int) {
    val gridSize = if (runtime.difficulty.level >= 3) 4 else 3
    val rounds = 4 + runtime.difficulty.level
    var round by remember(seed) { mutableIntStateOf(1) }
    var sequence by remember(seed) { mutableStateOf(listOf<Int>()) }
    var userInput by remember(seed) { mutableStateOf(listOf<Int>()) }
    var activeTile by remember(seed) { mutableIntStateOf(-1) }
    var showing by remember(seed) { mutableStateOf(true) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var correctRounds by remember(seed) { mutableIntStateOf(0) }

    LaunchedEffect(round, seed) {
        showing = true
        userInput = emptyList()
        val len = 2 + round + (runtime.difficulty.level - 1)
        val rng = Random(seed * 131 + round * 37)
        val seq = List(len) { rng.nextInt(gridSize * gridSize) }
        sequence = seq
        runtime.updateHud(score, "$round/$rounds", (round - 1f) / rounds)
        delay(450)
        for (tile in seq) {
            while (runtime.isPaused) delay(100)
            activeTile = tile
            runtime.playNote(360.0 + tile * 32.0, 180)
            delay((440L - runtime.difficulty.level * 55L).coerceAtLeast(210L))
            activeTile = -1
            delay(170)
        }
        showing = false
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        GamePromptCard(
            title = if (showing) runtime.t("Watch the Sequence", "क्रम ध्यान से देखें") else runtime.t("Repeat in Exact Order", "उसी क्रम में टैप करें"),
            subtitle = "${userInput.size} / ${sequence.size}",
            accent = runtime.game.category.accent,
        )
        Column(
            modifier = Modifier.fillMaxWidth().widthIn(max = 360.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            for (r in 0 until gridSize) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    for (c in 0 until gridSize) {
                        val idx = r * gridSize + c
                        val lit = activeTile == idx
                        val bg by animateColorAsState(
                            if (lit) runtime.game.category.accent else MaterialTheme.colorScheme.surfaceContainerHigh,
                            label = "seq_tile"
                        )
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = bg,
                            border = BorderStroke(1.2.dp, if (lit) Color.White else MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clickable(enabled = !showing && !runtime.isPaused) {
                                    activeTile = idx
                                    runtime.playNote(360.0 + idx * 32.0, 120)
                                    val expected = sequence.getOrNull(userInput.size)
                                    if (expected == idx) {
                                        val next = userInput + idx
                                        userInput = next
                                        if (next.size == sequence.size) {
                                            runtime.playCorrect()
                                            score += sequence.size * 25
                                            correctRounds++
                                            if (round >= rounds) {
                                                runtime.finish(GameFinishPayload(score, correctRounds, rounds))
                                            } else {
                                                round++
                                            }
                                        }
                                    } else {
                                        runtime.playIncorrect()
                                        if (round >= rounds) {
                                            runtime.finish(GameFinishPayload(score, correctRounds, rounds))
                                        } else {
                                            round++
                                        }
                                    }
                                },
                        ) {}
                    }
                }
            }
        }
    }
}

// 3. NUMBER MEMORY — Flashed digits typed via NumberPad
@Composable
private fun NumberMemoryGame(runtime: GameRuntime, seed: Int) {
    val totalRounds = 5
    var round by remember(seed) { mutableIntStateOf(1) }
    var target by remember(seed) { mutableStateOf("") }
    var input by remember(seed) { mutableStateOf("") }
    var revealing by remember(seed) { mutableStateOf(true) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var correct by remember(seed) { mutableIntStateOf(0) }

    LaunchedEffect(round, seed) {
        revealing = true
        input = ""
        val digits = 3 + runtime.difficulty.level + (round - 1) / 2
        val rng = Random(seed * 71 + round * 19)
        target = buildString { repeat(digits) { append(rng.nextInt(if (it == 0) 1 else 0, 10)) } }
        runtime.updateHud(score, "$round/$totalRounds", (round - 1f) / totalRounds)
        delay((1200L + digits * 240L - runtime.difficulty.level * 120L).coerceAtLeast(900L))
        revealing = false
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        GamePromptCard(
            title = if (revealing) runtime.t("Memorize Number", "संख्या याद रखें") else runtime.t("Enter the Number", "संख्या दर्ज करें"),
            subtitle = "${target.length} ${runtime.t("digits", "अंक")}",
            accent = runtime.game.category.accent,
        ) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = if (revealing) target else input.ifEmpty { "•".repeat(target.length) },
                style = MaterialTheme.typography.displayMedium.copy(letterSpacing = 4.sp),
                color = if (revealing) runtime.game.category.accent else MaterialTheme.colorScheme.onSurface,
            )
        }
        if (!revealing) {
            NumberPad(
                onDigit = { if (input.length < target.length + 2) { runtime.playTap(); input += it } },
                onDelete = { if (input.isNotEmpty()) { runtime.playTap(); input = input.dropLast(1) } },
                onSubmit = {
                    if (input == target) {
                        runtime.playCorrect()
                        correct++
                        score += target.length * 30
                    } else {
                        runtime.playIncorrect()
                    }
                    if (round >= totalRounds) runtime.finish(GameFinishPayload(score, correct, totalRounds))
                    else round++
                },
                submitLabel = runtime.t("CHECK", "जाँचें"),
            )
        }
    }
}

// 4. PATTERN MEMORY — Recreate glowing cells on grid
@Composable
private fun PatternMemoryGame(runtime: GameRuntime, seed: Int) {
    val gridSize = when (runtime.difficulty) {
        Difficulty.EASY -> 3
        Difficulty.MEDIUM -> 4
        Difficulty.HARD -> 4
        Difficulty.EXPERT -> 5
    }
    val totalRounds = 5
    var round by remember(seed) { mutableIntStateOf(1) }
    var targetCells by remember(seed) { mutableStateOf(setOf<Int>()) }
    var pickedCells by remember(seed) { mutableStateOf(setOf<Int>()) }
    var revealing by remember(seed) { mutableStateOf(true) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var correct by remember(seed) { mutableIntStateOf(0) }

    LaunchedEffect(round, seed) {
        revealing = true
        pickedCells = emptySet()
        val count = (2 + runtime.difficulty.level + round / 2).coerceAtMost(gridSize * gridSize - 2)
        val rng = Random(seed * 211 + round * 43)
        targetCells = (0 until gridSize * gridSize).shuffled(rng).take(count).toSet()
        runtime.updateHud(score, "$round/$totalRounds", (round - 1f) / totalRounds)
        delay((1100L + count * 180L).coerceAtLeast(1200L))
        revealing = false
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        GamePromptCard(
            title = if (revealing) runtime.t("Memorize the Pattern", "पैटर्न याद रखें") else runtime.t("Recreate ${targetCells.size} Tiles", "${targetCells.size} खाने चुनें"),
            subtitle = "${pickedCells.size} / ${targetCells.size}",
            accent = runtime.game.category.accent,
        )
        Column(Modifier.fillMaxWidth().widthIn(max = 350.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for (r in 0 until gridSize) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (c in 0 until gridSize) {
                        val idx = r * gridSize + c
                        val isLit = (revealing && idx in targetCells) || (!revealing && idx in pickedCells)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isLit) runtime.game.category.accent else MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(1.dp, if (isLit) Color.White else MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clickable(enabled = !revealing && !runtime.isPaused) {
                                    runtime.playTap()
                                    pickedCells = if (idx in pickedCells) pickedCells - idx else pickedCells + idx
                                },
                        ) {}
                    }
                }
            }
        }
        if (!revealing) {
            Button(
                onClick = {
                    if (pickedCells == targetCells) {
                        runtime.playCorrect()
                        correct++
                        score += targetCells.size * 28
                    } else {
                        runtime.playIncorrect()
                    }
                    if (round >= totalRounds) runtime.finish(GameFinishPayload(score, correct, totalRounds))
                    else round++
                },
                modifier = Modifier.fillMaxWidth().widthIn(max = 350.dp).height(50.dp),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text(runtime.t("Submit Pattern", "पैटर्न जाँचें"))
            }
        }
    }
}

// 5. FACE RECALL — Match stylized portrait avatar + name
@Composable
private fun FaceRecallGame(runtime: GameRuntime, seed: Int) {
    val pool = remember {
        listOf(
            Triple("Aarav", "आरव", Color(0xFF38BDF8)) to "◡",
            Triple("Maya", "माया", Color(0xFFA78BFA)) to "◠",
            Triple("Kabir", "कबीर", Color(0xFF34D399)) to "‿",
            Triple("Elena", "एलेना", Color(0xFFF59E0B)) to "ᵕ",
            Triple("Rohan", "रोहन", Color(0xFFFB7185)) to "‿",
            Triple("Nila", "नीला", Color(0xFF22D3EE)) to "◡",
            Triple("Dev", "देव", Color(0xFF818CF8)) to "‿",
            Triple("Sia", "सिया", Color(0xFF2DD4BF)) to "ᵕ",
        )
    }
    val totalRounds = 4 + runtime.difficulty.level
    var round by remember(seed) { mutableIntStateOf(1) }
    var studying by remember(seed) { mutableStateOf(true) }
    var studyList by remember(seed) { mutableStateOf(listOf<Int>()) }
    var targetIdx by remember(seed) { mutableIntStateOf(0) }
    var options by remember(seed) { mutableStateOf(listOf<Int>()) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var correct by remember(seed) { mutableIntStateOf(0) }

    LaunchedEffect(round, seed) {
        studying = true
        val rng = Random(seed * 313 + round * 23)
        val count = (2 + runtime.difficulty.level).coerceAtMost(5)
        val picks = pool.indices.toList().shuffled(rng).take(count)
        studyList = picks
        targetIdx = picks.random(rng)
        options = (picks.filter { it != targetIdx }.shuffled(rng).take(3) + targetIdx).shuffled(rng)
        runtime.updateHud(score, "$round/$totalRounds", (round - 1f) / totalRounds)
        delay(2200L + count * 350L)
        studying = false
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (studying) {
            GamePromptCard(title = runtime.t("Remember Faces & Names", "चेहरे और नाम याद रखें"), accent = runtime.game.category.accent)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                studyList.forEach { idx ->
                    val (info, mouth) = pool[idx]
                    val name = runtime.t(info.first, info.second)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(Modifier.size(48.dp).clip(CircleShape).background(info.third.copy(alpha = 0.28f)), contentAlignment = Alignment.Center) {
                                Text("• $mouth •", fontWeight = FontWeight.Bold, color = info.third)
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(name, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        } else {
            val (info, mouth) = pool[targetIdx]
            GamePromptCard(title = runtime.t("Who is this?", "यह कौन है?"), accent = info.third) {
                Spacer(Modifier.height(6.dp))
                Box(Modifier.size(84.dp).clip(CircleShape).background(info.third.copy(alpha = 0.28f)), contentAlignment = Alignment.Center) {
                    Text("• $mouth •", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = info.third)
                }
            }
            OptionButtonGrid(
                options = options.map { runtime.t(pool[it].first.first, pool[it].first.second) },
                onSelect = { pick ->
                    if (options[pick] == targetIdx) {
                        runtime.playCorrect(); correct++; score += 110
                    } else {
                        runtime.playIncorrect()
                    }
                    if (round >= totalRounds) runtime.finish(GameFinishPayload(score, correct, totalRounds))
                    else round++
                }
            )
        }
    }
}

// 6. WORD RECALL — Brief word list then recognize shown words
@Composable
private fun WordRecallGame(runtime: GameRuntime, seed: Int) {
    val wordsEn = remember { listOf("Orbit", "Prism", "Cedar", "Pulse", "Atlas", "Quartz", "Amber", "Harbor", "Echo", "Loom", "Drift", "Spire", "Zenith", "Cloud", "Ember", "Spark") }
    val wordsHi = remember { listOf("किरण", "सागर", "नक्षत्र", "ध्वनि", "शिखर", "कमल", "प्रभा", "वायु", "दीप", "सेतु", "चक्र", "मित्र", "सूर्य", "चंद्र", "मेघ", "तारा") }
    val bank = if (runtime.language == com.example.core.model.AppLanguage.HINDI) wordsHi else wordsEn
    val totalRounds = 5
    var round by remember(seed) { mutableIntStateOf(1) }
    var shownWords by remember(seed) { mutableStateOf(listOf<String>()) }
    var choices by remember(seed) { mutableStateOf(listOf<String>()) }
    var answer by remember(seed) { mutableStateOf("") }
    var studying by remember(seed) { mutableStateOf(true) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var correct by remember(seed) { mutableIntStateOf(0) }

    LaunchedEffect(round, seed) {
        studying = true
        val rng = Random(seed * 97 + round * 41)
        val count = 2 + runtime.difficulty.level
        val shuffled = bank.shuffled(rng)
        val shown = shuffled.take(count)
        shownWords = shown
        val correctWord = shown.random(rng)
        answer = correctWord
        choices = (shuffled.drop(count).take(3) + correctWord).shuffled(rng)
        runtime.updateHud(score, "$round/$totalRounds", (round - 1f) / totalRounds)
        delay(2000L + count * 300L)
        studying = false
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (studying) {
            GamePromptCard(title = runtime.t("Memorize These Words", "इन शब्दों को याद रखें"), accent = runtime.game.category.accent) {
                Spacer(Modifier.height(8.dp))
                shownWords.forEach { w ->
                    StatusPill(w, runtime.game.category.accent)
                }
            }
        } else {
            GamePromptCard(title = runtime.t("Which word was shown?", "कौन सा शब्द दिखाया गया था?"), accent = runtime.game.category.accent)
            OptionButtonGrid(
                options = choices,
                onSelect = { idx ->
                    if (choices[idx] == answer) { runtime.playCorrect(); correct++; score += 100 }
                    else runtime.playIncorrect()
                    if (round >= totalRounds) runtime.finish(GameFinishPayload(score, correct, totalRounds))
                    else round++
                }
            )
        }
    }
}

// 7. OBJECT RECALL — Spot which object vanished from the tray
@Composable
private fun ObjectRecallGame(runtime: GameRuntime, seed: Int) {
    val objects = remember { listOf("◆", "▲", "●", "■", "★", "⬡", "❖", "✦", "☾", "☀", "⚡", "♦") }
    val totalRounds = 5
    var round by remember(seed) { mutableIntStateOf(1) }
    var trayBefore by remember(seed) { mutableStateOf(listOf<String>()) }
    var missing by remember(seed) { mutableStateOf("") }
    var trayAfter by remember(seed) { mutableStateOf(listOf<String>()) }
    var options by remember(seed) { mutableStateOf(listOf<String>()) }
    var studying by remember(seed) { mutableStateOf(true) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var correct by remember(seed) { mutableIntStateOf(0) }

    LaunchedEffect(round, seed) {
        studying = true
        val rng = Random(seed * 41 + round * 17)
        val count = (4 + runtime.difficulty.level).coerceAtMost(8)
        val shuffled = objects.shuffled(rng)
        val before = shuffled.take(count)
        val gone = before.random(rng)
        trayBefore = before
        missing = gone
        trayAfter = (before - gone).shuffled(rng)
        options = (shuffled.drop(count).take(3) + gone).shuffled(rng)
        runtime.updateHud(score, "$round/$totalRounds", (round - 1f) / totalRounds)
        delay(2200L)
        studying = false
    }

    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        GamePromptCard(
            title = if (studying) runtime.t("Memorize Tray Objects", "ट्रे की वस्तुएँ याद रखें") else runtime.t("Which object vanished?", "कौन सी वस्तु गायब हुई?"),
            accent = runtime.game.category.accent,
        ) {
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                (if (studying) trayBefore else trayAfter).forEach { sym ->
                    Text(sym, fontSize = 30.sp, color = runtime.game.category.accent)
                }
            }
        }
        if (!studying) {
            OptionButtonGrid(
                options = options,
                onSelect = { i ->
                    if (options[i] == missing) { runtime.playCorrect(); correct++; score += 110 }
                    else runtime.playIncorrect()
                    if (round >= totalRounds) runtime.finish(GameFinishPayload(score, correct, totalRounds))
                    else round++
                }
            )
        }
    }
}

// 8. GRID MEMORY — Chimp test: memorize numbered tiles, then tap 1..N after hiding
@Composable
private fun GridMemoryGame(runtime: GameRuntime, seed: Int) {
    val gridSize = 4
    val totalRounds = 4
    var round by remember(seed) { mutableIntStateOf(1) }
    var positions by remember(seed) { mutableStateOf(mapOf<Int, Int>()) } // cellIndex -> number
    var nextNum by remember(seed) { mutableIntStateOf(1) }
    var hidden by remember(seed) { mutableStateOf(false) }
    var cleared by remember(seed) { mutableStateOf(setOf<Int>()) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var correct by remember(seed) { mutableIntStateOf(0) }

    LaunchedEffect(round, seed) {
        hidden = false
        cleared = emptySet()
        nextNum = 1
        val count = (3 + runtime.difficulty.level + round - 1).coerceAtMost(9)
        val rng = Random(seed * 17 + round * 29)
        val cells = (0 until gridSize * gridSize).shuffled(rng).take(count)
        positions = cells.mapIndexed { idx, cell -> cell to (idx + 1) }.toMap()
        runtime.updateHud(score, "$round/$totalRounds", (round - 1f) / totalRounds)
    }

    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        GamePromptCard(
            title = runtime.t("Tap 1 → ${positions.size} in Order", "1 से ${positions.size} तक क्रम में टैप करें"),
            subtitle = if (hidden) runtime.t("Next: $nextNum", "अगला: $nextNum") else runtime.t("Tap 1 to hide the rest!", "शुरू करने के लिए 1 दबाएँ"),
            accent = runtime.game.category.accent,
        )
        Column(Modifier.fillMaxWidth().widthIn(max = 350.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for (r in 0 until gridSize) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (c in 0 until gridSize) {
                        val idx = r * gridSize + c
                        val num = positions[idx]
                        val isCleared = num != null && num in cleared
                        val showCell = num != null && !isCleared
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = when {
                                showCell && !hidden -> runtime.game.category.accent.copy(alpha = 0.22f)
                                showCell && hidden -> MaterialTheme.colorScheme.surfaceContainerHighest
                                else -> MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.4f)
                            },
                            border = if (showCell) BorderStroke(1.2.dp, runtime.game.category.accent) else null,
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clickable(enabled = showCell && !runtime.isPaused) {
                                    if (num == nextNum) {
                                        runtime.playTap()
                                        hidden = true
                                        cleared = cleared + num
                                        nextNum++
                                        if (cleared.size == positions.size) {
                                            runtime.playCorrect()
                                            correct++
                                            score += positions.size * 30
                                            if (round >= totalRounds) runtime.finish(GameFinishPayload(score, correct, totalRounds))
                                            else round++
                                        }
                                    } else {
                                        runtime.playIncorrect()
                                        if (round >= totalRounds) runtime.finish(GameFinishPayload(score, correct, totalRounds))
                                        else round++
                                    }
                                },
                        ) {
                            if (showCell && !hidden) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(num.toString(), style = MaterialTheme.typography.headlineSmall, color = runtime.game.category.accent)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// 9. AUDIO MEMORY — Tone melody replay with visual pitch bars
@Composable
private fun AudioMemoryGame(runtime: GameRuntime, seed: Int) {
    val notes = remember { listOf(261.63, 329.63, 392.00, 523.25) }
    val labels = remember { listOf("C4", "E4", "G4", "C5") }
    val colors = remember { listOf(Color(0xFF38BDF8), Color(0xFF8B5CF6), Color(0xFF2DD4BF), Color(0xFFF59E0B)) }
    val totalRounds = 4 + runtime.difficulty.level
    var round by remember(seed) { mutableIntStateOf(1) }
    var melody by remember(seed) { mutableStateOf(listOf<Int>()) }
    var input by remember(seed) { mutableStateOf(listOf<Int>()) }
    var playing by remember(seed) { mutableStateOf(true) }
    var activeNote by remember(seed) { mutableIntStateOf(-1) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var correct by remember(seed) { mutableIntStateOf(0) }

    LaunchedEffect(round, seed) {
        playing = true
        input = emptyList()
        val len = 2 + round + (runtime.difficulty.level - 1) / 2
        val rng = Random(seed * 53 + round * 13)
        val seq = List(len) { rng.nextInt(4) }
        melody = seq
        runtime.updateHud(score, "$round/$totalRounds", (round - 1f) / totalRounds)
        delay(450)
        for (n in seq) {
            activeNote = n
            runtime.playNote(notes[n], 240)
            delay(460)
            activeNote = -1
            delay(160)
        }
        playing = false
    }

    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp)) {
        GamePromptCard(
            title = if (playing) runtime.t("Listen & Watch Notes", "सुर सुनें और देखें") else runtime.t("Replay the Melody", "धुन दोहराएँ"),
            subtitle = "${input.size} / ${melody.size}",
            accent = runtime.game.category.accent,
        )
        Row(Modifier.fillMaxWidth().height(160.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Bottom) {
            for (i in 0 until 4) {
                val lit = activeNote == i
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (lit) colors[i] else colors[i].copy(alpha = 0.22f),
                    border = BorderStroke(1.5.dp, colors[i]),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(0.55f + i * 0.14f)
                        .clickable(enabled = !playing && !runtime.isPaused) {
                            activeNote = i
                            runtime.playNote(notes[i], 190)
                            if (melody.getOrNull(input.size) == i) {
                                val next = input + i
                                input = next
                                if (next.size == melody.size) {
                                    runtime.playCorrect(); correct++; score += melody.size * 35
                                    if (round >= totalRounds) runtime.finish(GameFinishPayload(score, correct, totalRounds))
                                    else round++
                                }
                            } else {
                                runtime.playIncorrect()
                                if (round >= totalRounds) runtime.finish(GameFinishPayload(score, correct, totalRounds))
                                else round++
                            }
                        },
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(labels[i], fontWeight = FontWeight.Bold, color = if (lit) Color.Black else colors[i])
                    }
                }
            }
        }
    }
}

// 10. DUAL MEMORY — Remember BOTH tile color AND digit
@Composable
private fun DualMemoryGame(runtime: GameRuntime, seed: Int) {
    val palette = remember { listOf("Blue" to Color(0xFF38BDF8), "Purple" to Color(0xFFA78BFA), "Amber" to Color(0xFFF59E0B), "Teal" to Color(0xFF2DD4BF)) }
    val totalRounds = 5
    var round by remember(seed) { mutableIntStateOf(1) }
    var targetColorIdx by remember(seed) { mutableIntStateOf(0) }
    var targetNum by remember(seed) { mutableIntStateOf(0) }
    var showing by remember(seed) { mutableStateOf(true) }
    var askColorPhase by remember(seed) { mutableStateOf(true) }
    var colorRight by remember(seed) { mutableStateOf(false) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var correct by remember(seed) { mutableIntStateOf(0) }

    LaunchedEffect(round, seed) {
        showing = true
        askColorPhase = true
        val rng = Random(seed * 61 + round * 31)
        targetColorIdx = rng.nextInt(palette.size)
        targetNum = rng.nextInt(10, 99)
        runtime.updateHud(score, "$round/$totalRounds", (round - 1f) / totalRounds)
        delay((1500L - runtime.difficulty.level * 180L).coerceAtLeast(750L))
        showing = false
    }

    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(18.dp)) {
        if (showing) {
            GamePromptCard(title = runtime.t("Remember Color AND Number", "रंग और संख्या दोनों याद रखें"), accent = palette[targetColorIdx].second) {
                Spacer(Modifier.height(10.dp))
                Box(
                    Modifier.size(120.dp).clip(RoundedCornerShape(24.dp)).background(palette[targetColorIdx].second),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(targetNum.toString(), style = MaterialTheme.typography.displayMedium, color = Color(0xFF0B1120))
                }
            }
        } else if (askColorPhase) {
            GamePromptCard(title = runtime.t("Step 1: What was the color?", "चरण 1: रंग कौन सा था?"), accent = runtime.game.category.accent)
            OptionButtonGrid(
                options = palette.map { it.first },
                onSelect = { idx ->
                    runtime.playTap()
                    colorRight = idx == targetColorIdx
                    askColorPhase = false
                }
            )
        } else {
            val choices = remember(round, seed) {
                val rng = Random(seed + round * 7)
                (listOf(targetNum, targetNum + 10, targetNum - 5, targetNum + 3).distinct().take(4)).shuffled(rng)
            }
            GamePromptCard(title = runtime.t("Step 2: What was the number?", "चरण 2: संख्या कौन सी थी?"), accent = runtime.game.category.accent)
            OptionButtonGrid(
                options = choices.map { it.toString() },
                onSelect = { idx ->
                    val numRight = choices[idx] == targetNum
                    if (colorRight && numRight) {
                        runtime.playCorrect(); correct++; score += 130
                    } else if (colorRight || numRight) {
                        runtime.playTap(); score += 50
                    } else {
                        runtime.playIncorrect()
                    }
                    if (round >= totalRounds) runtime.finish(GameFinishPayload(score, correct, totalRounds))
                    else round++
                }
            )
        }
    }
}
