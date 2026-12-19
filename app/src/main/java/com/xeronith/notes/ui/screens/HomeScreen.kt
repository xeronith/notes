package com.xeronith.notes.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.itemsIndexed
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.automirrored.rounded.Notes
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Sell
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.xeronith.notes.data.NoteWithTags
import com.xeronith.notes.ui.HomeFilter
import com.xeronith.notes.ui.NotesViewModel
import com.xeronith.notes.ui.applyHomeFilter
import com.xeronith.notes.ui.components.AuroraBackground
import com.xeronith.notes.ui.components.ConfirmDeleteDialog
import com.xeronith.notes.ui.components.EmptyIllustration
import com.xeronith.notes.ui.components.GlassIconButton
import com.xeronith.notes.ui.components.NoteActionsSheet
import com.xeronith.notes.ui.components.NoteCard
import com.xeronith.notes.ui.components.TagChip
import com.xeronith.notes.ui.components.TagsSheet
import com.xeronith.notes.ui.theme.LocalNotesColors
import com.xeronith.notes.ui.theme.NotesType
import com.xeronith.notes.ui.util.headerDate
import com.xeronith.notes.ui.util.shareNote
import kotlinx.coroutines.delay

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(viewModel: NotesViewModel) {
    val colors = LocalNotesColors.current
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current

    val notes by viewModel.notes.collectAsStateWithLifecycle()
    val tags by viewModel.tags.collectAsStateWithLifecycle()
    val filter by viewModel.filter.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()
    val selectedTagId by viewModel.selectedTagId.collectAsStateWithLifecycle()
    val toast by viewModel.toast.collectAsStateWithLifecycle()

    val visible = remember(notes, filter, query, selectedTagId) {
        notes.applyHomeFilter(filter, query, selectedTagId)
    }
    val tagCounts = remember(notes) {
        notes.filter { !it.note.trashed }
            .flatMap { it.tags }
            .groupingBy { it.id }
            .eachCount()
    }

    val searchActive = query.isNotBlank()
    val pinnedVisible = visible.filter { it.note.pinned }
    val showPinnedSection = filter == HomeFilter.All && !searchActive && pinnedVisible.isNotEmpty()
    val pinnedItems = if (showPinnedSection) pinnedVisible else emptyList()
    val restItems = if (showPinnedSection) visible.filter { !it.note.pinned } else visible
    val restTitle = when {
        searchActive -> "Results"
        filter == HomeFilter.All -> if (showPinnedSection) "Recent" else "All notes"
        filter == HomeFilter.Pinned -> "Pinned"
        filter == HomeFilter.Favorites -> "Favorites"
        filter == HomeFilter.Archived -> "Archived"
        filter == HomeFilter.Trash -> "In trash"
        else -> "Notes"
    }
    val restIcon = when (filter) {
        HomeFilter.All -> if (searchActive) Icons.Rounded.Search else Icons.AutoMirrored.Rounded.Notes
        HomeFilter.Pinned -> Icons.Rounded.PushPin
        HomeFilter.Favorites -> Icons.Rounded.Favorite
        HomeFilter.Archived -> Icons.Rounded.Archive
        HomeFilter.Trash -> Icons.Rounded.Delete
    }

    var actionNote by remember { mutableStateOf<NoteWithTags?>(null) }
    var deleteTarget by remember { mutableStateOf<NoteWithTags?>(null) }
    var showTagManager by remember { mutableStateOf(false) }

    AuroraBackground(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
        ) {
            Column(
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp)
            ) {
                HomeHeader(
                    noteCount = visible.size,
                    tagCount = tags.size,
                    onManageTags = { showTagManager = true },
                )
                Spacer(Modifier.height(14.dp))
                SearchField(
                    query = query,
                    onQueryChange = viewModel::setQuery,
                    onClear = { viewModel.setQuery("") },
                )
                Spacer(Modifier.height(12.dp))
                FilterPillRow(
                    selected = filter,
                    onSelect = { f ->
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        viewModel.setFilter(f)
                    },
                )
                if (filter != HomeFilter.Trash) {
                    Spacer(Modifier.height(10.dp))
                    TagFilterRow(
                        tags = tags,
                        selectedTagId = selectedTagId,
                        onTagClick = { tag ->
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.toggleTagFilter(tag.id)
                        },
                        onManage = { showTagManager = true },
                    )
                }
            }

            val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
            val gridState = rememberLazyStaggeredGridState()
            LaunchedEffect(filter, searchActive, selectedTagId, showPinnedSection) {
                gridState.scrollToItem(0)
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (visible.isEmpty()) {
                    val title: String
                    val subtitle: String
                    when {
                        searchActive -> {
                            title = "Nothing found"
                            subtitle = "No notes match “${query.trim()}”. Try another word."
                        }
                        filter == HomeFilter.Trash -> {
                            title = "Trash is empty"
                            subtitle = "Deleted notes will wait for you here."
                        }
                        filter == HomeFilter.Archived -> {
                            title = "Nothing archived"
                            subtitle = "Tuck away notes you’re finished with."
                        }
                        filter == HomeFilter.Favorites -> {
                            title = "No favorites yet"
                            subtitle = "Tap the heart on a note to keep it close."
                        }
                        filter == HomeFilter.Pinned -> {
                            title = "Nothing pinned"
                            subtitle = "Pin important notes so they stay on top."
                        }
                        selectedTagId != null -> {
                            title = "No notes with this tag"
                            subtitle = "Add it to a note from the editor."
                        }
                        else -> {
                            title = "A blank page awaits"
                            subtitle = "Tap New note and write your first line."
                        }
                    }
                    EmptyState(
                        title = title,
                        subtitle = subtitle,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = 100.dp),
                    )
                } else {
                    LazyVerticalStaggeredGrid(
                        columns = StaggeredGridCells.Fixed(2),
                        state = gridState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 20.dp,
                            end = 20.dp,
                            top = 8.dp,
                            bottom = 124.dp + bottomInset,
                        ),
                        horizontalArrangement = Arrangement.spacedBy(13.dp),
                        verticalItemSpacing = 13.dp,
                    ) {
                        if (pinnedItems.isNotEmpty()) {
                            item(
                                key = "header-pinned",
                                span = StaggeredGridItemSpan.FullLine,
                                contentType = "header",
                            ) {
                                SectionHeader(
                                    title = "Pinned",
                                    icon = Icons.Rounded.PushPin,
                                    count = pinnedItems.size,
                                    modifier = Modifier.animateItem(),
                                )
                            }
                            itemsIndexed(
                                items = pinnedItems,
                                key = { _, item -> item.note.id },
                                contentType = { _, _ -> "note" },
                            ) { index, item ->
                                NoteCard(
                                    item = item,
                                    index = index,
                                    onClick = {
                                        if (item.note.trashed) actionNote = item
                                        else viewModel.openNote(item.note.id)
                                    },
                                    onMenuClick = { actionNote = item },
                                    modifier = Modifier.animateItem(),
                                )
                            }
                        }
                        if (restItems.isNotEmpty()) {
                            item(
                                key = "header-rest",
                                span = StaggeredGridItemSpan.FullLine,
                                contentType = "header",
                            ) {
                                SectionHeader(
                                    title = restTitle,
                                    icon = restIcon,
                                    count = restItems.size,
                                    modifier = Modifier.animateItem(),
                                )
                            }
                            itemsIndexed(
                                items = restItems,
                                key = { _, item -> item.note.id },
                                contentType = { _, _ -> "note" },
                            ) { index, item ->
                                NoteCard(
                                    item = item,
                                    index = index + pinnedItems.size,
                                    onClick = {
                                        if (item.note.trashed) actionNote = item
                                        else viewModel.openNote(item.note.id)
                                    },
                                    onMenuClick = { actionNote = item },
                                    modifier = Modifier.animateItem(),
                                )
                            }
                        }
                    }
                }

                NewNoteFab(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .navigationBarsPadding()
                        .padding(end = 20.dp, bottom = 16.dp),
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        viewModel.newNote()
                    },
                )
            }
        }

        // Floating toast message
        var lastToast by remember { mutableStateOf("") }
        if (toast != null) lastToast = toast.orEmpty()
        LaunchedEffect(toast) {
            if (toast != null) {
                delay(1_800)
                viewModel.consumeToast()
            }
        }
        AnimatedVisibility(
            visible = toast != null,
            enter = fadeIn(tween(220)) + slideInVertically(tween(260)) { it / 3 },
            exit = fadeOut(tween(180)) + slideOutVertically(tween(220)) { it / 3 },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 88.dp),
        ) {
            if (lastToast.isNotEmpty()) {
                Text(
                    text = lastToast,
                    style = NotesType.label.copy(fontSize = 12.5.sp, color = colors.onPillBackground),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(colors.pillBackground)
                        .padding(horizontal = 18.dp, vertical = 10.dp),
                )
            }
        }
    }

    actionNote?.let { item ->
        val note = item.note
        NoteActionsSheet(
            note = note,
            onDismiss = { actionNote = null },
            onShare = { shareNote(context, note.title, note.content) },
            onTogglePin = { viewModel.togglePin(note) },
            onToggleFavorite = { viewModel.toggleFavorite(note) },
            onToggleArchive = { viewModel.toggleArchive(note) },
            onMoveToTrash = {
                viewModel.moveToTrash(note)
                viewModel.notify("Moved to trash")
            },
            onRestore = {
                viewModel.restore(note)
                viewModel.notify("Note restored")
            },
            onDeleteForever = { deleteTarget = item },
        )
    }

    deleteTarget?.let { item ->
        ConfirmDeleteDialog(
            title = "Delete forever?",
            message = "“${item.note.title.ifBlank { "Untitled" }}” will be gone for good. This can’t be undone.",
            onConfirm = { viewModel.deleteForever(item.note) },
            onDismiss = { deleteTarget = null },
        )
    }

    if (showTagManager) {
        TagsSheet(
            tags = tags,
            counts = tagCounts,
            assignNoteId = null,
            assignedTagIds = emptySet(),
            onToggleTag = {},
            onCreateTag = { name, color, shape ->
                viewModel.createTag(name, color, shape)
            },
            onDeleteTag = { viewModel.deleteTag(it) },
            onDismiss = { showTagManager = false },
        )
    }
}

