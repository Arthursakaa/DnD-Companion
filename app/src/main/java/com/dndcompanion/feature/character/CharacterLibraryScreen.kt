package com.dndcompanion.feature.character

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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.dndcompanion.R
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
 * SCR-G05 — Global Character Library (Reusable Character Profiles).
 * Displays Completed heroes and Drafts in an adaptive multi-column grid.
 */
@Composable
fun CharacterLibraryContent(
    characters: List<CharacterProfile>,
    errorMessage: String?,
    isBackendConfigured: Boolean,
    contentPadding: PaddingValues,
    onRetry: () -> Unit,
    onCreateCharacter: () -> Unit,
    onSelectCharacter: (CharacterProfile) -> Unit,
    modifier: Modifier = Modifier,
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }

    val filteredCharacters = remember(characters, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) {
            characters
        } else {
            characters.filter {
                it.name.contains(q, ignoreCase = true) ||
                    it.species.contains(q, ignoreCase = true) ||
                    it.className.contains(q, ignoreCase = true)
            }
        }
    }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 320.dp),
        contentPadding = PaddingValues(
            start = DndDimens.lg,
            end = DndDimens.lg,
            top = contentPadding.calculateTopPadding() + DndDimens.md,
            bottom = contentPadding.calculateBottomPadding() + DndDimens.xl,
        ),
        horizontalArrangement = Arrangement.spacedBy(DndDimens.md),
        verticalArrangement = Arrangement.spacedBy(DndDimens.md),
        modifier = modifier
            .fillMaxSize()
            .consumeWindowInsets(contentPadding),
    ) {
        errorMessage?.let { err ->
            item(
                key = "char_error_banner",
                contentType = "banner",
                span = { GridItemSpan(maxLineSpan) },
            ) {
                StatusFeedbackBanner(
                    severity = BannerSeverity.ERROR,
                    message = err,
                    actionLabel = "Retry",
                    onAction = onRetry,
                )
            }
        }

        item(
            key = "char_top_controls",
            contentType = "controls",
            span = { GridItemSpan(maxLineSpan) },
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(DndDimens.sm)) {
                val leadHero = filteredCharacters.firstOrNull()
                if (leadHero != null) {
                    OrnamentalCard(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.65f),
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
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .width(106.dp)
                                    .height(132.dp),
                            ) {
                                Hero25DStageView(
                                    species = leadHero.species,
                                    className = leadHero.className,
                                    appearance = leadHero.resolvedAvatarAppearance(),
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                DndSectionHeader("LATEST HERO")
                                Text(leadHero.name, style = DndTextStyles.titleBar, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                val app = leadHero.resolvedAvatarAppearance()
                                Text(
                                    text = "${leadHero.species} (${if (app.gender == "female") "F" else "M"}) · ${leadHero.className} · Lv ${leadHero.baseLevel}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Text(
                                    text = "HP ${leadHero.baseMaxHp} · AC ${leadHero.baseAc} · Weapon: ${app.weaponId.replace("_", " ")}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                BevelPrimaryButton(
                                    text = "Inspect & Customize",
                                    onClick = { onSelectCharacter(leadHero) },
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                    }
                }

                BevelPrimaryButton(
                    text = "+ Create Hero in Studio",
                    onClick = onCreateCharacter,
                    enabled = isBackendConfigured,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search by name, species, or class...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        if (filteredCharacters.isEmpty()) {
            item(
                key = "char_empty",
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
                        verticalArrangement = Arrangement.spacedBy(DndDimens.sm),
                    ) {
                        DndSectionHeader(
                            if (characters.isEmpty()) "NO CHARACTERS YET" else "NO MATCHING HEROES",
                        )
                        Text(
                            text = if (characters.isEmpty()) {
                                "Forge reusable D&D 5e (2024) heroes here. Campaign-specific HP, Death Saves, and conditions stay strictly isolated per campaign."
                            } else {
                                "Try clearing your search query to see all saved characters."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        } else {
            items(
                items = filteredCharacters,
                key = { it.id },
                contentType = { "character_card" },
            ) { profile ->
                CharacterProfileCard(
                    profile = profile,
                    onClick = { onSelectCharacter(profile) },
                )
            }
        }

        item(
            key = "owner_only_callout",
            contentType = "callout",
            span = { GridItemSpan(maxLineSpan) },
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(DndDimens.md),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_gi_padlock),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(18.dp),
                    )
                    Column {
                        Text(
                            text = "Owner-Only Global Profiles",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "DMs cannot alter base Profiles. Campaign HP & conditions stay isolated per room.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CharacterProfileCard(
    profile: CharacterProfile,
    onClick: () -> Unit,
) {
    val artRes = SrdArtMapper.portraitForPreset(
        presetId = profile.avatarPresetId,
        speciesFallback = profile.species,
        classFallback = profile.className,
    )

    Surface(
        onClick = onClick,
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(
            width = if (profile.isDraft) 1.25.dp else 1.dp,
            color = if (profile.isDraft) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 88.dp),
    ) {
        Row(
            modifier = Modifier.padding(DndDimens.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = CircleShape,
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.75f)),
                modifier = Modifier.size(62.dp),
            ) {
                Hero2DAvatarPortrait(
                    species = profile.species,
                    className = profile.className,
                    appearance = profile.resolvedAvatarAppearance(),
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape),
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
                        text = profile.name.ifBlank { "Unnamed Hero" }.uppercase(),
                        style = DndTextStyles.displayHero,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(modifier = Modifier.width(DndDimens.sm))
                    Surface(
                        shape = CircleShape,
                        color = if (profile.isDraft) {
                            MaterialTheme.colorScheme.tertiaryContainer
                        } else {
                            MaterialTheme.colorScheme.secondaryContainer
                        },
                    ) {
                        Text(
                            text = if (profile.isDraft) "Draft" else "Completed",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (profile.isDraft) {
                                MaterialTheme.colorScheme.onTertiaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            },
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
                Text(
                    text = listOf(profile.species, profile.className, "Base LV ${profile.baseLevel}")
                        .filter { it.isNotBlank() }
                        .joinToString(" · "),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "Base HP ${profile.baseMaxHp} · AC ${profile.baseAc} · ${profile.speedFt} ft.",
                    style = DndTextStyles.statCompact,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
