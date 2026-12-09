package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.tr
import com.example.data.local.*
import com.example.domain.AcademicAndHabitEngine
import com.example.domain.MathEngine
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import com.example.ui.components.AnimatedProgressRing
import com.example.ui.components.EmptyStateBanner
import com.example.ui.components.MiniBarChart
import com.example.ui.components.ToolTopBar
import com.example.ui.components.ZoneCard
import com.example.ui.theme.JetBrainsMonoFamily
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.max

/**
 * 8 Individual Result & Attendance Screens:
 * 1. GPA Calculator, 2. Marks Calculator, 3. Result Percentage Calculator, 4. Attendance Calculator,
 * 5. Exam Countdown, 6. Exam Routine Organizer, 7. Result History, 8. Subject Progress Tracker.
 */
@Composable
fun ResultToolsRouterScreen(
    toolId: String,
    profileId: Long,
    academicRecords: List<AcademicRecordEntity>,
    attendanceRecords: List<AttendanceRecordEntity>,
    examEvents: List<ExamEventEntity>,
    studySessions: List<StudySessionEntity>,
    onUpsertAcademic: (AcademicRecordEntity) -> Unit,
    onDeleteAcademic: (Long) -> Unit,
    onUpsertAttendance: (AttendanceRecordEntity) -> Unit,
    onDeleteAttendance: (Long) -> Unit,
    onUpsertExam: (ExamEventEntity) -> Unit,
    onDeleteExam: (Long) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    Column(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
        when (toolId) {
            "result_gpa" -> GpaCalculatorDedicatedScreen(profileId, academicRecords, onUpsertAcademic, onBack)
            "result_marks" -> MarksCalculatorDedicatedScreen(profileId, onUpsertAcademic, onBack)
            "result_percentage" -> ResultPercentageDedicatedScreen(onBack)
            "result_attendance" -> AttendanceTrackerScreen(profileId, attendanceRecords, onUpsertAttendance, onDeleteAttendance, onBack)
            "result_exam_countdown" -> ExamCountdownScreen(profileId, examEvents.filter { !it.isPersonalEvent }, onUpsertExam, onDeleteExam, onBack)
            "result_exam_routine" -> ExamRoutineOrganizerScreen(profileId, examEvents.filter { !it.isPersonalEvent }, onUpsertExam, onDeleteExam, onBack)
            "result_history" -> ResultHistoryDedicatedScreen(academicRecords, onDeleteAcademic, onBack)
            "result_subject_progress" -> SubjectProgressTrackerScreen(academicRecords, studySessions, onBack)
            else -> GpaCalculatorDedicatedScreen(profileId, academicRecords, onUpsertAcademic, onBack)
        }
    }
}

@Composable
private fun GpaCalculatorDedicatedScreen(
    profileId: Long,
    records: List<AcademicRecordEntity>,
    onUpsert: (AcademicRecordEntity) -> Unit,
    onBack: () -> Unit
) {
    var termName by remember { mutableStateOf("Term 1") }
    var scaleType by remember { mutableStateOf("GPA_5") }
    var subject by remember { mutableStateOf("") }
    var marksStr by remember { mutableStateOf("") }
    var totalStr by remember { mutableStateOf("100") }
    var creditsStr by remember { mutableStateOf("1") }

    val termRecords = remember(records, termName) { records.filter { it.termName.equals(termName.trim(), ignoreCase = true) } }
    val gpa = remember(termRecords) { AcademicAndHabitEngine.calculateWeightedGpa(termRecords) }
    val maxScale = if (scaleType == "GPA_4") 4.0 else 5.0

    ToolTopBar(title = tr("GPA Calculator", "জিপিএ ক্যালকুলেটর"), subtitle = tr("BD 5.0 & University 4.0 weighted GPA", "জিপিএ ৫.০ ও সিজিপিএ ৪.০"), onBack = onBack)

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    AnimatedProgressRing(progress = (gpa / maxScale).toFloat().coerceIn(0f, 1f), size = 78.dp, centerText = String.format(Locale.US, "%.2f", gpa))
                    Column {
                        Text("${termName.ifBlank { "Term" }} GPA", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("${termRecords.size} ${tr("subjects saved", "টি বিষয় সংরক্ষিত")} • Scale ${maxScale}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        item {
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = scaleType == "GPA_5", onClick = { scaleType = "GPA_5" }, label = { Text("GPA 5.0 (SSC/HSC)") })
                    FilterChip(selected = scaleType == "GPA_4", onClick = { scaleType = "GPA_4" }, label = { Text("CGPA 4.0 (Uni)") })
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = termName, onValueChange = { termName = it }, label = { Text(tr("Term Name", "টার্মের নাম")) }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text(tr("Subject", "বিষয়")) }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = marksStr, onValueChange = { marksStr = it }, label = { Text("Marks") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = totalStr, onValueChange = { totalStr = it }, label = { Text("Out of") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = creditsStr, onValueChange = { creditsStr = it }, label = { Text("Cr") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(0.7f))
                }
                Spacer(Modifier.height(10.dp))
                Button(onClick = {
                    val m = marksStr.toDoubleOrNull(); val t = totalStr.toDoubleOrNull(); val cr = creditsStr.toDoubleOrNull() ?: 1.0
                    if (subject.isNotBlank() && m != null && t != null && t > 0 && m >= 0) {
                        val g = AcademicAndHabitEngine.gradeFromPercentage((m / t) * 100.0, scaleType)
                        onUpsert(AcademicRecordEntity(profileId = profileId, termName = termName.ifBlank { "Term 1" }.trim(), scaleType = scaleType, subject = subject.trim(), marksObtained = m, totalMarks = t, gradePoint = g.point, gradeLetter = g.letter, credits = cr.coerceAtLeast(0.5)))
                        subject = ""; marksStr = ""
                    }
                }, modifier = Modifier.fillMaxWidth().height(48.dp)) { Text(tr("Add Subject & Compute GPA", "বিষয় যোগ ও জিপিএ হিসাব")) }
            }
        }
    }
}