@Composable
private fun HomeHeader(
    noteCount: Int,
    tagCount: Int,
    onManageTags: () -> Unit,
) {
    val colors = LocalNotesColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = headerDate(),
                style = NotesType.overline.copy(color = colors.subtle, letterSpacing = 1.8.sp),
            )
            Spacer(Modifier.height(3.dp))
            Row {
                Text(
                    text = "Your ",
                    style = NotesType.displayXL.copy(color = colors.onBackground),
                    modifier = Modifier.alignByBaseline(),
                )
                Text(
                    text = "notes",
                    style = NotesType.displayXL.copy(
                        fontStyle = FontStyle.Italic,
                        brush = Brush.linearGradient(listOf(colors.accent, colors.accentSecondary)),
                    ),
                    modifier = Modifier.alignByBaseline(),
                )
                Box(
                    modifier = Modifier
                        .alignByBaseline()
                        .padding(start = 5.dp)
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(colors.accent)
                )
            }
        }
        Box {
            GlassIconButton(
                icon = Icons.Rounded.Sell,
                contentDescription = "Manage tags",
                onClick = onManageTags,
                size = 44.dp,
                iconSize = 20.dp,
            )
            if (tagCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(17.dp)
                        .clip(CircleShape)
                        .background(colors.accent),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = tagCount.toString(),
                        style = NotesType.labelSmall.copy(
                            fontSize = 9.sp,
                            color = colors.onPillBackground,
                            letterSpacing = 0.sp,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onClear: () -> Unit,
) {
    val colors = LocalNotesColors.current
    val focusRequester = remember { FocusRequester() }
    val interaction = remember { MutableInteractionSource() }
    var focused by remember { mutableStateOf(false) }

    val shape = RoundedCornerShape(20.dp)
    val background by animateColorAsState(
        targetValue = if (focused) colors.glassStrong else colors.glass,
        animationSpec = tween(260),
        label = "searchBg",
    )
    val borderColor by animateColorAsState(
        targetValue = if (focused) colors.accent.copy(alpha = 0.75f) else colors.glassBorder,
        animationSpec = tween(260),
        label = "searchBorder",
    )

    BasicTextField(
        value = query,
        onValueChange = onQueryChange,
        singleLine = true,
        textStyle = NotesType.bodyMedium.copy(
            fontSize = 15.sp,
            color = colors.onBackground,
        ),
        cursorBrush = SolidColor(colors.accent),
        interactionSource = interaction,
        modifier = Modifier
            .fillMaxWidth()
            .focusRequester(focusRequester)
            .onFocusChanged { focused = it.isFocused },
        decorationBox = { inner ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(background, shape)
                    .border(1.dp, borderColor, shape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { focusRequester.requestFocus() },
                    )
                    .padding(horizontal = 15.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = if (focused) colors.accent else colors.subtle,
                    modifier = Modifier.size(19.dp),
                )
                Spacer(Modifier.width(10.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (query.isEmpty()) {
                        Text(
                            text = "Search notes, tags…",
                            style = NotesType.bodyMedium.copy(
                                fontSize = 15.sp,
                                color = colors.subtle,
                            ),
                        )
                    }
                    inner()
                }
                AnimatedVisibility(visible = query.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(colors.onBackground.copy(alpha = 0.08f))
                            .clickable(role = Role.Button, onClick = onClear),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear search",
                            tint = colors.onBackground.copy(alpha = 0.7f),
                            modifier = Modifier.size(13.dp),
                        )
                    }
                }
            }
        },
    )
}

