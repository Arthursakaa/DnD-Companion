package com.dndcompanion.feature.character

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Female
import androidx.compose.material.icons.rounded.Hardware
import androidx.compose.material.icons.rounded.Male
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material.icons.rounded.ZoomOut
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dndcompanion.R
import com.dndcompanion.core.data.rules.Dnd2024RulesEngine
import com.dndcompanion.core.data.rules.RpgItemCategory
import com.dndcompanion.core.data.rules.SrdArtMapper
import com.dndcompanion.core.designsystem.BannerSeverity
import com.dndcompanion.core.designsystem.BevelPrimaryButton
import com.dndcompanion.core.designsystem.DndDimens
import com.dndcompanion.core.designsystem.DndSectionHeader
import com.dndcompanion.core.designsystem.DndTextStyles
import com.dndcompanion.core.designsystem.DndThemeTokens
import com.dndcompanion.core.designsystem.Hero25DStageView
import com.dndcompanion.core.designsystem.StatusFeedbackBanner
import com.dndcompanion.core.designsystem.TexturedBackground
import com.dndcompanion.core.model.CharacterProfile
import com.dndcompanion.core.model.abilityModifier
import com.dndcompanion.core.model.formatSignedModifier
import com.dndcompanion.core.model.proficiencyBonusForLevel

private data class StudioTabSpec(
    val label: String,
    @DrawableRes val iconRes: Int,
)

private data class HairStyleOption(
    val id: String,
    val label: String,
)

private data class HairColorOption(
    val hex: String,
    val label: String,
    val color: Color,
)

private data class WeaponOption(
    val id: String,
    val label: String,
    val itemName: String?,
    val subtitle: String,
)

private val STUDIO_TABS = listOf(
    StudioTabSpec("Hero", R.drawable.ic_gi_person),
    StudioTabSpec("Look", R.drawable.ic_gi_hood),
    StudioTabSpec("Class", R.drawable.ic_gi_crown),
    StudioTabSpec("Weapon", R.drawable.ic_gi_crossed_swords),
    StudioTabSpec("Stats", R.drawable.ic_gi_scroll_unfurled),
)

private val HAIR_STYLES = listOf(
    HairStyleOption("spiky", "Spiky"),
    HairStyleOption("swept", "Side Swept"),
    HairStyleOption("bob", "Short Bob"),
    HairStyleOption("long", "Long"),
    HairStyleOption("ponytail", "Ponytail"),
    HairStyleOption("hood", "Hooded"),
)

private val HAIR_COLORS = listOf(
    HairColorOption("#3B2820", "Espresso", Color(0xFF3B2820)),
    HairColorOption("#1E2028", "Raven", Color(0xFF1E2028)),
    HairColorOption("#D9DCE3", "Silver", Color(0xFFD9DCE3)),
    HairColorOption("#E2B75B", "Gold", Color(0xFFE2B75B)),
    HairColorOption("#A9442C", "Auburn", Color(0xFFA9442C)),
    HairColorOption("#8E2430", "Crimson", Color(0xFF8E2430)),
    HairColorOption("#2B7A5B", "Emerald", Color(0xFF2B7A5B)),
    HairColorOption("#2E5A94", "Sapphire", Color(0xFF2E5A94)),
)

private val WEAPON_OPTIONS = listOf(
    WeaponOption("longsword", "Longsword", "Longsword", "1d8 Slashing · Classic Blade"),
    WeaponOption("greatsword", "Greatsword", "Greatsword", "2d6 Slashing · Heavy Two-Handed"),
    WeaponOption("dagger", "Twin Daggers", "Dagger", "1d4 Piercing · Fast & Nimble"),
    WeaponOption("staff", "Arcane Staff", "Arcane Focus", "Spellcasting Crystal Staff"),
    WeaponOption("bow", "Longbow", "Longbow", "1d8 Piercing · Ranged Hunter"),
    WeaponOption("greataxe", "Greataxe", "Greataxe", "1d12 Slashing · Brutal Cleave"),
    WeaponOption("mace", "Sacred Mace", "Mace", "1d6 Bludgeoning · Cleric Weapon"),
    WeaponOption("quarterstaff", "Quarterstaff", "Quarterstaff", "1d6 Bludgeoning · Monk Staff"),
    WeaponOption("fire_magic", "Fire Magic", null, "Arcane Flame Orb in Hand"),
    WeaponOption("none", "Unarmed", null, "Empty Hands"),
)

