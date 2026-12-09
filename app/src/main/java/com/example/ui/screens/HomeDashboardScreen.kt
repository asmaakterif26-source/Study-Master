package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.*
import com.example.data.local.*
import com.example.data.repository.StudyMasterRepository
import com.example.domain.AcademicAndHabitEngine
import com.example.ui.components.*
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalZoneTokens
import java.text.SimpleDateFormat
import java.util.*

/**
 * Dispatches to 4 genuinely different Zone-Specific Dashboard layouts
 * strictly matching all 3 uploaded visual design references.
 */
@Composable
fun HomeDashboardScreen(
    profile: StudentProfileEntity,
    notes: List<NoteEntity>,
    habits: List<HabitEntity>,
    habitLogs: List<HabitLogEntity>,
    routines: List<RoutineEntity>,
    timeBlocks: List<TimeBlockEntity>,
    studySessions: List<StudySessionEntity>,
    todos: List<TodoItemEntity>,
    examEvents: List<ExamEventEntity>,
    academicRecords: List<AcademicRecordEntity>,
    workspacePages: List<WorkspacePageEntity>,
    gameProgress: List<GameProgressEntity>,
    onToggleTodo: (TodoItemEntity) -> Unit,
    onNavigate: (MainDestination) -> Unit,
    onOpenTool: (String) -> Unit,
    onOpenParentMode: () -> Unit
) {
    val zone = StudentZone.fromId(profile.zoneId)
    val todayKey = remember { StudyMasterRepository.todayDateKey() }
    val analytics = remember(studySessions, todos, habits, habitLogs, routines) {
        AcademicAndHabitEngine.computeAnalytics(
            sessions = studySessions,
            todos = todos,
            habits = habits,
            habitLogs = habitLogs,
            routines = routines,
            todayKey = todayKey
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when (zone) {
            StudentZone.KIDS -> KidsZoneDashboard(
                profile = profile,
                analytics = analytics,
                routines = routines,
                gameProgress = gameProgress,
                onNavigate = onNavigate,
                onOpenTool = onOpenTool,
                onOpenParentMode = onOpenParentMode
            )
            StudentZone.JUNIOR -> JuniorZoneDashboard(
                profile = profile,
                analytics = analytics,
                routines = routines,
                todos = todos,
                academicRecords = academicRecords,
                onToggleTodo = onToggleTodo,
                onNavigate = onNavigate,
                onOpenTool = onOpenTool,
                onOpenParentMode = onOpenParentMode
            )
            StudentZone.SENIOR -> SeniorZoneDashboard(
                profile = profile,
                analytics = analytics,
                routines = routines,
                todos = todos,
                examEvents = examEvents,
                academicRecords = academicRecords,
                onToggleTodo = onToggleTodo,
                onNavigate = onNavigate,
                onOpenTool = onOpenTool,
                onOpenParentMode = onOpenParentMode
            )
            StudentZone.ADVANCED -> AdvancedZoneDashboard(
                profile = profile,
                analytics = analytics,
                notes = notes,
                timeBlocks = timeBlocks,
                todos = todos,
                workspacePages = workspacePages,
                todayKey = todayKey,
                onToggleTodo = onToggleTodo,
                onNavigate = onNavigate,
                onOpenTool = onOpenTool,
                onOpenParentMode = onOpenParentMode
            )
        }
    }
}

private data class KidsCategoryPill(
    val label: String,
    val emoji: String,
    val bgColor: Color,
    val toolId: String
)

private data class KidsBadgeItem(
    val label: String,
    val emoji: String,
    val bgStart: Color,
    val bgEnd: Color
)

/**
 * ZONE 1 — KIDS ZONE DASHBOARD (Class 1–5)
 * Faithfully matches Uploaded Reference Image 1:
 * Airy soft pearl-lavender surface, waving 3D Pixar kid mascot, 4-icon floating pastel pill card,
 * signature periwinkle-violet Daily Goal banner with smiling 3D star, Continue Learning card with
 * purple play circle, 2-column 3D illustrated Space & Dino adventure cards, Progress & Badges.
 */
@Composable
private fun KidsZoneDashboard(
    profile: StudentProfileEntity,
    analytics: com.example.domain.ProductivityAnalytics,
    routines: List<RoutineEntity>,
    gameProgress: List<GameProgressEntity>,
    onNavigate: (MainDestination) -> Unit,
    onOpenTool: (String) -> Unit,
    onOpenParentMode: () -> Unit
) {
    val tokens = LocalZoneTokens.current
    val reduceMotion = LocalReduceMotion.current
    val infinite = rememberInfiniteTransition(label = "kids_mascot")
    val mascotBob by infinite.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(tween(1700, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "bob"
    )
    val totalStars = remember(gameProgress) { gameProgress.sumOf { it.starsEarned } }
    val goalRatio = (analytics.todayStudyMinutes.toFloat() / profile.dailyStudyGoalMinutes.coerceAtLeast(1)).coerceIn(0f, 1f)
    val goalPct = (goalRatio * 100f).toInt().coerceIn(0, 100)

    val softCardColor = if (tokens.isDark) Color(0xFF281F4D) else Color.White
    val softShadow = if (tokens.isDark) 4.dp else 8.dp

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("dashboard_kids"),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // 1. Minimalist Circular Top Bar (Reference 1)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = softCardColor,
                    shadowElevation = 5.dp,
                    modifier = Modifier.clickable { onNavigate(MainDestination.PROFILE) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.Menu, contentDescription = "Profile", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
                        Text(
                            profile.className,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = softCardColor,
                        shadowElevation = 5.dp,
                        modifier = Modifier.clickable { onOpenTool("prod_achievements") }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("⭐", fontSize = 15.sp)
                            Text(
                                "$totalStars",
                                style = MaterialTheme.typography.labelLarge,
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF7B6AF5),
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .clickable { onNavigate(MainDestination.TOOLS) }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Search, contentDescription = "Search Tools", tint = Color.White, modifier = Modifier.size(21.dp))
                        }
                    }
                    Surface(
                        shape = CircleShape,
                        color = softCardColor,
                        shadowElevation = 5.dp,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onOpenParentMode)
                            .testTag("home_parent_mode_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.AdminPanelSettings, contentDescription = "Parent Dashboard", tint = Color(0xFF7B6AF5), modifier = Modifier.size(21.dp))
                        }
                    }
                }
            }
        }

        // 2. Greeting + Waving 3D Pixar Kid Character + 4-Icon Floating White Pill Bar (Reference 1!)
        item {
            StaggeredReveal(index = 0) {
                Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(bottom = 14.dp, end = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "${tr("Hi", "হ্যালো")}, ${profile.name}! 👋",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = tr("Ready to learn something awesome today?", "আজ দারুণ কিছু শিখতে প্রস্তুত?"),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                lineHeight = 28.sp,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        Image(
                            painter = painterResource(id = R.drawable.img_kids_mascot_1796806344356),
                            contentDescription = "Friendly 3D Study Buddy",
                            modifier = Modifier
                                .size(124.dp)
                                .offset(y = if (reduceMotion) 0.dp else mascotBob.dp)
                                .clip(RoundedCornerShape(28.dp))
                                .clickable { onOpenTool("habit_companion") },
                            contentScale = ContentScale.Crop
                        )
                    }

                    // 4-Column Floating White Category Pill Bar right below character
                    val categories = listOf(
                        KidsCategoryPill(tr("Notes", "নোটস"), "📖", Color(0xFFEDE9FE), "study_notes_shortcut"),
                        KidsCategoryPill(tr("Math", "গণিত"), "🔢", Color(0xFFFCE7F3), "math_multiplication"),
                        KidsCategoryPill(tr("Habits", "অভ্যাস"), "🧪", Color(0xFFD6FAFF), "habit_daily_goals"),
                        KidsCategoryPill(tr("Games", "গেমস"), "🎨", Color(0xFFFFF3C4), "game_math_challenge")
                    )
                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        color = softCardColor,
                        shadowElevation = softShadow,
                        border = BorderStroke(1.dp, if (tokens.isDark) Color(0x44C084FC) else Color(0xFFEBE8FA)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            categories.forEach { cat ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { onOpenTool(cat.toolId) }
                                        .padding(vertical = 4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(54.dp)
                                            .clip(CircleShape)
                                            .background(cat.bgColor)
                                            .border(1.5.dp, Color.White, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(cat.emoji, fontSize = 26.sp)
                                    }
                                    Text(
                                        text = cat.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Signature Periwinkle-Violet Daily Goal Banner with Smiling Star (Reference 1!)
        item {
            StaggeredReveal(index = 1) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(26.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF9384FA), Color(0xFF7462F0), Color(0xFF6352E8))
                            )
                        )
                        .clickable { onOpenTool("prod_daily_goals") }
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = tr("Daily Goal", "দৈনিক লক্ষ্য"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Text(
                                text = tr("Keep it up!\nYou're doing great.", "চালিয়ে যাও!\nতুমি দারুণ করছো।"),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.90f)
                            )
                            Spacer(Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(Color.White.copy(alpha = 0.28f))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(goalRatio.coerceAtLeast(0.12f))
                                            .fillMaxHeight()
                                            .clip(RoundedCornerShape(50))
                                            .background(Color(0xFFFDE047))
                                    )
                                }
                                Text(
                                    text = "${analytics.todayStudyMinutes}/${profile.dailyStudyGoalMinutes}m",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        // Glowing 3D Golden Star Emblem
                        Box(
                            modifier = Modifier
                                .size(74.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        listOf(Color(0x55FDE047), Color.Transparent)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("⭐", fontSize = 50.sp)
                        }
                    }
                }
            }
        }

        // 4. Continue Learning Floating Card with Purple Circular Play Button (Reference 1!)
        item {
            StaggeredReveal(index = 2) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            tr("Continue Learning", "পড়াশোনা চালিয়ে যাও"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            tr("See all", "সব দেখো"),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF7B6AF5),
                            modifier = Modifier.clickable { onNavigate(MainDestination.ROUTINE) }
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = softCardColor,
                        shadowElevation = softShadow,
                        border = BorderStroke(1.dp, if (tokens.isDark) Color(0x44C084FC) else Color(0xFFEBE8FA)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenTool("study_timer") }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_companion_owl_1796800566838),
                                contentDescription = "Study Adventure",
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(18.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = routines.firstOrNull()?.title ?: tr("Owl Study Adventure", "পেঁচার সাথে পড়ার অভিযান"),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = tr("Focus Buddy • Daily Routine", "ফোকাস বাডি • দৈনিক রুটিন"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(50))
                                            .background(Color(0xFFE8E4FC))
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(goalRatio.coerceAtLeast(0.15f))
                                                .fillMaxHeight()
                                                .clip(RoundedCornerShape(50))
                                                .background(Color(0xFF7B6AF5))
                                        )
                                    }
                                    Text(
                                        "$goalPct%",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontFamily = JetBrainsMonoFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(Color(0xFF8B7CF6), Color(0xFF6B58EE)))),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = "Start", tint = Color.White, modifier = Modifier.size(26.dp))
                            }
                        }
                    }
                }
            }
        }

        // 5. Recommended For You — 2-Column 3D Space & Dino Illustrated Cards (Reference 1!)
        item {
            StaggeredReveal(index = 3) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            tr("Play & Explore", "খেলো ও শেখো"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            tr("See all", "সব দেখো"),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF7B6AF5),
                            modifier = Modifier.clickable { onNavigate(MainDestination.TOOLS) }
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        KidsAdventureCard(
                            imageRes = R.drawable.img_kids_adventure_space_1796806344850,
                            title = tr("Space Math", "স্পেস গণিত"),
                            category = tr("Math Game", "গণিত গেম"),
                            cardBg = softCardColor,
                            onClick = { onOpenTool("game_math_challenge") },
                            modifier = Modifier.weight(1f)
                        )
                        KidsAdventureCard(
                            imageRes = R.drawable.img_kids_adventure_dino_1796806344567,
                            title = tr("Dino World", "ডাইনো ওয়ার্ল্ড"),
                            category = tr("Picture Learn", "ছবি দেখে শেখা"),
                            cardBg = softCardColor,
                            onClick = { onOpenTool("game_picture_learning") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // 6. Your Progress & Colorful 3D Badges Strip (Reference 1 Screen 3!)
        item {
            StaggeredReveal(index = 4) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        tr("Your Progress & Badges", "তোমার অগ্রগতি ও ব্যাজ"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = softCardColor,
                        shadowElevation = softShadow,
                        border = BorderStroke(1.dp, if (tokens.isDark) Color(0x44C084FC) else Color(0xFFEBE8FA)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenTool("prod_achievements") }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            KidsProgressStat(tr("Goals\nDone", "লক্ষ্য\nসম্পন্ন"), "${analytics.todoCompleted}", "📘", Modifier.weight(1f))
                            KidsProgressStat(tr("Habits\nToday", "আজকের\nঅভ্যাস"), "${analytics.habitsCompletedToday}", "🔥", Modifier.weight(1f))
                            KidsProgressStat(tr("Stars\nEarned", "অর্জিত\nতারা"), "$totalStars", "🏅", Modifier.weight(1f))
                        }
                    }

                    val badges = listOf(
                        KidsBadgeItem(tr("First Steps", "প্রথম ধাপ"), "👣", Color(0xFF93C5FD), Color(0xFF6366F1)),
                        KidsBadgeItem(tr("Math Star", "গণিত স্টার"), "🔢", Color(0xFFFDE68A), Color(0xFFF59E0B)),
                        KidsBadgeItem(tr("Habit Hero", "অভ্যাস হিরো"), "🌱", Color(0xFF6EE7B7), Color(0xFF10B981)),
                        KidsBadgeItem(tr("Word Lover", "শব্দ প্রেমী"), "📚", Color(0xFFF9A8D4), Color(0xFFEC4899))
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        badges.forEach { badge ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onOpenTool("prod_achievements") }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(62.dp)
                                        .clip(CircleShape)
                                        .background(Brush.linearGradient(listOf(badge.bgStart, badge.bgEnd)))
                                        .border(2.5.dp, Color.White, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(badge.emoji, fontSize = 26.sp)
                                }
                                Text(
                                    text = badge.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
private fun KidsAdventureCard(
    imageRes: Int,
    title: String,
    category: String,
    cardBg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = cardBg,
        shadowElevation = 6.dp,
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = title,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(106.dp)
                    .clip(RoundedCornerShape(16.dp)),
                contentScale = ContentScale.Crop
            )
            Column(modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(category, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }
        }
    }
}

@Composable
private fun KidsProgressStat(label: String, value: String, emoji: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 15.sp)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(value, style = MaterialTheme.typography.headlineSmall, fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.ExtraBold)
            Text(emoji, fontSize = 20.sp)
        }
    }
}

