package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.AppLanguage
import com.example.core.MainDestination
import com.example.core.StudentZone
import com.example.core.ThemeMode
import com.example.data.local.*
import com.example.data.repository.StudyMasterRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class StudyMasterViewModel(application: Application) : AndroidViewModel(application) {
    private val db = StudyMasterDatabase.getInstance(application)
    private val prefs = AppPreferencesStore(application)
    val repo = StudyMasterRepository(db.dao(), prefs)

    val settings: StateFlow<AppSettingsState> = repo.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettingsState())

    val allProfiles: StateFlow<List<StudentProfileEntity>> = repo.allProfilesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeProfile: StateFlow<StudentProfileEntity?> = combine(settings, allProfiles) { s, list ->
        list.firstOrNull { it.id == s.activeProfileId } ?: list.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val activeProfileIdFlow: Flow<Long> = activeProfile.map { it?.id ?: -1L }.distinctUntilChanged()

    val notes: StateFlow<List<NoteEntity>> = activeProfileIdFlow.flatMapLatest { id ->
        if (id > 0) repo.observeNotes(id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val habits: StateFlow<List<HabitEntity>> = activeProfileIdFlow.flatMapLatest { id ->
        if (id > 0) repo.observeHabits(id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val habitLogs: StateFlow<List<HabitLogEntity>> = activeProfileIdFlow.flatMapLatest { id ->
        if (id > 0) repo.observeHabitLogs(id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val routines: StateFlow<List<RoutineEntity>> = activeProfileIdFlow.flatMapLatest { id ->
        if (id > 0) repo.observeRoutines(id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val routineSteps: StateFlow<List<RoutineStepEntity>> = activeProfileIdFlow.flatMapLatest { id ->
        if (id > 0) repo.observeRoutineSteps(id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val timeBlocks: StateFlow<List<TimeBlockEntity>> = activeProfileIdFlow.flatMapLatest { id ->
        if (id > 0) repo.observeTimeBlocks(id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val studySessions: StateFlow<List<StudySessionEntity>> = activeProfileIdFlow.flatMapLatest { id ->
        if (id > 0) repo.observeStudySessions(id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todos: StateFlow<List<TodoItemEntity>> = activeProfileIdFlow.flatMapLatest { id ->
        if (id > 0) repo.observeTodos(id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val revisionTopics: StateFlow<List<RevisionTopicEntity>> = activeProfileIdFlow.flatMapLatest { id ->
        if (id > 0) repo.observeRevisionTopics(id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val academicRecords: StateFlow<List<AcademicRecordEntity>> = activeProfileIdFlow.flatMapLatest { id ->
        if (id > 0) repo.observeAcademicRecords(id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val attendanceRecords: StateFlow<List<AttendanceRecordEntity>> = activeProfileIdFlow.flatMapLatest { id ->
        if (id > 0) repo.observeAttendance(id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val examEvents: StateFlow<List<ExamEventEntity>> = activeProfileIdFlow.flatMapLatest { id ->
        if (id > 0) repo.observeExamEvents(id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val workspacePages: StateFlow<List<WorkspacePageEntity>> = activeProfileIdFlow.flatMapLatest { id ->
        if (id > 0) repo.observeWorkspacePages(id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val companionState: StateFlow<CompanionStateEntity?> = activeProfileIdFlow.flatMapLatest { id ->
        if (id > 0) repo.observeCompanion(id) else flowOf(null)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val gameProgress: StateFlow<List<GameProgressEntity>> = activeProfileIdFlow.flatMapLatest { id ->
        if (id > 0) repo.observeGameProgress(id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val reminders: StateFlow<List<ReminderEntity>> = activeProfileIdFlow.flatMapLatest { id ->
        if (id > 0) repo.observeReminders(id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Parent Mode read-only aggregates
    val parentStudySessions = repo.allStudySessionsForParent.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val parentHabits = repo.allHabitsForParent.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val parentHabitLogs = repo.allHabitLogsForParent.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val parentRoutines = repo.allRoutinesForParent.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val parentRoutineSteps = repo.allRoutineStepsForParent.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val parentAcademicRecords = repo.allAcademicRecordsForParent.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val parentAttendance = repo.allAttendanceForParent.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val parentExamEvents = repo.allExamEventsForParent.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val parentTimeBlocks = repo.allTimeBlocksForParent.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val parentTodos = repo.allTodosForParent.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // UI Navigation State (Permanent 7 Main Destinations + modular Tool sub-screen)
    private val _currentDestination = MutableStateFlow(MainDestination.HOME)
    val currentDestination: StateFlow<MainDestination> = _currentDestination.asStateFlow()

    private val _activeToolId = MutableStateFlow<String?>(null)
    val activeToolId: StateFlow<String?> = _activeToolId.asStateFlow()

    private val _showParentDashboard = MutableStateFlow(false)
    val showParentDashboard: StateFlow<Boolean> = _showParentDashboard.asStateFlow()

    private val _splashFinished = MutableStateFlow(false)
    val splashFinished: StateFlow<Boolean> = _splashFinished.asStateFlow()

    private val _statusToast = MutableStateFlow<String?>(null)
    val statusToast: StateFlow<String?> = _statusToast.asStateFlow()

    fun finishSplash() { _splashFinished.value = true }

    fun navigateTo(destination: MainDestination) {
        _activeToolId.value = null
        _showParentDashboard.value = false
        _currentDestination.value = destination
    }

    fun openTool(toolId: String) {
        _activeToolId.value = toolId
    }

    fun closeTool() {
        _activeToolId.value = null
    }

    fun openParentDashboard() {
        _showParentDashboard.value = true
    }

    fun closeParentDashboard() {
        _showParentDashboard.value = false
    }

    fun showToast(msg: String) {
        _statusToast.value = msg
    }

    fun clearToast() {
        _statusToast.value = null
    }

    // Actions
    fun createProfile(name: String, className: String, zone: StudentZone, avatarUri: String?, avatarEmoji: String) {
        viewModelScope.launch {
            repo.createProfile(name, className, zone, avatarUri, avatarEmoji)
            _currentDestination.value = MainDestination.HOME
        }
    }

    fun switchProfile(profileId: Long) {
        viewModelScope.launch {
            repo.switchProfile(profileId)
            _activeToolId.value = null
        }
    }

    fun updateActiveProfile(transform: (StudentProfileEntity) -> StudentProfileEntity) {
        val current = activeProfile.value ?: return
        viewModelScope.launch { repo.updateProfile(transform(current)) }
    }

    fun updateProfileDirect(profile: StudentProfileEntity) {
        viewModelScope.launch { repo.updateProfile(profile) }
    }

    fun setLanguage(lang: AppLanguage) = viewModelScope.launch { repo.setLanguage(lang) }
    fun setThemeMode(mode: ThemeMode) = viewModelScope.launch { repo.setThemeMode(mode) }
    fun setParentPin(pin: String) = viewModelScope.launch { repo.setParentPin(pin) }
    fun setParentNotifyExams(enabled: Boolean) = viewModelScope.launch { repo.setParentNotifyExams(enabled) }
    fun setParentNotifyWeekly(enabled: Boolean) = viewModelScope.launch { repo.setParentNotifyWeekly(enabled) }

    fun upsertNote(note: NoteEntity) = viewModelScope.launch { repo.upsertNote(note) }
    fun deleteNote(id: Long) = viewModelScope.launch { repo.deleteNote(id) }

    fun upsertHabit(habit: HabitEntity) = viewModelScope.launch { repo.upsertHabit(habit) }
    fun deleteHabit(id: Long) = viewModelScope.launch { repo.deleteHabit(id) }
    fun toggleHabitForDate(habitId: Long, dateKey: String, completedNow: Boolean) {
        val pid = activeProfile.value?.id ?: return
        viewModelScope.launch { repo.toggleHabitForDate(pid, habitId, dateKey, completedNow) }
    }

    fun saveRoutineWithSteps(routine: RoutineEntity, steps: List<Pair<String, Int>>) {
        val pid = activeProfile.value?.id ?: return
        viewModelScope.launch {
            val rid = repo.upsertRoutine(routine.copy(profileId = pid))
            if (routine.id > 0) {
                db.dao().deleteStepsForRoutine(rid)
            }
            steps.forEachIndexed { idx, (title, secs) ->
                repo.upsertRoutineStep(
                    RoutineStepEntity(
                        routineId = rid,
                        profileId = pid,
                        title = title,
                        durationSeconds = secs.coerceAtLeast(10),
                        orderIndex = idx
                    )
                )
            }
        }
    }

    fun markRoutineCompleted(routine: RoutineEntity) {
        viewModelScope.launch {
            repo.upsertRoutine(
                routine.copy(
                    totalCompletions = routine.totalCompletions + 1,
                    lastCompletedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun deleteRoutine(id: Long) = viewModelScope.launch { repo.deleteRoutine(id) }

    fun upsertTimeBlock(block: TimeBlockEntity) = viewModelScope.launch { repo.upsertTimeBlock(block) }
    fun deleteTimeBlock(id: Long) = viewModelScope.launch { repo.deleteTimeBlock(id) }

    fun logStudySession(subject: String, minutes: Int, mode: String = "FOCUS") {
        val pid = activeProfile.value?.id ?: return
        viewModelScope.launch { repo.logStudySession(pid, subject, minutes, mode) }
    }

    fun upsertTodo(todo: TodoItemEntity) = viewModelScope.launch { repo.upsertTodo(todo) }
    fun deleteTodo(id: Long) = viewModelScope.launch { repo.deleteTodo(id) }

    fun upsertRevisionTopic(topic: RevisionTopicEntity) = viewModelScope.launch { repo.upsertRevisionTopic(topic) }
    fun deleteRevisionTopic(id: Long) = viewModelScope.launch { repo.deleteRevisionTopic(id) }

    fun upsertAcademicRecord(record: AcademicRecordEntity) = viewModelScope.launch { repo.upsertAcademicRecord(record) }
    fun deleteAcademicRecord(id: Long) = viewModelScope.launch { repo.deleteAcademicRecord(id) }

    fun upsertAttendance(record: AttendanceRecordEntity) = viewModelScope.launch { repo.upsertAttendance(record) }
    fun deleteAttendance(id: Long) = viewModelScope.launch { repo.deleteAttendance(id) }

    fun upsertExamEvent(event: ExamEventEntity) = viewModelScope.launch { repo.upsertExamEvent(event) }
    fun deleteExamEvent(id: Long) = viewModelScope.launch { repo.deleteExamEvent(id) }

    fun upsertWorkspacePage(page: WorkspacePageEntity) = viewModelScope.launch { repo.upsertWorkspacePage(page) }
    fun deleteWorkspacePage(id: Long) = viewModelScope.launch { repo.deleteWorkspacePage(id) }

    fun upsertCompanion(state: CompanionStateEntity) = viewModelScope.launch { repo.upsertCompanion(state) }

    fun recordGameScore(gameId: String, difficulty: String, score: Int, stars: Int) {
        val pid = activeProfile.value?.id ?: return
        val existing = gameProgress.value.firstOrNull { it.gameId == gameId && it.difficulty == difficulty }
        viewModelScope.launch { repo.recordGameResult(pid, gameId, difficulty, score, stars, existing) }
    }

    fun upsertReminder(reminder: ReminderEntity) = viewModelScope.launch { repo.upsertReminder(reminder) }
    fun deleteReminder(id: Long) = viewModelScope.launch { repo.deleteReminder(id) }
}
