package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.tr
import com.example.data.local.WorkspacePageEntity
import com.example.ui.components.EmptyStateBanner
import com.example.ui.components.ToolTopBar
import com.example.ui.components.ZoneCard

/**
 * PART 10 — SMART WORKSPACE
 * Original Study Master workspace supporting Pages, Task Boards, Tables, Bookmarks,
 * Personal Templates, Favorites, Categories, and Offline Room Storage.
 */
@Composable
fun SmartWorkspaceScreen(
    profileId: Long,
    pages: List<WorkspacePageEntity>,
    onUpsertPage: (WorkspacePageEntity) -> Unit,
    onDeletePage: (Long) -> Unit,
    onBack: () -> Unit,
    onNotify: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    var search by remember { mutableStateOf("") }
    var filterType by remember { mutableStateOf("ALL") }
    var editingPage by remember { mutableStateOf<WorkspacePageEntity?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }

    val filtered = remember(pages, search, filterType) {
        pages.filter { p ->
            (filterType == "ALL" || (filterType == "FAV" && p.isFavorite) || p.pageType == filterType) &&
                (search.isBlank() || p.title.contains(search, true) || p.content.contains(search, true) || p.category.contains(search, true))
        }
    }

    Column(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
        if (editingPage != null) {
            WorkspacePageEditor(
                page = editingPage!!,
                onSave = { updated ->
                    onUpsertPage(updated.copy(updatedAt = System.currentTimeMillis()))
                    editingPage = null
                    onNotify("Workspace page saved!")
                },
                onBack = { editingPage = null }
            )
            return@Column
        }

        ToolTopBar(
            title = tr("Smart Workspace", "স্মার্ট ওয়ার্কস্পেস"),
            subtitle = tr("Offline local storage • Pages, Boards & Tables", "অফলাইন লোকাল স্টোরেজ • পেইজ, বোর্ড ও টেবিল"),
            onBack = onBack,
            actions = {
                IconButton(onClick = { showCreateDialog = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Create workspace page")
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    label = { Text(tr("Search workspace pages, boards, tables...", "ওয়ার্কস্পেস খুঁজুন...")) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf("ALL", "FAV", "NOTE", "BOARD", "TABLE", "BOOKMARK")) { t ->
                        FilterChip(selected = filterType == t, onClick = { filterType = t }, label = { Text(t) })
                    }
                }
            }

            // Quick Personal Templates
            item {
                ZoneCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                    Text(tr("One-Tap Templates", "দ্রুত টেমপ্লেট"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            AssistChip(
                                onClick = {
                                    onUpsertPage(
                                        WorkspacePageEntity(
                                            profileId = profileId,
                                            title = "Study Sprint Board",
                                            pageType = "BOARD",
                                            category = "Planning",
                                            content = "[TO DO] Read Chapter 3\n[DOING] Practice Math Problems\n[DONE] Organize Desk"
                                        )
                                    )
                                    onNotify("Created Study Sprint Board!")
                                },
                                label = { Text("+ Task Board") }
                            )
                        }
                        item {
                            AssistChip(
                                onClick = {
                                    onUpsertPage(
                                        WorkspacePageEntity(
                                            profileId = profileId,
                                            title = "Subject Syllabus Table",
                                            pageType = "TABLE",
                                            category = "Academics",
                                            content = "Subject | Chapter | Status\nMath | Algebra | In Progress\nScience | Physics | Planned"
                                        )
                                    )
                                    onNotify("Created Syllabus Table!")
                                },
                                label = { Text("+ Syllabus Table") }
                            )
                        }
                        item {
                            AssistChip(
                                onClick = {
                                    onUpsertPage(
                                        WorkspacePageEntity(
                                            profileId = profileId,
                                            title = "Study Bookmarks",
                                            pageType = "BOOKMARK",
                                            category = "Resources",
                                            content = "Khan Academy | Free math & science practice\nNCERT / NCTB Textbooks | Official school syllabus"
                                        )
                                    )
                                    onNotify("Created Bookmarks page!")
                                },
                                label = { Text("+ Bookmarks") }
                            )
                        }
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyStateBanner(
                        icon = Icons.Default.DashboardCustomize,
                        title = tr("Your Smart Workspace is ready", "আপনার স্মার্ট ওয়ার্কস্পেস প্রস্তুত"),
                        subtitle = tr("Create a custom page, task board, table, or pick a template above.", "উপর থেকে টেমপ্লেট নিন বা নতুন পেইজ তৈরি করুন।")
                    )
                }
            } else {
                items(filtered, key = { it.id }) { page ->
                    ZoneCard(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { editingPage = page }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${page.pageType} • ${page.category}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                Text(page.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    page.content.lines().take(2).joinToString(" • ").ifBlank { "Empty page — tap to edit" },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { onUpsertPage(page.copy(isFavorite = !page.isFavorite)) }) {
                                Icon(if (page.isFavorite) Icons.Default.Star else Icons.Outlined.StarBorder, contentDescription = "Favorite page")
                            }
                            IconButton(onClick = { onDeletePage(page.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete page")
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = tr("Storage Mode: Offline-First Local Database (Room SQLite). To move data between devices, use Backup & Restore in Settings.", "স্টোরেজ মোড: অফলাইন লোকাল ডেটাবেস (Room SQLite)। অন্য ডিভাইসে নিতে সেটিংস থেকে ব্যাকআপ ও রিস্টোর ব্যবহার করুন।"),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    if (showCreateDialog) {
        var title by remember { mutableStateOf("") }
        var pageType by remember { mutableStateOf("NOTE") }
        var category by remember { mutableStateOf("Study Hub") }
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text(tr("New Workspace Page", "নতুন ওয়ার্কস্পেস পেইজ")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") })
                    OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") })
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("NOTE", "BOARD", "TABLE", "BOOKMARK").forEach { t ->
                            FilterChip(selected = pageType == t, onClick = { pageType = t }, label = { Text(t) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank()) {
                        val draft = WorkspacePageEntity(
                            profileId = profileId,
                            title = title.trim(),
                            pageType = pageType,
                            category = category.ifBlank { "Study Hub" }.trim()
                        )
                        onUpsertPage(draft)
                        showCreateDialog = false
                    }
                }) { Text(tr("Create", "তৈরি করুন")) }
            },
            dismissButton = { TextButton(onClick = { showCreateDialog = false }) { Text(tr("Cancel", "বাতিল")) } }
        )
    }
}

@Composable
private fun WorkspacePageEditor(
    page: WorkspacePageEntity,
    onSave: (WorkspacePageEntity) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var title by remember(page.id) { mutableStateOf(page.title) }
    var category by remember(page.id) { mutableStateOf(page.category) }
    var content by remember(page.id) { mutableStateOf(page.content) }

    ToolTopBar(
        title = title.ifBlank { "Edit Page" },
        subtitle = page.pageType,
        onBack = onBack,
        actions = {
            TextButton(onClick = { onSave(page.copy(title = title.trim(), category = category.trim(), content = content)) }) {
                Text(tr("Save", "সংরক্ষণ"), fontWeight = FontWeight.Bold)
            }
        }
    )

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Page Title") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, modifier = Modifier.fillMaxWidth())
        val hint = when (page.pageType) {
            "BOARD" -> "Use [TO DO], [DOING], [DONE] prefixes per line"
            "TABLE" -> "Use 'Col 1 | Col 2 | Col 3' per line"
            "BOOKMARK" -> "Use 'Title | Description or URL' per line"
            else -> "Write structured notes, outlines, or checklists..."
        }
        OutlinedTextField(
            value = content,
            onValueChange = { content = it },
            label = { Text(hint) },
            modifier = Modifier.fillMaxWidth().weight(1f)
        )
        // Live visual preview for TABLE & BOARD
        if (page.pageType == "TABLE" && content.isNotBlank()) {
            ZoneCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(10.dp)) {
                Text("Table Preview", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                content.lines().take(5).forEach { row ->
                    val cols = row.split("|")
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                        cols.forEach { c ->
                            Text(c.trim(), style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}
