package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface StudyMasterDao {
    // --- Student Profiles ---
    @Query("SELECT * FROM student_profiles ORDER BY createdAt ASC")
    fun observeAllProfiles(): Flow<List<StudentProfileEntity>>

    @Query("SELECT * FROM student_profiles ORDER BY createdAt ASC")
    suspend fun getAllProfilesOnce(): List<StudentProfileEntity>

    @Query("SELECT * FROM student_profiles WHERE id = :id")
    fun observeProfile(id: Long): Flow<StudentProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: StudentProfileEntity): Long

    @Update
    suspend fun updateProfile(profile: StudentProfileEntity)

    @Query("DELETE FROM student_profiles WHERE id = :profileId")
    suspend fun deleteProfile(profileId: Long)

    // --- Notes & Private Diary ---
    @Query("SELECT * FROM notes WHERE profileId = :profileId ORDER BY isPinned DESC, updatedAt DESC")
    fun observeNotes(profileId: Long): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes")
    suspend fun getAllNotesOnce(): List<NoteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNote(note: NoteEntity): Long

    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun deleteNote(id: Long)

    // --- Habits & Logs ---
    @Query("SELECT * FROM habits WHERE profileId = :profileId ORDER BY isFavorite DESC, createdAt ASC")
    fun observeHabits(profileId: Long): Flow<List<HabitEntity>>

    @Query("SELECT * FROM habits")
    suspend fun getAllHabitsOnce(): List<HabitEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHabit(habit: HabitEntity): Long

    @Query("DELETE FROM habits WHERE id = :id")
    suspend fun deleteHabit(id: Long)

    @Query("SELECT * FROM habit_logs WHERE profileId = :profileId ORDER BY dateKey DESC")
    fun observeHabitLogs(profileId: Long): Flow<List<HabitLogEntity>>

    @Query("SELECT * FROM habit_logs")
    suspend fun getAllHabitLogsOnce(): List<HabitLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabitLog(log: HabitLogEntity): Long

    @Query("DELETE FROM habit_logs WHERE profileId = :profileId AND habitId = :habitId AND dateKey = :dateKey")
    suspend fun deleteHabitLogForDate(profileId: Long, habitId: Long, dateKey: String)

    // --- Routines & Steps ---
    @Query("SELECT * FROM routines WHERE profileId = :profileId ORDER BY id ASC")
    fun observeRoutines(profileId: Long): Flow<List<RoutineEntity>>

    @Query("SELECT * FROM routines")
    suspend fun getAllRoutinesOnce(): List<RoutineEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRoutine(routine: RoutineEntity): Long

    @Query("DELETE FROM routines WHERE id = :id")
    suspend fun deleteRoutine(id: Long)

    @Query("SELECT * FROM routine_steps WHERE profileId = :profileId ORDER BY orderIndex ASC")
    fun observeRoutineSteps(profileId: Long): Flow<List<RoutineStepEntity>>

    @Query("SELECT * FROM routine_steps")
    suspend fun getAllRoutineStepsOnce(): List<RoutineStepEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRoutineStep(step: RoutineStepEntity): Long

    @Query("DELETE FROM routine_steps WHERE id = :id")
    suspend fun deleteRoutineStep(id: Long)

    @Query("DELETE FROM routine_steps WHERE routineId = :routineId")
    suspend fun deleteStepsForRoutine(routineId: Long)

    // --- Time Blocks ---
    @Query("SELECT * FROM time_blocks WHERE profileId = :profileId ORDER BY dateKey ASC, startMinutes ASC")
    fun observeTimeBlocks(profileId: Long): Flow<List<TimeBlockEntity>>

    @Query("SELECT * FROM time_blocks")
    suspend fun getAllTimeBlocksOnce(): List<TimeBlockEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTimeBlock(block: TimeBlockEntity): Long

    @Query("DELETE FROM time_blocks WHERE id = :id")
    suspend fun deleteTimeBlock(id: Long)

    // --- Study Sessions ---
    @Query("SELECT * FROM study_sessions WHERE profileId = :profileId ORDER BY timestamp DESC")
    fun observeStudySessions(profileId: Long): Flow<List<StudySessionEntity>>

    @Query("SELECT * FROM study_sessions")
    suspend fun getAllStudySessionsOnce(): List<StudySessionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudySession(session: StudySessionEntity): Long

    // --- To-Do Items ---
    @Query("SELECT * FROM todo_items WHERE profileId = :profileId ORDER BY isCompleted ASC, createdAt DESC")
    fun observeTodos(profileId: Long): Flow<List<TodoItemEntity>>

    @Query("SELECT * FROM todo_items")
    suspend fun getAllTodosOnce(): List<TodoItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTodo(todo: TodoItemEntity): Long

    @Query("DELETE FROM todo_items WHERE id = :id")
    suspend fun deleteTodo(id: Long)

    // --- Revision Topics ---
    @Query("SELECT * FROM revision_topics WHERE profileId = :profileId ORDER BY nextReviewDateKey ASC")
    fun observeRevisionTopics(profileId: Long): Flow<List<RevisionTopicEntity>>

    @Query("SELECT * FROM revision_topics")
    suspend fun getAllRevisionTopicsOnce(): List<RevisionTopicEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRevisionTopic(topic: RevisionTopicEntity): Long

    @Query("DELETE FROM revision_topics WHERE id = :id")
    suspend fun deleteRevisionTopic(id: Long)

    // --- Academic Records ---
    @Query("SELECT * FROM academic_records WHERE profileId = :profileId ORDER BY timestamp DESC")
    fun observeAcademicRecords(profileId: Long): Flow<List<AcademicRecordEntity>>

    @Query("SELECT * FROM academic_records")
    suspend fun getAllAcademicRecordsOnce(): List<AcademicRecordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAcademicRecord(record: AcademicRecordEntity): Long

    @Query("DELETE FROM academic_records WHERE id = :id")
    suspend fun deleteAcademicRecord(id: Long)

    // --- Attendance ---
    @Query("SELECT * FROM attendance_records WHERE profileId = :profileId ORDER BY subject ASC")
    fun observeAttendance(profileId: Long): Flow<List<AttendanceRecordEntity>>

    @Query("SELECT * FROM attendance_records")
    suspend fun getAllAttendanceOnce(): List<AttendanceRecordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAttendance(record: AttendanceRecordEntity): Long

    @Query("DELETE FROM attendance_records WHERE id = :id")
    suspend fun deleteAttendance(id: Long)

    // --- Exam & Calendar Events ---
    @Query("SELECT * FROM exam_events WHERE profileId = :profileId ORDER BY examDateMillis ASC")
    fun observeExamEvents(profileId: Long): Flow<List<ExamEventEntity>>

    @Query("SELECT * FROM exam_events")
    suspend fun getAllExamEventsOnce(): List<ExamEventEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertExamEvent(event: ExamEventEntity): Long

    @Query("DELETE FROM exam_events WHERE id = :id")
    suspend fun deleteExamEvent(id: Long)

    // --- Workspace Pages ---
    @Query("SELECT * FROM workspace_pages WHERE profileId = :profileId ORDER BY isFavorite DESC, updatedAt DESC")
    fun observeWorkspacePages(profileId: Long): Flow<List<WorkspacePageEntity>>

    @Query("SELECT * FROM workspace_pages")
    suspend fun getAllWorkspacePagesOnce(): List<WorkspacePageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWorkspacePage(page: WorkspacePageEntity): Long

    @Query("DELETE FROM workspace_pages WHERE id = :id")
    suspend fun deleteWorkspacePage(id: Long)

    // --- Companion State ---
    @Query("SELECT * FROM companion_state WHERE profileId = :profileId")
    fun observeCompanion(profileId: Long): Flow<CompanionStateEntity?>

    @Query("SELECT * FROM companion_state")
    suspend fun getAllCompanionsOnce(): List<CompanionStateEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCompanion(state: CompanionStateEntity)

    // --- Game Progress ---
    @Query("SELECT * FROM game_progress WHERE profileId = :profileId ORDER BY lastPlayedAt DESC")
    fun observeGameProgress(profileId: Long): Flow<List<GameProgressEntity>>

    @Query("SELECT * FROM game_progress")
    suspend fun getAllGameProgressOnce(): List<GameProgressEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGameProgress(progress: GameProgressEntity): Long

    // --- Reminders ---
    @Query("SELECT * FROM reminders WHERE profileId = :profileId ORDER BY triggerAtMillis ASC")
    fun observeReminders(profileId: Long): Flow<List<ReminderEntity>>

    @Query("SELECT * FROM reminders")
    suspend fun getAllRemindersOnce(): List<ReminderEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReminder(reminder: ReminderEntity): Long

    @Query("DELETE FROM reminders WHERE id = :id")
    suspend fun deleteReminder(id: Long)

    // --- Parent Dashboard cross-profile read-only summaries (privacy-aware) ---
    @Query("SELECT * FROM study_sessions")
    fun observeAllStudySessionsForParent(): Flow<List<StudySessionEntity>>

    @Query("SELECT * FROM habits")
    fun observeAllHabitsForParent(): Flow<List<HabitEntity>>

    @Query("SELECT * FROM habit_logs")
    fun observeAllHabitLogsForParent(): Flow<List<HabitLogEntity>>

    @Query("SELECT * FROM routines")
    fun observeAllRoutinesForParent(): Flow<List<RoutineEntity>>

    @Query("SELECT * FROM academic_records")
    fun observeAllAcademicRecordsForParent(): Flow<List<AcademicRecordEntity>>

    @Query("SELECT * FROM attendance_records ORDER BY subject ASC")
    fun observeAllAttendanceForParent(): Flow<List<AttendanceRecordEntity>>

    @Query("SELECT * FROM exam_events ORDER BY examDateMillis ASC")
    fun observeAllExamEventsForParent(): Flow<List<ExamEventEntity>>

    @Query("SELECT * FROM time_blocks ORDER BY dateKey ASC, startMinutes ASC")
    fun observeAllTimeBlocksForParent(): Flow<List<TimeBlockEntity>>

    @Query("SELECT * FROM todo_items ORDER BY isCompleted ASC, createdAt DESC")
    fun observeAllTodosForParent(): Flow<List<TodoItemEntity>>

    @Query("SELECT * FROM routine_steps ORDER BY orderIndex ASC")
    fun observeAllRoutineStepsForParent(): Flow<List<RoutineStepEntity>>

    @Query("SELECT * FROM notes WHERE isPrivateDiary = 1")
    fun observePrivateDiaryNotesForParentCheck(): Flow<List<NoteEntity>>
}
