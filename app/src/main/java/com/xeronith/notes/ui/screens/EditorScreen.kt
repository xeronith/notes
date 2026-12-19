package com.xeronith.notes.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.xeronith.notes.data.NoteEntity
import com.xeronith.notes.data.TagEntity
import com.xeronith.notes.ui.EditorState
import com.xeronith.notes.ui.NotesViewModel
import com.xeronith.notes.ui.SaveStatus
import com.xeronith.notes.ui.components.AccentBackground
import com.xeronith.notes.ui.components.AuroraBackground
import com.xeronith.notes.ui.components.ColorSwatch
import com.xeronith.notes.ui.components.GlassIconButton
import com.xeronith.notes.ui.components.NoteActionsSheet
import com.xeronith.notes.ui.components.TagChip
import com.xeronith.notes.ui.components.TagsSheet
import com.xeronith.notes.ui.theme.LocalNotesColors
import com.xeronith.notes.ui.theme.NoteAccents
import com.xeronith.notes.ui.theme.NotesType
import com.xeronith.notes.ui.theme.accentFor
import com.xeronith.notes.ui.theme.readableContent
import com.xeronith.notes.ui.util.fullDate
import com.xeronith.notes.ui.util.readingMinutes
import com.xeronith.notes.ui.util.shareNote
import com.xeronith.notes.ui.util.wordCount

@Composable
fun EditorScreen(viewModel: NotesViewModel, noteId: Long) {
    val editor by viewModel.editor.collectAsStateWithLifecycle()
    val allTags by viewModel.tags.collectAsStateWithLifecycle()
    val allNotes by viewModel.notes.collectAsStateWithLifecycle()
    val current = editor?.takeIf { it.noteId == noteId && it.loaded }

    BackHandler { viewModel.closeEditor() }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, noteId) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) viewModel.flushEditor()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    if (current == null) {
        AuroraBackground(modifier = Modifier.fillMaxSize()) {}
        return
    }

    val tagCounts = remember(allNotes) {
        allNotes.filter { !it.note.trashed }
            .flatMap { it.tags }
            .groupingBy { it.id }
            .eachCount()
    }

    EditorContent(
        state = current,
        allTags = allTags,
        tagCounts = tagCounts,
        viewModel = viewModel,
    )
}

@Composable
private fun EditorContent(
    state: EditorState,
    allTags: List<TagEntity>,
    tagCounts: Map<Long, Int>,
    viewModel: NotesViewModel,
) {
    val colors = LocalNotesColors.current
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val accent = accentFor(state.colorIndex)
    val accentSolid = if (colors.isDark) accent.darkSolid else accent.lightSolid

    var showPalette by remember { mutableStateOf(false) }
    var showActions by remember { mutableStateOf(false) }
    var showTags by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()
    val titleFocus = remember { FocusRequester() }
    val bodyFocus = remember { FocusRequester() }

    AccentBackground(
        colorIndex = state.colorIndex,
        modifier = Modifier.fillMaxSize(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .imePadding()
                .navigationBarsPadding()
        ) {
            // ── Top bar ────────────────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                GlassIconButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back to notes",
                    onClick = viewModel::closeEditor,
                )
                Spacer(Modifier.width(14.dp))
                SaveIndicator(
                    status = state.saveStatus,
                    modifier = Modifier.weight(1f),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    GlassIconButton(
                        icon = Icons.Rounded.Palette,
                        contentDescription = "Change note colour",
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            showPalette = !showPalette
                        },
                        tint = if (showPalette) accentSolid else colors.onBackground,
                    )
                    GlassIconButton(
                        icon = Icons.Rounded.Share,
                        contentDescription = "Share note",
                        onClick = { shareNote(context, state.title, state.content) },
                    )
                    GlassIconButton(
                        icon = Icons.Rounded.MoreHoriz,
                        contentDescription = "More actions",
                        onClick = { showActions = true },
                    )
                }
            }

            // ── Colour palette ─────────────────────────────────────────
            AnimatedVisibility(
                visible = showPalette,
                enter = expandVertically(spring(dampingRatio = 0.82f, stiffness = 280f)) + fadeIn(tween(220)),
                exit = shrinkVertically(spring(dampingRatio = 0.9f, stiffness = 340f)) + fadeOut(tween(160)),
            ) {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    contentPadding = PaddingValues(horizontal = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(1.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    itemsIndexed(NoteAccents) { index, item ->
                        val solid = if (colors.isDark) item.darkSolid else item.lightSolid
                        ColorSwatch(
                            brush = Brush.linearGradient(listOf(solid, solid)),
                            ringColor = solid,
                            selected = index == state.colorIndex,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                viewModel.setColor(index)
                            },
                            size = 27.dp,
                            ringGap = 5.dp,
                            checkTint = solid.readableContent(),
                        )
                    }
                }
            }

            // ── Tags row ───────────────────────────────────────────────
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp, bottom = 2.dp),
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items(state.tags, key = { it.id }) { tag ->
                    TagChip(
                        tag = tag,
                        selected = false,
                        onClick = { showTags = true },
                        onRemove = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.toggleTagOnNote(state.noteId, tag)
                        },
                    )
                }
                item(key = "add-tag") {
                    EditorAddTagChip(onClick = { showTags = true })
                }
            }

            // ── Writing surface ────────────────────────────────────────
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 22.dp)
            ) {
                Spacer(Modifier.height(14.dp))
                BasicTextField(
                    value = state.title,
                    onValueChange = viewModel::onTitleChange,
                    singleLine = true,
                    textStyle = NotesType.displayMedium.copy(
                        fontSize = 34.sp,
                        lineHeight = 40.sp,
                        color = colors.onBackground,
                    ),
                    cursorBrush = SolidColor(accentSolid),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(onNext = { bodyFocus.requestFocus() }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(titleFocus),
                    decorationBox = { inner ->
                        Box {
                            if (state.title.isEmpty()) {
                                Text(
                                    text = "Untitled",
                                    style = NotesType.displayMedium.copy(
                                        fontSize = 34.sp,
                                        lineHeight = 40.sp,
                                        color = colors.onBackground.copy(alpha = 0.3f),
                                    ),
                                )
                            }
                            inner()
                        }
                    },
                )
                Spacer(Modifier.height(10.dp))
                EditorMetaRow(state = state, accentSolid = accentSolid)
                Spacer(Modifier.height(20.dp))
                BasicTextField(
                    value = state.content,
                    onValueChange = viewModel::onContentChange,
                    textStyle = NotesType.body.copy(
                        color = colors.onBackground.copy(alpha = 0.9f),
                    ),
                    cursorBrush = SolidColor(accentSolid),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 360.dp)
                        .focusRequester(bodyFocus),
                    decorationBox = { inner ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 360.dp)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = { bodyFocus.requestFocus() },
                                ),
                            contentAlignment = Alignment.TopStart,
                        ) {
                            if (state.content.isEmpty()) {
                                Text(
                                    text = "Start writing…",
                                    style = NotesType.italicPlaceholder.copy(
                                        color = colors.onBackground.copy(alpha = 0.34f),
                                    ),
                                )
                            }
                            inner()
                        }
                    },
                )
                Spacer(Modifier.height(48.dp))
            }
        }
    }

    if (showTags) {
        TagsSheet(
            tags = allTags,
            counts = tagCounts,
            assignNoteId = state.noteId,
            assignedTagIds = state.tags.map { it.id }.toSet(),
            onToggleTag = { tag ->
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                viewModel.toggleTagOnNote(state.noteId, tag)
            },
            onCreateTag = { name, color, shape ->
                viewModel.createTag(name, color, shape, assignToNoteId = state.noteId)
            },
            onDeleteTag = {},
            onDismiss = { showTags = false },
        )
    }

    if (showActions) {
        NoteActionsSheet(
            note = NoteEntity(
                id = state.noteId,
                title = state.title,
                content = state.content,
                colorIndex = state.colorIndex,
                pinned = state.pinned,
                favorite = state.favorite,
                archived = state.archived,
                trashed = state.trashed,
                createdAt = state.createdAt,
                updatedAt = state.updatedAt,
            ),
            onDismiss = { showActions = false },
            onShare = { shareNote(context, state.title, state.content) },
            onTogglePin = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                viewModel.toggleEditorPin()
            },
            onToggleFavorite = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                viewModel.toggleEditorFavorite()
            },
            onToggleArchive = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                viewModel.toggleEditorArchive(thenHome = false)
            },
            onMoveToTrash = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                viewModel.trashEditorNote()
            },
            onRestore = {},
            onDeleteForever = {},
        )
    }
}

