package com.example.ui.screens

import android.media.AudioManager
import android.media.ToneGenerator
import android.speech.tts.TextToSpeech
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.LocalSoundEnabled
import com.example.core.tr
import com.example.data.local.*
import com.example.data.repository.StudyMasterRepository
import com.example.domain.AcademicAndHabitEngine
import com.example.ui.components.EmptyStateBanner
import com.example.ui.components.MiniBarChart
import com.example.ui.components.ZoneCard
import com.example.ui.theme.JetBrainsMonoFamily
import kotlinx.coroutines.delay
import java.util.*

/**
 * PART 9 — SMART HABIT & ROUTINE SYSTEM HUB
 * Combines: (0) Smart Routine Timer, (1) Smart Habit Tracker & Stats,
 * (2) 24-Hour Time Blocking Planner, (3) Guided Habit Journey, (4) Self-Care Companion.
 */
@Composable
fun RoutineAndHabitHubScreen(
    initialTab: Int = 0,
    profileId: Long,
    routines: List<RoutineEntity>,
    routineSteps: List<RoutineStepEntity>,
    habits: List<HabitEntity>,
    habitLogs: List<HabitLogEntity>,
    timeBlocks: List<TimeBlockEntity>,
    companionState: CompanionStateEntity?,
    onSaveRoutine: (RoutineEntity, List<Pair<String, Int>>) -> Unit,
    onCompleteRoutine: (RoutineEntity) -> Unit,
    onDeleteRoutine: (Long) -> Unit,
    onUpsertHabit: (HabitEntity) -> Unit,
    onDeleteHabit: (Long) -> Unit,
    onToggleHabitDate: (Long, String, Boolean) -> Unit,
    onUpsertTimeBlock: (TimeBlockEntity) -> Unit,
    onDeleteTimeBlock: (Long) -> Unit,
    onUpsertCompanion: (CompanionStateEntity) -> Unit,
    onNotify: (String) -> Unit
) {
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) }
    val tabs = listOf(
        tr("Routine Timer", "রুটিন টাইমার"),
        tr("Habits", "অভ্যাস"),
        tr("Time Blocks", "টাইম ব্লক"),
        tr("Journey", "জার্নি"),
        tr("Companion", "সেলফ-কেয়ার")
    )

    Column(modifier = Modifier.fillMaxSize()) {
        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color.Transparent,
            edgePadding = 12.dp,
            divider = {}
        ) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(label, fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Medium) },
                    modifier = Modifier.testTag("routine_tab_$idx")
                )
            }
        }

        when (selectedTab) {
            0 -> SmartRoutineTimerTab(
                profileId = profileId,
                routines = routines,
                allSteps = routineSteps,
                onSaveRoutine = onSaveRoutine,
                onCompleteRoutine = onCompleteRoutine,
                onDeleteRoutine = onDeleteRoutine,
                onNotify = onNotify
            )
            1 -> SmartHabitTrackerTab(
                profileId = profileId,
                habits = habits,
                logs = habitLogs,
                onUpsertHabit = onUpsertHabit,
                onDeleteHabit = onDeleteHabit,
                onToggleDate = onToggleHabitDate
            )
            2 -> TimeBlockingTab(
                profileId = profileId,
                blocks = timeBlocks,
                onUpsertBlock = onUpsertTimeBlock,
                onDeleteBlock = onDeleteTimeBlock,
                onNotify = onNotify
            )
            3 -> GuidedHabitJourneyTab(
                profileId = profileId,
                companionState = companionState,
                onSaveCompanion = onUpsertCompanion
            )
            4 -> SelfCareCompanionTab(
                profileId = profileId,
                companionState = companionState,
                onSaveCompanion = onUpsertCompanion
            )
        }
    }
}