@Composable
private fun FilterPillRow(
    selected: HomeFilter,
    onSelect: (HomeFilter) -> Unit,
) {
    val listState = rememberLazyListState()
    LaunchedEffect(selected) {
        val index = HomeFilter.entries.indexOf(selected)
        if (index >= 3) listState.animateScrollToItem(index)
        else if (index == 0) listState.animateScrollToItem(0)
    }
    LazyRow(
        state = listState,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(HomeFilter.entries) { filter ->
            val icon = when (filter) {
                HomeFilter.All -> Icons.AutoMirrored.Rounded.Notes
                HomeFilter.Pinned -> Icons.Rounded.PushPin
                HomeFilter.Favorites -> Icons.Rounded.Favorite
                HomeFilter.Archived -> Icons.Rounded.Archive
                HomeFilter.Trash -> Icons.Rounded.Delete
            }
            FilterPill(
                label = filter.label,
                icon = icon,
                selected = filter == selected,
                onClick = { onSelect(filter) },
            )
        }
    }
}

@Composable
private fun FilterPill(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = LocalNotesColors.current
    val bg by animateColorAsState(
        targetValue = if (selected) colors.pillBackground else colors.glass,
        animationSpec = tween(280),
        label = "pillBg",
    )
    val fg by animateColorAsState(
        targetValue = if (selected) colors.onPillBackground else colors.onBackground.copy(alpha = 0.72f),
        animationSpec = tween(280),
        label = "pillFg",
    )
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 600f),
        label = "pillScale",
    )
    val shape = RoundedCornerShape(50)
    Row(
        modifier = Modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(bg, shape)
            .border(1.dp, if (selected) Color.Transparent else colors.glassBorder, shape)
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 14.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = fg,
            modifier = Modifier.size(14.dp),
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            style = NotesType.label.copy(fontSize = 12.5.sp, color = fg),
            maxLines = 1,
        )
    }
}

