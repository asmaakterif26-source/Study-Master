package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.MainDestination
import com.example.core.tr
import com.example.data.local.*
import com.example.domain.AcademicAndHabitEngine
import com.example.domain.ProductivityAnalytics
import com.example.ui.components.*
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalZoneTokens
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.max

/**
 * ZONE 3 — SENIOR ZONE DASHBOARD (Class 9–10)
 * Faithfully matches Uploaded Reference Image 3 ("SILENT STUDY ZONE"):
 * Starry golden-bokeh midnight navy backdrop (provided by ZoneAmbientBackdrop),
 * metallic-gold "SILENT STUDY ZONE" header, dark-glass Focus Analytics panel with multi-color
 * vertical gradient bar chart, signature high-contrast frosted-white "Daily Study Tasks" checklist
 * sheet above a glossy royal-blue "Start Focused Study" button, plus Streak & Exam Countdown cards.
 * Strictly zero Leaderboards, zero Tests/MCQs, zero AI Doubts.
 */
@Composable
fun SeniorZoneDashboard(
    profile: StudentProfileEntity,
    analytics: ProductivityAnalytics,
    routines: List<RoutineEntity>,
    todos: List<TodoItemEntity>,
    examEvents: List<ExamEventEntity>,
    academicRecords: List<AcademicRecordEntity>,
    onToggleTodo: (TodoItemEntity) -> Unit,
    onNavigate: (MainDestination) -> Unit,
    onOpenTool: (String) -> Unit,
    onOpenParentMode: () -> Unit
) {
    val todayFormatted = remember { SimpleDateFormat("EEEE, MMMM d", Locale.US).format(Date()) }
    val activeTasks = remember(todos) { todos.take(4) }
    val upcomingExams = remember(examEvents) {
        examEvents.filter { !it.isPersonalEvent && it.examDateMillis >= System.currentTimeMillis() - 86_400_000L }.take(3)
    }
    val gpa = remember(academicRecords) { AcademicAndHabitEngine.calculateWeightedGpa(academicRecords) }

    val totalHrs = analytics.weeklyStudyMinutes / 60
    val totalRemMins = analytics.weeklyStudyMinutes % 60
    val todayHrs = analytics.todayStudyMinutes / 60
    val todayRemMins = analytics.todayStudyMinutes % 60

    val goldBrush = Brush.horizontalGradient(listOf(Color(0xFFFFF1C1), Color(0xFFE5B94E), Color(0xFFC89228)))
    val darkPanelFill = Brush.verticalGradient(listOf(Color(0xE0132042), Color(0xDC0B132B)))
    val darkPanelBorder = BorderStroke(1.15.dp, Brush.linearGradient(listOf(Color(0x8060A5FA), Color(0x66E5B94E))))

    Box(modifier = Modifier.fillMaxSize()) {
        SeniorStarryNightCanvas()
        LazyColumn(
            modifier = Modifier.fillMaxSize().testTag("dashboard_senior"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
        // 1. Top Welcome Bar + Profile Avatar + Parent Icon (Reference 3)
        item {
            StaggeredReveal(index = 0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${tr("Welcome Back", "স্বাগতম")}, ${profile.name}!",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFFF4D2)
                        )
                        Text(
                            text = "$todayFormatted • ${profile.className}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFA5B4D4),
                            modifier = Modifier.clickable { onNavigate(MainDestination.PROFILE) }
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onOpenParentMode,
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.09f))
                                .border(1.dp, Color(0x66E5B94E), CircleShape)
                                .testTag("home_parent_mode_button")
                        ) {
                            Icon(Icons.Default.AdminPanelSettings, contentDescription = "Parent Dashboard", tint = Color(0xFFFFE599), modifier = Modifier.size(20.dp))
                        }
                        Box(modifier = Modifier.clickable { onNavigate(MainDestination.PROFILE) }) {
                            ProfileAvatar(profile.name, profile.avatarUri, profile.avatarEmoji, size = 42.dp)
                        }
                    }
                }
            }
        }

        // 2. Iconic Metallic-Gold "SILENT STUDY ZONE" Title (Reference 3!)
        item {
            StaggeredReveal(index = 1) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "SILENT STUDY ZONE",
                        style = TextStyle(
                            brush = goldBrush,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.4.sp
                        )
                    )
                    Text(
                        text = tr("FOR SERIOUS LEARNERS", "গভীর মনোযোগী শিক্ষার্থীদের জন্য"),
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFFE5C169),
                        letterSpacing = 2.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // 3. Focus Analytics Dark-Navy Glass Panel with Multi-Color Vertical Bar Chart (Reference 3!)
        item {
            StaggeredReveal(index = 2) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color.Transparent,
                    border = darkPanelBorder,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(darkPanelFill)
                        .clickable { onOpenTool("prod_stats") }
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = tr("Focus Analytics", "ফোকাস অ্যানালিটিক্স"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Surface(
                                color = Color(0x2E3B82F6),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, Color(0x5560A5FA))
                            ) {
                                Text(
                                    text = tr("This Week ▾", "এই সপ্তাহ ▾"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFDBEAFE),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = "${totalHrs}h ${totalRemMins}m",
                                        fontSize = 30.sp,
                                        fontFamily = JetBrainsMonoFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = tr("Total Focus", "মোট ফোকাস"),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFF9FB0CC),
                                        modifier = Modifier.padding(bottom = 4.dp)
                                    )
                                }
                                Text(
                                    text = if (academicRecords.isEmpty()) tr("Subject-wise Focus", "বিষয়ভিত্তিক ফোকাস")
                                    else "GPA ${String.format(Locale.US, "%.2f", gpa)} • ${tr("Goal", "লক্ষ্য")} ${profile.dailyStudyGoalMinutes}m",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFE5B94E),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Surface(
                                color = Color(0x2634D399),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "+${todayHrs}h ${todayRemMins}m ${tr("today", "আজ")}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF6EE7B7),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        MultiColorFocusBarChart(series = analytics.last7DaysSeries)
                    }
                }
            }
        }

        // 4. Signature Reference 3 High-Contrast "Daily Study Tasks" Sheet + Glossy Royal-Blue CTA!
        item {
            StaggeredReveal(index = 3) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color.Transparent,
                    border = darkPanelBorder,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(darkPanelFill)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = tr("Daily Study Tasks", "দৈনিক পড়াশোনার কাজ"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Surface(
                                color = Color(0x2E60A5FA),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.clickable { onOpenTool("study_daily_planner") }
                            ) {
                                Text(
                                    text = "${analytics.todoCompleted}/${analytics.todoTotal} ${tr("Done", "সম্পন্ন")}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = JetBrainsMonoFamily,
                                    color = Color(0xFFDBEAFE),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        // Crisp Light Silver-White Frosted Inner Sheet (Reference 3's Signature Contrast!)
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFFEDF2FA),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                if (activeTasks.isEmpty()) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onOpenTool("study_daily_planner") }
                                            .padding(vertical = 10.dp, horizontal = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            tr("Tap to add your focused study tasks for today", "আজকের ফোকাস স্টাডি কাজ যোগ করতে ট্যাপ করুন"),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color(0xFF1E293B),
                                            fontWeight = FontWeight.Medium,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Icon(Icons.Default.AddCircle, contentDescription = "Add", tint = Color(0xFF1D4ED8))
                                    }
                                } else {
                                    activeTasks.forEachIndexed { idx, task ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = if (task.isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                                contentDescription = null,
                                                tint = if (task.isCompleted) Color(0xFF1D4ED8) else Color(0xFF475569),
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(Modifier.width(10.dp))
                                            Text(
                                                text = task.title,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color(0xFF0F172A),
                                                textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Checkbox(
                                                checked = task.isCompleted,
                                                onCheckedChange = { onToggleTodo(task.copy(isCompleted = it)) },
                                                colors = CheckboxDefaults.colors(
                                                    checkedColor = Color(0xFF1D4ED8),
                                                    uncheckedColor = Color(0xFF64748B)
                                                )
                                            )
                                        }
                                        if (idx < activeTasks.lastIndex) {
                                            HorizontalDivider(color = Color(0xFFD5DFEE), thickness = 0.8.dp)
                                        }
                                    }
                                }
                            }
                        }

                        // Glossy Royal-Blue Full-Width CTA Button (Reference 3!)
                        GradientActionButton(
                            text = tr("Start Focused Study", "ফোকাস স্টাডি শুরু করুন"),
                            icon = Icons.Default.PlayArrow,
                            gradientStart = Color(0xFF2563EB),
                            gradientEnd = Color(0xFF3B82F6),
                            contentColor = Color.White,
                            onClick = { onOpenTool("study_timer") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        // 5. Streak & Revision Readiness Dual Dark-Glass Cards
        item {
            StaggeredReveal(index = 4) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.Transparent,
                        border = darkPanelBorder,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(darkPanelFill)
                            .clickable { onOpenTool("habit_streaks") }
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Default.LocalFireDepartment, contentDescription = null, tint = Color(0xFFE5B94E), modifier = Modifier.size(20.dp))
                                Text(tr("Habit Streak", "অভ্যাস স্ট্রিক"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                            Text(
                                "${analytics.habitsCompletedToday}/${analytics.activeHabitsCount}",
                                fontFamily = JetBrainsMonoFamily,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFFFFE599)
                            )
                            Text(tr("Completed today", "আজ সম্পন্ন"), style = MaterialTheme.typography.labelSmall, color = Color(0xFF9FB0CC))
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.Transparent,
                        border = darkPanelBorder,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(darkPanelFill)
                            .clickable { onOpenTool("study_revision") }
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Default.HistoryEdu, contentDescription = null, tint = Color(0xFF60A5FA), modifier = Modifier.size(20.dp))
                                Text(tr("Revision Hub", "রিভিশন"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                            Text(
                                "${analytics.monthlyStudyMinutes}m",
                                fontFamily = JetBrainsMonoFamily,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF93C5FD)
                            )
                            Text(tr("Monthly focus", "মাসিক ফোকাস"), style = MaterialTheme.typography.labelSmall, color = Color(0xFF9FB0CC))
                        }
                    }
                }
            }
        }

        // 6. Upcoming Exams & Routine Dark-Glass Panel
        item {
            StaggeredReveal(index = 5) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color.Transparent,
                    border = darkPanelBorder,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(darkPanelFill)
                        .clickable { onOpenTool("result_exam_countdown") }
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(tr("Upcoming Exams & Routine", "আসন্ন পরীক্ষা ও রুটিন"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color.White)
                            Text(
                                tr("Routine →", "রুটিন →"),
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFFE5B94E),
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.clickable { onNavigate(MainDestination.ROUTINE) }
                            )
                        }
                        if (upcomingExams.isEmpty()) {
                            Text(
                                "${tr("Routine", "রুটিন")}: ${routines.firstOrNull()?.title ?: tr("None set", "সেট করা হয়নি")} • ${tr("Tap to schedule exam countdowns.", "পরীক্ষার কাউন্টডাউন যোগ করতে ট্যাপ করুন।")}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF9FB0CC)
                            )
                        } else {
                            upcomingExams.forEach { ex ->
                                val dLeft = max(0L, (ex.examDateMillis - System.currentTimeMillis()) / 86_400_000L)
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("🎓 ${ex.title} (${ex.subject})", style = MaterialTheme.typography.bodySmall, color = Color.White, modifier = Modifier.weight(1f))
                                    Surface(color = Color(0x33E5B94E), shape = RoundedCornerShape(6.dp)) {
                                        Text(
                                            "${dLeft}d left",
                                            fontFamily = JetBrainsMonoFamily,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFFFFE599),
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

/**
 * ZONE 4 — ADVANCED ZONE DASHBOARD (College, University, Job Seekers, General Learners)
 * Faithfully matches Uploaded Reference Image 2 (Slearn Modern Pearl-Lavender Productivity Dashboard):
 * Floating white KPI mini-cards with 3-bar translucent charts, centerpiece Luminous Aurora Cosmic
 * Purple Statistic Card, floating Workspace & Time-Block cards with circular progress rings, and
 * customizable Studio widget toggles.
 */
@Composable
fun AdvancedZoneDashboard(
    profile: StudentProfileEntity,
    analytics: ProductivityAnalytics,
    notes: List<NoteEntity>,
    timeBlocks: List<TimeBlockEntity>,
    todos: List<TodoItemEntity>,
    workspacePages: List<WorkspacePageEntity>,
    todayKey: String,
    onToggleTodo: (TodoItemEntity) -> Unit,
    onNavigate: (MainDestination) -> Unit,
    onOpenTool: (String) -> Unit,
    onOpenParentMode: () -> Unit
) {
    val todayFormatted = remember { SimpleDateFormat("EEEE, MMM d", Locale.US).format(Date()) }
    var showWorkspace by remember { mutableStateOf(true) }
    var showTimeBlocking by remember { mutableStateOf(true) }
    var showAnalytics by remember { mutableStateOf(true) }
    var showHabits by remember { mutableStateOf(true) }

    val todayBlocks = remember(timeBlocks, todayKey) { timeBlocks.filter { it.dateKey == todayKey }.sortedBy { it.startMinutes } }
    val todayHours = String.format(Locale.US, "%.1f", analytics.todayStudyMinutes / 60.0)
    val weeklyHours = String.format(Locale.US, "%.1f", analytics.weeklyStudyMinutes / 60.0)
    val goalRatio = (analytics.todayStudyMinutes.toFloat() / profile.dailyStudyGoalMinutes.coerceAtLeast(1)).coerceIn(0f, 1f)

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("dashboard_advanced"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Clean Pearl-Lavender Studio Header (Reference 2)
        item {
            StaggeredReveal(index = 0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(todayFormatted, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(profile.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
                        Text(
                            "ADVANCED STUDIO • ${profile.className.uppercase()}",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = JetBrainsMonoFamily,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable { onNavigate(MainDestination.PROFILE) }
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconButton(
                            onClick = { onOpenTool("workspace_hub") },
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Brush.linearGradient(listOf(Color(0xFF6D28D9), Color(0xFF9333EA))))
                        ) {
                            Icon(Icons.Default.DashboardCustomize, contentDescription = "Workspace", tint = Color.White, modifier = Modifier.size(21.dp))
                        }
                        IconButton(
                            onClick = onOpenParentMode,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.surface)
                                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                                .testTag("home_parent_mode_button")
                        ) {
                            Icon(Icons.Default.AdminPanelSettings, contentDescription = "Parent Dashboard", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }

        // Customizable Studio Widget Toggles
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item { FilterChip(selected = showAnalytics, onClick = { showAnalytics = !showAnalytics }, label = { Text("Statistic") }) }
                item { FilterChip(selected = showWorkspace, onClick = { showWorkspace = !showWorkspace }, label = { Text("Workspace") }) }
                item { FilterChip(selected = showTimeBlocking, onClick = { showTimeBlocking = !showTimeBlocking }, label = { Text("Time Blocks") }) }
                item { FilterChip(selected = showHabits, onClick = { showHabits = !showHabits }, label = { Text("Habits") }) }
            }
        }

        // 2. Reference 2 Floating 2-Column KPI Cards ("Hours Spent" & "Tasks Completed")
        item {
            StaggeredReveal(index = 1) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    FloatingKpiMiniCard(
                        label = tr("Hours Spent", "ব্যয়িত সময়"),
                        value = "${weeklyHours}h",
                        pillText = "${analytics.monthlyStudyMinutes}m / mo",
                        pillColor = Color(0xFF6D28D9),
                        barColor = Color(0xFF7C3AED),
                        onClick = { onOpenTool("prod_stats") },
                        modifier = Modifier.weight(1f)
                    )
                    FloatingKpiMiniCard(
                        label = tr("Goals Done", "সম্পন্ন লক্ষ্য"),
                        value = "${analytics.todoCompleted}/${analytics.todoTotal}",
                        pillText = "${notes.count { !it.isPrivateDiary }} ${tr("notes", "নোট")}",
                        pillColor = Color(0xFF0D9488),
                        barColor = Color(0xFF10B981),
                        onClick = { onOpenTool("prod_monthly_goals") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 3. Reference 2 Signature Centerpiece: Luminous Cosmic Violet-Magenta Aurora Statistic Card!
        if (showAnalytics) {
            item {
                StaggeredReveal(index = 2) {
                    AuroraStatisticCard(
                        title = tr("Statistic", "পরিসংখ্যান"),
                        periodLabel = tr("Monthly ▾", "মাসিক ▾"),
                        todayLabel = tr("Today", "আজ"),
                        mainValue = if (analytics.todayStudyMinutes >= 60) todayHours else "${analytics.todayStudyMinutes}",
                        mainUnit = if (analytics.todayStudyMinutes >= 60) "H" else "m",
                        bottomLeftDate = todayFormatted,
                        bottomLeftValue = "${analytics.todayStudyMinutes}m ${tr("focused", "ফোকাস")}",
                        tooltipTitle = tr("Weekly Total", "সাপ্তাহিক মোট"),
                        tooltipValue = "$weeklyHours ${tr("Hours", "ঘণ্টা")}",
                        series = analytics.last7DaysSeries,
                        auroraWarmAccent = Color(0xFFFB7185),
                        auroraBaseStart = Color(0xFF190A42),
                        auroraBaseEnd = Color(0xFF5B21B6),
                        onClick = { onOpenTool("prod_weekly_reports") }
                    )
                }
            }
        }

        // 4. Personal Workspace Studio Cards (Reference 2 Horizontal Progress Row Style!)
        if (showWorkspace) {
            item {
                StaggeredReveal(index = 3) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeader(
                            title = tr("Personal Workspace", "ব্যক্তিগত ওয়ার্কস্পেস"),
                            actionText = tr("Open Studio", "খুলুন"),
                            onActionClick = { onOpenTool("workspace_hub") }
                        )
                        ZoneCard(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { onOpenTool("workspace_hub") },
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                ZoneIconBadge(Icons.Default.DashboardCustomize, Color(0xFF6D28D9), Color(0xFFA855F7), size = 50.dp, iconSize = 24.dp)
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(
                                        workspacePages.firstOrNull()?.title ?: tr("Smart Workspace Studio", "স্মার্ট ওয়ার্কস্পেস স্টুডিও"),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        "${workspacePages.size} ${tr("pages, boards & tables", "টি পেইজ, বোর্ড ও টেবিল")}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                AnimatedProgressRing(
                                    progress = goalRatio,
                                    size = 52.dp,
                                    strokeWidth = 5.5.dp,
                                    activeColor = Color(0xFF7C3AED),
                                    secondaryColor = Color(0xFF34D399)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 5. Visual 24-Hour Time-Blocking Preview
        if (showTimeBlocking) {
            item {
                StaggeredReveal(index = 4) {
                    ZoneCard(modifier = Modifier.fillMaxWidth(), onClick = { onOpenTool("habit_time_blocking") }) {
                        SectionHeader(
                            title = tr("Today's Time Blocks", "আজকের টাইম ব্লক"),
                            actionText = tr("24h Planner", "২৪ঘণ্টা প্ল্যানার"),
                            onActionClick = { onOpenTool("habit_time_blocking") }
                        )
                        Spacer(Modifier.height(6.dp))
                        if (todayBlocks.isEmpty()) {
                            Text(
                                tr("No time blocks scheduled for $todayKey. Tap to plan your 24-hour timeline.", "আজকের কোনো টাইম ব্লক নেই। ২৪ ঘণ্টার সময়সূচি সাজান।"),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            todayBlocks.take(4).forEachIndexed { idx, b ->
                                val barAccent = when (idx % 3) {
                                    0 -> Color(0xFF7C3AED)
                                    1 -> Color(0xFF10B981)
                                    else -> Color(0xFF0EA5E9)
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(barAccent.copy(alpha = 0.10f))
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Box(modifier = Modifier.width(4.dp).height(18.dp).clip(RoundedCornerShape(2.dp)).background(barAccent))
                                        Text("${AcademicAndHabitEngine.formatMinutesOfDay(b.startMinutes)} • ${b.title}", style = MaterialTheme.typography.bodySmall, fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.SemiBold)
                                    }
                                    Text(b.blockType, style = MaterialTheme.typography.labelSmall, color = barAccent, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 6. Habit Consistency & Deep Work Launcher
        if (showHabits) {
            item {
                StaggeredReveal(index = 5) {
                    ZoneCard(modifier = Modifier.fillMaxWidth(), onClick = { onOpenTool("habit_streaks") }) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {
                                ZoneIconBadge(Icons.Default.Bolt, Color(0xFF7C3AED), Color(0xFF10B981), size = 44.dp, iconSize = 22.dp)
                                Column {
                                    Text(tr("Habit Consistency", "অভ্যাসের ধারাবাহিকতা"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
                                    Text("${analytics.habitsCompletedToday}/${analytics.activeHabitsCount} ${tr("done today", "আজ সম্পন্ন")}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            GradientActionButton(
                                text = tr("Deep Work", "ডিপ ওয়ার্ক"),
                                gradientStart = Color(0xFF6D28D9),
                                gradientEnd = Color(0xFF10B981),
                                onClick = { onOpenTool("study_timer") }
                            )
                        }
                    }
                }
            }
        }

        val openTasks = todos.filter { !it.isCompleted }.take(3)
        if (openTasks.isNotEmpty()) {
            item {
                ZoneCard(modifier = Modifier.fillMaxWidth()) {
                    Text(tr("Quick Checklist", "দ্রুত চেকলিস্ট"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    openTasks.forEach { t ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = t.isCompleted, onCheckedChange = { onToggleTodo(t.copy(isCompleted = it)) })
                            Text(t.title, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
}
