package com.xeronith.notes.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.RestoreFromTrash
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Unarchive
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xeronith.notes.data.NoteEntity
import com.xeronith.notes.data.TagEntity
import com.xeronith.notes.ui.theme.LocalNotesColors
import com.xeronith.notes.ui.theme.NoteAccents
import com.xeronith.notes.ui.theme.NotesType
import com.xeronith.notes.ui.theme.accentFor
import com.xeronith.notes.ui.theme.readableContent
import com.xeronith.notes.ui.util.relativeTime

@Composable
private fun SheetHandle() {
    val colors = LocalNotesColors.current
    Box(
        modifier = Modifier
            .padding(top = 12.dp, bottom = 8.dp)
            .size(width = 40.dp, height = 4.dp)
            .clip(RoundedCornerShape(50))
            .background(colors.onBackground.copy(alpha = 0.16f))
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteActionsSheet(
    note: NoteEntity,
    onDismiss: () -> Unit,
    onShare: () -> Unit,
    onTogglePin: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleArchive: () -> Unit,
    onMoveToTrash: () -> Unit,
    onRestore: () -> Unit,
    onDeleteForever: () -> Unit,
) {
    val colors = LocalNotesColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val accent = accentFor(note.colorIndex)
    val accentSolid = if (colors.isDark) accent.darkSolid else accent.lightSolid

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.sheet,
        contentColor = colors.onBackground,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        tonalElevation = 0.dp,
        dragHandle = { SheetHandle() },
        scrimColor = colors.scrim.copy(alpha = if (colors.isDark) 0.62f else 0.32f),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 20.dp, end = 20.dp, bottom = 22.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.linearGradient(
                                if (colors.isDark) listOf(accent.darkStart, accent.darkEnd)
                                else listOf(accent.lightStart, accent.lightEnd)
                            )
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    TagGlyph(
                        shapeIndex = 0,
                        color = accentSolid,
                        size = 16.dp,
                    )
                }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = if (note.trashed) "IN TRASH" else "NOTE",
                        style = NotesType.overline.copy(color = colors.subtle),
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = note.title.ifBlank { "Untitled" },
                        style = NotesType.headline.copy(color = colors.onBackground),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = relativeTime(note.updatedAt),
                        style = NotesType.labelSmall.copy(
                            color = colors.subtle,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
                            letterSpacing = 0.2.sp,
                        ),
                    )
                }
                GlassIconButton(
                    icon = Icons.Rounded.Close,
                    contentDescription = "Close",
                    onClick = onDismiss,
                    size = 36.dp,
                    iconSize = 17.dp,
                )
            }
            Spacer(Modifier.height(14.dp))

            if (note.trashed) {
                SheetActionRow(
                    icon = Icons.Rounded.RestoreFromTrash,
                    label = "Restore note",
                    onClick = { onRestore(); onDismiss() },
                    tint = colors.onBackground,
                    iconBackground = colors.accentTertiary.copy(alpha = 0.16f),
                )
                SheetActionRow(
                    icon = Icons.Rounded.DeleteForever,
                    label = "Delete forever",
                    onClick = { onDeleteForever(); onDismiss() },
                    tint = colors.danger,
                    iconBackground = colors.danger.copy(alpha = 0.13f),
                )
            } else {
                SheetActionRow(
                    icon = Icons.Rounded.Share,
                    label = "Share note",
                    onClick = { onShare(); onDismiss() },
                    iconBackground = colors.accent.copy(alpha = 0.15f),
                )
                SheetActionRow(
                    icon = Icons.Rounded.PushPin,
                    label = if (note.pinned) "Unpin from top" else "Pin to top",
                    onClick = { onTogglePin(); onDismiss() },
                    iconBackground = colors.accentSecondary.copy(alpha = 0.15f),
                )
                SheetActionRow(
                    icon = if (note.favorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    label = if (note.favorite) "Remove from favorites" else "Add to favorites",
                    onClick = { onToggleFavorite(); onDismiss() },
                    tint = if (note.favorite) Color(0xFFE14E82) else colors.onBackground,
                    iconBackground = Color(0xFFE14E82).copy(alpha = 0.14f),
                )
                SheetActionRow(
                    icon = if (note.archived) Icons.Rounded.Unarchive else Icons.Rounded.Archive,
                    label = if (note.archived) "Move back to notes" else "Archive note",
                    onClick = { onToggleArchive(); onDismiss() },
                    iconBackground = colors.accentTertiary.copy(alpha = 0.16f),
                )
                Spacer(Modifier.height(4.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(colors.onBackground.copy(alpha = 0.07f))
                )
                Spacer(Modifier.height(4.dp))
                SheetActionRow(
                    icon = Icons.Rounded.DeleteForever,
                    label = "Move to trash",
                    onClick = { onMoveToTrash(); onDismiss() },
                    tint = colors.danger,
                    iconBackground = colors.danger.copy(alpha = 0.13f),
                )
            }
        }
    }
}

