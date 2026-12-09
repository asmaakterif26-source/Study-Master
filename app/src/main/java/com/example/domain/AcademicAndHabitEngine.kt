package com.example.domain

import com.example.data.local.*
import com.example.data.repository.StudyMasterRepository
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt

data class GradeResult(val point: Double, val letter: String)

data class AttendanceSummary(
    val percentage: Double,
    val meetsTarget: Boolean,
    val classesNeededToReachTarget: Int,
    val classesCanMissSafely: Int
)

data class HabitStats(
    val currentStreak: Int,
    val bestStreak: Int,
    val last7DaysCompleted: Int,
    val last30DaysCompleted: Int,
    val successRatePercent: Int,
    val completedToday: Boolean
)

data class ProductivityAnalytics(
    val todayStudyMinutes: Int,
    val weeklyStudyMinutes: Int,
    val monthlyStudyMinutes: Int,
    val last7DaysSeries: List<Pair<String, Int>>, // Day label -> minutes
    val todoCompleted: Int,
    val todoTotal: Int,
    val habitsCompletedToday: Int,
    val activeHabitsCount: Int,
    val routineTotalCompletions: Int,
    val subjectMinutes: Map<String, Int>
)

object AcademicAndHabitEngine {

    /**
     * Bangladesh SSC/HSC 5.0 GPA scale OR University 4.0 CGPA scale.
     */
    fun gradeFromPercentage(percent: Double, scaleType: String): GradeResult {
        return if (scaleType == "GPA_4") {
            when {
                percent >= 80.0 -> GradeResult(4.00, "A+")
                percent >= 75.0 -> GradeResult(3.75, "A")
                percent >= 70.0 -> GradeResult(3.50, "A-")
                percent >= 65.0 -> GradeResult(3.25, "B+")
                percent >= 60.0 -> GradeResult(3.00, "B")
                percent >= 55.0 -> GradeResult(2.75, "B-")
                percent >= 50.0 -> GradeResult(2.50, "C+")
                percent >= 45.0 -> GradeResult(2.25, "C")
                percent >= 40.0 -> GradeResult(2.00, "D")
                else -> GradeResult(0.00, "F")
            }
        } else {
            when {
                percent >= 80.0 -> GradeResult(5.00, "A+")
                percent >= 70.0 -> GradeResult(4.00, "A")
                percent >= 60.0 -> GradeResult(3.50, "A-")
                percent >= 50.0 -> GradeResult(3.00, "B")
                percent >= 40.0 -> GradeResult(2.00, "C")
                percent >= 33.0 -> GradeResult(1.00, "D")
                else -> GradeResult(0.00, "F")
            }
        }
    }

    fun calculateWeightedGpa(records: List<AcademicRecordEntity>): Double {
        if (records.isEmpty()) return 0.0
        val totalCredits = records.sumOf { if (it.credits > 0) it.credits else 1.0 }
        if (totalCredits <= 0.0) return 0.0
        val weightedSum = records.sumOf { it.gradePoint * (if (it.credits > 0) it.credits else 1.0) }
        return (weightedSum / totalCredits)
    }

    fun analyzeAttendance(attended: Int, total: Int, targetPercent: Int): AttendanceSummary {
        if (total <= 0) {
            return AttendanceSummary(0.0, false, 0, 0)
        }
        val pct = (attended.toDouble() / total.toDouble()) * 100.0
        val targetFrac = targetPercent.coerceIn(1, 99) / 100.0
        val meets = pct >= targetPercent
        val needed = if (meets) {
            0
        } else {
            // (attended + x) / (total + x) >= targetFrac => x >= (targetFrac * total - attended) / (1 - targetFrac)
            val raw = (targetFrac * total - attended) / (1.0 - targetFrac)
            ceil(raw).toInt().coerceAtLeast(1)
        }
        val canMiss = if (!meets) {
            0
        } else {
            // attended / (total + y) >= targetFrac => y <= (attended / targetFrac) - total
            val raw = (attended / targetFrac) - total
            floor(raw).toInt().coerceAtLeast(0)
        }
        return AttendanceSummary(
            percentage = pct,
            meetsTarget = meets,
            classesNeededToReachTarget = needed,
            classesCanMissSafely = canMiss
        )
    }

