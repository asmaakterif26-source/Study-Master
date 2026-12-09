package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.StudentZone
import com.example.core.tr
import com.example.data.local.GameProgressEntity
import com.example.ui.components.ToolTopBar
import com.example.ui.components.ZoneCard
import com.example.ui.theme.JetBrainsMonoFamily
import kotlinx.coroutines.delay
import kotlin.random.Random

/**
 * PART 11 — 8 ORIGINAL INTERACTIVE EDUCATIONAL GAMES
 * Relaxed, playful skill practice (NO MCQ examinations, NO quiz timers, NO leaderboards).
 */
@Composable
fun EducationalGamesRouterScreen(
    gameId: String,
    zone: StudentZone,
    progressList: List<GameProgressEntity>,
    onRecordScore: (gameId: String, difficulty: String, score: Int, stars: Int) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val defaultDiff = when (zone) {
        StudentZone.KIDS -> "EASY"
        StudentZone.JUNIOR -> "MEDIUM"
        StudentZone.SENIOR, StudentZone.ADVANCED -> "HARD"
    }
    var difficulty by remember(gameId) { mutableStateOf(defaultDiff) }
    val saved = progressList.firstOrNull { it.gameId == gameId && it.difficulty == difficulty }

    Column(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
        ToolTopBar(
            title = gameTitle(gameId),
            subtitle = "⭐ ${saved?.starsEarned ?: 0} • Best: ${saved?.bestScore ?: 0}" +
                if (!saved?.badgeUnlocked.isNullOrBlank()) " • 🏅 ${saved?.badgeUnlocked}" else "",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("EASY", "MEDIUM", "HARD").forEach { d ->
                    FilterChip(
                        selected = difficulty == d,
                        onClick = { difficulty = d },
                        label = { Text(d) }
                    )
                }
            }

            when (gameId) {
                "game_math_challenge" -> MathChallengeGame(difficulty) { score, stars -> onRecordScore(gameId, difficulty, score, stars) }
                "game_memory" -> MemoryMatchingGame(difficulty) { score, stars -> onRecordScore(gameId, difficulty, score, stars) }
                "game_word_puzzle" -> WordUnscrambleGame(difficulty) { score, stars -> onRecordScore(gameId, difficulty, score, stars) }
                "game_spelling" -> SpellingBuilderGame(difficulty) { score, stars -> onRecordScore(gameId, difficulty, score, stars) }
                "game_picture_learning" -> PictureLearningGame(difficulty) { score, stars -> onRecordScore(gameId, difficulty, score, stars) }
                "game_number" -> NumberSequenceGame(difficulty) { score, stars -> onRecordScore(gameId, difficulty, score, stars) }
                "game_logic" -> LogicPatternGame(difficulty) { score, stars -> onRecordScore(gameId, difficulty, score, stars) }
                "game_brain_training" -> BrainStroopFocusGame(difficulty) { score, stars -> onRecordScore(gameId, difficulty, score, stars) }
                else -> MathChallengeGame(difficulty) { score, stars -> onRecordScore("game_math_challenge", difficulty, score, stars) }
            }
        }
    }
}

private fun gameTitle(id: String): String = when (id) {
    "game_math_challenge" -> "Math Challenge"
    "game_memory" -> "Memory Matching"
    "game_word_puzzle" -> "Word Puzzle"
    "game_spelling" -> "Spelling Game"
    "game_picture_learning" -> "Picture Learning"
    "game_number" -> "Number Games"
    "game_logic" -> "Logic Puzzle"
    "game_brain_training" -> "Brain Training"
    else -> "Educational Game"
}

