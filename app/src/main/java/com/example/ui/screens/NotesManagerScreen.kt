package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.core.tr
import com.example.data.local.NoteEntity
import com.example.ui.components.EmptyStateBanner
import com.example.ui.components.ToolTopBar
import com.example.ui.components.ZoneCard
import kotlinx.coroutines.delay

/**
 * PART 14 — OFFLINE-FIRST NOTES MANAGER
 * Supports Create/Edit/Delete, Autosave, Search, Categories, Folders, Pin, Favorite, and Photo Picker images.
 */
@Composable
fun NotesManagerScreen(
    profileId: Long,
    notes: List<NoteEntity>,
    onUpsertNote: (NoteEntity) -> Unit,
    onDeleteNote: (Long) -> Unit
) {
    val publicNotes = remember(notes) { notes.filter { !it.isPrivateDiary } }
    var search by remember { mutableStateOf("") }
    var selectedFolder by remember { mutableStateOf("ALL") }
    var editingNote by remember { mutableStateOf<NoteEntity?>(null) }

    val folders = remember(publicNotes) {
        listOf("ALL", "Favorites") + publicNotes.map { it.folder }.distinct().sorted()
    }
    val filtered = remember(publicNotes, search, selectedFolder) {
        publicNotes.filter { n ->
            val folderOk = when (selectedFolder) {
                "ALL" -> true
                "Favorites" -> n.isFavorite
                else -> n.folder == selectedFolder
            }
            folderOk && (search.isBlank() || n.title.contains(search, true) || n.content.contains(search, true) || n.category.contains(search, true))
        }
    }

    if (editingNote != null) {
        NoteEditorScreen(
            initial = editingNote!!,
            onAutosave = { onUpsertNote(it) },
            onBack = { editingNote = null }
        )
        return
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().testTag("notes_list"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(tr("Notes Manager", "নোটস ম্যানেজার"), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        Text("${publicNotes.size} ${tr("offline notes", "টি অফলাইন নোট")}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    FilledTonalButton(
                        onClick = {
                            editingNote = NoteEntity(profileId = profileId, title = "", content = "", category = "General", folder = "My Notes")
                        },
                        modifier = Modifier.testTag("add_note_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text(tr("New Note", "নতুন নোট"))
                    }
                }
            }
            item {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text(tr("Search notes by title, topic or text...", "নোট খুঁজুন...")) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(folders) { f ->
                        FilterChip(selected = selectedFolder == f, onClick = { selectedFolder = f }, label = { Text(f) })
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyStateBanner(
                        icon = Icons.Default.Description,
                        title = tr("No notes found", "কোনো নোট পাওয়া যায়নি"),
                        subtitle = tr("Tap 'New Note' to create organized study notes with autosave.", "নতুন নোট তৈরি করতে 'নতুন নোট' ট্যাপ করুন।")
                    )
                }
            } else {
                items(filtered, key = { it.id }) { note ->
                    ZoneCard(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { editingNote = note }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    if (note.isPinned) Icon(Icons.Default.PushPin, contentDescription = "Pinned", modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                                    Text(note.title.ifBlank { "Untitled Note" }, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Text("${note.folder} • ${note.category}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                Spacer(Modifier.height(4.dp))
                                Text(note.content, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = { onUpsertNote(note.copy(isPinned = !note.isPinned)) }) {
                                Icon(Icons.Default.PushPin, contentDescription = "Pin note", tint = if (note.isPinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = { onUpsertNote(note.copy(isFavorite = !note.isFavorite)) }) {
                                Icon(if (note.isFavorite) Icons.Default.Star else Icons.Outlined.StarBorder, contentDescription = "Favorite note")
                            }
                            IconButton(onClick = { onDeleteNote(note.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete note")
                            }
                        }
                        if (!note.imageUri.isNullOrBlank()) {
                            Spacer(Modifier.height(8.dp))
                            AsyncImage(
                                model = Uri.parse(note.imageUri),
                                contentDescription = "Note attachment",
                                modifier = Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(12.dp)),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun NoteEditorScreen(
    initial: NoteEntity,
    onAutosave: (NoteEntity) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var title by remember(initial.id) { mutableStateOf(initial.title) }
    var content by remember(initial.id) { mutableStateOf(initial.content) }
    var category by remember(initial.id) { mutableStateOf(initial.category) }
    var folder by remember(initial.id) { mutableStateOf(initial.folder) }
    var imageUri by remember(initial.id) { mutableStateOf(initial.imageUri) }
    var savedBadge by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) imageUri = uri.toString()
    }

    // Automatic debounced autosave (Part 14)
    LaunchedEffect(title, content, category, folder, imageUri) {
        if (initial.id > 0 && (title.isNotBlank() || content.isNotBlank())) {
            delay(800L)
            onAutosave(initial.copy(title = title.trim(), content = content, category = category.trim(), folder = folder.trim(), imageUri = imageUri, updatedAt = System.currentTimeMillis()))
            savedBadge = true
        }
    }

    Column(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
        ToolTopBar(
            title = if (initial.id == 0L) tr("New Note", "নতুন নোট") else tr("Edit Note", "নোট সম্পাদনা"),
            subtitle = if (savedBadge) tr("Autosaved offline", "অফলাইনে অটো-সেভ হয়েছে") else tr("Offline Notes", "অফলাইন নোটস"),
            onBack = {
                if (title.isNotBlank() || content.isNotBlank()) {
                    onAutosave(initial.copy(title = title.ifBlank { "Untitled Note" }.trim(), content = content, category = category.ifBlank { "General" }.trim(), folder = folder.ifBlank { "My Notes" }.trim(), imageUri = imageUri, updatedAt = System.currentTimeMillis()))
                }
                onBack()
            },
            actions = {
                IconButton(onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) {
                    Icon(Icons.Default.AddPhotoAlternate, contentDescription = "Attach photo")
                }
                TextButton(onClick = {
                    if (title.isNotBlank() || content.isNotBlank()) {
                        onAutosave(initial.copy(title = title.ifBlank { "Untitled Note" }.trim(), content = content, category = category.ifBlank { "General" }.trim(), folder = folder.ifBlank { "My Notes" }.trim(), imageUri = imageUri, updatedAt = System.currentTimeMillis()))
                    }
                    onBack()
                }) { Text(tr("Done", "সম্পন্ন"), fontWeight = FontWeight.Bold) }
            }
        )
        Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text(tr("Title", "শিরোনাম")) }, modifier = Modifier.fillMaxWidth().testTag("note_title_input"))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = folder, onValueChange = { folder = it }, label = { Text(tr("Folder", "ফোল্ডার")) }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text(tr("Category", "ক্যাটাগরি")) }, modifier = Modifier.weight(1f))
            }
            if (!imageUri.isNullOrBlank()) {
                AsyncImage(
                    model = Uri.parse(imageUri),
                    contentDescription = "Attached note image",
                    modifier = Modifier.fillMaxWidth().height(140.dp).clip(RoundedCornerShape(14.dp)),
                    contentScale = ContentScale.Crop
                )
            }
            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                label = { Text(tr("Write your notes...", "আপনার নোট লিখুন...")) },
                modifier = Modifier.fillMaxWidth().weight(1f).testTag("note_content_input")
            )
        }
    }
}
