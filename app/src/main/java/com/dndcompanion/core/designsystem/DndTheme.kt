package com.dndcompanion.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val LocalDndIsDark = staticCompositionLocalOf { false }
val LocalDndThemeMode = compositionLocalOf { DndThemeMode.SYSTEM }

enum class DndThemeMode {
    SYSTEM,
    DARK,
    LIGHT,
}

@Composable
fun DndTheme(
    themeMode: DndThemeMode = DndThemeMode.SYSTEM,
    content: @Composable () -> Unit,
) {
    val isDark = when (themeMode) {
        DndThemeMode.SYSTEM -> isSystemInDarkTheme()
        DndThemeMode.DARK -> true
        DndThemeMode.LIGHT -> false
    }

    val colorScheme = if (isDark) DndDarkColorScheme else DndLightColorScheme
    val extendedColors = if (isDark) DndDarkExtendedColors else DndLightExtendedColors

    CompositionLocalProvider(
        LocalDndExtendedColors provides extendedColors,
        LocalDndIsDark provides isDark,
        LocalDndThemeMode provides themeMode,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = DndTypography,
            shapes = DndShapes,
            content = content,
        )
    }
}

object DndThemeTokens {
    val extendedColors: DndExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalDndExtendedColors.current

    val isDark: Boolean
        @Composable
        @ReadOnlyComposable
        get() = LocalDndIsDark.current

    val themeMode: DndThemeMode
        @Composable
        @ReadOnlyComposable
        get() = LocalDndThemeMode.current

    /**
     * Resolves a hero's cosmetic portrait frame trim (`brass` | `verdigris` | `ochre`) to a semantic theme color.
     */
    @Composable
    @ReadOnlyComposable
    fun crestTrimColor(trim: String): Color = when (trim.lowercase().trim()) {
        "verdigris" -> MaterialTheme.colorScheme.secondary
        "ochre" -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.primary
    }

    fun crestTrimLabel(trim: String): String = when (trim.lowercase().trim()) {
        "verdigris" -> "Verdigris Frame"
        "ochre" -> "Ochre Frame"
        else -> "Brass Frame"
    }
}
