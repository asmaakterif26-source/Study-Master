package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.core.StudentZone
import com.example.core.tr
import com.example.data.local.*
import com.example.data.repository.StudyMasterRepository
import com.example.domain.AcademicAndHabitEngine
import com.example.ui.components.*
import com.example.ui.theme.JetBrainsMonoFamily
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.ceil

enum class ParentSection(val id: String, val labelEn: String, val labelBn: String, val icon: ImageVector) {
    HOME("home", "Home", "হোম", Icons.Default.Dashboard),
    STUDY("study", "Study", "পড়াশোনা", Icons.Default.MenuBook),
    ACADEMICS("academics", "Academics", "একাডেমিক", Icons.Default.School),
    ROUTINE("routine", "Routine", "রুটিন", Icons.Default.Schedule),
    ALERTS("alerts", "Alerts", "বিজ্ঞপ্তি", Icons.Default.NotificationsActive),
    CONTROLS("controls", "Controls", "নিয়ন্ত্রণ", Icons.Default.Tune)
}

/**
 * COMPLETE 6-SECTION PIN-PROTECTED PARENT DASHBOARD SUITE
 * Privacy-respecting: strictly excludes Private Study Diaries and Personal Self-Care Reflections.
 * Honest local-device scope: monitors student profiles stored locally on this device.
 */
