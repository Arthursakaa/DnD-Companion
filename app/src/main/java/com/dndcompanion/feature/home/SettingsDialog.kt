package com.dndcompanion.feature.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.dndcompanion.R
import com.dndcompanion.core.audio.DndSfx
import com.dndcompanion.core.audio.LocalDndSoundManager
import com.dndcompanion.core.designsystem.BevelPrimaryButton
import com.dndcompanion.core.designsystem.DndDimens
import com.dndcompanion.core.designsystem.DndSectionHeader
import com.dndcompanion.core.designsystem.DndTextStyles
import com.dndcompanion.core.designsystem.DndThemeMode
import com.dndcompanion.core.designsystem.DndThemeTokens

/**
 * SCR-G08 — RPG Tabletop Settings, Visual Theme Swatches, Sound Controls & Collapsible Licenses.
 * Keeps mandatory SRD 5.2.1 (CC BY 4.0), Game-Icons.net (CC BY 3.0), and Kenney (CC0 1.0) notices accessible
 * while presenting a warm, game-native player interface.
 */
@Composable
fun SettingsDialog(
    displayName: String,
    email: String,
    themeMode: DndThemeMode,
    onSelectTheme: (DndThemeMode) -> Unit,
    onToggleSoundEffects: (Boolean) -> Unit = {},
    onSignOut: () -> Unit,
    onDismiss: () -> Unit,
) {
    val isDark = DndThemeTokens.isDark
    val soundManager = LocalDndSoundManager.current
    var soundEnabled by remember(soundManager?.isEnabled) {
        mutableStateOf(soundManager?.isEnabled ?: true)
    }
    var showLicenses by rememberSaveable { mutableStateOf(false) }

    val surfaceColor = MaterialTheme.colorScheme.surface
    val cardColor = MaterialTheme.colorScheme.surfaceContainer
    val headerArt = if (isDark) R.drawable.ui_banner_home_tavern else R.drawable.ui_banner_home_tavern_vellum
    val sealRes = if (isDark) R.drawable.ui_seal_d20_brass else R.drawable.ui_seal_d20_bronze

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = surfaceColor,
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)),
            shadowElevation = 16.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 24.dp)
                .widthIn(max = 520.dp),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // 1. ILLUSTRATED RPG SETTINGS HEADER
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(86.dp),
                ) {
                    Image(
                        painter = painterResource(id = headerArt),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        alpha = if (isDark) 0.65f else 0.92f,
                        modifier = Modifier.matchParentSize(),
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    0.0f to surfaceColor.copy(alpha = if (isDark) 0.92f else 0.92f),
                                    0.60f to surfaceColor.copy(alpha = if (isDark) 0.68f else 0.55f),
                                    1.0f to surfaceColor.copy(alpha = if (isDark) 0.25f else 0.12f),
                                ),
                            ),
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = DndDimens.lg),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
                    ) {
                        Image(
                            painter = painterResource(id = sealRes),
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(36.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "TABLETOP SETTINGS",
                                style = DndTextStyles.titleBar,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "Customize your look & table audio",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Surface(
                            onClick = {
                                soundManager?.play(DndSfx.UI_CLICK)
                                onDismiss()
                            },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.90f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)),
                            modifier = Modifier.size(36.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Close",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                    )
                }

                // 2. SCROLLABLE BODY
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(DndDimens.lg),
                    verticalArrangement = Arrangement.spacedBy(DndDimens.md),
                ) {
                    // ADVENTURER PROFILE CARD
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = cardColor,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(DndDimens.md),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)),
                                modifier = Modifier.size(44.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_gi_helmet),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = displayName.ifBlank { "Adventurer" },
                                    style = DndTextStyles.titleBar,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = email.ifBlank { "Tabletop Preview Mode" },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.secondaryContainer,
                            ) {
                                Text(
                                    text = "5e · 2024",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                )
                            }
                        }
                    }

                    // VISUAL THEME SWATCH CARDS
                    Column(verticalArrangement = Arrangement.spacedBy(DndDimens.xs)) {
                        DndSectionHeader("TABLETOP THEME")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
                        ) {
                            ThemeSwatchCard(
                                title = "Auto",
                                subtitle = "Device",
                                selected = themeMode == DndThemeMode.SYSTEM,
                                swatchPrimary = Color(0xFF2B2520),
                                swatchSecondary = Color(0xFFF3ECE0),
                                onClick = {
                                    soundManager?.play(DndSfx.UI_CLICK)
                                    onSelectTheme(DndThemeMode.SYSTEM)
                                },
                                modifier = Modifier.weight(1f),
                            )
                            ThemeSwatchCard(
                                title = "Obsidian",
                                subtitle = "Dark Tavern",
                                selected = themeMode == DndThemeMode.DARK,
                                swatchPrimary = Color(0xFF171411),
                                swatchSecondary = Color(0xFFD4A359),
                                onClick = {
                                    soundManager?.play(DndSfx.UI_CLICK)
                                    onSelectTheme(DndThemeMode.DARK)
                                },
                                modifier = Modifier.weight(1f),
                            )
                            ThemeSwatchCard(
                                title = "Vellum",
                                subtitle = "Parchment",
                                selected = themeMode == DndThemeMode.LIGHT,
                                swatchPrimary = Color(0xFFF4EDE0),
                                swatchSecondary = Color(0xFF9A6B2F),
                                onClick = {
                                    soundManager?.play(DndSfx.UI_CLICK)
                                    onSelectTheme(DndThemeMode.LIGHT)
                                },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }

                    // SOUND & TABLETOP AUDIO CARD
                    Column(verticalArrangement = Arrangement.spacedBy(DndDimens.xs)) {
                        DndSectionHeader("AUDIO & FEEDBACK")
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = cardColor,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(DndDimens.md),
                                verticalArrangement = Arrangement.spacedBy(DndDimens.sm),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
                                    ) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.ic_gi_rolling_dices),
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp),
                                        )
                                        Column {
                                            Text(
                                                text = "Tabletop Sound Effects",
                                                style = MaterialTheme.typography.titleSmall,
                                            )
                                            Text(
                                                text = "Dice rattle, gear clink, potions & page flips",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                    Switch(
                                        checked = soundEnabled,
                                        onCheckedChange = { checked ->
                                            soundEnabled = checked
                                            soundManager?.isEnabled = checked
                                            onToggleSoundEffects(checked)
                                            if (checked) {
                                                soundManager?.play(DndSfx.DICE_ROLL)
                                            }
                                        },
                                    )
                                }

                                if (soundEnabled) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(DndDimens.xs),
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        SoundPreviewChip(
                                            label = "Test Dice",
                                            iconRes = R.drawable.ic_gi_dice_twenty_faces_twenty,
                                            onClick = { soundManager?.play(DndSfx.DICE_ROLL) },
                                            modifier = Modifier.weight(1f),
                                        )
                                        SoundPreviewChip(
                                            label = "Test Crit",
                                            iconRes = R.drawable.ic_gi_sparkles,
                                            onClick = { soundManager?.play(DndSfx.CRIT_NAT20) },
                                            modifier = Modifier.weight(1f),
                                        )
                                        SoundPreviewChip(
                                            label = "Test Equip",
                                            iconRes = R.drawable.ic_gi_broadsword,
                                            onClick = { soundManager?.play(DndSfx.EQUIP_WEAPON) },
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // COLLAPSIBLE CREDITS & OPEN LICENSES
                    Surface(
                        onClick = {
                            soundManager?.play(DndSfx.UI_CLICK)
                            showLicenses = !showLicenses
                        },
                        shape = MaterialTheme.shapes.medium,
                        color = cardColor,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(DndDimens.md),
                            verticalArrangement = Arrangement.spacedBy(DndDimens.xs),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Credits & Open Rules License",
                                        style = MaterialTheme.typography.titleSmall,
                                    )
                                    Text(
                                        text = "SRD 5.2.1 (CC BY 4.0) · Game-Icons · Kenney Audio",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Icon(
                                    imageVector = if (showLicenses) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                    contentDescription = "Toggle Licenses",
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            }
                            AnimatedVisibility(visible = showLicenses) {
                                Column(
                                    modifier = Modifier.padding(top = 6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = "This work includes material from the System Reference Document 5.2.1 (\"SRD 5.2.1\") by Wizards of the Coast LLC, available at https://www.dndbeyond.com/srd. The SRD 5.2.1 is licensed under the Creative Commons Attribution 4.0 International License (CC BY 4.0).",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = "Icons: Game-Icons.net (CC BY 3.0) · UI Ornaments & RPG/Casino Audio: Kenney (CC0 1.0) · Fonts: Cinzel & Alegreya Sans (SIL OFL 1.1).",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }

                    // 3. FOOTER ACTIONS
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedButton(
                            onClick = onSignOut,
                            shape = MaterialTheme.shapes.small,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = DndDimens.minTouchTarget),
                        ) {
                            Text("Sign Out", color = MaterialTheme.colorScheme.error)
                        }
                        BevelPrimaryButton(
                            text = "Done",
                            onClick = {
                                soundManager?.play(DndSfx.UI_CLICK)
                                onDismiss()
                            },
                            modifier = Modifier.weight(1.2f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemeSwatchCard(
    title: String,
    subtitle: String,
    selected: Boolean,
    swatchPrimary: Color,
    swatchSecondary: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        border = BorderStroke(
            width = if (selected) 1.6.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(listOf(swatchPrimary, swatchSecondary)),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (selected) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Selected",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(12.dp),
                            )
                        }
                    }
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                textAlign = TextAlign.Center,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun SoundPreviewChip(
    label: String,
    iconRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(13.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
