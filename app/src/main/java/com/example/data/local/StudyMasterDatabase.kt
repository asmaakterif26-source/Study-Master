package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        StudentProfileEntity::class,
        NoteEntity::class,
        HabitEntity::class,
        HabitLogEntity::class,
        RoutineEntity::class,
        RoutineStepEntity::class,
        TimeBlockEntity::class,
        StudySessionEntity::class,
        TodoItemEntity::class,
        RevisionTopicEntity::class,
        AcademicRecordEntity::class,
        AttendanceRecordEntity::class,
        ExamEventEntity::class,
        WorkspacePageEntity::class,
        CompanionStateEntity::class,
        GameProgressEntity::class,
        ReminderEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class StudyMasterDatabase : RoomDatabase() {
    abstract fun dao(): StudyMasterDao

    companion object {
        const val DB_NAME = "study_master_offline.db"

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("DROP TABLE IF EXISTS homework")
            }
        }

        @Volatile
        private var INSTANCE: StudyMasterDatabase? = null

        fun getInstance(context: Context): StudyMasterDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    StudyMasterDatabase::class.java,
                    DB_NAME
                )
                    .addMigrations(MIGRATION_1_2)
                    // Never use destructive migration in production to preserve student data during updates.
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