@Composable
fun ParentDashboardScreen(
    settings: AppSettingsState,
    verifyPin: (String) -> Boolean,
    onSetParentPin: (String) -> Unit,
    onSetParentNotifyExams: (Boolean) -> Unit,
    onSetParentNotifyWeekly: (Boolean) -> Unit,
    onUpdateStudentProfile: (StudentProfileEntity) -> Unit,
    profiles: List<StudentProfileEntity>,
    allSessions: List<StudySessionEntity>,
    allHabits: List<HabitEntity>,
    allHabitLogs: List<HabitLogEntity>,
    allRoutines: List<RoutineEntity>,
    allRoutineSteps: List<RoutineStepEntity>,
    allAcademicRecords: List<AcademicRecordEntity>,
    allAttendance: List<AttendanceRecordEntity>,
    allExamEvents: List<ExamEventEntity>,
    allTimeBlocks: List<TimeBlockEntity>,
    allTodos: List<TodoItemEntity>,
    onNotify: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var unlocked by remember { mutableStateOf(false) }
    var pinInput by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf<String?>(null) }
    var selectedStudentId by remember(profiles) { mutableStateOf(profiles.firstOrNull()?.id) }
    var currentSection by remember { mutableStateOf(ParentSection.HOME) }

    Column(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
        ToolTopBar(
            title = tr("Parent Dashboard", "প্যারেন্ট ড্যাশবোর্ড"),
            subtitle = if (unlocked) tr("Family Study & Academic Oversight", "শিক্ষার্থীর পড়াশোনা ও একাডেমিক অগ্রগতি")
            else tr("PIN-Protected Family Portal", "পিন-সুরক্ষিত অভিভাবক পোর্টাল"),
            onBack = onBack,
            actions = {
                if (unlocked) {
                    IconButton(onClick = { unlocked = false; pinInput = "" }) {
                        Icon(Icons.Default.Lock, contentDescription = "Lock Parent Dashboard")
                    }
                }
            }
        )

        if (!unlocked) {
            ParentPinGate(
                isFirstSetup = settings.parentPinHash.isBlank(),
                pinInput = pinInput,
                pinError = pinError,
                onPinChange = { pinInput = it; pinError = null },
                onSubmit = {
                    if (pinInput.length < 4) {
                        pinError = "PIN must be 4–6 digits."
                    } else if (settings.parentPinHash.isBlank()) {
                        onSetParentPin(pinInput)
                        unlocked = true
                        onNotify("Parent PIN set securely!")
                    } else if (verifyPin(pinInput)) {
                        unlocked = true
                    } else {
                        pinError = "Incorrect Parent PIN."
                    }
                }
            )
            return@Column
        }

        val student = profiles.firstOrNull { it.id == selectedStudentId } ?: profiles.firstOrNull()

        // Linked Student Switcher Strip
        if (profiles.isNotEmpty()) {
            LazyRow(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(profiles, key = { it.id }) { p ->
                    val isSelected = p.id == student?.id
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedStudentId = p.id },
                        leadingIcon = {
                            Text(p.avatarEmoji.ifBlank { "🎓" })
                        },
                        label = { Text("${p.name} (${p.className})") },
                        modifier = Modifier.testTag("parent_student_chip_${p.id}")
                    )
                }
            }
        }

        // 6-Section Parent Navigation Strip
        ScrollableTabRow(
            selectedTabIndex = ParentSection.entries.indexOf(currentSection),
            edgePadding = 12.dp,
            divider = {}
        ) {
            ParentSection.entries.forEach { section ->
                val selected = currentSection == section
                Tab(
                    selected = selected,
                    onClick = { currentSection = section },
                    icon = { Icon(section.icon, contentDescription = section.labelEn, modifier = Modifier.size(18.dp)) },
                    text = { Text(tr(section.labelEn, section.labelBn), fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) },
                    modifier = Modifier.testTag("parent_tab_${section.id}")
                )
            }
        }

        if (student == null) {
            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                EmptyStateBanner(
                    icon = Icons.Default.PersonOff,
                    title = tr("No student profiles found", "কোনো শিক্ষার্থী প্রোফাইল নেই"),
                    subtitle = tr("Create a student profile first to monitor study progress.", "অগ্রগতি দেখতে প্রথমে একটি শিক্ষার্থী প্রোফাইল তৈরি করুন।")
                )
            }
            return@Column
        }

        val todayKey = remember { StudyMasterRepository.todayDateKey() }
        val pSessions = remember(allSessions, student.id) { allSessions.filter { it.profileId == student.id } }
        val pHabits = remember(allHabits, student.id) { allHabits.filter { it.profileId == student.id } }
        val pLogs = remember(allHabitLogs, student.id) { allHabitLogs.filter { it.profileId == student.id } }
        val pRoutines = remember(allRoutines, student.id) { allRoutines.filter { it.profileId == student.id } }
        val pSteps = remember(allRoutineSteps, student.id) { allRoutineSteps.filter { it.profileId == student.id } }
        val pAcademics = remember(allAcademicRecords, student.id) { allAcademicRecords.filter { it.profileId == student.id } }
        val pAttendance = remember(allAttendance, student.id) { allAttendance.filter { it.profileId == student.id } }
        val pExams = remember(allExamEvents, student.id) { allExamEvents.filter { it.profileId == student.id } }
        val pBlocks = remember(allTimeBlocks, student.id) { allTimeBlocks.filter { it.profileId == student.id } }
        val pTodos = remember(allTodos, student.id) { allTodos.filter { it.profileId == student.id } }

        val analytics = remember(pSessions, pTodos, pHabits, pLogs, pRoutines, todayKey) {
            AcademicAndHabitEngine.computeAnalytics(pSessions, pTodos, pHabits, pLogs, pRoutines, todayKey)
        }

        when (currentSection) {
            ParentSection.HOME -> ParentHomeSection(
                student = student,
                analytics = analytics,
                todos = pTodos,
                routines = pRoutines,
                exams = pExams,
                academics = pAcademics
            )
            ParentSection.STUDY -> ParentStudyMonitoringSection(
                student = student,
                analytics = analytics,
                sessions = pSessions,
                todos = pTodos
            )
            ParentSection.ACADEMICS -> ParentAcademicRecordsSection(
                academics = pAcademics,
                attendance = pAttendance,
                exams = pExams
            )
            ParentSection.ROUTINE -> ParentRoutineMonitoringSection(
                todayKey = todayKey,
                routines = pRoutines,
                routineSteps = pSteps,
                timeBlocks = pBlocks,
                habits = pHabits,
                habitLogs = pLogs,
                todos = pTodos
            )
            ParentSection.ALERTS -> ParentNotificationsSection(
                settings = settings,
                student = student,
                analytics = analytics,
                exams = pExams,
                attendance = pAttendance
            )
            ParentSection.CONTROLS -> ParentControlsSection(
                settings = settings,
                student = student,
                allProfiles = profiles,
                verifyPin = verifyPin,
                onSetParentPin = onSetParentPin,
                onSelectStudent = { selectedStudentId = it },
                onUpdateStudentProfile = onUpdateStudentProfile,
                onSetNotifyExams = onSetParentNotifyExams,
                onSetNotifyWeekly = onSetParentNotifyWeekly,
                onNotify = onNotify
            )
        }
    }
}

