package com.example

import com.example.core.*
import com.example.data.local.*
import com.example.domain.AcademicAndHabitEngine
import com.example.domain.Fraction
import com.example.domain.MathEngine
import com.example.ui.screens.ParentSection
import org.junit.Assert.*
import org.junit.Test

class StudyMasterCoreAndEngineTest {

    @Test
    fun `permanent core lock verifies zones navigation languages and excludes forbidden systems`() {
        val registeredIds = FeatureRegistry.allFeatures().map { it.id }.toSet()
        val report = CoreLockBaseline.verifyCoreIntegrity(registeredIds)
        assertTrue("Core integrity should pass: ${report.violations}", report.isValid)
        assertEquals(4, StudentZone.entries.size)
        assertEquals(7, MainDestination.entries.size)
        assertEquals(listOf("home", "tools", "routine", "notes", "calendar", "profile", "settings"), MainDestination.entries.map { it.routeId })
        assertEquals(2, AppLanguage.entries.size)
        assertEquals(2, ThemeMode.entries.size)
        assertEquals(listOf("LIGHT", "DARK"), ThemeMode.entries.map { it.id })
        assertEquals(12, report.lockedElementsCount)
        assertEquals(6, ParentSection.entries.size)

        // Verify permanently removed features are absent and blocked (including Homework Manager)
        assertFalse("homework_manager must remain permanently removed", "homework_manager" in registeredIds)
        assertFalse("study_homework_shortcut must remain permanently removed", "study_homework_shortcut" in registeredIds)
        assertFalse("math_formulas must remain permanently removed", "math_formulas" in registeredIds)
        assertFalse("math_constants must remain permanently removed", "math_constants" in registeredIds)
        assertFalse("ai_tutor must remain excluded", "ai_tutor" in registeredIds)
        assertEquals(55, FeatureRegistry.allFeatures().size)
        assertEquals(7, FeatureRegistry.allFeatures().count { it.category == FeatureCategory.MATH })
        assertEquals(9, FeatureRegistry.allFeatures().count { it.category == FeatureCategory.STUDY })
        assertEquals(8, FeatureRegistry.allFeatures().count { it.category == FeatureCategory.RESULTS })
        assertEquals(9, FeatureRegistry.allFeatures().count { it.category == FeatureCategory.PRODUCTIVITY })
        assertEquals(13, FeatureRegistry.allFeatures().count { it.category == FeatureCategory.HABITS })
        assertEquals(1, FeatureRegistry.allFeatures().count { it.category == FeatureCategory.WORKSPACE })
        assertEquals(8, FeatureRegistry.allFeatures().count { it.category == FeatureCategory.GAMES })

        // Verify CoreLockBaseline rejects forbidden feature IDs
        val violatedReport = CoreLockBaseline.verifyCoreIntegrity(registeredIds + setOf("ai_tutor", "homework_manager", "math_formulas", "math_constants"))
        assertFalse("Forbidden feature IDs must fail core verification", violatedReport.isValid)
    }

    @Test
    fun `math engine computes basic scientific percentages fractions geometry and unit conversions accurately`() {
        assertEquals(23.0, MathEngine.evaluateExpression("3 + 4 * 5").getOrThrow(), 1e-6)
        assertEquals(35.0, MathEngine.evaluateExpression("(3 + 4) * 5").getOrThrow(), 1e-6)
        assertEquals(0.5, MathEngine.evaluateExpression("sin(30)", useDegrees = true).getOrThrow(), 1e-6)
        assertEquals(2.0, MathEngine.evaluateExpression("log(100)").getOrThrow(), 1e-6)
        assertEquals(9.0, MathEngine.evaluateExpression("sqrt(81)").getOrThrow(), 1e-6)
        assertTrue(MathEngine.evaluateExpression("10 / 0").isFailure)

        assertEquals(25.0, MathEngine.percentOf(10.0, 250.0), 1e-6)
        assertEquals(50.0, MathEngine.whatPercent(40.0, 80.0), 1e-6)
        assertEquals(25.0, MathEngine.percentChange(80.0, 100.0), 1e-6)

        val sumFrac = MathEngine.computeFraction(Fraction(1, 2), Fraction(1, 3), "+").getOrThrow()
        assertEquals("5/6", sumFrac.formatted())

        assertEquals(50.0, MathEngine.rectangleArea(5.0, 10.0), 1e-6)
        assertEquals(212.0, MathEngine.convertUnit(100.0, "°C", "°F", MathEngine.UnitCategory.TEMPERATURE), 1e-6)
        assertEquals(1000.0, MathEngine.convertUnit(1.0, "km", "m", MathEngine.UnitCategory.LENGTH), 1e-6)
    }

    @Test
    fun `gpa attendance habit streaks time block conflict detection and zero-fake analytics`() {
        // GPA 5.0 & 4.0
        val g5 = AcademicAndHabitEngine.gradeFromPercentage(84.0, "GPA_5")
        assertEquals(5.0, g5.point, 1e-6)
        assertEquals("A+", g5.letter)
        val g4 = AcademicAndHabitEngine.gradeFromPercentage(76.0, "GPA_4")
        assertEquals(3.75, g4.point, 1e-6)

        // Attendance
        val attLow = AcademicAndHabitEngine.analyzeAttendance(attended = 10, total = 20, targetPercent = 75)
        assertFalse(attLow.meetsTarget)
        assertEquals(20, attLow.classesNeededToReachTarget)

        val attHigh = AcademicAndHabitEngine.analyzeAttendance(attended = 18, total = 20, targetPercent = 75)
        assertTrue(attHigh.meetsTarget)
        assertEquals(4, attHigh.classesCanMissSafely)

        // Habit streaks
        val logs = listOf(
            HabitLogEntity(1, 1L, 10L, "2026-12-08"),
            HabitLogEntity(2, 1L, 10L, "2026-12-07"),
            HabitLogEntity(3, 1L, 10L, "2026-12-06")
        )
        val stats = AcademicAndHabitEngine.computeHabitStats(10L, logs, todayKey = "2026-12-08")
        assertEquals(3, stats.currentStreak)
        assertEquals(3, stats.bestStreak)
        assertTrue(stats.completedToday)

        // Time block conflict detection (create + edit ignoring self)
        val existing = listOf(
            TimeBlockEntity(id = 1, profileId = 1, dateKey = "2026-12-08", title = "Math Study", startMinutes = 540, endMinutes = 600)
        )
        val conflicts = AcademicAndHabitEngine.findTimeBlockConflicts(existing, "2026-12-08", 570, 630)
        assertEquals(1, conflicts.size)
        val editSelfNoConflict = AcademicAndHabitEngine.findTimeBlockConflicts(existing, "2026-12-08", 570, 630, ignoreBlockId = 1L)
        assertTrue(editSelfNoConflict.isEmpty())
        val noConflicts = AcademicAndHabitEngine.findTimeBlockConflicts(existing, "2026-12-08", 600, 660)
        assertTrue(noConflicts.isEmpty())

        // Zero-fake analytics when empty
        val emptyAnalytics = AcademicAndHabitEngine.computeAnalytics(
            emptyList(), emptyList(), emptyList(), emptyList(), emptyList(), "2026-12-08"
        )
        assertEquals(0, emptyAnalytics.todayStudyMinutes)
        assertEquals(0, emptyAnalytics.weeklyStudyMinutes)
        assertEquals(0, emptyAnalytics.monthlyStudyMinutes)
    }
}
