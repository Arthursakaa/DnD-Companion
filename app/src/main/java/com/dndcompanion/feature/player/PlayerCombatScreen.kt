package com.dndcompanion.feature.player

import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOutBack
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.SportsKabaddi
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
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
import com.dndcompanion.core.designsystem.OrnamentalCard
import com.dndcompanion.core.designsystem.StatusFeedbackBanner
import com.dndcompanion.core.designsystem.ThreeD20RollerView
import com.dndcompanion.core.model.abilityModifier
import com.dndcompanion.core.model.calculateDnd2024InitiativeBonus
import com.dndcompanion.core.model.formatSignedModifier
import kotlinx.coroutines.launch
import kotlin.random.Random

/**
 * SCR-P03 — Player Combat & Initiative Tracker (Design v0.4).
 * - Displays live turn order with RLS-masked monster visibility (encounter_monster_shared_state ONLY).
 * - Prompts Player for Initiative via MOD-04 (Digital d20 + DEX or Physical Die 1..20) and locks after submit.
 */
@Composable
fun PlayerCombatTabContent(
    state: PlayerCampaignUiState,
    contentPadding: PaddingValues,
    onSubmitInitiative: (Int, () -> Unit) -> Unit,
    modifier: Modifier = Modifier,
) {
    val encounter = state.activeEncounter
    val myState = state.activeState
    val myProfile = state.linkedProfile

    var showInitSheet by rememberSaveable { mutableStateOf(false) }

    if (encounter == null) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(contentPadding)
                .consumeWindowInsets(contentPadding)
                .padding(DndDimens.lg),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = MaterialTheme.shapes.large,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(DndDimens.xl),
                    verticalArrangement = Arrangement.spacedBy(DndDimens.sm),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SportsKabaddi,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(40.dp),
                    )
                    DndSectionHeader("WAITING FOR DM TO START ENCOUNTER")
                    Text(
                        text = "When your Dungeon Master starts combat, initiative order and DM-shared monster status will appear here in real time.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        return
    }

    val myEntry = remember(state.initiativeEntries, myState?.id) {
        if (myState == null) null
        else state.initiativeEntries.firstOrNull {
            it.participantType == "character" && it.participantId == myState.id
        }
    }
    val alliesById = remember(state.partyAllies) { state.partyAllies.associateBy { it.state.id } }
    val sharedMonstersById = remember(state.sharedMonsters) {
        state.sharedMonsters.associateBy { it.encounterMonsterId }
    }

    val activeEntry = state.initiativeEntries.getOrNull(encounter.activeTurnIndex)
    val isMyTurn = activeEntry != null &&
        myState != null &&
        activeEntry.participantType == "character" &&
        activeEntry.participantId == myState.id

    LazyColumn(
        contentPadding = PaddingValues(
            start = DndDimens.lg,
            end = DndDimens.lg,
            top = contentPadding.calculateTopPadding() + DndDimens.md,
            bottom = contentPadding.calculateBottomPadding() + DndDimens.xl,
        ),
        verticalArrangement = Arrangement.spacedBy(DndDimens.md),
        modifier = modifier
            .fillMaxSize()
            .consumeWindowInsets(contentPadding),
    ) {
        state.errorMessage?.let { err ->
            item(key = "p03_error", contentType = "banner") {
                StatusFeedbackBanner(
                    severity = BannerSeverity.ERROR,
                    message = err,
                )
            }
        }

        // 1. Initiative Prompt (Pending) OR Active Turn Spotlight (Locked)
        val effectiveLevel = myState?.campaignLevel ?: myProfile?.baseLevel ?: 1
        val initModifier = myProfile?.let {
            calculateDnd2024InitiativeBonus(it.dexterity, effectiveLevel, it.originFeat)
        } ?: 0
        item(key = "p03_top_banner", contentType = "banner") {
            if (myEntry == null && myState != null && myProfile != null && !state.isArchived) {
                val modStr = formatSignedModifier(initModifier)
                val alertTag = if (myProfile.originFeat.equals("Alert", ignoreCase = true)) "DEX + Alert" else "DEX"
                OrnamentalCard(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    borderColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(DndDimens.md),
                        verticalArrangement = Arrangement.spacedBy(DndDimens.sm),
                    ) {
                        DndSectionHeader("ROUND ${encounter.roundNumber} · INITIATIVE PROMPT")
                        Text(
                            text = "Roll d20 $modStr ($alertTag) or enter your physical die result.",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        BevelPrimaryButton(
                            text = "Roll / Enter Initiative",
                            onClick = { showInitSheet = true },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            } else {
                OrnamentalCard(
                    containerColor = if (isMyTurn) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                    borderColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(DndDimens.md),
                        horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_gi_crossed_swords),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(26.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            DndSectionHeader(
                                if (isMyTurn) "YOUR TURN · ROUND ${encounter.roundNumber}" else "ROUND ${encounter.roundNumber} · ACTIVE COMBAT",
                            )
                            Text(
                                text = myEntry?.let {
                                    "${myProfile?.name ?: "Hero"} (Init ${it.initiativeScore})"
                                } ?: encounter.title,
                                style = DndTextStyles.titleBar,
                            )
                        }
                        if (myEntry != null) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(Icons.Rounded.Lock, contentDescription = "Initiative Locked", modifier = Modifier.size(14.dp))
                                    Text("Init Locked", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. Own Compact Vitals Strip
        if (myState != null && myProfile != null) {
            item(key = "p03_own_vitals", contentType = "vitals") {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(DndDimens.md),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                painter = painterResource(
                                    id = if (myState.currentHp <= 0) R.drawable.ic_gi_death_skull else R.drawable.ic_gi_hearts,
                                ),
                                contentDescription = null,
                                tint = if (myState.currentHp <= 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "Your HP: ${myState.currentHp} / ${myState.maxHp}" +
                                    if (myState.tempHp > 0) " (+${myState.tempHp} Temp)" else "",
                                style = DndTextStyles.statCompact,
                                color = if (myState.currentHp <= 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary,
                            )
                        }
                        Text(
                            text = "AC ${myProfile.baseAc} · LV ${myState.campaignLevel}",
                            style = DndTextStyles.statCompact,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }

        // 3. Initiative Order Header
        item(key = "p03_order_hdr", contentType = "header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                DndSectionHeader("INITIATIVE ORDER")
                Text(
                    text = "Enemy info synced by DM",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // 4. Turn Order Stream (Allies + RLS-Masked Shared Monsters)
        itemsIndexed(
            items = state.initiativeEntries,
            key = { _, item -> item.id },
            contentType = { _, _ -> "player_init_row" },
        ) { idx, entry ->
            val isActive = idx == encounter.activeTurnIndex
            val isOwnHero = myState != null && entry.participantType == "character" && entry.participantId == myState.id
            val ally = if (entry.participantType == "character") alliesById[entry.participantId] else null
            val sharedMonster = if (entry.participantType == "monster_instance") {
                sharedMonstersById[entry.participantId]
            } else {
                null
            }
            val isDyingAlly = ally != null && ally.state.currentHp <= 0

            Surface(
                color = when {
                    isDyingAlly -> MaterialTheme.colorScheme.errorContainer
                    isActive -> MaterialTheme.colorScheme.primaryContainer
                    else -> MaterialTheme.colorScheme.surfaceContainer
                },
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(
                    width = if (isActive) 2.dp else 1.dp,
                    color = when {
                        isDyingAlly -> MaterialTheme.colorScheme.error
                        isActive -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.outlineVariant
                    },
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(DndDimens.md),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(DndDimens.md),
                ) {
                    if (ally != null) {
                        val artRes = SrdArtMapper.portraitForPreset(
                            presetId = ally.avatarPresetId,
                            speciesFallback = ally.species,
                            classFallback = ally.className,
                        )
                        Image(
                            painter = painterResource(id = artRes),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape),
                        )
                    } else {
                        val isUnknown = sharedMonster == null || sharedMonster.sharedDisplayName == "Unknown Enemy"
                        val monsterArt = if (!isUnknown && sharedMonster != null) {
                            SrdArtMapper.monsterPortraitDrawable(sharedMonster.sharedDisplayName)
                        } else {
                            null
                        }
                        if (monsterArt != null) {
                            Surface(
                                shape = CircleShape,
                                border = BorderStroke(1.25.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)),
                                modifier = Modifier.size(42.dp),
                            ) {
                                Image(
                                    painter = painterResource(id = monsterArt),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape),
                                )
                            }
                        } else {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier.size(42.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        painter = painterResource(
                                            id = if (isUnknown) R.drawable.ic_gi_hidden else R.drawable.ic_gi_dragon_head,
                                        ),
                                        contentDescription = if (isUnknown) "Identity hidden" else "Shared monster",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                        }
                    }

                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.defaultMinSize(40.dp, 40.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("${entry.initiativeScore}", style = DndTextStyles.statValue)
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        val title = when {
                            isOwnHero -> "${ally?.name ?: myProfile?.name ?: "You"} (You)"
                            ally != null -> ally.name
                            sharedMonster != null -> sharedMonster.sharedDisplayName
                            else -> "Unknown Enemy"
                        }
                        Text(
                            text = title,
                            style = DndTextStyles.titleBar,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        val subtitle = when {
                            ally != null && isDyingAlly -> "0 HP · Death Saves S:${ally.state.deathSaveSuccesses}/3 F:${ally.state.deathSaveFailures}/3"
                            isOwnHero && isActive -> "YOUR TURN · Roll actions at table"
                            ally != null -> "${ally.className} · ${ally.state.healthTier.name.lowercase().replaceFirstChar(Char::uppercase)}"
                            sharedMonster != null -> buildList {
                                sharedMonster.sharedHealthTier?.let { add(it) }
                                sharedMonster.sharedHpText?.let { add(it) }
                                sharedMonster.sharedAc?.let { add("AC $it") }
                            }.joinToString(" · ").ifBlank { "Enemy · Stats Hidden by DM" }
                            else -> "Identity & Stats Hidden by DM"
                        }
                        Text(
                            text = subtitle,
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

    // MOD-04 — Initiative Entry ModalBottomSheet
    if (showInitSheet && myProfile != null) {
        val effectiveLevel = myState?.campaignLevel ?: myProfile.baseLevel
        InitiativeEntrySheet(
            heroName = myProfile.name,
            dexModifier = calculateDnd2024InitiativeBonus(myProfile.dexterity, effectiveLevel, myProfile.originFeat),
            isSubmitting = state.isSubmittingAction,
            errorMessage = state.errorMessage,
            onDismiss = { showInitSheet = false },
            onSubmit = { total ->
                onSubmitInitiative(total) {
                    showInitSheet = false
                }
            },
        )
    }
}

/**
 * MOD-04 — Digital (d20 + DEX) or Physical Die (1..20) Initiative Sheet.
 * Honors reduced-motion accessibility via Settings.Global.ANIMATOR_DURATION_SCALE (compose-handoff §5.2).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun InitiativeEntrySheet(
    heroName: String,
    dexModifier: Int,
    isSubmitting: Boolean,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onSubmit: (Int) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val reducedMotion = remember(context) {
        runCatching {
            Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
        }.getOrDefault(false)
    }

    var modeIndex by rememberSaveable { mutableIntStateOf(0) } // 0 = Digital, 1 = Physical
    var rolledD20 by rememberSaveable { mutableStateOf<Int?>(null) }
    var rollSeq by rememberSaveable { mutableIntStateOf(0) }
    var physicalDieText by rememberSaveable { mutableStateOf("") }
    val dieScale = remember { Animatable(1f) }
    val haptics = LocalHapticFeedback.current

    val activeDieValue: Int? = if (modeIndex == 0) {
        rolledD20
    } else {
        physicalDieText.toIntOrNull()?.takeIf { it in 1..20 }
    }
    val totalInitiative = activeDieValue?.let { it + dexModifier }
    val modStr = formatSignedModifier(dexModifier)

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
            verticalArrangement = Arrangement.spacedBy(DndDimens.md),
        ) {
            DndSectionHeader("ENTER INITIATIVE")
            Text(
                text = "$heroName · Initiative Modifier $modStr",
                style = DndTextStyles.titleBar,
            )

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = modeIndex == 0,
                    onClick = { modeIndex = 0 },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                ) { Text("Digital (d20 $modStr)") }
                SegmentedButton(
                    selected = modeIndex == 1,
                    onClick = { modeIndex = 1 },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                ) { Text("Physical Die") }
            }

            if (modeIndex == 0) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(DndDimens.md),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(DndDimens.sm),
                    ) {
                        ThreeD20RollerView(
                            rolledResult = rolledD20,
                            rollTriggerSeq = rollSeq,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(148.dp),
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                val rolled = rolledD20
                                Text(
                                    text = if (rolled != null) "d20 [$rolled] $modStr" else "d20 [--] $modStr",
                                    style = DndTextStyles.statCompact,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = if (rolled != null) "Total: ${rolled + dexModifier}" else "Tap Roll to toss the 3D d20",
                                    style = if (rolled != null) DndTextStyles.statValue else MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    rolledD20 = Random.nextInt(1, 21)
                                    rollSeq += 1
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    if (!reducedMotion) {
                                        scope.launch {
                                            dieScale.snapTo(0.85f)
                                            dieScale.animateTo(1f, animationSpec = tween(220, easing = EaseOutBack))
                                        }
                                    }
                                },
                                modifier = Modifier.defaultMinSize(minHeight = DndDimens.minTouchTarget),
                            ) {
                                Text("Roll 3D d20 $modStr")
                            }
                        }
                    }
                }
            } else {
                val invalidPhysical = physicalDieText.isNotBlank() && activeDieValue == null
                OutlinedTextField(
                    value = physicalDieText,
                    onValueChange = { physicalDieText = it.filter(Char::isDigit).take(2) },
                    label = { Text("Physical d20 Result (1–20)") },
                    isError = invalidPhysical,
                    supportingText = {
                        Text(
                            if (invalidPhysical) {
                                "Enter a die roll between 1 and 20."
                            } else if (totalInitiative != null) {
                                "d20 [$activeDieValue] $modStr = Total $totalInitiative"
                            } else {
                                "Your DEX modifier ($modStr) is applied automatically."
                            },
                        )
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            errorMessage?.let { err ->
                StatusFeedbackBanner(
                    severity = BannerSeverity.ERROR,
                    message = err,
                )
            }

            StatusFeedbackBanner(
                severity = BannerSeverity.OFFLINE_WARNING,
                message = "Locks after submission — ask your DM if you need an edit or tie break.",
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
                    text = totalInitiative?.let { "Submit Initiative ($it)" } ?: "Submit Initiative",
                    enabled = totalInitiative != null && !isSubmitting,
                    loading = isSubmitting,
                    onClick = { totalInitiative?.let(onSubmit) },
                    modifier = Modifier.weight(1.5f),
                )
            }
            Spacer(modifier = Modifier.height(DndDimens.lg))
        }
    }
}
