package com.dndcompanion.core.designsystem

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.dndcompanion.R

val CinzelFontFamily = FontFamily(
    Font(R.font.cinzel_semibold, FontWeight.SemiBold),
)

val AlegreyaSansFontFamily = FontFamily(
    Font(R.font.alegreya_sans_regular, FontWeight.Normal),
    Font(R.font.alegreya_sans_medium, FontWeight.Medium),
    Font(R.font.alegreya_sans_bold, FontWeight.Bold),
)

/**
 * Canonical Design v0.4 Typography with Phase 2 >= 11–12.sp readability floor
 * and mandatory tabular lining numerals ("tnum, lnum") for combat stats.
 */
object DndTextStyles {
    val displayHero = TextStyle(
        fontFamily = CinzelFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.4.sp,
    )

    val titleBar = TextStyle(
        fontFamily = AlegreyaSansFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 17.sp,
        lineHeight = 22.sp,
    )

    val sectionHeader = TextStyle(
        fontFamily = AlegreyaSansFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 12.5.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.6.sp,
    )

    val statValue = TextStyle(
        fontFamily = AlegreyaSansFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 24.sp,
        fontFeatureSettings = "tnum, lnum",
    )

    val statCompact = TextStyle(
        fontFamily = AlegreyaSansFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        lineHeight = 18.sp,
        fontFeatureSettings = "tnum, lnum",
    )

    val body = TextStyle(
        fontFamily = AlegreyaSansFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
    )

    val label = TextStyle(
        fontFamily = AlegreyaSansFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    )
}

val DndTypography = Typography(
    displaySmall = DndTextStyles.displayHero,
    headlineSmall = DndTextStyles.displayHero,
    titleLarge = DndTextStyles.titleBar,
    titleMedium = DndTextStyles.titleBar.copy(fontSize = 16.sp, lineHeight = 22.sp),
    titleSmall = DndTextStyles.sectionHeader,
    bodyLarge = DndTextStyles.body,
    bodyMedium = DndTextStyles.body.copy(fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = DndTextStyles.body.copy(fontSize = 12.5.sp, lineHeight = 18.sp),
    labelLarge = DndTextStyles.label.copy(fontWeight = FontWeight.Bold, fontSize = 14.sp, lineHeight = 18.sp),
    labelMedium = DndTextStyles.label,
    labelSmall = DndTextStyles.label.copy(fontSize = 11.sp, lineHeight = 14.sp),
)
