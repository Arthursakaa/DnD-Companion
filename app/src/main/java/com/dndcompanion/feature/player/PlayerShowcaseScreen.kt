package com.dndcompanion.feature.player

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SecondaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.dndcompanion.R
import com.dndcompanion.core.data.rules.SrdArtMapper
import com.dndcompanion.core.designsystem.BannerSeverity
import com.dndcompanion.core.designsystem.BevelPrimaryButton
import com.dndcompanion.core.designsystem.ConditionChip
import com.dndcompanion.core.designsystem.DndDimens
import com.dndcompanion.core.designsystem.DndSectionHeader
import com.dndcompanion.core.designsystem.DndTextStyles
import com.dndcompanion.core.designsystem.DndThemeTokens
import com.dndcompanion.core.designsystem.HpBarAndReadout
import com.dndcompanion.core.designsystem.StatusFeedbackBanner
import com.dndcompanion.core.model.CampaignCharacterState
import com.dndcompanion.core.model.CharacterProfile
import com.dndcompanion.core.model.StatusEffect
import com.dndcompanion.core.model.abilityModifier
import com.dndcompanion.core.model.formatSignedModifier
import com.dndcompanion.core.model.proficiencyBonusForLevel

private data class Mod03DetailPayload(
    val title: String,
    val badge: String,
    val subtitle: String,
    val body: String,
)

private data class GearSlotDisplay(
    val label: String,
    val slotKind: String,
    @DrawableRes val iconRes: Int,
)

