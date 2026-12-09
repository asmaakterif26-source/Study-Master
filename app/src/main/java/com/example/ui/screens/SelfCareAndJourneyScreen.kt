package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.tr
import com.example.data.local.CompanionStateEntity
import com.example.data.repository.StudyMasterRepository
import com.example.ui.components.ZoneCard
import com.example.ui.theme.LocalZoneTokens
import kotlinx.coroutines.delay

private data class HabitJourneyPlan(
    val id: String,
    val titleEn: String,
    val titleBn: String,
    val milestones: List<String>
)

private val BUILTIN_JOURNEYS = listOf(
    HabitJourneyPlan(
        "morning",
        "Morning Momentum Journey",
        "সকালের ছন্দ জার্নি",
        listOf("Drink a glass of water after waking", "Make your bed & stretch 2 min", "Review today's top 2 study goals", "Complete a 20-min focused warm-up")
    ),
    HabitJourneyPlan(
        "night",
        "Calm Night Routine Journey",
        "প্রশান্ত রাতের রুটিন",
        listOf("Pack tomorrow's books & desk", "Put screens away 20 min before rest", "Write one thing you're proud of today", "Aim for consistent restful sleep")
    ),
    HabitJourneyPlan(
        "reading",
        "Daily Reading Journey",
        "দৈনিক পাঠাভ্যাস জার্নি",
        listOf("Read 5 pages without distractions", "Highlight one new idea or word", "Summarize what you read in 2 sentences", "Share or note your favorite takeaway")
    ),
    HabitJourneyPlan(
        "consistency",
        "Study Consistency Journey",
        "পড়াশোনার ধারাবাহিকতা",
        listOf("Start with a tiny 10-minute session", "Use the Study Timer once today", "Complete 1 study or revision session", "Celebrate showing up with kindness")
    ),
    HabitJourneyPlan(
        "organization",
        "Personal Organization Journey",
        "ব্যক্তিগত শৃঙ্খলা জার্নি",
        listOf("Sort your notes into folders", "Schedule tomorrow's Time Blocks", "Check upcoming Calendar deadlines", "Do a 3-minute desk reset")
    )
)

/**
 * PART 9D — GUIDED HABIT JOURNEY
 */
