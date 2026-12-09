package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.core.tr
import com.example.data.local.*
import com.example.data.repository.StudyMasterRepository
import com.example.domain.AcademicAndHabitEngine
import com.example.ui.components.*

/**
 * Dedicated Productivity & Core Habit Analytics Screens:
 * Daily Goals, Weekly Goals, Monthly Goals, Study Bookmarks, Achievement Badges,
 * Weekly Reports, Monthly Reports, Study-Time Statistics, Habit Calendar, and Streak Tracking.
 */
@Composable
fun ProductivityAndHabitDedicatedRouter(
    toolId: String,
    profileId: Long,
    profile: StudentProfileEntity,
    todos: List<TodoItemEntity>,
    studySessions: List<StudySessionEntity>,
    habits: List<HabitEntity>,
    habitLogs: List<HabitLogEntity>,
    routines: List<RoutineEntity>,
    workspacePages: List<WorkspacePageEntity>,
    gameProgress: List<GameProgressEntity>,
    onUpsertTodo: (TodoItemEntity) -> Unit,
    onDeleteTodo: (Long) -> Unit,
    onUpsertWorkspacePage: (WorkspacePageEntity) -> Unit,
    onDeleteWorkspacePage: (Long) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    Column(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
        when (toolId) {
            "prod_daily_goals" -> GoalsHorizonScreen(profileId, "Daily Goal", tr("Daily Goals", "দৈনিক লক্ষ্য"), tr("Focused milestones for today", "আজকের গুরুত্বপূর্ণ লক্ষ্য"), todos, onUpsertTodo, onDeleteTodo, onBack)
            "prod_weekly_goals" -> GoalsHorizonScreen(profileId, "Weekly Goal", tr("Weekly Goals", "সাপ্তাহিক লক্ষ্য"), tr("Key outcomes for this week", "এই সপ্তাহের লক্ষ্য"), todos, onUpsertTodo, onDeleteTodo, onBack)
            "prod_monthly_goals" -> GoalsHorizonScreen(profileId, "Monthly Goal", tr("Monthly Goals", "মাসিক লক্ষ্য"), tr("Big milestones for the month", "এই মাসের লক্ষ্য"), todos, onUpsertTodo, onDeleteTodo, onBack)
            "prod_bookmarks" -> BookmarksDedicatedScreen(profileId, workspacePages.filter { it.pageType == "BOOKMARK" }, onUpsertWorkspacePage, onDeleteWorkspacePage, onBack)
            "prod_achievements" -> AchievementsDedicatedScreen(studySessions, habits, habitLogs, routines, gameProgress, onBack)
            "prod_weekly_reports" -> WeeklyReportsDedicatedScreen(studySessions, todos, habits, habitLogs, routines, onBack)
            "prod_monthly_reports" -> MonthlyReportsDedicatedScreen(profile, studySessions, todos, habits, habitLogs, routines, onBack)
            "prod_stats" -> StudyStatisticsDedicatedScreen(profile, studySessions, todos, habits, habitLogs, routines, onBack)
            "habit_calendar" -> HabitCalendarDedicatedScreen(habits, habitLogs, onBack)
            "habit_streaks" -> HabitStreaksDedicatedScreen(habits, habitLogs, onBack)
            else -> StudyStatisticsDedicatedScreen(profile, studySessions, todos, habits, habitLogs, routines, onBack)
        }
    }
}

