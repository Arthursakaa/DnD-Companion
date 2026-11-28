package com.dndcompanion.feature.dm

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsKabaddi
import androidx.compose.ui.res.painterResource
import com.dndcompanion.R
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dndcompanion.core.data.repository.EncounterMonsterDto
import com.dndcompanion.core.data.repository.PartyMemberRosterItem
import com.dndcompanion.core.designsystem.BevelPrimaryButton
import com.dndcompanion.core.designsystem.DndDimens
import com.dndcompanion.core.designsystem.DndSectionHeader
import com.dndcompanion.core.designsystem.DndTextStyles
import kotlin.random.Random

private enum class DmShellTab(val label: String) {
    CONTROL("Control"),
    COMBAT("Combat"),
    MONSTERS("Monsters"),
    CAMPAIGN("Campaign"),
}

/**
 * Adaptive DM Campaign Shell hosting SCR-D01..D05 + MOD-01, MOD-02, MOD-05.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DmCampaignShell(
    viewModel: DmCampaignViewModel,
    onExitCampaign: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var showSessionsSheet by rememberSaveable { mutableStateOf(false) }

    var hpTargetHero by remember { mutableStateOf<PartyMemberRosterItem?>(null) }
    var fxTargetHero by remember { mutableStateOf<PartyMemberRosterItem?>(null) }
    var levelTargetHero by remember { mutableStateOf<PartyMemberRosterItem?>(null) }
    var visTargetMonster by remember { mutableStateOf<EncounterMonsterDto?>(null) }

    if (state.isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    NavigationSuiteScaffold(
        modifier = modifier,
        navigationSuiteItems = {
            DmShellTab.entries.forEachIndexed { idx, tab ->
                item(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    icon = {
                        if (tab == DmShellTab.MONSTERS) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_gi_dragon_head),
                                contentDescription = tab.label,
                                modifier = Modifier.size(24.dp),
                            )
                        } else {
                            Icon(
                                imageVector = when (tab) {
                                    DmShellTab.CONTROL -> Icons.Rounded.Dashboard
                                    DmShellTab.COMBAT -> Icons.Rounded.SportsKabaddi
                                    DmShellTab.CAMPAIGN -> Icons.Rounded.Groups
                                    DmShellTab.MONSTERS -> Icons.Rounded.SportsKabaddi
                                },
                                contentDescription = tab.label,
                            )
                        }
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
                                text = "DM Control Center",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    },
                    actions = {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.padding(end = 6.dp),
                        ) {
                            Text(
                                text = "DM",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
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
                0 -> DmControlTabContent(
                    state = state,
                    contentPadding = innerPadding,
                    onToggleSession = viewModel::toggleSession,
                    onOpenSessions = { showSessionsSheet = true },
                    onJumpToCombat = { selectedTab = 1 },
                    onJumpToSettings = { selectedTab = 3 },
                    onEditHp = { hpTargetHero = it },
                    onEditEffects = { fxTargetHero = it },
                    onEditLevel = { levelTargetHero = it },
                    onRetry = viewModel::refreshAll,
                )

                1 -> DmCombatTabContent(
                    state = state,
                    contentPadding = innerPadding,
                    onStartEncounter = { viewModel.startNewEncounter() },
                    onEndEncounter = viewModel::endActiveEncounter,
                    onNextTurn = viewModel::advanceTurn,
                    onMoveInitEntry = viewModel::moveInitiativeEntry,
                    onAddPartyMember = { ccsId ->
                        viewModel.addPartyMemberToEncounter(ccsId, Random.nextInt(5, 21))
                    },
                    onJumpToMonsters = { selectedTab = 2 },
                    onAdjustMonsterHp = viewModel::updateMonsterHp,
                    onEditMonsterVis = { visTargetMonster = it },
                    onEditHeroHp = { hpTargetHero = it },
                    onEditHeroFx = { fxTargetHero = it },
                )

                2 -> DmMonstersTabContent(
                    state = state,
                    contentPadding = innerPadding,
                    onSearchChanged = viewModel::loadMonsterCatalog,
                    onAddMonsterToEncounter = { template ->
                        viewModel.addMonsterToEncounter(template)
                        selectedTab = 1
                    },
                    onCreateCustomMonster = viewModel::createCustomMonster,
                )

                3 -> DmSettingsTabContent(
                    state = state,
                    contentPadding = innerPadding,
                    onArchiveCampaign = { viewModel.archiveCampaign(onExitCampaign) },
                )
            }
        }
    }

    // SCR-D05 — Sessions History Sheet
    if (showSessionsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSessionsSheet = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = DndDimens.lg, vertical = DndDimens.sm),
                verticalArrangement = Arrangement.spacedBy(DndDimens.sm),
            ) {
                DndSectionHeader("SESSION HISTORY (${state.sessions.size})")
                if (state.sessions.isEmpty()) {
                    Text(
                        text = "No sessions recorded yet. Start your first session from the DM Control Center.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    state.sessions.forEach { session ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(DndDimens.md),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text("Session #${session.sessionNumber} · ${session.title}", style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    text = session.status.uppercase(),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (session.status == "active") MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(DndDimens.xl))
            }
        }
    }

    hpTargetHero?.let { hero ->
        DmHpAndDeathSavesSheet(
            hero = hero,
            onDismiss = { hpTargetHero = null },
            onSave = { hp, temp, succ, fail ->
                hpTargetHero = null
                viewModel.savePartyHpAndDeathSaves(hero.state.id, hp, temp, succ, fail)
            },
        )
    }

    fxTargetHero?.let { hero ->
        DmStatusEffectSheet(
            targetName = hero.name,
            existingEffects = hero.effects,
            srdConditions = state.srdConditions,
            onDismiss = { fxTargetHero = null },
            onApply = { cat, name, src, desc, dur, unit ->
                fxTargetHero = null
                viewModel.applyStatusEffect("character", hero.state.id, cat, name, src, desc, dur, unit)
            },
            onRemove = { id ->
                viewModel.removeStatusEffect(id)
            },
        )
    }

    levelTargetHero?.let { hero ->
        DmLevelUpdateDialog(
            hero = hero,
            onDismiss = { levelTargetHero = null },
            onSave = { newLv ->
                levelTargetHero = null
                viewModel.saveCampaignLevel(hero.state.id, newLv)
            },
        )
    }

    visTargetMonster?.let { monster ->
        MonsterVisibilitySheet(
            monster = monster,
            onDismiss = { visTargetMonster = null },
            onSave = { vis ->
                visTargetMonster = null
                viewModel.updateMonsterVisibility(monster.id, vis)
            },
        )
    }
}

/**
 * SCR-D02 — DM Combat & Initiative Tracker.
 */
