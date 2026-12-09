package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import com.example.core.LocalReduceMotion
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.notifications.ReminderNotificationHelper
import com.example.core.tr
import com.example.data.local.*
import com.example.data.repository.StudyMasterRepository
import com.example.ui.components.AnimatedProgressRing
import com.example.ui.components.EmptyStateBanner
import com.example.ui.components.ToolTopBar
import com.example.ui.components.ZoneCard
import com.example.ui.theme.JetBrainsMonoFamily
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

/**
 * Individual Study Management Screens:
 * Routine Maker, Daily Study Planner, Weekly Planner, Study Timer,
 * Revision Planner, To-Do List, Study Diary, Reminder Manager.
 */
@Composable
fun StudyManagementRouterScreen(
    toolId: String,
    profileId: Long,
    studySessions: List<StudySessionEntity>,
    todos: List<TodoItemEntity>,
    revisions: List<RevisionTopicEntity>,
    diaryNotes: List<NoteEntity>,
    reminders: List<ReminderEntity>,
    routines: List<RoutineEntity>,
    routineSteps: List<RoutineStepEntity>,
    onSaveRoutine: (RoutineEntity, List<Pair<String, Int>>) -> Unit,
    onDeleteRoutine: (Long) -> Unit,
    onLogSession: (subject: String, minutes: Int, mode: String) -> Unit,
    onUpsertTodo: (TodoItemEntity) -> Unit,
    onDeleteTodo: (Long) -> Unit,
    onUpsertRevision: (RevisionTopicEntity) -> Unit,
    onDeleteRevision: (Long) -> Unit,
    onUpsertDiary: (NoteEntity) -> Unit,
    onDeleteDiary: (Long) -> Unit,
    onUpsertReminder: (ReminderEntity) -> Unit,
    onDeleteReminder: (Long) -> Unit,
    onBack: () -> Unit,
    onNotify: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    Column(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
        when (toolId) {
            "study_routine_maker" -> RoutineMakerDedicatedScreen(
                profileId = profileId,
                routines = routines,
                allSteps = routineSteps,
                onSaveRoutine = onSaveRoutine,
                onDeleteRoutine = onDeleteRoutine,
                onBack = onBack,
                onNotify = onNotify
            )
            "study_daily_planner" -> DailyStudyPlannerScreen(
                profileId = profileId,
                todos = todos,
                onUpsert = onUpsertTodo,
                onDelete = onDeleteTodo,
                onBack = onBack
            )
            "study_weekly_planner" -> WeeklyPlannerScreen(
                profileId = profileId,
                todos = todos,
                onUpsert = onUpsertTodo,
                onDelete = onDeleteTodo,
                onBack = onBack
            )
            "study_todo" -> TodoListDedicatedScreen(
                profileId = profileId,
                todos = todos,
                onUpsert = onUpsertTodo,
                onDelete = onDeleteTodo,
                onBack = onBack
            )
            "study_timer" -> StudyTimerScreen(
                sessions = studySessions,
                onLogSession = { subj, mins, mode ->
                    onLogSession(subj, mins, mode)
                    onNotify("Saved $mins min study session for $subj!")
                },
                onBack = onBack
            )
            "study_revision" -> RevisionPlannerScreen(
                profileId = profileId,
                topics = revisions,
                onUpsert = onUpsertRevision,
                onDelete = onDeleteRevision,
                onBack = onBack
            )
            "study_diary" -> StudyDiaryScreen(
                profileId = profileId,
                entries = diaryNotes,
                onUpsert = onUpsertDiary,
                onDelete = onDeleteDiary,
                onBack = onBack
            )
            "study_reminders" -> ReminderManagerScreen(
                profileId = profileId,
                reminders = reminders,
                onUpsert = onUpsertReminder,
                onDelete = onDeleteReminder,
                onBack = onBack,
                onNotify = onNotify
            )
            else -> StudyTimerScreen(sessions = studySessions, onLogSession = onLogSession, onBack = onBack)
        }
    }
}

