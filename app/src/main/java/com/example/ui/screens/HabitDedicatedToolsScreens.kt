package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.unit.dp
import com.example.core.tr
import com.example.data.local.HabitEntity
import com.example.data.local.HabitLogEntity
import com.example.data.local.RoutineEntity
import com.example.data.repository.StudyMasterRepository
import com.example.domain.AcademicAndHabitEngine
import com.example.ui.components.*
import com.example.ui.theme.JetBrainsMonoFamily

/**
 * 6 Dedicated Smart Habit & Routine Screens (PDF Pages 39–44):
 * 38. Habit Progress Charts
 * 39. Custom Habit Creator
 * 40. Daily Habit Goals
 * 41. Weekly Habit Goals
 * 42. Monthly Habit Reports
 * 43. Routine Templates
 */
@Composable
fun HabitExtendedToolsRouter(
    toolId: String,
    profileId: Long,
    habits: List<HabitEntity>,
    habitLogs: List<HabitLogEntity>,
    onUpsertHabit: (HabitEntity) -> Unit,
    onToggleHabitDate: (Long, String, Boolean) -> Unit,
    onSaveRoutine: (RoutineEntity, List<Pair<String, Int>>) -> Unit,
    onNotify: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    Column(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
        when (toolId) {
            "habit_progress_charts" -> HabitProgressChartsScreen(habits, habitLogs, onBack)
            "habit_custom_creator" -> CustomHabitCreatorScreen(profileId, onUpsertHabit, onNotify, onBack)
            "habit_daily_goals" -> DailyHabitGoalsScreen(habits, habitLogs, onToggleHabitDate, onBack)
            "habit_weekly_goals" -> WeeklyHabitGoalsScreen(habits, habitLogs, onToggleHabitDate, onBack)
            "habit_monthly_reports" -> MonthlyHabitReportsScreen(habits, habitLogs, onBack)
            "habit_routine_templates" -> RoutineTemplatesGalleryScreen(profileId, onSaveRoutine, onNotify, onBack)
            else -> HabitProgressChartsScreen(habits, habitLogs, onBack)
        }
    }
}

@Composable
private fun HabitProgressChartsScreen(
    habits: List<HabitEntity>,
    logs: List<HabitLogEntity>,
    onBack: () -> Unit
) {
    val todayKey = remember { StudyMasterRepository.todayDateKey() }
    var selectedHabitId by remember(habits) { mutableStateOf<Long?>(null) }
    var monthlyRange by remember { mutableStateOf(false) }

    val filteredLogs = remember(logs, selectedHabitId) {
        if (selectedHabitId == null) logs else logs.filter { it.habitId == selectedHabitId }
    }
    val chartSeries = remember(filteredLogs, monthlyRange) {
        if (!monthlyRange) {
            (6 downTo 0).map { offset ->
                val k = StudyMasterRepository.todayDateKey(-offset)
                k.takeLast(2) to filteredLogs.count { it.dateKey == k }
            }
        } else {
            (3 downTo 0).mapIndexed { idx, wBack ->
                val keys = ((wBack * 7) until ((wBack + 1) * 7)).map { StudyMasterRepository.todayDateKey(-it) }.toSet()
                "Wk ${idx + 1}" to filteredLogs.count { it.dateKey in keys }
            }
        }
    }
    val successRate = remember(habits, logs, selectedHabitId, todayKey) {
        if (habits.isEmpty()) 0
        else if (selectedHabitId != null) {
            AcademicAndHabitEngine.computeHabitStats(selectedHabitId!!, logs, todayKey).successRatePercent
        } else {
            habits.map { AcademicAndHabitEngine.computeHabitStats(it.id, logs, todayKey).successRatePercent }.average().toInt()
        }
    }

    ToolTopBar(
        title = tr("Habit Progress Charts", "অভ্যাস অগ্রগতি চার্ট"),
        subtitle = tr("Weekly & monthly consistency trends", "সাপ্তাহিক ও মাসিক ধারাবাহিকতা"),
        onBack = onBack
    )
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (habits.isEmpty()) {
            item {
                EmptyStateBanner(
                    icon = Icons.Default.BarChart,
                    title = tr("No habit data yet", "কোনো অভ্যাসের তথ্য নেই"),
                    subtitle = tr("Add habits and log daily check-ins to visualize your real consistency charts.", "অভ্যাস যোগ করুন এবং দৈনিক চেক-ইন করুন।")
                )
            }
        } else {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(selected = selectedHabitId == null, onClick = { selectedHabitId = null }, label = { Text(tr("All Habits", "সব অভ্যাস")) })
                    }
                    items(habits, key = { it.id }) { h ->
                        FilterChip(selected = selectedHabitId == h.id, onClick = { selectedHabitId = h.id }, label = { Text(h.title) })
                    }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = !monthlyRange, onClick = { monthlyRange = false }, label = { Text(tr("Last 7 Days", "গত ৭ দিন")) })
                    FilterChip(selected = monthlyRange, onClick = { monthlyRange = true }, label = { Text(tr("4-Week Trend", "৪ সপ্তাহ")) })
                }
            }
            item {
                ZoneCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        AnimatedProgressRing(progress = successRate / 100f, size = 78.dp, strokeWidth = 8.dp)
                        Column {
                            Text(tr("30-Day Success Rate", "৩০ দিনের সাফল্যের হার"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("${filteredLogs.size} ${tr("total check-ins recorded", "টি চেক-ইন সংরক্ষিত")}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            item {
                ZoneCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = if (monthlyRange) tr("Weekly Check-Ins (Last 4 Weeks)", "সাপ্তাহিক চেক-ইন") else tr("Daily Check-Ins (Last 7 Days)", "দৈনিক চেক-ইন"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(10.dp))
                    MiniBarChart(series = chartSeries, valueSuffix = "", barColor = MaterialTheme.colorScheme.secondary)
                }
            }
        }
    }
}

