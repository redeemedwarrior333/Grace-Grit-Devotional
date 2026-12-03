package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.PrayerCategory
import com.example.model.PrayerEntry
import com.example.model.UiState
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Locale

private enum class JournalFilter(val label: String) {
    ALL("All"),
    ACTIVE("Active"),
    ANSWERED("Answered"),
    GRATITUDE("Gratitude")
}

@Composable
fun PrayerJournalScreen(
    prayersState: UiState<List<PrayerEntry>>,
    pendingDraft: JournalDraft?,
    onClearPendingDraft: () -> Unit,
    onAddPrayer: (title: String, content: String, category: PrayerCategory, scriptureRef: String?) -> Unit,
    onUpdatePrayer: (
        id: String,
        title: String,
        content: String,
        category: PrayerCategory,
        scriptureRef: String?,
        answered: Boolean,
        answeredNote: String?
    ) -> Unit,
    onToggleAnswered: (id: String, answered: Boolean, answeredNote: String?) -> Unit,
    onDeletePrayer: (id: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedFilter by remember { mutableStateOf(JournalFilter.ALL) }
    var showComposer by remember { mutableStateOf(false) }
    var editingPrayer by remember { mutableStateOf<PrayerEntry?>(null) }
    var answeringPrayer by remember { mutableStateOf<PrayerEntry?>(null) }
    var deletingPrayer by remember { mutableStateOf<PrayerEntry?>(null) }
    var draftTitle by remember { mutableStateOf("") }
    var draftScripture by remember { mutableStateOf("") }
    var draftCategory by remember { mutableStateOf(PrayerCategory.PETITION) }

    LaunchedEffect(pendingDraft) {
        if (pendingDraft != null) {
            editingPrayer = null
            draftTitle = pendingDraft.title
            draftScripture = pendingDraft.scriptureRef
            draftCategory = pendingDraft.category
            showComposer = true
            onClearPendingDraft()
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(145.dp)
                        .clip(RoundedCornerShape(24.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_prayer_sanctuary),
                        contentDescription = "Candlelit prayer journal sanctuary",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.onBackground.copy(alpha = 0.1f),
                                        MaterialTheme.colorScheme.onBackground.copy(alpha = 0.72f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(18.dp)
                    ) {
                        Text(
                            text = "PRIVATE • OFFLINE SYNCED",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
                        )
                        Text(
                            text = "Prayer Journal",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.surface
                        )
                    }
                }
            }

            when (prayersState) {
                is UiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                }
                is UiState.Error -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.error.copy(alpha = 0.12f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = prayersState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(18.dp)
                            )
                        }
                    }
                }
                is UiState.Success -> {
                    val allPrayers = prayersState.data
                    val activeCount = allPrayers.count { !it.answered }
                    val answeredCount = allPrayers.count { it.answered }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            JournalStatCard(
                                label = "Active Prayers",
                                count = activeCount,
                                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.weight(1f)
                            )
                            JournalStatCard(
                                label = "Answered Praises",
                                count = answeredCount,
                                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(JournalFilter.entries) { filter ->
                                FilterChip(
                                    selected = selectedFilter == filter,
                                    onClick = { selectedFilter = filter },
                                    label = { Text(filter.label) }
                                )
                            }
                        }
                    }

                    val filtered = allPrayers.filter { entry ->
                        when (selectedFilter) {
                            JournalFilter.ALL -> true
                            JournalFilter.ACTIVE -> !entry.answered
                            JournalFilter.ANSWERED -> entry.answered
                            JournalFilter.GRATITUDE -> entry.categoryEnum == PrayerCategory.GRATITUDE
                        }
                    }

                    if (filtered.isEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(24.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(28.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.FavoriteBorder,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(36.dp)
                                    )
                                    Text(
                                        text = "Begin your prayer sanctuary",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = "Pour out your prayers, gratitude, and testimonies. Entries save offline and sync across your devices.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Button(
                                        onClick = {
                                            editingPrayer = null
                                            draftTitle = ""
                                            draftScripture = ""
                                            draftCategory = PrayerCategory.PETITION
                                            showComposer = true
                                        },
                                        shape = RoundedCornerShape(14.dp)
                                    ) {
                                        Text("Write First Prayer")
                                    }
                                }
                            }
                        }
                    } else {
                        items(filtered, key = { it.id }) { prayer ->
                            PrayerEntryCard(
                                prayer = prayer,
                                onEdit = {
                                    editingPrayer = prayer
                                    showComposer = true
                                },
                                onToggleAnswered = {
                                    if (prayer.answered) {
                                        onToggleAnswered(prayer.id, false, prayer.answeredNote)
                                    } else {
                                        answeringPrayer = prayer
                                    }
                                },
                                onDelete = { deletingPrayer = prayer }
                            )
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = {
                editingPrayer = null
                draftTitle = ""
                draftScripture = ""
                draftCategory = PrayerCategory.PETITION
                showComposer = true
            },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .testTag("add_prayer_fab")
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = "Add new prayer entry"
            )
        }
    }

    if (showComposer) {
        PrayerComposerSheet(
            existing = editingPrayer,
            initialTitle = draftTitle,
            initialScripture = draftScripture,
            initialCategory = draftCategory,
            onSave = { title, content, category, scripture ->
                val existing = editingPrayer
                if (existing == null) {
                    onAddPrayer(title, content, category, scripture)
                } else {
                    onUpdatePrayer(
                        existing.id,
                        title,
                        content,
                        category,
                        scripture,
                        existing.answered,
                        existing.answeredNote
                    )
                }
                showComposer = false
                editingPrayer = null
            },
            onDismiss = {
                showComposer = false
                editingPrayer = null
            }
        )
    }

    answeringPrayer?.let { target ->
        AnsweredPrayerDialog(
            prayerTitle = target.title,
            initialNote = target.answeredNote.orEmpty(),
            onConfirm = { note ->
                onToggleAnswered(target.id, true, note)
                answeringPrayer = null
            },
            onDismiss = { answeringPrayer = null }
        )
    }

    deletingPrayer?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingPrayer = null },
            title = { Text("Remove Prayer Entry?") },
            text = { Text("Are you sure you want to remove \"${target.title}\" from your journal?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeletePrayer(target.id)
                        deletingPrayer = null
                    }
                ) {
                    Text("Remove", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingPrayer = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun JournalStatCard(
    label: String,
    count: Int,
    containerColor: androidx.compose.ui.graphics.Color,
    contentColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.headlineMedium,
                color = contentColor
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = contentColor.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
private fun PrayerEntryCard(
    prayer: PrayerEntry,
    onEdit: () -> Unit,
    onToggleAnswered: () -> Unit,
    onDelete: () -> Unit
) {
    val dateLabel = remember(prayer.updatedAt, prayer.createdAt) {
        val ts = prayer.updatedAt ?: prayer.createdAt ?: Timestamp.now()
        SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(ts.toDate())
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        border = BorderStroke(
            width = 1.dp,
            color = if (prayer.answered) {
                MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f)
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("prayer_card_${prayer.id}")
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = prayer.categoryEnum.displayName,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    if (prayer.answered) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Answered",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }
                }
                Text(
                    text = dateLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = prayer.title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = prayer.content,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (!prayer.scriptureRef.isNullOrBlank()) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = prayer.scriptureRef,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            if (prayer.answered && !prayer.answeredNote.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "PRAISE NOTE",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = prayer.answeredNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onToggleAnswered,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("mark_answered_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(if (prayer.answered) "Answered ✓" else "Mark Answered")
                }
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Edit prayer"
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete prayer",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PrayerComposerSheet(
    existing: PrayerEntry?,
    initialTitle: String,
    initialScripture: String,
    initialCategory: PrayerCategory,
    onSave: (title: String, content: String, category: PrayerCategory, scriptureRef: String?) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember(existing, initialTitle) {
        mutableStateOf(existing?.title ?: initialTitle)
    }
    var content by remember(existing) {
        mutableStateOf(existing?.content ?: "")
    }
    var scripture by remember(existing, initialScripture) {
        mutableStateOf(existing?.scriptureRef ?: initialScripture)
    }
    var category by remember(existing, initialCategory) {
        mutableStateOf(existing?.categoryEnum ?: initialCategory)
    }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = if (existing == null) "New Prayer Entry" else "Edit Prayer",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(PrayerCategory.entries) { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat.displayName) }
                    )
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { if (it.length <= 120) title = it },
                label = { Text("Prayer Title") },
                placeholder = { Text("e.g., Peace for this new season") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("prayer_title_input")
            )

            OutlinedTextField(
                value = content,
                onValueChange = { if (it.length <= 3000) content = it },
                label = { Text("Your Prayer") },
                placeholder = { Text("Write honestly from your heart...") },
                minLines = 4,
                maxLines = 8,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("prayer_content_input")
            )

            OutlinedTextField(
                value = scripture,
                onValueChange = { if (it.length <= 100) scripture = it },
                label = { Text("Linked Scripture (optional)") },
                placeholder = { Text("e.g., Psalm 46:10") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            if (errorMsg != null) {
                Text(
                    text = errorMsg.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Button(
                onClick = {
                    val cleanTitle = title.trim()
                    val cleanContent = content.trim()
                    when {
                        cleanTitle.isEmpty() -> errorMsg = "Please enter a title."
                        cleanContent.isEmpty() -> errorMsg = "Please write your prayer."
                        else -> onSave(
                            cleanTitle,
                            cleanContent,
                            category,
                            scripture.trim().takeIf { it.isNotEmpty() }
                        )
                    }
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_prayer_button")
            ) {
                Text(
                    text = if (existing == null) "Save to Journal" else "Save Changes",
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun AnsweredPrayerDialog(
    prayerTitle: String,
    initialNote: String,
    onConfirm: (String?) -> Unit,
    onDismiss: () -> Unit
) {
    var note by remember { mutableStateOf(initialNote) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Celebrate Answered Prayer") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Record how God answered \"$prayerTitle\" (optional):",
                    style = MaterialTheme.typography.bodyMedium
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { if (it.length <= 1000) note = it },
                    placeholder = { Text("Write a praise note to remember...") },
                    minLines = 3,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(note.trim().takeIf { it.isNotEmpty() }) }
            ) {
                Text("Mark Answered")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
