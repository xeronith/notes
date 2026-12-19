package com.xeronith.notes.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.PushPin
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xeronith.notes.data.NoteWithTags
import com.xeronith.notes.ui.theme.LocalNotesColors
import com.xeronith.notes.ui.theme.NoteAccents
import com.xeronith.notes.ui.theme.NotesType
import com.xeronith.notes.ui.theme.accentFor
import com.xeronith.notes.ui.util.relativeTime
import kotlinx.coroutines.delay

/**
 * A single note in the staggered grid. Its paper is tinted with the note's accent,
 * its title set in high-contrast serif, and its entrance staggered for a graceful reveal.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NoteCard(
    item: NoteWithTags,
    index: Int,
    onClick: () -> Unit,
    onMenuClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val note = item.note
    val colors = LocalNotesColors.current
    val accent = accentFor(note.colorIndex)
    val shape = RoundedCornerShape(26.dp)

    val brush = if (colors.isDark) {
        Brush.linearGradient(listOf(accent.darkStart, accent.darkEnd))
    } else {
        Brush.linearGradient(listOf(accent.lightStart, accent.lightEnd))
    }
    val ink = if (colors.isDark) colors.onBackground else Color(0xFF1D1713)
    val bodyColor = ink.copy(alpha = 0.7f)
    val softInk = ink.copy(alpha = 0.52f)
    val solid = if (colors.isDark) accent.darkSolid else accent.lightSolid
    val shadowColor = solid.copy(alpha = if (colors.isDark) 0.28f else 0.32f)

    val appear = remember(note.id) { Animatable(0f) }
    LaunchedEffect(note.id) {
        delay((index.coerceAtMost(9)) * 42L)
        appear.animateTo(1f, animationSpec = spring(dampingRatio = 0.82f, stiffness = 230f))
    }
    var expanded by remember { mutableStateOf(false) }
    LaunchedEffect(expanded) {
        if (expanded) appear.animateTo(1f, animationSpec = spring(dampingRatio = 0.85f, stiffness = 300f))
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                val v = appear.value
                alpha = v
                translationY = (1f - v) * 30.dp.toPx()
                scaleX = 0.93f + 0.07f * v
                scaleY = 0.93f + 0.07f * v
            }
            .shadow(
                elevation = 9.dp,
                shape = shape,
                ambientColor = shadowColor,
                spotColor = shadowColor,
            )
            .clip(shape)
            .background(brush, shape)
            .border(
                width = 1.dp,
                color = if (colors.isDark) Color.White.copy(alpha = 0.09f) else Color.White.copy(alpha = 0.6f),
                shape = shape,
            )
            .combinedClickable(
                onClick = onClick,
                onLongClick = { expanded = true; onMenuClick() },
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 12.dp, top = 15.dp, bottom = 13.dp)
        ) {
            if (item.tags.isNotEmpty() || note.pinned || note.favorite || note.trashed) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        item.tags.take(3).forEach { tag ->
                            val tagAccent = accentFor(tag.colorIndex)
                            TagGlyph(
                                shapeIndex = tag.shapeIndex,
                                color = if (colors.isDark) tagAccent.darkSolid else tagAccent.lightSolid,
                                size = 9.dp,
                            )
                        }
                        if (item.tags.size > 3) {
                            Text(
                                text = "+${item.tags.size - 3}",
                                style = NotesType.labelSmall.copy(fontSize = 9.sp, color = softInk),
                            )
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    if (note.trashed) {
                        Text(
                            text = "IN TRASH",
                            style = NotesType.overline.copy(fontSize = 8.5.sp, color = softInk, letterSpacing = 1.1.sp),
                        )
                    } else if (note.archived) {
                        Text(
                            text = "ARCHIVED",
                            style = NotesType.overline.copy(fontSize = 8.5.sp, color = softInk, letterSpacing = 1.1.sp),
                        )
                    } else {
                        if (note.pinned) {
                            Icon(
                                imageVector = Icons.Rounded.PushPin,
                                contentDescription = "Pinned",
                                tint = ink.copy(alpha = 0.78f),
                                modifier = Modifier
                                    .size(13.dp)
                                    .rotate(32f),
                            )
                        }
                        if (note.pinned && note.favorite) Spacer(Modifier.size(5.dp))
                        if (note.favorite) {
                            Icon(
                                imageVector = Icons.Rounded.Favorite,
                                contentDescription = "Favorite",
                                tint = solid,
                                modifier = Modifier.size(12.dp),
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
            }

            val title = note.title.trim()
            if (title.isEmpty()) {
                Text(
                    text = "Untitled",
                    style = NotesType.headline.copy(
                        color = ink.copy(alpha = 0.45f),
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            } else {
                Text(
                    text = title,
                    style = NotesType.headline.copy(color = ink),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            val body = remember(note.content) {
                note.content.trim().replace(Regex("\\n\\s*\\n+"), "\n")
            }
            if (body.isNotEmpty()) {
                Spacer(Modifier.height(7.dp))
                Text(
                    text = body,
                    style = NotesType.preview.copy(color = bodyColor),
                    maxLines = if (body.length > 220) 7 else 5,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = relativeTime(note.updatedAt).uppercase(),
                    style = NotesType.overline.copy(
                        fontSize = 9.sp,
                        letterSpacing = 1.2.sp,
                        color = softInk,
                    ),
                    maxLines = 1,
                )
                Spacer(Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .clickable(role = Role.Button, onClick = onMenuClick),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreHoriz,
                        contentDescription = "Note options",
                        tint = ink.copy(alpha = 0.6f),
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}
