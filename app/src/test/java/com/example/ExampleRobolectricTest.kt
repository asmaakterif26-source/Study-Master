package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.core.AppLanguage
import com.example.core.StudentZone
import com.example.core.ThemeMode
import com.example.data.local.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ExampleRobolectricTest {

    @Test
    fun `app name matches Study Master`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("Study Master", context.getString(R.string.app_name))
    }

    @Test
    fun `room database strictly isolates student profiles`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, StudyMasterDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val dao = db.dao()

        val kidsId = dao.insertProfile(StudentProfileEntity(name = "Rafi", className = "Class 4", zoneId = StudentZone.KIDS.id))
        val seniorId = dao.insertProfile(StudentProfileEntity(name = "Amina", className = "Class 10", zoneId = StudentZone.SENIOR.id))

        dao.upsertNote(NoteEntity(profileId = kidsId, title = "Drawing Ideas", content = "Stars and rockets"))
        dao.upsertNote(NoteEntity(profileId = seniorId, title = "Physics Ch 2", content = "Laws of motion"))

        val kidsNotes = dao.observeNotes(kidsId).first()
        val seniorNotes = dao.observeNotes(seniorId).first()
        assertEquals(1, kidsNotes.size)
        assertEquals("Drawing Ideas", kidsNotes.first().title)
        assertEquals(1, seniorNotes.size)
        assertEquals("Physics Ch 2", seniorNotes.first().title)

        db.close()
    }

    @Test
    fun `settings persist language and appearance and parent dashboard verifies pin`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, StudyMasterDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val dao = db.dao()

        val studentId = dao.insertProfile(StudentProfileEntity(name = "Nadia", className = "Class 7", zoneId = StudentZone.JUNIOR.id))
        dao.upsertAttendance(AttendanceRecordEntity(profileId = studentId, subject = "Math", attendedClasses = 18, totalClasses = 20))
        dao.upsertExamEvent(ExamEventEntity(profileId = studentId, title = "Midterm", subject = "Science", examDateMillis = System.currentTimeMillis() + 86_400_000L * 5))
        dao.upsertTimeBlock(TimeBlockEntity(profileId = studentId, dateKey = "2026-12-08", title = "Evening Study", startMinutes = 1080, endMinutes = 1140))
        dao.upsertTodo(TodoItemEntity(profileId = studentId, title = "Finish Lab Sheet"))

        assertEquals(1, dao.observeAllAttendanceForParent().first().size)
        assertEquals(1, dao.observeAllExamEventsForParent().first().size)
        assertEquals(1, dao.observeAllTimeBlocksForParent().first().size)
        assertEquals(1, dao.observeAllTodosForParent().first().size)

        // Verify Language & Appearance persistence + Parent PIN hashing
        val prefs = AppPreferencesStore(context)
        prefs.setLanguage(AppLanguage.BANGLA)
        prefs.setThemeMode(ThemeMode.DARK)
        prefs.setParentPin("2580")

        val savedSettings = prefs.settingsFlow.first()
        assertEquals(AppLanguage.BANGLA, savedSettings.language)
        assertEquals(ThemeMode.DARK, savedSettings.themeMode)
        assertTrue(savedSettings.parentPinHash.isNotBlank())
        assertNotEquals("2580", savedSettings.parentPinHash)
        assertTrue(prefs.verifyPin("2580", savedSettings.parentPinHash))
        assertFalse(prefs.verifyPin("1234", savedSettings.parentPinHash))

        prefs.setLanguage(AppLanguage.ENGLISH)
        prefs.setThemeMode(ThemeMode.LIGHT)
        val updatedSettings = prefs.settingsFlow.first()
        assertEquals(AppLanguage.ENGLISH, updatedSettings.language)
        assertEquals(ThemeMode.LIGHT, updatedSettings.themeMode)

        db.close()
    }
}
