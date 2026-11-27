package com.dndcompanion.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable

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

    CompositionLocalProvider(LocalDndExtendedColors provides extendedColors) {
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
}