@Composable
private fun TagFilterRow(
    tags: List<com.xeronith.notes.data.TagEntity>,
    selectedTagId: Long?,
    onTagClick: (com.xeronith.notes.data.TagEntity) -> Unit,
    onManage: () -> Unit,
) {
    val colors = LocalNotesColors.current
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (tags.isEmpty()) {
            item(key = "new-tag") {
                ManageTagChip(label = "New tag", onClick = onManage)
            }
        } else {
            items(tags, key = { it.id }) { tag ->
                TagChip(
                    tag = tag,
                    selected = selectedTagId == tag.id,
                    onClick = { onTagClick(tag) },
                )
            }
            item(key = "manage-tags") {
                ManageTagChip(label = "Edit", onClick = onManage)
            }
        }
    }
}

@Composable
private fun ManageTagChip(label: String, onClick: () -> Unit) {
    val colors = LocalNotesColors.current
    val shape = RoundedCornerShape(50)
    Row(
        modifier = Modifier
            .clip(shape)
            .background(colors.glass, shape)
            .border(1.dp, colors.glassBorder, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(start = 10.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = null,
            tint = colors.onBackground.copy(alpha = 0.75f),
            modifier = Modifier.size(13.dp),
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = label,
            style = NotesType.label.copy(
                fontSize = 12.sp,
                color = colors.onBackground.copy(alpha = 0.75f),
            ),
        )
    }
}

@Composable
private fun SectionHeader(
    title: String,
    icon: ImageVector,
    count: Int,
    modifier: Modifier = Modifier,
) {
    val colors = LocalNotesColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = colors.subtle,
            modifier = Modifier.size(13.dp),
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = title.uppercase(),
            style = NotesType.overline.copy(color = colors.subtle, letterSpacing = 1.8.sp),
        )
        Spacer(Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .size(3.dp)
                .clip(CircleShape)
                .background(colors.subtle.copy(alpha = 0.5f))
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = count.toString().padStart(2, '0'),
            style = NotesType.labelSmall.copy(
                color = colors.subtle.copy(alpha = 0.8f),
                letterSpacing = 0.8.sp,
            ),
        )
    }
}

