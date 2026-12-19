package com.xeronith.notes.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

/**
 * A note (and tag) accent. Each accent carries a soft pastel wash for light mode,
 * a deep jewel wash for dark mode, and a vivid solid used for tags, icons and FABs.
 */
data class NoteAccent(
    val name: String,
    val lightStart: Color,
    val lightEnd: Color,
    val darkStart: Color,
    val darkEnd: Color,
    val lightSolid: Color,
    val darkSolid: Color,
)

val NoteAccents: List<NoteAccent> = listOf(
    NoteAccent(
        name = "Ember",
        lightStart = Color(0xFFFFE7DC), lightEnd = Color(0xFFFFCBB6),
        darkStart = Color(0xFF3B2019), darkEnd = Color(0xFF231310),
        lightSolid = Color(0xFFF0603A), darkSolid = Color(0xFFFF8A65),
    ),
    NoteAccent(
        name = "Amber",
        lightStart = Color(0xFFFFF1CC), lightEnd = Color(0xFFFFD98A),
        darkStart = Color(0xFF352910), darkEnd = Color(0xFF211A0B),
        lightSolid = Color(0xFFD99212), darkSolid = Color(0xFFF7C15C),
    ),
    NoteAccent(
        name = "Sage",
        lightStart = Color(0xFFE4F3E5), lightEnd = Color(0xFFBFE4C4),
        darkStart = Color(0xFF15291D), darkEnd = Color(0xFF0D1A13),
        lightSolid = Color(0xFF34915B), darkSolid = Color(0xFF6BC98C),
    ),
    NoteAccent(
        name = "Lagoon",
        lightStart = Color(0xFFD8F5F1), lightEnd = Color(0xFFA8E9E0),
        darkStart = Color(0xFF0F2729), darkEnd = Color(0xFF0A1A1B),
        lightSolid = Color(0xFF17968F), darkSolid = Color(0xFF45C9C1),
    ),
    NoteAccent(
        name = "Sky",
        lightStart = Color(0xFFDDEBFF), lightEnd = Color(0xFFB6D5FF),
        darkStart = Color(0xFF14243B), darkEnd = Color(0xFF0C1726),
        lightSolid = Color(0xFF2F7BE0), darkSolid = Color(0xFF6BA8F8),
    ),
    NoteAccent(
        name = "Indigo",
        lightStart = Color(0xFFE4E5FF), lightEnd = Color(0xFFC2C5FF),
        darkStart = Color(0xFF1B1D3C), darkEnd = Color(0xFF111227),
        lightSolid = Color(0xFF555AE0), darkSolid = Color(0xFF8B8FF5),
    ),
    NoteAccent(
        name = "Violet",
        lightStart = Color(0xFFF1E1FF), lightEnd = Color(0xFFDCC3FF),
        darkStart = Color(0xFF281A38), darkEnd = Color(0xFF191024),
        lightSolid = Color(0xFF9C52E8), darkSolid = Color(0xFFC08DF8),
    ),
    NoteAccent(
        name = "Rose",
        lightStart = Color(0xFFFFE2EC), lightEnd = Color(0xFFFFC4D7),
        darkStart = Color(0xFF371825), darkEnd = Color(0xFF23101B),
        lightSolid = Color(0xFFE14E82), darkSolid = Color(0xFFF58BB0),
    ),
    NoteAccent(
        name = "Stone",
        lightStart = Color(0xFFF2EFEA), lightEnd = Color(0xFFE4DED5),
        darkStart = Color(0xFF1E1F24), darkEnd = Color(0xFF15161B),
        lightSolid = Color(0xFF6E6A63), darkSolid = Color(0xFFA5A29C),
    ),
)

fun accentFor(index: Int): NoteAccent = NoteAccents[index.coerceIn(0, NoteAccents.lastIndex)]

/** Picks ink or cream text depending on the underlying color's brightness. */
fun Color.readableContent(): Color =
    if (luminance() > 0.42f) Color(0xFF1D1713) else Color(0xFFFFFBF6)