@Composable
private fun TagToggleRow(
    tag: TagEntity,
    assigned: Boolean,
    count: Int,
    onToggle: () -> Unit,
    onDelete: (() -> Unit)?,
) {
    val colors = LocalNotesColors.current
    val accent = accentFor(tag.colorIndex)
    val solid = if (colors.isDark) accent.darkSolid else accent.lightSolid
    val rowBg by animateColorAsState(
        targetValue = if (assigned) solid.copy(alpha = 0.12f) else Color.Transparent,
        animationSpec = tween(240),
        label = "tagRowBg",
    )
    val checkScale by animateFloatAsState(
        targetValue = if (assigned) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 500f),
        label = "tagCheckScale",
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(rowBg)
            .clickable(role = Role.Button, onClick = onToggle)
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(solid.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center,
        ) {
            TagGlyph(tag.shapeIndex, solid, size = 16.dp)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = tag.name,
                style = NotesType.label.copy(fontSize = 14.5.sp, color = colors.onBackground),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = if (count == 1) "1 note" else "$count notes",
                style = NotesType.labelSmall.copy(
                    color = colors.subtle,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
                    letterSpacing = 0.2.sp,
                ),
            )
        }
        if (onDelete != null) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onDelete),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Delete tag",
                    tint = colors.subtle,
                    modifier = Modifier.size(17.dp),
                )
            }
        }
        if (assigned) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .graphicsLayer {
                        scaleX = checkScale
                        scaleY = checkScale
                    }
                    .clip(CircleShape)
                    .background(solid),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "Assigned",
                    tint = solid.readableContent(),
                    modifier = Modifier.size(15.dp),
                )
            }
        } else if (onDelete == null) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .border(1.5.dp, colors.onBackground.copy(alpha = 0.16f), CircleShape)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TagsSheet(
    tags: List<TagEntity>,
    counts: Map<Long, Int>,
    assignNoteId: Long?,
    assignedTagIds: Set<Long>,
    onToggleTag: (TagEntity) -> Unit,
    onCreateTag: (name: String, colorIndex: Int, shapeIndex: Int) -> Unit,
    onDeleteTag: (TagEntity) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = LocalNotesColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val haptic = LocalHapticFeedback.current
    val isPicker = assignNoteId != null

    var name by remember { mutableStateOf("") }
    var colorIndex by remember { mutableIntStateOf(0) }
    var shapeIndex by remember { mutableIntStateOf(0) }
    var creatorOpen by remember { mutableStateOf(tags.isEmpty()) }

    val selectedAccent = accentFor(colorIndex)
    val selectedSolid = if (colors.isDark) selectedAccent.darkSolid else selectedAccent.lightSolid

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.sheet,
        contentColor = colors.onBackground,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        tonalElevation = 0.dp,
        dragHandle = { SheetHandle() },
        scrimColor = colors.scrim.copy(alpha = if (colors.isDark) 0.62f else 0.32f),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, bottom = 26.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SheetHeader(
                    title = if (isPicker) "Tag this note" else "Your tags",
                    subtitle = if (isPicker) "Tap to add or remove." else "Give every idea a colour and a shape.",
                    modifier = Modifier.weight(1f),
                )
                GlassIconButton(
                    icon = Icons.Rounded.Close,
                    contentDescription = "Close",
                    onClick = onDismiss,
                    size = 36.dp,
                    iconSize = 17.dp,
                )
            }
            Spacer(Modifier.height(16.dp))

            if (tags.isEmpty()) {
                Text(
                    text = if (isPicker) "No tags yet — shape your first one below."
                    else "No tags yet. Create one below to start shaping your notes.",
                    style = NotesType.bodyMedium.copy(color = colors.subtle),
                    modifier = Modifier.padding(bottom = 10.dp),
                )
            }

            tags.forEach { tag ->
                val assigned = tag.id in assignedTagIds
                TagToggleRow(
                    tag = tag,
                    assigned = assigned && isPicker,
                    count = counts[tag.id] ?: 0,
                    onToggle = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        if (isPicker) onToggleTag(tag)
                    },
                    onDelete = if (isPicker) null else ({
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onDeleteTag(tag)
                    }),
                )
            }

            Spacer(Modifier.height(8.dp))

            if (isPicker) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable(
                            role = Role.Button,
                            onClick = { creatorOpen = !creatorOpen },
                        )
                        .padding(horizontal = 10.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(colors.onBackground.copy(alpha = 0.07f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            tint = colors.onBackground,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = if (creatorOpen) "Close tag creator" else "Create a new tag",
                        style = NotesType.label.copy(fontSize = 14.5.sp, color = colors.onBackground),
                    )
                }
            }

            AnimatedVisibility(
                visible = !isPicker || creatorOpen,
                enter = expandVertically(animationSpec = spring(dampingRatio = 0.8f, stiffness = 260f)) + fadeIn(),
                exit = shrinkVertically(animationSpec = spring(dampingRatio = 0.9f, stiffness = 320f)) + fadeOut(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .background(colors.glass)
                        .border(1.dp, colors.glassBorder, RoundedCornerShape(26.dp))
                        .padding(16.dp)
                ) {
                    Text(
                        text = "NEW TAG",
                        style = NotesType.overline.copy(color = colors.subtle),
                    )
                    Spacer(Modifier.height(10.dp))
                    BasicTextField(
                        value = name,
                        onValueChange = { if (it.length <= 24) name = it },
                        singleLine = true,
                        textStyle = NotesType.label.copy(
                            fontSize = 15.sp,
                            color = colors.onBackground,
                        ),
                        cursorBrush = SolidColor(colors.accent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(colors.glassStrong)
                            .border(1.dp, colors.glassBorder, RoundedCornerShape(16.dp))
                            .padding(horizontal = 14.dp, vertical = 13.dp),
                        decorationBox = { inner ->
                            Box {
                                if (name.isEmpty()) {
                                    Text(
                                        text = "Tag name, e.g. Ideas",
                                        style = NotesType.label.copy(
                                            fontSize = 15.sp,
                                            color = colors.subtle,
                                            fontWeight = androidx.compose.ui.text.font.FontWeight.Normal,
                                        ),
                                    )
                                }
                                inner()
                            }
                        },
                    )
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "COLOUR",
                        style = NotesType.overline.copy(color = colors.subtle),
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        NoteAccents.forEachIndexed { index, accent ->
                            val solid = if (colors.isDark) accent.darkSolid else accent.lightSolid
                            ColorSwatch(
                                brush = Brush.linearGradient(listOf(solid, solid)),
                                ringColor = solid,
                                selected = index == colorIndex,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    colorIndex = index
                                },
                                size = 21.dp,
                                ringGap = 4.dp,
                                checkTint = solid.readableContent(),
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "SHAPE",
                        style = NotesType.overline.copy(color = colors.subtle),
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        repeat(TAG_SHAPE_COUNT) { index ->
                            ShapeSwatch(
                                shapeIndex = index,
                                color = selectedSolid,
                                selected = index == shapeIndex,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    shapeIndex = index
                                },
                                modifier = Modifier.size(40.dp),
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TagChip(
                            tag = TagEntity(
                                id = -1L,
                                name = name.trim().ifEmpty { "Preview" },
                                colorIndex = colorIndex,
                                shapeIndex = shapeIndex,
                            ),
                            selected = true,
                            onClick = {},
                        )
                        Spacer(Modifier.weight(1f))
                        GradientButton(
                            text = "Add tag",
                            enabled = name.isNotBlank(),
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onCreateTag(name, colorIndex, shapeIndex)
                                name = ""
                                if (isPicker) creatorOpen = false
                            },
                            leading = {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(17.dp),
                                )
                            },
                        )
                    }
                }
            }
        }
    }
}