@Composable
private fun MarksCalculatorDedicatedScreen(
    profileId: Long,
    onUpsert: (AcademicRecordEntity) -> Unit,
    onBack: () -> Unit
) {
    var term by remember { mutableStateOf("Midterm") }
    var subj by remember { mutableStateOf("") }
    var got by remember { mutableStateOf("") }
    var maxM by remember { mutableStateOf("100") }
    var entries by remember { mutableStateOf(listOf<Triple<String, Double, Double>>()) }

    val sumGot = entries.sumOf { it.second }
    val sumMax = entries.sumOf { it.third }
    val pct = if (sumMax > 0) (sumGot / sumMax) * 100.0 else 0.0
    val grade = AcademicAndHabitEngine.gradeFromPercentage(pct, "GPA_5")

    ToolTopBar(title = tr("Marks Calculator", "নম্বর ক্যালকুলেটর"), subtitle = tr("Multi-subject marks & average", "বিষয়ভিত্তিক মোট নম্বর ও গড়"), onBack = onBack)

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(value = term, onValueChange = { term = it }, label = { Text("Exam / Term") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = subj, onValueChange = { subj = it }, label = { Text("Subject") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = got, onValueChange = { got = it }, label = { Text("Obtained") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = maxM, onValueChange = { maxM = it }, label = { Text("Full Marks") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = {
                        val g = got.toDoubleOrNull(); val mx = maxM.toDoubleOrNull()
                        if (subj.isNotBlank() && g != null && mx != null && mx > 0) {
                            entries = entries + Triple(subj.trim(), g, mx)
                            val gr = AcademicAndHabitEngine.gradeFromPercentage((g / mx) * 100.0, "GPA_5")
                            onUpsert(AcademicRecordEntity(profileId = profileId, termName = term.ifBlank { "Exam" }, scaleType = "GPA_5", subject = subj.trim(), marksObtained = g, totalMarks = mx, gradePoint = gr.point, gradeLetter = gr.letter))
                            subj = ""; got = ""
                        }
                    }, modifier = Modifier.weight(1f)) { Text(tr("Add & Save", "যোগ ও সংরক্ষণ")) }
                    OutlinedButton(onClick = { entries = emptyList() }) { Text(tr("Clear", "মুছুন")) }
                }
            }
        }
        item {
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                Text("${tr("Total", "মোট")}: ${MathEngine.formatNumber(sumGot)} / ${MathEngine.formatNumber(sumMax)}", style = MaterialTheme.typography.headlineSmall, fontFamily = JetBrainsMonoFamily, color = MaterialTheme.colorScheme.primary)
                Text("${tr("Overall", "মোট শতাংশ")}: ${String.format(Locale.US, "%.1f", pct)}% • Grade ${grade.letter} (${grade.point})", style = MaterialTheme.typography.bodyMedium)
            }
        }
        items(entries) { (s, g, m) ->
            ZoneCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(s, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text("${MathEngine.formatNumber(g)} / ${MathEngine.formatNumber(m)}", fontFamily = JetBrainsMonoFamily)
                }
            }
        }
    }
}

