package com.xeronith.notes.ui.components

import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.xeronith.notes.ui.theme.LocalNotesColors
import com.xeronith.notes.ui.theme.NoteAccents
import com.xeronith.notes.ui.theme.NotesType

@Composable
fun ConfirmDeleteDialog(
    title: String,
    message: String,
    confirmLabel: String = "Delete forever",
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = LocalNotesColors.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp)
                .clip(RoundedCornerShape(30.dp))
                .background(colors.sheet)
                .padding(24.dp)
        ) {
            Column {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(colors.danger.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "!",
                        style = NotesType.displayMedium.copy(color = colors.danger),
                    )
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    text = title,
                    style = NotesType.displayMedium.copy(color = colors.onBackground),
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = message,
                    style = NotesType.bodyMedium.copy(color = colors.subtle),
                )
                Spacer(Modifier.height(22.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(colors.onBackground.copy(alpha = 0.07f))
                            .clickable(onClick = onDismiss)
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                    ) {
                        Text(
                            text = "Keep",
                            style = NotesType.label.copy(fontSize = 14.sp, color = colors.onBackground),
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    GradientButton(
                        text = confirmLabel,
                        onClick = {
                            onConfirm()
                            onDismiss()
                        },
                        brush = Brush.horizontalGradient(listOf(colors.danger, colors.danger.copy(alpha = 0.82f))),
                    )
                }
            }
        }
    }
}

/** Whimsical stack of floating paper cards for empty states. */
@Composable
fun EmptyIllustration(modifier: Modifier = Modifier) {
    val colors = LocalNotesColors.current
    val transition = rememberInfiniteTransition(label = "empty")
    val float by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(3_400), repeatMode = androidx.compose.animation.core.RepeatMode.Reverse),
        label = "float",
    )
    val accentA = NoteAccents[6]
    val accentB = NoteAccents[3]
    val accentC = NoteAccents[0]
    val paperShape = RoundedCornerShape(20.dp)

    Box(
        modifier = modifier.size(width = 230.dp, height = 164.dp),
        contentAlignment = Alignment.Center,
    ) {
        // Back card left
        Box(
            modifier = Modifier
                .size(width = 104.dp, height = 132.dp)
                .graphicsLayer {
                    rotationZ = -15f + float * 3f
                    translationX = -46.dp.toPx()
                    translationY = (12f + float * 8f).dp.toPx()
                }
                .shadow(8.dp, paperShape, ambientColor = accentA.lightSolid.copy(alpha = 0.4f), spotColor = accentA.lightSolid.copy(alpha = 0.4f))
                .clip(paperShape)
                .background(
                    Brush.linearGradient(
                        if (colors.isDark) listOf(accentA.darkStart, accentA.darkEnd)
                        else listOf(accentA.lightStart, accentA.lightEnd)
                    )
                )
        )
        // Back card right
        Box(
            modifier = Modifier
                .size(width = 104.dp, height = 132.dp)
                .graphicsLayer {
                    rotationZ = 12f - float * 3f
                    translationX = 46.dp.toPx()
                    translationY = (10f - float * 8f).dp.toPx()
                }
                .shadow(8.dp, paperShape, ambientColor = accentB.lightSolid.copy(alpha = 0.4f), spotColor = accentB.lightSolid.copy(alpha = 0.4f))
                .clip(paperShape)
                .background(
                    Brush.linearGradient(
                        if (colors.isDark) listOf(accentB.darkStart, accentB.darkEnd)
                        else listOf(accentB.lightStart, accentB.lightEnd)
                    )
                )
        )
        // Front card
        Box(
            modifier = Modifier
                .size(width = 112.dp, height = 140.dp)
                .graphicsLayer {
                    rotationZ = -2f + float * 1.4f
                    translationY = (-6f - float * 8f).dp.toPx()
                }
                .shadow(16.dp, paperShape, ambientColor = accentC.lightSolid.copy(alpha = 0.45f), spotColor = accentC.lightSolid.copy(alpha = 0.45f))
                .clip(paperShape)
                .background(
                    Brush.linearGradient(
                        if (colors.isDark) listOf(accentC.darkStart, accentC.darkEnd)
                        else listOf(accentC.lightStart, accentC.lightEnd)
                    )
                ),
            contentAlignment = Alignment.Center,
        ) {
            val ink = if (colors.isDark) colors.onBackground else Color(0xFF1D1713)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
            ) {
                Text(
                    text = "Aa",
                    style = NotesType.displayMedium.copy(
                        fontStyle = FontStyle.Italic,
                        fontSize = 40.sp,
                        color = ink.copy(alpha = 0.9f),
                    ),
                )
                Spacer(Modifier.height(12.dp))
                Box(
                    Modifier
                        .fillMaxWidth(0.86f)
                        .height(4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(ink.copy(alpha = 0.24f))
                )
                Spacer(Modifier.height(8.dp))
                Box(
                    Modifier
                        .fillMaxWidth(0.62f)
                        .height(4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(ink.copy(alpha = 0.16f))
                )
            }
        }
        // Sparkles
        val solidA = if (colors.isDark) accentA.darkSolid else accentA.lightSolid
        val solidB = if (colors.isDark) accentB.darkSolid else accentB.lightSolid
        Box(
            modifier = Modifier
                .size(10.dp)
                .graphicsLayer {
                    translationX = 84.dp.toPx()
                    translationY = (-64f - float * 6f).dp.toPx()
                    alpha = 0.55f + float * 0.45f
                }
                .clip(CircleShape)
                .background(solidA)
        )
        Box(
            modifier = Modifier
                .size(6.dp)
                .graphicsLayer {
                    translationX = -90.dp.toPx()
                    translationY = (-48f + float * 5f).dp.toPx()
                    alpha = 0.9f - float * 0.5f
                }
                .clip(CircleShape)
                .background(solidB)
        )
        Box(
            modifier = Modifier
                .size(5.dp)
                .graphicsLayer {
                    translationX = -74.dp.toPx()
                    translationY = (72f - float * 4f).dp.toPx()
                    alpha = 0.5f + float * 0.4f
                }
                .clip(CircleShape)
                .background(solidA.copy(alpha = 0.7f))
        )
    }
}