private val OUTFIT_STYLES = listOf(
    "fighter" to "Fighter Armor",
    "wizard" to "Wizard Coat",
    "rogue" to "Rogue Scarf",
    "ranger" to "Ranger Cloak",
    "paladin" to "Paladin Tabard",
    "barbarian" to "Barbarian Fur",
    "cleric" to "Cleric Robes",
    "bard" to "Bard Doublet",
    "druid" to "Druid Mantle",
    "monk" to "Monk Gi",
    "sorcerer" to "Sorcerer Tunic",
    "warlock" to "Warlock Coat",
)

/**
 * SCR-G06 — Roblox-Inspired Live 2.5D Hero Studio (Three.js Stage + Modular 2D Paper-Doll).
 * Keeps the animated avatar pinned at top while beginners and D&D veterans customize Hero, Look,
 * Class & Origin, Weapon in Hand, and Auto/Custom Stats in real time.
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
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var showDiscardDialog by rememberSaveable { mutableStateOf(false) }

    // RPG Auto-Zoom: smoothly focuses on the hero's face when customizing hair/look
    LaunchedEffect(selectedTab) {
        viewModel.setZoomMode(if (selectedTab == 1) "face" else "full")
    }

    val handleBack = {
        if (state.hasUnsavedChanges) {
            showDiscardDialog = true
        } else {
            onClose()
        }
    }
    BackHandler(onBack = handleBack)

    if (showDiscardDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardDialog = false },
            title = { Text("Save Hero Draft?") },
            text = { Text("Your hero changes have not been saved yet. You can save them as a draft or exit without saving.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDiscardDialog = false
                        viewModel.saveCharacter(asDraft = true, onSaved = onCharacterSaved)
                    },
                ) {
                    Text("Save Draft")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDiscardDialog = false
                        onClose()
                    },
                ) {
                    Text("Discard")
                }
            },
        )
    }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                ),
                navigationIcon = {
                    IconButton(
                        onClick = handleBack,
                        modifier = Modifier.defaultMinSize(DndDimens.minTouchTarget, DndDimens.minTouchTarget),
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                title = {
                    Column {
                        Text(
                            text = if (state.editingId > 0L) "Edit Hero · Step ${selectedTab + 1}/5" else "Hero Studio · Step ${selectedTab + 1}/5",
                            style = DndTextStyles.titleBar,
                        )
                        Text(
                            text = "${STUDIO_TABS[selectedTab].label} · ${state.species.ifBlank { "Human" }} ${state.className.ifBlank { "Fighter" }}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                actions = {
                    TextButton(
                        onClick = { viewModel.saveCharacter(asDraft = true, onSaved = onCharacterSaved) },
                        enabled = !state.isSaving,
                    ) {
                        Text("Draft")
                    }
                },
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 4.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    LinearProgressIndicator(
                        progress = { (selectedTab + 1) / 5f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = DndDimens.md, vertical = DndDimens.sm),
                        horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (selectedTab > 0) {
                            OutlinedButton(
                                onClick = { selectedTab -= 1 },
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier.defaultMinSize(minHeight = DndDimens.minTouchTarget),
                            ) {
                                Text("← Back")
                            }
                        } else {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = state.name.ifBlank { "Name your hero" },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (state.name.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "HP ${state.computedMaxHp} · AC ${state.computedAc}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }

                        if (selectedTab < STUDIO_TABS.lastIndex) {
                            BevelPrimaryButton(
                                text = "Next: ${STUDIO_TABS[selectedTab + 1].label} →",
                                onClick = { selectedTab += 1 },
                                modifier = Modifier.weight(1f),
                            )
                        } else {
                            BevelPrimaryButton(
                                text = if (state.isSaving) "Saving..." else "Save Hero ✓",
                                onClick = {
                                    if (state.name.isBlank()) {
                                        selectedTab = 0
                                    }
                                    viewModel.saveCharacter(asDraft = false, onSaved = onCharacterSaved)
                                },
                                enabled = !state.isSaving,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        TexturedBackground {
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
                        modifier = Modifier.padding(horizontal = DndDimens.md, vertical = DndDimens.xs),
                    )
                }

                // 1. STICKY TOP 2.5D THREE.JS HERO STAGE (Roblox-Style Live Preview)
                HeroStudioStageHeader(
                    state = state,
                    onToggleGender = {
                        val next = if (state.appearance.gender == "female") "male" else "female"
                        viewModel.onGenderSelected(next)
                    },
                    onRandomize = viewModel::onRandomizeHero,
                    onToggleZoom = viewModel::onToggleZoomMode,
                )

                // 2. ROBLOX-STYLE CATEGORY TABS (Jump to any step anytime)
                PrimaryTabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.primary,
                ) {
                    STUDIO_TABS.forEachIndexed { idx, tab ->
                        Tab(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            text = {
                                Text(
                                    text = tab.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                            icon = {
                                Icon(
                                    painter = painterResource(id = tab.iconRes),
                                    contentDescription = tab.label,
                                    modifier = Modifier.size(18.dp),
                                )
                            },
                        )
                    }
                }

                // 3. SCROLLABLE CUSTOMIZATION DRAWER
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                ) {
                    when (selectedTab) {
                        0 -> HeroIdentityTab(state = state, viewModel = viewModel)
                        1 -> HeroLookTab(state = state, viewModel = viewModel)
                        2 -> HeroClassOriginTab(state = state, viewModel = viewModel)
                        3 -> HeroWeaponGearTab(state = state, viewModel = viewModel)
                        4 -> HeroStatsBioTab(state = state, viewModel = viewModel)
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroStudioStageHeader(
    state: CharacterWizardUiState,
    onToggleGender: () -> Unit,
    onRandomize: () -> Unit,
    onToggleZoom: () -> Unit,
) {
    val isDark = DndThemeTokens.isDark
    val bgBrush = if (isDark) {
        Brush.verticalGradient(
            listOf(
                Color(0xFF141820),
                Color(0xFF1C2230),
                MaterialTheme.colorScheme.surface,
            ),
        )
    } else {
        Brush.verticalGradient(
            listOf(
                Color(0xFFE7DFD0),
                Color(0xFFF2ECE0),
                MaterialTheme.colorScheme.surface,
            ),
        )
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(250.dp)
            .background(bgBrush),
    ) {
        Hero25DStageView(
            species = state.species.ifBlank { "Human" },
            className = state.className.ifBlank { "Fighter" },
            appearance = state.appearance,
            zoomMode = state.zoomMode,
            isDark = isDark,
            modifier = Modifier.fillMaxSize(),
        )

        // Top-Left Live Combat Pill
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.88f),
            shape = CircleShape,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(DndDimens.sm),
        ) {
            Text(
                text = "HP ${state.computedMaxHp} · AC ${state.computedAc}",
                style = DndTextStyles.statCompact,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            )
        }

        // Top-Right Quick Controls (Gender, Randomize, Zoom)
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(DndDimens.sm),
        ) {
            StageQuickIconButton(
                icon = if (state.appearance.gender == "female") Icons.Rounded.Female else Icons.Rounded.Male,
                contentDescription = "Toggle Gender",
                onClick = onToggleGender,
            )
            StageQuickIconButton(
                icon = Icons.Rounded.Casino,
                contentDescription = "Randomize Hero",
                onClick = onRandomize,
            )
            StageQuickIconButton(
                icon = if (state.zoomMode == "face") Icons.Rounded.ZoomOut else Icons.Rounded.ZoomIn,
                contentDescription = "Toggle Zoom",
                onClick = onToggleZoom,
            )
        }

        // Bottom-Left Subtle 2.5D Interaction Hint
        Surface(
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(horizontal = DndDimens.sm, vertical = 6.dp),
        ) {
            Text(
                text = "Drag to tilt 2.5D · ${if (state.appearance.gender == "female") "Female" else "Male"}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
            )
        }
    }
}

@Composable
private fun StageQuickIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.size(38.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HeroIdentityTab(
    state: CharacterWizardUiState,
    viewModel: CharacterWizardViewModel,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(DndDimens.md),
        verticalArrangement = Arrangement.spacedBy(DndDimens.md),
    ) {
        DndSectionHeader("HERO NAME")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = state.name,
                onValueChange = viewModel::onNameChanged,
                placeholder = { Text("e.g. Kaelen, Lyra, Bram...") },
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
            OutlinedButton(
                onClick = viewModel::onSuggestFantasyName,
                modifier = Modifier.defaultMinSize(minHeight = 52.dp),
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Suggest")
            }
        }

        DndSectionHeader("AVATAR GENDER")
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            val options = listOf("male" to "Male", "female" to "Female")
            options.forEachIndexed { idx, (key, label) ->
                SegmentedButton(
                    selected = state.appearance.gender == key,
                    onClick = { viewModel.onGenderSelected(key) },
                    shape = SegmentedButtonDefaults.itemShape(index = idx, count = options.size),
                ) {
                    Text(label)
                }
            }
        }

        DndSectionHeader("CHOOSE SPECIES")
        val speciesList = state.srdSpecies
        if (speciesList.isEmpty()) {
            Text("Loading species catalog...", style = MaterialTheme.typography.bodySmall)
        } else {
            speciesList.chunked(3).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
                ) {
                    rowItems.forEach { sp ->
                        val selected = state.species.equals(sp.name, ignoreCase = true)
                        Surface(
                            onClick = { viewModel.onSpeciesSelected(sp) },
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                            shape = MaterialTheme.shapes.medium,
                            border = BorderStroke(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                            ),
                            modifier = Modifier.weight(1f),
                        ) {
                            Column(
                                modifier = Modifier.padding(DndDimens.xs),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Image(
                                    painter = painterResource(id = SrdArtMapper.speciesCardDrawable(sp.index)),
                                    contentDescription = sp.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(64.dp)
                                        .clip(MaterialTheme.shapes.small),
                                )
                                Text(
                                    text = sp.name,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                    repeat(3 - rowItems.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        if (state.availableSubspecies.isNotEmpty()) {
            DndSectionHeader("LINEAGE (${state.species.uppercase()})")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(DndDimens.xs),
                verticalArrangement = Arrangement.spacedBy(DndDimens.xs),
            ) {
                state.availableSubspecies.forEach { sub ->
                    FilterChip(
                        selected = state.subspecies.equals(sub.name, ignoreCase = true),
                        onClick = { viewModel.onSubspeciesSelected(sub.name) },
                        label = { Text(sub.name) },
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HeroLookTab(
    state: CharacterWizardUiState,
    viewModel: CharacterWizardViewModel,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(DndDimens.md),
        verticalArrangement = Arrangement.spacedBy(DndDimens.md),
    ) {
        DndSectionHeader("HAIR STYLE")
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(DndDimens.xs),
            verticalArrangement = Arrangement.spacedBy(DndDimens.xs),
        ) {
            HAIR_STYLES.forEach { opt ->
                FilterChip(
                    selected = state.appearance.hairStyle == opt.id,
                    onClick = { viewModel.onHairStyleSelected(opt.id) },
                    label = { Text(opt.label) },
                )
            }
        }

        DndSectionHeader("HAIR COLOR")
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
            verticalArrangement = Arrangement.spacedBy(DndDimens.sm),
        ) {
            HAIR_COLORS.forEach { swatch ->
                val selected = state.appearance.hairColor.equals(swatch.hex, ignoreCase = true)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.clickable { viewModel.onHairColorSelected(swatch.hex) },
                ) {
                    Surface(
                        shape = CircleShape,
                        color = swatch.color,
                        border = BorderStroke(
                            width = if (selected) 3.dp else 1.5.dp,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                        ),
                        modifier = Modifier.size(42.dp),
                    ) {
                        if (selected) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = swatch.label,
                                    tint = if (swatch.hex == "#D9DCE3" || swatch.hex == "#E2B75B") Color.Black else Color.White,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                    Text(swatch.label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        DndSectionHeader("OUTFIT STYLE")
        Text(
            text = "Automatically matches your chosen Class, or pick any style to preview on your hero.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(DndDimens.xs),
            verticalArrangement = Arrangement.spacedBy(DndDimens.xs),
        ) {
            OUTFIT_STYLES.forEach { (id, label) ->
                FilterChip(
                    selected = state.appearance.outfitStyle.equals(id, ignoreCase = true),
                    onClick = { viewModel.onOutfitStyleSelected(id) },
                    label = { Text(label) },
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HeroClassOriginTab(
    state: CharacterWizardUiState,
    viewModel: CharacterWizardViewModel,
) {
    var showRuleDetails by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(DndDimens.md),
        verticalArrangement = Arrangement.spacedBy(DndDimens.md),
    ) {
        DndSectionHeader("CHOOSE CLASS")
        Text(
            text = "Selecting a Class updates your default outfit, starting weapon, and recommended ability scores.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        state.srdClasses.chunked(3).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
            ) {
                rowItems.forEach { cls ->
                    val selected = state.className.equals(cls.name, ignoreCase = true)
                    Surface(
                        onClick = { viewModel.onClassSelected(cls) },
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                        ),
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(
                            modifier = Modifier.padding(DndDimens.xs),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Image(
                                painter = painterResource(id = SrdArtMapper.classCardDrawable(cls.index)),
                                contentDescription = cls.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(58.dp)
                                    .clip(MaterialTheme.shapes.small),
                            )
                            Text(
                                text = cls.name,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "HP d${cls.hitDie}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                repeat(3 - rowItems.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        DndSectionHeader("ORIGIN BACKGROUND")
        Text(
            text = "Choose your hero's past life — grants starting skills, ability bonuses, and a Level 1 Origin Feat.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        state.srdBackgrounds.forEach { bg ->
            val selected = state.background.equals(bg.name, ignoreCase = true)
            val (friendlyTitle, friendlyDesc, friendlyPerk) = beginnerBackgroundCopy(bg.name)
            Surface(
                onClick = { viewModel.onBackgroundSelected(bg) },
                color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f) else MaterialTheme.colorScheme.surfaceContainer,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(
                    width = if (selected) 2.dp else 1.dp,
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(DndDimens.md),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = friendlyTitle,
                            style = DndTextStyles.titleBar,
                            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = CircleShape,
                        ) {
                            Text(
                                text = friendlyPerk,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                    }
                    Text(
                        text = friendlyDesc,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Collapsible D&D 2024 Veteran Details (kept out of beginners' way!)
        Surface(
            onClick = { showRuleDetails = !showRuleDetails },
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = DndDimens.md, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "D&D 2024 Rule Details (Optional for Veterans)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Icon(
                    imageVector = if (showRuleDetails) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = null,
                )
            }
        }

        if (showRuleDetails) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(DndDimens.md), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Origin Feat: ${state.selectedOriginFeatName.ifBlank { "—" }}", style = MaterialTheme.typography.labelLarge)
                    Text("Background Skills: ${state.backgroundSkills.joinToString(", ").ifBlank { "—" }}", style = MaterialTheme.typography.bodySmall)
                    val (pickCount, pool) = state.classSkillChoiceCountAndPool
                    if (pool.isNotEmpty()) {
                        Text(
                            text = "Choose $pickCount Class Skills (${state.selectedClassSkills.size}/$pickCount):",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            pool.forEach { sk ->
                                val lockedByBg = sk in state.backgroundSkills
                                val isPicked = sk in state.selectedClassSkills || lockedByBg
                                FilterChip(
                                    selected = isPicked,
                                    enabled = !lockedByBg,
                                    onClick = { viewModel.toggleClassSkill(sk) },
                                    label = { Text(if (lockedByBg) "$sk (Origin)" else sk) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun beginnerBackgroundCopy(bgName: String): Triple<String, String, String> = when (bgName.lowercase().trim()) {
    "soldier" -> Triple(
        "Soldier",
        "Battle-hardened veteran built for frontline combat and endurance.",
        "Savage Attacker",
    )
    "criminal" -> Triple(
        "Criminal",
        "Agile street scout with sharp reflexes and faster combat initiative.",
        "Alert (+PB Init)",
    )
    "sage" -> Triple(
        "Sage",
        "Arcane researcher of ancient lore who unlocks bonus Wizard magic.",
        "Magic Initiate (Wizard)",
    )
    "acolyte" -> Triple(
        "Acolyte",
        "Devoted temple servant who unlocks bonus Cleric healing and divine magic.",
        "Magic Initiate (Cleric)",
    )
    else -> Triple(bgName, "Grants starting proficiencies and a Level 1 Origin Feat.", "Origin Level 1")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HeroWeaponGearTab(
    state: CharacterWizardUiState,
    viewModel: CharacterWizardViewModel,
) {
    var selectedArmoryCat by rememberSaveable { mutableStateOf("ALL") }
    val searchResults = remember(state.equipmentSearch, selectedArmoryCat, state.srdEquipment) {
        if (state.equipmentSearch.isBlank() && selectedArmoryCat == "ALL") {
            emptyList()
        } else {
            state.srdEquipment.filter { item ->
                val catMatches = selectedArmoryCat == "ALL" ||
                    Dnd2024RulesEngine.categorizeEquipment(item.name, "", item).name == selectedArmoryCat
                val textMatches = state.equipmentSearch.isBlank() ||
                    item.name.contains(state.equipmentSearch, ignoreCase = true)
                catMatches && textMatches
            }.take(10)
        }
    }

    val eligibleStartingSpells = remember(state.srdSpells, state.className, state.selectedOriginFeatName) {
        val originCaster = when {
            state.selectedOriginFeatName.contains("Cleric", ignoreCase = true) -> "Cleric"
            state.selectedOriginFeatName.contains("Druid", ignoreCase = true) -> "Druid"
            state.selectedOriginFeatName.contains("Wizard", ignoreCase = true) -> "Wizard"
            else -> null
        }
        val targetClasses = setOfNotNull(state.className.takeIf { it.isNotBlank() }, originCaster)
        state.srdSpells.filter { sp ->
            sp.level <= 1 && sp.classes.any { c -> targetClasses.any { t -> c.name.equals(t, ignoreCase = true) } }
        }.sortedWith(compareBy({ it.level }, { it.name })).take(20)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(DndDimens.md),
        verticalArrangement = Arrangement.spacedBy(DndDimens.md),
    ) {
        DndSectionHeader("MAIN WEAPON IN HAND (LIVE ON AVATAR)")
        WEAPON_OPTIONS.chunked(2).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
            ) {
                rowItems.forEach { w ->
                    val selected = state.appearance.weaponId.equals(w.id, ignoreCase = true)
                    Surface(
                        onClick = { viewModel.onWeaponSelected(w.id, w.itemName, w.subtitle) },
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                        ),
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(modifier = Modifier.padding(DndDimens.sm), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = w.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = w.subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
                if (rowItems.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
        }

        // Armor Class Summary + Starting Equipment List
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            shape = MaterialTheme.shapes.medium,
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
                    Text("Armor Class: ${state.computedAc}", style = DndTextStyles.statCompact, color = MaterialTheme.colorScheme.primary)
                    Text(state.computedAcResult.formula, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                TextButton(onClick = viewModel::resetStartingEquipmentKit) {
                    Text("Reset Kit")
                }
            }
        }

        DndSectionHeader("ADD ARMOR & GEAR (SRD ARMORY)")
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(DndDimens.xs),
            verticalArrangement = Arrangement.spacedBy(DndDimens.xs),
        ) {
            FilterChip(
                selected = selectedArmoryCat == "ALL",
                onClick = { selectedArmoryCat = "ALL" },
                label = { Text("All") },
            )
            RpgItemCategory.entries.forEach { cat ->
                FilterChip(
                    selected = selectedArmoryCat == cat.name,
                    onClick = { selectedArmoryCat = cat.name },
                    label = { Text(cat.shortLabel) },
                )
            }
        }
        OutlinedTextField(
            value = state.equipmentSearch,
            onValueChange = viewModel::onEquipmentSearchChanged,
            placeholder = { Text("Search Chain Mail, Shield, Potion...") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        searchResults.forEach { item ->
            Surface(
                onClick = { viewModel.addSrdEquipmentItem(item) },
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
                    Text(item.name, style = MaterialTheme.typography.bodyMedium)
                    Icon(Icons.Rounded.Add, contentDescription = "Add", tint = MaterialTheme.colorScheme.primary)
                }
            }
        }

        if (state.equipment.isNotEmpty()) {
            DndSectionHeader("HERO INVENTORY (${state.equipment.size} ITEMS)")
            state.equipment.forEachIndexed { idx, entry ->
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = MaterialTheme.shapes.small,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = DndDimens.md, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${entry.name} ×${entry.quantity}", style = MaterialTheme.typography.bodyMedium)
                            if (entry.notes.isNotBlank()) {
                                Text(entry.notes, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        IconButton(onClick = { viewModel.removeEquipmentItem(idx) }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Remove", modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        if (eligibleStartingSpells.isNotEmpty()) {
            DndSectionHeader("STARTING SPELLS (${state.selectedStartingSpells.size} SELECTED)")
            Text(
                text = "Pick your starting Cantrips & Level 1 Spells. Additional spells are granted by your DM in-campaign.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(DndDimens.xs),
                verticalArrangement = Arrangement.spacedBy(DndDimens.xs),
            ) {
                eligibleStartingSpells.forEach { sp ->
                    val picked = sp.name in state.selectedStartingSpells
                    FilterChip(
                        selected = picked,
                        onClick = { viewModel.toggleStartingSpell(sp.name) },
                        label = {
                            Text(if (sp.level == 0) "${sp.name} (Cantrip)" else "${sp.name} (Lv 1)")
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroStatsBioTab(
    state: CharacterWizardUiState,
    viewModel: CharacterWizardViewModel,
) {
    var manualMode by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(DndDimens.md),
        verticalArrangement = Arrangement.spacedBy(DndDimens.md),
    ) {
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            SegmentedButton(
                selected = !manualMode,
                onClick = { manualMode = false },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
            ) {
                Text("Auto-Build")
            }
            SegmentedButton(
                selected = manualMode,
                onClick = { manualMode = true },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
            ) {
                Text("Custom Stats")
            }
        }

        if (!manualMode) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(DndDimens.md), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Recommended Build for ${state.className.ifBlank { "Hero" }}", style = DndTextStyles.titleBar)
                    Text(
                        text = "Ability scores are automatically allocated using D&D 2024 rules so your hero is ready to play.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedButton(onClick = viewModel::applyStandardArray) {
                        Text("Apply ${state.className} Standard Array")
                    }
                }
            }
        }

        // Level Stepper
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainer,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = DndDimens.md, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text("Starting Level", style = MaterialTheme.typography.labelLarge)
                    Text(
                        text = "Proficiency ${formatSignedModifier(proficiencyBonusForLevel(state.baseLevel))} · Hit Die d${state.selectedClassHitDie}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconButton(onClick = { viewModel.onLevelChanged(-1) }, enabled = state.baseLevel > 1) {
                        Icon(Icons.Rounded.Remove, contentDescription = "Decrease Level")
                    }
                    Text("Lv ${state.baseLevel}", style = DndTextStyles.statValue, color = MaterialTheme.colorScheme.primary)
                    IconButton(onClick = { viewModel.onLevelChanged(1) }, enabled = state.baseLevel < 20) {
                        Icon(Icons.Rounded.Add, contentDescription = "Increase Level")
                    }
                }
            }
        }

        DndSectionHeader("ABILITY SCORES")
        val abilities = listOf(
            Triple("STR", "Strength", state.finalStrength),
            Triple("DEX", "Dexterity", state.finalDexterity),
            Triple("CON", "Constitution", state.finalConstitution),
            Triple("INT", "Intelligence", state.finalIntelligence),
            Triple("WIS", "Wisdom", state.finalWisdom),
            Triple("CHA", "Charisma", state.finalCharisma),
        )
        abilities.chunked(3).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
            ) {
                rowItems.forEach { (abbr, _, totalScore) ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(
                            modifier = Modifier.padding(DndDimens.sm),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(abbr, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            Text(formatSignedModifier(abilityModifier(totalScore)), style = DndTextStyles.statValue)
                            Text("$totalScore", style = DndTextStyles.statCompact, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (manualMode) {
                                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                    IconButton(
                                        onClick = { viewModel.adjustAbility(abbr, -1) },
                                        modifier = Modifier.size(32.dp),
                                    ) {
                                        Icon(Icons.Rounded.Remove, contentDescription = "Decrease $abbr", modifier = Modifier.size(16.dp))
                                    }
                                    IconButton(
                                        onClick = { viewModel.adjustAbility(abbr, 1) },
                                        modifier = Modifier.size(32.dp),
                                    ) {
                                        Icon(Icons.Rounded.Add, contentDescription = "Increase $abbr", modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        DndSectionHeader("HERO BACKSTORY (OPTIONAL)")
        OutlinedTextField(
            value = state.backstory,
            onValueChange = viewModel::onBackstoryChanged,
            placeholder = { Text("Write a short personality note or quest goal...") },
            minLines = 3,
            maxLines = 5,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
