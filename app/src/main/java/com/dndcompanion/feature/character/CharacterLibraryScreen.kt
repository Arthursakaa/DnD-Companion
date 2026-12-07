package com.dndcompanion.feature.character

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.dndcompanion.R
import com.dndcompanion.core.data.rules.SrdArtMapper
import com.dndcompanion.core.designsystem.BannerSeverity
import com.dndcompanion.core.designsystem.BevelPrimaryButton
import com.dndcompanion.core.designsystem.DndDimens
import com.dndcompanion.core.designsystem.DndPrimaryFantasyPanel
import com.dndcompanion.core.designsystem.DndRpgSectionHeader
import com.dndcompanion.core.designsystem.DndRpgTitleRibbon
import com.dndcompanion.core.designsystem.DndSecondaryFantasyPanel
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
                    val isDark = DndThemeTokens.isDark
                    val sanctuaryBgRes = if (isDark) R.drawable.ui_banner_sanctuary_dark else R.drawable.ui_banner_sanctuary_vellum
                    val surfaceColor = MaterialTheme.colorScheme.surfaceContainer

                    DndPrimaryFantasyPanel(
                        containerColor = surfaceColor,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Image(
                                painter = painterResource(id = sanctuaryBgRes),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                alpha = if (isDark) 0.32f else 0.70f,
                                modifier = Modifier.matchParentSize(),
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .background(
                                        Brush.horizontalGradient(
                                            0.0f to surfaceColor.copy(alpha = if (isDark) 0.86f else 0.56f),
                                            0.62f to surfaceColor.copy(alpha = if (isDark) 0.74f else 0.34f),
                                            1.0f to surfaceColor.copy(alpha = if (isDark) 0.42f else 0.12f),
                                        ),
                                    ),
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 18.dp),
                                horizontalArrangement = Arrangement.spacedBy(DndDimens.md),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(106.dp)
                                        .height(144.dp)
                                        .clickable { onSelectCharacter(leadHero) },
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = 6.dp, vertical = 7.dp)
                                            .clip(
                                                RoundedCornerShape(
                                                    topStart = 48.dp,
                                                    topEnd = 48.dp,
                                                    bottomStart = 6.dp,
                                                    bottomEnd = 6.dp,
                                                ),
                                            )
                                            .background(DndThemeTokens.extendedColors.alcoveBackdrop),
                                    ) {
                                        Hero25DStageView(
                                            species = leadHero.species,
                                            subspecies = leadHero.subspecies,
                                            className = leadHero.className,
                                            appearance = leadHero.resolvedAvatarAppearance(),
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                    }
                                    Image(
                                        painter = painterResource(id = R.drawable.ui_frame_arch_portrait_rpg),
                                        contentDescription = null,
                                        contentScale = ContentScale.FillBounds,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    DndRpgTitleRibbon(
                                        text = "LATEST HERO",
                                        modifier = Modifier.widthIn(min = 136.dp, max = 172.dp),
                                    )
                                    Text(
                                        text = leadHero.name,
                                        style = DndTextStyles.displayHero,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    val app = leadHero.resolvedAvatarAppearance()
                                    val linShort = leadHero.subspecies.substringAfter(": ", "").ifBlank { leadHero.subspecies }
                                    val spDisplay = if (linShort.isNotBlank()) "${leadHero.species} ($linShort)" else leadHero.species
                                    val formattedWeapon = app.weaponId
                                        .takeIf { it.isNotBlank() && !it.equals("none", ignoreCase = true) }
                                        ?.split("_")
                                        ?.joinToString(" ") { part ->
                                            part.replaceFirstChar { c -> c.uppercase() }
                                        }
                                    Text(
                                        text = "$spDisplay · ${leadHero.className} · Lv ${leadHero.baseLevel}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = buildString {
                                            append("HP ${leadHero.baseMaxHp} · AC ${leadHero.baseAc}")
                                            if (!formattedWeapon.isNullOrBlank()) {
                                                append(" · $formattedWeapon")
                                            }
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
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
                }

                BevelPrimaryButton(
                    text = "+ Create New Hero",
                    onClick = onCreateCharacter,
                    enabled = isBackendConfigured,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search by name, species, or class...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = if (searchQuery.isNotEmpty()) {
                        {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Clear search",
                                )
                            }
                        }
                    } else {
                        null
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (characters.isNotEmpty()) {
                    DndRpgSectionHeader(
                        title = if (searchQuery.isBlank()) {
                            "ALL HEROES (${filteredCharacters.size})"
                        } else {
                            "MATCHING HEROES (${filteredCharacters.size})"
                        },
                    )
                }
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
                                "Create reusable D&D 5e (2024) heroes in Hero Sanctuary. Campaign-specific HP, Death Saves, and conditions stay strictly isolated per campaign."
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
            HeroOwnershipVaultCard(modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun CharacterProfileCard(
    profile: CharacterProfile,
    onClick: () -> Unit,
) {
    val accentColor = if (profile.isDraft) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
    val lineageShort = profile.subspecies.substringAfter(": ", "").ifBlank { profile.subspecies }
    val app = profile.resolvedAvatarAppearance()

    DndSecondaryFantasyPanel(
        accentColor = accentColor,
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 94.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(DndDimens.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = CircleShape,
                color = DndThemeTokens.extendedColors.alcoveBackdrop,
                border = BorderStroke(1.8.dp, accentColor.copy(alpha = 0.80f)),
                modifier = Modifier.size(64.dp),
            ) {
                Hero2DAvatarPortrait(
                    species = profile.species,
                    className = profile.className,
                    appearance = app,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape),
                )
            }
            Spacer(modifier = Modifier.width(DndDimens.md))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp),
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
                        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
                    ) {
                        Text(
                            text = if (profile.isDraft) "Draft" else "Lv ${profile.baseLevel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (profile.isDraft) {
                                MaterialTheme.colorScheme.onTertiaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            },
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                        )
                    }
                }
                Text(
                    text = buildString {
                        append(profile.species.ifBlank { "Hero" })
                        if (lineageShort.isNotBlank()) append(" ($lineageShort)")
                        if (profile.className.isNotBlank()) append(" · ${profile.className}")
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Text(
                            text = "HP ${profile.baseMaxHp}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Text(
                            text = "AC ${profile.baseAc}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Text(
                            text = "${profile.speedFt} ft",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                    }
                }
            }
        }
    }
}