@Composable
private fun ResultPercentageDedicatedScreen(onBack: () -> Unit) {
    var obtained by remember { mutableStateOf("") }
    var total by remember { mutableStateOf("500") }
    var targetPct by remember { mutableStateOf("80") }

    val o = obtained.toDoubleOrNull() ?: 0.0
    val t = total.toDoubleOrNull() ?: 0.0
    val tgt = targetPct.toDoubleOrNull() ?: 80.0
    val pct = if (t > 0) (o / t) * 100.0 else 0.0
    val targetMarks = (tgt / 100.0) * t
    val diff = (targetMarks - o).coerceAtLeast(0.0)

    ToolTopBar(title = tr("Result Percentage Calculator", "ফলাফল শতাংশ ক্যালকুলেটর"), subtitle = tr("Exam score % & target marks", "নম্বরের শতাংশ ও লক্ষ্য"), onBack = onBack)
    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ZoneCard(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(value = obtained, onValueChange = { obtained = it }, label = { Text("Obtained Marks") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = total, onValueChange = { total = it }, label = { Text("Total Marks") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = targetPct, onValueChange = { targetPct = it }, label = { Text("Target Percentage (%)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                AnimatedProgressRing(progress = (pct / 100.0).toFloat().coerceIn(0f, 1f), size = 80.dp)
                Column {
                    Text("${String.format(Locale.US, "%.2f", pct)}%", style = MaterialTheme.typography.headlineSmall, fontFamily = JetBrainsMonoFamily, color = MaterialTheme.colorScheme.primary)
                    Text(if (diff == 0.0 && o > 0) "🎉 Reached ${tgt.toInt()}% target!" else "Need ${MathEngine.formatNumber(diff)} more marks for ${tgt.toInt()}%", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun AttendanceTrackerScreen(
    profileId: Long,
    records: List<AttendanceRecordEntity>,
    onUpsert: (AttendanceRecordEntity) -> Unit,
    onDelete: (Long) -> Unit,
    onBack: () -> Unit
) {
    var subject by remember { mutableStateOf("") }
    var attendedStr by remember { mutableStateOf("") }
    var totalStr by remember { mutableStateOf("") }
    var targetStr by remember { mutableStateOf("75") }

    ToolTopBar(title = tr("Attendance Calculator", "উপস্থিতি ক্যালকুলেটর"), subtitle = tr("Presence % & safe margin", "উপস্থিতির হার ও লক্ষ্য"), onBack = onBack)

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text(tr("Subject", "বিষয়")) }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = attendedStr, onValueChange = { attendedStr = it }, label = { Text("Present") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = totalStr, onValueChange = { totalStr = it }, label = { Text("Total") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = targetStr, onValueChange = { targetStr = it }, label = { Text("Target %") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(0.9f))
                }
                Spacer(Modifier.height(10.dp))
                Button(onClick = {
                    val att = attendedStr.toIntOrNull() ?: 0; val tot = totalStr.toIntOrNull() ?: 0; val tgt = (targetStr.toIntOrNull() ?: 75).coerceIn(10, 99)
                    if (subject.isNotBlank() && tot >= att && tot > 0) {
                        onUpsert(AttendanceRecordEntity(profileId = profileId, subject = subject.trim(), attendedClasses = att, totalClasses = tot, targetPercent = tgt))
                        subject = ""; attendedStr = ""; totalStr = ""
                    }
                }, modifier = Modifier.fillMaxWidth().height(48.dp)) { Text(tr("Add Subject Attendance", "উপস্থিতি যোগ করুন")) }
            }
        }
        items(records, key = { it.id }) { rec ->
            val analysis = AcademicAndHabitEngine.analyzeAttendance(rec.attendedClasses, rec.totalClasses, rec.targetPercent)
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(rec.subject, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("${rec.attendedClasses}/${rec.totalClasses} (${String.format(Locale.US, "%.1f", analysis.percentage)}%) • Target ${rec.targetPercent}%", style = MaterialTheme.typography.bodySmall, color = if (analysis.meetsTarget) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
                        Text(if (analysis.meetsTarget) "Safe margin: can miss up to ${analysis.classesCanMissSafely} class(es)" else "Attend next ${analysis.classesNeededToReachTarget} class(es) to reach ${rec.targetPercent}%", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = { onDelete(rec.id) }) { Icon(Icons.Default.Delete, contentDescription = "Delete attendance") }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(onClick = { onUpsert(rec.copy(attendedClasses = rec.attendedClasses + 1, totalClasses = rec.totalClasses + 1)) }, modifier = Modifier.weight(1f)) { Text("+ Present") }
                    OutlinedButton(onClick = { onUpsert(rec.copy(totalClasses = rec.totalClasses + 1)) }, modifier = Modifier.weight(1f)) { Text("+ Absent") }
                }
            }
        }
    }
}

@Composable
private fun ExamCountdownScreen(
    profileId: Long,
    exams: List<ExamEventEntity>,
    onUpsert: (ExamEventEntity) -> Unit,
    onDelete: (Long) -> Unit,
    onBack: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("") }
    var daysStr by remember { mutableStateOf("14") }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    val fmt = remember { SimpleDateFormat("dd MMM yyyy", Locale.US) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000L)
            nowMillis = System.currentTimeMillis()
        }
    }

    val sortedExams = remember(exams) { exams.sortedBy { it.examDateMillis } }
    val nearestUpcoming = remember(sortedExams, nowMillis) {
        sortedExams.firstOrNull { it.examDateMillis >= nowMillis }
    }

    ToolTopBar(title = tr("Exam Countdown", "পরীক্ষার কাউন্টডাউন"), subtitle = tr("Live days, hours & minutes", "বাকি দিন, ঘণ্টা ও মিনিট"), onBack = onBack)

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (nearestUpcoming != null) {
            item {
                val diffMs = max(0L, nearestUpcoming.examDateMillis - nowMillis)
                val d = diffMs / 86_400_000L
                val h = (diffMs % 86_400_000L) / 3_600_000L
                val m = (diffMs % 3_600_000L) / 60_000L
                ZoneCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.52f)
                ) {
                    Text(tr("Nearest Upcoming Exam", "নিকটতম পরীক্ষা"), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text(nearestUpcoming.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                    Text("${nearestUpcoming.subject} • ${fmt.format(Date(nearestUpcoming.examDateMillis))}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            "$d" to tr("Days", "দিন"),
                            "$h" to tr("Hours", "ঘণ্টা"),
                            "$m" to tr("Mins", "মিনিট")
                        ).forEach { (num, lbl) ->
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(14.dp),
                                tonalElevation = 2.dp,
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(num, style = MaterialTheme.typography.headlineMedium, fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                                    Text(lbl, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Exam Name") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = daysStr, onValueChange = { daysStr = it }, label = { Text("Days Left") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(0.7f))
                }
                Spacer(Modifier.height(10.dp))
                Button(onClick = {
                    val d = (daysStr.toLongOrNull() ?: 7L).coerceIn(0L, 365L)
                    if (title.isNotBlank()) {
                        onUpsert(ExamEventEntity(profileId = profileId, title = title.trim(), subject = subject.ifBlank { "General" }.trim(), examDateMillis = System.currentTimeMillis() + d * 86_400_000L, isPersonalEvent = false))
                        title = ""; subject = ""
                    }
                }, modifier = Modifier.fillMaxWidth().height(48.dp)) { Text(tr("Add Countdown", "কাউন্টডাউন যোগ করুন")) }
            }
        }
        items(sortedExams, key = { it.id }) { ex ->
            val isPast = ex.examDateMillis < nowMillis
            val daysLeft = max(0L, (ex.examDateMillis - nowMillis) / 86_400_000L)
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(ex.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("${ex.subject} • ${fmt.format(Date(ex.examDateMillis))}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Surface(
                        color = if (isPast) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.primaryContainer,
                        shape = MaterialTheme.shapes.small
                    ) {
                        Text(
                            text = if (isPast) tr("Past", "সম্পন্ন") else "${daysLeft}d",
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                    IconButton(onClick = { onDelete(ex.id) }) { Icon(Icons.Default.Delete, contentDescription = "Delete") }
                }
            }
        }
    }
}

@Composable
private fun ExamRoutineOrganizerScreen(
    profileId: Long,
    exams: List<ExamEventEntity>,
    onUpsert: (ExamEventEntity) -> Unit,
    onDelete: (Long) -> Unit,
    onBack: () -> Unit
) {
    var subject by remember { mutableStateOf("") }
    var daysAhead by remember { mutableStateOf("5") }
    var timeStr by remember { mutableStateOf("10:00 AM") }
    var hallNotes by remember { mutableStateOf("") }
    var groupByDate by remember { mutableStateOf(false) }
    val fmt = remember { SimpleDateFormat("EEE, dd MMM yyyy", Locale.US) }
    val dayKeyFmt = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US) }

    val sortedExams = remember(exams) { exams.sortedBy { it.examDateMillis } }
    val dateCounts = remember(sortedExams) {
        sortedExams.groupingBy { dayKeyFmt.format(Date(it.examDateMillis)) }.eachCount()
    }
    val conflictDateCount = dateCounts.values.count { it > 1 }

    ToolTopBar(title = tr("Exam Routine Organizer", "পরীক্ষার রুটিন অর্গানাইজার"), subtitle = tr("Chronological timetable & conflict checks", "তারিখ, সময় ও একই দিনের সতর্কতা"), onBack = onBack)

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = !groupByDate, onClick = { groupByDate = false }, label = { Text(tr("List View", "তালিকা")) })
                FilterChip(selected = groupByDate, onClick = { groupByDate = true }, label = { Text(tr("By Date", "তারিখ অনুযায়ী")) })
            }
        }

        if (conflictDateCount > 0) {
            item {
                ZoneCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                        Text(
                            text = tr(
                                "Same-day schedule alert: $conflictDateCount date(s) have multiple exams scheduled.",
                                "সতর্কতা: $conflictDateCount টি তারিখে একাধিক পরীক্ষা নির্ধারিত আছে।"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }
        }

        item {
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject / Paper") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = daysAhead, onValueChange = { daysAhead = it }, label = { Text("In Days") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(0.7f))
                    OutlinedTextField(value = timeStr, onValueChange = { timeStr = it }, label = { Text("Time") }, modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = hallNotes, onValueChange = { hallNotes = it }, label = { Text("Room / Seat / Syllabus") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(10.dp))
                Button(onClick = {
                    val d = (daysAhead.toLongOrNull() ?: 3L).coerceIn(0L, 365L)
                    if (subject.isNotBlank()) {
                        onUpsert(ExamEventEntity(profileId = profileId, title = "${subject.trim()} Exam", subject = subject.trim(), examDateMillis = System.currentTimeMillis() + d * 86_400_000L, examTime = timeStr.ifBlank { "10:00 AM" }, notes = hallNotes.trim(), isPersonalEvent = false))
                        subject = ""; hallNotes = ""
                    }
                }, modifier = Modifier.fillMaxWidth().height(48.dp)) { Text(tr("Add to Exam Routine", "রুটিনে যোগ করুন")) }
            }
        }

        if (groupByDate) {
            val grouped = sortedExams.groupBy { fmt.format(Date(it.examDateMillis)) }
            grouped.forEach { (dateLabel, list) ->
                item(key = "hdr_$dateLabel") {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(dateLabel, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        if (list.size > 1) {
                            Surface(color = MaterialTheme.colorScheme.errorContainer, shape = RoundedCornerShape(8.dp)) {
                                Text("Same-Day (${list.size})", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                            }
                        }
                    }
                }
                items(list, key = { it.id }) { ex ->
                    ZoneCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${ex.subject} — ${ex.examTime}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                if (ex.notes.isNotBlank()) Text(ex.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = { onDelete(ex.id) }) { Icon(Icons.Default.Delete, contentDescription = "Delete") }
                        }
                    }
                }
            }
        } else {
            items(sortedExams, key = { it.id }) { ex ->
                val dayKey = dayKeyFmt.format(Date(ex.examDateMillis))
                val hasSameDayConflict = (dateCounts[dayKey] ?: 0) > 1
                ZoneCard(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(fmt.format(Date(ex.examDateMillis)), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                if (hasSameDayConflict) {
                                    Surface(color = MaterialTheme.colorScheme.errorContainer, shape = RoundedCornerShape(6.dp)) {
                                        Text(tr("Same-Day", "একই দিন"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                    }
                                }
                            }
                            Text("${ex.subject} — ${ex.examTime}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            if (ex.notes.isNotBlank()) Text(ex.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = { onDelete(ex.id) }) { Icon(Icons.Default.Delete, contentDescription = "Delete") }
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultHistoryDedicatedScreen(
    records: List<AcademicRecordEntity>,
    onDelete: (Long) -> Unit,
    onBack: () -> Unit
) {
    val grouped = remember(records) { records.groupBy { it.termName } }
    val allTerms = remember(grouped) { grouped.keys.toList() }
    var selectedTerm by remember { mutableStateOf<String?>(null) }

    val filteredGroups = remember(grouped, selectedTerm) {
        if (selectedTerm == null) grouped else grouped.filterKeys { it == selectedTerm }
    }

    val termChartSeries = remember(grouped) {
        grouped.entries.take(6).map { (term, list) ->
            val gpa = AcademicAndHabitEngine.calculateWeightedGpa(list)
            term.take(8) to (gpa * 20).toInt().coerceIn(0, 100)
        }
    }

    ToolTopBar(title = tr("Result History", "ফলাফলের ইতিহাস"), subtitle = "${records.size} ${tr("saved records", "টি সংরক্ষিত রেকর্ড")}", onBack = onBack)

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (records.isEmpty()) {
            item { EmptyStateBanner(Icons.Default.HistoryEdu, tr("No saved results yet", "কোনো ফলাফল সংরক্ষিত নেই"), tr("Use GPA Calculator or Marks Calculator to save academic records.", "জিপিএ বা নম্বর ক্যালকুলেটর থেকে ফলাফল সংরক্ষণ করুন।")) }
        } else {
            if (allTerms.size > 1) {
                item {
                    ZoneCard(modifier = Modifier.fillMaxWidth()) {
                        Text(tr("Term GPA Comparison (Scaled %)", "টার্ম অনুযায়ী জিপিএ তুলনা"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        MiniBarChart(series = termChartSeries, valueSuffix = "%", barColor = MaterialTheme.colorScheme.primary)
                    }
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(selected = selectedTerm == null, onClick = { selectedTerm = null }, label = { Text(tr("All Terms", "সব টার্ম")) })
                        }
                        items(allTerms) { term ->
                            FilterChip(selected = selectedTerm == term, onClick = { selectedTerm = term }, label = { Text(term) })
                        }
                    }
                }
            }
            filteredGroups.forEach { (term, list) ->
                val termGpa = AcademicAndHabitEngine.calculateWeightedGpa(list)
                item(key = "term_$term") {
                    Text("$term • GPA ${String.format(Locale.US, "%.2f", termGpa)}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
                items(list, key = { it.id }) { rec ->
                    ZoneCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(rec.subject, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text("${MathEngine.formatNumber(rec.marksObtained)}/${MathEngine.formatNumber(rec.totalMarks)} • Grade ${rec.gradeLetter} (${String.format(Locale.US, "%.2f", rec.gradePoint)})", style = MaterialTheme.typography.bodySmall)
                            }
                            IconButton(onClick = { onDelete(rec.id) }) { Icon(Icons.Default.Delete, contentDescription = "Delete") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SubjectProgressTrackerScreen(
    records: List<AcademicRecordEntity>,
    sessions: List<StudySessionEntity>,
    onBack: () -> Unit
) {
    val allSubjects = remember(records, sessions) {
        (records.map { it.subject } + sessions.map { it.subject }).distinct().sorted()
    }
    ToolTopBar(title = tr("Subject Progress Tracker", "বিষয় অগ্রগতি ট্র্যাকার"), subtitle = tr("Marks & study time per subject", "বিষয়ভিত্তিক নম্বর ও সময়"), onBack = onBack)

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (allSubjects.isEmpty()) {
            item { EmptyStateBanner(Icons.Default.TrendingUp, tr("No subject data yet", "বিষয়ভিত্তিক তথ্য নেই"), tr("Log study sessions or save subject marks to visualize real subject growth.", "পড়ার সময় বা নম্বর সংরক্ষণ করলে অগ্রগতি এখানে দেখা যাবে।")) }
        } else {
            items(allSubjects) { subj ->
                val sRecs = records.filter { it.subject.equals(subj, ignoreCase = true) }
                val avgPct = if (sRecs.isNotEmpty()) sRecs.map { if (it.totalMarks > 0) (it.marksObtained / it.totalMarks) * 100.0 else 0.0 }.average() else 0.0
                val studyMins = sessions.filter { it.subject.equals(subj, ignoreCase = true) }.sumOf { it.durationMinutes }
                ZoneCard(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(subj, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("${tr("Study Time", "পড়ার সময়")}: ${studyMins} min • ${sRecs.size} ${tr("results", "ফলাফল")}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        AnimatedProgressRing(progress = (avgPct / 100.0).toFloat().coerceIn(0f, 1f), size = 56.dp, strokeWidth = 6.dp)
                    }
                }
            }
        }
    }
}