@Composable
private fun GoalsHorizonScreen(
    profileId: Long,
    categoryKey: String,
    title: String,
    subtitle: String,
    todos: List<TodoItemEntity>,
    onUpsert: (TodoItemEntity) -> Unit,
    onDelete: (Long) -> Unit,
    onBack: () -> Unit
) {
    val itemsList = remember(todos, categoryKey) { todos.filter { it.category == categoryKey } }
    var text by remember { mutableStateOf("") }
    val progress = if (itemsList.isEmpty()) 0f else itemsList.count { it.isCompleted }.toFloat() / itemsList.size

    ToolTopBar(title = title, subtitle = subtitle, onBack = onBack)
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    AnimatedProgressRing(progress = progress, size = 68.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${itemsList.count { it.isCompleted }} / ${itemsList.size} ${tr("Achieved", "অর্জিত")}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(value = text, onValueChange = { text = it }, label = { Text(tr("New goal...", "নতুন লক্ষ্য...")) }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                Button(onClick = {
                    if (text.isNotBlank()) {
                        onUpsert(TodoItemEntity(profileId = profileId, title = text.trim(), category = categoryKey, priority = "HIGH", dueDateKey = StudyMasterRepository.todayDateKey()))
                        text = ""
                    }
                }, modifier = Modifier.fillMaxWidth().height(48.dp)) { Text(tr("Add Goal", "লক্ষ্য যোগ করুন")) }
            }
        }
        if (itemsList.isEmpty()) {
            item { EmptyStateBanner(Icons.Default.Flag, tr("No $categoryKey set yet", "কোনো লক্ষ্য সেট হয়নি"), tr("Add your first milestone above.", "উপরে আপনার প্রথম লক্ষ্য যোগ করুন।")) }
        } else {
            items(itemsList, key = { it.id }) { goal ->
                ZoneCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = goal.isCompleted, onCheckedChange = { onUpsert(goal.copy(isCompleted = it)) })
                        Text(goal.title, style = MaterialTheme.typography.titleSmall, textDecoration = if (goal.isCompleted) TextDecoration.LineThrough else TextDecoration.None, modifier = Modifier.weight(1f))
                        IconButton(onClick = { onDelete(goal.id) }) { Icon(Icons.Default.Delete, contentDescription = "Delete") }
                    }
                }
            }
        }
    }
}

@Composable
private fun BookmarksDedicatedScreen(
    profileId: Long,
    bookmarks: List<WorkspacePageEntity>,
    onUpsert: (WorkspacePageEntity) -> Unit,
    onDelete: (Long) -> Unit,
    onBack: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var urlOrNote by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Study Resource") }
    var search by remember { mutableStateOf("") }

    val filtered = remember(bookmarks, search) {
        if (search.isBlank()) bookmarks
        else bookmarks.filter { it.title.contains(search, true) || it.category.contains(search, true) || it.content.contains(search, true) }
    }

    ToolTopBar(title = tr("Bookmarks", "স্টাডি বুকমার্ক"), subtitle = tr("Saved study links & references", "সংরক্ষিত পড়ার লিংক ও নোট"), onBack = onBack)
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                label = { Text(tr("Search bookmarks...", "বুকমার্ক খুঁজুন...")) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Bookmark Title") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = urlOrNote, onValueChange = { urlOrNote = it }, label = { Text("URL / Chapter / Reference") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(10.dp))
                Button(onClick = {
                    if (title.isNotBlank()) {
                        onUpsert(WorkspacePageEntity(profileId = profileId, title = title.trim(), pageType = "BOOKMARK", category = category.ifBlank { "Study Resource" }.trim(), content = urlOrNote.trim()))
                        title = ""; urlOrNote = ""
                    }
                }, modifier = Modifier.fillMaxWidth().height(48.dp)) { Text(tr("Save Bookmark", "বুকমার্ক সংরক্ষণ")) }
            }
        }
        if (filtered.isEmpty()) {
            item { EmptyStateBanner(Icons.Default.Bookmark, tr("No bookmarks saved", "কোনো বুকমার্ক নেই"), tr("Save important textbook pages or online resources offline.", "গুরুত্বপূর্ণ অধ্যায় বা রিসোর্স সংরক্ষণ করুন।")) }
        } else {
            items(filtered, key = { it.id }) { bm ->
                ZoneCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Bookmark, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(bm.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("${bm.category} • ${bm.content}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = { onDelete(bm.id) }) { Icon(Icons.Default.Delete, contentDescription = "Delete") }
                    }
                }
            }
        }
    }
}