@Composable
private fun HeroOwnershipVaultCard(
    modifier: Modifier = Modifier,
) {
    val isDark = DndThemeTokens.isDark
    val surfaceColor = MaterialTheme.colorScheme.surfaceContainer
    val emeraldAccent = MaterialTheme.colorScheme.secondary

    Surface(
        color = surfaceColor,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.2.dp, emeraldAccent.copy(alpha = 0.45f)),
        modifier = modifier,
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(
                    id = if (isDark) R.drawable.ui_banner_sanctuary_dark else R.drawable.ui_banner_sanctuary_vellum,
                ),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alpha = if (isDark) 0.14f else 0.24f,
                modifier = Modifier.matchParentSize(),
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                surfaceColor.copy(alpha = if (isDark) 0.86f else 0.78f),
                                surfaceColor.copy(alpha = if (isDark) 0.94f else 0.90f),
                            ),
                        ),
                    ),
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(DndDimens.md),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = emeraldAccent.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, emeraldAccent.copy(alpha = 0.45f)),
                        modifier = Modifier.size(40.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_gi_magic_shield),
                                contentDescription = null,
                                tint = emeraldAccent,
                                modifier = Modifier.size(21.dp),
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = "Your Heroes Stay Yours",
                            style = DndTextStyles.titleBar,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Bring any hero into multiple campaigns — your HP, conditions, and private notes stay separate at every table.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                Image(
                    painter = painterResource(id = R.drawable.ui_divider_auth_emerald),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(16.dp),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
                ) {
                    VaultTrustPill(
                        iconRes = R.drawable.ic_gi_padlock,
                        title = "Owner-Controlled",
                        subtitle = "Only you edit base sheet",
                        accentColor = emeraldAccent,
                        modifier = Modifier.weight(1f),
                    )
                    VaultTrustPill(
                        iconRes = R.drawable.ic_gi_shield,
                        title = "Separate Per Table",
                        subtitle = "Isolated HP & notes",
                        accentColor = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun VaultTrustPill(
    iconRes: Int,
    title: String,
    subtitle: String,
    accentColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.78f),
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.30f)),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(16.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