@Composable
private fun CustomHabitCreatorScreen(
    profileId: Long,
    onUpsertHabit: (HabitEntity) -> Unit,
    onNotify: (String) -> Unit,
    onBack: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Study") }
    var frequency by remember { mutableStateOf("DAILY") }
    var reminderEnabled by remember { mutableStateOf(false) }
    var reminderTime by remember { mutableStateOf("08:00 AM") }

    ToolTopBar(
        title = tr("Custom Habit Creator", "কাস্টম অভ্যাস তৈরি"),
        subtitle = tr("Guided builder with live preview", "লাইভ প্রিভিউ সহ অভ্যাস তৈরি"),
        onBack = onBack
    )
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Live Preview Card
        item {
            ZoneCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            ) {
                Text(tr("Live Habit Card Preview", "লাইভ প্রিভিউ"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                        modifier = Modifier.size(44.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title.ifBlank { tr("Your New Habit", "আপনার নতুন অভ্যাস") },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "$category • $frequency" + if (reminderEnabled) " • ⏰ $reminderTime" else "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Guided Form
        item {
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(tr("Habit Name", "অভ্যাসের নাম")) },
                    placeholder = { Text("e.g., Practice 15 math problems") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                Text(tr("Category", "বিভাগ"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                @OptIn(ExperimentalLayoutApi::class)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Morning", "Study", "Reading", "Healthy", "Personal").forEach { c ->
                        FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(tr("Schedule Frequency", "সময়সূচি"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("DAILY", "WEEKLY", "CUSTOM").forEach { f ->
                        FilterChip(selected = frequency == f, onClick = { frequency = f }, label = { Text(f) })
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(tr("Include Optional Reminder Label", "রিমাইন্ডার সময় যোগ করুন"), style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = reminderEnabled, onCheckedChange = { reminderEnabled = it })
                }
                if (reminderEnabled) {
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(
                        value = reminderTime,
                        onValueChange = { reminderTime = it },
                        label = { Text(tr("Preferred Time", "পছন্দের সময়")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = {
                        if (title.isBlank()) {
                            onNotify("Please enter a habit name first.")
                        } else {
                            onUpsertHabit(
                                HabitEntity(
                                    profileId = profileId,
                                    title = title.trim(),
                                    category = category,
                                    scheduleType = frequency,
                                    reminderTime = if (reminderEnabled) reminderTime.trim() else ""
                                )
                            )
                            onNotify("Created habit '${title.trim()}'!")
                            title = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Icon(Icons.Default.Check, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(tr("Save Custom Habit", "কাস্টম অভ্যাস সংরক্ষণ"))
                }
            }
        }
    }
}

@Composable
private fun DailyHabitGoalsScreen(
    habits: List<HabitEntity>,
    logs: List<HabitLogEntity>,
    onToggleDate: (Long, String, Boolean) -> Unit,
    onBack: () -> Unit
) {
    val todayKey = remember { StudyMasterRepository.todayDateKey() }
    val activeHabits = remember(habits) { habits.filter { !it.isPaused } }
    val completedCount = remember(activeHabits, logs, todayKey) {
        activeHabits.count { h -> logs.any { it.habitId == h.id && it.dateKey == todayKey } }
    }
    val progress = if (activeHabits.isEmpty()) 0f else completedCount.toFloat() / activeHabits.size

    ToolTopBar(
        title = tr("Daily Habit Goals", "দৈনিক অভ্যাস লক্ষ্য"),
        subtitle = "${tr("Today", "আজ")}: $todayKey",
        onBack = onBack
    )
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    AnimatedProgressRing(progress = progress, size = 78.dp, strokeWidth = 8.dp)
                    Column {
                        Text(tr("Today's Habit Targets", "আজকের অভ্যাস লক্ষ্য"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("$completedCount / ${activeHabits.size} ${tr("completed today", "আজ সম্পন্ন")}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        if (activeHabits.isEmpty()) {
            item { EmptyStateBanner(Icons.Default.Checklist, tr("No active habits", "কোনো সক্রিয় অভ্যাস নেই"), tr("Create a habit in Custom Habit Creator or Habit Tracker.", "নতুন অভ্যাস তৈরি করুন।")) }
        } else {
            items(activeHabits, key = { it.id }) { h ->
                val done = logs.any { it.habitId == h.id && it.dateKey == todayKey }
                ZoneCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = done, onCheckedChange = { onToggleDate(h.id, todayKey, done) })
                        Column(modifier = Modifier.weight(1f)) {
                            Text(h.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("${h.category} • ${h.scheduleType}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (done) {
                            Icon(Icons.Default.Verified, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WeeklyHabitGoalsScreen(
    habits: List<HabitEntity>,
    logs: List<HabitLogEntity>,
    onToggleDate: (Long, String, Boolean) -> Unit,
    onBack: () -> Unit
) {
    val last7Keys = remember { (6 downTo 0).map { StudyMasterRepository.todayDateKey(-it) } }
    val activeHabits = remember(habits) { habits.filter { !it.isPaused } }
    val totalWeeklyDone = remember(activeHabits, logs, last7Keys) {
        val set = last7Keys.toSet()
        logs.count { l -> l.dateKey in set && activeHabits.any { it.id == l.habitId } }
    }

    ToolTopBar(
        title = tr("Weekly Habit Goals", "সাপ্তাহিক অভ্যাস লক্ষ্য"),
        subtitle = tr("7-day completion dots per habit", "প্রতিটি অভ্যাসের ৭ দিনের অগ্রগতি"),
        onBack = onBack
    )
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text(tr("Weekly Summary", "সাপ্তাহিক সারসংক্ষেপ"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("${activeHabits.size} ${tr("active habits", "সক্রিয় অভ্যাস")} • ${tr("Tap any day dot to toggle", "ট্যাপ করে দিন আপডেট করুন")}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    AnimatedCounterText(totalWeeklyDone, " ✓")
                }
            }
        }
        if (activeHabits.isEmpty()) {
            item { EmptyStateBanner(Icons.Default.CalendarViewWeek, tr("No active habits", "কোনো সক্রিয় অভ্যাস নেই"), tr("Create habits to track your 7-day consistency.", "৭ দিনের লক্ষ্য দেখতে অভ্যাস যোগ করুন।")) }
        } else {
            items(activeHabits, key = { it.id }) { h ->
                val doneDates = remember(logs, h.id) { logs.filter { it.habitId == h.id }.map { it.dateKey }.toSet() }
                val weekHits = last7Keys.count { it in doneDates }
                ZoneCard(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(h.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        Text("$weekHits / 7", fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        last7Keys.forEach { dKey ->
                            val isDone = dKey in doneDates
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(if (isDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                                    .clickable { onToggleDate(h.id, dKey, isDone) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = dKey.takeLast(2),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isDone) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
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
private fun MonthlyHabitReportsScreen(
    habits: List<HabitEntity>,
    logs: List<HabitLogEntity>,
    onBack: () -> Unit
) {
    val todayKey = remember { StudyMasterRepository.todayDateKey() }
    val weeklyTrend = remember(logs) {
        (3 downTo 0).mapIndexed { idx, wBack ->
            val keys = ((wBack * 7) until ((wBack + 1) * 7)).map { StudyMasterRepository.todayDateKey(-it) }.toSet()
            "Wk ${idx + 1}" to logs.count { it.dateKey in keys }
        }
    }

    ToolTopBar(
        title = tr("Monthly Habit Reports", "মাসিক অভ্যাস রিপোর্ট"),
        subtitle = tr("30-day completion & consistency", "৩০ দিনের ধারাবাহিকতা ও রিপোর্ট"),
        onBack = onBack
    )
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                Text(tr("4-Week Habit Trend", "৪ সপ্তাহের অভ্যাসের ধারা"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                MiniBarChart(series = weeklyTrend, valueSuffix = "", barColor = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = tr("Paused or unscheduled days are distinguished from missed days so reports remain fair.", "বিরতি বা অনির্ধারিত দিনগুলো বাদ দিয়ে সঠিক ধারাবাহিকতা দেখানো হয়।"),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (habits.isEmpty()) {
            item { EmptyStateBanner(Icons.Default.Assessment, tr("No habit records yet", "কোনো অভ্যাসের রেকর্ড নেই"), tr("Create and log habits to see your monthly breakdown.", "মাসিক বিশ্লেষণ দেখতে অভ্যাস লগ করুন।")) }
        } else {
            items(habits, key = { it.id }) { h ->
                val stats = AcademicAndHabitEngine.computeHabitStats(h.id, logs, todayKey)
                val scheduledDays = if (h.scheduleType == "WEEKLY") 12 else 30
                val rate = if (h.isPaused) stats.successRatePercent else ((stats.last30DaysCompleted.toDouble() / scheduledDays) * 100.0).toInt().coerceIn(0, 100)
                ZoneCard(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(h.title + if (h.isPaused) " (Paused)" else "", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("${stats.last30DaysCompleted} / $scheduledDays scheduled days • Best streak: ${stats.bestStreak}d", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        AnimatedProgressRing(progress = rate / 100f, size = 56.dp, strokeWidth = 6.dp)
                    }
                }
            }
        }
    }
}

private data class CuratedRoutineTemplate(
    val titleEn: String,
    val titleBn: String,
    val tag: String,
    val steps: List<Pair<String, Int>> // step title to duration seconds
)

private val ROUTINE_TEMPLATES_GALLERY = listOf(
    CuratedRoutineTemplate(
        titleEn = "Morning Study Kickstart",
        titleBn = "সকালের পড়াশোনা শুরু",
        tag = "Morning",
        steps = listOf(
            "Hydrate & Stretch" to 5 * 60,
            "Review Today's Priorities" to 10 * 60,
            "Deep Focus Study Block" to 25 * 60
        )
    ),
    CuratedRoutineTemplate(
        titleEn = "Deep Study Sprint",
        titleBn = "ডিপ স্টাডি স্প্রিন্ট",
        tag = "Study",
        steps = listOf(
            "Desk Reset & Goal Check" to 5 * 60,
            "Focused Study Session 1" to 25 * 60,
            "Eye Rest & Walk Break" to 5 * 60,
            "Focused Study Session 2" to 25 * 60
        )
    ),
    CuratedRoutineTemplate(
        titleEn = "Exam Revision Flow",
        titleBn = "পরীক্ষার রিভিশন ফ্লো",
        tag = "Revision",
        steps = listOf(
            "Key Concepts Recap" to 15 * 60,
            "Worked Practice Problems" to 25 * 60,
            "Self-Check & Weak Spots Note" to 10 * 60
        )
    ),
    CuratedRoutineTemplate(
        titleEn = "Calm Night Wind-Down",
        titleBn = "রাতের প্রশান্ত প্রস্তুতি",
        tag = "Night",
        steps = listOf(
            "Pack Books & Desk Tidy" to 5 * 60,
            "Plan Tomorrow's Top 3 Tasks" to 5 * 60,
            "Screen-Free Quiet Reading" to 15 * 60
        )
    )
)

@Composable
private fun RoutineTemplatesGalleryScreen(
    profileId: Long,
    onSaveRoutine: (RoutineEntity, List<Pair<String, Int>>) -> Unit,
    onNotify: (String) -> Unit,
    onBack: () -> Unit
) {
    ToolTopBar(
        title = tr("Routine Templates", "রুটিন টেমপ্লেট"),
        subtitle = tr("Preview & save ready-made routines", "প্রস্তুত রুটিন প্রিভিউ ও সংরক্ষণ"),
        onBack = onBack
    )
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text(
                text = tr("Saving a template adds a new routine to your library without overwriting existing routines.", "টেমপ্লেট সংরক্ষণ করলে আপনার আগের কোনো রুটিন মুছে যাবে না।"),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        items(ROUTINE_TEMPLATES_GALLERY) { tpl ->
            val totalMins = tpl.steps.sumOf { it.second } / 60
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(tr(tpl.titleEn, tpl.titleBn), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("${tpl.tag} • ${tpl.steps.size} steps • $totalMins min", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    }
                    Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(10.dp)) {
                        Text("${totalMins}m", fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                    }
                }
                Spacer(Modifier.height(10.dp))
                tpl.steps.forEachIndexed { idx, (name, secs) ->
                    Text("${idx + 1}. $name (${secs / 60} min)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        onSaveRoutine(
                            RoutineEntity(profileId = profileId, title = tpl.titleEn, isTemplate = true, autoAdvance = true),
                            tpl.steps
                        )
                        onNotify("Added '${tpl.titleEn}' to your Routines!")
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Default.LibraryAdd, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(tr("Save as New Routine", "নতুন রুটিন হিসেবে সংরক্ষণ"))
                }
            }
        }
    }
}