@Composable
private fun ParentPinGate(
    isFirstSetup: Boolean,
    pinInput: String,
    pinError: String?,
    onPinChange: (String) -> Unit,
    onSubmit: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ZoneCard(modifier = Modifier.fillMaxWidth().widthIn(max = 420.dp)) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .align(Alignment.CenterHorizontally),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = if (isFirstSetup) tr("Set Parent PIN (4–6 Digits)", "প্যারেন্ট পিন সেট করুন (৪–৬ সংখ্যা)")
                else tr("Unlock Parent Dashboard", "প্যারেন্ট ড্যাশবোর্ড আনলক করুন"),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = tr(
                    "PIN is hashed locally with SHA-256. Private student diaries stay protected.",
                    "পিন SHA-256 দ্বারা স্থানীয়ভাবে সুরক্ষিত। শিক্ষার্থীর ব্যক্তিগত ডায়েরি গোপন থাকে।"
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            Spacer(Modifier.height(14.dp))
            OutlinedTextField(
                value = pinInput,
                onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) onPinChange(it) },
                label = { Text(tr("Parent PIN", "প্যারেন্ট পিন")) },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("parent_pin_input")
            )
            if (pinError != null) {
                Spacer(Modifier.height(6.dp))
                Text(pinError, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = onSubmit,
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("parent_pin_submit")
            ) {
                Icon(Icons.Default.LockOpen, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(if (isFirstSetup) tr("Set PIN & Open", "পিন সেট করুন ও খুলুন") else tr("Unlock", "আনলক করুন"))
            }
        }
    }
}