@Composable
private fun DmCombatTabContent(
    state: DmCampaignUiState,
    contentPadding: PaddingValues,
    onStartEncounter: () -> Unit,
    onEndEncounter: () -> Unit,
    onNextTurn: () -> Unit,
    onMoveInitEntry: (Int, Int) -> Unit,
    onAddPartyMember: (Long) -> Unit,
    onJumpToMonsters: () -> Unit,
    onAdjustMonsterHp: (Long, Int) -> Unit,
    onEditMonsterVis: (EncounterMonsterDto) -> Unit,
    onEditHeroHp: (PartyMemberRosterItem) -> Unit,
    onEditHeroFx: (PartyMemberRosterItem) -> Unit,
) {
    val encounter = state.activeEncounter
    val heroesById = remember(state.partyRoster) { state.partyRoster.associateBy { it.state.id } }
    val monstersById = remember(state.encounterMonsters) { state.encounterMonsters.associateBy { it.id } }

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
            .consumeWindowInsets(contentPadding),
    ) {
        if (encounter == null) {
            item(key = "no_enc", contentType = "empty") {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = MaterialTheme.shapes.large,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(DndDimens.xl),
                        verticalArrangement = Arrangement.spacedBy(DndDimens.md),
                    ) {
                        DndSectionHeader("NO ACTIVE ENCOUNTER")
                        Text(
                            text = "Start an encounter in Prep Mode or live session, add Party Heroes & SRD Monsters, and run turns with one tap.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        BevelPrimaryButton(
                            text = "Start Combat Encounter",
                            onClick = onStartEncounter,
                            enabled = !state.isArchived,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        } else {
            item(key = "enc_header", contentType = "header") {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(DndDimens.md),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            DndSectionHeader("ROUND ${encounter.roundNumber} · ACTIVE TURN")
                            Text(
                                text = "${state.initiativeEntries.size} Combatants in Turn Order",
                                style = DndTextStyles.titleBar,
                            )
                        }
                        BevelPrimaryButton(
                            text = "Next Turn",
                            onClick = onNextTurn,
                            enabled = state.initiativeEntries.isNotEmpty() && !state.isArchived,
                        )
                    }
                }
            }

            item(key = "enc_actions", contentType = "actions") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
                ) {
                    OutlinedButton(
                        onClick = onJumpToMonsters,
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = DndDimens.minTouchTarget),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Text("Add Monster")
                    }
                    OutlinedButton(
                        onClick = onEndEncounter,
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = DndDimens.minTouchTarget),
                    ) {
                        Text("End Encounter", color = MaterialTheme.colorScheme.error)
                    }
                }
            }

            // Quick-add party members not yet in initiative
            val inInitHeroIds = state.initiativeEntries
                .filter { it.participantType == "character" }
                .map { it.participantId }
                .toSet()
            val missingHeroes = state.partyRoster.filter { it.state.id !in inInitHeroIds }
            if (missingHeroes.isNotEmpty()) {
                item(key = "add_heroes_row", contentType = "add_heroes") {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(DndDimens.md),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            DndSectionHeader("ADD PARTY TO INITIATIVE")
                            missingHeroes.forEach { hero ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(hero.name, style = MaterialTheme.typography.bodyMedium)
                                    TextButton(onClick = { onAddPartyMember(hero.state.id) }) {
                                        Text("+ Roll & Add")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            itemsIndexed(
                items = state.initiativeEntries,
                key = { _, item -> item.id },
                contentType = { _, _ -> "init_row" },
            ) { idx, entry ->
                val isActive = idx == encounter.activeTurnIndex
                val hero = if (entry.participantType == "character") heroesById[entry.participantId] else null
                val monster = if (entry.participantType == "monster_instance") monstersById[entry.participantId] else null
                val isTieUp = idx > 0 && state.initiativeEntries[idx - 1].initiativeScore == entry.initiativeScore
                val isTieDown = idx < state.initiativeEntries.lastIndex &&
                    state.initiativeEntries[idx + 1].initiativeScore == entry.initiativeScore

                Surface(
                    color = if (isActive) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(
                        width = if (isActive) 2.dp else 1.dp,
                        color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                    ),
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
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.defaultMinSize(44.dp, 44.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("${entry.initiativeScore}", style = DndTextStyles.statValue)
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = hero?.name ?: monster?.instanceLabel ?: "Combatant #${entry.participantId}",
                                style = DndTextStyles.titleBar,
                            )
                            Text(
                                text = when {
                                    hero != null -> "AC ${hero.baseAc} · ${hero.state.currentHp}/${hero.state.maxHp} HP"
                                    monster != null -> "DM: ${monster.currentHp}/${monster.maxHp} HP · AC ${monster.ac}"
                                    else -> entry.participantType
                                },
                                style = DndTextStyles.statCompact,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            if (isTieUp || isTieDown) {
                                Text(
                                    text = "TIE · REORDER ↑↓",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.tertiary,
                                )
                            }
                        }
                        if (isTieUp) {
                            IconButton(
                                onClick = { onMoveInitEntry(idx, -1) },
                                modifier = Modifier.defaultMinSize(DndDimens.minTouchTarget, DndDimens.minTouchTarget),
                            ) {
                                Icon(Icons.Rounded.ArrowUpward, contentDescription = "Move Up Tie")
                            }
                        }
                        if (isTieDown) {
                            IconButton(
                                onClick = { onMoveInitEntry(idx, +1) },
                                modifier = Modifier.defaultMinSize(DndDimens.minTouchTarget, DndDimens.minTouchTarget),
                            ) {
                                Icon(Icons.Rounded.ArrowDownward, contentDescription = "Move Down Tie")
                            }
                        }
                        if (hero != null) {
                            TextButton(onClick = { onEditHeroHp(hero) }) { Text("HP") }
                            TextButton(onClick = { onEditHeroFx(hero) }) { Text("FX") }
                        } else if (monster != null) {
                            TextButton(onClick = { onAdjustMonsterHp(monster.id, (monster.currentHp - 5).coerceAtLeast(0)) }) {
                                Text("-5")
                            }
                            TextButton(onClick = { onEditMonsterVis(monster) }) { Text("Vis") }
                        }
                    }
                }
            }
        }
    }
}

