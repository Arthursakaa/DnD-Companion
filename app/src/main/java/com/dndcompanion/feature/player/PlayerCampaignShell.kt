package com.dndcompanion.feature.player

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.SportsKabaddi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dndcompanion.core.designsystem.BannerSeverity
import com.dndcompanion.core.designsystem.BevelPrimaryButton
import com.dndcompanion.core.designsystem.DndDimens
import com.dndcompanion.core.designsystem.DndSectionHeader
import com.dndcompanion.core.designsystem.DndTextStyles
import com.dndcompanion.core.designsystem.HpBarAndReadout
import com.dndcompanion.core.designsystem.StatusFeedbackBanner
import com.dndcompanion.core.model.abilityModifier
import com.dndcompanion.core.model.formatSignedModifier
import com.dndcompanion.core.model.proficiencyBonusForLevel

private enum class PlayerShellTab(val label: String) {
    CHARACTER("Character"),
    COMBAT("Combat"),
    CAMPAIGN("Campaign"),
}

/**
 * Adaptive Player Campaign Shell hosting:
 * - SCR-C01 Character Picker (auto-shown if Player has no active hero in this campaign)
 * - SCR-P01 Hero Sanctuary Showcase
 * - SCR-P02 Traditional Character Sheet (reading the exact same live StateFlow)
 * - SCR-P03 Player Combat (waiting state ready for Sprint 3 Combat/Initiative)
 * - SCR-P04 Player Campaign Directory & Membership
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerCampaignShell(
    viewModel: PlayerCampaignViewModel,
    onExitCampaign: () -> Unit,
    onCreateCharacter: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var showTraditionalSheet by rememberSaveable { mutableStateOf(false) }
    var showHeroPickerOverlay by rememberSaveable { mutableStateOf(false) }

    if (state.isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    if (state.needsCharacterAssignment || showHeroPickerOverlay) {
        CharacterPickerScreen(
            campaignName = state.campaign.name,
            characters = state.availableCharacters,
            isSubmitting = state.isSubmittingAction,
            errorMessage = state.errorMessage,
            onBack = {
                if (showHeroPickerOverlay && !state.needsCharacterAssignment) {
                    showHeroPickerOverlay = false
                } else {
                    onExitCampaign()
                }
            },
            onCreateCharacter = onCreateCharacter,
            onSelectHero = { profile ->
                viewModel.assignHero(profile) {
                    showHeroPickerOverlay = false
                }
            },
        )
        return
    }

    if (showTraditionalSheet) {
        PlayerTraditionalSheetScreen(
            state = state,
            onBack = { showTraditionalSheet = false },
            onToggleExtraVisibility = viewModel::toggleExtraVisibility,
        )
        return
    }

    NavigationSuiteScaffold(
        modifier = modifier,
        navigationSuiteItems = {
            PlayerShellTab.entries.forEachIndexed { idx, tab ->
                item(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    icon = {
                        Icon(
                            imageVector = when (tab) {
                                PlayerShellTab.CHARACTER -> Icons.Rounded.Person
                                PlayerShellTab.COMBAT -> Icons.Rounded.SportsKabaddi
                                PlayerShellTab.CAMPAIGN -> Icons.Rounded.Groups
                            },
                            contentDescription = tab.label,
                        )
                    },
                    label = { Text(tab.label) },
                )
            }
        },
    ) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface,
                    ),
                    navigationIcon = {
                        IconButton(
                            onClick = onExitCampaign,
                            modifier = Modifier.defaultMinSize(DndDimens.minTouchTarget, DndDimens.minTouchTarget),
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to Campaigns")
                        }
                    },
                    title = {
                        Column {
                            Text(state.campaign.name, style = DndTextStyles.titleBar)
                            Text(
                                text = if (state.isRealtimeLive) "Player · DM Synced" else "Player · Connecting...",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    },
                    actions = {
                        Surface(
                            shape = CircleShape,
                            color = if (state.isRealtimeLive) {
                                MaterialTheme.colorScheme.secondaryContainer
                            } else {
                                MaterialTheme.colorScheme.errorContainer
                            },
                            modifier = Modifier.padding(end = DndDimens.md),
                        ) {
                            Text(
                                text = if (state.isRealtimeLive) "● Live" else "Offline",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (state.isRealtimeLive) {
                                    MaterialTheme.colorScheme.onSecondaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onErrorContainer
                                },
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    },
                )
            },
        ) { innerPadding ->
            when (selectedTab) {
                0 -> PlayerShowcaseTabContent(
                    state = state,
                    contentPadding = innerPadding,
                    onOpenTraditionalSheet = { showTraditionalSheet = true },
                    onPrivateNoteChanged = viewModel::onPrivateNoteChanged,
                    onSavePrivateNote = viewModel::savePrivateNote,
                    onRetryLoad = viewModel::refreshAll,
                )

                1 -> PlayerCombatTabContent(
                    state = state,
                    contentPadding = innerPadding,
                    onSubmitInitiative = viewModel::submitInitiative,
                )

                2 -> PlayerCampaignTabContent(
                    state = state,
                    contentPadding = innerPadding,
                    onSwitchHero = { showHeroPickerOverlay = true },
                    onRemoveHero = viewModel::removeActiveHero,
                    onLeaveCampaign = { viewModel.leaveCampaign(onLeft = onExitCampaign) },
                )
            }
        }
    }
}

/**
 * SCR-P02 — Traditional Character Sheet reading the exact same live StateFlow as SCR-P01.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlayerTraditionalSheetScreen(
    state: PlayerCampaignUiState,
    onBack: () -> Unit,
    onToggleExtraVisibility: (String) -> Unit,
) {
    val profile = state.linkedProfile ?: return
    val ccs = state.activeState ?: return

    Scaffold(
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
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to Showcase")
                    }
                },
                title = {
                    Column {
                        Text(profile.name, style = DndTextStyles.displayHero)
                        Text(
                            text = "Traditional Sheet · ${profile.species} ${profile.className} · Lv ${ccs.campaignLevel}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(DndDimens.lg),
            verticalArrangement = Arrangement.spacedBy(DndDimens.md),
        ) {
            HpBarAndReadout(
                currentHp = ccs.currentHp,
                maxHp = ccs.maxHp,
                tempHp = ccs.tempHp,
                caption = "Live Synced",
            )

            DndSectionHeader("ABILITY SCORES & MODIFIERS")
            val scores = listOf(
                "Strength" to profile.strength,
                "Dexterity" to profile.dexterity,
                "Constitution" to profile.constitution,
                "Intelligence" to profile.intelligence,
                "Wisdom" to profile.wisdom,
                "Charisma" to profile.charisma,
            )
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(DndDimens.md), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    scores.forEach { (name, value) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(name, style = MaterialTheme.typography.bodyMedium)
                            Text(
                                text = "$value (${formatSignedModifier(abilityModifier(value))})",
                                style = DndTextStyles.statCompact,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }

            DndSectionHeader("COMBAT LEDGER")
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(DndDimens.md), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Armor Class: ${profile.baseAc}", style = DndTextStyles.statCompact)
                    Text("Initiative: ${formatSignedModifier(abilityModifier(profile.dexterity))}", style = DndTextStyles.statCompact)
                    Text("Speed: ${profile.speedFt} ft.", style = DndTextStyles.statCompact)
                    Text("Proficiency Bonus: ${formatSignedModifier(proficiencyBonusForLevel(ccs.campaignLevel))}", style = DndTextStyles.statCompact)
                    Text("Hit Dice: ${profile.hitDice}", style = DndTextStyles.statCompact)
                }
            }

            DndSectionHeader("BIO & EXTRA FIELD VISIBILITY")
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                val options = listOf("public" to "Public to Party", "private" to "Private (DM + You)")
                options.forEachIndexed { idx, (key, label) ->
                    SegmentedButton(
                        selected = ccs.extraVisibility == key,
                        onClick = { onToggleExtraVisibility(key) },
                        enabled = !state.isArchived,
                        shape = SegmentedButtonDefaults.itemShape(index = idx, count = options.size),
                    ) {
                        Text(label)
                    }
                }
            }

            if (profile.backstory.isNotBlank()) {
                Text(
                    text = profile.backstory,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/**
 * SCR-P04 — Player Campaign Directory, Session Status & Hero Switching / Leave Campaign.
 */
