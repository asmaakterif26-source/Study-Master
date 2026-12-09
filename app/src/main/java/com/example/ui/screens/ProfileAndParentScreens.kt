package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.core.StudentZone
import com.example.core.tr
import com.example.data.local.*
import com.example.data.repository.StudyMasterRepository
import com.example.domain.AcademicAndHabitEngine
import com.example.ui.components.MiniBarChart
import com.example.ui.components.ProfileAvatar
import com.example.ui.components.ToolTopBar
import com.example.ui.components.ZoneCard
import java.util.Locale

/**
 * PART 12 — STUDENT PROFILE SYSTEM & ANALYTICS SUMMARY
 * Supports multiple isolated student profiles, profile switching, daily goal, and Parent Mode launch.
 */
@Composable
fun ProfileScreen(
    activeProfile: StudentProfileEntity,
    allProfiles: List<StudentProfileEntity>,
    studySessions: List<StudySessionEntity>,
    todos: List<TodoItemEntity>,
    habits: List<HabitEntity>,
    habitLogs: List<HabitLogEntity>,
    routines: List<RoutineEntity>,
    gameProgress: List<GameProgressEntity>,
    onSwitchProfile: (Long) -> Unit,
    onCreateProfile: (name: String, className: String, zone: StudentZone, emoji: String) -> Unit,
    onUpdateProfile: ((StudentProfileEntity) -> StudentProfileEntity) -> Unit,
    onOpenParentDashboard: () -> Unit
) {
    val zone = StudentZone.fromId(activeProfile.zoneId)
    val analytics = remember(studySessions, todos, habits, habitLogs, routines) {
        AcademicAndHabitEngine.computeAnalytics(studySessions, todos, habits, habitLogs, routines)
    }
    val totalStars = remember(gameProgress) { gameProgress.sumOf { it.starsEarned } }
    var showAddProfile by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("profile_screen_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    ProfileAvatar(
                        name = activeProfile.name,
                        avatarUri = activeProfile.avatarUri,
                        avatarEmoji = activeProfile.avatarEmoji,
                        size = 68.dp
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(activeProfile.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
                        Text("${activeProfile.className} • ${tr(zone.titleEn, zone.titleBn)}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                        Text("Profile ID: #SM-${String.format(Locale.US, "%04d", activeProfile.id)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Spacer(Modifier.height(14.dp))
                Text(tr("Active Zone Style", "সক্রিয় জোন স্টাইল"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StudentZone.entries.forEach { z ->
                        val picked = z == zone
                        FilterChip(
                            selected = picked,
                            onClick = {
                                onUpdateProfile { p ->
                                    val newClass = if (p.className in z.classOptions) p.className else z.classOptions.first()
                                    p.copy(zoneId = z.id, className = newClass)
                                }
                            },
                            label = {
                                Text(
                                    text = when (z) {
                                        StudentZone.KIDS -> tr("Kids", "কিডস")
                                        StudentZone.JUNIOR -> tr("Junior", "জুনিয়র")
                                        StudentZone.SENIOR -> tr("Senior", "সিনিয়র")
                                        StudentZone.ADVANCED -> tr("Pro", "অ্যাডভান্সড")
                                    },
                                    maxLines = 1
                                )
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text("${tr("Daily Study Goal", "দৈনিক পড়াশোনার লক্ষ্য")}: ${activeProfile.dailyStudyGoalMinutes} min", style = MaterialTheme.typography.labelLarge)
                Slider(
                    value = activeProfile.dailyStudyGoalMinutes.toFloat(),
                    onValueChange = { mins ->
                        onUpdateProfile { it.copy(dailyStudyGoalMinutes = (mins.toInt() / 15) * 15) }
                    },
                    valueRange = 30f..480f
                )
            }
        }

        // Real Productivity & Analytics Card (Part 17)
        item {
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                Text(tr("Personal Analytics Summary", "ব্যক্তিগত অগ্রগতির সারসংক্ষেপ"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    StatColumn(tr("Weekly", "সাপ্তাহিক"), "${analytics.weeklyStudyMinutes}m")
                    StatColumn(tr("Monthly", "মাসিক"), "${analytics.monthlyStudyMinutes}m")
                    StatColumn(tr("Tasks", "কাজ"), "${analytics.todoCompleted}/${analytics.todoTotal}")
                    StatColumn(tr("Game Stars", "তারকা"), "⭐ $totalStars")
                }
                Spacer(Modifier.height(10.dp))
                com.example.ui.components.GlowingSplineChart(series = analytics.last7DaysSeries)
                if (analytics.subjectMinutes.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    Text(tr("Time by Subject", "বিষয়ভিত্তিক সময়"), style = MaterialTheme.typography.labelLarge)
                    analytics.subjectMinutes.forEach { (subj, mins) ->
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(subj, style = MaterialTheme.typography.bodySmall)
                            Text("${mins} min", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Parent Dashboard Entry Card
        item {
            ZoneCard(
                modifier = Modifier.fillMaxWidth().testTag("open_parent_dashboard_card"),
                onClick = onOpenParentDashboard
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    com.example.ui.components.ZoneIconBadge(
                        icon = Icons.Default.AdminPanelSettings,
                        size = 46.dp,
                        iconSize = 24.dp
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(tr("Parent Dashboard (PIN Protected)", "প্যারেন্ট ড্যাশবোর্ড (পিন সুরক্ষিত)"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(tr("View multi-student reports while keeping private diaries hidden", "শিক্ষার্থীর অগ্রগতি দেখুন (ব্যক্তিগত ডায়েরি গোপন রেখে)"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = null)
                }
            }
        }

        // Student Profiles Switcher (Strict Profile Isolation)
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(tr("Student Profiles", "শিক্ষার্থী প্রোফাইলসমূহ"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                FilledTonalButton(onClick = { showAddProfile = true }, modifier = Modifier.testTag("add_student_profile_btn")) {
                    Icon(Icons.Default.PersonAdd, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text(tr("Add Profile", "নতুন প্রোফাইল"))
                }
            }
        }

        items(allProfiles, key = { it.id }) { prof ->
            val isActive = prof.id == activeProfile.id
            val pZone = StudentZone.fromId(prof.zoneId)
            ZoneCard(
                modifier = Modifier.fillMaxWidth().testTag("profile_row_${prof.id}"),
                onClick = { if (!isActive) onSwitchProfile(prof.id) },
                containerColor = if (isActive) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f) else null,
                contentPadding = PaddingValues(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ProfileAvatar(name = prof.name, avatarUri = prof.avatarUri, avatarEmoji = prof.avatarEmoji, size = 44.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(prof.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("${prof.className} • ${tr(pZone.titleEn, pZone.titleBn)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (isActive) {
                        AssistChip(onClick = {}, label = { Text(tr("Active", "সক্রিয়")) })
                    } else {
                        Text(tr("Switch", "পরিবর্তন"), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }

    if (showAddProfile) {
        var pName by remember { mutableStateOf("") }
        var pZone by remember { mutableStateOf(StudentZone.KIDS) }
        var pClass by remember { mutableStateOf(StudentZone.KIDS.classOptions.first()) }
        var pEmoji by remember { mutableStateOf("🌟") }
        AlertDialog(
            onDismissRequest = { showAddProfile = false },
            title = { Text(tr("Create Isolated Student Profile", "নতুন শিক্ষার্থী প্রোফাইল")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = pName, onValueChange = { pName = it }, label = { Text("Student Name") }, singleLine = true)
                    Text("Zone", style = MaterialTheme.typography.labelMedium)
                    @OptIn(ExperimentalLayoutApi::class)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        StudentZone.entries.forEach { z ->
                            FilterChip(
                                selected = pZone == z,
                                onClick = { pZone = z; pClass = z.classOptions.first() },
                                label = { Text(z.titleEn) }
                            )
                        }
                    }
                    Text("Class / Category", style = MaterialTheme.typography.labelMedium)
                    @OptIn(ExperimentalLayoutApi::class)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        pZone.classOptions.forEach { c ->
                            FilterChip(selected = pClass == c, onClick = { pClass = c }, label = { Text(c) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (pName.isNotBlank()) {
                        onCreateProfile(pName.trim(), pClass, pZone, pEmoji)
                        showAddProfile = false
                    }
                }) { Text(tr("Create", "তৈরি করুন")) }
            },
            dismissButton = { TextButton(onClick = { showAddProfile = false }) { Text(tr("Cancel", "বাতিল")) } }
        )
    }
}

@Composable
private fun StatColumn(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

