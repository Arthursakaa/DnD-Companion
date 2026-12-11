package com.dndcompanion.feature.dm

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import kotlin.random.Random
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dndcompanion.core.audio.DndSfx
import com.dndcompanion.core.audio.LocalDndSoundManager
import com.dndcompanion.core.data.repository.EncounterMonsterDto
import com.dndcompanion.core.data.repository.MonsterVisibilityConfig
import com.dndcompanion.core.data.repository.PartyMemberRosterItem
import com.dndcompanion.core.data.rules.SrdNamedEntry
import com.dndcompanion.core.designsystem.BevelPrimaryButton
import com.dndcompanion.core.designsystem.DndDimens
import com.dndcompanion.core.designsystem.DndSectionHeader
import com.dndcompanion.core.designsystem.DndTextStyles
import com.dndcompanion.core.designsystem.DndThemeTokens
import com.dndcompanion.core.designsystem.Hero2DAvatarPortrait
import com.dndcompanion.core.designsystem.ThreeD20RollerView

/**
 * MOD-01 — DM HP, Temp HP & Death Saving Throws ModalBottomSheet (Owner Lock 1: DM-Only).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DmHpAndDeathSavesSheet(
    hero: PartyMemberRosterItem,
    onDismiss: () -> Unit,
    onSave: (currentHp: Int, tempHp: Int, successes: Int, failures: Int) -> Unit,
) {
    var currentHp by rememberSaveable(hero.state.id) { mutableIntStateOf(hero.state.currentHp) }
    var tempHp by rememberSaveable(hero.state.id) { mutableIntStateOf(hero.state.tempHp) }
    var successes by rememberSaveable(hero.state.id) { mutableIntStateOf(hero.state.deathSaveSuccesses) }
    var failures by rememberSaveable(hero.state.id) { mutableIntStateOf(hero.state.deathSaveFailures) }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = DndDimens.lg, vertical = DndDimens.sm),
            verticalArrangement = Arrangement.spacedBy(DndDimens.md),
        ) {
            DndSectionHeader("ADJUST HIT POINTS & SAVES")
            Text(
                text = "${hero.name} · ${hero.className} Lv ${hero.state.campaignLevel} · AC ${hero.baseAc}",
                style = DndTextStyles.titleBar,
            )

            Surface(
                color = if (currentHp <= 0) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceContainer,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(
                    1.dp,
                    if (currentHp <= 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outlineVariant,
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(DndDimens.md),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text("CURRENT / MAX HP", style = MaterialTheme.typography.labelSmall)
                        Text("$currentHp / ${hero.state.maxHp} HP", style = DndTextStyles.statValue)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { tempHp = (tempHp - 1).coerceAtLeast(0) },
                            modifier = Modifier.defaultMinSize(DndDimens.minTouchTarget, DndDimens.minTouchTarget),
                        ) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Decrease Temp HP")
                        }
                        Text("Temp +$tempHp", style = DndTextStyles.statCompact, color = MaterialTheme.colorScheme.secondary)
                        IconButton(
                            onClick = { tempHp += 1 },
                            modifier = Modifier.defaultMinSize(DndDimens.minTouchTarget, DndDimens.minTouchTarget),
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Increase Temp HP")
                        }
                    }
                }
            }

            // Quick Delta Row (-10, -5, -1, +1, +5, +10)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                listOf(-10, -5, -1, +1, +5, +10).forEach { delta ->
                    val isDamage = delta < 0
                    Surface(
                        onClick = {
                            val next = (currentHp + delta).coerceIn(0, hero.state.maxHp)
                            if (next > 0 && currentHp == 0) {
                                successes = 0
                                failures = 0
                            }
                            currentHp = next
                        },
                        color = if (isDamage) {
                            MaterialTheme.colorScheme.errorContainer
                        } else {
                            MaterialTheme.colorScheme.secondaryContainer
                        },
                        contentColor = if (isDamage) {
                            MaterialTheme.colorScheme.onErrorContainer
                        } else {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        },
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = DndDimens.minTouchTarget),
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = if (delta > 0) "+$delta" else "$delta",
                                style = DndTextStyles.statCompact,
                            )
                        }
                    }
                }
            }

            // Death Saving Throws section (visible when HP == 0 or saves > 0)
            if (currentHp <= 0 || successes > 0 || failures > 0) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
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
                            DndSectionHeader("DEATH SAVING THROWS")
                            OutlinedButton(
                                onClick = {
                                    successes = 0
                                    failures = 0
                                },
                                modifier = Modifier.defaultMinSize(minHeight = DndDimens.minTouchTarget),
                            ) {
                                Text("Stabilize / Reset")
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("Success $successes/3", style = DndTextStyles.statCompact, color = DndThemeTokens.extendedColors.hpHealthy)
                            Row {
                                repeat(3) { idx ->
                                    IconButton(
                                        onClick = { successes = if (successes == idx + 1) idx else idx + 1 },
                                        modifier = Modifier.defaultMinSize(DndDimens.minTouchTarget, DndDimens.minTouchTarget),
                                    ) {
                                        Icon(
                                            imageVector = if (idx < successes) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                            contentDescription = "Death Save Success ${idx + 1}",
                                            tint = DndThemeTokens.extendedColors.hpHealthy,
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("Failure $failures/3", style = DndTextStyles.statCompact, color = MaterialTheme.colorScheme.error)
                            Row {
                                repeat(3) { idx ->
                                    IconButton(
                                        onClick = { failures = if (failures == idx + 1) idx else idx + 1 },
                                        modifier = Modifier.defaultMinSize(DndDimens.minTouchTarget, DndDimens.minTouchTarget),
                                    ) {
                                        Icon(
                                            imageVector = if (idx < failures) Icons.Rounded.Close else Icons.Rounded.RadioButtonUnchecked,
                                            contentDescription = "Death Save Failure ${idx + 1}",
                                            tint = MaterialTheme.colorScheme.error,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Text(
                text = "Changes sync immediately to all connected party sheets.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = DndDimens.minTouchTarget),
                ) { Text("Cancel") }

                BevelPrimaryButton(
                    text = "Save Campaign HP",
                    onClick = { onSave(currentHp, tempHp, successes, failures) },
                    modifier = Modifier.weight(1.4f),
                )
            }
            Spacer(modifier = Modifier.height(DndDimens.lg))
        }
    }
}

/**
 * MOD-02 — DM Status Effect Manager Sheet (Standard 2024 | DM Custom | Cosmetic — Decision 8).
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DmStatusEffectSheet(
    targetName: String,
    existingEffects: List<com.dndcompanion.core.model.StatusEffect>,
    srdConditions: List<SrdNamedEntry>,
    onDismiss: () -> Unit,
    onApply: (category: String, name: String, source: String, desc: String, durationValue: Int?, durationUnit: String) -> Unit,
    onRemove: (effectId: Long) -> Unit,
) {
    var category by rememberSaveable { mutableStateOf("standard") }
    var selectedCondition by rememberSaveable { mutableStateOf(srdConditions.firstOrNull()?.name ?: "Poisoned") }
    var customName by rememberSaveable { mutableStateOf("") }
    var source by rememberSaveable { mutableStateOf("") }
    var durationText by rememberSaveable { mutableStateOf("2") }
    var durationUnit by rememberSaveable { mutableStateOf("rounds") }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        val finalName = if (category == "standard") selectedCondition else customName.trim()
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = DndDimens.lg, vertical = DndDimens.sm),
                verticalArrangement = Arrangement.spacedBy(DndDimens.md),
            ) {
                DndSectionHeader("APPLY STATUS OR EFFECT")
                Text("Target: $targetName", style = DndTextStyles.titleBar)

                if (existingEffects.isNotEmpty()) {
                    DndSectionHeader("ACTIVE EFFECTS (TAP TO REMOVE)")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
                        verticalArrangement = Arrangement.spacedBy(DndDimens.sm),
                    ) {
                        existingEffects.forEach { eff ->
                            FilterChip(
                                selected = true,
                                onClick = { onRemove(eff.id) },
                                label = { Text("${eff.name} ✕") },
                            )
                        }
                    }
                }

                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    val cats = listOf("standard" to "Std 2024", "custom" to "DM Custom", "cosmetic" to "Cosmetic")
                    cats.forEachIndexed { idx, (key, label) ->
                        SegmentedButton(
                            selected = category == key,
                            onClick = { category = key },
                            shape = SegmentedButtonDefaults.itemShape(index = idx, count = cats.size),
                        ) { Text(label) }
                    }
                }

                if (category == "standard") {
                    DndSectionHeader("D&D 2024 CONDITIONS (SRD 5.2.1)")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        srdConditions.forEach { cond ->
                            FilterChip(
                                selected = selectedCondition == cond.name,
                                onClick = { selectedCondition = cond.name },
                                label = { Text(cond.name) },
                            )
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = customName,
                        onValueChange = { customName = it },
                        label = { Text(if (category == "custom") "Custom Effect Name" else "Cosmetic Visual Tag") },
                        placeholder = { Text(if (category == "custom") "e.g., Hexed, Bless" else "e.g., Starlight Aura") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                OutlinedTextField(
                    value = source,
                    onValueChange = { source = it },
                    label = { Text("Source (Optional)") },
                    placeholder = { Text("e.g., Goblin Dart, Spell") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedTextField(
                        value = durationText,
                        onValueChange = { durationText = it.filter(Char::isDigit) },
                        label = { Text("Duration") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    FilterChip(
                        selected = durationUnit == "rounds",
                        onClick = { durationUnit = "rounds" },
                        label = { Text("Rounds") },
                    )
                    FilterChip(
                        selected = durationUnit == "indefinite",
                        onClick = { durationUnit = "indefinite" },
                        label = { Text("Indef.") },
                    )
                }

                Text(
                    text = "Custom or cosmetic labels never silently modify numeric stats (Decision 8).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = DndDimens.lg, vertical = DndDimens.md),
                ) {
                    BevelPrimaryButton(
                        text = "Apply Effect",
                        enabled = finalName.isNotBlank(),
                        onClick = {
                            val durVal = if (durationUnit == "indefinite") null else durationText.toIntOrNull()
                            val condDesc = srdConditions.firstOrNull { it.name == finalName }?.desc?.joinToString("\n").orEmpty()
                            onApply(category, finalName, source, condDesc, durVal, durationUnit)
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

/**
 * MOD-05 — DM Manual Campaign Level Update Dialog (1..20, isolated from global profile).
 */