// =========================================================================
// SECTION 1: PARENT HOME
// =========================================================================
@Composable
private fun ParentHomeSection(
    student: StudentProfileEntity,
    analytics: com.example.domain.ProductivityAnalytics,
    todos: List<TodoItemEntity>,
    routines: List<RoutineEntity>,
    exams: List<ExamEventEntity>,
    academics: List<AcademicRecordEntity>
) {
    val zone = StudentZone.fromId(student.zoneId)
    val goalProgress = (analytics.todayStudyMinutes.toFloat() / student.dailyStudyGoalMinutes.coerceAtLeast(15)).coerceIn(0f, 1f)
    val openTasks = remember(todos) { todos.filter { !it.isCompleted } }
    val upcomingExams = remember(exams) {
        val now = System.currentTimeMillis()
        exams.filter { it.examDateMillis >= now - 86_400_000L }.take(3)
    }
    val gpa = remember(academics) { AcademicAndHabitEngine.calculateWeightedGpa(academics) }
    val dateFmt = remember { SimpleDateFormat("dd MMM", Locale.US) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("parent_dashboard_content"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Calm Navy/Indigo Executive Parent Hero Summary
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF1E293B), Color(0xFF312E81))
                        )
                    )
                    .padding(18.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    ProfileAvatar(
                        name = student.name,
                        avatarUri = student.avatarUri,
                        avatarEmoji = student.avatarEmoji,
                        size = 58.dp
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(student.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = Color.White)
                        Text("${student.className} • ${tr(zone.titleEn, zone.titleBn)}", style = MaterialTheme.typography.bodySmall, color = Color(0xFFA5B4FC), fontWeight = FontWeight.SemiBold)
                        Text("${tr("Daily Goal", "দৈনিক লক্ষ্য")}: ${student.dailyStudyGoalMinutes}m • GPA: ${if (academics.isEmpty()) "—" else String.format(Locale.US, "%.2f", gpa)}", style = MaterialTheme.typography.labelSmall, color = Color(0xFFE2E8F0))
                    }
                    AnimatedProgressRing(
                        progress = goalProgress,
                        size = 64.dp,
                        strokeWidth = 7.dp,
                        activeColor = Color(0xFF38BDF8),
                        trackColor = Color.White.copy(alpha = 0.2f),
                        centerText = "${(goalProgress * 100).toInt()}%"
                    )
                }
            }
        }

        // Core KPIs Row
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ParentKpiCard(
                    label = tr("Today", "আজ"),
                    value = analytics.todayStudyMinutes,
                    suffix = "m",
                    modifier = Modifier.weight(1f)
                )
                ParentKpiCard(
                    label = tr("Tasks Done", "সম্পন্ন কাজ"),
                    value = analytics.todoCompleted,
                    suffix = "",
                    modifier = Modifier.weight(1f)
                )
                ParentKpiCard(
                    label = tr("Habits Today", "আজকের অভ্যাস"),
                    value = analytics.habitsCompletedToday,
                    suffix = "",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Weekly Progress Chart
        item {
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(tr("Weekly Study Progress", "সাপ্তাহিক পড়াশোনার অগ্রগতি"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("${analytics.weeklyStudyMinutes}m", fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
                Spacer(Modifier.height(10.dp))
                MiniBarChart(series = analytics.last7DaysSeries)
            }
        }

        // Active Study Tasks Overview
        item {
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                Text(tr("Active Study Tasks & Goals", "চলমান পড়াশোনার কাজ ও লক্ষ্য"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                if (openTasks.isEmpty()) {
                    Text(tr("All planned study tasks are completed!", "সব পরিকল্পিত কাজ সম্পন্ন হয়েছে!"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                } else {
                    openTasks.take(4).forEach { task ->
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(task.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                Text("${task.category} • ${task.priority}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (task.dueDateKey.isNotBlank()) {
                                Text(task.dueDateKey, fontFamily = JetBrainsMonoFamily, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }

        // Routine & Upcoming Deadlines
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ZoneCard(modifier = Modifier.weight(1f)) {
                    Text(tr("Routines", "রুটিন"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text("${routines.size} ${tr("Active", "সক্রিয়")}", style = MaterialTheme.typography.bodySmall)
                    Text("${analytics.routineTotalCompletions}× ${tr("Completed", "সম্পন্ন")}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
                ZoneCard(modifier = Modifier.weight(1f)) {
                    Text(tr("Upcoming Exams", "আসন্ন পরীক্ষা"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    if (upcomingExams.isEmpty()) {
                        Text(tr("No exams logged", "কোনো পরীক্ষা নেই"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        upcomingExams.take(2).forEach { ex ->
                            Text("• ${ex.subject} (${dateFmt.format(Date(ex.examDateMillis))})", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                        }
                    }
                }
            }
        }

        // Privacy Banner
        item { PrivacyGuaranteeBanner() }
    }
}

// =========================================================================
// SECTION 2: STUDY MONITORING
// =========================================================================
@Composable
private fun ParentStudyMonitoringSection(
    student: StudentProfileEntity,
    analytics: com.example.domain.ProductivityAnalytics,
    sessions: List<StudySessionEntity>,
    todos: List<TodoItemEntity>
) {
    val activeDaysLast7 = analytics.last7DaysSeries.count { it.second > 0 }
    val consistencyPct = ((activeDaysLast7 * 100) / 7).coerceIn(0, 100)
    val maxSubjectMin = (analytics.subjectMinutes.values.maxOrNull() ?: 1).coerceAtLeast(1)

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("parent_study_section"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                Text(tr("Study Time Breakdown", "পড়াশোনার সময়ের বিশ্লেষণ"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    ParentStatCol(tr("Today", "আজ"), "${analytics.todayStudyMinutes}m")
                    ParentStatCol(tr("7 Days", "৭ দিন"), "${analytics.weeklyStudyMinutes}m")
                    ParentStatCol(tr("30 Days", "৩০ দিন"), "${analytics.monthlyStudyMinutes}m")
                    ParentStatCol(tr("Consistency", "ধারাবাহিকতা"), "$consistencyPct%")
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    "${tr("Daily Goal", "দৈনিক লক্ষ্য")}: ${analytics.todayStudyMinutes} / ${student.dailyStudyGoalMinutes} min • ${sessions.size} ${tr("sessions logged", "সেশন লগ")}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                Text(tr("Daily Study Chart (Last 7 Days)", "দৈনিক পড়াশোনার চার্ট (৭ দিন)"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                MiniBarChart(series = analytics.last7DaysSeries, barColor = MaterialTheme.colorScheme.primary)
            }
        }

        item {
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                Text(tr("Subject-Wise Study Time", "বিষয়ভিত্তিক পড়াশোনার সময়"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                if (analytics.subjectMinutes.isEmpty()) {
                    Text(tr("No timed study sessions recorded yet.", "এখনও কোনো স্টাডি সেশন রেকর্ড হয়নি।"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    analytics.subjectMinutes.entries.sortedByDescending { it.value }.forEach { (subject, mins) ->
                        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(subject, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                Text("$mins min", fontFamily = JetBrainsMonoFamily, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            }
                            Spacer(Modifier.height(3.dp))
                            LinearProgressIndicator(
                                progress = { (mins.toFloat() / maxSubjectMin).coerceIn(0.05f, 1f) },
                                modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp))
                            )
                        }
                    }
                }
            }
        }

        item {
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                Text(tr("Task & Habit Completion", "কাজ ও অভ্যাস সম্পন্নতা"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                val todoPct = if (todos.isEmpty()) 0 else (todos.count { it.isCompleted } * 100 / todos.size)
                Text("• ${tr("Daily Tasks / To-Dos", "দৈনিক কাজ")}: ${todos.count { it.isCompleted }} / ${todos.size} ($todoPct%)", style = MaterialTheme.typography.bodyMedium)
                Text("• ${tr("Habits Done Today", "আজকের অভ্যাস")}: ${analytics.habitsCompletedToday} / ${analytics.activeHabitsCount}", style = MaterialTheme.typography.bodyMedium)
                Text("• ${tr("Routines Completed", "সম্পন্ন রুটিন")}: ${analytics.routineTotalCompletions}×", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

// =========================================================================
// SECTION 3: ACADEMIC RECORDS
// =========================================================================
@Composable
private fun ParentAcademicRecordsSection(
    academics: List<AcademicRecordEntity>,
    attendance: List<AttendanceRecordEntity>,
    exams: List<ExamEventEntity>
) {
    val gpa = remember(academics) { AcademicAndHabitEngine.calculateWeightedGpa(academics) }
    val avgPct = remember(academics) {
        if (academics.isEmpty()) 0.0
        else academics.map { if (it.totalMarks > 0) (it.marksObtained / it.totalMarks) * 100.0 else 0.0 }.average()
    }
    val totalClasses = attendance.sumOf { it.totalClasses }
    val attendedClasses = attendance.sumOf { it.attendedClasses }
    val overallAttPct = if (totalClasses > 0) (attendedClasses * 100.0 / totalClasses) else 0.0
    val dateFmt = remember { SimpleDateFormat("dd MMM yyyy", Locale.US) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("parent_academics_section"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                Text(tr("Academic Summary", "একাডেমিক সারসংক্ষেপ"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    ParentStatCol("Weighted GPA", if (academics.isEmpty()) "—" else String.format(Locale.US, "%.2f", gpa))
                    ParentStatCol(tr("Avg Score", "গড় নম্বর"), if (academics.isEmpty()) "—" else String.format(Locale.US, "%.1f%%", avgPct))
                    ParentStatCol(tr("Attendance", "উপস্থিতি"), if (totalClasses == 0) "—" else String.format(Locale.US, "%.1f%%", overallAttPct))
                }
            }
        }

        item {
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                Text(tr("Saved Marks & Result History", "নম্বর ও ফলাফলের ইতিহাস"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                if (academics.isEmpty()) {
                    Text(tr("No exam marks recorded yet.", "কোনো পরীক্ষার নম্বর এখনও যোগ করা হয়নি।"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    academics.forEach { rec ->
                        val pct = if (rec.totalMarks > 0) (rec.marksObtained / rec.totalMarks) * 100.0 else 0.0
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${rec.subject} (${rec.termName})", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                Text("${rec.marksObtained.toInt()}/${rec.totalMarks.toInt()} • ${String.format(Locale.US, "%.1f%%", pct)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            AssistChip(onClick = {}, label = { Text("${rec.gradeLetter} (${rec.gradePoint})") })
                        }
                    }
                }
            }
        }

        item {
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                Text(tr("Attendance Records", "উপস্থিতি রেকর্ড"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                if (attendance.isEmpty()) {
                    Text(tr("No attendance entries yet.", "উপস্থিতির কোনো রেকর্ড নেই।"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    attendance.forEach { att ->
                        val pct = if (att.totalClasses > 0) (att.attendedClasses * 100.0 / att.totalClasses) else 0.0
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text(att.subject, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                Text("${att.attendedClasses} / ${att.totalClasses} classes", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(
                                text = String.format(Locale.US, "%.1f%%", pct),
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                                color = if (pct >= 75.0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }

        item {
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                Text(tr("Exam Schedule", "পরীক্ষার সময়সূচি"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                if (exams.isEmpty()) {
                    Text(tr("No exams scheduled.", "কোনো পরীক্ষা নির্ধারিত নেই।"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    exams.forEach { ex ->
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(ex.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                Text("${ex.subject} • ${if (ex.isPersonalEvent) "Event" else ex.examTime}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(dateFmt.format(Date(ex.examDateMillis)), fontFamily = JetBrainsMonoFamily, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}

// =========================================================================
// SECTION 4: ROUTINE MONITORING
// =========================================================================
@Composable
private fun ParentRoutineMonitoringSection(
    todayKey: String,
    routines: List<RoutineEntity>,
    routineSteps: List<RoutineStepEntity>,
    timeBlocks: List<TimeBlockEntity>,
    habits: List<HabitEntity>,
    habitLogs: List<HabitLogEntity>,
    todos: List<TodoItemEntity>
) {
    val todayBlocks = remember(timeBlocks, todayKey) {
        timeBlocks.filter { it.dateKey == todayKey }.sortedBy { it.startMinutes }
    }
    val completedBlocks = todayBlocks.count { it.isCompleted }
    val todayHabitIds = remember(habitLogs, todayKey) {
        habitLogs.filter { it.dateKey == todayKey }.map { it.habitId }.toSet()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("parent_routine_section"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Planned vs Completed Today's Time Blocks
        item {
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(tr("Today's Time Blocks ($todayKey)", "আজকের টাইম ব্লক"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("$completedBlocks / ${todayBlocks.size}", fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
                Spacer(Modifier.height(8.dp))
                if (todayBlocks.isEmpty()) {
                    Text(tr("No time blocks scheduled for today.", "আজকের জন্য কোনো টাইম ব্লক নেই।"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    LinearProgressIndicator(
                        progress = { completedBlocks.toFloat() / todayBlocks.size.coerceAtLeast(1) },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
                    )
                    Spacer(Modifier.height(8.dp))
                    todayBlocks.forEach { block ->
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(
                                imageVector = if (block.isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (block.isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(block.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                Text("${AcademicAndHabitEngine.formatMinutesOfDay(block.startMinutes)} – ${AcademicAndHabitEngine.formatMinutesOfDay(block.endMinutes)} • ${block.blockType}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }

        // Daily Routines Overview
        item {
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                Text(tr("Daily Routines", "দৈনিক রুটিনসমূহ"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                if (routines.isEmpty()) {
                    Text(tr("No routines created yet.", "কোনো রুটিন তৈরি করা হয়নি।"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    routines.forEach { r ->
                        val steps = routineSteps.filter { it.routineId == r.id }
                        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(r.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                Text("${r.totalCompletions}× done", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            }
                            Text(
                                "${steps.size} steps • ${steps.sumOf { it.durationSeconds } / 60} min total",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Habits & Upcoming Tasks
        item {
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                Text(tr("Habits & Pending Tasks", "অভ্যাস ও বাকি কাজ"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                habits.filter { !it.isPaused }.forEach { h ->
                    val done = h.id in todayHabitIds
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(if (done) Icons.Default.CheckCircle else Icons.Default.HourglassBottom, contentDescription = null, tint = if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                        Text("${h.title} (${h.category})", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                        Text(if (done) tr("Done", "সম্পন্ন") else tr("Pending", "বাকি"), style = MaterialTheme.typography.labelSmall, color = if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                val pendingTodos = todos.filter { !it.isCompleted }
                if (pendingTodos.isNotEmpty()) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    Text("${tr("Upcoming Tasks", "আসন্ন কাজ")} (${pendingTodos.size})", style = MaterialTheme.typography.labelLarge)
                    pendingTodos.take(5).forEach { td ->
                        Text("• ${td.title} (${td.priority})", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

// =========================================================================
// SECTION 5: PARENT NOTIFICATIONS
// =========================================================================
@Composable
private fun ParentNotificationsSection(
    settings: AppSettingsState,
    student: StudentProfileEntity,
    analytics: com.example.domain.ProductivityAnalytics,
    exams: List<ExamEventEntity>,
    attendance: List<AttendanceRecordEntity>
) {
    val now = remember { System.currentTimeMillis() }
    val dateFmt = remember { SimpleDateFormat("dd MMM", Locale.US) }

    val alerts = remember(settings, exams, attendance, analytics) {
        buildList {
            if (settings.parentNotifyExams) {
                exams.filter { it.examDateMillis >= now }.forEach { ex ->
                    val daysLeft = ceil((ex.examDateMillis - now) / 86_400_000.0).toInt()
                    if (daysLeft <= 14) {
                        add(Triple("Upcoming Exam", "${ex.title} (${ex.subject}) in $daysLeft days on ${dateFmt.format(Date(ex.examDateMillis))}.", daysLeft <= 3))
                    }
                }
            }
            attendance.forEach { att ->
                if (att.totalClasses >= 3) {
                    val pct = att.attendedClasses * 100.0 / att.totalClasses
                    if (pct < 75.0) {
                        add(Triple("Attendance Notice", "${att.subject} attendance is ${String.format(Locale.US, "%.1f%%", pct)} (below 75%).", true))
                    }
                }
            }
            if (settings.parentNotifyWeekly) {
                add(
                    Triple(
                        "Weekly Progress Summary",
                        "${student.name} studied ${analytics.weeklyStudyMinutes} min over the last 7 days, completed ${analytics.todoCompleted}/${analytics.todoTotal} study tasks, and logged ${analytics.routineTotalCompletions} routine completions.",
                        false
                    )
                )
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("parent_alerts_section"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (alerts.isEmpty()) {
            item {
                EmptyStateBanner(
                    icon = Icons.Default.CheckCircle,
                    title = tr("All clear!", "সবকিছু ঠিকঠাক আছে!"),
                    subtitle = tr("No pending alerts for the selected notification preferences.", "বর্তমান নোটিফিকেশন সেটিং অনুযায়ী কোনো সতর্কতা নেই।")
                )
            }
        } else {
            items(alerts) { (title, body, urgent) ->
                ZoneCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = if (urgent) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f) else null
                ) {
                    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(
                            imageVector = if (urgent) Icons.Default.PriorityHigh else Icons.Default.Notifications,
                            contentDescription = null,
                            tint = if (urgent) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(2.dp))
                            Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

// =========================================================================
// SECTION 6: PARENT CONTROLS
// =========================================================================
@Composable
private fun ParentControlsSection(
    settings: AppSettingsState,
    student: StudentProfileEntity,
    allProfiles: List<StudentProfileEntity>,
    verifyPin: (String) -> Boolean,
    onSetParentPin: (String) -> Unit,
    onSelectStudent: (Long) -> Unit,
    onUpdateStudentProfile: (StudentProfileEntity) -> Unit,
    onSetNotifyExams: (Boolean) -> Unit,
    onSetNotifyWeekly: (Boolean) -> Unit,
    onNotify: (String) -> Unit
) {
    var oldPin by remember { mutableStateOf("") }
    var newPin by remember { mutableStateOf("") }
    var pinFeedback by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("parent_controls_section"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Daily Study Goal Control
        item {
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                Text(tr("Student Study Goal Control", "শিক্ষার্থীর পড়াশোনার লক্ষ্য"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text("${student.name}: ${student.dailyStudyGoalMinutes} min / day", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                Slider(
                    value = student.dailyStudyGoalMinutes.toFloat(),
                    onValueChange = { v ->
                        val rounded = ((v.toInt() / 15) * 15).coerceIn(30, 480)
                        onUpdateStudentProfile(student.copy(dailyStudyGoalMinutes = rounded))
                    },
                    valueRange = 30f..480f
                )
            }
        }

        // Parent Notification Preferences
        item {
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                Text(tr("Parent Notification Preferences", "অভিভাবক বিজ্ঞপ্তি সেটিংস"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                ParentToggleRow(tr("Upcoming Exam Alerts", "আসন্ন পরীক্ষার সতর্কতা"), settings.parentNotifyExams, onSetNotifyExams)
                ParentToggleRow(tr("Weekly Progress Digest", "সাপ্তাহিক অগ্রগতি সারসংক্ষেপ"), settings.parentNotifyWeekly, onSetNotifyWeekly)
            }
        }

        // Linked Profiles Overview
        item {
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                Text("${tr("Linked Student Profiles", "যুক্ত শিক্ষার্থী প্রোফাইল")} (${allProfiles.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                allProfiles.forEach { prof ->
                    val z = StudentZone.fromId(prof.zoneId)
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${prof.avatarEmoji} ${prof.name}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Text("${prof.className} • ${z.titleEn} • Goal ${prof.dailyStudyGoalMinutes}m", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (prof.id == student.id) {
                            AssistChip(onClick = {}, label = { Text(tr("Viewing", "দেখছেন")) })
                        } else {
                            TextButton(onClick = { onSelectStudent(prof.id) }) { Text(tr("Inspect", "দেখুন")) }
                        }
                    }
                }
            }
        }

        // Change Parent PIN
        item {
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                Text(tr("Change Parent PIN", "প্যারেন্ট পিন পরিবর্তন করুন"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = oldPin,
                    onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) { oldPin = it; pinFeedback = null } },
                    label = { Text(tr("Current PIN", "বর্তমান পিন")) },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = newPin,
                    onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) { newPin = it; pinFeedback = null } },
                    label = { Text(tr("New PIN (4–6 digits)", "নতুন পিন (৪–৬ সংখ্যা)")) },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (pinFeedback != null) {
                    Spacer(Modifier.height(4.dp))
                    Text(pinFeedback!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = {
                        when {
                            !verifyPin(oldPin) -> pinFeedback = "Current PIN is incorrect."
                            newPin.length < 4 -> pinFeedback = "New PIN must be at least 4 digits."
                            else -> {
                                onSetParentPin(newPin)
                                oldPin = ""
                                newPin = ""
                                pinFeedback = null
                                onNotify("Parent PIN updated securely!")
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text(tr("Update Parent PIN", "পিন আপডেট করুন"))
                }
            }
        }

        // Privacy & Local Scope Notice
        item { PrivacyGuaranteeBanner() }
        item {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Default.PhonelinkLock, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(
                        text = tr(
                            "Offline Device Monitoring: Study Master stores all student profiles locally in encrypted Room storage on this device. Cross-device real-time cloud sync is not enabled in this offline-first build.",
                            "অফলাইন ডিভাইস মনিটরিং: স্টাডি মাস্টার সকল শিক্ষার্থীর ডেটা এই ডিভাইসেই স্থানীয়ভাবে সংরক্ষণ করে। রিয়েল-টাইম ক্লাউড সিঙ্ক বর্তমানে সক্রিয় নেই।"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun ParentKpiCard(label: String, value: Int, suffix: String, modifier: Modifier = Modifier) {
    ZoneCard(modifier = modifier, contentPadding = PaddingValues(12.dp)) {
        AnimatedCounterText(
            targetValue = value,
            suffix = suffix,
            style = MaterialTheme.typography.headlineSmall.copy(fontFamily = JetBrainsMonoFamily),
            color = MaterialTheme.colorScheme.primary
        )
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
    }
}

@Composable
private fun ParentStatCol(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary, fontFamily = JetBrainsMonoFamily)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ParentToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun PrivacyGuaranteeBanner() {
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(Icons.Default.PrivacyTip, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
            Text(
                text = tr(
                    "Student Privacy Protected: Private Study Diaries and Personal Self-Care Reflections remain strictly hidden from Parent Mode.",
                    "শিক্ষার্থীর গোপনীয়তা সুরক্ষিত: ব্যক্তিগত ডায়েরি ও সেলফ-কেয়ার ভাবনা প্যারেন্ট মোড থেকে সম্পূর্ণ গোপন রাখা হয়।"
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}
