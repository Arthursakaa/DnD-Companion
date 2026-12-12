package com.dndcompanion.feature.player

import android.provider.Settings
import androidx.annotation.DrawableRes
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
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextAlign
import com.dndcompanion.R
import com.dndcompanion.core.audio.DndSfx
import com.dndcompanion.core.audio.LocalDndSoundManager
import com.dndcompanion.core.data.rules.SrdArtMapper
import com.dndcompanion.core.designsystem.BannerSeverity
import com.dndcompanion.core.designsystem.BevelPrimaryButton
import com.dndcompanion.core.designsystem.DndDimens
import com.dndcompanion.core.designsystem.DndLivePulseBadge
import com.dndcompanion.core.designsystem.DndMultiDiceBottomSheet
import com.dndcompanion.core.designsystem.DndPolyhedralDiceTray
import com.dndcompanion.core.designsystem.DndSectionHeader
import com.dndcompanion.core.designsystem.DndTextStyles
import com.dndcompanion.core.designsystem.DndThemeTokens
import com.dndcompanion.core.designsystem.Hero2DAvatarPortrait
import com.dndcompanion.core.designsystem.HpBarAndReadout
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
        val isDark = DndThemeTokens.isDark
        val arenaRes = if (isDark) R.drawable.ui_header_combat_arena_dark else R.drawable.ui_header_combat_arena_vellum
        val surfaceColor = MaterialTheme.colorScheme.surfaceContainer

        val effectiveLevel = myState?.campaignLevel ?: myProfile?.baseLevel ?: 1
        val initBonus = myProfile?.let {
            calculateDnd2024InitiativeBonus(it.dexterity, effectiveLevel, it.originFeat)
        } ?: 0
        val initModStr = formatSignedModifier(initBonus)

        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(contentPadding)
                .consumeWindowInsets(contentPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 840.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(DndDimens.lg),
                verticalArrangement = Arrangement.spacedBy(DndDimens.md),
            ) {
                // 1. ARENA STANDBY + INTERACTIVE 3D THREE.JS MULTI-POLYHEDRAL DICE TRAY (d4–d100)
                OrnamentalCard(
                    containerColor = surfaceColor,
                    borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.72f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = arenaRes),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            alpha = if (isDark) 0.48f else 0.78f,
                            modifier = Modifier.matchParentSize(),
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.verticalGradient(
                                        0.0f to surfaceColor.copy(alpha = if (isDark) 0.55f else 0.30f),
                                        0.50f to surfaceColor.copy(alpha = if (isDark) 0.80f else 0.65f),
                                        1.0f to surfaceColor.copy(alpha = if (isDark) 0.96f else 0.92f),
                                    ),
                                ),
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 22.dp, vertical = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(DndDimens.sm),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_gi_crossed_swords),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    DndSectionHeader("COMBAT ARENA")
                                }
                                DndLivePulseBadge(
                                    label = when {
                                        state.isArchived -> "Archived"
                                        state.isRealtimeLive -> "Standby"
                                        else -> "Syncing"
                                    },
                                    isLive = state.isRealtimeLive,
                                    isWarning = !state.isRealtimeLive,
                                )
                            }

                            DndPolyhedralDiceTray(
                                defaultModifier = initBonus,
                                headerLabel = "3D DICE",
                            )

                            Text(
                                text = "Waiting for your Dungeon Master to start combat — pick any D&D die (d4–d100) above to roll checks or warm up.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }

                // 2. HERO COMBAT READINESS CARD
                if (myProfile != null && myState != null) {
                    val app = myProfile.resolvedAvatarAppearance()
                    val equippedWeapon = app.equippedWeaponName.ifBlank {
                        app.weaponId.takeIf { it.isNotBlank() && it != "none" }
                            ?.replace("_", " ")
                            ?.replaceFirstChar(Char::uppercase)
                            ?: "Unarmed"
                    }
                    Surface(
                        color = surfaceColor,
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(DndDimens.md),
                            verticalArrangement = Arrangement.spacedBy(DndDimens.sm),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = DndThemeTokens.extendedColors.alcoveBackdrop,
                                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.75f)),
                                    modifier = Modifier.size(48.dp),
                                ) {
                                    Hero2DAvatarPortrait(
                                        species = myProfile.species,
                                        className = myProfile.className,
                                        appearance = app,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(CircleShape),
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    DndSectionHeader("COMBAT READINESS")
                                    Text(
                                        text = "${myProfile.name} · ${myProfile.className} Lv $effectiveLevel",
                                        style = DndTextStyles.titleBar,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                            HpBarAndReadout(
                                currentHp = myState.currentHp,
                                maxHp = myState.maxHp,
                                tempHp = myState.tempHp,
                                caption = "DM Synced",
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
                            ) {
                                CombatReadinessPill("AC", "${myProfile.baseAc}", Modifier.weight(1f))
                                CombatReadinessPill("INIT", initModStr, Modifier.weight(1f))
                                CombatReadinessPill("SPEED", "${myProfile.speedFt} ft", Modifier.weight(1f))
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f),
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_gi_broadsword),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = "Ready Weapon: $equippedWeapon",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                    }
                }

                // 3. CLEAR 3-STEP COMBAT FLOW GUIDE
                Surface(
                    color = surfaceColor,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(DndDimens.md),
                        verticalArrangement = Arrangement.spacedBy(DndDimens.sm),
                    ) {
                        DndSectionHeader("HOW LIVE COMBAT WORKS")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(DndDimens.xs),
                        ) {
                            CombatGuideChip("1", R.drawable.ic_gi_crown, "DM Starts", "Encounter opens", Modifier.weight(1f))
                            CombatGuideChip("2", R.drawable.ic_gi_dice_twenty_faces_twenty, "Roll Init", "3D d20 or tabletop", Modifier.weight(1f))
                            CombatGuideChip("3", R.drawable.ic_gi_crossed_swords, "Take Turns", "Live HP & enemies", Modifier.weight(1f))
                        }
                    }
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

    Box(
        modifier = modifier
            .fillMaxSize()
            .consumeWindowInsets(contentPadding),
        contentAlignment = Alignment.TopCenter,
    ) {
    LazyColumn(
        contentPadding = PaddingValues(
            start = DndDimens.lg,
            end = DndDimens.lg,
            top = contentPadding.calculateTopPadding() + DndDimens.md,
            bottom = contentPadding.calculateBottomPadding() + DndDimens.xl,
        ),
        verticalArrangement = Arrangement.spacedBy(DndDimens.md),
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 840.dp),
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
                        Surface(
                            shape = CircleShape,
                            border = BorderStroke(
                                width = 1.25.dp,
                                color = MaterialTheme.colorScheme.primary.copy(alpha = if (isActive) 0.9f else 0.55f),
                            ),
                            modifier = Modifier.size(42.dp),
                        ) {
                            Hero2DAvatarPortrait(
                                species = ally.species,
                                className = ally.className,
                                appearance = ally.avatarAppearance,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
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

                            val soundManager = LocalDndSoundManager.current
                            OutlinedButton(
                                onClick = {
                                    rolledD20 = Random.nextInt(1, 21)
                                    rollSeq += 1
                                    soundManager?.play(DndSfx.DICE_ROLL)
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

@Composable
private fun CombatReadinessPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.8f),
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = value,
                style = DndTextStyles.statValue,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun CombatGuideChip(
    step: String,
    @DrawableRes iconRes: Int,
    title: String,
    caption: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f),
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(step, style = DndTextStyles.statCompact, color = MaterialTheme.colorScheme.primary)
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(15.dp),
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                textAlign = TextAlign.Center,
            )
            Text(
                text = caption,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                textAlign = TextAlign.Center,
            )
        }
    }
}