@Composable
private fun SmartRoutineTimerTab(
    profileId: Long,
    routines: List<RoutineEntity>,
    allSteps: List<RoutineStepEntity>,
    onSaveRoutine: (RoutineEntity, List<Pair<String, Int>>) -> Unit,
    onCompleteRoutine: (RoutineEntity) -> Unit,
    onDeleteRoutine: (Long) -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    val globalSound = LocalSoundEnabled.current

    var activeRoutineId by remember(routines) { mutableStateOf(routines.firstOrNull()?.id) }
    val activeRoutine = routines.firstOrNull { it.id == activeRoutineId } ?: routines.firstOrNull()
    val steps = remember(activeRoutine, allSteps) {
        if (activeRoutine == null) emptyList()
        else allSteps.filter { it.routineId == activeRoutine.id }.sortedBy { it.orderIndex }
    }

    var currentStepIndex by remember(activeRoutine?.id) { mutableIntStateOf(0) }
    var remainingSeconds by remember(activeRoutine?.id, steps) {
        mutableIntStateOf(steps.firstOrNull()?.durationSeconds ?: 0)
    }
    var isRunning by remember(activeRoutine?.id) { mutableStateOf(false) }
    var autoAdvance by remember(activeRoutine?.id) { mutableStateOf(activeRoutine?.autoAdvance ?: true) }
    var voiceGuidance by remember(activeRoutine?.id) { mutableStateOf(activeRoutine?.voiceGuidance ?: false) }
    var soundAlert by remember(activeRoutine?.id) { mutableStateOf(activeRoutine?.soundAlert ?: true) }
    var completedSummary by remember(activeRoutine?.id) { mutableStateOf(false) }

    var showCreateDialog by remember { mutableStateOf(false) }

    // Optional TextToSpeech for voice guidance
    var tts by remember { mutableStateOf<TextToSpeech?>(null) }
    DisposableEffect(context) {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                engine?.language = Locale.US
                tts = engine
            }
        }
        onDispose {
            engine?.stop()
            engine?.shutdown()
        }
    }

    fun playChimeAndVoice(message: String) {
        if (globalSound && soundAlert) {
            try {
                ToneGenerator(AudioManager.STREAM_NOTIFICATION, 75).startTone(ToneGenerator.TONE_PROP_BEEP, 220)
            } catch (_: Exception) {}
        }
        if (voiceGuidance) {
            try {
                tts?.speak(message, TextToSpeech.QUEUE_FLUSH, null, "routine_step")
            } catch (_: Exception) {}
        }
    }

    LaunchedEffect(isRunning, currentStepIndex, autoAdvance, steps) {
        while (isRunning && remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds--
            if (remainingSeconds == 0) {
                if (currentStepIndex + 1 < steps.size) {
                    val nextStep = steps[currentStepIndex + 1]
                    playChimeAndVoice("Next step: ${nextStep.title}")
                    if (autoAdvance) {
                        currentStepIndex++
                        remainingSeconds = nextStep.durationSeconds
                    } else {
                        isRunning = false
                    }
                } else {
                    isRunning = false
                    completedSummary = true
                    activeRoutine?.let { onCompleteRoutine(it) }
                    playChimeAndVoice("Routine completed! Great work!")
                }
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("routine_timer_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(tr("Smart Routine Timer", "স্মার্ট রুটিন টাইমার"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                FilledTonalButton(onClick = { showCreateDialog = true }) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text(tr("New Routine", "নতুন রুটিন"))
                }
            }
        }

        if (routines.isNotEmpty()) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    routines.forEach { r ->
                        FilterChip(
                            selected = r.id == activeRoutine?.id,
                            onClick = {
                                activeRoutineId = r.id
                                currentStepIndex = 0
                                isRunning = false
                                completedSummary = false
                            },
                            label = { Text(r.title) }
                        )
                    }
                }
            }
        }

        if (activeRoutine == null || steps.isEmpty()) {
            item {
                EmptyStateBanner(
                    icon = Icons.Default.PlayCircle,
                    title = tr("No routine selected", "কোনো রুটিন নেই"),
                    subtitle = tr("Tap 'New Routine' to build a step-by-step morning or study routine.", "ধাপে ধাপে রুটিন তৈরি করতে 'নতুন রুটিন' ট্যাপ করুন।")
                )
            }
        } else {
            item {
                val currentStep = steps.getOrNull(currentStepIndex)
                ZoneCard(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(activeRoutine.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                "${tr("Step", "ধাপ")} ${currentStepIndex + 1} / ${steps.size} • ${tr("Completed", "সম্পন্ন")}: ${activeRoutine.totalCompletions}×",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onDeleteRoutine(activeRoutine.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete routine")
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    if (completedSummary) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("🎉 ${tr("Routine Completed!", "রুটিন সম্পন্ন হয়েছে!")}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(tr("Awesome consistency — every step finished!", "দারুণ ধারাবাহিকতা!"), style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    } else if (currentStep != null) {
                        Text(
                            text = currentStep.title,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = String.format(Locale.US, "%02d:%02d", remainingSeconds / 60, remainingSeconds % 60),
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 48.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                    }

                    Spacer(Modifier.height(14.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                if (completedSummary) {
                                    completedSummary = false
                                    currentStepIndex = 0
                                    remainingSeconds = steps.first().durationSeconds
                                }
                                isRunning = !isRunning
                                if (isRunning) {
                                    steps.getOrNull(currentStepIndex)?.let { playChimeAndVoice("Starting ${it.title}") }
                                }
                            },
                            modifier = Modifier.weight(1f).height(48.dp).testTag("routine_start_pause_btn")
                        ) {
                            Icon(if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text(if (isRunning) tr("Pause", "বিরতি") else tr("Start", "শুরু"))
                        }
                        FilledTonalButton(
                            onClick = {
                                if (currentStepIndex + 1 < steps.size) {
                                    currentStepIndex++
                                    remainingSeconds = steps[currentStepIndex].durationSeconds
                                } else {
                                    isRunning = false
                                    completedSummary = true
                                    onCompleteRoutine(activeRoutine)
                                }
                            },
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Default.SkipNext, contentDescription = "Skip step")
                            Text(tr("Next", "পরের"))
                        }
                        OutlinedButton(
                            onClick = {
                                isRunning = false
                                completedSummary = false
                                currentStepIndex = 0
                                remainingSeconds = steps.first().durationSeconds
                            },
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Default.Replay, contentDescription = "Restart")
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = autoAdvance, onClick = { autoAdvance = !autoAdvance }, label = { Text(tr("Auto-Next", "অটো পরের ধাপ")) })
                        FilterChip(selected = voiceGuidance, onClick = { voiceGuidance = !voiceGuidance }, label = { Text(tr("Voice", "ভয়েস")) })
                        FilterChip(selected = soundAlert, onClick = { soundAlert = !soundAlert }, label = { Text(tr("Chime", "শব্দ")) })
                    }
                }
            }

            item {
                Text(tr("Steps Queue", "ধাপের তালিকা"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            }
            items(steps.indices.toList()) { idx ->
                val step = steps[idx]
                val isCurrent = idx == currentStepIndex && !completedSummary
                val isDone = idx < currentStepIndex || completedSummary
                ZoneCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = if (isCurrent) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f) else null,
                    contentPadding = PaddingValues(12.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(
                                imageVector = if (isDone) Icons.Default.CheckCircle else if (isCurrent) Icons.Default.PlayCircle else Icons.Default.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (isDone || isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(step.title, style = MaterialTheme.typography.titleSmall, fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal)
                        }
                        Text("${step.durationSeconds / 60} min", fontFamily = JetBrainsMonoFamily, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        var rTitle by remember { mutableStateOf("") }
        var stepTitle by remember { mutableStateOf("") }
        var stepMins by remember { mutableStateOf("15") }
        var draftSteps by remember { mutableStateOf(listOf("Wake Up & Water" to 600, "Study Sprint" to 1800)) }

        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text(tr("Create Custom Routine", "কাস্টম রুটিন তৈরি")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = rTitle, onValueChange = { rTitle = it }, label = { Text(tr("Routine Name", "রুটিনের নাম")) }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(value = stepTitle, onValueChange = { stepTitle = it }, label = { Text("Step") }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(value = stepMins, onValueChange = { stepMins = it }, label = { Text("Min") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.width(72.dp), singleLine = true)
                        IconButton(onClick = {
                            val m = (stepMins.toIntOrNull() ?: 10).coerceIn(1, 180)
                            if (stepTitle.isNotBlank()) {
                                draftSteps = draftSteps + (stepTitle.trim() to m * 60)
                                stepTitle = ""
                            }
                        }) { Icon(Icons.Default.AddCircle, contentDescription = "Add step") }
                    }
                    draftSteps.forEachIndexed { i, (st, sec) ->
                        Text("${i + 1}. $st (${sec / 60}m)", style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (rTitle.isNotBlank() && draftSteps.isNotEmpty()) {
                        onSaveRoutine(
                            RoutineEntity(profileId = profileId, title = rTitle.trim(), isTemplate = true),
                            draftSteps
                        )
                        onNotify("Saved routine '${rTitle.trim()}'!")
                        showCreateDialog = false
                    }
                }) { Text(tr("Save", "সংরক্ষণ")) }
            },
            dismissButton = { TextButton(onClick = { showCreateDialog = false }) { Text(tr("Cancel", "বাতিল")) } }
        )
    }
}

@Composable
private fun SmartHabitTrackerTab(
    profileId: Long,
    habits: List<HabitEntity>,
    logs: List<HabitLogEntity>,
    onUpsertHabit: (HabitEntity) -> Unit,
    onDeleteHabit: (Long) -> Unit,
    onToggleDate: (Long, String, Boolean) -> Unit
) {
    val todayKey = remember { StudyMasterRepository.todayDateKey() }
    val last7Keys = remember { (6 downTo 0).map { StudyMasterRepository.todayDateKey(-it) } }
    var newTitle by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Study") }
    var scheduleType by remember { mutableStateOf("DAILY") }

    val dailySeries = remember(logs) {
        last7Keys.map { k -> k.takeLast(2) to logs.count { it.dateKey == k } }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("habit_tracker_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Add Habit Card
        item {
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                Text(tr("Build a Positive Habit", "ইতিবাচক অভ্যাস গড়ুন"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    tr("Kind, non-punitive progress — every small check-in counts!", "চাপমুক্ত ও উৎসাহজনক — প্রতিটি ছোট পদক্ষেপ গুরুত্বপূর্ণ!"),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = newTitle,
                    onValueChange = { newTitle = it },
                    label = { Text(tr("Habit name (e.g. Read 20 pages)", "অভ্যাসের নাম")) },
                    modifier = Modifier.fillMaxWidth().testTag("habit_title_input")
                )
                Spacer(Modifier.height(8.dp))
                @OptIn(ExperimentalLayoutApi::class)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Morning", "Study", "Reading", "Personal", "Healthy").forEach { c ->
                        FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("DAILY", "WEEKLY", "CUSTOM").forEach { s ->
                        FilterChip(selected = scheduleType == s, onClick = { scheduleType = s }, label = { Text(s) })
                    }
                }
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        if (newTitle.isNotBlank()) {
                            onUpsertHabit(
                                HabitEntity(
                                    profileId = profileId,
                                    title = newTitle.trim(),
                                    category = category,
                                    scheduleType = scheduleType
                                )
                            )
                            newTitle = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("add_habit_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(tr("Add Habit", "অভ্যাস যোগ করুন"))
                }
            }
        }

        // Habit Statistics Summary Chart (Part 9F)
        item {
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                Text(tr("Habit Activity (Last 7 Days)", "গত ৭ দিনের অভ্যাস পরিসংখ্যান"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                MiniBarChart(series = dailySeries, barColor = MaterialTheme.colorScheme.secondary)
            }
        }

        if (habits.isEmpty()) {
            item {
                EmptyStateBanner(
                    icon = Icons.Default.AutoAwesome,
                    title = tr("Start your first habit", "আপনার প্রথম অভ্যাস শুরু করুন"),
                    subtitle = tr("Track daily streaks, weekly rates, and gentle progress.", "ধারাবাহিকতা ও সাফল্যের হার দেখুন।")
                )
            }
        } else {
            items(habits, key = { it.id }) { habit ->
                val stats = AcademicAndHabitEngine.computeHabitStats(habit.id, logs, todayKey)
                val habitDates = remember(logs, habit.id) { logs.filter { it.habitId == habit.id }.map { it.dateKey }.toSet() }
                ZoneCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = stats.completedToday,
                            enabled = !habit.isPaused,
                            onCheckedChange = { onToggleDate(habit.id, todayKey, stats.completedToday) },
                            modifier = Modifier.testTag("habit_check_${habit.id}")
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = habit.title + if (habit.isPaused) " (Paused)" else "",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${habit.category} • 🔥 ${stats.currentStreak}d ${tr("streak", "স্ট্রিক")} • ${tr("Best", "সেরা")} ${stats.bestStreak}d • ${stats.successRatePercent}%",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(onClick = { onUpsertHabit(habit.copy(isFavorite = !habit.isFavorite)) }) {
                            Icon(if (habit.isFavorite) Icons.Default.Star else Icons.Outlined.StarBorder, contentDescription = "Favorite habit")
                        }
                        IconButton(onClick = { onUpsertHabit(habit.copy(isPaused = !habit.isPaused)) }) {
                            Icon(if (habit.isPaused) Icons.Default.PlayArrow else Icons.Default.PauseCircleOutline, contentDescription = "Pause or resume habit")
                        }
                        IconButton(onClick = { onDeleteHabit(habit.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete habit")
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    // 7-Day Mini Calendar Dots
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        last7Keys.forEach { dKey ->
                            val done = dKey in habitDates
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = dKey.takeLast(2),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (done) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TimeBlockingTab(
    profileId: Long,
    blocks: List<TimeBlockEntity>,
    onUpsertBlock: (TimeBlockEntity) -> Unit,
    onDeleteBlock: (Long) -> Unit,
    onNotify: (String) -> Unit
) {
    var dayOffset by remember { mutableIntStateOf(0) }
    var isWeeklyView by remember { mutableStateOf(false) }
    val selectedDateKey = remember(dayOffset) { StudyMasterRepository.todayDateKey(dayOffset) }
    val dayBlocks = remember(blocks, selectedDateKey) {
        blocks.filter { it.dateKey == selectedDateKey }.sortedBy { it.startMinutes }
    }
    val weekOffsets = remember { (0..6).toList() }

    var editingBlockId by remember { mutableStateOf<Long?>(null) }
    var title by remember { mutableStateOf("") }
    var blockType by remember { mutableStateOf("STUDY") }
    var startHour by remember { mutableIntStateOf(9) }
    var endHour by remember { mutableIntStateOf(10) }
    var conflictWarning by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("time_blocking_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = !isWeeklyView, onClick = { isWeeklyView = false }, label = { Text(tr("Daily", "দৈনিক")) })
                    FilterChip(selected = isWeeklyView, onClick = { isWeeklyView = true }, label = { Text(tr("Weekly", "সাপ্তাহিক")) })
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { dayOffset--; editingBlockId = null }) { Icon(Icons.Default.ChevronLeft, contentDescription = "Previous day") }
                    Text(
                        text = if (dayOffset == 0) tr("Today", "আজ") else selectedDateKey.takeLast(5),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = { dayOffset++; editingBlockId = null }) { Icon(Icons.Default.ChevronRight, contentDescription = "Next day") }
                }
            }
        }

        if (isWeeklyView) {
            item {
                ZoneCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                    Text(tr("7-Day Schedule Overview", "৭ দিনের টাইম ব্লক সারসংক্ষেপ"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        weekOffsets.forEach { offset ->
                            val dKey = StudyMasterRepository.todayDateKey(offset)
                            val count = blocks.count { it.dateKey == dKey }
                            val selected = offset == dayOffset
                            Surface(
                                onClick = { dayOffset = offset; editingBlockId = null },
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = dKey.takeLast(2),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "$count",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontFamily = JetBrainsMonoFamily,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f) else MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (editingBlockId != null) tr("Edit Time Block", "টাইম ব্লক সম্পাদনা")
                        else tr("24-Hour Time Block Builder", "২৪ ঘণ্টার টাইম ব্লক"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (editingBlockId != null) {
                        TextButton(onClick = {
                            editingBlockId = null
                            title = ""
                            conflictWarning = null
                        }) { Text(tr("Cancel", "বাতিল")) }
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = title, onValueChange = { title = it; conflictWarning = null }, label = { Text(tr("Block Title", "ব্লকের নাম")) }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("STUDY", "BREAK", "SLEEP", "PERSONAL").forEach { t ->
                        FilterChip(selected = blockType == t, onClick = { blockType = t }, label = { Text(t) })
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("${tr("Start", "শুরু")}: ${AcademicAndHabitEngine.formatMinutesOfDay(startHour * 60)} — ${tr("End", "শেষ")}: ${AcademicAndHabitEngine.formatMinutesOfDay(endHour * 60)}", fontFamily = JetBrainsMonoFamily)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Start", modifier = Modifier.width(44.dp), style = MaterialTheme.typography.labelSmall)
                    Slider(value = startHour.toFloat(), onValueChange = { startHour = it.toInt().coerceIn(0, 23); if (endHour <= startHour) endHour = (startHour + 1).coerceAtMost(24); conflictWarning = null }, valueRange = 0f..23f, modifier = Modifier.weight(1f))
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("End", modifier = Modifier.width(44.dp), style = MaterialTheme.typography.labelSmall)
                    Slider(value = endHour.toFloat(), onValueChange = { endHour = it.toInt().coerceIn(startHour + 1, 24); conflictWarning = null }, valueRange = 1f..24f, modifier = Modifier.weight(1f))
                }

                if (conflictWarning != null) {
                    Surface(color = MaterialTheme.colorScheme.errorContainer, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                            Text(conflictWarning!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onErrorContainer)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }

                Button(
                    onClick = {
                        if (title.isBlank()) return@Button
                        val startMin = startHour * 60
                        val endMin = endHour * 60
                        val conflicts = AcademicAndHabitEngine.findTimeBlockConflicts(
                            existingBlocks = blocks,
                            dateKey = selectedDateKey,
                            startMinutes = startMin,
                            endMinutes = endMin,
                            ignoreBlockId = editingBlockId ?: -1L
                        )
                        if (conflicts.isNotEmpty()) {
                            val first = conflicts.first()
                            conflictWarning = "Overlap detected with '${first.title}' (${AcademicAndHabitEngine.formatMinutesOfDay(first.startMinutes)}–${AcademicAndHabitEngine.formatMinutesOfDay(first.endMinutes)}). Adjust time to avoid conflict."
                        } else {
                            val existing = blocks.firstOrNull { it.id == editingBlockId }
                            onUpsertBlock(
                                TimeBlockEntity(
                                    id = editingBlockId ?: 0L,
                                    profileId = profileId,
                                    dateKey = selectedDateKey,
                                    title = title.trim(),
                                    blockType = blockType,
                                    startMinutes = startMin,
                                    endMinutes = endMin,
                                    isCompleted = existing?.isCompleted ?: false
                                )
                            )
                            val wasEdit = editingBlockId != null
                            editingBlockId = null
                            title = ""
                            conflictWarning = null
                            onNotify(if (wasEdit) "Time block updated!" else "Time block added!")
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text(if (editingBlockId != null) tr("Update Time Block", "ব্লক আপডেট করুন") else tr("Add Conflict-Checked Block", "টাইম ব্লক যোগ করুন"))
                }
            }
        }

        if (dayBlocks.isEmpty()) {
            item {
                EmptyStateBanner(
                    icon = Icons.Default.ViewTimeline,
                    title = tr("No time blocks for this day", "এই দিনের কোনো টাইম ব্লক নেই"),
                    subtitle = tr("Structure your 24 hours with color-coded study, break, and sleep blocks.", "পড়াশোনা, বিরতি ও ঘুমের ব্লক সাজান।")
                )
            }
        } else {
            items(dayBlocks, key = { it.id }) { block ->
                val accent = when (block.blockType) {
                    "STUDY" -> MaterialTheme.colorScheme.primary
                    "BREAK" -> MaterialTheme.colorScheme.tertiary
                    "SLEEP" -> Color(0xFF6366F1)
                    else -> MaterialTheme.colorScheme.secondary
                }
                ZoneCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.width(6.dp).height(44.dp).clip(RoundedCornerShape(4.dp)).background(accent))
                        Spacer(Modifier.width(12.dp))
                        Checkbox(checked = block.isCompleted, onCheckedChange = { onUpsertBlock(block.copy(isCompleted = it)) })
                        Column(modifier = Modifier.weight(1f)) {
                            Text(block.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                "${AcademicAndHabitEngine.formatMinutesOfDay(block.startMinutes)} – ${AcademicAndHabitEngine.formatMinutesOfDay(block.endMinutes)} • ${block.blockType}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = {
                            editingBlockId = block.id
                            title = block.title
                            blockType = block.blockType
                            startHour = (block.startMinutes / 60).coerceIn(0, 23)
                            endHour = (block.endMinutes / 60).coerceIn(startHour + 1, 24)
                            conflictWarning = null
                        }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit block")
                        }
                        IconButton(onClick = {
                            if (editingBlockId == block.id) editingBlockId = null
                            onDeleteBlock(block.id)
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete block")
                        }
                    }
                }
            }
        }
    }
}