@Composable
private fun PlayerCampaignTabContent(
    state: PlayerCampaignUiState,
    contentPadding: PaddingValues,
    onSwitchHero: () -> Unit,
    onRemoveHero: () -> Unit,
    onLeaveCampaign: () -> Unit,
) {
    var showRemoveDialog by rememberSaveable { mutableStateOf(false) }
    var showLeaveDialog by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .consumeWindowInsets(contentPadding)
            .verticalScroll(rememberScrollState())
            .padding(DndDimens.lg),
        verticalArrangement = Arrangement.spacedBy(DndDimens.md),
    ) {
        DndSectionHeader("SESSION STATUS")
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainer,
            shape = MaterialTheme.shapes.medium,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(DndDimens.md), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = state.activeSession?.let {
                        "Session #${it.sessionNumber} Live" + if (it.title.isNotBlank()) " · ${it.title}" else ""
                    } ?: "No Active Session",
                    style = DndTextStyles.titleBar,
                    color = if (state.activeSession != null) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "Campaign Status: ${state.campaign.status.uppercase()} · Invite: ${state.campaign.inviteCode}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        DndSectionHeader("ASSIGNED HERO")
        if (state.isArchived) {
            // UX-03 Archived Campaign Lock Strip
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(DndDimens.md),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
                ) {
                    Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text("Campaign Archived — Hero Switching Frozen", style = MaterialTheme.typography.labelLarge)
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
            ) {
                BevelPrimaryButton(
                    text = "Switch Hero",
                    onClick = onSwitchHero,
                    modifier = Modifier.weight(1f),
                )
                OutlinedButton(
                    onClick = { showRemoveDialog = true },
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = DndDimens.minTouchTarget),
                ) {
                    Text("Remove Hero")
                }
            }
        }

        DndSectionHeader("PARTY DIRECTORY (${state.members.size})")
        state.members.forEach { member ->
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = MaterialTheme.shapes.small,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = DndDimens.md, vertical = DndDimens.md),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(member.displayName, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = member.role.uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (member.role == "dm") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(DndDimens.sm))
        TextButton(
            onClick = { showLeaveDialog = true },
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = DndDimens.minTouchTarget),
        ) {
            Text("Leave Campaign", color = MaterialTheme.colorScheme.error)
        }
    }

    if (showRemoveDialog) {
        AlertDialog(
            onDismissRequest = { showRemoveDialog = false },
            title = { Text("Remove Hero from Campaign?") },
            text = { Text("Your global Character Profile stays intact in your Character Library.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showRemoveDialog = false
                        onRemoveHero()
                    },
                ) { Text("Remove") }
            },
            dismissButton = {
                TextButton(onClick = { showRemoveDialog = false }) { Text("Cancel") }
            },
        )
    }

    if (showLeaveDialog) {
        AlertDialog(
            onDismissRequest = { showLeaveDialog = false },
            title = { Text("Leave ${state.campaign.name}?") },
            text = { Text("You will lose access to this campaign until you rejoin with a valid invite code.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLeaveDialog = false
                        onLeaveCampaign()
                    },
                ) { Text("Leave", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showLeaveDialog = false }) { Text("Cancel") }
            },
        )
    }
}
