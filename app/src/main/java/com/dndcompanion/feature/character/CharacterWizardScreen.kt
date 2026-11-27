package com.dndcompanion.feature.character

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dndcompanion.core.data.rules.SrdArtMapper
import com.dndcompanion.core.designsystem.BannerSeverity
import com.dndcompanion.core.designsystem.BevelPrimaryButton
import com.dndcompanion.core.designsystem.DndDimens
import com.dndcompanion.core.designsystem.DndSectionHeader
import com.dndcompanion.core.designsystem.DndTextStyles
import com.dndcompanion.core.designsystem.StatusFeedbackBanner
import com.dndcompanion.core.model.CharacterProfile
import com.dndcompanion.core.model.abilityModifier
import com.dndcompanion.core.model.formatSignedModifier
import com.dndcompanion.core.model.proficiencyBonusForLevel

/**
 * SCR-G06 — Guided 5-Step Character Creation Wizard (SRD 5.2.1 / D&D 5e 2024).
 * Showcases all 9 uniform Species cards & 12 uniform Class cards with full IME & state preservation.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CharacterWizardScreen(
    viewModel: CharacterWizardViewModel,
    onClose: () -> Unit,
    onCharacterSaved: (CharacterProfile) -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showUnsavedDialog by rememberSaveable { mutableStateOf(false) }

    fun handleBackOrClose() {
        if (state.hasUnsavedChanges) {
            showUnsavedDialog = true
        } else {
            onClose()
        }
    }

    BackHandler(onBack = ::handleBackOrClose)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface,
                    ),
                    navigationIcon = {
                        IconButton(
                            onClick = ::handleBackOrClose,
                            modifier = Modifier.defaultMinSize(
                                minWidth = DndDimens.minTouchTarget,
                                minHeight = DndDimens.minTouchTarget,
                            ),
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Close Wizard")
                        }
                    },
                    title = {
                        Column {
                            Text(
                                text = if (state.editingId > 0L) "Edit Hero" else "Create Character",
                                style = DndTextStyles.titleBar,
                            )
                            Text(
                                text = "Step ${state.step.stepNumber} of 5 · ${state.step.label}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    },
                    actions = {
                        TextButton(
                            onClick = { viewModel.saveCharacter(asDraft = true, onSaved = onCharacterSaved) },
                            enabled = !state.isSaving,
                            modifier = Modifier.defaultMinSize(minHeight = DndDimens.minTouchTarget),
                        ) {
                            Text("Save Draft")
                        }
                    },
                )
                LinearProgressIndicator(
                    progress = { state.step.stepNumber / 5f },
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp),
                )
            }
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = DndDimens.lg, vertical = DndDimens.md),
                    horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
                ) {
                    if (state.step != WizardStep.IDENTITY) {
                        OutlinedButton(
                            onClick = viewModel::previousStep,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = DndDimens.minTouchTarget),
                        ) {
                            Text("Back")
                        }
                    }
                    if (state.step != WizardStep.REVIEW) {
                        BevelPrimaryButton(
                            text = "Continue",
                            onClick = viewModel::nextStep,
                            modifier = Modifier.weight(1.4f),
                        )
                    } else {
                        BevelPrimaryButton(
                            text = "Complete Hero",
                            onClick = { viewModel.saveCharacter(asDraft = false, onSaved = onCharacterSaved) },
                            loading = state.isSaving,
                            enabled = state.canComplete,
                            modifier = Modifier.weight(1.4f),
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .imePadding(),
        ) {
            state.errorMessage?.let { err ->
                StatusFeedbackBanner(
                    severity = BannerSeverity.ERROR,
                    message = err,
                    modifier = Modifier.padding(horizontal = DndDimens.lg, vertical = DndDimens.sm),
                )
            }

            when (state.step) {
                WizardStep.IDENTITY -> IdentityAndSpeciesStep(state = state, viewModel = viewModel)
                WizardStep.CLASS_LEVEL -> ClassAndLevelStep(state = state, viewModel = viewModel)
                WizardStep.ABILITIES -> AbilityScoresStep(state = state, viewModel = viewModel)
                WizardStep.GEAR_BIO -> GearAndBioStep(state = state, viewModel = viewModel)
                WizardStep.REVIEW -> ReviewStep(state = state)
            }
        }
    }

    if (showUnsavedDialog) {
        AlertDialog(
            onDismissRequest = { showUnsavedDialog = false },
            title = { Text("Unsaved Character Changes") },
            text = { Text("Would you like to save this hero as a Draft in your Character Library before exiting?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showUnsavedDialog = false
                        viewModel.saveCharacter(asDraft = true, onSaved = onCharacterSaved)
                    },
                ) { Text("Save Draft & Exit") }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showUnsavedDialog = false
                        onClose()
                    },
                ) { Text("Discard", color = MaterialTheme.colorScheme.error) }
            },
        )
    }
}

@Composable
private fun IdentityAndSpeciesStep(
    state: CharacterWizardUiState,
    viewModel: CharacterWizardViewModel,
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 148.dp),
        contentPadding = PaddingValues(DndDimens.lg),
        horizontalArrangement = Arrangement.spacedBy(DndDimens.md),
        verticalArrangement = Arrangement.spacedBy(DndDimens.md),
        modifier = Modifier.fillMaxSize(),
    ) {
        item(
            key = "identity_fields",
            contentType = "form",
            span = { androidx.compose.foundation.lazy.grid.GridItemSpan(maxLineSpan) },
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(DndDimens.md)) {
                OutlinedTextField(
                    value = state.name,
                    onValueChange = viewModel::onNameChanged,
                    label = { Text("Character Name *") },
                    placeholder = { Text("e.g., Lyra Moonwhisper") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                DndSectionHeader("ORIGIN BACKGROUND (SRD 5.2.1)")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
                ) {
                    state.srdBackgrounds.forEach { bg ->
                        FilterChip(
                            selected = state.background.equals(bg.name, ignoreCase = true),
                            onClick = { viewModel.onBackgroundSelected(bg) },
                            label = { Text(bg.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        )
                    }
                }

                DndSectionHeader("CREST TRIM")
                Row(horizontalArrangement = Arrangement.spacedBy(DndDimens.sm)) {
                    listOf("brass" to "Brass", "verdigris" to "Verdigris", "ochre" to "Ochre").forEach { (key, label) ->
                        FilterChip(
                            selected = state.crestTrim == key,
                            onClick = { viewModel.onCrestTrimSelected(key) },
                            label = { Text(label) },
                        )
                    }
                }

                DndSectionHeader("CHOOSE SPECIES (${state.srdSpecies.size} SRD 5.2.1)")
            }
        }

        items(
            items = state.srdSpecies,
            key = { it.index },
            contentType = { "species_card" },
        ) { species ->
            val selected = state.species.equals(species.name, ignoreCase = true)
            DeckSelectionCard(
                title = species.name,
                subtitle = "${species.size} · ${species.speed} ft.",
                drawableRes = SrdArtMapper.speciesCardDrawable(species.index),
                selected = selected,
                onClick = { viewModel.onSpeciesSelected(species) },
            )
        }
    }
}

@Composable
private fun ClassAndLevelStep(
    state: CharacterWizardUiState,
    viewModel: CharacterWizardViewModel,
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 148.dp),
        contentPadding = PaddingValues(DndDimens.lg),
        horizontalArrangement = Arrangement.spacedBy(DndDimens.md),
        verticalArrangement = Arrangement.spacedBy(DndDimens.md),
        modifier = Modifier.fillMaxSize(),
    ) {
        item(
            key = "class_level_header",
            contentType = "header",
            span = { androidx.compose.foundation.lazy.grid.GridItemSpan(maxLineSpan) },
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(DndDimens.md)) {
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
                        Column {
                            DndSectionHeader("STARTING BASE LEVEL")
                            Text(
                                text = "Proficiency ${formatSignedModifier(proficiencyBonusForLevel(state.baseLevel))} · Hit Die d${state.selectedClassHitDie}",
                                style = DndTextStyles.statCompact,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { viewModel.onLevelChanged(-1) },
                                enabled = state.baseLevel > 1,
                                modifier = Modifier.defaultMinSize(DndDimens.minTouchTarget, DndDimens.minTouchTarget),
                            ) {
                                Icon(Icons.Rounded.Remove, contentDescription = "Decrease Level")
                            }
                            Text(
                                text = "Lv ${state.baseLevel}",
                                style = DndTextStyles.statValue,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            IconButton(
                                onClick = { viewModel.onLevelChanged(+1) },
                                enabled = state.baseLevel < 20,
                                modifier = Modifier.defaultMinSize(DndDimens.minTouchTarget, DndDimens.minTouchTarget),
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "Increase Level")
                            }
                        }
                    }
                }
                DndSectionHeader("CHOOSE CLASS (${state.srdClasses.size} SRD 5.2.1)")
            }
        }

        items(
            items = state.srdClasses,
            key = { it.index },
            contentType = { "class_card" },
        ) { srdClass ->
            val selected = state.className.equals(srdClass.name, ignoreCase = true)
            DeckSelectionCard(
                title = srdClass.name,
                subtitle = "d${srdClass.hitDie} · ${srdClass.primaryAbility.desc.ifBlank { "Core" }}",
                drawableRes = SrdArtMapper.classCardDrawable(srdClass.index),
                selected = selected,
                onClick = { viewModel.onClassSelected(srdClass) },
            )
        }
    }
}

@Composable
private fun DeckSelectionCard(
    title: String,
    subtitle: String,
    drawableRes: Int,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
        Column {
            Image(
                painter = painterResource(id = drawableRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.75f)
                    .clip(MaterialTheme.shapes.medium),
            )
            Column(
                modifier = Modifier.padding(DndDimens.sm),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = title,
                    style = DndTextStyles.titleBar.copy(fontSize = MaterialTheme.typography.titleMedium.fontSize),
                    color = if (selected) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (selected) {
                        MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun AbilityScoresStep(
    state: CharacterWizardUiState,
    viewModel: CharacterWizardViewModel,
) {
    val abilities = listOf(
        Triple("STR", "Strength", state.strength),
        Triple("DEX", "Dexterity", state.dexterity),
        Triple("CON", "Constitution", state.constitution),
        Triple("INT", "Intelligence", state.intelligence),
        Triple("WIS", "Wisdom", state.wisdom),
        Triple("CHA", "Charisma", state.charisma),
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(DndDimens.lg),
        verticalArrangement = Arrangement.spacedBy(DndDimens.md),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DndSectionHeader("ABILITY SCORES")
            OutlinedButton(
                onClick = viewModel::applyStandardArray,
                modifier = Modifier.defaultMinSize(minHeight = DndDimens.minTouchTarget),
            ) {
                Text("Standard Array")
            }
        }

        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(DndDimens.md),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                StatPill("Max HP", "${state.computedMaxHp}")
                StatPill("Unarmored AC", "${state.computedAc}")
                StatPill("Initiative", formatSignedModifier(abilityModifier(state.dexterity)))
            }
        }

        abilities.forEach { (key, label, score) ->
            val mod = abilityModifier(score)
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = DndDimens.md, vertical = DndDimens.sm),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(label, style = DndTextStyles.titleBar)
                        Text(
                            text = "Modifier ${formatSignedModifier(mod)}",
                            style = DndTextStyles.statCompact,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { viewModel.adjustAbility(key, -1) },
                            enabled = score > 3,
                            modifier = Modifier.defaultMinSize(DndDimens.minTouchTarget, DndDimens.minTouchTarget),
                        ) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Decrease $label")
                        }
                        Text(
                            text = "$score",
                            style = DndTextStyles.statValue,
                            modifier = Modifier.padding(horizontal = DndDimens.sm),
                        )
                        IconButton(
                            onClick = { viewModel.adjustAbility(key, +1) },
                            enabled = score < 20,
                            modifier = Modifier.defaultMinSize(DndDimens.minTouchTarget, DndDimens.minTouchTarget),
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Increase $label")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GearAndBioStep(
    state: CharacterWizardUiState,
    viewModel: CharacterWizardViewModel,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(DndDimens.lg),
        verticalArrangement = Arrangement.spacedBy(DndDimens.md),
    ) {
        DndSectionHeader("STARTER EQUIPMENT & INVENTORY")
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
        ) {
            OutlinedTextField(
                value = state.newItemName,
                onValueChange = viewModel::onNewItemNameChanged,
                label = { Text("Add Gear Item") },
                placeholder = { Text("e.g., Longbow, Leather Armor") },
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
            BevelPrimaryButton(
                text = "Add",
                onClick = viewModel::addEquipmentItem,
                enabled = state.newItemName.isNotBlank(),
            )
        }

        state.equipment.forEachIndexed { index, item ->
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = MaterialTheme.shapes.small,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = DndDimens.md, vertical = DndDimens.xs),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${item.name} ×${item.quantity}",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    IconButton(
                        onClick = { viewModel.removeEquipmentItem(index) },
                        modifier = Modifier.defaultMinSize(DndDimens.minTouchTarget, DndDimens.minTouchTarget),
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Remove ${item.name}")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(DndDimens.sm))
        DndSectionHeader("BACKSTORY & PERSONALITY (OPTIONAL)")
        OutlinedTextField(
            value = state.backstory,
            onValueChange = viewModel::onBackstoryChanged,
            label = { Text("Backstory") },
            minLines = 4,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun ReviewStep(state: CharacterWizardUiState) {
    val artRes = SrdArtMapper.portraitForPreset(
        presetId = state.avatarPresetId,
        speciesFallback = state.species,
        classFallback = state.className,
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(DndDimens.lg),
        verticalArrangement = Arrangement.spacedBy(DndDimens.md),
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainer,
            shape = MaterialTheme.shapes.large,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.padding(DndDimens.lg),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Image(
                    painter = painterResource(id = artRes),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(88.dp)
                        .clip(MaterialTheme.shapes.medium),
                )
                Spacer(modifier = Modifier.width(DndDimens.md))
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = state.name.ifBlank { "Unnamed Hero" },
                        style = DndTextStyles.displayHero,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "${state.species} · ${state.className} · Level ${state.baseLevel}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    if (state.background.isNotBlank()) {
                        Text(
                            text = "Origin: ${state.background}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        Surface(
            color = MaterialTheme.colorScheme.surfaceContainer,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(DndDimens.md),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                StatPill("Base HP", "${state.computedMaxHp}")
                StatPill("AC", "${state.computedAc}")
                StatPill("Speed", "${state.selectedSpeciesSpeed} ft.")
                StatPill("Prof", formatSignedModifier(proficiencyBonusForLevel(state.baseLevel)))
            }
        }

        StatusFeedbackBanner(
            severity = BannerSeverity.INFO,
            message = "Saved to your global Character Library. Joining a campaign creates an isolated Campaign Character State so DM HP/Death Save edits never alter this base profile.",
        )
    }
}

@Composable
private fun StatPill(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, style = DndTextStyles.statValue, color = MaterialTheme.colorScheme.onSurface)
    }
}
