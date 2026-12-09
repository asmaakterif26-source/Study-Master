package com.example.data.repository

import com.example.core.StudentZone
import com.example.data.local.*
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class StudyMasterRepository(
    private val dao: StudyMasterDao,
    private val prefs: AppPreferencesStore
) {
    val settingsFlow: Flow<AppSettingsState> = prefs.settingsFlow
    val allProfilesFlow: Flow<List<StudentProfileEntity>> = dao.observeAllProfiles()

    // Profile-scoped streams
    fun observeProfile(id: Long) = dao.observeProfile(id)
    fun observeNotes(profileId: Long) = dao.observeNotes(profileId)
    fun observeHabits(profileId: Long) = dao.observeHabits(profileId)
    fun observeHabitLogs(profileId: Long) = dao.observeHabitLogs(profileId)
    fun observeRoutines(profileId: Long) = dao.observeRoutines(profileId)
    fun observeRoutineSteps(profileId: Long) = dao.observeRoutineSteps(profileId)
    fun observeTimeBlocks(profileId: Long) = dao.observeTimeBlocks(profileId)
    fun observeStudySessions(profileId: Long) = dao.observeStudySessions(profileId)
    fun observeTodos(profileId: Long) = dao.observeTodos(profileId)
    fun observeRevisionTopics(profileId: Long) = dao.observeRevisionTopics(profileId)
    fun observeAcademicRecords(profileId: Long) = dao.observeAcademicRecords(profileId)
    fun observeAttendance(profileId: Long) = dao.observeAttendance(profileId)
    fun observeExamEvents(profileId: Long) = dao.observeExamEvents(profileId)
    fun observeWorkspacePages(profileId: Long) = dao.observeWorkspacePages(profileId)
    fun observeCompanion(profileId: Long) = dao.observeCompanion(profileId)
    fun observeGameProgress(profileId: Long) = dao.observeGameProgress(profileId)
    fun observeReminders(profileId: Long) = dao.observeReminders(profileId)

    // Parent Mode read-only aggregates
    val allStudySessionsForParent = dao.observeAllStudySessionsForParent()
    val allHabitsForParent = dao.observeAllHabitsForParent()
    val allHabitLogsForParent = dao.observeAllHabitLogsForParent()
    val allRoutinesForParent = dao.observeAllRoutinesForParent()
    val allRoutineStepsForParent = dao.observeAllRoutineStepsForParent()
    val allAcademicRecordsForParent = dao.observeAllAcademicRecordsForParent()
    val allAttendanceForParent = dao.observeAllAttendanceForParent()
    val allExamEventsForParent = dao.observeAllExamEventsForParent()
    val allTimeBlocksForParent = dao.observeAllTimeBlocksForParent()
    val allTodosForParent = dao.observeAllTodosForParent()

    suspend fun createProfile(
        name: String,
        className: String,
        zone: StudentZone,
        avatarUri: String?,
        avatarEmoji: String = "🎓"
    ): Long {
        val profileId = dao.insertProfile(
            StudentProfileEntity(
                name = name.trim(),
                className = className,
                zoneId = zone.id,
                avatarUri = avatarUri,
                avatarEmoji = avatarEmoji,
                dailyStudyGoalMinutes = when (zone) {
                    StudentZone.KIDS -> 60
                    StudentZone.JUNIOR -> 120
                    StudentZone.SENIOR -> 180
                    StudentZone.ADVANCED -> 240
                }
            )
        )
        // Initialize companion state & 1 helpful Morning Routine template (no fake statistics or fake history!)
        dao.upsertCompanion(CompanionStateEntity(profileId = profileId))
        val morningRoutineId = dao.upsertRoutine(
            RoutineEntity(
                profileId = profileId,
                title = "Morning Study Starter",
                isTemplate = true,
                autoAdvance = true,
                soundAlert = true
            )
        )
        val starterSteps = listOf(
            "Wake Up & Hydrate" to 600,
            "Get Ready" to 900,
            "Healthy Breakfast" to 1200,
            "Focused Study Session" to 2400
        )
        starterSteps.forEachIndexed { idx, (title, secs) ->
            dao.upsertRoutineStep(
                RoutineStepEntity(
                    routineId = morningRoutineId,
                    profileId = profileId,
                    title = title,
                    durationSeconds = secs,
                    orderIndex = idx
                )
            )
        }
        prefs.setActiveProfile(profileId, markOnboarded = true)
        return profileId
    }

    suspend fun switchProfile(profileId: Long) = prefs.setActiveProfile(profileId, markOnboarded = true)
    suspend fun updateProfile(profile: StudentProfileEntity) = dao.updateProfile(profile)

    // CRUD delegations
    suspend fun upsertNote(note: NoteEntity) = dao.upsertNote(note)
    suspend fun deleteNote(id: Long) = dao.deleteNote(id)

    suspend fun upsertHabit(habit: HabitEntity) = dao.upsertHabit(habit)
    suspend fun deleteHabit(id: Long) = dao.deleteHabit(id)
    suspend fun toggleHabitForDate(profileId: Long, habitId: Long, dateKey: String, currentlyCompleted: Boolean) {
        if (currentlyCompleted) {
            dao.deleteHabitLogForDate(profileId, habitId, dateKey)
        } else {
            dao.insertHabitLog(HabitLogEntity(profileId = profileId, habitId = habitId, dateKey = dateKey))
        }
    }

    suspend fun upsertRoutine(routine: RoutineEntity) = dao.upsertRoutine(routine)
    suspend fun deleteRoutine(id: Long) {
        dao.deleteStepsForRoutine(id)
        dao.deleteRoutine(id)
    }
    suspend fun upsertRoutineStep(step: RoutineStepEntity) = dao.upsertRoutineStep(step)
    suspend fun deleteRoutineStep(id: Long) = dao.deleteRoutineStep(id)

    suspend fun upsertTimeBlock(block: TimeBlockEntity) = dao.upsertTimeBlock(block)
    suspend fun deleteTimeBlock(id: Long) = dao.deleteTimeBlock(id)

    suspend fun logStudySession(profileId: Long, subject: String, durationMinutes: Int, mode: String = "FOCUS") {
        if (durationMinutes <= 0) return
        dao.insertStudySession(
            StudySessionEntity(
                profileId = profileId,
                subject = subject.ifBlank { "General Study" },
                durationMinutes = durationMinutes,
                dateKey = todayDateKey(),
                mode = mode
            )
        )
    }

    suspend fun upsertTodo(todo: TodoItemEntity) = dao.upsertTodo(todo)
    suspend fun deleteTodo(id: Long) = dao.deleteTodo(id)

    suspend fun upsertRevisionTopic(topic: RevisionTopicEntity) = dao.upsertRevisionTopic(topic)
    suspend fun deleteRevisionTopic(id: Long) = dao.deleteRevisionTopic(id)

    suspend fun upsertAcademicRecord(record: AcademicRecordEntity) = dao.upsertAcademicRecord(record)
    suspend fun deleteAcademicRecord(id: Long) = dao.deleteAcademicRecord(id)

    suspend fun upsertAttendance(record: AttendanceRecordEntity) = dao.upsertAttendance(record)
    suspend fun deleteAttendance(id: Long) = dao.deleteAttendance(id)

    suspend fun upsertExamEvent(event: ExamEventEntity) = dao.upsertExamEvent(event)
    suspend fun deleteExamEvent(id: Long) = dao.deleteExamEvent(id)

    suspend fun upsertWorkspacePage(page: WorkspacePageEntity) = dao.upsertWorkspacePage(page)
    suspend fun deleteWorkspacePage(id: Long) = dao.deleteWorkspacePage(id)

    suspend fun upsertCompanion(state: CompanionStateEntity) = dao.upsertCompanion(state)

    suspend fun recordGameResult(
        profileId: Long,
        gameId: String,
        difficulty: String,
        score: Int,
        starsEarned: Int,
        existing: GameProgressEntity?
    ) {
        val totalStars = (existing?.starsEarned ?: 0) + starsEarned
        val badge = when {
            totalStars >= 15 -> "Grand Scholar"
            totalStars >= 8 -> "Star Achiever"
            totalStars >= 3 -> "Rising Mind"
            else -> existing?.badgeUnlocked ?: ""
        }
        dao.upsertGameProgress(
            GameProgressEntity(
                id = existing?.id ?: 0,
                profileId = profileId,
                gameId = gameId,
                difficulty = difficulty,
                bestScore = maxOf(existing?.bestScore ?: 0, score),
                starsEarned = totalStars,
                gamesPlayed = (existing?.gamesPlayed ?: 0) + 1,
                badgeUnlocked = badge,
                lastPlayedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun upsertReminder(reminder: ReminderEntity) = dao.upsertReminder(reminder)
    suspend fun deleteReminder(id: Long) = dao.deleteReminder(id)

    // Settings delegations (Language, Appearance & Parent Controls)
    suspend fun setLanguage(lang: com.example.core.AppLanguage) = prefs.setLanguage(lang)
    suspend fun setThemeMode(mode: com.example.core.ThemeMode) = prefs.setThemeMode(mode)
    suspend fun setParentPin(pin: String) = prefs.setParentPin(pin)
    fun verifyParentPin(pin: String, storedHash: String) = prefs.verifyPin(pin, storedHash)
    suspend fun setParentNotifyExams(enabled: Boolean) = prefs.setParentNotifyExams(enabled)
    suspend fun setParentNotifyWeekly(enabled: Boolean) = prefs.setParentNotifyWeekly(enabled)

    companion object {
        fun todayDateKey(offsetDays: Int = 0): String {
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, offsetDays)
            return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
        }

        fun dateKeyFromMillis(millis: Long): String =
            SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(millis))
    }
}
