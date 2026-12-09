package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.*
import com.example.ui.screens.*
import com.example.ui.theme.LocalZoneTokens
import com.example.ui.theme.StudyMasterTheme
import com.example.ui.viewmodel.StudyMasterViewModel

private val EXTENDED_HABIT_TOOL_IDS = setOf(
    "habit_progress_charts",
    "habit_custom_creator",
    "habit_daily_goals",
    "habit_weekly_goals",
    "habit_monthly_reports",
    "habit_routine_templates"
)

@Composable
fun StudyMasterApp(viewModel: StudyMasterViewModel) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val allProfiles by viewModel.allProfiles.collectAsStateWithLifecycle()
    val activeProfile by viewModel.activeProfile.collectAsStateWithLifecycle()
    val currentDest by viewModel.currentDestination.collectAsStateWithLifecycle()
    val activeToolId by viewModel.activeToolId.collectAsStateWithLifecycle()
    val showParentDashboard by viewModel.showParentDashboard.collectAsStateWithLifecycle()
    val splashFinished by viewModel.splashFinished.collectAsStateWithLifecycle()
    val statusToast by viewModel.statusToast.collectAsStateWithLifecycle()

    val notes by viewModel.notes.collectAsStateWithLifecycle()
    val habits by viewModel.habits.collectAsStateWithLifecycle()
    val habitLogs by viewModel.habitLogs.collectAsStateWithLifecycle()
    val routines by viewModel.routines.collectAsStateWithLifecycle()
    val routineSteps by viewModel.routineSteps.collectAsStateWithLifecycle()
    val timeBlocks by viewModel.timeBlocks.collectAsStateWithLifecycle()
    val studySessions by viewModel.studySessions.collectAsStateWithLifecycle()
    val todos by viewModel.todos.collectAsStateWithLifecycle()
    val revisionTopics by viewModel.revisionTopics.collectAsStateWithLifecycle()
    val academicRecords by viewModel.academicRecords.collectAsStateWithLifecycle()
    val attendanceRecords by viewModel.attendanceRecords.collectAsStateWithLifecycle()
    val examEvents by viewModel.examEvents.collectAsStateWithLifecycle()
    val workspacePages by viewModel.workspacePages.collectAsStateWithLifecycle()
    val companionState by viewModel.companionState.collectAsStateWithLifecycle()
    val gameProgress by viewModel.gameProgress.collectAsStateWithLifecycle()
    val reminders by viewModel.reminders.collectAsStateWithLifecycle()

    val parentSessions by viewModel.parentStudySessions.collectAsStateWithLifecycle()
    val parentHabits by viewModel.parentHabits.collectAsStateWithLifecycle()
    val parentHabitLogs by viewModel.parentHabitLogs.collectAsStateWithLifecycle()
    val parentRoutines by viewModel.parentRoutines.collectAsStateWithLifecycle()
    val parentRoutineSteps by viewModel.parentRoutineSteps.collectAsStateWithLifecycle()
    val parentAcademics by viewModel.parentAcademicRecords.collectAsStateWithLifecycle()
    val parentAttendance by viewModel.parentAttendance.collectAsStateWithLifecycle()
    val parentExamEvents by viewModel.parentExamEvents.collectAsStateWithLifecycle()
    val parentTimeBlocks by viewModel.parentTimeBlocks.collectAsStateWithLifecycle()
    val parentTodos by viewModel.parentTodos.collectAsStateWithLifecycle()

    val activeZone = activeProfile?.let { StudentZone.fromId(it.zoneId) } ?: StudentZone.JUNIOR
    val isDarkTheme = settings.themeMode == ThemeMode.DARK

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(statusToast) {
        if (!statusToast.isNullOrBlank()) {
            snackbarHostState.showSnackbar(statusToast!!)
            viewModel.clearToast()
        }
    }

    CompositionLocalProvider(
        LocalAppLanguage provides settings.language,
        LocalReduceMotion provides false,
        LocalSoundEnabled provides true
    ) {
        StudyMasterTheme(
            zone = activeZone,
            darkTheme = isDarkTheme,
            language = settings.language
        ) {
            if (!splashFinished) {
                OpeningAnimationScreen(
                    zone = activeZone,
                    reduceMotion = false,
                    onFinished = { viewModel.finishSplash() }
                )
                return@StudyMasterTheme
            }

            if (activeProfile == null || !settings.onboardingCompleted) {
                OnboardingScreen(
                    currentLanguage = settings.language,
                    onLanguageChange = { viewModel.setLanguage(it) },
                    onComplete = { name, className, zone, avatarUri, emoji ->
                        viewModel.createProfile(name, className, zone, avatarUri, emoji)
                    }
                )
                return@StudyMasterTheme
            }

            val profile = activeProfile!!

            // Full-screen Parent Mode overlay (#56 — PIN-protected Parent Suite)
            if (showParentDashboard) {
                Box(modifier = Modifier.fillMaxSize()) {
                    com.example.ui.components.ZoneAmbientBackdrop(zone = activeZone)
                    ParentDashboardScreen(
                        settings = settings,
                        verifyPin = { viewModel.repo.verifyParentPin(it, settings.parentPinHash) },
                        onSetParentPin = { viewModel.setParentPin(it) },
                        onSetParentNotifyExams = { viewModel.setParentNotifyExams(it) },
                        onSetParentNotifyWeekly = { viewModel.setParentNotifyWeekly(it) },
                        onUpdateStudentProfile = { viewModel.updateProfileDirect(it) },
                        profiles = allProfiles,
                        allSessions = parentSessions,
                        allHabits = parentHabits,
                        allHabitLogs = parentHabitLogs,
                        allRoutines = parentRoutines,
                        allRoutineSteps = parentRoutineSteps,
                        allAcademicRecords = parentAcademics,
                        allAttendance = parentAttendance,
                        allExamEvents = parentExamEvents,
                        allTimeBlocks = parentTimeBlocks,
                        allTodos = parentTodos,
                        onNotify = { viewModel.showToast(it) },
                        onBack = { viewModel.closeParentDashboard() }
                    )
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(12.dp)
                    )
                }
                return@StudyMasterTheme
            }

            val handleOpenTool: (String) -> Unit = { toolId ->
                when (toolId) {
                    "study_notes_shortcut" -> viewModel.navigateTo(MainDestination.NOTES)
                    "prod_calendar_shortcut" -> viewModel.navigateTo(MainDestination.CALENDAR)
                    else -> viewModel.openTool(toolId)
                }
            }

            // Active Tool sub-screen overlay (all modular tools open with dedicated screens & BackHandler)
            if (activeToolId != null) {
                val tid = activeToolId!!
                Box(modifier = Modifier.fillMaxSize()) {
                    com.example.ui.components.ZoneAmbientBackdrop(zone = activeZone)
                    when {
                        tid.startsWith("math_") -> MathToolRouterScreen(
                            toolId = tid,
                            onBack = { viewModel.closeTool() },
                            onNotify = { viewModel.showToast(it) }
                        )
                        tid.startsWith("study_") -> StudyManagementRouterScreen(
                            toolId = tid,
                            profileId = profile.id,
                            studySessions = studySessions,
                            todos = todos,
                            revisions = revisionTopics,
                            diaryNotes = notes.filter { it.isPrivateDiary },
                            reminders = reminders,
                            routines = routines,
                            routineSteps = routineSteps,
                            onSaveRoutine = { r, st -> viewModel.saveRoutineWithSteps(r, st) },
                            onDeleteRoutine = { viewModel.deleteRoutine(it) },
                            onLogSession = { s, m, mode -> viewModel.logStudySession(s, m, mode) },
                            onUpsertTodo = { viewModel.upsertTodo(it) },
                            onDeleteTodo = { viewModel.deleteTodo(it) },
                            onUpsertRevision = { viewModel.upsertRevisionTopic(it) },
                            onDeleteRevision = { viewModel.deleteRevisionTopic(it) },
                            onUpsertDiary = { viewModel.upsertNote(it) },
                            onDeleteDiary = { viewModel.deleteNote(it) },
                            onUpsertReminder = { viewModel.upsertReminder(it) },
                            onDeleteReminder = { viewModel.deleteReminder(it) },
                            onBack = { viewModel.closeTool() },
                            onNotify = { viewModel.showToast(it) }
                        )
                        tid.startsWith("result_") -> ResultToolsRouterScreen(
                            toolId = tid,
                            profileId = profile.id,
                            academicRecords = academicRecords,
                            attendanceRecords = attendanceRecords,
                            examEvents = examEvents,
                            studySessions = studySessions,
                            onUpsertAcademic = { viewModel.upsertAcademicRecord(it) },
                            onDeleteAcademic = { viewModel.deleteAcademicRecord(it) },
                            onUpsertAttendance = { viewModel.upsertAttendance(it) },
                            onDeleteAttendance = { viewModel.deleteAttendance(it) },
                            onUpsertExam = { viewModel.upsertExamEvent(it) },
                            onDeleteExam = { viewModel.deleteExamEvent(it) },
                            onBack = { viewModel.closeTool() }
                        )
                        tid.startsWith("prod_") || tid == "habit_calendar" || tid == "habit_streaks" ->
                            ProductivityAndHabitDedicatedRouter(
                                toolId = tid,
                                profileId = profile.id,
                                profile = profile,
                                todos = todos,
                                studySessions = studySessions,
                                habits = habits,
                                habitLogs = habitLogs,
                                routines = routines,
                                workspacePages = workspacePages,
                                gameProgress = gameProgress,
                                onUpsertTodo = { viewModel.upsertTodo(it) },
                                onDeleteTodo = { viewModel.deleteTodo(it) },
                                onUpsertWorkspacePage = { viewModel.upsertWorkspacePage(it) },
                                onDeleteWorkspacePage = { viewModel.deleteWorkspacePage(it) },
                                onBack = { viewModel.closeTool() }
                            )
                        tid in EXTENDED_HABIT_TOOL_IDS -> HabitExtendedToolsRouter(
                            toolId = tid,
                            profileId = profile.id,
                            habits = habits,
                            habitLogs = habitLogs,
                            onUpsertHabit = { viewModel.upsertHabit(it) },
                            onToggleHabitDate = { hid, dk, done -> viewModel.toggleHabitForDate(hid, dk, done) },
                            onSaveRoutine = { r, st -> viewModel.saveRoutineWithSteps(r, st) },
                            onNotify = { viewModel.showToast(it) },
                            onBack = { viewModel.closeTool() }
                        )
                        tid.startsWith("habit_") -> {
                            val tabIdx = when (tid) {
                                "habit_routine_timer" -> 0
                                "habit_tracker" -> 1
                                "habit_time_blocking" -> 2
                                "habit_journey" -> 3
                                "habit_companion" -> 4
                                else -> 1
                            }
                            Column(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
                                com.example.ui.components.ToolTopBar(
                                    title = tr("Smart Habit & Routine System", "স্মার্ট অভ্যাস ও রুটিন"),
                                    onBack = { viewModel.closeTool() }
                                )
                                RoutineAndHabitHubScreen(
                                    initialTab = tabIdx,
                                    profileId = profile.id,
                                    routines = routines,
                                    routineSteps = routineSteps,
                                    habits = habits,
                                    habitLogs = habitLogs,
                                    timeBlocks = timeBlocks,
                                    companionState = companionState,
                                    onSaveRoutine = { r, st -> viewModel.saveRoutineWithSteps(r, st) },
                                    onCompleteRoutine = { viewModel.markRoutineCompleted(it) },
                                    onDeleteRoutine = { viewModel.deleteRoutine(it) },
                                    onUpsertHabit = { viewModel.upsertHabit(it) },
                                    onDeleteHabit = { viewModel.deleteHabit(it) },
                                    onToggleHabitDate = { hid, dk, done -> viewModel.toggleHabitForDate(hid, dk, done) },
                                    onUpsertTimeBlock = { viewModel.upsertTimeBlock(it) },
                                    onDeleteTimeBlock = { viewModel.deleteTimeBlock(it) },
                                    onUpsertCompanion = { viewModel.upsertCompanion(it) },
                                    onNotify = { viewModel.showToast(it) }
                                )
                            }
                        }
                        tid == "workspace_hub" -> SmartWorkspaceScreen(
                            profileId = profile.id,
                            pages = workspacePages,
                            onUpsertPage = { viewModel.upsertWorkspacePage(it) },
                            onDeletePage = { viewModel.deleteWorkspacePage(it) },
                            onBack = { viewModel.closeTool() },
                            onNotify = { viewModel.showToast(it) }
                        )
                        tid.startsWith("game_") -> EducationalGamesRouterScreen(
                            gameId = tid,
                            zone = activeZone,
                            progressList = gameProgress,
                            onRecordScore = { gid, diff, sc, st -> viewModel.recordGameScore(gid, diff, sc, st) },
                            onBack = { viewModel.closeTool() }
                        )
                        else -> viewModel.closeTool()
                    }
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(12.dp)
                    )
                }
                return@StudyMasterTheme
            }

            // Adaptive Responsive Shell (Phone Floating 7-Nav Dock <-> Tablet/Desktop Reference-2 Sidebar)
            Box(modifier = Modifier.fillMaxSize()) {
                com.example.ui.components.ZoneAmbientBackdrop(zone = activeZone)

                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val useDesktopSidebar = maxWidth >= 600.dp

                    val mainContent: @Composable (Modifier) -> Unit = { mod ->
                        val reduceMotion = LocalReduceMotion.current
                        Box(modifier = mod.fillMaxSize()) {
                            AnimatedContent(
                                targetState = currentDest,
                                transitionSpec = {
                                    if (reduceMotion) {
                                        fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                                    } else {
                                        fadeIn(tween(220)) togetherWith fadeOut(tween(150))
                                    }
                                },
                                label = "main_tab_transition"
                            ) { dest ->
                                when (dest) {
                                    MainDestination.HOME -> HomeDashboardScreen(
                                        profile = profile,
                                        notes = notes,
                                        habits = habits,
                                        habitLogs = habitLogs,
                                        routines = routines,
                                        timeBlocks = timeBlocks,
                                        studySessions = studySessions,
                                        todos = todos,
                                        examEvents = examEvents,
                                        academicRecords = academicRecords,
                                        workspacePages = workspacePages,
                                        gameProgress = gameProgress,
                                        onToggleTodo = { viewModel.upsertTodo(it.copy(isCompleted = !it.isCompleted)) },
                                        onNavigate = { viewModel.navigateTo(it) },
                                        onOpenTool = handleOpenTool,
                                        onOpenParentMode = { viewModel.openParentDashboard() }
                                    )
                                    MainDestination.TOOLS -> ToolsHubScreen(
                                        favoriteIds = profile.favoriteToolIdsCsv.split(",").filter { it.isNotBlank() }.toSet(),
                                        onToggleFavorite = { toolId ->
                                            viewModel.updateActiveProfile { p ->
                                                val set = p.favoriteToolIdsCsv.split(",").filter { it.isNotBlank() }.toMutableSet()
                                                if (toolId in set) set.remove(toolId) else set.add(toolId)
                                                p.copy(favoriteToolIdsCsv = set.joinToString(","))
                                            }
                                        },
                                        onOpenTool = handleOpenTool
                                    )
                                    MainDestination.ROUTINE -> RoutineAndHabitHubScreen(
                                        initialTab = 0,
                                        profileId = profile.id,
                                        routines = routines,
                                        routineSteps = routineSteps,
                                        habits = habits,
                                        habitLogs = habitLogs,
                                        timeBlocks = timeBlocks,
                                        companionState = companionState,
                                        onSaveRoutine = { r, st -> viewModel.saveRoutineWithSteps(r, st) },
                                        onCompleteRoutine = { viewModel.markRoutineCompleted(it) },
                                        onDeleteRoutine = { viewModel.deleteRoutine(it) },
                                        onUpsertHabit = { viewModel.upsertHabit(it) },
                                        onDeleteHabit = { viewModel.deleteHabit(it) },
                                        onToggleHabitDate = { hid, dk, done -> viewModel.toggleHabitForDate(hid, dk, done) },
                                        onUpsertTimeBlock = { viewModel.upsertTimeBlock(it) },
                                        onDeleteTimeBlock = { viewModel.deleteTimeBlock(it) },
                                        onUpsertCompanion = { viewModel.upsertCompanion(it) },
                                        onNotify = { viewModel.showToast(it) }
                                    )
                                    MainDestination.NOTES -> NotesManagerScreen(
                                        profileId = profile.id,
                                        notes = notes,
                                        onUpsertNote = { viewModel.upsertNote(it) },
                                        onDeleteNote = { viewModel.deleteNote(it) }
                                    )
                                    MainDestination.CALENDAR -> CalendarScreen(
                                        profileId = profile.id,
                                        timeBlocks = timeBlocks,
                                        examEvents = examEvents,
                                        reminders = reminders,
                                        onUpsertEvent = { viewModel.upsertExamEvent(it) },
                                        onDeleteEvent = { viewModel.deleteExamEvent(it) },
                                        onOpenReminders = { handleOpenTool("study_reminders") }
                                    )
                                    MainDestination.PROFILE -> ProfileScreen(
                                        activeProfile = profile,
                                        allProfiles = allProfiles,
                                        studySessions = studySessions,
                                        todos = todos,
                                        habits = habits,
                                        habitLogs = habitLogs,
                                        routines = routines,
                                        gameProgress = gameProgress,
                                        onSwitchProfile = { viewModel.switchProfile(it) },
                                        onCreateProfile = { n, c, z, e -> viewModel.createProfile(n, c, z, null, e) },
                                        onUpdateProfile = { viewModel.updateActiveProfile(it) },
                                        onOpenParentDashboard = { viewModel.openParentDashboard() }
                                    )
                                    MainDestination.SETTINGS -> SettingsScreen(
                                        currentLanguage = settings.language,
                                        currentThemeMode = settings.themeMode,
                                        onSetLanguage = { viewModel.setLanguage(it) },
                                        onSetThemeMode = { viewModel.setThemeMode(it) }
                                    )
                                }
                            }
                        }
                    }

                    if (useDesktopSidebar) {
                        Scaffold(
                            containerColor = Color.Transparent,
                            snackbarHost = { SnackbarHost(snackbarHostState) },
                            contentWindowInsets = WindowInsets.safeDrawing
                        ) { innerPadding ->
                            Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                                StudyMasterDesktopSidebar(
                                    current = currentDest,
                                    zone = activeZone,
                                    onSelect = { viewModel.navigateTo(it) }
                                )
                                mainContent(Modifier.weight(1f))
                            }
                        }
                    } else {
                        Scaffold(
                            containerColor = Color.Transparent,
                            snackbarHost = { SnackbarHost(snackbarHostState) },
                            bottomBar = {
                                PermanentSevenBottomBar(
                                    current = currentDest,
                                    zone = activeZone,
                                    onSelect = { viewModel.navigateTo(it) }
                                )
                            },
                            contentWindowInsets = WindowInsets(0, 0, 0, 0)
                        ) { innerPadding ->
                            mainContent(
                                Modifier
                                    .padding(innerPadding)
                                    .statusBarsPadding()
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Reference 2 & 3 Inspired Tablet/Desktop Navigation Sidebar
 * Vibrant rounded-square active icon pill with right-edge accent bar.
 */
@Composable
private fun StudyMasterDesktopSidebar(
    current: MainDestination,
    zone: StudentZone,
    onSelect: (MainDestination) -> Unit
) {
    val tokens = LocalZoneTokens.current
    val isSenior = zone == StudentZone.SENIOR && (tokens.isDark || current == MainDestination.HOME)
    val sidebarBg = if (isSenior) Color(0xEB0A1124) else tokens.dockSurface
    val inactiveFg = if (isSenior) Color(0xFF94A3B8) else MaterialTheme.colorScheme.onSurfaceVariant
    val activeFg = if (isSenior) Color(0xFFFFE599) else MaterialTheme.colorScheme.onSurface

    Surface(
        color = sidebarBg,
        border = androidx.compose.foundation.BorderStroke(1.dp, tokens.glassBorder.copy(alpha = 0.45f)),
        shadowElevation = 8.dp,
        modifier = Modifier
            .width(224.dp)
            .fillMaxHeight()
            .testTag("permanent_nav_rail")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.linearGradient(listOf(tokens.heroGradientStart, tokens.heroGradientEnd)))
                    .padding(16.dp)
            ) {
                Column {
                    Text(
                        text = stringResource(com.example.R.string.app_name),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = tr(zone.titleEn, zone.titleBn),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            MainDestination.entries.forEach { dest ->
                val selected = current == dest
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            if (selected) {
                                if (isSenior) Color(0x283B82F6) else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                            } else Color.Transparent
                        )
                        .clickable { onSelect(dest) }
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                        .testTag("nav_item_${dest.routeId}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (selected) {
                                    Brush.linearGradient(
                                        if (isSenior) listOf(Color(0xFF2563EB), Color(0xFFE5B94E))
                                        else listOf(tokens.heroGradientStart, tokens.heroGradientEnd)
                                    )
                                } else {
                                    Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = navIcon(dest, selected),
                            contentDescription = dest.labelEn,
                            tint = if (selected) Color.White else inactiveFg,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Text(
                        text = tr(dest.labelEn, dest.labelBn),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                        color = if (selected) activeFg else inactiveFg,
                        modifier = Modifier.weight(1f)
                    )
                    if (selected) {
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .height(22.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (isSenior) Color(0xFFE5B94E) else tokens.heroGradientStart)
                        )
                    }
                }
            }
        }
    }
}

/**
 * PERMANENT 7-DESTINATION FLOATING ZONE-STYLED BOTTOM DOCK
 * Reference 1 (airy soft white dock with periwinkle active highlight),
 * Reference 2 (frosted floating glass dock), Reference 3 (deep navy gold-accented dock).
 * Always preserves all 7 approved destinations and respects WindowInsets.navigationBars.
 */
@Composable
private fun PermanentSevenBottomBar(
    current: MainDestination,
    zone: StudentZone,
    onSelect: (MainDestination) -> Unit
) {
    val tokens = LocalZoneTokens.current
    val isSenior = zone == StudentZone.SENIOR && (tokens.isDark || current == MainDestination.HOME)
    val dockBg = if (isSenior) Color(0xF50A1126) else tokens.dockSurface
    val dockBorder = if (isSenior) Color(0x55E5B94E) else tokens.glassBorder.copy(alpha = 0.40f)

    Surface(
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
        color = dockBg,
        border = androidx.compose.foundation.BorderStroke(1.dp, dockBorder),
        shadowElevation = 14.dp
    ) {
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 8.dp)
                .testTag("permanent_bottom_nav"),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items(MainDestination.entries, key = { it.routeId }) { dest ->
                val selected = current == dest
                val activeBg = when {
                    isSenior -> Brush.horizontalGradient(listOf(Color(0xFF1E3A8A), Color(0xFF2563EB)))
                    zone == StudentZone.KIDS -> Brush.horizontalGradient(listOf(Color(0xFF8B7CF6), Color(0xFF6B58EE)))
                    else -> Brush.horizontalGradient(listOf(tokens.heroGradientStart, tokens.heroGradientEnd))
                }
                val fg = when {
                    selected -> Color.White
                    isSenior -> Color(0xFF94A3B8)
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
                Column(
                    modifier = Modifier
                        .widthIn(min = 68.dp)
                        .heightIn(min = 52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .then(if (selected) Modifier.background(activeBg) else Modifier)
                        .clickable { onSelect(dest) }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("nav_item_${dest.routeId}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = navIcon(dest, selected),
                        contentDescription = dest.labelEn,
                        tint = fg,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = tr(dest.labelEn, dest.labelBn),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                        color = fg,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

private fun navIcon(dest: MainDestination, selected: Boolean): ImageVector = when (dest) {
    MainDestination.HOME -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
    MainDestination.TOOLS -> if (selected) Icons.Filled.GridView else Icons.Outlined.GridView
    MainDestination.ROUTINE -> if (selected) Icons.Filled.Schedule else Icons.Outlined.Schedule
    MainDestination.NOTES -> if (selected) Icons.Filled.Description else Icons.Outlined.Description
    MainDestination.CALENDAR -> if (selected) Icons.Filled.CalendarMonth else Icons.Outlined.CalendarMonth
    MainDestination.PROFILE -> if (selected) Icons.Filled.Person else Icons.Outlined.Person
    MainDestination.SETTINGS -> if (selected) Icons.Filled.Settings else Icons.Outlined.Settings
}