@Composable
private fun EmptyState(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    val colors = LocalNotesColors.current
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        EmptyIllustration()
        Spacer(Modifier.height(6.dp))
        Text(
            text = title,
            style = NotesType.displayMedium.copy(color = colors.onBackground, textAlign = TextAlign.Center),
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = NotesType.italicSubtitle.copy(color = colors.subtle, textAlign = TextAlign.Center),
            modifier = Modifier.padding(horizontal = 42.dp),
        )
    }
}

@Composable
private fun NewNoteFab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalNotesColors.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = spring(dampingRatio = 0.48f, stiffness = 620f),
        label = "fabScale",
    )
    val glow by rememberInfiniteTransition(label = "fabGlow").animateFloat(
        initialValue = 0.4f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(2_400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "glowAlpha",
    )
    val shape = RoundedCornerShape(50)
    val brush = Brush.linearGradient(listOf(colors.accent, colors.accentSecondary))

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer {
                    scaleX = 1.22f
                    scaleY = 1.5f
                    alpha = glow * 0.55f
                }
                .clip(shape)
                .background(
                    Brush.radialGradient(
                        listOf(colors.accent.copy(alpha = 0.55f), Color.Transparent)
                    )
                )
        )
        Row(
            modifier = Modifier
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .shadow(
                    elevation = 14.dp,
                    shape = shape,
                    ambientColor = colors.accent.copy(alpha = 0.55f),
                    spotColor = colors.accentSecondary.copy(alpha = 0.6f),
                )
                .clip(shape)
                .background(brush, shape)
                .clickable(
                    interactionSource = interaction,
                    indication = null,
                    role = Role.Button,
                    onClick = onClick,
                )
                .padding(start = 17.dp, end = 22.dp, top = 16.dp, bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(21.dp),
            )
            Spacer(Modifier.width(7.dp))
            Text(
                text = "New note",
                style = NotesType.label.copy(
                    fontSize = 14.5.sp,
                    color = Color.White,
                    letterSpacing = 0.3.sp,
                ),
            )
        }
    }
}
