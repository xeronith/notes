package com.xeronith.notes.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.xeronith.notes.R

@OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)
private fun manrope(weight: Int): Font = Font(
    resId = R.font.manrope_variable,
    weight = FontWeight(weight),
    style = FontStyle.Normal,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight)),
)

val InstrumentSerif = FontFamily(
    Font(R.font.instrument_serif_regular, FontWeight.Normal, FontStyle.Normal),
    Font(R.font.instrument_serif_italic, FontWeight.Normal, FontStyle.Italic),
)

val Manrope = FontFamily(
    manrope(400),
    manrope(500),
    manrope(600),
    manrope(700),
    manrope(800),
)

/** Editorial type scale: high-contrast serif for voice, geometric sans for utility. */
object NotesType {
    val displayXL = TextStyle(
        fontFamily = InstrumentSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 46.sp,
        lineHeight = 48.sp,
        letterSpacing = (-0.4).sp,
    )
    val displayLarge = TextStyle(
        fontFamily = InstrumentSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 38.sp,
        lineHeight = 40.sp,
        letterSpacing = (-0.3).sp,
    )
    val displayMedium = TextStyle(
        fontFamily = InstrumentSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 33.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.2).sp,
    )
    val headline = TextStyle(
        fontFamily = InstrumentSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 23.sp,
        lineHeight = 26.sp,
        letterSpacing = 0.sp,
    )
    val headlineSmall = TextStyle(
        fontFamily = InstrumentSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 20.sp,
        lineHeight = 24.sp,
    )
    val italicSubtitle = TextStyle(
        fontFamily = InstrumentSerif,
        fontStyle = FontStyle.Italic,
        fontWeight = FontWeight.Normal,
        fontSize = 17.sp,
        lineHeight = 23.sp,
    )
    val italicPlaceholder = TextStyle(
        fontFamily = InstrumentSerif,
        fontStyle = FontStyle.Italic,
        fontWeight = FontWeight.Normal,
        fontSize = 22.sp,
        lineHeight = 28.sp,
    )
    val overline = TextStyle(
        fontFamily = Manrope,
        fontWeight = FontWeight.Bold,
        fontSize = 10.5.sp,
        lineHeight = 14.sp,
        letterSpacing = 1.7.sp,
    )
    val body = TextStyle(
        fontFamily = Manrope,
        fontWeight = FontWeight.Normal,
        fontSize = 16.5.sp,
        lineHeight = 27.sp,
        letterSpacing = 0.05.sp,
    )
    val bodyMedium = TextStyle(
        fontFamily = Manrope,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 21.sp,
        letterSpacing = 0.05.sp,
    )
    val preview = TextStyle(
        fontFamily = Manrope,
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.05.sp,
    )
    val label = TextStyle(
        fontFamily = Manrope,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp,
    )
    val labelSmall = TextStyle(
        fontFamily = Manrope,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.6.sp,
    )
}

val AppTypography = Typography(
    displayLarge = NotesType.displayXL,
    displayMedium = NotesType.displayLarge,
    displaySmall = NotesType.displayMedium,
    headlineLarge = NotesType.displayLarge,
    headlineMedium = NotesType.headline,
    headlineSmall = NotesType.headlineSmall,
    titleLarge = NotesType.headline,
    titleMedium = NotesType.label.copy(fontSize = 15.sp),
    titleSmall = NotesType.label,
    bodyLarge = NotesType.body.copy(fontSize = 15.sp, lineHeight = 23.sp),
    bodyMedium = NotesType.bodyMedium,
    bodySmall = NotesType.preview.copy(fontSize = 12.sp, lineHeight = 17.sp),
    labelLarge = NotesType.label,
    labelMedium = NotesType.labelSmall,
    labelSmall = NotesType.overline.copy(fontSize = 10.sp, letterSpacing = 1.2.sp),
)