@Composable
private fun SaveIndicator(
    status: SaveStatus,
    modifier: Modifier = Modifier,
) {
    val colors = LocalNotesColors.current
    AnimatedContent(
        targetState = status,
        transitionSpec = { fadeIn(tween(240)) togetherWith fadeOut(tween(140)) },
        label = "saveIndicator",
        modifier = modifier,
    ) { value ->
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start,
        ) {
            when (value) {
                SaveStatus.Saved -> {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = colors.onBackground.copy(alpha = 0.42f),
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Saved",
                        style = NotesType.labelSmall.copy(
                            color = colors.onBackground.copy(alpha = 0.46f),
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.4.sp,
                            fontSize = 12.sp,
                        ),
                    )
                }
                SaveStatus.Saving -> {
                    CircularProgressIndicator(
                        color = colors.onBackground.copy(alpha = 0.46f),
                        strokeWidth = 1.6.dp,
                        modifier = Modifier.size(12.dp),
                    )
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = "Saving…",
                        style = NotesType.labelSmall.copy(
                            color = colors.onBackground.copy(alpha = 0.46f),
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.4.sp,
                            fontSize = 12.sp,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun EditorMetaRow(
    state: EditorState,
    accentSolid: Color,
) {
    val colors = LocalNotesColors.current
    val words = remember(state.content) { wordCount(state.content) }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(5.dp)
                .clip(CircleShape)
                .background(accentSolid)
        )
        Spacer(Modifier.width(7.dp))
        Text(
            text = fullDate(state.createdAt).uppercase(),
            style = NotesType.overline.copy(
                fontSize = 9.5.sp,
                letterSpacing = 1.3.sp,
                color = colors.onBackground.copy(alpha = 0.48f),
            ),
            maxLines = 1,
        )
        Spacer(Modifier.weight(1f))
        AnimatedContent(
            targetState = if (words == 0) "Empty page" else "$words words · ${readingMinutes(words)} min",
            transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(120)) },
            label = "wordCount",
        ) { label ->
            Text(
                text = label.uppercase(),
                style = NotesType.overline.copy(
                    fontSize = 9.5.sp,
                    letterSpacing = 1.3.sp,
                    color = colors.onBackground.copy(alpha = 0.48f),
                ),
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun EditorAddTagChip(onClick: () -> Unit) {
    val colors = LocalNotesColors.current
    val shape = RoundedCornerShape(50)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 650f),
        label = "addTagScale",
    )
    Row(
        modifier = Modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(colors.glass, shape)
            .border(1.dp, colors.glassBorder, shape)
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = null,
            tint = colors.onBackground.copy(alpha = 0.75f),
            modifier = Modifier.size(13.dp),
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = "Tag",
            style = NotesType.label.copy(
                fontSize = 12.5.sp,
                color = colors.onBackground.copy(alpha = 0.8f),
            ),
        )
    }
}
