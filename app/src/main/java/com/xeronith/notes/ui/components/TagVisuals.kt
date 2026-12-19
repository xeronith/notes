package com.xeronith.notes.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xeronith.notes.data.TagEntity
import com.xeronith.notes.ui.theme.LocalNotesColors
import com.xeronith.notes.ui.theme.NotesType
import com.xeronith.notes.ui.theme.accentFor
import com.xeronith.notes.ui.theme.readableContent
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

const val TAG_SHAPE_COUNT = 6
val TAG_SHAPE_NAMES = listOf("Circle", "Square", "Triangle", "Diamond", "Hexagon", "Star")

private fun DrawScope.drawShape(shapeIndex: Int, s: Float, color: Color, stroke: Boolean) {
    val inset = s * 0.09f
    val center = Offset(s / 2f, s / 2f)
    val path = Path()
    when (((shapeIndex % TAG_SHAPE_COUNT) + TAG_SHAPE_COUNT) % TAG_SHAPE_COUNT) {
        0 -> {
            if (stroke) {
                drawCircle(color, radius = s / 2f - inset - 1.5f, center = center, style = Stroke(width = 2.2f))
            } else {
                drawCircle(color, radius = s / 2f - inset, center = center)
            }
            return
        }
        1 -> {
            val side = s - inset * 2f
            val topLeft = Offset(inset, inset)
            val corner = CornerRadius(side * 0.22f, side * 0.22f)
            if (stroke) {
                drawRoundRect(color, topLeft, Size(side, side), corner, style = Stroke(width = 2.2f))
            } else {
                drawRoundRect(color, topLeft, Size(side, side), corner)
            }
            return
        }
        2 -> {
            path.moveTo(center.x, inset)
            path.lineTo(s - inset, s - inset)
            path.lineTo(inset, s - inset)
            path.close()
        }
        3 -> {
            path.moveTo(center.x, inset)
            path.lineTo(s - inset, center.y)
            path.lineTo(center.x, s - inset)
            path.lineTo(inset, center.y)
            path.close()
        }
        4 -> {
            val radius = s / 2f - inset
            for (i in 0 until 6) {
                val angle = (-90.0 + 60.0 * i) * PI / 180.0
                val x = center.x + (radius * cos(angle)).toFloat()
                val y = center.y + (radius * sin(angle)).toFloat()
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
        }
        else -> {
            val outer = s / 2f - inset
            val inner = outer * 0.46f
            for (i in 0 until 10) {
                val angle = (-90.0 + 36.0 * i) * PI / 180.0
                val r = if (i % 2 == 0) outer else inner
                val x = center.x + (r * cos(angle)).toFloat()
                val y = center.y + (r * sin(angle)).toFloat()
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
        }
    }
    if (stroke) {
        drawPath(path, color, style = Stroke(width = 2.2f))
    } else {
        drawPath(path, color)
    }
}

/** Draws one of the hand-built tag shapes. */
@Composable
fun TagGlyph(
    shapeIndex: Int,
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 12.dp,
    stroke: Boolean = false,
) {
    Canvas(modifier.size(size)) {
        drawShape(shapeIndex, this.size.minDimension, color, stroke)
    }
}

@Composable
fun TagChip(
    tag: TagEntity,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onRemove: (() -> Unit)? = null,
) {
    val colors = LocalNotesColors.current
    val accent = accentFor(tag.colorIndex)
    val solid = if (colors.isDark) accent.darkSolid else accent.lightSolid

    val bg by animateColorAsState(
        targetValue = if (selected) solid else colors.glass,
        animationSpec = tween(260),
        label = "tagBg",
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) solid.readableContent() else colors.onBackground.copy(alpha = 0.86f),
        animationSpec = tween(260),
        label = "tagFg",
    )
    val glyphColor by animateColorAsState(
        targetValue = if (selected) solid.readableContent() else solid,
        animationSpec = tween(260),
        label = "tagGlyph",
    )

    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 650f),
        label = "tagScale",
    )
    val shape = RoundedCornerShape(50)

    Row(
        modifier = modifier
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
            .padding(
                start = 12.dp,
                end = if (onRemove != null) 7.dp else 13.dp,
                top = 8.dp,
                bottom = 8.dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TagGlyph(tag.shapeIndex, glyphColor, size = 11.dp)
        Spacer(Modifier.width(7.dp))
        Text(
            text = tag.name,
            style = NotesType.label.copy(fontSize = 12.5.sp, color = contentColor),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (onRemove != null) {
            Spacer(Modifier.width(3.dp))
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onRemove),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Remove tag",
                    tint = contentColor.copy(alpha = 0.72f),
                    modifier = Modifier.size(13.dp),
                )
            }
        }
    }
}

/** Round colour picker swatch used for both note washes and tag colours. */
@Composable
fun ColorSwatch(
    brush: Brush,
    ringColor: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 32.dp,
    ringGap: Dp = 5.dp,
    checkTint: Color = Color.White,
) {
    val colors = LocalNotesColors.current
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.1f else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 520f),
        label = "swatchScale",
    )
    val ringAlpha by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = tween(220),
        label = "swatchRing",
    )
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.9f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 650f),
        label = "swatchPress",
    )

    Box(
        modifier = modifier
            .size(size + ringGap * 2)
            .graphicsLayer {
                scaleX = scale * pressScale
                scaleY = scale * pressScale
            }
            .clip(CircleShape)
            .clickable(interactionSource = interaction, indication = null, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .size(size + ringGap * 1.8f)
                .border(2.dp, ringColor.copy(alpha = ringAlpha), CircleShape)
        )
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(brush),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = checkTint,
                    modifier = Modifier.size(size * 0.46f),
                )
            }
        }
    }
}

/** Shape picker swatch for the tag creator. */
@Composable
fun ShapeSwatch(
    shapeIndex: Int,
    color: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalNotesColors.current
    val bg by animateColorAsState(
        targetValue = if (selected) color else colors.glass,
        animationSpec = tween(240),
        label = "shapeBg",
    )
    val glyph by animateColorAsState(
        targetValue = if (selected) color.readableContent() else colors.onBackground.copy(alpha = 0.62f),
        animationSpec = tween(240),
        label = "shapeGlyph",
    )
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.08f else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 520f),
        label = "shapeScale",
    )
    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier = modifier
            .size(44.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(bg, shape)
            .border(1.dp, if (selected) Color.Transparent else colors.glassBorder, shape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        TagGlyph(shapeIndex, glyph, size = 18.dp)
    }
}