@Composable
private fun RoutineMakerDedicatedScreen(
    profileId: Long,
    routines: List<RoutineEntity>,
    allSteps: List<RoutineStepEntity>,
    onSaveRoutine: (RoutineEntity, List<Pair<String, Int>>) -> Unit,
    onDeleteRoutine: (Long) -> Unit,
    onBack: () -> Unit,
    onNotify: (String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var stepName by remember { mutableStateOf("") }
    var stepMinutes by remember { mutableStateOf("20") }
    var draftSteps by remember { mutableStateOf(listOf<Pair<String, Int>>()) }
    var autoAdvance by remember { mutableStateOf(true) }

    ToolTopBar(title = tr("Routine Maker", "রুটিন মেকার"), subtitle = tr("Design reusable step-by-step routines", "ধাপে ধাপে কাস্টম রুটিন তৈরি"), onBack = onBack)

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                Text(tr("Build New Routine", "নতুন রুটিন তৈরি করুন"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text(tr("Routine Name (e.g. Evening Study)", "রুটিনের নাম")) }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(value = stepName, onValueChange = { stepName = it }, label = { Text(tr("Step Title", "ধাপের নাম")) }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(value = stepMinutes, onValueChange = { stepMinutes = it }, label = { Text("Min") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.width(76.dp), singleLine = true)
                    FilledTonalIconButton(onClick = {
                        val mins = (stepMinutes.toIntOrNull() ?: 15).coerceIn(1, 180)
                        if (stepName.isNotBlank()) {
                            draftSteps = draftSteps + (stepName.trim() to mins * 60)
                            stepName = ""
                        }
                    }) { Icon(Icons.Default.Add, contentDescription = "Add step") }
                }
                if (draftSteps.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    draftSteps.forEachIndexed { idx, (name, secs) ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("${idx + 1}. $name (${secs / 60} min)", style = MaterialTheme.typography.bodySmall)
                            IconButton(onClick = { draftSteps = draftSteps.filterIndexed { i, _ -> i != idx } }) {
                                Icon(Icons.Default.Close, contentDescription = "Remove step", modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = autoAdvance, onCheckedChange = { autoAdvance = it })
                    Text(tr("Auto-advance to next step", "স্বয়ংক্রিয়ভাবে পরের ধাপে যান"), style = MaterialTheme.typography.bodySmall)
                }
                Button(
                    onClick = {
                        if (title.isNotBlank() && draftSteps.isNotEmpty()) {
                            onSaveRoutine(RoutineEntity(profileId = profileId, title = title.trim(), isTemplate = true, autoAdvance = autoAdvance), draftSteps)
                            onNotify("Saved routine '${title.trim()}'!")
                            title = ""; draftSteps = emptyList()
                        } else {
                            onNotify("Add a routine name and at least 1 step.")
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) { Text(tr("Save Routine Template", "রুটিন সংরক্ষণ করুন")) }
            }
        }
        item {
            Text(tr("Saved Routines (${routines.size})", "সংরক্ষিত রুটিনসমূহ"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        items(routines, key = { it.id }) { r ->
            val rSteps = allSteps.filter { it.routineId == r.id }.sortedBy { it.orderIndex }
            val totalMin = rSteps.sumOf { it.durationSeconds } / 60
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(r.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("${rSteps.size} steps • $totalMin min • Completed ${r.totalCompletions}×", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = { onDeleteRoutine(r.id) }) { Icon(Icons.Default.Delete, contentDescription = "Delete routine") }
                }
                if (rSteps.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    rSteps.forEachIndexed { idx, step ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.width(56.dp)
                            ) {
                                Text(
                                    text = "${step.durationSeconds / 60}m",
                                    fontFamily = JetBrainsMonoFamily,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary)
                            )
                            Text(
                                text = "${idx + 1}. ${step.title}",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyStudyPlannerScreen(
    profileId: Long,
    todos: List<TodoItemEntity>,
    onUpsert: (TodoItemEntity) -> Unit,
    onDelete: (Long) -> Unit,
    onBack: () -> Unit
) {
    val todayKey = remember { StudyMasterRepository.todayDateKey() }
    val todayTasks = remember(todos, todayKey) { todos.filter { it.dueDateKey == todayKey || it.category == "Daily Plan" } }
    var title by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf("HIGH") }
    val ratio = if (todayTasks.isEmpty()) 0f else todayTasks.count { it.isCompleted }.toFloat() / todayTasks.size

    ToolTopBar(title = tr("Daily Study Planner", "দৈনিক স্টাডি প্ল্যানার"), subtitle = "${tr("Today", "আজ")}: $todayKey", onBack = onBack)

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    AnimatedProgressRing(progress = ratio, size = 68.dp, strokeWidth = 7.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(tr("Today's Plan Progress", "আজকের পরিকল্পনার অগ্রগতি"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("${todayTasks.count { it.isCompleted }} / ${todayTasks.size} ${tr("sessions completed", "সেশন সম্পন্ন")}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text(tr("Study session for today", "আজকের পড়ার কাজ")) }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("HIGH", "MEDIUM", "LOW").forEach { p -> FilterChip(selected = priority == p, onClick = { priority = p }, label = { Text(p) }) }
                }
                Spacer(Modifier.height(8.dp))
                Button(onClick = {
                    if (title.isNotBlank()) {
                        onUpsert(TodoItemEntity(profileId = profileId, title = title.trim(), category = "Daily Plan", priority = priority, dueDateKey = todayKey))
                        title = ""
                    }
                }, modifier = Modifier.fillMaxWidth().height(48.dp)) { Text(tr("Add to Today's Plan", "আজকের পরিকল্পনায় যোগ করুন")) }
            }
        }
        if (todayTasks.isEmpty()) {
            item { EmptyStateBanner(Icons.Default.Today, tr("No study sessions planned today", "আজ কোনো সেশন নেই"), tr("Add your focused subjects above.", "উপরে আজকের পড়ার বিষয় যোগ করুন।")) }
        } else {
            items(todayTasks, key = { it.id }) { item ->
                ZoneCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = item.isCompleted, onCheckedChange = { onUpsert(item.copy(isCompleted = it)) })
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.title, style = MaterialTheme.typography.titleSmall, textDecoration = if (item.isCompleted) TextDecoration.LineThrough else TextDecoration.None)
                            Text(item.priority, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                        IconButton(onClick = { onDelete(item.id) }) { Icon(Icons.Default.Delete, contentDescription = "Delete") }
                    }
                }
            }
        }
    }
}

@Composable
private fun WeeklyPlannerScreen(
    profileId: Long,
    todos: List<TodoItemEntity>,
    onUpsert: (TodoItemEntity) -> Unit,
    onDelete: (Long) -> Unit,
    onBack: () -> Unit
) {
    val weekDays = remember {
        val dayFmt = SimpleDateFormat("EEE dd", Locale.US)
        (0..6).map { offset ->
            val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, offset) }
            StudyMasterRepository.todayDateKey(offset) to dayFmt.format(cal.time)
        }
    }
    var selectedDateKey by remember { mutableStateOf(weekDays.first().first) }
    var title by remember { mutableStateOf("") }
    val dayItems = remember(todos, selectedDateKey) { todos.filter { it.dueDateKey == selectedDateKey } }

    ToolTopBar(title = tr("Weekly Planner", "সাপ্তাহিক প্ল্যানার"), subtitle = tr("7-day structured study schedule", "৭ দিনের সুশৃঙ্খল পরিকল্পনা"), onBack = onBack)

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(weekDays) { (key, label) ->
                    FilterChip(selected = selectedDateKey == key, onClick = { selectedDateKey = key }, label = { Text(label) })
                }
            }
        }
        item {
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("${tr("Plan for", "পরিকল্পনা")} $selectedDateKey") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                Button(onClick = {
                    if (title.isNotBlank()) {
                        onUpsert(TodoItemEntity(profileId = profileId, title = title.trim(), category = "Weekly Plan", priority = "MEDIUM", dueDateKey = selectedDateKey))
                        title = ""
                    }
                }, modifier = Modifier.fillMaxWidth().height(48.dp)) { Text(tr("Schedule on Day", "এই দিনে যোগ করুন")) }
            }
        }
        if (dayItems.isEmpty()) {
            item { EmptyStateBanner(Icons.Default.DateRange, tr("Nothing scheduled for $selectedDateKey", "এই দিনে কোনো কাজ নেই"), tr("Pick any day above and add a study block or target.", "যেকোনো দিন বেছে নিয়ে কাজ যোগ করুন।")) }
        } else {
            items(dayItems, key = { it.id }) { item ->
                ZoneCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = item.isCompleted, onCheckedChange = { onUpsert(item.copy(isCompleted = it)) })
                        Text(item.title, style = MaterialTheme.typography.titleSmall, textDecoration = if (item.isCompleted) TextDecoration.LineThrough else TextDecoration.None, modifier = Modifier.weight(1f))
                        IconButton(onClick = { onDelete(item.id) }) { Icon(Icons.Default.Delete, contentDescription = "Delete") }
                    }
                }
            }
        }
    }
}

