package com.dndcompanion.feature.dm

import android.annotation.SuppressLint
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.webkit.WebSettings
import android.webkit.WebView
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.dndcompanion.R
import com.dndcompanion.core.audio.DndSfx
import com.dndcompanion.core.audio.LocalDndSoundManager
import com.dndcompanion.core.data.repository.EncounterDto
import com.dndcompanion.core.data.repository.EncounterMonsterDto
import com.dndcompanion.core.data.repository.InitiativeEntryDto
import com.dndcompanion.core.data.repository.PartyMemberRosterItem
import com.dndcompanion.core.data.rules.SrdArtMapper
import com.dndcompanion.core.designsystem.BevelPrimaryButton
import com.dndcompanion.core.designsystem.DndDimens
import com.dndcompanion.core.designsystem.DndRpgTacticalCard
import com.dndcompanion.core.designsystem.DndSectionHeader
import com.dndcompanion.core.designsystem.DndTextStyles
import com.dndcompanion.core.designsystem.DndThemeTokens
import com.dndcompanion.core.designsystem.Hero2DAvatarPortrait
import com.dndcompanion.core.model.formatSignedModifier
import android.graphics.Color as AndroidColor

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DmCombatEmptyArenaCard(
    arenaBannerRes: Int,
    isDark: Boolean,
    enabled: Boolean,
    partySize: Int,
    onStartEncounter: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.25.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.58f)),
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = arenaBannerRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alpha = if (isDark) 0.52f else 0.80f,
                modifier = Modifier.matchParentSize(),
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to MaterialTheme.colorScheme.surfaceContainer.copy(alpha = if (isDark) 0.52f else 0.30f),
                            0.55f to MaterialTheme.colorScheme.surfaceContainer.copy(alpha = if (isDark) 0.88f else 0.78f),
                            1.0f to MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.97f),
                        ),
                    ),
            )
            Column(
                modifier = Modifier.padding(DndDimens.lg),
                verticalArrangement = Arrangement.spacedBy(DndDimens.md),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary),
                        modifier = Modifier.size(40.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_gi_crossed_swords),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(21.dp),
                            )
                        }
                    }
                    Column {
                        DndSectionHeader("BATTLE BOARD STANDBY")
                        Text(
                            text = "The Arena Awaits",
                            style = DndTextStyles.displayHero,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }

                Text(
                    text = "Rally your $partySize party hero${if (partySize == 1) "" else "es"}, summon foes from the Bestiary, and command turn order in real time.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    listOf(
                        "1. Open Battle" to R.drawable.ic_gi_crossed_swords,
                        "2. Gather Foes" to R.drawable.ic_gi_dragon_head,
                        "3. Command Turns" to R.drawable.ic_gi_rolling_dices,
                    ).forEach { (stepLabel, iconRes) ->
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.92f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(
                                    painter = painterResource(id = iconRes),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(13.dp),
                                )
                                Text(
                                    text = stepLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }

                BevelPrimaryButton(
                    text = "Start Combat Encounter",
                    onClick = onStartEncounter,
                    enabled = enabled,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
fun DmCombatHeaderAndTurnTrack(
    encounter: EncounterDto,
    entries: List<InitiativeEntryDto>,
    heroesById: Map<Long, PartyMemberRosterItem>,
    monstersById: Map<Long, EncounterMonsterDto>,
    selectedEntryId: Long?,
    isArchived: Boolean,
    onNextTurn: () -> Unit,
    onSelectEntry: (Long) -> Unit,
) {
    val activeIdx = encounter.activeTurnIndex.coerceIn(0, (entries.size - 1).coerceAtLeast(0))
    val activeEntry = entries.getOrNull(activeIdx)
    val activeName = activeEntry?.let { entry ->
        if (entry.participantType == "character") {
            heroesById[entry.participantId]?.name
        } else {
            monstersById[entry.participantId]?.instanceLabel
        }
    }
    val heroCount = entries.count { it.participantType == "character" }
    val foeCount = entries.count { it.participantType == "monster_instance" }
    val trackState = rememberLazyListState()

    LaunchedEffect(activeIdx, entries.size) {
        if (entries.isNotEmpty() && activeIdx in entries.indices) {
            trackState.animateScrollToItem(activeIdx)
        }
    }

    DndRpgTacticalCard(
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        accentColor = MaterialTheme.colorScheme.primary,
        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.72f),
        contentPadding = PaddingValues(14.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)),
                    ) {
                        Text(
                            text = "ROUND ${encounter.roundNumber}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.8.sp,
                            ),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                        )
                    }
                    Text(
                        text = if (entries.isEmpty()) "0 Ready" else "$heroCount Heroes · $foeCount Foes",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    text = activeName?.let { "$it's Turn" } ?: "Awaiting Combatants",
                    style = DndTextStyles.titleBar,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            BevelPrimaryButton(
                text = "Next Turn →",
                onClick = onNextTurn,
                enabled = entries.isNotEmpty() && !isArchived,
            )
        }

        if (entries.isNotEmpty()) {
            LazyRow(
                state = trackState,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 4.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                itemsIndexed(entries, key = { _, e -> e.id }) { idx, entry ->
                    val isActive = idx == activeIdx
                    val isSelected = selectedEntryId == entry.id
                    val hero = if (entry.participantType == "character") heroesById[entry.participantId] else null
                    val monster = if (entry.participantType == "monster_instance") monstersById[entry.participantId] else null
                    val isDown = when {
                        hero != null -> hero.state.currentHp <= 0
                        monster != null -> monster.currentHp <= 0
                        else -> false
                    }
                    val tokenName = hero?.name ?: monster?.instanceLabel ?: "#${entry.participantId}"
                    val tokenScale by animateFloatAsState(
                        targetValue = if (isActive) 1.07f else 0.96f,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "turn_token_${entry.id}",
                    )
                    val ringColor = when {
                        isDown -> MaterialTheme.colorScheme.error
                        isActive -> MaterialTheme.colorScheme.primary
                        hero != null -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.72f)
                        else -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.72f)
                    }

                    Surface(
                        onClick = { onSelectEntry(entry.id) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isActive) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f)
                        } else if (isSelected) {
                            MaterialTheme.colorScheme.surfaceContainerHighest
                        } else {
                            MaterialTheme.colorScheme.surfaceContainer
                        },
                        border = BorderStroke(
                            width = if (isActive) 1.8.dp else 1.dp,
                            color = ringColor,
                        ),
                        modifier = Modifier
                            .width(72.dp)
                            .graphicsLayer {
                                scaleX = tokenScale
                                scaleY = tokenScale
                            },
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Box(modifier = Modifier.size(44.dp)) {
                                Surface(
                                    shape = CircleShape,
                                    border = BorderStroke(1.8.dp, ringColor),
                                    modifier = Modifier.fillMaxSize(),
                                ) {
                                    if (hero != null) {
                                        Hero2DAvatarPortrait(
                                            species = hero.species,
                                            className = hero.className,
                                            appearance = hero.avatarAppearance,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .clip(CircleShape),
                                        )
                                    } else {
                                        val monArt = monster?.let { SrdArtMapper.monsterPortraitDrawable(it.instanceLabel) }
                                        if (monArt != null) {
                                            Image(
                                                painter = painterResource(id = monArt),
                                                contentDescription = null,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .clip(CircleShape),
                                            )
                                        } else {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Icon(
                                                    painter = painterResource(id = R.drawable.ic_gi_dragon_head),
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.tertiary,
                                                    modifier = Modifier.size(20.dp),
                                                )
                                            }
                                        }
                                    }
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHighest,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.surface),
                                    modifier = Modifier.align(Alignment.BottomEnd),
                                ) {
                                    Text(
                                        text = "${entry.initiativeScore}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                        ),
                                        color = if (isActive) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                                    )
                                }
                            }
                            Text(
                                text = tokenName,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                                ),
                                color = if (isActive) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        } else {
            Text(
                text = "Tap Roll d20 below or + Add Monster to build the turn track.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun DmAwaitingInitiativeCard(
    missingHeroes: List<PartyMemberRosterItem>,
    enabled: Boolean,
    onOpenHeroInitOverride: (PartyMemberRosterItem) -> Unit,
) {
    DndRpgTacticalCard(
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        accentColor = MaterialTheme.colorScheme.secondary,
        borderColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.50f),
        contentPadding = PaddingValues(14.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        DndSectionHeader("WAITING ON ROLLS (${missingHeroes.size})")
        Text(
            text = "Players roll on their own screens — or tap Roll d20 to roll for them.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        missingHeroes.forEach { hero ->
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.65f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = CircleShape,
                        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)),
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
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = hero.name,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${hero.className} · DEX ${formatSignedModifier(hero.dexModifier)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Surface(
                        onClick = { onOpenHeroInitOverride(hero) },
                        enabled = enabled,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)),
                        modifier = Modifier.defaultMinSize(minHeight = 40.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_gi_dice_twenty_faces_twenty),
                                contentDescription = null,
                                modifier = Modifier.size(15.dp),
                            )
                            Text(
                                text = "Roll d20",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DmCombatantBattleCard(
    entry: InitiativeEntryDto,
    hero: PartyMemberRosterItem?,
    monster: EncounterMonsterDto?,
    isActive: Boolean,
    isSelected: Boolean,
    isTieUp: Boolean,
    isTieDown: Boolean,
    enabled: Boolean,
    onSelect: () -> Unit,
    onEditScore: () -> Unit,
    onMoveTie: (Int) -> Unit,
    onQuickAdjustHeroHp: (PartyMemberRosterItem, Int) -> Unit,
    onEditHeroHpFull: (PartyMemberRosterItem) -> Unit,
    onEditHeroFx: (PartyMemberRosterItem) -> Unit,
    onAdjustMonsterHp: (Long, Int) -> Unit,
    onEditMonsterCustomHp: (EncounterMonsterDto) -> Unit,
    onEditMonsterVis: (EncounterMonsterDto) -> Unit,
) {
    val rowTitle = hero?.name ?: monster?.instanceLabel ?: "Combatant #${entry.participantId}"
    val currentHp = hero?.state?.currentHp ?: monster?.currentHp ?: 0
    val maxHp = hero?.state?.maxHp ?: monster?.maxHp ?: 0
    val isDown = (hero != null || monster != null) && currentHp <= 0
    val isHero = hero != null
    val rawProgress = if (maxHp > 0) (currentHp.toFloat() / maxHp.toFloat()).coerceIn(0f, 1f) else 0f
    val hpProgress by animateFloatAsState(targetValue = rawProgress, label = "combat_hp_${entry.id}")
    val hpColor = when {
        isDown -> MaterialTheme.colorScheme.error
        rawProgress <= 0.5f -> DndThemeTokens.extendedColors.hpBloodied
        else -> DndThemeTokens.extendedColors.hpHealthy
    }
    val sideAccent = when {
        isDown -> MaterialTheme.colorScheme.error
        isActive -> MaterialTheme.colorScheme.primary
        isHero -> MaterialTheme.colorScheme.secondary
        else -> MaterialTheme.colorScheme.tertiary
    }

    Surface(
        onClick = onSelect,
        color = when {
            isDown -> MaterialTheme.colorScheme.errorContainer
            isActive -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.88f)
            isSelected -> MaterialTheme.colorScheme.surfaceContainerHigh
            else -> MaterialTheme.colorScheme.surfaceContainer
        },
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            width = if (isActive || isSelected) 2.dp else 1.dp,
            color = sideAccent.copy(alpha = if (isActive || isSelected || isDown) 1f else 0.50f),
        ),
        shadowElevation = if (isActive) 5.dp else 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Avatar Token
                Surface(
                    shape = CircleShape,
                    border = BorderStroke(1.8.dp, sideAccent),
                    modifier = Modifier.size(46.dp),
                ) {
                    if (hero != null) {
                        Hero2DAvatarPortrait(
                            species = hero.species,
                            className = hero.className,
                            appearance = hero.avatarAppearance,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape),
                        )
                    } else {
                        val monRes = monster?.let { SrdArtMapper.monsterPortraitDrawable(it.instanceLabel) }
                        if (monRes != null) {
                            Image(
                                painter = painterResource(id = monRes),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape),
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_gi_dragon_head),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                    }
                }

                // Tappable Initiative Badge
                Surface(
                    onClick = { if (enabled) onEditScore() },
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, sideAccent.copy(alpha = 0.65f)),
                    modifier = Modifier.defaultMinSize(42.dp, 42.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text("INIT", style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${entry.initiativeScore}", style = DndTextStyles.statCompact, color = sideAccent)
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = rowTitle,
                            style = DndTextStyles.titleBar,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (isActive) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary,
                            ) {
                                Text(
                                    text = "ACTIVE",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                    ),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                )
                            }
                        } else if (isTieUp || isTieDown) {
                            Text(
                                text = "TIE ↑↓",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.tertiary,
                            )
                        }
                    }
                    Text(
                        text = when {
                            hero != null -> "Hero · AC ${hero.baseAc} · $currentHp/$maxHp HP" +
                                if (hero.state.tempHp > 0) " (+${hero.state.tempHp})" else ""
                            monster != null -> "Foe · AC ${monster.ac} · $currentHp/$maxHp HP"
                            else -> entry.participantType
                        },
                        style = DndTextStyles.statCompact,
                        color = if (isDown) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (maxHp > 0) {
                        LinearProgressIndicator(
                            progress = { hpProgress },
                            color = hpColor,
                            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape),
                        )
                    }
                }

                if (isTieUp) {
                    IconButton(
                        onClick = { onMoveTie(-1) },
                        modifier = Modifier.defaultMinSize(40.dp, 40.dp),
                    ) {
                        Icon(Icons.Rounded.ArrowUpward, contentDescription = "Move Up Tie")
                    }
                }
                if (isTieDown) {
                    IconButton(
                        onClick = { onMoveTie(+1) },
                        modifier = Modifier.defaultMinSize(40.dp, 40.dp),
                    ) {
                        Icon(Icons.Rounded.ArrowDownward, contentDescription = "Move Down Tie")
                    }
                }
            }

            // Quick HP Chips (-10, -5, -1, +1, +5, Custom) for BOTH Heroes and Monsters + FX / Vis button
            if (hero != null || monster != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    listOf(-10, -5, -1, +1, +5).forEach { delta ->
                        val isDamage = delta < 0
                        Surface(
                            onClick = {
                                if (hero != null) {
                                    onQuickAdjustHeroHp(hero, delta)
                                } else if (monster != null) {
                                    onAdjustMonsterHp(monster.id, (monster.currentHp + delta).coerceIn(0, monster.maxHp))
                                }
                            },
                            enabled = enabled,
                            color = if (isDamage) {
                                MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.72f)
                            } else {
                                DndThemeTokens.extendedColors.hpHealthy.copy(alpha = 0.22f)
                            },
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(
                                1.dp,
                                if (isDamage) MaterialTheme.colorScheme.error.copy(alpha = 0.45f)
                                else DndThemeTokens.extendedColors.hpHealthy.copy(alpha = 0.55f),
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 36.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = if (delta > 0) "+$delta" else "$delta",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (isDamage) MaterialTheme.colorScheme.onErrorContainer else DndThemeTokens.extendedColors.hpHealthy,
                                )
                            }
                        }
                    }

                    Surface(
                        onClick = {
                            if (hero != null) onEditHeroHpFull(hero)
                            else if (monster != null) onEditMonsterCustomHp(monster)
                        },
                        enabled = enabled,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)),
                        modifier = Modifier.defaultMinSize(minHeight = 36.dp),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 8.dp),
                        ) {
                            Text(
                                text = "Custom",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                    }

                    Surface(
                        onClick = {
                            if (hero != null) onEditHeroFx(hero)
                            else if (monster != null) onEditMonsterVis(monster)
                        },
                        enabled = enabled,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.defaultMinSize(minHeight = 36.dp),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 8.dp),
                        ) {
                            Text(
                                text = if (hero != null) {
                                    if (hero.effects.isNotEmpty()) "FX(${hero.effects.size})" else "FX"
                                } else "Vis",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }

            if (hero != null && hero.effects.isNotEmpty()) {
                Text(
                    text = "Effects: " + hero.effects.joinToString(" · ") { it.name },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.tertiary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (monster != null) {
                val vis = monster.visibilityConfig
                val sharedList = buildList {
                    if (vis.name) add("Name")
                    if (vis.healthTier) add("Tier")
                    if (vis.exactHp) add("HP")
                    if (vis.ac) add("AC")
                }
                val hiddenList = buildList {
                    if (!vis.name) add("Name")
                    if (!vis.exactHp) add("HP")
                    if (!vis.ac) add("AC")
                }
                val summary = buildString {
                    append("Players see: ")
                    append(if (sharedList.isEmpty()) "None" else sharedList.joinToString(", "))
                    if (hiddenList.isNotEmpty()) {
                        append(" · Hidden: ")
                        append(hiddenList.joinToString(", "))
                    }
                }
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                    shape = MaterialTheme.shapes.extraSmall,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = summary,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun DmCustomMonsterHpDialog(
    monster: EncounterMonsterDto,
    onDismiss: () -> Unit,
    onSave: (Int) -> Unit,
) {
    var hpText by remember(monster.id, monster.currentHp) { mutableStateOf(monster.currentHp.toString()) }
    val parsedHp = hpText.toIntOrNull()?.coerceIn(0, monster.maxHp)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Adjust HP · ${monster.instanceLabel}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(DndDimens.sm)) {
                Text(
                    text = "Current: ${monster.currentHp} / ${monster.maxHp} HP (AC ${monster.ac})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = hpText,
                    onValueChange = { hpText = it.filter(Char::isDigit).take(4) },
                    label = { Text("Set Exact HP (0–${monster.maxHp})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { parsedHp?.let(onSave) },
                enabled = parsedHp != null,
            ) { Text("Apply HP") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

@Composable
fun DmInteractiveCombatActionButton(
    label: String,
    iconRes: Int,
    isDanger: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val soundManager = LocalDndSoundManager.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.96f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "combat_action_btn_$label",
    )

    val accent = if (isDanger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
    val containerStart = if (isDanger) {
        MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.85f)
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val containerEnd = if (isDanger) {
        MaterialTheme.colorScheme.error.copy(alpha = 0.24f)
    } else {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
    }
    val contentColor = if (isDanger) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSurface

    Surface(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            soundManager?.play(DndSfx.UI_CLICK)
            onClick()
        },
        enabled = enabled,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(14.dp),
        color = Color.Transparent,
        border = BorderStroke(
            width = 1.25.dp,
            color = accent.copy(alpha = if (enabled) 0.72f else 0.30f),
        ),
        shadowElevation = if (isPressed) 0.dp else 3.dp,
        modifier = modifier
            .defaultMinSize(minHeight = 50.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(listOf(containerStart, containerEnd)))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = accent.copy(alpha = 0.20f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
                    modifier = Modifier.size(28.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            painter = painterResource(id = iconRes),
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(15.dp),
                        )
                    }
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = contentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun DmEndEncounterConfirmDialog(
    roundNumber: Int,
    heroesStanding: Int,
    totalHeroes: Int,
    foesDefeated: Int,
    totalFoes: Int,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val soundManager = LocalDndSoundManager.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.errorContainer,
                    border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.error),
                    modifier = Modifier.size(38.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_gi_tower_flag),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                }
                Column {
                    Text("End Combat Encounter?", style = DndTextStyles.titleBar)
                    Text(
                        text = "BATTLE SUMMARY",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.5.sp,
                            letterSpacing = 0.8.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(DndDimens.sm)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    EndBattleStatPill(
                        label = "Round",
                        value = "$roundNumber",
                        accent = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f),
                    )
                    EndBattleStatPill(
                        label = "Heroes",
                        value = "$heroesStanding/$totalHeroes",
                        accent = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.weight(1f),
                    )
                    EndBattleStatPill(
                        label = "Foes Down",
                        value = "$foesDefeated/$totalFoes",
                        accent = MaterialTheme.colorScheme.error,
                        modifier = Modifier.weight(1f),
                    )
                }
                Text(
                    text = "Ending this encounter closes the turn tracker and clears the battle board. Hero HP, conditions, and loot remain saved.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    soundManager?.play(DndSfx.UI_CLICK)
                    onConfirm()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError,
                ),
            ) {
                Text("End Encounter", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Keep Fighting")
            }
        },
    )
}

@Composable
private fun EndBattleStatPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(value, style = DndTextStyles.statCompact, color = accent, maxLines = 1)
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

/**
 * Lightweight on-demand Three.js Round Start burst overlay.
 * Passes through all touch input and disposes the WebView automatically once complete.
 */
@SuppressLint("SetJavaScriptEnabled", "ClickableViewAccessibility")
@Composable
fun ThreeDRoundBurstOverlay(
    roundNumber: Int,
    modifier: Modifier = Modifier,
) {
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    DisposableEffect(roundNumber) {
        onDispose {
            webViewRef?.let { wv ->
                wv.evaluateJavascript("if (window.setPaused) { window.setPaused(true); }", null)
                wv.onPause()
                wv.stopLoading()
                wv.destroy()
            }
            webViewRef = null
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { context ->
                WebView(context).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                    )
                    setBackgroundColor(AndroidColor.TRANSPARENT)
                    setLayerType(View.LAYER_TYPE_HARDWARE, null)
                    overScrollMode = View.OVER_SCROLL_NEVER
                    isVerticalScrollBarEnabled = false
                    isHorizontalScrollBarEnabled = false
                    isClickable = false
                    isFocusable = false
                    setOnTouchListener { _, _: MotionEvent -> false }

                    settings.apply {
                        javaScriptEnabled = true
                        allowFileAccess = true
                        @Suppress("DEPRECATION")
                        allowFileAccessFromFileURLs = true
                        cacheMode = WebSettings.LOAD_DEFAULT
                    }

                    loadUrl("file:///android_asset/hero_stage/round_burst.html?round=$roundNumber")
                    webViewRef = this
                }
            },
            onRelease = { view ->
                view.stopLoading()
                view.destroy()
                webViewRef = null
            },
        )
    }
}