// 1. MATH CHALLENGE (Interactive Number Keypad — no timed exam!)
@Composable
private fun MathChallengeGame(difficulty: String, onFinished: (Int, Int) -> Unit) {
    fun genProblem(): Pair<String, Int> {
        val maxN = when (difficulty) { "EASY" -> 12; "MEDIUM" -> 35; else -> 80 }
        val a = Random.nextInt(2, maxN)
        val b = Random.nextInt(2, maxN)
        return when (Random.nextInt(3)) {
            0 -> "$a + $b" to (a + b)
            1 -> { val big = maxOf(a, b); val small = minOf(a, b); "$big - $small" to (big - small) }
            else -> { val x = Random.nextInt(2, if (difficulty == "EASY") 9 else 15); val y = Random.nextInt(2, 12); "$x × $y" to (x * y) }
        }
    }

    var problem by remember(difficulty) { mutableStateOf(genProblem()) }
    var input by remember(difficulty) { mutableStateOf("") }
    var score by remember(difficulty) { mutableIntStateOf(0) }
    var solved by remember(difficulty) { mutableIntStateOf(0) }
    var feedback by remember(difficulty) { mutableStateOf("") }

    ZoneCard(modifier = Modifier.fillMaxWidth()) {
        Text("Score: $score • Solved: $solved / 5", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(12.dp))
        Text(
            text = "${problem.first} = ?",
            fontFamily = JetBrainsMonoFamily,
            fontSize = 36.sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = input,
            onValueChange = { if (it.all { ch -> ch.isDigit() || ch == '-' }) input = it },
            label = { Text(tr("Your Answer", "তোমার উত্তর")) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("math_game_input")
        )
        if (feedback.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            Text(feedback, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    val ans = input.toIntOrNull()
                    if (ans == problem.second) {
                        score += 20; solved++
                        feedback = "⭐ Brilliant! ${problem.first} = ${problem.second}"
                        if (solved >= 5) {
                            onFinished(score, 3)
                            feedback = "🎉 Round complete! Earned +3 Stars! Tap Replay for more."
                        } else {
                            problem = genProblem()
                        }
                        input = ""
                    } else {
                        feedback = "Almost! Try once more — take your time."
                    }
                },
                modifier = Modifier.weight(1f).height(48.dp)
            ) { Text(tr("Check", "যাচাই")) }
            OutlinedButton(
                onClick = { score = 0; solved = 0; input = ""; feedback = ""; problem = genProblem() },
                modifier = Modifier.height(48.dp)
            ) { Text(tr("Replay", "আবার")) }
        }
    }
}