@Composable
private fun AchievementsDedicatedScreen(
    studySessions: List<StudySessionEntity>,
    habits: List<HabitEntity>,
    habitLogs: List<HabitLogEntity>,
    routines: List<RoutineEntity>,
    gameProgress: List<GameProgressEntity>,
    onBack: () -> Unit
) {
    val totalStudyMins = studySessions.sumOf { it.durationMinutes }
    val totalRoutineRuns = routines.sumOf { it.totalCompletions }
    val totalHabitCheckins = habitLogs.size
    val totalGameStars = gameProgress.sumOf { it.starsEarned }

    val badges = listOf(
        Triple("⏱️ Focus Starter", "Log 30+ minutes of study", totalStudyMins >= 30),
        Triple("🔥 Deep Scholar", "Log 180+ minutes of study", totalStudyMins >= 180),
        Triple("🌱 Habit Builder", "Complete 5+ habit check-ins", totalHabitCheckins >= 5),
        Triple("⚡ Routine Master", "Complete 3+ routines", totalRoutineRuns >= 3),
        Triple("⭐ Game Explorer", "Earn 6+ Educational Game stars", totalGameStars >= 6),
        Triple("🏆 Grand Achiever", "Earn 15+ Educational Game stars", totalGameStars >= 15)
    )
    val unlockedCount = badges.count { it.third }

    ToolTopBar(title = tr("Achievement Badges", "অর্জন ও ব্যাজসমূহ"), subtitle = "$unlockedCount / ${badges.size} ${tr("unlocked from real activity", "অর্জিত")}", onBack = onBack)
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    AnimatedProgressRing(progress = unlockedCount.toFloat() / badges.size, size = 76.dp, centerText = "$unlockedCount/${badges.size}")
                    Column {
                        Text(tr("Personal Milestone Progress", "ব্যক্তিগত অর্জনের অগ্রগতি"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("Study: ${totalStudyMins}m • Habits: $totalHabitCheckins • Stars: ⭐ $totalGameStars", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        items(badges) { (name, desc, unlocked) ->
            ZoneCard(modifier = Modifier.fillMaxWidth(), containerColor = if (unlocked) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f) else null) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Icon(if (unlocked) Icons.Default.Verified else Icons.Default.Lock, contentDescription = null, tint = if (unlocked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun WeeklyReportsDedicatedScreen(
    sessions: List<StudySessionEntity>,
    todos: List<TodoItemEntity>,
    habits: List<HabitEntity>,
    habitLogs: List<HabitLogEntity>,
    routines: List<RoutineEntity>,
    onBack: () -> Unit
) {
    val startKey = remember { StudyMasterRepository.todayDateKey(-6) }
    val endKey = remember { StudyMasterRepository.todayDateKey(0) }
    val analytics = remember(sessions, todos, habits, habitLogs, routines) {
        AcademicAndHabitEngine.computeAnalytics(sessions, todos, habits, habitLogs, routines)
    }
    val last7Set = remember { (0..6).map { StudyMasterRepository.todayDateKey(-it) }.toSet() }
    val weeklyHabitLogs = remember(habitLogs, last7Set) { habitLogs.count { it.dateKey in last7Set } }
    val weeklySubjects = remember(sessions, last7Set) {
        sessions.filter { it.dateKey in last7Set }
            .groupBy { it.subject }
            .mapValues { (_, list) -> list.sumOf { it.durationMinutes } }
            .toList()
            .sortedByDescending { it.second }
    }

    ToolTopBar(
        title = tr("Weekly Reports", "সাপ্তাহিক রিপোর্ট"),
        subtitle = "$startKey → $endKey",
        onBack = onBack
    )
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                Text(tr("7-Day Performance Overview", "৭ দিনের কাজের সারসংক্ষেপ"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text(tr("Study Time", "পড়ার সময়"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        AnimatedCounterText(analytics.weeklyStudyMinutes, "m")
                    }
                    Column {
                        Text(tr("Tasks Done", "সম্পন্ন কাজ"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${analytics.todoCompleted}/${analytics.todoTotal}", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.secondary)
                    }
                    Column {
                        Text(tr("Habit Logs", "অভ্যাস লগ"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        AnimatedCounterText(weeklyHabitLogs, "", color = MaterialTheme.colorScheme.tertiary)
                    }
                }
                Spacer(Modifier.height(12.dp))
                MiniBarChart(series = analytics.last7DaysSeries)
            }
        }
        item {
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                Text(tr("Weekly Subject Activity", "সপ্তাহের বিষয়ভিত্তিক পড়া"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                if (weeklySubjects.isEmpty()) {
                    Text(tr("No study sessions recorded in the past 7 days.", "গত ৭ দিনে কোনো পড়াশোনার সেশন লগ হয়নি।"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    val maxM = weeklySubjects.first().second.coerceAtLeast(1)
                    weeklySubjects.forEach { (subj, mins) ->
                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(subj, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                Text("$mins min", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                            }
                            LinearProgressIndicator(progress = { mins.toFloat() / maxM }, modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthlyReportsDedicatedScreen(
    profile: StudentProfileEntity,
    sessions: List<StudySessionEntity>,
    todos: List<TodoItemEntity>,
    habits: List<HabitEntity>,
    habitLogs: List<HabitLogEntity>,
    routines: List<RoutineEntity>,
    onBack: () -> Unit
) {
    val startKey = remember { StudyMasterRepository.todayDateKey(-29) }
    val endKey = remember { StudyMasterRepository.todayDateKey(0) }
    val analytics = remember(sessions, todos, habits, habitLogs, routines) {
        AcademicAndHabitEngine.computeAnalytics(sessions, todos, habits, habitLogs, routines)
    }
    val goalRatio = if (analytics.todoTotal == 0) 0f else analytics.todoCompleted.toFloat() / analytics.todoTotal
    val activeHabits = habits.filter { !it.isPaused }
    val last30Keys = remember { (0..29).map { StudyMasterRepository.todayDateKey(-it) }.toSet() }
    val monthHabitLogs = remember(habitLogs, last30Keys) { habitLogs.count { it.dateKey in last30Keys } }
    val habitConsistencyPct = if (activeHabits.isEmpty()) 0 else {
        ((monthHabitLogs.toDouble() / (activeHabits.size * 30.0)) * 100.0).toInt().coerceIn(0, 100)
    }

    // 4-week study minutes trend (Wk 1 = oldest, Wk 4 = latest)
    val weeklyTrend = remember(sessions) {
        (3 downTo 0).mapIndexed { idx, wBack ->
            val keys = ((wBack * 7) until ((wBack + 1) * 7)).map { StudyMasterRepository.todayDateKey(-it) }.toSet()
            val mins = sessions.filter { it.dateKey in keys }.sumOf { it.durationMinutes }
            "Wk ${idx + 1}" to mins
        }
    }

    ToolTopBar(
        title = tr("Monthly Reports", "মাসিক রিপোর্ট"),
        subtitle = "$startKey → $endKey",
        onBack = onBack
    )
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                Text(tr("30-Day Monthly Overview", "৩০ দিনের মাসিক সারসংক্ষেপ"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        AnimatedProgressRing(progress = goalRatio, size = 76.dp, strokeWidth = 8.dp)
                        Spacer(Modifier.height(4.dp))
                        Text(tr("Goals Done", "লক্ষ্য অর্জন"), style = MaterialTheme.typography.labelSmall)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        AnimatedProgressRing(progress = habitConsistencyPct / 100f, size = 76.dp, strokeWidth = 8.dp, activeColor = MaterialTheme.colorScheme.secondary)
                        Spacer(Modifier.height(4.dp))
                        Text(tr("Habit Consistency", "অভ্যাস ধারাবাহিকতা"), style = MaterialTheme.typography.labelSmall)
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text("• ${tr("Total Study Time", "মোট পড়ার সময়")}: ${analytics.monthlyStudyMinutes} min (${tr("Daily goal", "দৈনিক লক্ষ্য")}: ${profile.dailyStudyGoalMinutes}m)", style = MaterialTheme.typography.bodyMedium)
                Text("• ${tr("Routine Completions", "সম্পন্ন রুটিন")}: ${analytics.routineTotalCompletions}", style = MaterialTheme.typography.bodyMedium)
                Text("• ${tr("Active Habits Tracked", "সক্রিয় অভ্যাস")}: ${analytics.activeHabitsCount}", style = MaterialTheme.typography.bodyMedium)
            }
        }
        item {
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                Text(tr("4-Week Study Trend (Minutes)", "৪ সপ্তাহের পড়াশোনার ধারা"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                MiniBarChart(series = weeklyTrend, barColor = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun StudyStatisticsDedicatedScreen(
    profile: StudentProfileEntity,
    sessions: List<StudySessionEntity>,
    todos: List<TodoItemEntity>,
    habits: List<HabitEntity>,
    habitLogs: List<HabitLogEntity>,
    routines: List<RoutineEntity>,
    onBack: () -> Unit
) {
    var rangeMode by remember { mutableStateOf("WEEKLY") }
    val todayKey = remember { StudyMasterRepository.todayDateKey() }
    val analytics = remember(sessions, todos, habits, habitLogs, routines, todayKey) {
        AcademicAndHabitEngine.computeAnalytics(sessions, todos, habits, habitLogs, routines, todayKey)
    }

    val filteredSessions = remember(sessions, rangeMode, todayKey) {
        when (rangeMode) {
            "DAILY" -> sessions.filter { it.dateKey == todayKey }
            "WEEKLY" -> {
                val keys = (0..6).map { StudyMasterRepository.todayDateKey(-it) }.toSet()
                sessions.filter { it.dateKey in keys }
            }
            else -> {
                val keys = (0..29).map { StudyMasterRepository.todayDateKey(-it) }.toSet()
                sessions.filter { it.dateKey in keys }
            }
        }
    }
    val periodMinutes = filteredSessions.sumOf { it.durationMinutes }
    val periodSubjects = remember(filteredSessions) {
        filteredSessions.groupBy { it.subject }
            .mapValues { (_, list) -> list.sumOf { it.durationMinutes } }
            .toList()
            .sortedByDescending { it.second }
    }
    val goalRatio = (analytics.todayStudyMinutes.toFloat() / profile.dailyStudyGoalMinutes.coerceAtLeast(1)).coerceIn(0f, 1f)

    ToolTopBar(title = tr("Study-Time Statistics", "পড়াশোনার পরিসংখ্যান"), subtitle = tr("Daily, weekly & monthly focus data", "দৈনিক, সাপ্তাহিক ও মাসিক পরিসংখ্যান"), onBack = onBack)
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("DAILY" to tr("Daily", "দৈনিক"), "WEEKLY" to tr("Weekly", "সাপ্তাহিক"), "MONTHLY" to tr("Monthly", "মাসিক")).forEach { (id, label) ->
                    FilterChip(selected = rangeMode == id, onClick = { rangeMode = id }, label = { Text(label) })
                }
            }
        }
        item {
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    AnimatedProgressRing(progress = goalRatio, size = 84.dp, strokeWidth = 9.dp)
                    Column {
                        Text(tr("Tracked Focus Time", "সংরক্ষিত ফোকাস সময়"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        AnimatedCounterText(periodMinutes, " min", style = MaterialTheme.typography.headlineSmall)
                        Text("${filteredSessions.size} ${tr("sessions", "সেশন")} • ${tr("Today", "আজ")}: ${analytics.todayStudyMinutes}/${profile.dailyStudyGoalMinutes}m", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = tr("Only completed Study Timer and logged focus sessions are counted here—zero synthetic numbers.", "শুধুমাত্র সম্পন্ন স্টাডি টাইমার এবং লগ করা সেশনগুলো এখানে হিসাব করা হয়।"),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        item {
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                Text(tr("7-Day Study Activity", "৭ দিনের পড়াশোনা গ্রাফ"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                MiniBarChart(series = analytics.last7DaysSeries)
            }
        }
        item {
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                Text(tr("Subject Breakdown", "বিষয়ভিত্তিক বিশ্লেষণ"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                if (periodSubjects.isEmpty()) {
                    Text(tr("No study sessions recorded in this period.", "এই সময়ে কোনো সেশন রেকর্ড হয়নি।"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    val maxM = periodSubjects.first().second.coerceAtLeast(1)
                    periodSubjects.forEach { (subj, mins) ->
                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(subj, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                Text("${mins}m", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                            }
                            LinearProgressIndicator(progress = { mins.toFloat() / maxM }, modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HabitCalendarDedicatedScreen(
    habits: List<HabitEntity>,
    logs: List<HabitLogEntity>,
    onBack: () -> Unit
) {
    val last28Days = remember { (27 downTo 0).map { StudyMasterRepository.todayDateKey(-it) } }
    ToolTopBar(title = tr("Habit Calendar", "অভ্যাস ক্যালেন্ডার"), subtitle = tr("28-day habit completion heatmap", "২৮ দিনের অভ্যাস ক্যালেন্ডার"), onBack = onBack)

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                Text(tr("Last 28 Days Consistency", "গত ২৮ দিনের ধারাবাহিকতা"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                last28Days.chunked(7).forEach { week ->
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        week.forEach { key ->
                            val count = logs.count { it.dateKey == key }
                            val bg = when {
                                count >= 3 -> MaterialTheme.colorScheme.primary
                                count >= 1 -> MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            }
                            Box(modifier = Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)).background(bg), contentAlignment = Alignment.Center) {
                                Text(key.takeLast(2), style = MaterialTheme.typography.labelSmall, color = if (count >= 1) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
        if (habits.isEmpty()) {
            item { EmptyStateBanner(Icons.Default.CalendarToday, tr("No habits created yet", "কোনো অভ্যাস তৈরি হয়নি"), tr("Create habits in Habit Tracker to fill your heatmap calendar.", "অভ্যাস ট্র্যাকারে অভ্যাস যোগ করুন।")) }
        }
    }
}

@Composable
private fun HabitStreaksDedicatedScreen(
    habits: List<HabitEntity>,
    logs: List<HabitLogEntity>,
    onBack: () -> Unit
) {
    val todayKey = remember { StudyMasterRepository.todayDateKey() }
    val last7Keys = remember { (6 downTo 0).map { StudyMasterRepository.todayDateKey(-it) } }

    ToolTopBar(title = tr("Streak Tracking", "স্ট্রিক ট্র্যাকিং"), subtitle = tr("Current & best streaks by schedule", "বর্তমান ও সেরা স্ট্রিক"), onBack = onBack)

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                Text(tr("Fair Schedule-Aware Streaks", "ন্যায্য ও চাপমুক্ত স্ট্রিক"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = tr("Streaks are calculated strictly from recorded check-ins. Paused habits are protected and never treated as failures.", "শুধুমাত্র সংরক্ষিত চেক-ইন থেকে স্ট্রিক গণনা হয়। বিরতিতে থাকা অভ্যাস ব্যর্থতা হিসেবে ধরা হয় না।"),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (habits.isEmpty()) {
            item { EmptyStateBanner(Icons.Default.LocalFireDepartment, tr("No streaks yet", "এখনো কোনো স্ট্রিক নেই"), tr("Start tracking a habit to build your first streak.", "প্রথম স্ট্রিক গড়তে অভ্যাস শুরু করুন।")) }
        } else {
            items(habits, key = { it.id }) { h ->
                val st = AcademicAndHabitEngine.computeHabitStats(h.id, logs, todayKey)
                val habitDates = remember(logs, h.id) { logs.filter { it.habitId == h.id }.map { it.dateKey }.toSet() }
                ZoneCard(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(h.title + if (h.isPaused) " (${tr("Paused", "বিরতিতে")})" else "", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("🔥 Current: ${st.currentStreak}d • 🏆 Best: ${st.bestStreak}d • ${h.scheduleType}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        }
                        AnimatedProgressRing(progress = st.successRatePercent / 100f, size = 56.dp, strokeWidth = 6.dp)
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        last7Keys.forEach { dKey ->
                            val done = dKey in habitDates
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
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