    /**
     * Real streak & success rate calculation from saved HabitLogEntity records.
     * Positive, non-punitive calculation: counts today or yesterday as active streak continuation.
     */
    fun computeHabitStats(
        habitId: Long,
        logs: List<HabitLogEntity>,
        todayKey: String = StudyMasterRepository.todayDateKey()
    ): HabitStats {
        val dates = logs.filter { it.habitId == habitId }.map { it.dateKey }.toSet()
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val todayCal = Calendar.getInstance().apply {
            time = sdf.parse(todayKey) ?: time
        }

        val completedToday = todayKey in dates

        // Current streak (allowing today or yesterday to keep an active streak alive)
        var currentStreak = 0
        val cursor = todayCal.clone() as Calendar
        if (!completedToday) {
            cursor.add(Calendar.DAY_OF_YEAR, -1)
        }
        while (sdf.format(cursor.time) in dates) {
            currentStreak++
            cursor.add(Calendar.DAY_OF_YEAR, -1)
        }

        // Best streak across sorted unique dates
        val sortedDates = dates.sorted()
        var bestStreak = 0
        var run = 0
        var prevMillis: Long? = null
        for (d in sortedDates) {
            val t = sdf.parse(d)?.time ?: continue
            if (prevMillis != null) {
                val diffDays = ((t - prevMillis) / (24L * 60 * 60 * 1000)).toInt()
                run = if (diffDays == 1) run + 1 else 1
            } else {
                run = 1
            }
            if (run > bestStreak) bestStreak = run
            prevMillis = t
        }

        // Last 7 and 30 days
        var last7 = 0
        var last30 = 0
        for (offset in 0 until 30) {
            val c = todayCal.clone() as Calendar
            c.add(Calendar.DAY_OF_YEAR, -offset)
            val key = sdf.format(c.time)
            if (key in dates) {
                last30++
                if (offset < 7) last7++
            }
        }
        val rate = ((last30 / 30.0) * 100.0).roundToInt().coerceIn(0, 100)

        return HabitStats(
            currentStreak = currentStreak,
            bestStreak = maxOf(bestStreak, currentStreak),
            last7DaysCompleted = last7,
            last30DaysCompleted = last30,
            successRatePercent = rate,
            completedToday = completedToday
        )
    }

    /**
     * PART 9C — Time Blocking Overlap / Conflict Detection.
     * Returns all existing blocks on the same date that overlap [startMinutes, endMinutes).
     */
    fun findTimeBlockConflicts(
        existingBlocks: List<TimeBlockEntity>,
        dateKey: String,
        startMinutes: Int,
        endMinutes: Int,
        ignoreBlockId: Long = -1L
    ): List<TimeBlockEntity> {
        if (endMinutes <= startMinutes) return emptyList()
        return existingBlocks.filter { b ->
            b.id != ignoreBlockId &&
                b.dateKey == dateKey &&
                b.startMinutes < endMinutes &&
                startMinutes < b.endMinutes
        }
    }

    fun formatMinutesOfDay(minutes: Int): String {
        val clamped = minutes.coerceIn(0, 1440)
        val h24 = (clamped / 60) % 24
        val m = clamped % 60
        val amPm = if (h24 < 12) "AM" else "PM"
        val h12 = when {
            h24 == 0 -> 12
            h24 > 12 -> h24 - 12
            else -> h24
        }
        return String.format(Locale.US, "%d:%02d %s", h12, m, amPm)
    }

    /**
     * PART 17 — Accurate Analytics strictly derived from real saved records (zero fake statistics).
     */
    fun computeAnalytics(
        sessions: List<StudySessionEntity>,
        todos: List<TodoItemEntity>,
        habits: List<HabitEntity>,
        habitLogs: List<HabitLogEntity>,
        routines: List<RoutineEntity>,
        todayKey: String = StudyMasterRepository.todayDateKey()
    ): ProductivityAnalytics {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val dayFmt = SimpleDateFormat("EEE", Locale.US)
        val baseCal = Calendar.getInstance().apply { time = sdf.parse(todayKey) ?: time }

        val last7Keys = (6 downTo 0).map { offset ->
            val c = baseCal.clone() as Calendar
            c.add(Calendar.DAY_OF_YEAR, -offset)
            sdf.format(c.time) to dayFmt.format(c.time)
        }
        val last7Set = last7Keys.map { it.first }.toSet()

        val last30Set = (0 until 30).map { offset ->
            val c = baseCal.clone() as Calendar
            c.add(Calendar.DAY_OF_YEAR, -offset)
            sdf.format(c.time)
        }.toSet()

        val todayMinutes = sessions.filter { it.dateKey == todayKey }.sumOf { it.durationMinutes }
        val weeklyMinutes = sessions.filter { it.dateKey in last7Set }.sumOf { it.durationMinutes }
        val monthlyMinutes = sessions.filter { it.dateKey in last30Set }.sumOf { it.durationMinutes }

        val series = last7Keys.map { (key, label) ->
            label to sessions.filter { it.dateKey == key }.sumOf { it.durationMinutes }
        }

        val activeHabits = habits.filter { !it.isPaused }
        val completedHabitIdsToday = habitLogs.filter { it.dateKey == todayKey }.map { it.habitId }.toSet()
        val habitsDoneToday = activeHabits.count { it.id in completedHabitIdsToday }

        val subjectMap = sessions.groupBy { it.subject }
            .mapValues { (_, list) -> list.sumOf { it.durationMinutes } }

        return ProductivityAnalytics(
            todayStudyMinutes = todayMinutes,
            weeklyStudyMinutes = weeklyMinutes,
            monthlyStudyMinutes = monthlyMinutes,
            last7DaysSeries = series,
            todoCompleted = todos.count { it.isCompleted },
            todoTotal = todos.size,
            habitsCompletedToday = habitsDoneToday,
            activeHabitsCount = activeHabits.size,
            routineTotalCompletions = routines.sumOf { it.totalCompletions },
            subjectMinutes = subjectMap
        )
    }
}
