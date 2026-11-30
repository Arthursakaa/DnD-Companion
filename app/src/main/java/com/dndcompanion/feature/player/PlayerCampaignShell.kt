package com.dndcompanion.feature.player

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.dndcompanion.R
import com.dndcompanion.core.data.rules.Dnd2024RulesEngine
import com.dndcompanion.core.data.rules.SrdArtMapper
import com.dndcompanion.core.designsystem.DndThemeTokens
import com.dndcompanion.core.designsystem.Hero25DStageView
import com.dndcompanion.core.designsystem.Hero2DAvatarPortrait
import com.dndcompanion.core.designsystem.OrnamentalCard
import com.dndcompanion.core.designsystem.OrnamentalDivider
import com.dndcompanion.core.designsystem.TexturedBackground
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
import com.dndcompanion.core.model.calculateDnd2024InitiativeBonus
import com.dndcompanion.core.model.calculateDnd2024SkillBonus
import com.dndcompanion.core.model.calculateDnd2024SpellAttackBonus
import com.dndcompanion.core.model.calculateDnd2024SpellSaveDc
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
                            painter = painterResource(
                                id = when (tab) {
                                    PlayerShellTab.CHARACTER -> R.drawable.ic_gi_bow_arrow
                                    PlayerShellTab.COMBAT -> R.drawable.ic_gi_crossed_swords
                                    PlayerShellTab.CAMPAIGN -> R.drawable.ic_gi_tower_flag
                                },
                            ),
                            contentDescription = tab.label,
                            modifier = Modifier.size(22.dp),
                        )
                    },
                    label = { Text(tab.label) },
                )
            }
        },
    ) {
        Scaffold(
            containerColor = Color.Transparent,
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
                            Text(state.campaign.name.uppercase(), style = DndTextStyles.displayHero)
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
            TexturedBackground {
            when (selectedTab) {
                0 -> PlayerShowcaseTabContent(
                    state = state,
                    contentPadding = innerPadding,
                    onOpenTraditionalSheet = { showTraditionalSheet = true },
                    onPrivateNoteChanged = viewModel::onPrivateNoteChanged,
                    onSavePrivateNote = viewModel::savePrivateNote,
                    onRetryLoad = viewModel::refreshAll,
                    onToggleEquipItem = viewModel::toggleEquipItem,
                    onUnequipSlot = viewModel::unequipSlot,
                    onUseConsumable = viewModel::useConsumableItem,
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
                            text = buildString {
                                append("Traditional Sheet · ")
                                append(profile.subspecies.ifBlank { profile.species })
                                append(" ${profile.className} · Lv ${ccs.campaignLevel}")
                            },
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
            val isDark = DndThemeTokens.isDark
            val bannerRes = SrdArtMapper.stageBackdropDrawable(profile.className, isDark)
            val matchedClass = state.srdClasses.firstOrNull { it.name.equals(profile.className, ignoreCase = true) }
            val matchedBg = state.srdBackgrounds.firstOrNull { it.name.equals(profile.background, ignoreCase = true) }
            val matchedSpecies = state.srdSpecies.firstOrNull { it.name.equals(profile.species, ignoreCase = true) }

            // Auto-hydrate D&D 2024 SRD defaults for legacy characters like Lester
            val effectiveSaves = profile.savingThrowProficiencies.ifEmpty {
                matchedClass?.savingThrows?.map { it.name.uppercase() }.orEmpty()
            }
            val effectiveOriginFeat = profile.originFeat.ifBlank {
                matchedBg?.feat?.name.orEmpty()
            }
            val effectiveSkills = profile.skillProficiencies.ifEmpty {
                matchedBg?.let(Dnd2024RulesEngine::backgroundSkillProficiencies).orEmpty()
            }
            val effectiveTools = profile.toolProficiencies.ifEmpty {
                matchedBg?.let(Dnd2024RulesEngine::backgroundToolProficiencies).orEmpty()
            }
            val spellAbility = profile.spellcastingAbility.ifBlank {
                Dnd2024RulesEngine.spellcastingAbilityForClass(profile.className)
            }
            val levelGatedTraits = Dnd2024RulesEngine.speciesFeaturesWithLevels(
                speciesName = profile.species,
                subspeciesName = profile.subspecies,
                srdSpecies = state.srdSpecies,
                srdTraits = state.srdTraits,
            )
            val classFeatures = state.srdFeatures.filter { f ->
                f.classRef.name.equals(profile.className, ignoreCase = true) &&
                    Dnd2024RulesEngine.parseFeatureLevel(f.level.name) <= ccs.campaignLevel
            }.distinctBy { it.index }

            // 1. HERO BANNER HEADER CARD (Safe padding clears all 4 ornamental corners cleanly)
            OrnamentalCard(
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = bannerRes),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        alpha = if (isDark) 0.35f else 0.25f,
                        modifier = Modifier.matchParentSize(),
                    )
                    Column(
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 22.dp),
                        verticalArrangement = Arrangement.spacedBy(DndDimens.md),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(DndDimens.md),
                        ) {
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = DndThemeTokens.extendedColors.alcoveBackdrop,
                                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                                modifier = Modifier.size(72.dp),
                            ) {
                                Hero25DStageView(
                                    species = profile.species,
                                    className = profile.className,
                                    appearance = profile.resolvedAvatarAppearance(),
                                    zoomMode = "face",
                                    isDark = isDark,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(profile.name.uppercase(), style = DndTextStyles.displayHero)
                                Text(
                                    text = "${profile.subspecies.ifBlank { profile.species }} · ${profile.className} · Lv ${ccs.campaignLevel}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Text(
                                    text = listOfNotNull(
                                        profile.background.takeIf { it.isNotBlank() },
                                        effectiveOriginFeat.takeIf { it.isNotBlank() }?.let { "Feat: $it" },
                                        profile.alignment.takeIf { it.isNotBlank() },
                                    ).joinToString(" · "),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        HpBarAndReadout(
                            currentHp = ccs.currentHp,
                            maxHp = ccs.maxHp,
                            tempHp = ccs.tempHp,
                            caption = "Live Synced",
                        )
                    }
                }
            }

            // 2. COMBAT VITALS 2x3 GRID
            DndSectionHeader("COMBAT VITALS")
            val initMod = calculateDnd2024InitiativeBonus(profile.dexterity, ccs.campaignLevel, effectiveOriginFeat)
            val passivePerc = 10 + calculateDnd2024SkillBonus(
                abilityScore = profile.wisdom,
                level = ccs.campaignLevel,
                isProficient = effectiveSkills.any { it.equals("Perception", ignoreCase = true) },
            )
            val combatMetrics = listOf(
                "ARMOR CLASS" to "${profile.baseAc}",
                "INITIATIVE" to formatSignedModifier(initMod),
                "SPEED" to "${profile.speedFt} ft",
                "PROFICIENCY" to formatSignedModifier(proficiencyBonusForLevel(ccs.campaignLevel)),
                "PASSIVE PERC" to "$passivePerc",
                "HIT DICE" to "${ccs.campaignLevel}${profile.hitDice.removePrefix("1")}",
            )
            combatMetrics.chunked(3).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
                ) {
                    row.forEach { (label, value) ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            shape = MaterialTheme.shapes.small,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.weight(1f),
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(value, style = DndTextStyles.statValue, color = MaterialTheme.colorScheme.primary)
                                Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            // 3. ABILITY SCORES & SAVING THROWS 2x3 GRID
            DndSectionHeader("ABILITY SCORES & SAVING THROWS")
            val scores = listOf(
                "STR" to profile.strength,
                "DEX" to profile.dexterity,
                "CON" to profile.constitution,
                "INT" to profile.intelligence,
                "WIS" to profile.wisdom,
                "CHA" to profile.charisma,
            )
            scores.chunked(3).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
                ) {
                    row.forEach { (abbr, value) ->
                        val isSaveProf = effectiveSaves.any { it.equals(abbr, ignoreCase = true) }
                        val saveBonus = calculateDnd2024SkillBonus(value, ccs.campaignLevel, isSaveProf)
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            shape = MaterialTheme.shapes.small,
                            border = BorderStroke(
                                width = if (isSaveProf) 1.5.dp else 1.dp,
                                color = if (isSaveProf) MaterialTheme.colorScheme.primary.copy(alpha = 0.7f) else MaterialTheme.colorScheme.outlineVariant,
                            ),
                            modifier = Modifier.weight(1f),
                        ) {
                            Column(
                                modifier = Modifier.padding(DndDimens.sm),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(abbr, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                Text(formatSignedModifier(abilityModifier(value)), style = DndTextStyles.statValue)
                                Text("$value", style = DndTextStyles.statCompact, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    text = (if (isSaveProf) "● " else "○ ") + "Save ${formatSignedModifier(saveBonus)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSaveProf) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }

            // 4. ATTACKS & SPELLCASTING TABLE
            DndSectionHeader("ATTACKS & SPELLCASTING")
            val weaponId = profile.resolvedAvatarAppearance().weaponId
            val pb = proficiencyBonusForLevel(ccs.campaignLevel)
            val weaponAttackBonus = pb + abilityModifier(
                if (weaponId in listOf("dagger", "bow")) profile.dexterity else profile.strength,
            )
            val weaponDamage = when (weaponId) {
                "greatsword" -> "2d6 Slashing"
                "longsword" -> "1d8 Slashing"
                "dagger" -> "1d4 Piercing"
                "bow" -> "1d8 Piercing"
                "greataxe" -> "1d12 Slashing"
                "mace" -> "1d6 Bludgeoning"
                "staff", "quarterstaff" -> "1d6 Bludgeoning"
                "fire_magic" -> "1d10 Fire (Spell)"
                else -> "1 + STR Bludgeoning"
            }
            OrnamentalCard(
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 22.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(weaponId.replace("_", " ").replaceFirstChar(Char::uppercase), style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = "${formatSignedModifier(weaponAttackBonus)} to hit · $weaponDamage",
                            style = DndTextStyles.statCompact,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    if (spellAbility.isNotBlank()) {
                        OrnamentalDivider()
                        val spellScore = profile.abilityScoreByAbbr(spellAbility)
                        val dc = calculateDnd2024SpellSaveDc(spellScore, ccs.campaignLevel)
                        val atk = formatSignedModifier(calculateDnd2024SpellAttackBonus(spellScore, ccs.campaignLevel))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Spellcasting ($spellAbility)", style = MaterialTheme.typography.bodyMedium)
                            Text("DC $dc · Attack $atk", style = DndTextStyles.statCompact, color = MaterialTheme.colorScheme.secondary)
                        }
                    }
                }
            }

            // 5. ALL 18 SKILLS MATRIX
            if (state.srdSkills.isNotEmpty()) {
                DndSectionHeader("SKILLS (18 D&D 2024 SKILLS)")
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(DndDimens.md), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        state.srdSkills.forEach { sk ->
                            val abbr = sk.abilityScore.name.uppercase().take(3)
                            val isProf = effectiveSkills.any { it.equals(sk.name, ignoreCase = true) }
                            val total = calculateDnd2024SkillBonus(profile.abilityScoreByAbbr(abbr), ccs.campaignLevel, isProf)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "${if (isProf) "●" else "○"} ${sk.name} ($abbr)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isProf) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = formatSignedModifier(total),
                                    style = DndTextStyles.statCompact,
                                    color = if (isProf) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }

            // 6. FEATURES, TRAITS & EQUIPMENT LEDGER
            DndSectionHeader("FEATURES, TRAITS & EQUIPMENT")
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(DndDimens.md), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (effectiveOriginFeat.isNotBlank()) {
                        Text("Origin Feat: $effectiveOriginFeat", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                    }
                    if (levelGatedTraits.isNotEmpty()) {
                        val unlocked = levelGatedTraits.filter { ccs.campaignLevel >= it.unlockLevel }
                        val locked = levelGatedTraits.filter { ccs.campaignLevel < it.unlockLevel }
                        if (unlocked.isNotEmpty()) {
                            Text("Active Species Features: ${unlocked.joinToString(", ") { it.name }}", style = MaterialTheme.typography.bodySmall)
                        }
                        if (locked.isNotEmpty()) {
                            Text(
                                text = "Upcoming: ${locked.joinToString(", ") { "${it.name} (Lv ${it.unlockLevel})" }}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    if (classFeatures.isNotEmpty()) {
                        Text("Class Features: ${classFeatures.take(8).joinToString(", ") { it.name }}", style = MaterialTheme.typography.bodySmall)
                    }
                    if (effectiveTools.isNotEmpty()) {
                        Text("Tools: ${effectiveTools.joinToString(", ")}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text("Languages: ${profile.languages.joinToString(", ")}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (profile.equipment.isNotEmpty()) {
                        OrnamentalDivider()
                        Text(
                            text = "Equipment: ${profile.equipment.joinToString(", ") { "${it.name} ×${it.quantity}" }}",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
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
        val isDark = DndThemeTokens.isDark
        val bannerRes = SrdArtMapper.campaignBannerDrawable(state.campaign.name, state.campaign.id, isDark)
        val profile = state.linkedProfile
        val ccs = state.activeState

        OrnamentalCard(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Image(
                    painter = painterResource(id = bannerRes),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    alpha = if (isDark) 0.35f else 0.28f,
                    modifier = Modifier.matchParentSize(),
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.72f),
                                    MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.94f),
                                ),
                            ),
                        ),
                )
                Column(
                    modifier = Modifier.padding(DndDimens.md),
                    verticalArrangement = Arrangement.spacedBy(DndDimens.md),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(DndDimens.md),
                    ) {
                        if (profile != null) {
                            val artRes = SrdArtMapper.portraitForPreset(
                                presetId = profile.avatarPresetId,
                                speciesFallback = profile.species,
                                classFallback = profile.className,
                            )
                            Surface(
                                shape = CircleShape,
                                border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
                                modifier = Modifier.size(56.dp),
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
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            DndSectionHeader("YOUR CAMPAIGN CHARACTER")
                            Text(
                                text = profile?.let { "${it.name} · ${it.species} ${it.className} LV ${ccs?.campaignLevel ?: it.baseLevel}" }
                                    ?: "No Hero Assigned",
                                style = DndTextStyles.titleBar,
                            )
                            Text(
                                text = state.activeSession?.let {
                                    "Session #${it.sessionNumber} Live · Isolated State"
                                } ?: "Prep Mode · Invite ${state.campaign.inviteCode}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    if (state.isArchived) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(DndDimens.md),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
                            ) {
                                Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                                Text("Archived — Hero Switching Frozen", style = MaterialTheme.typography.labelLarge)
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
                }
            }
        }

        DndSectionHeader("PARTY & MEMBER DIRECTORY (${state.members.size})")
        state.members.forEach { member ->
            val isDmMember = member.role == "dm"
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = DndDimens.md, vertical = DndDimens.md),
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
                            text = if (isDmMember) "Campaign Owner · DM" else "Party Member",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = if (isDmMember) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer,
                    ) {
                        Text(
                            text = if (isDmMember) "DM" else "Player",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isDmMember) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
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