/**
 * ZONE 2 — JUNIOR ZONE DASHBOARD (Class 6–8)
 * Matches Reference 2 (Modern Floating Lavender-White Dashboard) + PDF Page 1
 * (Mature Professional Indigo/Navy with Electric Purple & Cyan Accents — zero cartoon look!):
 * Floating KPI mini-cards with mini 3-bar charts, centerpiece Cosmic Indigo-Cyan AuroraStatisticCard,
 * horizontal floating Subject Progress cards with circular rings, and interactive tasks.
 */
@Composable
private fun JuniorZoneDashboard(
    profile: StudentProfileEntity,
    analytics: com.example.domain.ProductivityAnalytics,
    routines: List<RoutineEntity>,
    todos: List<TodoItemEntity>,
    academicRecords: List<AcademicRecordEntity>,
    onToggleTodo: (TodoItemEntity) -> Unit,
    onNavigate: (MainDestination) -> Unit,
    onOpenTool: (String) -> Unit,
    onOpenParentMode: () -> Unit
) {
    val todayFormatted = remember { SimpleDateFormat("EEEE, MMM d", Locale.US).format(Date()) }
    val pendingTodos = remember(todos) { todos.filter { !it.isCompleted }.take(4) }
    val subjectAverages = remember(academicRecords) {
        academicRecords.groupBy { it.subject }.mapValues { (_, list) ->
            val avg = list.map { if (it.totalMarks > 0) (it.marksObtained / it.totalMarks) * 100.0 else 0.0 }.average()
            avg.toInt()
        }
    }
    val todayHours = String.format(Locale.US, "%.1f", analytics.todayStudyMinutes / 60.0)
    val weeklyHours = String.format(Locale.US, "%.1f", analytics.weeklyStudyMinutes / 60.0)

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("dashboard_junior"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Clean Executive Junior Header
        item {
            StaggeredReveal(index = 0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {
                        ProfileAvatar(profile.name, profile.avatarUri, profile.avatarEmoji, size = 50.dp)
                        Column {
                            Text(todayFormatted, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(profile.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                            Text(
                                "${profile.className} • ${tr("Junior Zone", "জুনিয়র জোন")}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.clickable { onNavigate(MainDestination.PROFILE) }
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconButton(
                            onClick = { onOpenTool("study_timer") },
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Brush.linearGradient(listOf(Color(0xFF3730A3), Color(0xFF0891B2))))
                        ) {
                            Icon(Icons.Default.Timer, contentDescription = "Study Timer", tint = Color.White, modifier = Modifier.size(21.dp))
                        }
                        IconButton(
                            onClick = onOpenParentMode,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.surface)
                                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                                .testTag("home_parent_mode_button")
                        ) {
                            Icon(Icons.Default.AdminPanelSettings, contentDescription = "Parent Dashboard", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }

        // 2. Reference 2 Floating 2-Column Mini KPI Cards with Mini Translucent 3-Bar Charts
        item {
            StaggeredReveal(index = 1) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    FloatingKpiMiniCard(
                        label = tr("Minutes Spent", "আজকের পড়া"),
                        value = "${analytics.todayStudyMinutes}m",
                        pillText = "${tr("Goal", "লক্ষ্য")} ${profile.dailyStudyGoalMinutes}m",
                        pillColor = Color(0xFF4F46E5),
                        barColor = Color(0xFF4F46E5),
                        onClick = { onOpenTool("prod_stats") },
                        modifier = Modifier.weight(1f)
                    )
                    FloatingKpiMiniCard(
                        label = tr("Habits Done", "সম্পন্ন অভ্যাস"),
                        value = "${analytics.habitsCompletedToday}/${analytics.activeHabitsCount}",
                        pillText = "${analytics.todoCompleted} ${tr("tasks", "কাজ")}",
                        pillColor = Color(0xFF0891B2),
                        barColor = Color(0xFF06B6D4),
                        onClick = { onOpenTool("habit_tracker") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 3. Signature Reference 2 Centerpiece: Cosmic Indigo-Purple-Cyan Aurora Statistic Card
        item {
            StaggeredReveal(index = 2) {
                AuroraStatisticCard(
                    title = tr("Study Statistic", "পড়াশোনার পরিসংখ্যান"),
                    periodLabel = tr("Weekly ▾", "সাপ্তাহিক ▾"),
                    todayLabel = tr("Today", "আজ"),
                    mainValue = if (analytics.todayStudyMinutes >= 60) todayHours else "${analytics.todayStudyMinutes}",
                    mainUnit = if (analytics.todayStudyMinutes >= 60) "H" else "m",
                    bottomLeftDate = todayFormatted,
                    bottomLeftValue = "${analytics.weeklyStudyMinutes}m ${tr("this week", "এই সপ্তাহে")}",
                    tooltipTitle = tr("Weekly Total", "সাপ্তাহিক মোট"),
                    tooltipValue = "$weeklyHours ${tr("Hours", "ঘণ্টা")}",
                    series = analytics.last7DaysSeries,
                    auroraWarmAccent = Color(0xFF22D3EE),
                    auroraBaseStart = Color(0xFF101540),
                    auroraBaseEnd = Color(0xFF312E81),
                    onClick = { onOpenTool("prod_weekly_reports") }
                )
            }
        }

        // 4. Reference 2 Horizontal Progress Cards ("Subjects You're Studying")
        item {
            StaggeredReveal(index = 3) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = tr("Subjects You're Studying", "বিষয়ভিত্তিক অগ্রগতি"),
                        actionText = tr("View All", "সব দেখুন"),
                        onActionClick = { onOpenTool("result_subject_progress") }
                    )
                    val entries: List<Pair<String, Int>> = when {
                        subjectAverages.isNotEmpty() -> subjectAverages.entries.take(3).map { it.key to it.value }
                        analytics.subjectMinutes.isNotEmpty() -> analytics.subjectMinutes.entries.take(3).map { it.key to it.value }
                        else -> listOf(
                            tr("Mathematics", "গণিত") to 0,
                            tr("Science", "বিজ্ঞান") to 0
                        )
                    }
                    entries.forEachIndexed { idx, (subj, metric) ->
                        val isPct = subjectAverages.isNotEmpty()
                        val ringProg = if (isPct) (metric / 100f).coerceIn(0f, 1f) else (metric / 120f).coerceIn(0f, 1f)
                        val gradPair = when (idx % 3) {
                            0 -> Color(0xFF4338CA) to Color(0xFF06B6D4)
                            1 -> Color(0xFF7C3AED) to Color(0xFF3B82F6)
                            else -> Color(0xFF0891B2) to Color(0xFF8B5CF6)
                        }
                        ZoneCard(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { onOpenTool("result_subject_progress") },
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                ZoneIconBadge(
                                    icon = Icons.Default.MenuBook,
                                    gradientStart = gradPair.first,
                                    gradientEnd = gradPair.second,
                                    size = 50.dp,
                                    iconSize = 24.dp
                                )
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(subj, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Surface(
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                                        shape = RoundedCornerShape(50)
                                    ) {
                                        Text(
                                            text = if (isPct) "$metric% ${tr("Score", "স্কোর")}" else "${metric}m ${tr("Spent", "ব্যয়")}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                AnimatedProgressRing(
                                    progress = ringProg,
                                    size = 52.dp,
                                    strokeWidth = 5.5.dp,
                                    activeColor = gradPair.first,
                                    secondaryColor = gradPair.second
                                )
                            }
                        }
                    }
                }
            }
        }

        // 5. Daily Routine & Interactive Tasks Bento
        item {
            StaggeredReveal(index = 4) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ZoneCard(modifier = Modifier.weight(1f), onClick = { onNavigate(MainDestination.ROUTINE) }) {
                        ZoneIconBadge(Icons.Default.Schedule, Color(0xFF3730A3), Color(0xFF7C3AED), size = 40.dp, iconSize = 20.dp)
                        Spacer(Modifier.height(8.dp))
                        Text(tr("Daily Routine", "দৈনিক রুটিন"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(routines.firstOrNull()?.title ?: tr("Build routine", "রুটিন তৈরি"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    ZoneCard(modifier = Modifier.weight(1f), onClick = { onOpenTool("study_todo") }) {
                        ZoneIconBadge(Icons.Default.TaskAlt, Color(0xFF0891B2), Color(0xFF22D3EE), size = 40.dp, iconSize = 20.dp)
                        Spacer(Modifier.height(8.dp))
                        Text(tr("Tasks", "কাজের তালিকা"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("${pendingTodos.size} ${tr("open", "বাকি")} • ${analytics.todoCompleted} ${tr("done", "সম্পন্ন")}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        if (pendingTodos.isNotEmpty()) {
            item {
                StaggeredReveal(index = 5) {
                    ZoneCard(modifier = Modifier.fillMaxWidth()) {
                        SectionHeader(
                            title = tr("Upcoming Tasks", "আসন্ন কাজসমূহ"),
                            actionText = tr("Planner", "প্ল্যানার"),
                            onActionClick = { onOpenTool("study_daily_planner") }
                        )
                        pendingTodos.forEach { task ->
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                Checkbox(checked = task.isCompleted, onCheckedChange = { onToggleTodo(task.copy(isCompleted = it)) })
                                Text(
                                    text = task.title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
}

/**
 * Reference 2 Floating White Mini KPI Card with 3-bar translucent gradient mini chart.
 */
@Composable
fun FloatingKpiMiniCard(
    label: String,
    value: String,
    pillText: String,
    pillColor: Color,
    barColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ZoneCard(
        modifier = modifier,
        onClick = onClick,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(value, style = MaterialTheme.typography.titleLarge, fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.ExtraBold)
                Surface(
                    color = pillColor.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = pillText,
                        style = MaterialTheme.typography.labelSmall,
                        color = pillColor,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
            // Translucent 3-bar mini graphic (signature of Reference 2)
            Canvas(modifier = Modifier.width(34.dp).height(44.dp)) {
                val heights = listOf(0.42f, 0.70f, 1f)
                val barW = size.width / 4.2f
                heights.forEachIndexed { idx, frac ->
                    val x = idx * (barW + 3.5f)
                    val h = size.height * frac
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            listOf(barColor.copy(alpha = 0.25f + idx * 0.30f), barColor.copy(alpha = 0.08f))
                        ),
                        topLeft = Offset(x, size.height - h),
                        size = Size(barW, h),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                }
            }
        }
    }
}