@Composable
fun GuidedHabitJourneyTab(
    profileId: Long,
    companionState: CompanionStateEntity?,
    onSaveCompanion: (CompanionStateEntity) -> Unit
) {
    val state = companionState ?: CompanionStateEntity(profileId = profileId)
    val progressMap = remember(state.journeyProgressCsv) {
        state.journeyProgressCsv.split("|").filter { ":" in it }.associate {
            val parts = it.split(":")
            parts[0] to (parts.getOrNull(1)?.toIntOrNull() ?: 0)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                Text(tr("Guided Habit Journeys", "গাইডেড হ্যাবিট জার্নি"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(
                    tr("Flexible, encouraging step-by-step milestones at your own pace.", "নিজের গতিতে ধাপে ধাপে ভালো অভ্যাস গড়ার সহায়ক পথচলা।"),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        items(BUILTIN_JOURNEYS) { journey ->
            val completedSteps = (progressMap[journey.id] ?: 0).coerceIn(0, journey.milestones.size)
            val ratio = completedSteps.toFloat() / journey.milestones.size.toFloat()
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(tr(journey.titleEn, journey.titleBn), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("$completedSteps/${journey.milestones.size}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                }
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(progress = { ratio }, modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)))
                Spacer(Modifier.height(10.dp))
                journey.milestones.forEachIndexed { idx, stepText ->
                    val done = idx < completedSteps
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 3.dp)) {
                        Icon(
                            imageVector = if (done) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(stepText, style = MaterialTheme.typography.bodySmall)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            val next = if (completedSteps < journey.milestones.size) completedSteps + 1 else 0
                            val updated = progressMap.toMutableMap().apply { put(journey.id, next) }
                            val csv = updated.entries.joinToString("|") { "${it.key}:${it.value}" }
                            onSaveCompanion(
                                state.copy(
                                    journeyProgressCsv = csv,
                                    energyStars = state.energyStars + if (next > completedSteps) 2 else 0
                                )
                            )
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            if (completedSteps < journey.milestones.size) tr("Complete Next Milestone (+2 ⭐)", "পরের ধাপ সম্পন্ন (+২ ⭐)")
                            else tr("Restart Journey", "আবার শুরু করুন")
                        )
                    }
                }
            }
        }
    }
}

/**
 * PART 9E — SELF-CARE COMPANION
 * Friendly, non-punitive owl companion with mood check-in, self-care goals,
 * box breathing relaxation activity, and private reflection. Not a medical tool.
 */
@Composable
fun SelfCareCompanionTab(
    profileId: Long,
    companionState: CompanionStateEntity?,
    onSaveCompanion: (CompanionStateEntity) -> Unit
) {
    val todayKey = remember { StudyMasterRepository.todayDateKey() }
    val state = companionState ?: CompanionStateEntity(profileId = profileId)

    val completedTodaySet = remember(state.completedGoalsDateKey, state.completedGoalsCsv, todayKey) {
        if (state.completedGoalsDateKey == todayKey) {
            state.completedGoalsCsv.split(",").filter { it.isNotBlank() }.toSet()
        } else emptySet()
    }

    var companionNameInput by remember(state.companionName) { mutableStateOf(state.companionName) }
    var reflectionInput by remember { mutableStateOf("") }
    var breathingActive by remember { mutableStateOf(false) }
    var breathPhase by remember { mutableStateOf("Ready to breathe calmly") }
    var breathExpand by remember { mutableStateOf(false) }

    LaunchedEffect(breathingActive) {
        while (breathingActive) {
            breathPhase = "Inhale gently (4s)..."
            breathExpand = true
            delay(4000L)
            breathPhase = "Hold softly (4s)..."
            delay(4000L)
            breathPhase = "Exhale slowly (4s)..."
            breathExpand = false
            delay(4000L)
        }
    }

    val breathScale by animateFloatAsState(
        targetValue = if (breathExpand) 1.18f else 0.92f,
        animationSpec = tween(durationMillis = 3200),
        label = "breath_circle"
    )

    val selfCareGoals = listOf(
        "hydrate" to tr("Drink a glass of water", "এক গ্লাস পানি পান করুন"),
        "stretch" to tr("Take a 2-minute stretch break", "২ মিনিট হালকা ব্যায়াম করুন"),
        "eyes" to tr("Rest your eyes from screens", "চোখকে স্ক্রিন থেকে বিশ্রাম দিন"),
        "kindness" to tr("Tell yourself one encouraging thing", "নিজেকে একটি ভালো কথা বলুন")
    )
    val moods = listOf("😊 Happy", "😌 Calm", "💪 Focused", "😴 Tired", "🌧️ Overwhelmed")
    val accessories = listOf("Golden Glasses", "Scholar Scarf", "Star Hat", "Cozy Cap")

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Zone-Adapted Companion / Wellness Hero Card
        item {
            val isKids = LocalZoneTokens.current.isPlayful
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                if (isKids) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        Image(
                            painter = painterResource(id = R.drawable.img_companion_owl_1796800566838),
                            contentDescription = "Self-Care Owl Companion",
                            modifier = Modifier.size(92.dp).clip(RoundedCornerShape(20.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${state.companionName} • ⭐ ${state.energyStars}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${tr("Accessory", "সাজসজ্জা")}: ${state.accessory} • ${tr("Mood", "অনুভূতি")}: ${state.lastMood}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = tr("I'm glad you're here today. Rest and progress both belong in your day!", "আজ তোমাকে দেখে ভালো লাগছে। বিশ্রাম ও পড়াশোনা দুটোই জরুরি!"),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = companionNameInput,
                            onValueChange = { companionNameInput = it },
                            label = { Text(tr("Companion Name", "সঙ্গীর নাম")) },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Button(onClick = {
                            if (companionNameInput.isNotBlank()) onSaveCompanion(state.copy(companionName = companionNameInput.trim()))
                        }) { Text(tr("Save", "সংরক্ষণ")) }
                    }
                    Spacer(Modifier.height(6.dp))
                    @OptIn(ExperimentalLayoutApi::class)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        accessories.forEach { acc ->
                            FilterChip(
                                selected = state.accessory == acc,
                                onClick = { onSaveCompanion(state.copy(accessory = acc)) },
                                label = { Text(acc) }
                            )
                        }
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.SelfImprovement,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tr("Daily Focus & Wellbeing", "দৈনিক প্রশান্তি ও সেলফ-কেয়ার"),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${tr("Current check-in", "বর্তমান অবস্থা")}: ${state.lastMood} • ${state.energyStars} pts",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = tr("Calm study habits, optional check-ins, and structured rest breaks.", "সুস্থ রুটিন, ঐচ্ছিক চেক-ইন এবং প্রশান্ত বিরতি।"),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Gentle Mood Check-In
        item {
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                Text(tr("Gentle Mood Check-In", "আজ কেমন লাগছে?"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                @OptIn(ExperimentalLayoutApi::class)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    moods.forEach { mood ->
                        FilterChip(
                            selected = state.lastMood == mood,
                            onClick = {
                                val updatedLog = (listOf("$todayKey:$mood") + state.moodLog.split("|").filter { it.isNotBlank() }).take(14).joinToString("|")
                                onSaveCompanion(state.copy(lastMood = mood, moodLog = updatedLog, energyStars = state.energyStars + 1))
                            },
                            label = { Text(mood) }
                        )
                    }
                }
            }
        }

        // Daily Self-Care Goals
        item {
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                Text(tr("Daily Self-Care Goals", "দৈনিক সেলফ-কেয়ার লক্ষ্য"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                selfCareGoals.forEach { (id, label) ->
                    val checked = id in completedTodaySet
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Checkbox(
                            checked = checked,
                            onCheckedChange = { nowChecked ->
                                val nextSet = completedTodaySet.toMutableSet()
                                if (nowChecked) nextSet.add(id) else nextSet.remove(id)
                                onSaveCompanion(
                                    state.copy(
                                        completedGoalsDateKey = todayKey,
                                        completedGoalsCsv = nextSet.joinToString(","),
                                        energyStars = (state.energyStars + if (nowChecked) 2 else 0)
                                    )
                                )
                            }
                        )
                        Text(label, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        // Relaxation Box Breathing Activity
        item {
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                Text(tr("Calm Breathing Break", "প্রশান্ত শ্বাস-প্রশ্বাস বিরতি"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .scale(breathScale)
                        .align(Alignment.CenterHorizontally)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.secondaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Air, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.size(36.dp))
                }
                Spacer(Modifier.height(8.dp))
                Text(breathPhase, style = MaterialTheme.typography.titleSmall, modifier = Modifier.align(Alignment.CenterHorizontally))
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = { breathingActive = !breathingActive },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (breathingActive) tr("Stop Breathing Exercise", "বন্ধ করুন") else tr("Start 4-4-4 Breathing", "৪-৪-৪ শ্বাস ব্যায়াম শুরু"))
                }
            }
        }

        // Personal Reflection (private)
        item {
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                Text(tr("Private Reflection", "ব্যক্তিগত ভাবনা"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = reflectionInput,
                    onValueChange = { reflectionInput = it },
                    label = { Text(tr("One calm thought or gratitude...", "একটি ভালো ভাবনা লিখুন...")) },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        if (reflectionInput.isNotBlank()) {
                            val combined = (listOf("$todayKey: ${reflectionInput.trim()}") + state.privateReflections.split("\n").filter { it.isNotBlank() }).take(10).joinToString("\n")
                            onSaveCompanion(state.copy(privateReflections = combined, energyStars = state.energyStars + 1))
                            reflectionInput = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text(tr("Save Private Reflection", "ভাবনা সংরক্ষণ করুন")) }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = tr("Note: Your Self-Care Companion is a friendly daily wellness buddy, not a medical or mental health professional.", "দ্রষ্টব্য: এটি একটি বন্ধুত্বপূর্ণ দৈনন্দিন সঙ্গী, কোনো চিকিৎসক বা মানসিক স্বাস্থ্য পেশাদার নয়।"),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