@Composable
fun DmLevelUpdateDialog(
    hero: PartyMemberRosterItem,
    onDismiss: () -> Unit,
    onSave: (Int) -> Unit,
) {
    var level by rememberSaveable(hero.state.id) { mutableIntStateOf(hero.state.campaignLevel) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Update Campaign Level") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(DndDimens.md)) {
                Text("${hero.name} · ${hero.className}", style = MaterialTheme.typography.bodyMedium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = { level = (level - 1).coerceAtLeast(1) },
                        enabled = level > 1,
                        modifier = Modifier.defaultMinSize(DndDimens.minTouchTarget, DndDimens.minTouchTarget),
                    ) {
                        Icon(Icons.Rounded.Remove, contentDescription = "Decrease Level")
                    }
                    Text(
                        text = "Level $level",
                        style = DndTextStyles.statValue,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = DndDimens.md),
                    )
                    IconButton(
                        onClick = { level = (level + 1).coerceAtMost(20) },
                        enabled = level < 20,
                        modifier = Modifier.defaultMinSize(DndDimens.minTouchTarget, DndDimens.minTouchTarget),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Increase Level")
                    }
                }
                Text(
                    text = "Updates campaign level only; Player's global profile stays untouched.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(level) }) { Text("Save Level") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

/**
 * DM Per-Field Monster Visibility Sheet (FR-08.5 — updates encounter_monster_shared_state via DB trigger).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonsterVisibilitySheet(
    monster: EncounterMonsterDto,
    onDismiss: () -> Unit,
    onSave: (MonsterVisibilityConfig) -> Unit,
) {
    var showName by rememberSaveable(monster.id) { mutableStateOf(monster.visibilityConfig.name) }
    var showTier by rememberSaveable(monster.id) { mutableStateOf(monster.visibilityConfig.healthTier) }
    var showExactHp by rememberSaveable(monster.id) { mutableStateOf(monster.visibilityConfig.exactHp) }
    var showAc by rememberSaveable(monster.id) { mutableStateOf(monster.visibilityConfig.ac) }
    var showAbilities by rememberSaveable(monster.id) { mutableStateOf(monster.visibilityConfig.abilities) }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = DndDimens.lg, vertical = DndDimens.sm),
            verticalArrangement = Arrangement.spacedBy(DndDimens.sm),
        ) {
            DndSectionHeader("PLAYER VISIBILITY · ${monster.instanceLabel}")
            Text(
                text = "Hidden fields are stripped server-side before Player Realtime sync.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            VisibilityToggleRow("Share Monster Name", showName) { showName = it }
            VisibilityToggleRow("Share Health Tier (Healthy/Bloodied)", showTier) { showTier = it }
            VisibilityToggleRow("Share Exact HP (${monster.currentHp}/${monster.maxHp})", showExactHp) { showExactHp = it }
            VisibilityToggleRow("Share Armor Class (AC ${monster.ac})", showAc) { showAc = it }
            VisibilityToggleRow("Share Special Abilities", showAbilities) { showAbilities = it }

            Spacer(modifier = Modifier.height(DndDimens.sm))
            BevelPrimaryButton(
                text = "Save Visibility",
                onClick = {
                    onSave(
                        MonsterVisibilityConfig(
                            name = showName,
                            healthTier = showTier,
                            exactHp = showExactHp,
                            ac = showAc,
                            abilities = showAbilities,
                            weaknesses = showAbilities,
                        ),
                    )
                },
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(DndDimens.lg))
        }
    }
}

@Composable
private fun VisibilityToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = DndDimens.minTouchTarget),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

/**
 * DM Initiative Override Dialog — lets DM explicitly roll (d20 + DEX) or enter a physical total
 * on behalf of a pending hero, replacing blind one-tap auto-rolling.
 */
@Composable
fun DmInitiativeOverrideDialog(
    hero: PartyMemberRosterItem,
    onDismiss: () -> Unit,
    onSave: (Int) -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val soundManager = LocalDndSoundManager.current
    val modStr = if (hero.dexModifier >= 0) "+${hero.dexModifier}" else "${hero.dexModifier}"
    var scoreText by rememberSaveable(hero.state.id) { mutableStateOf("") }
    var lastRolledFace by rememberSaveable(hero.state.id) { mutableStateOf<Int?>(null) }
    var rollSeq by rememberSaveable(hero.state.id) { mutableIntStateOf(0) }
    val parsedScore = scoreText.toIntOrNull()?.takeIf { it in 1..40 }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                    modifier = Modifier.size(36.dp),
                ) {
                    Hero2DAvatarPortrait(
                        species = hero.species,
                        className = hero.className,
                        appearance = hero.avatarAppearance,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape),
                    )
                }
                Column {
                    Text("Roll Initiative · ${hero.name}", style = DndTextStyles.titleBar)
                    Text(
                        text = "${hero.className} · DEX $modStr",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(DndDimens.sm)) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = DndThemeTokens.extendedColors.alcoveBackdrop,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(116.dp),
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        ThreeD20RollerView(
                            rolledResult = lastRolledFace,
                            rollTriggerSeq = rollSeq,
                            dieSides = 20,
                            modifier = Modifier.fillMaxSize(),
                        )
                        lastRolledFace?.let { face ->
                            val total = (face + hero.dexModifier).coerceAtLeast(1)
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.92f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)),
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = 6.dp),
                            ) {
                                Text(
                                    text = "d20 ($face) $modStr = $total",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                )
                            }
                        }
                    }
                }

                Text(
                    text = "Players roll on their own screen by default, or roll 3D d20 / enter a physical table roll here.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                OutlinedTextField(
                    value = scoreText,
                    onValueChange = { scoreText = it.filter(Char::isDigit).take(2) },
                    label = { Text("Total Initiative Score") },
                    placeholder = { Text("Enter 1–40 or tap Roll d20") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                BevelPrimaryButton(
                    text = "Roll d20 $modStr",
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        soundManager?.play(DndSfx.DICE_ROLL)
                        val d20 = Random.nextInt(1, 21)
                        val total = (d20 + hero.dexModifier).coerceAtLeast(1)
                        lastRolledFace = d20
                        rollSeq += 1
                        scoreText = total.toString()
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { parsedScore?.let(onSave) },
                enabled = parsedScore != null,
            ) { Text("Add to Turn Order") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

/**
 * DM Edit / Reset Initiative Dialog (Decision 7 — DM final authority).
 */
@Composable
fun DmEditInitiativeDialog(
    participantName: String,
    currentScore: Int,
    isCharacter: Boolean,
    onDismiss: () -> Unit,
    onUpdateScore: (Int) -> Unit,
    onRemoveForReroll: () -> Unit,
) {
    var scoreText by rememberSaveable(participantName, currentScore) { mutableStateOf(currentScore.toString()) }
    val parsedScore = scoreText.toIntOrNull()?.takeIf { it in 1..40 }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Initiative · $participantName") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(DndDimens.sm)) {
                OutlinedTextField(
                    value = scoreText,
                    onValueChange = { scoreText = it.filter(Char::isDigit).take(2) },
                    label = { Text("Initiative Score") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (isCharacter) {
                    OutlinedButton(
                        onClick = onRemoveForReroll,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = DndDimens.minTouchTarget),
                    ) {
                        Text("Reset & Let Player Roll", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { parsedScore?.let(onUpdateScore) },
                enabled = parsedScore != null,
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}
