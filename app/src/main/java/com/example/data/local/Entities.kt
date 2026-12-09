package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "student_profiles")
data class StudentProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val className: String,
    val zoneId: String,
    val avatarUri: String? = null,
    val avatarEmoji: String = "🎓",
    val dailyStudyGoalMinutes: Int = 120,
    val favoriteToolIdsCsv: String = "math_basic_calc,study_timer,habit_tracker,workspace_hub",
    val allowParentDiaryAccess: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "notes",
    indices = [Index("profileId")]
)
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileId: Long,
    val title: String,
    val content: String,
    val category: String = "General",
    val folder: String = "My Notes",
    val imageUri: String? = null,
    val isPinned: Boolean = false,
    val isFavorite: Boolean = false,
    val isPrivateDiary: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "habits",
    indices = [Index("profileId")]
)
data class HabitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileId: Long,
    val title: String,
    val category: String = "Study", // Morning, Study, Reading, Personal, Healthy
    val scheduleType: String = "DAILY", // DAILY, WEEKLY, CUSTOM
    val customDaysCsv: String = "1,2,3,4,5,6,7",
    val reminderTime: String = "08:00",
    val isFavorite: Boolean = false,
    val isPaused: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "habit_logs",
    indices = [Index("profileId"), Index("habitId")]
)
data class HabitLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileId: Long,
    val habitId: Long,
    val dateKey: String, // yyyy-MM-dd
    val completedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "routines",
    indices = [Index("profileId")]
)
data class RoutineEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileId: Long,
    val title: String,
    val isTemplate: Boolean = false,
    val autoAdvance: Boolean = true,
    val voiceGuidance: Boolean = false,
    val soundAlert: Boolean = true,
    val totalCompletions: Int = 0,
    val lastCompletedAt: Long? = null
)

@Entity(
    tableName = "routine_steps",
    indices = [Index("routineId"), Index("profileId")]
)
data class RoutineStepEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val routineId: Long,
    val profileId: Long,
    val title: String,
    val durationSeconds: Int,
    val orderIndex: Int
)

@Entity(
    tableName = "time_blocks",
    indices = [Index("profileId"), Index("dateKey")]
)
data class TimeBlockEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileId: Long,
    val dateKey: String, // yyyy-MM-dd
    val title: String,
    val blockType: String = "STUDY", // STUDY, BREAK, SLEEP, PERSONAL
    val startMinutes: Int, // 0..1439
    val endMinutes: Int,   // 1..1440
    val isCompleted: Boolean = false,
    val reminderEnabled: Boolean = false
)

@Entity(
    tableName = "study_sessions",
    indices = [Index("profileId"), Index("dateKey")]
)
data class StudySessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileId: Long,
    val subject: String,
    val durationMinutes: Int,
    val dateKey: String, // yyyy-MM-dd
    val mode: String = "FOCUS",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "todo_items",
    indices = [Index("profileId")]
)
data class TodoItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileId: Long,
    val title: String,
    val category: String = "Daily Goal",
    val priority: String = "MEDIUM",
    val dueDateKey: String = "",
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "revision_topics",
    indices = [Index("profileId")]
)
data class RevisionTopicEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileId: Long,
    val subject: String,
    val topic: String,
    val confidenceLevel: Int = 2, // 1..5
    val nextReviewDateKey: String,
    val reviewCount: Int = 0,
    val lastReviewedAt: Long? = null
)

@Entity(
    tableName = "academic_records",
    indices = [Index("profileId")]
)
data class AcademicRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileId: Long,
    val termName: String,
    val scaleType: String = "GPA_5", // GPA_5 or GPA_4
    val subject: String,
    val marksObtained: Double,
    val totalMarks: Double,
    val gradePoint: Double,
    val gradeLetter: String,
    val credits: Double = 1.0,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "attendance_records",
    indices = [Index("profileId")]
)
data class AttendanceRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileId: Long,
    val subject: String,
    val attendedClasses: Int,
    val totalClasses: Int,
    val targetPercent: Int = 75,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "exam_events",
    indices = [Index("profileId")]
)
data class ExamEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileId: Long,
    val title: String,
    val subject: String,
    val examDateMillis: Long,
    val examTime: String = "10:00 AM",
    val notes: String = "",
    val isPersonalEvent: Boolean = false
)

@Entity(
    tableName = "workspace_pages",
    indices = [Index("profileId")]
)
data class WorkspacePageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileId: Long,
    val title: String,
    val pageType: String = "NOTE", // NOTE, BOARD, TABLE, BOOKMARK, PLANNER
    val category: String = "Study Hub",
    val content: String = "",
    val isFavorite: Boolean = false,
    val isTemplate: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "companion_state")
data class CompanionStateEntity(
    @PrimaryKey val profileId: Long,
    val companionName: String = "Ollie",
    val accessory: String = "Golden Glasses",
    val lastMood: String = "Calm",
    val moodLog: String = "", // date:mood|date:mood
    val energyStars: Int = 0,
    val completedGoalsDateKey: String = "",
    val completedGoalsCsv: String = "",
    val privateReflections: String = "",
    val journeyProgressCsv: String = "" // journeyId:stepCount|...
)

@Entity(
    tableName = "game_progress",
    indices = [Index("profileId"), Index("gameId")]
)
data class GameProgressEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileId: Long,
    val gameId: String,
    val difficulty: String, // EASY, MEDIUM, HARD
    val bestScore: Int = 0,
    val starsEarned: Int = 0,
    val gamesPlayed: Int = 0,
    val badgeUnlocked: String = "",
    val lastPlayedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "reminders",
    indices = [Index("profileId")]
)
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileId: Long,
    val title: String,
    val category: String = "Study",
    val triggerAtMillis: Long,
    val repeatDaily: Boolean = false,
    val isEnabled: Boolean = true
)
