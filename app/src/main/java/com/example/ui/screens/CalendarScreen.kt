package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.core.tr
import com.example.data.local.*
import com.example.data.repository.StudyMasterRepository
import com.example.domain.AcademicAndHabitEngine
import com.example.ui.components.EmptyStateBanner
import com.example.ui.components.ZoneCard
import java.text.SimpleDateFormat
import java.util.*

/**
 * PART 16 — CALENDAR & REMINDERS
 * Monthly, Weekly, and Daily agenda views unifying Time Blocks, Exams, Reminders, and Personal Events.
 */
@Composable
fun CalendarScreen(
    profileId: Long,
    timeBlocks: List<TimeBlockEntity>,
    examEvents: List<ExamEventEntity>,
    reminders: List<ReminderEntity>,
    onUpsertEvent: (ExamEventEntity) -> Unit,
    onDeleteEvent: (Long) -> Unit,
    onOpenReminders: () -> Unit
) {
    var viewMode by remember { mutableIntStateOf(0) } // 0=Monthly, 1=Weekly, 2=Daily
    var monthOffset by remember { mutableIntStateOf(0) }
    var selectedDateKey by remember { mutableStateOf(StudyMasterRepository.todayDateKey()) }
    var showAddEvent by remember { mutableStateOf(false) }

    val sdfKey = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US) }
    val monthTitleFmt = remember { SimpleDateFormat("MMMM yyyy", Locale.US) }

    val displayCal = remember(monthOffset) {
        Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, monthOffset)
        }
    }
    val daysInMonth = displayCal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val firstDayOfWeek = displayCal.get(Calendar.DAY_OF_WEEK) - 1 // 0=Sun

    val eventDatesSet = remember(timeBlocks, examEvents, reminders) {
        val set = mutableSetOf<String>()
        timeBlocks.forEach { set.add(it.dateKey) }
        examEvents.forEach { set.add(StudyMasterRepository.dateKeyFromMillis(it.examDateMillis)) }
        reminders.forEach { set.add(StudyMasterRepository.dateKeyFromMillis(it.triggerAtMillis)) }
        set
    }

    val dayBlocks = timeBlocks.filter { it.dateKey == selectedDateKey }
    val dayEvents = examEvents.filter { StudyMasterRepository.dateKeyFromMillis(it.examDateMillis) == selectedDateKey }
    val dayReminders = reminders.filter { StudyMasterRepository.dateKeyFromMillis(it.triggerAtMillis) == selectedDateKey }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(tr("Calendar & Schedule", "ক্যালেন্ডার ও সময়সূচি"), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Row {
                    IconButton(onClick = onOpenReminders) {
                        Icon(Icons.Default.Notifications, contentDescription = "Manage reminders")
                    }
                    IconButton(onClick = { showAddEvent = true }) {
                        Icon(Icons.Default.AddCircle, contentDescription = "Add personal event", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = viewMode == 0, onClick = { viewMode = 0 }, label = { Text(tr("Monthly", "মাসিক")) })
                FilterChip(selected = viewMode == 1, onClick = { viewMode = 1 }, label = { Text(tr("Weekly", "সাপ্তাহিক")) })
                FilterChip(selected = viewMode == 2, onClick = { viewMode = 2 }, label = { Text(tr("Daily", "দৈনিক")) })
            }
        }

        if (viewMode == 0) {
            item {
                ZoneCard(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { monthOffset-- }) { Icon(Icons.Default.ChevronLeft, contentDescription = "Prev month") }
                        Text(monthTitleFmt.format(displayCal.time), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        IconButton(onClick = { monthOffset++ }) { Icon(Icons.Default.ChevronRight, contentDescription = "Next month") }
                    }
                    Row(modifier = Modifier.fillMaxWidth()) {
                        listOf("S", "M", "T", "W", "T", "F", "S").forEach { d ->
                            Text(d, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center, modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    val cells = List(firstDayOfWeek) { null } + (1..daysInMonth).toList()
                    cells.chunked(7).forEach { week ->
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                            for (i in 0 until 7) {
                                val dayNum = week.getOrNull(i)
                                if (dayNum == null) {
                                    Spacer(Modifier.weight(1f))
                                } else {
                                    val c = (displayCal.clone() as Calendar).apply { set(Calendar.DAY_OF_MONTH, dayNum) }
                                    val key = sdfKey.format(c.time)
                                    val isSelected = key == selectedDateKey
                                    val hasEvents = key in eventDatesSet
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(40.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface)
                                            .clickable { selectedDateKey = key },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = "$dayNum",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                            )
                                            if (hasEvents) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(5.dp)
                                                        .clip(CircleShape)
                                                        .background(if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.tertiary)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else if (viewMode == 1) {
            item {
                val weekKeys = (0..6).map { StudyMasterRepository.todayDateKey(it) }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    weekKeys.forEach { k ->
                        val isSel = k == selectedDateKey
                        ZoneCard(
                            modifier = Modifier.weight(1f),
                            onClick = { selectedDateKey = k },
                            containerColor = if (isSel) MaterialTheme.colorScheme.primaryContainer else null,
                            contentPadding = PaddingValues(vertical = 10.dp, horizontal = 4.dp)
                        ) {
                            Text(k.takeLast(2), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.CenterHorizontally))
                            if (k in eventDatesSet) {
                                Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary).align(Alignment.CenterHorizontally))
                            }
                        }
                    }
                }
            }
        }

        item {
            Text("${tr("Agenda for", "সময়সূচি")}: $selectedDateKey", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }

        if (dayBlocks.isEmpty() && dayEvents.isEmpty() && dayReminders.isEmpty()) {
            item {
                EmptyStateBanner(
                    icon = Icons.Default.EventAvailable,
                    title = tr("Open schedule on $selectedDateKey", "$selectedDateKey তারিখে কোনো ইভেন্ট নেই"),
                    subtitle = tr("Tap '+' above to add a personal event, or schedule Time Blocks & Reminders.", "ব্যক্তিগত ইভেন্ট যোগ করতে উপরে '+' ট্যাপ করুন।")
                )
            }
        }

        items(dayBlocks, key = { "tb_${it.id}" }) { b ->
            ZoneCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                Text("⏱ ${b.title} (${b.blockType})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text("${AcademicAndHabitEngine.formatMinutesOfDay(b.startMinutes)} – ${AcademicAndHabitEngine.formatMinutesOfDay(b.endMinutes)}", style = MaterialTheme.typography.bodySmall)
            }
        }
        items(dayEvents, key = { "ev_${it.id}" }) { e ->
            ZoneCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(if (e.isPersonalEvent) "📅 ${e.title}" else "🎓 Exam: ${e.title}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("${e.subject} • ${e.examTime} ${e.notes}", style = MaterialTheme.typography.bodySmall)
                    }
                    IconButton(onClick = { onDeleteEvent(e.id) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete event")
                    }
                }
            }
        }
        items(dayReminders, key = { "rem_${it.id}" }) { r ->
            ZoneCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                Text("🔔 Reminder: ${r.title}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            }
        }
    }

    if (showAddEvent) {
        var title by remember { mutableStateOf("") }
        var time by remember { mutableStateOf("04:00 PM") }
        var notes by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddEvent = false },
            title = { Text(tr("Add Event on $selectedDateKey", "ইভেন্ট যোগ করুন")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Event Title") })
                    OutlinedTextField(value = time, onValueChange = { time = it }, label = { Text("Time") })
                    OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank()) {
                        val dateMillis = sdfKey.parse(selectedDateKey)?.time ?: System.currentTimeMillis()
                        onUpsertEvent(
                            ExamEventEntity(
                                profileId = profileId,
                                title = title.trim(),
                                subject = "Personal",
                                examDateMillis = dateMillis,
                                examTime = time.ifBlank { "04:00 PM" },
                                notes = notes.trim(),
                                isPersonalEvent = true
                            )
                        )
                        showAddEvent = false
                    }
                }) { Text(tr("Save", "সংরক্ষণ")) }
            },
            dismissButton = { TextButton(onClick = { showAddEvent = false }) { Text(tr("Cancel", "বাতিল")) } }
        )
    }
}
