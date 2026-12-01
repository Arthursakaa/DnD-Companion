package com.dndcompanion.core.designsystem

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Canonical Dual-Theme Palette — Design v0.4
 * Dark: Warm Obsidian & Burnished Brass
 * Light: Illuminated Vellum & Bronze
 * Source of truth: docs/design/design.md & docs/design/compose-handoff.md
 */
val DndDarkColorScheme = darkColorScheme(
    background = Color(0xFF12100E),
    onBackground = Color(0xFFF2EAE0),
    surface = Color(0xFF1A1714),
    onSurface = Color(0xFFF2EAE0),
    surfaceVariant = Color(0xFF25201B),
    onSurfaceVariant = Color(0xFFBDB2A3),
    surfaceContainerLowest = Color(0xFF12100E),
    surfaceContainerLow = Color(0xFF201C18),
    surfaceContainer = Color(0xFF25201B),
    surfaceContainerHigh = Color(0xFF2F2922),
    surfaceContainerHighest = Color(0xFF383129),
    primary = Color(0xFFD4A853),
    onPrimary = Color(0xFF1D1405),
    primaryContainer = Color(0xFF3D2E14),
    onPrimaryContainer = Color(0xFFF7DFA8),
    secondary = Color(0xFF68A88B),
    onSecondary = Color(0xFF072116),
    secondaryContainer = Color(0xFF1B3529),
    onSecondaryContainer = Color(0xFFC3E8D5),
    tertiary = Color(0xFFD9935B),
    onTertiary = Color(0xFF241103),
    tertiaryContainer = Color(0xFF422612),
    onTertiaryContainer = Color(0xFFFAD8BC),
    outline = Color(0xFF877764),
    outlineVariant = Color(0xFF3D342A),
    error = Color(0xFFE67777),
    onError = Color(0xFF3B0909),
    errorContainer = Color(0xFF591D1D),
    onErrorContainer = Color(0xFFFAD6D6),
)

val DndLightColorScheme = lightColorScheme(
    background = Color(0xFFF3ECE0),
    onBackground = Color(0xFF1E1812),
    surface = Color(0xFFFAF6EE),
    onSurface = Color(0xFF1E1812),
    surfaceVariant = Color(0xFFEBE1CE),
    onSurfaceVariant = Color(0xFF5C5245),
    surfaceContainerLowest = Color(0xFFFAF6EE),
    surfaceContainerLow = Color(0xFFF2EBD9),
    surfaceContainer = Color(0xFFEBE1CE),
    surfaceContainerHigh = Color(0xFFE0D3BC),
    surfaceContainerHighest = Color(0xFFD6C6AA),
    primary = Color(0xFF7A5412),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFF2DFB8),
    onPrimaryContainer = Color(0xFF332205),
    secondary = Color(0xFF1F6347),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD2E8DC),
    onSecondaryContainer = Color(0xFF0B3624),
    tertiary = Color(0xFF8F4A18),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFF5DEC9),
    onTertiaryContainer = Color(0xFF3D1C04),
    outline = Color(0xFF7A6D5D),
    outlineVariant = Color(0xFFCEC1AA),
    error = Color(0xFF9E2A2B),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFF7D7D7),
    onErrorContainer = Color(0xFF470909),
)

@Immutable
data class DndExtendedColors(
    val hpHealthy: Color,
    val hpBloodied: Color,
    val hpCritical: Color,
    val info: Color,
    val infoContainer: Color,
    val alcoveBackdrop: Color,
    val bevelSpecular: Color,
)

val DndDarkExtendedColors = DndExtendedColors(
    hpHealthy = Color(0xFF5FA876),
    hpBloodied = Color(0xFFD6943A),
    hpCritical = Color(0xFFE67777),
    info = Color(0xFF73A2C7),
    infoContainer = Color(0xFF1E2C3A),
    alcoveBackdrop = Color(0xFF171411),
    bevelSpecular = Color(0x59FFF3D1), // #FFF3D1 at 0.35f alpha
)

val DndLightExtendedColors = DndExtendedColors(
    hpHealthy = Color(0xFF1D613B),
    hpBloodied = Color(0xFF824906),
    hpCritical = Color(0xFF9E2A2B),
    info = Color(0xFF2B5B84),
    infoContainer = Color(0xFFDCE8F2),
    alcoveBackdrop = Color(0xFFE5DCC7),
    bevelSpecular = Color(0x59FFF3D1),
)

val LocalDndExtendedColors = staticCompositionLocalOf { DndDarkExtendedColors }