/**
 * SCR-D03 — Monster Compendium (341 SRD 5.2.1 + Custom Monsters).
 */
@Composable
private fun DmMonstersTabContent(
    state: DmCampaignUiState,
    contentPadding: PaddingValues,
    onSearchChanged: (String) -> Unit,
    onAddMonsterToEncounter: (com.dndcompanion.core.data.repository.MonsterTemplateDto) -> Unit,
    onCreateCustomMonster: (String, String, String, Int, Int) -> Unit,
) {
    var showCreateCustom by rememberSaveable { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(
            start = DndDimens.lg,
            end = DndDimens.lg,
            top = contentPadding.calculateTopPadding() + DndDimens.md,
            bottom = contentPadding.calculateBottomPadding() + DndDimens.xl,
        ),
        verticalArrangement = Arrangement.spacedBy(DndDimens.sm),
        modifier = Modifier
            .fillMaxSize()
            .consumeWindowInsets(contentPadding),
    ) {
        item(key = "monster_search", contentType = "search") {
            Column(verticalArrangement = Arrangement.spacedBy(DndDimens.sm)) {
                BevelPrimaryButton(
                    text = "+ Custom Monster",
                    onClick = { showCreateCustom = true },
                    enabled = !state.isArchived,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = state.monsterSearchQuery,
                    onValueChange = onSearchChanged,
                    placeholder = { Text("Search 341 SRD 5.2.1 & Custom Monsters...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        items(
            items = state.monsterCatalog,
            key = { it.id },
            contentType = { "monster_template" },
        ) { monster ->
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
                    Column(modifier = Modifier.weight(1f)) {
                        Text(monster.name, style = DndTextStyles.titleBar)
                        Text(
                            text = "CR ${monster.cr} · ${monster.size} ${monster.creatureType} · AC ${monster.ac} · HP ${monster.maxHp}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    OutlinedButton(
                        onClick = { onAddMonsterToEncounter(monster) },
                        enabled = !state.isArchived,
                        modifier = Modifier.defaultMinSize(minHeight = DndDimens.minTouchTarget),
                    ) {
                        Text("+ Encounter")
                    }
                }
            }
        }
    }

    if (showCreateCustom) {
        var name by rememberSaveable { mutableStateOf("") }
        var cr by rememberSaveable { mutableStateOf("1") }
        var type by rememberSaveable { mutableStateOf("Humanoid") }
        var ac by rememberSaveable { mutableStateOf("14") }
        var hp by rememberSaveable { mutableStateOf("24") }

        AlertDialog(
            onDismissRequest = { showCreateCustom = false },
            title = { Text("Create Custom Monster") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(DndDimens.sm)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Monster Name *") }, singleLine = true)
                    OutlinedTextField(value = type, onValueChange = { type = it }, label = { Text("Creature Type") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(DndDimens.sm)) {
                        OutlinedTextField(value = cr, onValueChange = { cr = it }, label = { Text("CR") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = ac, onValueChange = { ac = it.filter(Char::isDigit) }, label = { Text("AC") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = hp, onValueChange = { hp = it.filter(Char::isDigit) }, label = { Text("HP") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (name.isNotBlank()) {
                            showCreateCustom = false
                            onCreateCustomMonster(name, cr, type, ac.toIntOrNull() ?: 12, hp.toIntOrNull() ?: 15)
                        }
                    },
                ) { Text("Create") }
            },
            dismissButton = {
                TextButton(onClick = { showCreateCustom = false }) { Text("Cancel") }
            },
        )
    }
}

/**
 * SCR-D04 — DM Campaign Settings & Member Directory.
 */
@Composable
private fun DmSettingsTabContent(
    state: DmCampaignUiState,
    contentPadding: PaddingValues,
    onArchiveCampaign: () -> Unit,
) {
    var showArchiveConfirm by rememberSaveable { mutableStateOf(false) }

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
            .consumeWindowInsets(contentPadding),
    ) {
        item(key = "dm_settings_info", contentType = "info") {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(DndDimens.md), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    DndSectionHeader("CAMPAIGN DETAILS")
                    Text(state.campaign.name, style = DndTextStyles.titleBar)
                    Text(
                        text = "Status: ${state.campaign.status.uppercase()} · Capacity: ${state.campaign.maxPlayers} Players · Invite: ${state.campaign.inviteCode}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        item(key = "dm_members_hdr", contentType = "header") {
            DndSectionHeader("CAMPAIGN MEMBERS (${state.members.size})")
        }

        items(items = state.members, key = { it.id }, contentType = { "member_row" }) { member ->
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(DndDimens.md),
                    horizontalArrangement = Arrangement.SpaceBetween,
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

        if (!state.isArchived) {
            item(key = "dm_archive_btn", contentType = "action") {
                OutlinedButton(
                    onClick = { showArchiveConfirm = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = DndDimens.minTouchTarget),
                ) {
                    Text("Archive Campaign (Read-Only)", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }

    if (showArchiveConfirm) {
        AlertDialog(
            onDismissRequest = { showArchiveConfirm = false },
            title = { Text("Archive ${state.campaign.name}?") },
            text = { Text("Archiving freezes all combat, HP, and hero switching into read-only mode (UX-03).") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showArchiveConfirm = false
                        onArchiveCampaign()
                    },
                ) { Text("Archive", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showArchiveConfirm = false }) { Text("Cancel") }
            },
        )
    }
}
