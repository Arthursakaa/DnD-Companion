package com.dndcompanion.feature.player

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.dndcompanion.core.data.rules.SrdArtMapper
import com.dndcompanion.core.designsystem.BannerSeverity
import com.dndcompanion.core.designsystem.BevelPrimaryButton
import com.dndcompanion.core.designsystem.DndDimens
import com.dndcompanion.core.designsystem.DndSectionHeader
import com.dndcompanion.core.designsystem.DndTextStyles
import com.dndcompanion.core.designsystem.DndThemeTokens
import com.dndcompanion.core.designsystem.Hero25DStageView
import com.dndcompanion.core.designsystem.Hero2DAvatarPortrait
import com.dndcompanion.core.designsystem.OrnamentalCard
import com.dndcompanion.core.designsystem.StatusFeedbackBanner
import com.dndcompanion.core.model.CharacterProfile

/**
 * SCR-C01 — Campaign Character Picker.
 * Lets a Player bind a completed reusable CharacterProfile to this campaign with isolated state.
 * Draft profiles are visually disabled with a clear helper hint.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CharacterPickerScreen(
    campaignName: String,
    characters: List<CharacterProfile>,
    isSubmitting: Boolean,
    errorMessage: String?,
    onBack: () -> Unit,
    onCreateCharacter: () -> Unit,
    onSelectHero: (CharacterProfile) -> Unit,
    modifier: Modifier = Modifier,
) {
    val completedCount = characters.count { !it.isDraft }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                ),
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.defaultMinSize(DndDimens.minTouchTarget, DndDimens.minTouchTarget),
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                title = {
                    Column {
                        Text("Choose Your Hero", style = DndTextStyles.titleBar)
                        Text(
                            text = campaignName,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                },
                actions = {
                    TextButton(
                        onClick = onCreateCharacter,
                        enabled = !isSubmitting,
                        modifier = Modifier.defaultMinSize(minHeight = DndDimens.minTouchTarget),
                    ) {
                        Text("+ New Hero")
                    }
                },
            )
        },
    ) { innerPadding ->
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 320.dp),
            contentPadding = PaddingValues(
                start = DndDimens.lg,
                end = DndDimens.lg,
                top = innerPadding.calculateTopPadding() + DndDimens.md,
                bottom = innerPadding.calculateBottomPadding() + DndDimens.xl,
            ),
            horizontalArrangement = Arrangement.spacedBy(DndDimens.md),
            verticalArrangement = Arrangement.spacedBy(DndDimens.md),
            modifier = Modifier
                .fillMaxSize()
                .consumeWindowInsets(innerPadding),
        ) {
            val previewHero = characters.firstOrNull { !it.isDraft }
            if (previewHero != null) {
                item(
                    key = "picker_spotlight_25d",
                    contentType = "spotlight",
                    span = { GridItemSpan(maxLineSpan) },
                ) {
                    OrnamentalCard(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(DndDimens.md),
                            horizontalArrangement = Arrangement.spacedBy(DndDimens.md),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = DndThemeTokens.extendedColors.alcoveBackdrop,
                                modifier = Modifier
                                    .width(96.dp)
                                    .height(120.dp),
                            ) {
                                Hero25DStageView(
                                    species = previewHero.species,
                                    className = previewHero.className,
                                    appearance = previewHero.resolvedAvatarAppearance(),
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                DndSectionHeader("READY FOR ADVENTURE")
                                Text(previewHero.name, style = DndTextStyles.titleBar)
                                Text(
                                    text = "${previewHero.species} ${previewHero.className} · Lv ${previewHero.baseLevel} · HP ${previewHero.baseMaxHp} · AC ${previewHero.baseAc}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                BevelPrimaryButton(
                                    text = "Select ${previewHero.name}",
                                    onClick = { onSelectHero(previewHero) },
                                    enabled = !isSubmitting,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                    }
                }
            }

            errorMessage?.let { err ->
                item(
                    key = "picker_error",
                    contentType = "banner",
                    span = { GridItemSpan(maxLineSpan) },
                ) {
                    StatusFeedbackBanner(severity = BannerSeverity.ERROR, message = err)
                }
            }

            item(
                key = "picker_intro",
                contentType = "banner",
                span = { GridItemSpan(maxLineSpan) },
            ) {
                StatusFeedbackBanner(
                    severity = BannerSeverity.INFO,
                    message = "Assigning a hero creates an isolated Campaign Character State. HP, Death Saves, and conditions here never affect other campaigns.",
                )
            }

            if (completedCount == 0) {
                item(
                    key = "picker_empty",
                    contentType = "empty",
                    span = { GridItemSpan(maxLineSpan) },
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(DndDimens.lg),
                            verticalArrangement = Arrangement.spacedBy(DndDimens.md),
                        ) {
                            DndSectionHeader("0 COMPLETED HEROES READY")
                            Text(
                                text = "Create or finish a hero in your Character Library before entering this campaign as a Player.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            BevelPrimaryButton(
                                text = "+ Create Character",
                                onClick = onCreateCharacter,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            } else {
                item(
                    key = "picker_create_action",
                    contentType = "create_action",
                    span = { GridItemSpan(maxLineSpan) },
                ) {
                    OutlinedButton(
                        onClick = onCreateCharacter,
                        enabled = !isSubmitting,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = DndDimens.minTouchTarget),
                    ) {
                        Text("+ Create New Character")
                    }
                }
            }

            items(
                items = characters,
                key = { it.id },
                contentType = { "picker_hero_card" },
            ) { profile ->
                val enabled = !profile.isDraft && !isSubmitting
                val artRes = SrdArtMapper.portraitForPreset(
                    presetId = profile.avatarPresetId,
                    speciesFallback = profile.species,
                    classFallback = profile.className,
                )

                Surface(
                    onClick = { if (enabled) onSelectHero(profile) },
                    enabled = enabled,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (enabled) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.outlineVariant,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .alpha(if (profile.isDraft) 0.55f else 1f),
                ) {
                    Row(
                        modifier = Modifier.padding(DndDimens.md),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)),
                            modifier = Modifier.size(64.dp),
                        ) {
                            Hero2DAvatarPortrait(
                                species = profile.species,
                                className = profile.className,
                                appearance = profile.resolvedAvatarAppearance(),
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                        Spacer(modifier = Modifier.width(DndDimens.md))
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = profile.name.ifBlank { "Unnamed Hero" },
                                    style = DndTextStyles.titleBar,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = if (profile.isDraft) {
                                        MaterialTheme.colorScheme.tertiaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.primaryContainer
                                    },
                                ) {
                                    Text(
                                        text = if (profile.isDraft) "Draft" else "Lv ${profile.baseLevel}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (profile.isDraft) {
                                            MaterialTheme.colorScheme.onTertiaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        },
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                            }
                            Text(
                                text = if (profile.isDraft) {
                                    "Finish this draft in Character Library to assign it"
                                } else {
                                    "${profile.species} · ${profile.className} · Base HP ${profile.baseMaxHp}"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}