@Composable
private fun TodoListDedicatedScreen(
    profileId: Long,
    todos: List<TodoItemEntity>,
    onUpsert: (TodoItemEntity) -> Unit,
    onDelete: (Long) -> Unit,
    onBack: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf("MEDIUM") }
    var filter by remember { mutableStateOf("ALL") }

    val shown = remember(todos, filter) {
        when (filter) {
            "OPEN" -> todos.filter { !it.isCompleted }
            "DONE" -> todos.filter { it.isCompleted }
            "HIGH" -> todos.filter { it.priority == "HIGH" && !it.isCompleted }
            else -> todos
        }
    }

    ToolTopBar(title = tr("To-Do List", "কাজের তালিকা"), subtitle = "${todos.count { !it.isCompleted }} ${tr("remaining", "বাকি")}", onBack = onBack)

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text(tr("Add a new task", "নতুন কাজ যোগ করুন")) }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("LOW", "MEDIUM", "HIGH").forEach { p -> FilterChip(selected = priority == p, onClick = { priority = p }, label = { Text(p) }) }
                }
                Spacer(Modifier.height(8.dp))
                Button(onClick = {
                    if (title.isNotBlank()) {
                        onUpsert(TodoItemEntity(profileId = profileId, title = title.trim(), category = "To-Do", priority = priority, dueDateKey = StudyMasterRepository.todayDateKey()))
                        title = ""
                    }
                }, modifier = Modifier.fillMaxWidth().height(48.dp)) { Text(tr("Add Task", "কাজ যোগ করুন")) }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("ALL", "OPEN", "HIGH", "DONE").forEach { f -> FilterChip(selected = filter == f, onClick = { filter = f }, label = { Text(f) }) }
            }
        }
        if (shown.isEmpty()) {
            item { EmptyStateBanner(Icons.Default.Checklist, tr("No tasks in this filter", "কোনো কাজ নেই"), tr("Create tasks above to stay organized.", "উপরে নতুন কাজ যোগ করুন।")) }
        } else {
            items(shown, key = { it.id }) { item ->
                ZoneCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = item.isCompleted, onCheckedChange = { onUpsert(item.copy(isCompleted = it)) })
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.title, style = MaterialTheme.typography.titleSmall, textDecoration = if (item.isCompleted) TextDecoration.LineThrough else TextDecoration.None)
                            Text("${item.priority} • ${item.category}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = { onDelete(item.id) }) { Icon(Icons.Default.Delete, contentDescription = "Delete") }
                    }
                }
            }
        }
    }
}

