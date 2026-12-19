package com.xeronith.notes.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import com.xeronith.notes.ui.theme.LocalNotesColors
import com.xeronith.notes.ui.theme.accentFor

/**
 * A living backdrop: slow drifting fields of colour that breathe behind the whole app.
 * Works on every API level because it draws soft radial gradients instead of relying on blur.
 */
@Composable
fun AuroraBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = LocalNotesColors.current
    val dark = colors.isDark

    val violet = if (dark) Color(0xFF8B5CF6) else Color(0xFFFFC9B3)
    val teal = if (dark) Color(0xFF14B8A6) else Color(0xFFBFE9E4)
    val ember = if (dark) Color(0xFFFF6A45) else Color(0xFFD9CCFF)

    val alphaViolet = if (dark) 0.30f else 0.72f
    val alphaTeal = if (dark) 0.22f else 0.62f
    val alphaEmber = if (dark) 0.20f else 0.55f

    val transition = rememberInfiniteTransition(label = "aurora")
    val driftA by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(21_000, easing = LinearEasing), RepeatMode.Reverse),
        label = "driftA",
    )
    val driftB by transition.animateFloat(
        initialValue = 1f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(27_000, easing = LinearEasing), RepeatMode.Reverse),
        label = "driftB",
    )
    val driftC by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(17_000, easing = LinearEasing), RepeatMode.Reverse),
        label = "driftC",
    )

    Box(modifier.background(colors.background)) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(violet.copy(alpha = alphaViolet), Color.Transparent),
                    center = Offset(w * (0.9f - 0.25f * driftA), h * (0.02f + 0.1f * driftA)),
                    radius = w * 0.95f,
                )
            )
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(teal.copy(alpha = alphaTeal), Color.Transparent),
                    center = Offset(w * (0.05f + 0.25f * driftB), h * (0.48f - 0.12f * driftB)),
                    radius = w * 0.9f,
                )
            )
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(ember.copy(alpha = alphaEmber), Color.Transparent),
                    center = Offset(w * (0.75f - 0.3f * driftC), h * (0.95f + 0.05f * driftC)),
                    radius = w * 0.95f,
                )
            )
        }
        content()
    }
}

/**
 * The editor backdrop, painted from the note's accent so every note has its own weather.
 */
@Composable
fun AccentBackground(
    colorIndex: Int,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = LocalNotesColors.current
    val accent = accentFor(colorIndex)
    val dark = colors.isDark

    val top by animateColorAsState(
        targetValue = if (dark) accent.darkStart else accent.lightStart,
        animationSpec = tween(650),
        label = "editorTop",
    )
    val bottom by animateColorAsState(
        targetValue = if (dark) accent.darkEnd else accent.lightEnd,
        animationSpec = tween(650),
        label = "editorBottom",
    )
    val base = colors.background
    val glow by animateColorAsState(
        targetValue = (if (dark) accent.darkSolid else accent.lightSolid)
            .copy(alpha = if (dark) 0.22f else 0.28f),
        animationSpec = tween(650),
        label = "editorGlow",
    )

    val transition = rememberInfiniteTransition(label = "editor-bg")
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(16_000, easing = LinearEasing), RepeatMode.Reverse),
        label = "drift",
    )
    val driftFar by transition.animateFloat(
        initialValue = 1f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(23_000, easing = LinearEasing), RepeatMode.Reverse),
        label = "driftFar",
    )

    Box(
        modifier.background(
            Brush.verticalGradient(
                listOf(
                    top,
                    lerp(top, base, 0.55f),
                    lerp(bottom, base, 0.2f),
                )
            )
        )
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(glow, Color.Transparent),
                    center = Offset(w * (0.15f + 0.7f * drift), h * (0.08f + 0.12f * driftFar)),
                    radius = w * 0.95f,
                )
            )
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(glow.copy(alpha = glow.alpha * 0.7f), Color.Transparent),
                    center = Offset(w * (0.9f - 0.7f * driftFar), h * (0.82f + 0.1f * drift)),
                    radius = w * 0.9f,
                )
            )
        }
        content()
    }
}