// 2. MEMORY MATCHING (Real interactive card flip pairs)
@Composable
private fun MemoryMatchingGame(difficulty: String, onFinished: (Int, Int) -> Unit) {
    val pairCount = when (difficulty) { "EASY" -> 4; "MEDIUM" -> 6; else -> 8 }
    val symbols = listOf("🦉", "🌟", "📚", "🚀", "🎨", "🔬", "🌍", "🎵").take(pairCount)
    var cards by remember(difficulty) { mutableStateOf((symbols + symbols).shuffled()) }
    var matched by remember(difficulty) { mutableStateOf(setOf<Int>()) }
    var flipped by remember(difficulty) { mutableStateOf(listOf<Int>()) }
    var moves by remember(difficulty) { mutableIntStateOf(0) }

    LaunchedEffect(flipped) {
        if (flipped.size == 2) {
            delay(550L)
            val (a, b) = flipped
            if (cards[a] == cards[b]) {
                val nextMatched = matched + a + b
                matched = nextMatched
                if (nextMatched.size == cards.size) {
                    val score = (200 - moves * 5).coerceAtLeast(50)
                    onFinished(score, 3)
                }
            }
            flipped = emptyList()
        }
    }

    ZoneCard(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Matched: ${matched.size / 2} / $pairCount • Moves: $moves", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            TextButton(onClick = { cards = (symbols + symbols).shuffled(); matched = emptySet(); flipped = emptyList(); moves = 0 }) {
                Text(tr("Replay", "আবার"))
            }
        }
        Spacer(Modifier.height(10.dp))
        val cols = 4
        cards.indices.chunked(cols).forEach { rowIndices ->
            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                rowIndices.forEach { idx ->
                    val revealed = idx in matched || idx in flipped
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(68.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (idx in matched) MaterialTheme.colorScheme.primaryContainer else if (revealed) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant)
                            .clickable(enabled = !revealed && flipped.size < 2) {
                                flipped = flipped + idx
                                if (flipped.size == 2) moves++
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(if (revealed) cards[idx] else "?", fontSize = 26.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        if (matched.size == cards.size) {
            Spacer(Modifier.height(8.dp))
            Text("🎉 All pairs matched in $moves moves! +3 Stars saved!", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        }
    }
}

// 3. WORD PUZZLE (Interactive Tile Unscramble)
@Composable
private fun WordUnscrambleGame(difficulty: String, onFinished: (Int, Int) -> Unit) {
    val words = when (difficulty) {
        "EASY" -> listOf("BOOK" to "You read stories in it", "STAR" to "Shines at night", "PLAN" to "Helps organize your day")
        "MEDIUM" -> listOf("PLANET" to "Orbits a star", "GARDEN" to "Place where flowers grow", "PUZZLE" to "Fun brain challenge")
        else -> listOf("GRAVITY" to "Force keeping planets in orbit", "GEOMETRY" to "Study of shapes & angles", "DISCOVERY" to "Finding something new")
    }
    var index by remember(difficulty) { mutableIntStateOf(0) }
    val (target, clue) = words[index % words.size]
    var scrambled by remember(difficulty, index) { mutableStateOf(target.toList().shuffled()) }
    var chosenIndices by remember(difficulty, index) { mutableStateOf(listOf<Int>()) }
    var status by remember(difficulty, index) { mutableStateOf("") }

    val assembled = chosenIndices.map { scrambled[it] }.joinToString("")

    ZoneCard(modifier = Modifier.fillMaxWidth()) {
        Text("Clue: $clue", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.secondary)
        Spacer(Modifier.height(10.dp))
        Text(assembled.ifEmpty { "_ ".repeat(target.length) }, fontFamily = JetBrainsMonoFamily, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.align(Alignment.CenterHorizontally))
        Spacer(Modifier.height(12.dp))
        @OptIn(ExperimentalLayoutApi::class)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            scrambled.forEachIndexed { idx, ch ->
                val used = idx in chosenIndices
                FilledTonalButton(
                    enabled = !used,
                    onClick = {
                        val next = chosenIndices + idx
                        chosenIndices = next
                        val wordNow = next.map { scrambled[it] }.joinToString("")
                        if (wordNow == target) {
                            status = "⭐ Correct! '$target' (+2 Stars)"
                            onFinished(100, 2)
                        } else if (wordNow.length == target.length) {
                            status = "Not quite — tap Clear and try again!"
                        }
                    }
                ) { Text("$ch", fontWeight = FontWeight.Bold, fontSize = 18.sp) }
            }
        }
        if (status.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(status, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { chosenIndices = emptyList(); status = "" }, modifier = Modifier.weight(1f)) { Text("Clear") }
            Button(onClick = { index++ }, modifier = Modifier.weight(1f)) { Text("Next Word") }
        }
    }
}

// 4. SPELLING GAME (Letter-by-letter builder)
@Composable
private fun SpellingBuilderGame(difficulty: String, onFinished: (Int, Int) -> Unit) {
    val bank = when (difficulty) {
        "EASY" -> listOf("APPLE" to "A crunchy red or green fruit", "RIVER" to "Flowing natural water", "SMILE" to "Happy expression")
        "MEDIUM" -> listOf("LIBRARY" to "Quiet room full of books", "COMPASS" to "Shows North, South, East, West", "SCIENCE" to "Exploring how nature works")
        else -> listOf("KNOWLEDGE" to "Understanding gained by learning", "UNIVERSE" to "All of space, stars & galaxies", "SYMMETRY" to "Balanced mirror proportions")
    }
    var idx by remember(difficulty) { mutableIntStateOf(0) }
    val (word, hint) = bank[idx % bank.size]
    var typed by remember(difficulty, idx) { mutableStateOf("") }
    var message by remember(difficulty, idx) { mutableStateOf("") }

    ZoneCard(modifier = Modifier.fillMaxWidth()) {
        Text("Spell the word:", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
        Text(hint, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text("Length: ${word.length} letters • Starts with '${word.first()}'", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = typed,
            onValueChange = { typed = it.uppercase() },
            label = { Text("Type spelling") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        if (message.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            Text(message, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                if (typed.trim().equals(word, ignoreCase = true)) {
                    message = "🌟 Perfect spelling: $word! (+2 Stars)"
                    onFinished(100, 2)
                } else {
                    message = "Keep trying! Hint: ${word.take(2)}..."
                }
            }, modifier = Modifier.weight(1f)) { Text("Check Spelling") }
            OutlinedButton(onClick = { idx++ }, modifier = Modifier.weight(1f)) { Text("Next") }
        }
    }
}

// 5. PICTURE LEARNING (Visual Symbol & Concept Discovery)
@Composable
private fun PictureLearningGame(difficulty: String, onFinished: (Int, Int) -> Unit) {
    val items = listOf(
        Triple("🌍", "Earth", "Third planet from the Sun"),
        Triple("🎻", "Violin", "Classical string musical instrument"),
        Triple("🔭", "Telescope", "Tool to observe distant stars & planets"),
        Triple("🧭", "Compass", "Navigation tool pointing North"),
        Triple("🧬", "DNA", "Blueprint molecule of living cells"),
        Triple("🏛️", "Architecture", "Art and science of designing buildings")
    )
    var idx by remember(difficulty) { mutableIntStateOf(0) }
    val current = items[idx % items.size]
    val choices = remember(idx) {
        (listOf(current.second) + items.filter { it.second != current.second }.shuffled().take(2).map { it.second }).shuffled()
    }
    var resultMsg by remember(idx) { mutableStateOf("") }

    ZoneCard(modifier = Modifier.fillMaxWidth()) {
        Text(current.first, fontSize = 64.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
        Spacer(Modifier.height(6.dp))
        Text(current.third, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))
        choices.forEach { label ->
            FilledTonalButton(
                onClick = {
                    if (label == current.second) {
                        resultMsg = "⭐ Yes! That's ${current.second}! (+2 Stars)"
                        onFinished(100, 2)
                    } else {
                        resultMsg = "Good guess! Look closely at the hint and try another card."
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).height(48.dp)
            ) { Text(label, fontWeight = FontWeight.Bold) }
        }
        if (resultMsg.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            Text(resultMsg, color = MaterialTheme.colorScheme.primary)
        }
        TextButton(onClick = { idx++ }, modifier = Modifier.align(Alignment.End)) { Text("Next Picture →") }
    }
}

// 6. NUMBER GAMES (Sequence Pattern Finder)
@Composable
private fun NumberSequenceGame(difficulty: String, onFinished: (Int, Int) -> Unit) {
    val puzzles = when (difficulty) {
        "EASY" -> listOf(Triple("2, 4, 6, 8, ?", 10, "+2 each step"), Triple("5, 10, 15, 20, ?", 25, "+5 each step"))
        "MEDIUM" -> listOf(Triple("3, 6, 12, 24, ?", 48, "Double each number"), Triple("1, 4, 9, 16, ?", 25, "Square numbers (1², 2²...)"))
        else -> listOf(Triple("1, 1, 2, 3, 5, 8, ?", 13, "Fibonacci sequence"), Triple("2, 6, 12, 20, 30, ?", 42, "n × (n + 1)"))
    }
    var idx by remember(difficulty) { mutableIntStateOf(0) }
    val (seq, ans, hint) = puzzles[idx % puzzles.size]
    var input by remember(difficulty, idx) { mutableStateOf("") }
    var msg by remember(difficulty, idx) { mutableStateOf("") }

    ZoneCard(modifier = Modifier.fillMaxWidth()) {
        Text("Find the next number:", style = MaterialTheme.typography.labelLarge)
        Spacer(Modifier.height(8.dp))
        Text(seq, fontFamily = JetBrainsMonoFamily, fontSize = 26.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(value = input, onValueChange = { input = it }, label = { Text("Next number") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        if (msg.isNotBlank()) { Spacer(Modifier.height(6.dp)); Text(msg, color = MaterialTheme.colorScheme.secondary) }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                if (input.toIntOrNull() == ans) {
                    msg = "⭐ Spot on! Pattern: $hint (+2 Stars)"
                    onFinished(120, 2)
                } else {
                    msg = "Hint: $hint"
                }
            }, modifier = Modifier.weight(1f)) { Text("Verify") }
            OutlinedButton(onClick = { idx++ }, modifier = Modifier.weight(1f)) { Text("Next") }
        }
    }
}

// 7. LOGIC PUZZLE (Deduction Riddles)
@Composable
private fun LogicPatternGame(difficulty: String, onFinished: (Int, Int) -> Unit) {
    val puzzles = listOf(
        Triple("If 🟦 + 🟦 = 10 and 🟦 + 🔺 = 9, what is 🔺?", "4", "First find 🟦 = 5, then subtract from 9."),
        Triple("Amina is taller than Rafi. Tanvir is taller than Amina. Who is the tallest?", "Tanvir", "Order them from shortest to tallest."),
        Triple("Pattern: ▲ ● ■ ▲ ● ■ ▲ ?", "●", "Notice the 3-shape cycle repeating.")
    )
    var idx by remember(difficulty) { mutableIntStateOf(0) }
    val (prompt, answer, hint) = puzzles[idx % puzzles.size]
    val options = when (idx % puzzles.size) {
        0 -> listOf("3", "4", "5")
        1 -> listOf("Rafi", "Amina", "Tanvir")
        else -> listOf("▲", "●", "■")
    }
    var msg by remember(idx) { mutableStateOf("") }

    ZoneCard(modifier = Modifier.fillMaxWidth()) {
        Text(prompt, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            options.forEach { opt ->
                FilledTonalButton(
                    onClick = {
                        if (opt == answer) {
                            msg = "🧠 Great logic! (+2 Stars)"
                            onFinished(100, 2)
                        } else {
                            msg = "Hint: $hint"
                        }
                    },
                    modifier = Modifier.weight(1f).height(48.dp)
                ) { Text(opt, fontWeight = FontWeight.Bold) }
            }
        }
        if (msg.isNotBlank()) { Spacer(Modifier.height(8.dp)); Text(msg, color = MaterialTheme.colorScheme.primary) }
        TextButton(onClick = { idx++ }, modifier = Modifier.align(Alignment.End)) { Text("Next Puzzle →") }
    }
}

// 8. BRAIN TRAINING (Stroop Color Focus)
@Composable
private fun BrainStroopFocusGame(difficulty: String, onFinished: (Int, Int) -> Unit) {
    val palette = listOf("RED" to Color(0xFFEF4444), "BLUE" to Color(0xFF3B82F6), "GREEN" to Color(0xFF10B981), "GOLD" to Color(0xFFF59E0B))
    var wordIdx by remember { mutableIntStateOf(0) }
    var inkIdx by remember { mutableIntStateOf(1) }
    var streak by remember { mutableIntStateOf(0) }
    var msg by remember { mutableStateOf("Tap the INK COLOR of the word, not the text!") }

    fun nextCard() {
        wordIdx = Random.nextInt(palette.size)
        inkIdx = Random.nextInt(palette.size)
    }

    ZoneCard(modifier = Modifier.fillMaxWidth()) {
        Text("Focus Streak: $streak / 5", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(10.dp))
        Text(
            text = palette[wordIdx].first,
            color = palette[inkIdx].second,
            fontSize = 40.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Spacer(Modifier.height(8.dp))
        Text(msg, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            palette.forEachIndexed { idx, (label, col) ->
                Button(
                    onClick = {
                        if (idx == inkIdx) {
                            streak++
                            if (streak >= 5) {
                                onFinished(150, 3)
                                msg = "🎉 Sharp focus! 5 in a row (+3 Stars)! Keep playing!"
                                streak = 0
                            } else {
                                msg = "Nice focus! Keep going!"
                            }
                            nextCard()
                        } else {
                            streak = 0
                            msg = "Look at the ink color (${palette[inkIdx].first}), not the word!"
                            nextCard()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = col, contentColor = Color.White),
                    modifier = Modifier.weight(1f).height(48.dp),
                    contentPadding = PaddingValues(0.dp)
                ) { Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
            }
        }
    }
}