/**
 * SCR-P01 — Player Hero Sanctuary Showcase (Design v0.4).
 * Implements the canonical Dark/Light Hero Sanctuary stage, 4 painted gear sockets,
 * coordinated StickyCombatVitalsBar (graphicsLayer deferral), 0 HP Death Saves block,
 * 5-tab SecondaryTabRow, Private Player Notes (Decision 103), and MOD-03 Detail Sheet.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PlayerShowcaseTabContent(
    state: PlayerCampaignUiState,
    contentPadding: PaddingValues,
    onOpenTraditionalSheet: () -> Unit,
    onPrivateNoteChanged: (String) -> Unit,
    onSavePrivateNote: () -> Unit,
    onRetryLoad: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val profile = state.linkedProfile ?: return
    val ccs = state.activeState ?: return

    val scrollState = rememberScrollState()
    val density = LocalDensity.current
    val collapseThresholdPx = with(density) { 290.dp.toPx() }
    val showStickyVitals by remember {
        derivedStateOf { scrollState.value > collapseThresholdPx }
    }

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var mod03Payload by remember { mutableStateOf<Mod03DetailPayload?>(null) }

    val heroArtRes = SrdArtMapper.portraitForPreset(
        presetId = profile.avatarPresetId,
        speciesFallback = profile.species,
        classFallback = profile.className,
    )

    val gearSlots = remember(profile.equipment) {
        val names = profile.equipment.map { it.name }
        listOf(
            GearSlotDisplay(names.getOrElse(0) { "Primary" }, "Weapon Slot", R.drawable.art_gear_longbow),
            GearSlotDisplay(names.getOrElse(1) { "Off-hand" }, "Off-hand Slot", R.drawable.art_gear_dagger),
            GearSlotDisplay(names.getOrElse(2) { "Armor" }, "Armor Slot", R.drawable.art_gear_leather_armor),
            GearSlotDisplay(names.getOrElse(3) { "Cloak" }, "Accessory Slot", R.drawable.art_gear_cloak),
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .consumeWindowInsets(contentPadding),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(scrollState)
                .padding(
                    start = DndDimens.lg,
                    end = DndDimens.lg,
                    top = contentPadding.calculateTopPadding() + DndDimens.sm,
                    bottom = contentPadding.calculateBottomPadding() + DndDimens.xl,
                ),
            verticalArrangement = Arrangement.spacedBy(DndDimens.md),
        ) {
            if (!state.isRealtimeLive && state.errorMessage != null) {
                StatusFeedbackBanner(
                    severity = BannerSeverity.OFFLINE_WARNING,
                    message = "Offline — Cached state shown",
                    actionLabel = "Retry",
                    onAction = onRetryLoad,
                )
            }

            if (state.isArchived) {
                StatusFeedbackBanner(
                    severity = BannerSeverity.INFO,
                    message = "Campaign Archived — Read-only view (your Private Notes remain accessible).",
                )
            }

            // Hero Sanctuary Stage Card
            HeroSanctuaryStageCard(
                profile = profile,
                ccs = ccs,
                heroArtRes = heroArtRes,
                gearSlots = gearSlots,
                effects = state.statusEffects,
                onTapGear = { slot ->
                    mod03Payload = Mod03DetailPayload(
                        title = slot.label,
                        badge = "Equipped Gear",
                        subtitle = slot.slotKind,
                        body = "Base equipment carried by ${profile.name}. Equipment slots are read-only reference markers in Core MVP.",
                    )
                },
                onTapEffect = { effect ->
                    mod03Payload = Mod03DetailPayload(
                        title = effect.name,
                        badge = effect.category.replaceFirstChar(Char::uppercase) + " Effect",
                        subtitle = listOfNotNull(
                            effect.source.takeIf { it.isNotBlank() }?.let { "Source: $it" },
                            effect.durationValue?.let { "$it ${effect.durationUnit}" } ?: effect.durationUnit,
                        ).joinToString(" · "),
                        body = effect.description.ifBlank {
                            if (effect.category == "standard") {
                                "Standard D&D 5e (2024) condition applied by the DM."
                            } else {
                                "DM-managed custom/cosmetic effect. Never silently modifies numeric stats (Decision 8)."
                            }
                        },
                    )
                },
            )

            // 5-Tab SecondaryScrollableTabRow (prevents "Over..." truncation on 360dp small phones)
            val tabs = listOf("Overview", "Stats", "Gear", "Spells", "Notes")
            SecondaryScrollableTabRow(
                selectedTabIndex = selectedTab,
                edgePadding = DndDimens.xs,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary,
            ) {
                tabs.forEachIndexed { idx, label ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        modifier = Modifier.defaultMinSize(minHeight = DndDimens.minTouchTarget),
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (idx == 4) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = "Private",
                                        modifier = Modifier.size(12.dp),
                                    )
                                }
                            }
                        },
                    )
                }
            }

            when (selectedTab) {
                0 -> OverviewTabSection(
                    profile = profile,
                    ccs = ccs,
                    onOpenTraditionalSheet = onOpenTraditionalSheet,
                )

                1 -> StatsTabSection(profile = profile, ccs = ccs)

                2 -> GearTabSection(
                    profile = profile,
                    onInspectItem = { item ->
                        mod03Payload = Mod03DetailPayload(
                            title = item.name,
                            badge = item.category,
                            subtitle = "Qty ×${item.quantity}",
                            body = item.notes.ifBlank { "Basic inventory item tracked with ${profile.name}." },
                        )
                    },
                )

                3 -> SpellsTabSection(profile = profile)

                4 -> PrivateNotesTabSection(
                    draft = state.privateNoteDraft,
                    saveStatus = state.noteSaveStatus,
                    errorText = state.noteError,
                    onDraftChanged = onPrivateNoteChanged,
                    onSave = onSavePrivateNote,
                )
            }
        }

        // Coordinated Sticky Combat Vitals Bar (Draw-phase graphicsLayer deferral)
        StickyCombatVitalsBar(
            heroArtRes = heroArtRes,
            name = profile.name,
            level = ccs.campaignLevel,
            currentHp = ccs.currentHp,
            maxHp = ccs.maxHp,
            tempHp = ccs.tempHp,
            ac = profile.baseAc,
            effectCount = state.statusEffects.size,
            visible = { showStickyVitals },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(
                    top = contentPadding.calculateTopPadding() + DndDimens.xs,
                    start = DndDimens.md,
                    end = DndDimens.md,
                ),
        )
    }

    // MOD-03 — Read-Only Condition / Item Detail Sheet
    mod03Payload?.let { payload ->
        ModalBottomSheet(
            onDismissRequest = { mod03Payload = null },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = DndDimens.lg, vertical = DndDimens.md),
                verticalArrangement = Arrangement.spacedBy(DndDimens.sm),
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Text(
                        text = payload.badge,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
                Text(text = payload.title, style = DndTextStyles.displayHero)
                if (payload.subtitle.isNotBlank()) {
                    Text(
                        text = payload.subtitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Text(
                    text = payload.body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(DndDimens.xl))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HeroSanctuaryStageCard(
    profile: CharacterProfile,
    ccs: CampaignCharacterState,
    @DrawableRes heroArtRes: Int,
    gearSlots: List<GearSlotDisplay>,
    effects: List<StatusEffect>,
    onTapGear: (GearSlotDisplay) -> Unit,
    onTapEffect: (StatusEffect) -> Unit,
) {
    val isDying = ccs.currentHp <= 0

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(DndDimens.md),
            verticalArrangement = Arrangement.spacedBy(DndDimens.md),
        ) {
            // Hero Name + Level / 0 HP Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = profile.name.uppercase(),
                        style = DndTextStyles.displayHero,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${profile.species} · ${profile.className}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = if (isDying) {
                        MaterialTheme.colorScheme.errorContainer
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    },
                    border = BorderStroke(
                        1.dp,
                        if (isDying) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                    ),
                ) {
                    Text(
                        text = if (isDying) "0 HP" else "LV ${ccs.campaignLevel}",
                        style = DndTextStyles.statCompact,
                        color = if (isDying) {
                            MaterialTheme.colorScheme.onErrorContainer
                        } else {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        },
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }

            // Center Arched Hero Portrait flanked by 2 + 2 Painted Gear Sockets
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(DndDimens.sm),
                    modifier = Modifier.width(72.dp),
                ) {
                    GearSocketTile(slot = gearSlots[0], onClick = { onTapGear(gearSlots[0]) })
                    GearSocketTile(slot = gearSlots[1], onClick = { onTapGear(gearSlots[1]) })
                }

                // Arched Sanctuary Hero Frame
                val archShape = RoundedCornerShape(topStart = 76.dp, topEnd = 76.dp, bottomStart = 12.dp, bottomEnd = 12.dp)
                Surface(
                    shape = archShape,
                    color = DndThemeTokens.extendedColors.alcoveBackdrop,
                    border = BorderStroke(
                        width = 1.5.dp,
                        color = if (isDying) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(176.dp),
                ) {
                    Image(
                        painter = painterResource(id = heroArtRes),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(archShape),
                    )
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(DndDimens.sm),
                    modifier = Modifier.width(72.dp),
                ) {
                    GearSocketTile(slot = gearSlots[2], onClick = { onTapGear(gearSlots[2]) })
                    GearSocketTile(slot = gearSlots[3], onClick = { onTapGear(gearSlots[3]) })
                }
            }

            // Tabular HP Bar & Readout
            HpBarAndReadout(
                currentHp = ccs.currentHp,
                maxHp = ccs.maxHp,
                tempHp = ccs.tempHp,
                caption = "DM Synced",
            )

            // Contextual 0 HP — Death Saving Throws Block (Read-only for Player — Owner Lock 1)
            if (ccs.isDyingOrHasDeathSaves) {
                DeathSavingThrowsCard(
                    successes = ccs.deathSaveSuccesses,
                    failures = ccs.deathSaveFailures,
                )
            }

            // AC Pill + Condition Chips
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
                verticalArrangement = Arrangement.spacedBy(DndDimens.sm),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.defaultMinSize(minHeight = DndDimens.minTouchTarget),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = DndDimens.md, vertical = DndDimens.sm),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = "Armor Class",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "AC ${profile.baseAc}",
                            style = DndTextStyles.statCompact,
                        )
                    }
                }

                effects.forEach { effect ->
                    val durationText = effect.durationValue?.let { "${it}${effect.durationUnit.first()}" }
                    ConditionChip(
                        name = effect.name,
                        category = effect.effectCategory,
                        durationLabel = durationText,
                        onClick = { onTapEffect(effect) },
                    )
                }
            }
        }
    }
}

@Composable
private fun GearSocketTile(
    slot: GearSlotDisplay,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minWidth = DndDimens.minTouchTarget, minHeight = 82.dp),
    ) {
        Column(
            modifier = Modifier.padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Image(
                painter = painterResource(id = slot.iconRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(44.dp)
                    .clip(MaterialTheme.shapes.extraSmall),
            )
            Text(
                text = slot.label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun DeathSavingThrowsCard(
    successes: Int,
    failures: Int,
) {
    Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(DndDimens.md),
            verticalArrangement = Arrangement.spacedBy(DndDimens.sm),
        ) {
            Text(
                text = "0 HP — Death Saving Throws (DM Managed)",
                style = MaterialTheme.typography.labelLarge,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text("SUCCESS $successes/3", style = DndTextStyles.statCompact)
                    repeat(3) { i ->
                        Icon(
                            imageVector = if (i < successes) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = DndThemeTokens.extendedColors.hpHealthy,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text("FAILURE $failures/3", style = DndTextStyles.statCompact)
                    repeat(3) { i ->
                        Icon(
                            imageVector = if (i < failures) Icons.Rounded.Close else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StickyCombatVitalsBar(
    @DrawableRes heroArtRes: Int,
    name: String,
    level: Int,
    currentHp: Int,
    maxHp: Int,
    tempHp: Int,
    ac: Int,
    effectCount: Int,
    visible: () -> Boolean,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)),
        shadowElevation = 6.dp,
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                val isShown = visible()
                alpha = if (isShown) 1f else 0f
                translationY = if (isShown) 0f else -40f
            },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = DndDimens.md, vertical = DndDimens.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
        ) {
            Image(
                painter = painterResource(id = heroArtRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "$name · Lv $level",
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "$currentHp/$maxHp HP" + if (tempHp > 0) " (+$tempHp)" else "",
                    style = DndTextStyles.statCompact,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Text(
                text = "AC $ac · $effectCount FX",
                style = DndTextStyles.statCompact,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun OverviewTabSection(
    profile: CharacterProfile,
    ccs: CampaignCharacterState,
    onOpenTraditionalSheet: () -> Unit,
) {
    val initMod = formatSignedModifier(abilityModifier(profile.dexterity))
    val profBonus = formatSignedModifier(proficiencyBonusForLevel(ccs.campaignLevel))
    val passivePerception = 10 + abilityModifier(profile.wisdom)

    Column(verticalArrangement = Arrangement.spacedBy(DndDimens.md)) {
        DndSectionHeader("COMBAT READINESS · D&D 2024")
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainer,
            shape = MaterialTheme.shapes.medium,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(DndDimens.md),
                verticalArrangement = Arrangement.spacedBy(DndDimens.md),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    CompactStat("Initiative", initMod)
                    CompactStat("Speed", "${profile.speedFt} ft")
                    CompactStat("Proficiency", profBonus)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Passive Perception", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("$passivePerception", style = DndTextStyles.statCompact)
                }
            }
        }

        BevelPrimaryButton(
            text = "Open Traditional Sheet",
            onClick = onOpenTraditionalSheet,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun StatsTabSection(
    profile: CharacterProfile,
    ccs: CampaignCharacterState,
) {
    val scores = listOf(
        "STR" to profile.strength,
        "DEX" to profile.dexterity,
        "CON" to profile.constitution,
        "INT" to profile.intelligence,
        "WIS" to profile.wisdom,
        "CHA" to profile.charisma,
    )
    Column(verticalArrangement = Arrangement.spacedBy(DndDimens.md)) {
        DndSectionHeader("ABILITY SCORES & SAVES")
        scores.chunked(3).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
            ) {
                rowItems.forEach { (abbr, score) ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(
                            modifier = Modifier.padding(DndDimens.md),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(abbr, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            Text(formatSignedModifier(abilityModifier(score)), style = DndTextStyles.statValue)
                            Box(
                                modifier = Modifier
                                    .padding(top = 4.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                    .padding(horizontal = 10.dp, vertical = 2.dp),
                            ) {
                                Text("$score", style = DndTextStyles.statCompact, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
        Text(
            text = "Campaign Level ${ccs.campaignLevel} · Proficiency ${formatSignedModifier(proficiencyBonusForLevel(ccs.campaignLevel))}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun GearTabSection(
    profile: CharacterProfile,
    onInspectItem: (com.dndcompanion.core.model.EquipmentEntry) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(DndDimens.sm)) {
        DndSectionHeader("EQUIPMENT & INVENTORY")
        if (profile.equipment.isEmpty()) {
            Text(
                text = "No equipment recorded on this character yet.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            profile.equipment.forEach { item ->
                Surface(
                    onClick = { onInspectItem(item) },
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = MaterialTheme.shapes.small,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = DndDimens.minTouchTarget),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = DndDimens.md, vertical = DndDimens.md),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(item.name, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = "×${item.quantity}",
                            style = DndTextStyles.statCompact,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SpellsTabSection(profile: CharacterProfile) {
    Column(verticalArrangement = Arrangement.spacedBy(DndDimens.sm)) {
        DndSectionHeader("SPELLCASTING REFERENCE")
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainer,
            shape = MaterialTheme.shapes.medium,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(DndDimens.lg), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "${profile.className} Spell Reference",
                    style = DndTextStyles.titleBar,
                )
                Text(
                    text = "Core MVP keeps tabletop spell slots light and manual. Track active spells or prepared notes in your Private Notes tab.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun PrivateNotesTabSection(
    draft: String,
    saveStatus: NoteSaveStatus,
    errorText: String?,
    onDraftChanged: (String) -> Unit,
    onSave: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(DndDimens.md)) {
        // Decision 103 explicit privacy badge
        Surface(
            color = MaterialTheme.colorScheme.tertiaryContainer,
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
            shape = MaterialTheme.shapes.medium,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.padding(DndDimens.md),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
            ) {
                Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                Text(
                    text = "Private — Only visible to you, not even the DM.",
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }

        OutlinedTextField(
            value = draft,
            onValueChange = onDraftChanged,
            label = { Text("Personal Campaign Notes") },
            placeholder = { Text("Write secret observations, NPC clues, or personal reminders...") },
            minLines = 5,
            modifier = Modifier.fillMaxWidth(),
        )

        if (errorText != null) {
            StatusFeedbackBanner(
                severity = BannerSeverity.ERROR,
                message = errorText,
                actionLabel = "Retry Save",
                onAction = onSave,
            )
        }

        BevelPrimaryButton(
            text = when (saveStatus) {
                NoteSaveStatus.SAVED -> "Saved"
                NoteSaveStatus.UNSAVED -> "Save Private Notes"
                NoteSaveStatus.SAVING -> "Saving..."
                NoteSaveStatus.FAILED -> "Retry Save"
            },
            onClick = onSave,
            enabled = saveStatus != NoteSaveStatus.SAVED,
            loading = saveStatus == NoteSaveStatus.SAVING,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun CompactStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = DndTextStyles.statValue, color = MaterialTheme.colorScheme.onSurface)
    }
}