@Composable
private fun StudyTimerScreen(
    sessions: List<StudySessionEntity>,
    onLogSession: (String, Int, String) -> Unit,
    onBack: () -> Unit
) {
    val reduceMotion = LocalReduceMotion.current
    var subject by remember { mutableStateOf("Mathematics") }
    var isBreakMode by remember { mutableStateOf(false) }
    var presetMinutes by remember { mutableIntStateOf(25) }
    var remainingSeconds by remember { mutableIntStateOf(25 * 60) }
    var isRunning by remember { mutableStateOf(false) }
    var elapsedSeconds by remember { mutableIntStateOf(0) }

    val pulseTransition = rememberInfiniteTransition(label = "timer_pulse")
    val ringScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isRunning && !reduceMotion) 1.035f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "timer_ring_scale"
    )

    LaunchedEffect(isRunning) {
        while (isRunning && remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds--
            elapsedSeconds++
            if (remainingSeconds == 0) {
                isRunning = false
                if (!isBreakMode) {
                    onLogSession(subject, (elapsedSeconds / 60).coerceAtLeast(1), "POMODORO")
                }
                elapsedSeconds = 0
            }
        }
    }

    val progress = 1f - (remainingSeconds.toFloat() / (presetMinutes * 60).coerceAtLeast(1))

    ToolTopBar(title = tr("Study Timer", "স্টাডি টাইমার"), subtitle = tr("Focus & Break Pomodoro timer", "ফোকাস ও বিরতি টাইমার"), onBack = onBack)

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                // Separate Focus and Break Mode selector
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !isBreakMode,
                        onClick = {
                            if (!isRunning) {
                                isBreakMode = false
                                presetMinutes = 25
                                remainingSeconds = 25 * 60
                                elapsedSeconds = 0
                            }
                        },
                        label = { Text(tr("Focus Session", "ফোকাস সেশন")) }
                    )
                    FilterChip(
                        selected = isBreakMode,
                        onClick = {
                            if (!isRunning) {
                                isBreakMode = true
                                presetMinutes = 5
                                remainingSeconds = 5 * 60
                                elapsedSeconds = 0
                            }
                        },
                        label = { Text(tr("Break", "বিরতি")) }
                    )
                }
                Spacer(Modifier.height(10.dp))
                if (!isBreakMode) {
                    OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text(tr("Study Subject", "পড়াশোনার বিষয়")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(10.dp))
                }
                val presetList = if (isBreakMode) listOf(5, 10, 15) else listOf(15, 25, 45, 60)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    presetList.forEach { m ->
                        FilterChip(
                            selected = presetMinutes == m,
                            onClick = {
                                if (!isRunning) {
                                    presetMinutes = m
                                    remainingSeconds = m * 60
                                    elapsedSeconds = 0
                                }
                            },
                            label = { Text("${m}m") }
                        )
                    }
                }
                Spacer(Modifier.height(18.dp))
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    AnimatedProgressRing(
                        progress = progress,
                        size = 174.dp,
                        strokeWidth = 12.dp,
                        activeColor = if (isBreakMode) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                        centerText = String.format(Locale.US, "%02d:%02d", remainingSeconds / 60, remainingSeconds % 60),
                        modifier = Modifier.scale(ringScale).testTag("study_timer_clock")
                    )
                }
                Spacer(Modifier.height(16.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(onClick = { isRunning = !isRunning }, modifier = Modifier.weight(1f).height(50.dp).testTag("study_timer_start_button"), shape = RoundedCornerShape(14.dp)) {
                        Icon(if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(if (isRunning) tr("Pause", "বিরতি") else tr("Start", "শুরু"))
                    }
                    OutlinedButton(
                        onClick = {
                            isRunning = false
                            if (!isBreakMode && elapsedSeconds >= 60) onLogSession(subject, elapsedSeconds / 60, "FOCUS")
                            remainingSeconds = presetMinutes * 60; elapsedSeconds = 0
                        },
                        modifier = Modifier.weight(1f).height(50.dp), shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.Stop, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(if (isBreakMode) tr("Reset", "রিসেট") else tr("Finish & Save", "শেষ ও সংরক্ষণ"))
                    }
                }
                if (!isBreakMode) {
                    TextButton(onClick = { onLogSession(subject, presetMinutes, "MANUAL_LOG") }, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                        Text(tr("+ Log Completed ${presetMinutes}m Session", "+ সম্পন্ন ${presetMinutes} মি. সেশন লগ করুন"))
                    }
                }
            }
        }
        item { Text(tr("Logged Study Sessions", "সংরক্ষিত পড়াশোনার সেশন"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
        if (sessions.isEmpty()) {
            item { EmptyStateBanner(Icons.Default.Timer, tr("No sessions logged yet", "এখনো কোনো সেশন লগ হয়নি"), tr("Run the focus timer to track real stats.", "প্রকৃত পরিসংখ্যান দেখতে টাইমার চালু করুন।")) }
        } else {
            items(sessions.take(15), key = { it.id }) { s ->
                ZoneCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text(s.subject, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("${s.dateKey} • ${s.mode}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text("${s.durationMinutes} min", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

@Composable
private fun RevisionPlannerScreen(
    profileId: Long,
    topics: List<RevisionTopicEntity>,
    onUpsert: (RevisionTopicEntity) -> Unit,
    onDelete: (Long) -> Unit,
    onBack: () -> Unit
) {
    var subject by remember { mutableStateOf("") }
    var topic by remember { mutableStateOf("") }

    ToolTopBar(title = tr("Revision Planner", "রিভিশন প্ল্যানার"), subtitle = tr("Spaced topic review tracker", "অধ্যায়ভিত্তিক রিভিশন"), onBack = onBack)

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text(tr("Subject", "বিষয়")) }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = topic, onValueChange = { topic = it }, label = { Text(tr("Chapter / Topic", "অধ্যায় / টপিক")) }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(10.dp))
                Button(onClick = {
                    if (subject.isNotBlank() && topic.isNotBlank()) {
                        onUpsert(RevisionTopicEntity(profileId = profileId, subject = subject.trim(), topic = topic.trim(), confidenceLevel = 2, nextReviewDateKey = StudyMasterRepository.todayDateKey(1)))
                        subject = ""; topic = ""
                    }
                }, modifier = Modifier.fillMaxWidth().height(48.dp)) { Text(tr("Add Revision Topic", "রিভিশন টপিক যোগ করুন")) }
            }
        }
        items(topics, key = { it.id }) { rev ->
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(rev.subject, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                        Text(rev.topic, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("${tr("Reviews", "রিভিশন")}: ${rev.reviewCount} • ${tr("Next", "পরবর্তী")}: ${rev.nextReviewDateKey} • ${tr("Mastery", "দক্ষতা")}: ${rev.confidenceLevel}/5", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = { onDelete(rev.id) }) { Icon(Icons.Default.Delete, contentDescription = "Delete topic") }
                }
                Spacer(Modifier.height(8.dp))
                Button(onClick = {
                    val nextConf = (rev.confidenceLevel + 1).coerceAtMost(5)
                    val gapDays = when (nextConf) { 1 -> 1; 2 -> 2; 3 -> 4; 4 -> 7; else -> 14 }
                    onUpsert(rev.copy(confidenceLevel = nextConf, reviewCount = rev.reviewCount + 1, nextReviewDateKey = StudyMasterRepository.todayDateKey(gapDays), lastReviewedAt = System.currentTimeMillis()))
                }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Check, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(tr("Mark Reviewed (+Spaced Interval)", "রিভিশন সম্পন্ন"))
                }
            }
        }
    }
}

@Composable
private fun StudyDiaryScreen(
    profileId: Long,
    entries: List<NoteEntity>,
    onUpsert: (NoteEntity) -> Unit,
    onDelete: (Long) -> Unit,
    onBack: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }

    ToolTopBar(title = tr("Private Study Diary", "ব্যক্তিগত স্টাডি ডায়েরি"), subtitle = tr("Hidden from Parent Mode", "অভিভাবক মোড থেকে গোপন"), onBack = onBack)
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text(tr("Entry Title", "শিরোনাম")) }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text(tr("Today's reflection...", "আজকের ভাবনা...")) }, minLines = 3, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(10.dp))
                Button(onClick = {
                    if (title.isNotBlank() || body.isNotBlank()) {
                        onUpsert(NoteEntity(profileId = profileId, title = title.ifBlank { "Diary — ${StudyMasterRepository.todayDateKey()}" }, content = body.trim(), category = "Diary", folder = "Private Diary", isPrivateDiary = true))
                        title = ""; body = ""
                    }
                }, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                    Icon(Icons.Default.Lock, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(tr("Save Private Entry", "ব্যক্তিগত ডায়েরি সংরক্ষণ"))
                }
            }
        }
        items(entries, key = { it.id }) { entry ->
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(entry.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    IconButton(onClick = { onDelete(entry.id) }) { Icon(Icons.Default.Delete, contentDescription = "Delete entry") }
                }
                Text(entry.content, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun ReminderManagerScreen(
    profileId: Long,
    reminders: List<ReminderEntity>,
    onUpsert: (ReminderEntity) -> Unit,
    onDelete: (Long) -> Unit,
    onBack: () -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf("") }
    var minutesAhead by remember { mutableIntStateOf(30) }
    var hasPerm by remember { mutableStateOf(ReminderNotificationHelper.hasPermission(context)) }

    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasPerm = granted
        onNotify(if (granted) "Notification permission granted!" else "Permission denied — reminders saved locally.")
    }
    val fmt = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.US) }

    ToolTopBar(title = tr("Reminder Manager", "রিমাইন্ডার ম্যানেজার"), onBack = onBack)
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (!hasPerm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            item {
                ZoneCard(modifier = Modifier.fillMaxWidth()) {
                    Text(tr("Enable Android Notifications", "নোটিফিকেশন অনুমতি দিন"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Button(onClick = { permLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }) { Text(tr("Grant Permission", "অনুমতি দিন")) }
                }
            }
        }
        item {
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text(tr("Reminder Title", "রিমাইন্ডারের শিরোনাম")) }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(5, 15, 30, 60, 120).forEach { m -> FilterChip(selected = minutesAhead == m, onClick = { minutesAhead = m }, label = { Text("+${m}m") }) }
                }
                Spacer(Modifier.height(10.dp))
                Button(onClick = {
                    if (title.isNotBlank()) {
                        val triggerAt = System.currentTimeMillis() + minutesAhead * 60_000L
                        onUpsert(ReminderEntity(profileId = profileId, title = title.trim(), triggerAtMillis = triggerAt))
                        ReminderNotificationHelper.scheduleReminder(context, (triggerAt % Int.MAX_VALUE).toInt(), "Study Master Reminder", title.trim(), triggerAt)
                        onNotify("Scheduled reminder in $minutesAhead minutes!")
                        title = ""
                    }
                }, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                    Icon(Icons.Default.NotificationsActive, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(tr("Schedule Reminder", "রিমাইন্ডার সেট করুন"))
                }
            }
        }
        items(reminders, key = { it.id }) { rem ->
            ZoneCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(rem.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(fmt.format(Date(rem.triggerAtMillis)), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = rem.isEnabled, onCheckedChange = { onUpsert(rem.copy(isEnabled = it)) })
                    IconButton(onClick = { onDelete(rem.id) }) { Icon(Icons.Default.Delete, contentDescription = "Delete reminder") }
                }
            }
        }
    }
}
