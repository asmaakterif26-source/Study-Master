package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.FeatureCategory
import com.example.core.FeatureRegistry
import com.example.core.StudyMasterFeature
import com.example.core.tr
import com.example.ui.components.SectionHeader
import com.example.ui.components.ZoneCard
import com.example.ui.components.ZoneIconBadge
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalZoneTokens

@Composable
fun ToolsHubScreen(
    favoriteIds: Set<String>,
    onToggleFavorite: (String) -> Unit,
    onOpenTool: (String) -> Unit
) {
    val tokens = LocalZoneTokens.current
    var search by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<FeatureCategory?>(null) }

    val allFeatures = remember { FeatureRegistry.allFeatures() }
    val filteredFeatures = remember(search, selectedCategory, allFeatures) {
        allFeatures.filter { feat ->
            (selectedCategory == null || feat.category == selectedCategory) &&
                (search.isBlank() ||
                    feat.nameEn.contains(search, ignoreCase = true) ||
                    feat.nameBn.contains(search, ignoreCase = true) ||
                    feat.descriptionEn.contains(search, ignoreCase = true))
        }
    }
    val favoriteFeatures = remember(favoriteIds, allFeatures) {
        allFeatures.filter { it.id in favoriteIds }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("tools_hub_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Zone-Themed Gradient Hero Header + Search
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(tokens.cardCornerRadius))
                    .background(Brush.linearGradient(listOf(tokens.heroGradientStart, tokens.heroGradientEnd)))
                    .border(1.2.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(tokens.cardCornerRadius))
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tr("All Student Tools", "সকল শিক্ষার্থী টুলস"),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Text(
                                text = tr("Individual dedicated screens • 100% offline", "প্রতিটি টুলের নিজস্ব স্ক্রিন • সম্পূর্ণ অফলাইন"),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                        Surface(
                            color = Color.White.copy(alpha = 0.20f),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                text = "${allFeatures.size}",
                                style = MaterialTheme.typography.titleMedium,
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }

                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        placeholder = { Text(tr("Search calculators, timers, games...", "ক্যালকুলেটর, টাইমার, গেম খুঁজুন...")) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        trailingIcon = if (search.isNotBlank()) {
                            {
                                IconButton(onClick = { search = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear search")
                                }
                            }
                        } else null,
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                            focusedBorderColor = tokens.accentGlow,
                            unfocusedBorderColor = Color.Transparent
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("tools_search_input")
                    )
                }
            }
        }

        // Category Filter Chips with Counts
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text("${tr("All", "সব")} (${allFeatures.size})") }
                    )
                }
                items(FeatureCategory.entries) { cat ->
                    val count = allFeatures.count { it.category == cat }
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                        label = { Text("${tr(cat.titleEn, cat.titleBn)} ($count)") }
                    )
                }
            }
        }

        // Pinned Favorites Quick Shelf
        if (favoriteFeatures.isNotEmpty() && search.isBlank() && selectedCategory == null) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionHeader(title = tr("Pinned Favorites", "প্রিয় টুলস"))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(favoriteFeatures, key = { "fav_${it.id}" }) { feat ->
                            val (gStart, gEnd) = categoryGradient(feat.category)
                            ZoneCard(
                                onClick = { onOpenTool(feat.id) },
                                modifier = Modifier.width(152.dp),
                                contentPadding = PaddingValues(12.dp)
                            ) {
                                ZoneIconBadge(
                                    icon = iconForFeature(feat),
                                    gradientStart = gStart,
                                    gradientEnd = gEnd,
                                    size = 38.dp,
                                    iconSize = 20.dp
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = tr(feat.nameEn, feat.nameBn),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // Categorized Tools Grid
        val grouped = filteredFeatures.groupBy { it.category }
        grouped.forEach { (category, itemsList) ->
            item(key = "header_${category.name}") {
                val (gStart, gEnd) = categoryGradient(category)
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .width(5.dp)
                                .height(20.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(Brush.verticalGradient(listOf(gStart, gEnd)))
                        )
                        Text(
                            text = tr(category.titleEn, category.titleBn),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Surface(
                        color = gStart.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "${itemsList.size}",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            color = gStart,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                        )
                    }
                }
            }
            items(itemsList.chunked(2), key = { row -> row.joinToString("_") { it.id } }) { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEach { feat ->
                        ToolTileCard(
                            feature = feat,
                            isFavorite = feat.id in favoriteIds,
                            onToggleFavorite = { onToggleFavorite(feat.id) },
                            onClick = { onOpenTool(feat.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
private fun ToolTileCard(
    feature: StudyMasterFeature,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (gStart, gEnd) = categoryGradient(feature.category)
    ZoneCard(
        modifier = modifier.testTag("tool_card_${feature.id}"),
        onClick = onClick,
        borderColor = gStart.copy(alpha = 0.34f),
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            ZoneIconBadge(
                icon = iconForFeature(feature),
                gradientStart = gStart,
                gradientEnd = gEnd,
                size = 44.dp,
                iconSize = 22.dp
            )
            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier.size(34.dp)
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Default.Star else Icons.Outlined.StarBorder,
                    contentDescription = "Favorite tool",
                    tint = if (isFavorite) Color(0xFFF59E0B) else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = tr(feature.nameEn, feature.nameBn),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text = tr(feature.descriptionEn, feature.descriptionBn),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private fun categoryGradient(category: FeatureCategory): Pair<Color, Color> = when (category) {
    FeatureCategory.MATH -> Color(0xFF4F46E5) to Color(0xFF06B6D4)
    FeatureCategory.STUDY -> Color(0xFF7C3AED) to Color(0xFFEC4899)
    FeatureCategory.RESULTS -> Color(0xFFD97706) to Color(0xFFF59E0B)
    FeatureCategory.PRODUCTIVITY -> Color(0xFF0891B2) to Color(0xFF3B82F6)
    FeatureCategory.HABITS -> Color(0xFF059669) to Color(0xFF14B8A6)
    FeatureCategory.WORKSPACE -> Color(0xFF9333EA) to Color(0xFF6366F1)
    FeatureCategory.GAMES -> Color(0xFFDB2777) to Color(0xFFF97316)
}

/**
 * Distinct, meaningful icon for every individual tool across all 55 registered tools.
 */
private fun iconForFeature(feature: StudyMasterFeature): ImageVector = when (feature.id) {
    // Math (7)
    "math_basic_calc" -> Icons.Default.Calculate
    "math_scientific_calc" -> Icons.Default.Functions
    "math_percentage" -> Icons.Default.Percent
    "math_fraction" -> Icons.Default.PieChart
    "math_geometry" -> Icons.Default.Category
    "math_unit_converter" -> Icons.Default.SwapHoriz
    "math_multiplication" -> Icons.Default.GridOn

    // Study Management (9)
    "study_routine_maker" -> Icons.Default.EventRepeat
    "study_daily_planner" -> Icons.Default.Today
    "study_weekly_planner" -> Icons.Default.DateRange
    "study_timer" -> Icons.Default.Timer
    "study_revision" -> Icons.Default.HistoryEdu
    "study_notes_shortcut" -> Icons.Default.EditNote
    "study_todo" -> Icons.Default.TaskAlt
    "study_diary" -> Icons.Default.Book
    "study_reminders" -> Icons.Default.NotificationsActive

    // Results & Attendance (8)
    "result_gpa" -> Icons.Default.School
    "result_marks" -> Icons.Default.Grading
    "result_percentage" -> Icons.Default.DataUsage
    "result_attendance" -> Icons.Default.HowToReg
    "result_exam_countdown" -> Icons.Default.HourglassTop
    "result_exam_routine" -> Icons.Default.EventNote
    "result_history" -> Icons.Default.History
    "result_subject_progress" -> Icons.Default.TrendingUp

    // Productivity & Reports (9)
    "prod_daily_goals" -> Icons.Default.Flag
    "prod_weekly_goals" -> Icons.Default.TrackChanges
    "prod_monthly_goals" -> Icons.Default.WorkspacePremium
    "prod_bookmarks" -> Icons.Default.Bookmarks
    "prod_calendar_shortcut" -> Icons.Default.CalendarMonth
    "prod_achievements" -> Icons.Default.EmojiEvents
    "prod_weekly_reports" -> Icons.Default.Assessment
    "prod_monthly_reports" -> Icons.Default.BarChart
    "prod_stats" -> Icons.Default.AutoGraph

    // Smart Habits & Routines (13)
    "habit_tracker" -> Icons.Default.CheckCircle
    "habit_routine_timer" -> Icons.Default.PlayCircle
    "habit_calendar" -> Icons.Default.CalendarToday
    "habit_streaks" -> Icons.Default.LocalFireDepartment
    "habit_progress_charts" -> Icons.Default.ShowChart
    "habit_custom_creator" -> Icons.Default.AddCircle
    "habit_daily_goals" -> Icons.Default.WbSunny
    "habit_weekly_goals" -> Icons.Default.ViewWeek
    "habit_monthly_reports" -> Icons.Default.Insights
    "habit_routine_templates" -> Icons.Default.Style
    "habit_time_blocking" -> Icons.Default.ViewTimeline
    "habit_journey" -> Icons.Default.Route
    "habit_companion" -> Icons.Default.Favorite

    // Workspace (1)
    "workspace_hub" -> Icons.Default.DashboardCustomize

    // Educational Games (8)
    "game_math_challenge" -> Icons.Default.Casino
    "game_memory" -> Icons.Default.Style
    "game_word_puzzle" -> Icons.Default.Extension
    "game_spelling" -> Icons.Default.Spellcheck
    "game_picture_learning" -> Icons.Default.PhotoLibrary
    "game_number" -> Icons.Default.Pin
    "game_logic" -> Icons.Default.Lightbulb
    "game_brain_training" -> Icons.Default.Psychology

    else -> Icons.Default.Apps
}
