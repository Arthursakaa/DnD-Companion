package com.dndcompanion.feature.dm

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dndcompanion.R
import com.dndcompanion.core.data.repository.EncounterMonsterDto
import com.dndcompanion.core.data.repository.InitiativeEntryDto
import com.dndcompanion.core.data.repository.PartyMemberRosterItem
import com.dndcompanion.core.data.rules.Dnd2024RulesEngine
import com.dndcompanion.core.data.rules.RpgItemCategory
import com.dndcompanion.core.data.rules.SrdArtMapper
import com.dndcompanion.core.designsystem.BevelPrimaryButton
import com.dndcompanion.core.model.CampaignSceneBannerCatalog
import com.dndcompanion.core.designsystem.DndCoinAdjustDialog
import com.dndcompanion.core.designsystem.DndCompactRpgTopBar
import com.dndcompanion.core.designsystem.DndDimens
import com.dndcompanion.core.designsystem.DndLivePulseBadge
import com.dndcompanion.core.designsystem.DndMultiDiceBottomSheet
import com.dndcompanion.core.designsystem.DndNavDestination
import com.dndcompanion.core.designsystem.DndRpgNavigationScaffold
import com.dndcompanion.core.designsystem.DndSectionHeader
import com.dndcompanion.core.designsystem.DndTextStyles
import com.dndcompanion.core.designsystem.DndThemeTokens
import com.dndcompanion.core.designsystem.DmOpenMerchantShopDialog
import com.dndcompanion.core.designsystem.Hero2DAvatarPortrait
import com.dndcompanion.core.designsystem.OrnamentalCard
import com.dndcompanion.core.designsystem.OrnamentalDivider
import com.dndcompanion.core.designsystem.TexturedBackground
import kotlinx.coroutines.delay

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
    var showDmDiceSheet by rememberSaveable { mutableStateOf(false) }
    var showMerchantShopDialog by rememberSaveable { mutableStateOf(false) }

    var hpTargetHero by remember { mutableStateOf<PartyMemberRosterItem?>(null) }
    var fxTargetHero by remember { mutableStateOf<PartyMemberRosterItem?>(null) }
    var levelTargetHero by remember { mutableStateOf<PartyMemberRosterItem?>(null) }
    var lootTargetHero by remember { mutableStateOf<PartyMemberRosterItem?>(null) }
    var coinTargetHero by remember { mutableStateOf<PartyMemberRosterItem?>(null) }
    var visTargetMonster by remember { mutableStateOf<EncounterMonsterDto?>(null) }
    var overrideInitHero by remember { mutableStateOf<PartyMemberRosterItem?>(null) }
    var editInitTarget by remember { mutableStateOf<Pair<InitiativeEntryDto, String>?>(null) }

    if (state.isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val hasPendingTreasury = state.partyRoster.any { it.state.pendingCoinRequests.isNotEmpty() }

    val dmDestinations = remember(state.activeEncounter?.id, hasPendingTreasury) {
        listOf(
            DndNavDestination(
                label = "Control",
                iconRes = R.drawable.ic_gi_crown,
                darkArtRes = R.drawable.ic_nav_dm_control_vellum,
                lightArtRes = R.drawable.ic_nav_dm_control_vellum,
                hasAlertPip = hasPendingTreasury,
            ),
            DndNavDestination(
                label = "Combat",
                iconRes = R.drawable.ic_gi_crossed_swords,
                darkArtRes = R.drawable.ic_nav_combat_vellum,
                lightArtRes = R.drawable.ic_nav_combat_vellum,
                hasAlertPip = state.activeEncounter != null,
            ),
            DndNavDestination(
                label = "Monsters",
                iconRes = R.drawable.ic_gi_dragon_head,
                darkArtRes = R.drawable.ic_nav_monsters_obsidian,
                lightArtRes = R.drawable.ic_nav_monsters_obsidian,
            ),
            DndNavDestination(
                label = "Campaign",
                iconRes = R.drawable.ic_gi_tower_flag,
                darkArtRes = R.drawable.ic_nav_tome_vellum,
                lightArtRes = R.drawable.ic_nav_tome_vellum,
            ),
        )
    }

    DndRpgNavigationScaffold(
        destinations = dmDestinations,
        selectedIndex = selectedTab,
        onSelect = { selectedTab = it },
        modifier = modifier,
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                val sceneBanner = CampaignSceneBannerCatalog.resolveBanner(
                    state.campaign.sceneBannerKey,
                    state.campaign.name,
                    state.campaign.id,
                )
                DndCompactRpgTopBar(
                    title = state.campaign.name.uppercase(),
                    subtitle = "DM · ${sceneBanner.title}",
                    bannerRes = sceneBanner.drawableRes,
                    onBack = onExitCampaign,
                    backContentDescription = "Back to Campaigns",
                    trailing = {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                onClick = { showDmDiceSheet = true },
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.90f),
                                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.72f)),
                                modifier = Modifier.size(38.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_gi_rolling_dices),
                                        contentDescription = "Open DM 3D Dice Tray",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(19.dp),
                                    )
                                }
                            }
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.92f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_gi_crown),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(12.dp),
                                    )
                                    Text(
                                        text = "DM",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    )
                                }
                            }
                            DndLivePulseBadge(
                                label = if (state.isRealtimeLive) "Live" else "Offline",
                                isLive = state.isRealtimeLive,
                                isWarning = !state.isRealtimeLive,
                            )
                        }
                    },
                )
            },
        ) { innerPadding ->
            TexturedBackground {
                DmTabAtmosphericBackground(
                    selectedTab = selectedTab,
                    isDark = DndThemeTokens.isDark,
                ) {
                    when (selectedTab) {
                        0 -> DmControlTabContent(
                            state = state,
                            contentPadding = innerPadding,
                            onToggleSession = viewModel::toggleSession,
                            onOpenSessions = { showSessionsSheet = true },
                            onSelectSceneBanner = viewModel::updateSceneBanner,
                            onJumpToCombat = { selectedTab = 1 },
                            onJumpToSettings = { selectedTab = 3 },
                            onEditHp = { hpTargetHero = it },
                            onEditEffects = { fxTargetHero = it },
                            onEditLevel = { levelTargetHero = it },
                            onGrantLoot = { lootTargetHero = it },
                            onEditCoins = { coinTargetHero = it },
                            onApproveCoinRequest = viewModel::approveCoinRequest,
                            onRejectCoinRequest = viewModel::rejectCoinRequest,
                            onOpenMerchantShop = { showMerchantShopDialog = true },
                            onCloseMerchantShop = { viewModel.closeMerchantShop() },
                            onRetry = viewModel::refreshAll,
                        )

                        1 -> DmCombatTabContent(
                            state = state,
                            contentPadding = innerPadding,
                            onStartEncounter = { viewModel.startNewEncounter() },
                            onEndEncounter = viewModel::endActiveEncounter,
                            onNextTurn = viewModel::advanceTurn,
                            onMoveInitEntry = viewModel::moveInitiativeEntry,
                            onOpenHeroInitOverride = { overrideInitHero = it },
                            onOpenEditInitEntry = { entry, name -> editInitTarget = entry to name },
                            onJumpToMonsters = { selectedTab = 2 },
                            onAdjustMonsterHp = viewModel::updateMonsterHp,
                            onEditMonsterVis = { visTargetMonster = it },
                            onQuickAdjustHeroHp = viewModel::quickAdjustHeroHp,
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
                            onAdjustMonsterHp = viewModel::updateMonsterHp,
                            onEditMonsterVis = { visTargetMonster = it },
                            onCreateCustomMonster = viewModel::createCustomMonster,
                        )

                        3 -> DmSettingsTabContent(
                            state = state,
                            contentPadding = innerPadding,
                            onOpenSessions = { showSessionsSheet = true },
                            onArchiveCampaign = { viewModel.archiveCampaign(onExitCampaign) },
                            onReactivateCampaign = viewModel::reactivateCampaign,
                        )
                    }
                }
            }
        }
    }

    if (showDmDiceSheet) {
        DndMultiDiceBottomSheet(
            title = "DM 3D Dice Tray (d4–d100)",
            defaultModifier = 0,
            onDismiss = { showDmDiceSheet = false },
        )
    }

    // DM Grant Item / Spell Modal Sheet
    lootTargetHero?.let { target ->
        var grantTab by rememberSaveable { mutableIntStateOf(0) }
        var searchQuery by rememberSaveable { mutableStateOf("") }
        var selectedLootCat by rememberSaveable { mutableStateOf("ALL") }
        ModalBottomSheet(
            onDismissRequest = { lootTargetHero = null },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = DndDimens.lg, vertical = DndDimens.sm)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(DndDimens.sm),
            ) {
                DndSectionHeader("GRANT LOOT / SPELL TO ${target.name.uppercase()}")
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = grantTab == 0,
                        onClick = { grantTab = 0; searchQuery = "" },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    ) { Text("Equipment (${state.srdEquipment.size})") }
                    SegmentedButton(
                        selected = grantTab == 1,
                        onClick = { grantTab = 1; searchQuery = "" },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    ) { Text("Spells (${state.srdSpells.size})") }
                }

                if (grantTab == 0) {
                    @OptIn(ExperimentalLayoutApi::class)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(DndDimens.xs),
                        verticalArrangement = Arrangement.spacedBy(DndDimens.xs),
                    ) {
                        FilterChip(
                            selected = selectedLootCat == "ALL",
                            onClick = { selectedLootCat = "ALL" },
                            label = { Text("All") },
                        )
                        RpgItemCategory.entries.forEach { cat ->
                            FilterChip(
                                selected = selectedLootCat == cat.name,
                                onClick = { selectedLootCat = cat.name },
                                label = { Text(cat.shortLabel) },
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(if (grantTab == 0) "Search weapons, armor, potions..." else "Search Fireball, Cure Wounds, Shield...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                if (grantTab == 0) {
                    val matches = state.srdEquipment.filter { item ->
                        val catOk = selectedLootCat == "ALL" ||
                            Dnd2024RulesEngine.categorizeEquipment(item.name, "", item).name == selectedLootCat
                        val textOk = searchQuery.isBlank() || item.name.contains(searchQuery, ignoreCase = true)
                        catOk && textOk
                    }.take(14)
                    matches.forEach { item ->
                        val catLabel = Dnd2024RulesEngine.categorizeEquipment(item.name, "", item).label
                        Surface(
                            onClick = {
                                viewModel.grantEquipmentToHero(target, item) {
                                    lootTargetHero = null
                                }
                            },
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            shape = MaterialTheme.shapes.small,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = DndDimens.md, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.name, style = MaterialTheme.typography.bodyMedium)
                                    Text(
                                        text = catLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Text("+ Grant", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                } else {
                    val matches = state.srdSpells.filter {
                        searchQuery.isBlank() || it.name.contains(searchQuery, ignoreCase = true)
                    }.take(12)
                    matches.forEach { sp ->
                        Surface(
                            onClick = {
                                viewModel.grantSpellToHero(target, sp) {
                                    lootTargetHero = null
                                }
                            },
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            shape = MaterialTheme.shapes.small,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = DndDimens.md, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(sp.name, style = MaterialTheme.typography.bodyMedium)
                                    Text(
                                        text = "${if (sp.level == 0) "Cantrip" else "Level ${sp.level}"} · ${sp.school.name}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Text("+ Grant", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(DndDimens.xl))
            }
        }
    }

    coinTargetHero?.let { target ->
        DndCoinAdjustDialog(
            heroName = target.name,
            currentPouch = target.state.coinPouch,
            isDmMode = true,
            isSaving = state.isSubmitting,
            onDismiss = { coinTargetHero = null },
            onConfirm = { updated ->
                viewModel.updateHeroCoinPouch(target, updated) {
                    coinTargetHero = null
                }
            },
        )
    }

    if (showMerchantShopDialog) {
        DmOpenMerchantShopDialog(
            activeShop = state.activeMerchantShop,
            isSubmitting = state.isSubmitting,
            onOpenShop = { shopId, pct ->
                viewModel.openMerchantShop(shopId, pct) {
                    showMerchantShopDialog = false
                }
            },
            onCloseActiveShop = {
                viewModel.closeMerchantShop {
                    showMerchantShopDialog = false
                }
            },
            onDismiss = { showMerchantShopDialog = false },
        )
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
                        val cleanTitle = CampaignSceneBannerCatalog.stripSceneTag(session.title)
                            .ifBlank { "Session #${session.sessionNumber}" }
                        val sessionScene = CampaignSceneBannerCatalog.findByKey(
                            CampaignSceneBannerCatalog.extractSceneKey(session.title),
                        )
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
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Session #${session.sessionNumber} · $cleanTitle", style = MaterialTheme.typography.bodyMedium)
                                    sessionScene?.let { sc ->
                                        Text(
                                            text = sc.title,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                }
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

    overrideInitHero?.let { hero ->
        DmInitiativeOverrideDialog(
            hero = hero,
            onDismiss = { overrideInitHero = null },
            onSave = { score ->
                overrideInitHero = null
                viewModel.addPartyMemberToEncounter(hero.state.id, score)
            },
        )
    }

    editInitTarget?.let { (entry, name) ->
        DmEditInitiativeDialog(
            participantName = name,
            currentScore = entry.initiativeScore,
            isCharacter = entry.participantType == "character",
            onDismiss = { editInitTarget = null },
            onUpdateScore = { score ->
                editInitTarget = null
                viewModel.updateInitiativeScore(entry.id, score)
            },
            onRemoveForReroll = {
                editInitTarget = null
                viewModel.removeInitiativeEntry(entry.id)
            },
        )
    }
}

/**
 * SCR-D02 — DM Combat & Initiative Tracker (Mobile + 2-Pane Expanded Tablet Console, Design v0.4).
 */
@Composable
private fun DmCombatTabContent(
    state: DmCampaignUiState,
    contentPadding: PaddingValues,
    onStartEncounter: () -> Unit,
    onEndEncounter: () -> Unit,
    onNextTurn: () -> Unit,
    onMoveInitEntry: (Int, Int) -> Unit,
    onOpenHeroInitOverride: (PartyMemberRosterItem) -> Unit,
    onOpenEditInitEntry: (InitiativeEntryDto, String) -> Unit,
    onJumpToMonsters: () -> Unit,
    onAdjustMonsterHp: (Long, Int) -> Unit,
    onEditMonsterVis: (EncounterMonsterDto) -> Unit,
    onQuickAdjustHeroHp: (PartyMemberRosterItem, Int) -> Unit,
    onEditHeroHp: (PartyMemberRosterItem) -> Unit,
    onEditHeroFx: (PartyMemberRosterItem) -> Unit,
) {
    val encounter = state.activeEncounter
    val heroesById = remember(state.partyRoster) { state.partyRoster.associateBy { it.state.id } }
    val monstersById = remember(state.encounterMonsters) { state.encounterMonsters.associateBy { it.id } }
    val isDark = DndThemeTokens.isDark
    val arenaBannerRes = if (isDark) R.drawable.ui_header_combat_arena_dark else R.drawable.ui_header_combat_arena_vellum
    var selectedEntryId by rememberSaveable { mutableStateOf<Long?>(null) }
    var customMonsterHpTarget by remember { mutableStateOf<EncounterMonsterDto?>(null) }
    var showEndEncounterConfirm by rememberSaveable { mutableStateOf(false) }
    var lastObservedEncId by rememberSaveable { mutableStateOf<Long?>(encounter?.id) }
    var lastObservedRound by rememberSaveable { mutableIntStateOf(encounter?.roundNumber ?: 0) }
    var activeBurstRound by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(encounter?.id, encounter?.roundNumber) {
        if (encounter == null) {
            lastObservedEncId = null
            lastObservedRound = 0
            activeBurstRound = null
        } else {
            val isNewEncounter = encounter.id != lastObservedEncId
            val isNextRound = encounter.roundNumber > lastObservedRound
            if (isNewEncounter || isNextRound) {
                activeBurstRound = encounter.roundNumber
            }
            lastObservedEncId = encounter.id
            lastObservedRound = encounter.roundNumber
        }
    }

    LaunchedEffect(activeBurstRound) {
        if (activeBurstRound != null) {
            delay(1700)
            activeBurstRound = null
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .consumeWindowInsets(contentPadding),
    ) {
        val isExpanded = maxWidth >= 760.dp && encounter != null
        val inspectedEntry = state.initiativeEntries.firstOrNull { it.id == selectedEntryId }
            ?: state.initiativeEntries.getOrNull(encounter?.activeTurnIndex ?: 0)
            ?: state.initiativeEntries.firstOrNull()

        Row(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                contentPadding = PaddingValues(
                    start = DndDimens.lg,
                    end = if (isExpanded) DndDimens.md else DndDimens.lg,
                    top = contentPadding.calculateTopPadding() + DndDimens.md,
                    bottom = contentPadding.calculateBottomPadding() + DndDimens.xl,
                ),
                verticalArrangement = Arrangement.spacedBy(DndDimens.md),
                modifier = Modifier
                    .weight(1.25f)
                    .fillMaxHeight(),
            ) {
                if (encounter == null) {
                    item(key = "no_enc", contentType = "empty") {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.TopCenter,
                        ) {
                            Box(modifier = Modifier.widthIn(max = 680.dp)) {
                                DmCombatEmptyArenaCard(
                                    arenaBannerRes = arenaBannerRes,
                                    isDark = isDark,
                                    enabled = !state.isArchived,
                                    partySize = state.partyRoster.size,
                                    onStartEncounter = onStartEncounter,
                                )
                            }
                        }
                    }
                } else {
                    item(key = "enc_header", contentType = "header") {
                        DmCombatHeaderAndTurnTrack(
                            encounter = encounter,
                            entries = state.initiativeEntries,
                            heroesById = heroesById,
                            monstersById = monstersById,
                            selectedEntryId = selectedEntryId,
                            isArchived = state.isArchived,
                            onNextTurn = onNextTurn,
                            onSelectEntry = { selectedEntryId = it },
                        )
                    }

                    item(key = "enc_actions", contentType = "actions") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
                        ) {
                            DmInteractiveCombatActionButton(
                                label = "Add Monster",
                                iconRes = R.drawable.ic_gi_dragon_head,
                                isDanger = false,
                                enabled = !state.isArchived,
                                onClick = onJumpToMonsters,
                                modifier = Modifier.weight(1f),
                            )
                            DmInteractiveCombatActionButton(
                                label = "End Encounter",
                                iconRes = R.drawable.ic_gi_tower_flag,
                                isDanger = true,
                                enabled = !state.isArchived,
                                onClick = { showEndEncounterConfirm = true },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }

                    // Pending heroes waiting for Player Initiative roll (or DM 3D d20 roll)
                    val inInitHeroIds = state.initiativeEntries
                        .filter { it.participantType == "character" }
                        .map { it.participantId }
                        .toSet()
                    val missingHeroes = state.partyRoster.filter { it.state.id !in inInitHeroIds }
                    if (missingHeroes.isNotEmpty()) {
                        item(key = "add_heroes_row", contentType = "add_heroes") {
                            DmAwaitingInitiativeCard(
                                missingHeroes = missingHeroes,
                                enabled = !state.isArchived,
                                onOpenHeroInitOverride = onOpenHeroInitOverride,
                            )
                        }
                    }

                    itemsIndexed(
                        items = state.initiativeEntries,
                        key = { _, item -> item.id },
                        contentType = { _, _ -> "init_row" },
                    ) { idx, entry ->
                        val isActive = idx == encounter.activeTurnIndex
                        val isSelected = isExpanded && inspectedEntry?.id == entry.id
                        val hero = if (entry.participantType == "character") heroesById[entry.participantId] else null
                        val monster = if (entry.participantType == "monster_instance") monstersById[entry.participantId] else null
                        val isTieUp = idx > 0 && state.initiativeEntries[idx - 1].initiativeScore == entry.initiativeScore
                        val isTieDown = idx < state.initiativeEntries.lastIndex &&
                            state.initiativeEntries[idx + 1].initiativeScore == entry.initiativeScore
                        val rowTitle = hero?.name ?: monster?.instanceLabel ?: "Combatant #${entry.participantId}"

                        DmCombatantBattleCard(
                            entry = entry,
                            hero = hero,
                            monster = monster,
                            isActive = isActive,
                            isSelected = isSelected,
                            isTieUp = isTieUp,
                            isTieDown = isTieDown,
                            enabled = !state.isArchived,
                            onSelect = { selectedEntryId = entry.id },
                            onEditScore = { onOpenEditInitEntry(entry, rowTitle) },
                            onMoveTie = { delta -> onMoveInitEntry(idx, delta) },
                            onQuickAdjustHeroHp = onQuickAdjustHeroHp,
                            onEditHeroHpFull = onEditHeroHp,
                            onEditHeroFx = onEditHeroFx,
                            onAdjustMonsterHp = onAdjustMonsterHp,
                            onEditMonsterCustomHp = { customMonsterHpTarget = it },
                            onEditMonsterVis = onEditMonsterVis,
                        )
                    }
                }
            }

            // Expanded Tablet Right-Pane Combatant Inspector (matches scr-d02-expanded.png)
            if (isExpanded && inspectedEntry != null) {
                val inspHero = if (inspectedEntry.participantType == "character") heroesById[inspectedEntry.participantId] else null
                val inspMonster = if (inspectedEntry.participantType == "monster_instance") monstersById[inspectedEntry.participantId] else null
                val inspName = inspHero?.name ?: inspMonster?.instanceLabel ?: "Combatant"

                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .weight(0.95f)
                        .fillMaxHeight()
                        .padding(
                            top = contentPadding.calculateTopPadding() + DndDimens.md,
                            end = DndDimens.lg,
                            bottom = contentPadding.calculateBottomPadding() + DndDimens.md,
                        ),
                    shape = MaterialTheme.shapes.large,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(DndDimens.lg),
                        verticalArrangement = Arrangement.spacedBy(DndDimens.md),
                    ) {
                        DndSectionHeader("COMBATANT INSPECTOR")
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(DndDimens.md),
                        ) {
                            Surface(
                                shape = CircleShape,
                                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                                modifier = Modifier.size(56.dp),
                            ) {
                                if (inspHero != null) {
                                    Hero2DAvatarPortrait(
                                        species = inspHero.species,
                                        className = inspHero.className,
                                        appearance = inspHero.avatarAppearance,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(CircleShape),
                                    )
                                } else {
                                    val monArt = inspMonster?.let { SrdArtMapper.monsterPortraitDrawable(it.instanceLabel) }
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
                                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                            Icon(
                                                painter = painterResource(id = R.drawable.ic_gi_dragon_head),
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(26.dp),
                                            )
                                        }
                                    }
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(inspName.uppercase(), style = DndTextStyles.displayHero)
                                Text(
                                    text = when {
                                        inspHero != null -> "${inspHero.className} LV ${inspHero.state.campaignLevel} · AC ${inspHero.baseAc} · Init ${inspectedEntry.initiativeScore}"
                                        inspMonster != null -> "HP ${inspMonster.currentHp}/${inspMonster.maxHp} · AC ${inspMonster.ac} · Init ${inspectedEntry.initiativeScore}"
                                        else -> "Init ${inspectedEntry.initiativeScore}"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        OrnamentalDivider()

                        if (inspHero != null) {
                            DndSectionHeader("QUICK HERO HP (${inspHero.state.currentHp}/${inspHero.state.maxHp})")
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(DndDimens.xs),
                            ) {
                                listOf(-10, -5, -1, +1, +5).forEach { delta ->
                                    OutlinedButton(
                                        onClick = { onQuickAdjustHeroHp(inspHero, delta) },
                                        enabled = !state.isArchived,
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = DndDimens.minTouchTarget),
                                    ) {
                                        Text(if (delta > 0) "+$delta" else "$delta")
                                    }
                                }
                            }
                            BevelPrimaryButton(
                                text = "Custom HP & Death Saves (${inspHero.state.currentHp}/${inspHero.state.maxHp})",
                                onClick = { onEditHeroHp(inspHero) },
                                enabled = !state.isArchived,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            OutlinedButton(
                                onClick = { onEditHeroFx(inspHero) },
                                enabled = !state.isArchived,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = DndDimens.minTouchTarget),
                            ) {
                                Text("Manage Conditions & Effects (${inspHero.effects.size})")
                            }
                        } else if (inspMonster != null) {
                            DndSectionHeader("QUICK MONSTER HP (${inspMonster.currentHp}/${inspMonster.maxHp})")
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(DndDimens.xs),
                            ) {
                                listOf(-10, -5, -1, +1, +5).forEach { delta ->
                                    OutlinedButton(
                                        onClick = {
                                            onAdjustMonsterHp(
                                                inspMonster.id,
                                                (inspMonster.currentHp + delta).coerceIn(0, inspMonster.maxHp),
                                            )
                                        },
                                        enabled = !state.isArchived,
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = DndDimens.minTouchTarget),
                                    ) {
                                        Text(if (delta > 0) "+$delta" else "$delta")
                                    }
                                }
                            }
                            OutlinedButton(
                                onClick = { customMonsterHpTarget = inspMonster },
                                enabled = !state.isArchived,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = DndDimens.minTouchTarget),
                            ) {
                                Text("Custom Monster HP (${inspMonster.currentHp}/${inspMonster.maxHp})")
                            }
                            BevelPrimaryButton(
                                text = "Edit Player Visibility Per Field",
                                onClick = { onEditMonsterVis(inspMonster) },
                                enabled = !state.isArchived,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }

                        OutlinedButton(
                            onClick = { if (!state.isArchived) onOpenEditInitEntry(inspectedEntry, inspName) },
                            enabled = !state.isArchived,
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = DndDimens.minTouchTarget),
                        ) {
                            Text("Edit / Reset Initiative (${inspectedEntry.initiativeScore})")
                        }
                    }
                }
            }
        }

        activeBurstRound?.let { roundNum ->
            ThreeDRoundBurstOverlay(
                roundNumber = roundNum,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }

    customMonsterHpTarget?.let { targetMonster ->
        DmCustomMonsterHpDialog(
            monster = targetMonster,
            onDismiss = { customMonsterHpTarget = null },
            onSave = { newHp ->
                customMonsterHpTarget = null
                onAdjustMonsterHp(targetMonster.id, newHp)
            },
        )
    }

    if (showEndEncounterConfirm && encounter != null) {
        val heroesStanding = state.partyRoster.count { it.state.currentHp > 0 }
        val totalHeroes = state.partyRoster.size
        val foesDefeated = state.encounterMonsters.count { it.currentHp <= 0 }
        val totalFoes = state.encounterMonsters.size
        DmEndEncounterConfirmDialog(
            roundNumber = encounter.roundNumber,
            heroesStanding = heroesStanding,
            totalHeroes = totalHeroes,
            foesDefeated = foesDefeated,
            totalFoes = totalFoes,
            onDismiss = { showEndEncounterConfirm = false },
            onConfirm = {
                showEndEncounterConfirm = false
                onEndEncounter()
            },
        )
    }
}

@Composable
private fun DmSquareActionButton(
    label: String,
    isPrimary: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        color = if (isPrimary) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = if (isPrimary) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
        shape = MaterialTheme.shapes.small,
        border = if (isPrimary) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.defaultMinSize(minWidth = DndDimens.minTouchTarget, minHeight = DndDimens.minTouchTarget),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 10.dp),
        ) {
            Text(label, style = MaterialTheme.typography.labelLarge)
        }
    }
}

/**
 * SCR-D03 — Monster Roster (Active Instances + SRD 5.2.1 / Custom Compendium, Design v0.4).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DmMonstersTabContent(
    state: DmCampaignUiState,
    contentPadding: PaddingValues,
    onSearchChanged: (String) -> Unit,
    onAddMonsterToEncounter: (com.dndcompanion.core.data.repository.MonsterTemplateDto) -> Unit,
    onAdjustMonsterHp: (Long, Int) -> Unit,
    onEditMonsterVis: (EncounterMonsterDto) -> Unit,
    onCreateCustomMonster: (String, String, String, Int, Int) -> Unit,
) {
    var showCreateCustom by rememberSaveable { mutableStateOf(false) }
    var subTab by rememberSaveable { mutableIntStateOf(if (state.encounterMonsters.isNotEmpty()) 0 else 1) }
    var sourceFilter by rememberSaveable { mutableIntStateOf(0) } // 0 = All, 1 = SRD, 2 = Custom
    val isDark = DndThemeTokens.isDark
    val bestiaryBannerRes = if (isDark) R.drawable.ui_header_bestiary_dark else R.drawable.ui_header_bestiary_vellum

    val filteredCatalog = remember(state.monsterCatalog, sourceFilter) {
        when (sourceFilter) {
            1 -> state.monsterCatalog.filter { it.sourceType == "srd_5_2_1" }
            2 -> state.monsterCatalog.filter { it.sourceType != "srd_5_2_1" }
            else -> state.monsterCatalog
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .consumeWindowInsets(contentPadding),
        contentAlignment = Alignment.TopCenter,
    ) {
        val isTablet = maxWidth >= 760.dp

    LazyVerticalGrid(
        columns = if (isTablet) GridCells.Fixed(2) else GridCells.Fixed(1),
        contentPadding = PaddingValues(
            start = DndDimens.lg,
            end = DndDimens.lg,
            top = contentPadding.calculateTopPadding() + DndDimens.md,
            bottom = contentPadding.calculateBottomPadding() + DndDimens.xl,
        ),
        horizontalArrangement = Arrangement.spacedBy(DndDimens.md),
        verticalArrangement = Arrangement.spacedBy(DndDimens.sm),
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 1080.dp),
    ) {
        item(key = "bestiary_banner", contentType = "banner", span = { GridItemSpan(maxLineSpan) }) {
            OrnamentalCard(
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(92.dp),
                ) {
                    Image(
                        painter = painterResource(id = bestiaryBannerRes),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        alpha = if (isDark) 0.55f else 0.85f,
                        modifier = Modifier.matchParentSize(),
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.surfaceContainer.copy(alpha = if (isDark) 0.90f else 0.72f),
                                        MaterialTheme.colorScheme.surfaceContainer.copy(alpha = if (isDark) 0.40f else 0.15f),
                                    ),
                                ),
                            ),
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = DndDimens.lg),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("MONSTER ROSTER", style = DndTextStyles.displayHero)
                            Text(
                                text = "SRD 5.2.1 Bestiary & Custom Monsters",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        OutlinedButton(
                            onClick = { showCreateCustom = true },
                            enabled = !state.isArchived,
                            modifier = Modifier.defaultMinSize(minHeight = DndDimens.minTouchTarget),
                        ) {
                            Text("+ Custom")
                        }
                    }
                }
            }
        }

        item(key = "monster_subtabs", contentType = "tabs", span = { GridItemSpan(maxLineSpan) }) {
            SecondaryTabRow(
                selectedTabIndex = subTab,
                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.86f),
            ) {
                Tab(
                    selected = subTab == 0,
                    onClick = { subTab = 0 },
                    text = { Text("Active Instances (${state.encounterMonsters.size})") },
                )
                Tab(
                    selected = subTab == 1,
                    onClick = { subTab = 1 },
                    text = { Text("Monster Compendium") },
                )
            }
        }

        if (subTab == 0) {
            if (state.encounterMonsters.isEmpty()) {
                item(key = "no_active_monsters", contentType = "empty", span = { GridItemSpan(maxLineSpan) }) {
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
                            DndSectionHeader("NO ACTIVE MONSTER INSTANCES")
                            Text(
                                text = "Switch to Monster Compendium to add SRD 5.2.1 or Custom monsters into the active encounter.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            BevelPrimaryButton(
                                text = "Browse Monster Compendium",
                                onClick = { subTab = 1 },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            } else {
                gridItems(
                    items = state.encounterMonsters,
                    key = { "active_${it.id}" },
                    contentType = { "active_monster" },
                ) { monster ->
                    val artRes = SrdArtMapper.monsterPortraitDrawable(monster.instanceLabel)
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
                            horizontalArrangement = Arrangement.spacedBy(DndDimens.md),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            MonsterThumbnailTile(artRes = artRes)
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(monster.instanceLabel, style = DndTextStyles.titleBar)
                                Text(
                                    text = "HP ${monster.currentHp}/${monster.maxHp} · AC ${monster.ac}",
                                    style = DndTextStyles.statCompact,
                                    color = MaterialTheme.colorScheme.secondary,
                                )
                                Text(
                                    text = if (monster.visibilityConfig.name) "Name: Shared" else "Name: Hidden (Unknown Enemy)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            DmSquareActionButton(
                                label = "-5",
                                isPrimary = true,
                                onClick = { onAdjustMonsterHp(monster.id, (monster.currentHp - 5).coerceAtLeast(0)) },
                            )
                            DmSquareActionButton(
                                label = "Vis",
                                isPrimary = false,
                                onClick = { onEditMonsterVis(monster) },
                            )
                        }
                    }
                }
            }
        } else {
            item(key = "monster_search", contentType = "search", span = { GridItemSpan(maxLineSpan) }) {
                Column(verticalArrangement = Arrangement.spacedBy(DndDimens.sm)) {
                    OutlinedTextField(
                        value = state.monsterSearchQuery,
                        onValueChange = onSearchChanged,
                        placeholder = { Text("Search SRD 5.2.1 & custom monsters...") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(DndDimens.sm)) {
                        listOf("All", "SRD 5.2.1", "DM Custom").forEachIndexed { idx, label ->
                            FilterChip(
                                selected = sourceFilter == idx,
                                onClick = { sourceFilter = idx },
                                label = { Text(label) },
                            )
                        }
                    }
                }
            }

            gridItems(
                items = filteredCatalog,
                key = { it.id },
                contentType = { "monster_template" },
            ) { monster ->
                val artRes = SrdArtMapper.monsterPortraitDrawable(monster.name)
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
                        horizontalArrangement = Arrangement.spacedBy(DndDimens.md),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        MonsterThumbnailTile(artRes = artRes)
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "${if (monster.sourceType == "srd_5_2_1") "SRD 5.2.1" else "DM Custom"} · CR ${monster.cr}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(monster.name, style = DndTextStyles.titleBar)
                            Text(
                                text = "AC ${monster.ac} · HP ${monster.maxHp} · ${monster.creatureType}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        BevelPrimaryButton(
                            text = "+ Add",
                            onClick = { onAddMonsterToEncounter(monster) },
                            enabled = !state.isArchived,
                        )
                    }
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

@Composable
private fun MonsterThumbnailTile(artRes: Int?) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)),
        modifier = Modifier.size(52.dp),
    ) {
        if (artRes != null) {
            Image(
                painter = painterResource(id = artRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_gi_dragon_head),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(26.dp),
                )
            }
        }
    }
}

/**
 * SCR-D04 — DM Campaign Settings & Member Directory (Design v0.4).
 */
@Composable
private fun DmSettingsTabContent(
    state: DmCampaignUiState,
    contentPadding: PaddingValues,
    onOpenSessions: () -> Unit,
    onArchiveCampaign: () -> Unit,
    onReactivateCampaign: () -> Unit,
) {
    var showArchiveConfirm by rememberSaveable { mutableStateOf(false) }
    var showReactivateConfirm by rememberSaveable { mutableStateOf(false) }
    var copiedInvite by remember { mutableStateOf(false) }
    val clipboard = LocalClipboardManager.current
    val isDark = DndThemeTokens.isDark
    val bannerRes = SrdArtMapper.campaignBannerDrawable(state.campaign.name, state.campaign.id, isDark)
    val emeraldTint = Color(0xFF38C6B4)

    LaunchedEffect(copiedInvite) {
        if (copiedInvite) {
            delay(2000L)
            copiedInvite = false
        }
    }

    val statusText = when {
        state.isArchived -> "ARCHIVED"
        state.activeSession != null -> "LIVE SESSION"
        else -> "PREP MODE"
    }
    val statusColor = when {
        state.isArchived -> MaterialTheme.colorScheme.error
        state.activeSession != null -> emeraldTint
        else -> MaterialTheme.colorScheme.primary
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .consumeWindowInsets(contentPadding),
        contentAlignment = Alignment.TopCenter,
    ) {
        val isTablet = maxWidth >= 760.dp

        LazyVerticalGrid(
            columns = if (isTablet) GridCells.Fixed(2) else GridCells.Fixed(1),
            contentPadding = PaddingValues(
                start = DndDimens.lg,
                end = DndDimens.lg,
                top = contentPadding.calculateTopPadding() + DndDimens.md,
                bottom = contentPadding.calculateBottomPadding() + DndDimens.xl,
            ),
            horizontalArrangement = Arrangement.spacedBy(DndDimens.md),
            verticalArrangement = Arrangement.spacedBy(DndDimens.md),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 960.dp),
        ) {
            // 1. Campaign Overview Banner Card
            item(key = "dm_settings_info", contentType = "info", span = { GridItemSpan(maxLineSpan) }) {
                OrnamentalCard(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = bannerRes),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            alpha = if (isDark) 0.52f else 0.85f,
                            modifier = Modifier.matchParentSize(),
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            MaterialTheme.colorScheme.surfaceContainer.copy(alpha = if (isDark) 0.92f else 0.78f),
                                            MaterialTheme.colorScheme.surfaceContainer.copy(alpha = if (isDark) 0.45f else 0.22f),
                                        ),
                                    ),
                                ),
                        )
                        Column(
                            modifier = Modifier.padding(DndDimens.lg),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = statusColor.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.55f)),
                                ) {
                                    Text(
                                        text = statusText,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = statusColor,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.85f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                ) {
                                    Text(
                                        text = "5e · 2024",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                            }

                            Text(state.campaign.name.uppercase(), style = DndTextStyles.displayHero)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
                            ) {
                                CampaignStatChip(
                                    label = "Members",
                                    value = "${state.members.size} / ${state.campaign.maxPlayers}",
                                    modifier = Modifier.weight(1f),
                                )
                                CampaignStatChip(
                                    label = "Heroes",
                                    value = "${state.partyRoster.size}",
                                    modifier = Modifier.weight(1f),
                                )
                                CampaignStatChip(
                                    label = "Sessions",
                                    value = "${state.sessions.size}",
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
            }

            // 2. Table Invite Code Card (Copyable)
            item(key = "dm_invite_card", contentType = "invite") {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(DndDimens.md),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        DndSectionHeader("TABLE INVITE CODE")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = state.campaign.inviteCode,
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary,
                            )
                            OutlinedButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(state.campaign.inviteCode))
                                    copiedInvite = true
                                },
                                border = BorderStroke(
                                    1.dp,
                                    if (copiedInvite) emeraldTint else MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                                ),
                                modifier = Modifier.defaultMinSize(minHeight = DndDimens.minTouchTarget),
                            ) {
                                Icon(
                                    imageVector = if (copiedInvite) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                                    contentDescription = null,
                                    tint = if (copiedInvite) emeraldTint else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (copiedInvite) "Copied" else "Copy Code",
                                    color = if (copiedInvite) emeraldTint else MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                        Text(
                            text = "Reusable room code for players to join this table.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // 3. Session Ledger Summary Card
            item(key = "dm_session_ledger", contentType = "session_summary") {
                val activeTitle = state.activeSession?.let {
                    CampaignSceneBannerCatalog.stripSceneTag(it.title).ifBlank { "Session #${it.sessionNumber}" }
                }
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(DndDimens.md),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        DndSectionHeader("SESSION LEDGER")
                        Text(
                            text = activeTitle ?: "Prep Mode · No active session",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "${state.sessions.size} recorded session(s)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            OutlinedButton(
                                onClick = onOpenSessions,
                                modifier = Modifier.defaultMinSize(minHeight = DndDimens.minTouchTarget),
                            ) {
                                Text("Session History")
                            }
                        }
                    }
                }
            }

            // 4. Members Directory
            item(key = "dm_members_hdr", contentType = "header", span = { GridItemSpan(maxLineSpan) }) {
                DndSectionHeader("MEMBERS (${state.members.size})")
            }

            gridItems(items = state.members, key = { it.id }, contentType = { "member_row" }) { member ->
                val isDmMember = member.role == "dm"
                val activeHero = if (!isDmMember) {
                    state.partyRoster.firstOrNull { it.state.playerUserId == member.userId }
                } else {
                    null
                }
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
                        horizontalArrangement = Arrangement.spacedBy(DndDimens.md),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (isDmMember) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                            modifier = Modifier.size(40.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource(
                                        id = if (isDmMember) R.drawable.ic_gi_crown else R.drawable.ic_gi_person,
                                    ),
                                    contentDescription = null,
                                    tint = if (isDmMember) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(member.displayName, style = DndTextStyles.titleBar)
                            Text(
                                text = when {
                                    isDmMember -> "Dungeon Master"
                                    activeHero != null -> "${activeHero.name} · Lv ${activeHero.state.campaignLevel} ${activeHero.className}"
                                    else -> "Active Player · No hero bound"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = if (isDmMember) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer,
                        ) {
                            Text(
                                text = member.role.uppercase(),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isDmMember) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }

            if (state.members.size == 1 && state.members.size < state.campaign.maxPlayers) {
                item(key = "dm_open_seats", contentType = "seats_hint", span = { GridItemSpan(maxLineSpan) }) {
                    val remaining = state.campaign.maxPlayers - state.members.size
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(DndDimens.md),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = "Open Table Seats ($remaining remaining)",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "Share invite code ${state.campaign.inviteCode} so players can join from their device and select a hero.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            // 5. Campaign Lifecycle Card
            item(key = "dm_lifecycle", contentType = "lifecycle", span = { GridItemSpan(maxLineSpan) }) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(DndDimens.md),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        DndSectionHeader("CAMPAIGN LIFECYCLE")
                        if (state.isArchived) {
                            Text(
                                text = "This campaign is currently read-only. Reactivate it to resume Prep Mode, sessions, and combat.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            state.reactivationError?.let { message ->
                                Text(message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                            }
                            OutlinedButton(
                                onClick = { showReactivateConfirm = true },
                                enabled = !state.isSubmitting,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = DndDimens.minTouchTarget),
                            ) {
                                Text(if (state.isSubmitting) "Reactivating…" else "Reactivate Campaign")
                            }
                        } else {
                            Text(
                                text = "Archiving switches the room to read-only mode, preserving character history without active combat or HP edits.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            OutlinedButton(
                                onClick = { showArchiveConfirm = true },
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.6f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = DndDimens.minTouchTarget),
                            ) {
                                Text("Archive Campaign (Read-Only)", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showReactivateConfirm && state.isArchived) {
        AlertDialog(
            onDismissRequest = { showReactivateConfirm = false },
            title = { Text("Reactivate ${state.campaign.name}?") },
            text = {
                Text("This campaign will return to Prep Mode. Any open session or encounter will end and remain in the campaign history.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showReactivateConfirm = false
                        onReactivateCampaign()
                    },
                    enabled = !state.isSubmitting,
                ) { Text("Reactivate") }
            },
            dismissButton = {
                TextButton(onClick = { showReactivateConfirm = false }) { Text("Cancel") }
            },
        )
    }

    if (showArchiveConfirm) {
        AlertDialog(
            onDismissRequest = { showArchiveConfirm = false },
            title = { Text("Archive ${state.campaign.name}?") },
            text = { Text("Archiving freezes all combat, HP, and hero switching into read-only mode. You can reactivate it later.") },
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

@Composable
private fun CampaignStatChip(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.88f),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

/**
 * Adds visible theme- and tablet-aware atmospheric artwork behind all 4 DM tabs using existing full-screen wallpapers.
 */
@Composable
private fun DmTabAtmosphericBackground(
    selectedTab: Int,
    isDark: Boolean,
    content: @Composable BoxScope.() -> Unit,
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isTablet = maxWidth >= 600.dp
        val bgRes = when {
            isTablet -> if (isDark) R.drawable.bg_auth_tablet_obsidian else R.drawable.bg_auth_tablet_vellum
            selectedTab == 1 || selectedTab == 3 -> if (isDark) R.drawable.bg_auth_obsidian else R.drawable.bg_auth_vellum
            else -> if (isDark) R.drawable.bg_home_obsidian else R.drawable.bg_home_vellum
        }

        Image(
            painter = painterResource(id = bgRes),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = if (isDark) {
                            listOf(
                                Color(0xFF0E0D0C).copy(alpha = 0.44f),
                                Color(0xFF0E0D0C).copy(alpha = 0.32f),
                                Color(0xFF0E0D0C).copy(alpha = 0.44f),
                            )
                        } else {
                            listOf(
                                Color(0xFFF6EFE2).copy(alpha = 0.24f),
                                Color(0xFFF6EFE2).copy(alpha = 0.16f),
                                Color(0xFFF6EFE2).copy(alpha = 0.24f),
                            )
                        },
                    ),
                ),
        )
        content()
    }
}
