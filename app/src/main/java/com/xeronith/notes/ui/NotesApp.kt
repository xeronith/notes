package com.xeronith.notes.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.xeronith.notes.ui.screens.EditorScreen
import com.xeronith.notes.ui.screens.HomeScreen

@Composable
fun NotesApp(viewModel: NotesViewModel = viewModel()) {
    val screen by viewModel.screen.collectAsStateWithLifecycle()

    AnimatedContent(
        targetState = screen,
        transitionSpec = {
            val toEditor = targetState is Screen.Editor
            if (toEditor) {
                (
                    fadeIn(tween(340)) +
                        scaleIn(
                            initialScale = 0.9f,
                            animationSpec = spring(dampingRatio = 0.86f, stiffness = 320f),
                        ) +
                        slideInHorizontally(tween(380)) { it / 4 }
                    ).togetherWith(
                    fadeOut(tween(200)) + scaleOut(targetScale = 0.95f, animationSpec = tween(240))
                )
            } else {
                (
                    fadeIn(tween(280)) +
                        scaleIn(
                            initialScale = 0.96f,
                            animationSpec = spring(dampingRatio = 0.9f, stiffness = 300f),
                        )
                    ).togetherWith(
                    fadeOut(tween(220)) +
                        scaleOut(targetScale = 1.06f, animationSpec = tween(320)) +
                        slideOutHorizontally(tween(320)) { it / 5 }
                )
            }
        },
        label = "screenTransition",
    ) { target ->
        when (target) {
            is Screen.Home -> HomeScreen(viewModel)
            is Screen.Editor -> EditorScreen(viewModel, target.noteId)
        }
    }
}
