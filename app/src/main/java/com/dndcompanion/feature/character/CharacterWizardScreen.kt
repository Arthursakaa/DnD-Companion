package com.dndcompanion.feature.character

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items as lazyItems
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
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.material3.VerticalDivider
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
import androidx.compose.ui.text.style.TextAlign
import com.dndcompanion.core.audio.DndSfx
import com.dndcompanion.core.audio.LocalDndSoundManager
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dndcompanion.R
import com.dndcompanion.core.data.rules.Dnd2024RulesEngine
import com.dndcompanion.core.data.rules.RpgItemCategory
import com.dndcompanion.core.data.rules.SrdArtMapper
import com.dndcompanion.core.designsystem.BannerSeverity
import com.dndcompanion.core.designsystem.BevelPrimaryButton
import com.dndcompanion.core.designsystem.DndCompactRpgTopBar
import com.dndcompanion.core.designsystem.DndDimens
import com.dndcompanion.core.designsystem.DndGameFrameCard
import com.dndcompanion.core.designsystem.DndRpgBackMedallion
import com.dndcompanion.core.designsystem.DndRpgSectionHeader
import com.dndcompanion.core.designsystem.DndRpgTabSpec
import com.dndcompanion.core.designsystem.DndRpgTabStrip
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
    StudioTabSpec("Class", R.drawable.ic_gi_crown),
    StudioTabSpec("Look", R.drawable.ic_gi_hood),
    StudioTabSpec("Weapon", R.drawable.ic_gi_crossed_swords),
    StudioTabSpec("Stats", R.drawable.ic_gi_scroll_unfurled),
)

private val HAIR_STYLES_MALE_ORDER = listOf(
    HairStyleOption("spiky", "Spiky"),
    HairStyleOption("swept", "Side Swept"),
    HairStyleOption("warrior", "Wolf Cut"),
    HairStyleOption("mohawk", "Battle Crest"),
    HairStyleOption("braid", "Warrior Braid"),
    HairStyleOption("hood", "Draped Hood"),
    HairStyleOption("long", "Long Flowing"),
    HairStyleOption("ponytail", "Ponytail"),
    HairStyleOption("bob", "Short Bob"),
    HairStyleOption("waves", "Noble Waves"),
    HairStyleOption("twintails", "Twin-Tails"),
    HairStyleOption("bald", "Shaved"),
)

private val HAIR_STYLES_FEMALE_ORDER = listOf(
    HairStyleOption("long", "Long Flowing"),
    HairStyleOption("waves", "Noble Waves"),
    HairStyleOption("ponytail", "High Ponytail"),
    HairStyleOption("twintails", "Twin-Tails"),
    HairStyleOption("bob", "Layered Bob"),
    HairStyleOption("braid", "Warrior Braid"),
    HairStyleOption("hood", "Draped Hood"),
    HairStyleOption("swept", "Side Swept"),
    HairStyleOption("spiky", "Spiky"),
    HairStyleOption("warrior", "Wolf Cut"),
    HairStyleOption("mohawk", "Battle Crest"),
    HairStyleOption("bald", "Shaved"),
)

private val COSMETIC_ACCESSORIES = listOf(
    "none" to "None",
    "circlet" to "Arcane Circlet",
    "scarf" to "Hero Scarf",
    "pauldrons" to "Knight Pauldrons",
    "scar" to "Battle Scar",
    "eyepatch" to "Eyepatch",
    "glasses" to "Scholar Glasses",
    "halo" to "Radiant Halo",
)

private val EYE_COLORS = listOf(
    HairColorOption("#2B7A5B", "Emerald", Color(0xFF2B7A5B)),
    HairColorOption("#E8A832", "Amber", Color(0xFFE8A832)),
    HairColorOption("#3578C4", "Sapphire", Color(0xFF3578C4)),
    HairColorOption("#C93B3B", "Crimson", Color(0xFFC93B3B)),
    HairColorOption("#8D52C7", "Amethyst", Color(0xFF8D52C7)),
    HairColorOption("#9BD3E6", "Frost", Color(0xFF9BD3E6)),
    HairColorOption("#23252C", "Onyx", Color(0xFF23252C)),
)

private val SKIN_TONES = listOf(
    HairColorOption("default", "Species", Color(0xFFD8B094)),
    HairColorOption("porcelain", "Fair", Color(0xFFF6DFCE)),
    HairColorOption("warm", "Warm", Color(0xFFE5B790)),
    HairColorOption("olive", "Olive", Color(0xFFCCA47C)),
    HairColorOption("bronze", "Bronze", Color(0xFFA8744F)),
    HairColorOption("ebony", "Deep", Color(0xFF674736)),
    HairColorOption("ashen", "Stone", Color(0xFF9EA8B4)),
    HairColorOption("crimson", "Crimson", Color(0xFFB84C48)),
    HairColorOption("jade", "Jade", Color(0xFF7A9A70)),
    HairColorOption("obsidian", "Drow", Color(0xFF5C546E)),
)

private val EXPRESSIONS = listOf(
    "determined" to "Determined",
    "confident" to "Confident",
    "cheerful" to "Cheerful",
    "stoic" to "Stoic",
    "fierce" to "Fierce",
)

private val CLOAK_COLORS = listOf(
    HairColorOption("none", "None", Color(0xFF8A837A)),
    HairColorOption("#7A202A", "Crimson", Color(0xFF7A202A)),
    HairColorOption("#224D3A", "Forest", Color(0xFF224D3A)),
    HairColorOption("#223D66", "Royal", Color(0xFF223D66)),
    HairColorOption("#232226", "Shadow", Color(0xFF232226)),
    HairColorOption("#9E7428", "Gilded", Color(0xFF9E7428)),
    HairColorOption("#4D2B63", "Arcane", Color(0xFF4D2B63)),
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

    // RPG Auto-Zoom: smoothly frames face on Look (tab 2), weapon in hand on Weapon (tab 3), and full hero elsewhere
    LaunchedEffect(selectedTab) {
        viewModel.setZoomMode(
            when (selectedTab) {
                2 -> "face"
                3 -> "weapon"
                else -> "full"
            },
        )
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
            HeroStudioGameHeader(
                isEditing = state.editingId > 0L,
                selectedTab = selectedTab,
                species = state.species.ifBlank { "Human" },
                subspecies = state.subspecies,
                className = state.className.ifBlank { "Fighter" },
                isSaving = state.isSaving,
                onBack = handleBack,
                onStepSelected = { selectedTab = it },
                onSaveDraft = { viewModel.saveCharacter(asDraft = true, onSaved = onCharacterSaved) },
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 4.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 860.dp)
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
                            Column(modifier = Modifier.weight(0.9f)) {
                                Text(
                                    text = state.name.ifBlank { "Name your hero" },
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (state.name.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = if (state.name.isBlank()) "Step 1 of 5 · Identity" else "Step 1 of 5 · Ready",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (state.name.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary,
                                )
                            }
                        }

                        if (selectedTab < STUDIO_TABS.lastIndex) {
                            BevelPrimaryButton(
                                text = "Next: ${STUDIO_TABS[selectedTab + 1].label} →",
                                onClick = { selectedTab += 1 },
                                modifier = Modifier.weight(1.1f),
                            )
                        } else {
                            val saveLabel = when {
                                state.isSaving -> "Saving..."
                                state.editingId > 0L -> "Save Changes ✓"
                                else -> "Create Hero ✓"
                            }
                            BevelPrimaryButton(
                                text = saveLabel,
                                onClick = {
                                    if (state.name.isBlank()) {
                                        selectedTab = 0
                                    }
                                    viewModel.saveCharacter(asDraft = false, onSaved = onCharacterSaved)
                                },
                                enabled = !state.isSaving,
                                modifier = Modifier.weight(1.1f),
                            )
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        TexturedBackground {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding)
                    .imePadding(),
            ) {
                val isTabletSplit = maxWidth >= 720.dp

                val tabStripAndDrawer: @Composable (Modifier) -> Unit = { paneModifier ->
                    val studioTabSpecs = remember {
                        STUDIO_TABS.map { DndRpgTabSpec(it.label, it.iconRes) }
                    }
                    Column(modifier = paneModifier) {
                        DndRpgTabStrip(
                            tabs = studioTabSpecs,
                            selectedIndex = selectedTab,
                            onSelect = { selectedTab = it },
                            modifier = Modifier.padding(horizontal = DndDimens.md, vertical = DndDimens.xs),
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                        ) {
                            when (selectedTab) {
                                0 -> HeroIdentityTab(state = state, viewModel = viewModel)
                                1 -> HeroClassOriginTab(state = state, viewModel = viewModel)
                                2 -> HeroLookTab(state = state, viewModel = viewModel)
                                3 -> HeroWeaponGearTab(state = state, viewModel = viewModel)
                                4 -> HeroStatsBioTab(
                                    state = state,
                                    viewModel = viewModel,
                                    onJumpToName = { selectedTab = 0 },
                                )
                            }
                        }
                    }
                }

                if (isTabletSplit) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        state.errorMessage?.let { err ->
                            StatusFeedbackBanner(
                                severity = BannerSeverity.ERROR,
                                message = err,
                                modifier = Modifier.padding(horizontal = DndDimens.md, vertical = DndDimens.xs),
                            )
                        }
                        Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                            // LEFT PANE: Full-height 2.5D Hero Stage (Tablet Studio)
                            HeroStudioStageHeader(
                                state = state,
                                onToggleGender = {
                                    val next = if (state.appearance.gender == "female") "male" else "female"
                                    viewModel.onGenderSelected(next)
                                },
                                onRandomize = viewModel::onRandomizeHero,
                                onToggleZoom = viewModel::onToggleZoomMode,
                                modifier = Modifier
                                    .weight(0.42f)
                                    .fillMaxHeight(),
                            )
                            VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            // RIGHT PANE: Tabs & Customization Controls
                            tabStripAndDrawer(
                                Modifier
                                    .weight(0.58f)
                                    .fillMaxHeight(),
                            )
                        }
                    }
                } else {
                    Column(modifier = Modifier.fillMaxSize()) {
                        state.errorMessage?.let { err ->
                            StatusFeedbackBanner(
                                severity = BannerSeverity.ERROR,
                                message = err,
                                modifier = Modifier.padding(horizontal = DndDimens.md, vertical = DndDimens.xs),
                            )
                        }

                        // 1. STICKY TOP 2.5D THREE.JS HERO STAGE (Mobile Live Preview)
                        HeroStudioStageHeader(
                            state = state,
                            onToggleGender = {
                                val next = if (state.appearance.gender == "female") "male" else "female"
                                viewModel.onGenderSelected(next)
                            },
                            onRandomize = viewModel::onRandomizeHero,
                            onToggleZoom = viewModel::onToggleZoomMode,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(250.dp),
                        )

                        // 2. CATEGORY TABS + CUSTOMIZATION DRAWER
                        tabStripAndDrawer(
                            Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                        )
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
    modifier: Modifier = Modifier,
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
        modifier = modifier.background(bgBrush),
    ) {
        Hero25DStageView(
            species = state.species.ifBlank { "Human" },
            subspecies = state.subspecies,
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
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(DndDimens.sm),
        ) {
            Text(
                text = "HP ${state.computedMaxHp} · AC ${state.computedAc} · Init ${formatSignedModifier(state.computedInitiative)}",
                style = DndTextStyles.statCompact,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
            )
        }

        // Seamless bottom stage vignette fade into the customization drawer
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(34.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Transparent,
                            MaterialTheme.colorScheme.background.copy(alpha = 0.85f),
                        ),
                    ),
                ),
        )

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
                highlighted = state.zoomMode == "face",
                onClick = onToggleZoom,
            )
        }

        // Bottom-Left Subtle 2.5D Interaction Hint + Lineage Badge
        Surface(
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
            shape = CircleShape,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(horizontal = DndDimens.sm, vertical = 6.dp),
        ) {
            val lineageShort = state.subspecies.substringAfter(": ", "").ifBlank { state.subspecies }
            val hint = buildString {
                append("Tap for VFX · Drag to tilt · ")
                append(if (state.appearance.gender == "female") "Female" else "Male")
                if (lineageShort.isNotBlank()) append(" · $lineageShort")
            }
            Text(
                text = hint,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
            )
        }
    }
}

@Composable
private fun HeroStudioGameHeader(
    isEditing: Boolean,
    selectedTab: Int,
    species: String,
    subspecies: String,
    className: String,
    isSaving: Boolean,
    onBack: () -> Unit,
    onStepSelected: (Int) -> Unit,
    onSaveDraft: () -> Unit,
) {
    val isDark = DndThemeTokens.isDark
    val bannerRes = if (isDark) R.drawable.ui_banner_home_tavern else R.drawable.ui_banner_home_tavern_vellum
    val primary = MaterialTheme.colorScheme.primary
    val surface = MaterialTheme.colorScheme.surface
    val lineageShort = subspecies.substringAfter(": ", "").ifBlank { subspecies }
    val heroSubtitle = buildString {
        append(species)
        if (lineageShort.isNotBlank()) append(" ($lineageShort)")
        append(" · ")
        append(className)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(surface),
    ) {
        // Atmospheric Tavern / Forge Backdrop
        Image(
            painter = painterResource(id = bannerRes),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alpha = if (isDark) 0.44f else 0.34f,
            modifier = Modifier.matchParentSize(),
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            surface.copy(alpha = if (isDark) 0.42f else 0.48f),
                            surface.copy(alpha = if (isDark) 0.78f else 0.76f),
                            surface.copy(alpha = 0.96f),
                        ),
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = DndDimens.md, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                DndRpgBackMedallion(
                    onClick = onBack,
                    contentDescription = "Back",
                )

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                    ) {
                        Canvas(modifier = Modifier.size(10.dp)) {
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            val r = size.minDimension / 2f
                            val star = Path().apply {
                                moveTo(cx, cy - r)
                                lineTo(cx + r * 0.34f, cy - r * 0.34f)
                                lineTo(cx + r, cy)
                                lineTo(cx + r * 0.34f, cy + r * 0.34f)
                                lineTo(cx, cy + r)
                                lineTo(cx - r * 0.34f, cy + r * 0.34f)
                                lineTo(cx - r, cy)
                                lineTo(cx - r * 0.34f, cy - r * 0.34f)
                                close()
                            }
                            drawPath(path = star, color = primary)
                        }
                        Text(
                            text = if (isEditing) "HERO SANCTUARY · EDIT" else "HERO SANCTUARY",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Text(
                        text = "Step ${selectedTab + 1}/5 · $heroSubtitle",
                        style = MaterialTheme.typography.labelSmall,
                        color = primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Surface(
                    onClick = onSaveDraft,
                    enabled = !isSaving,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.92f),
                    border = BorderStroke(1.2.dp, primary.copy(alpha = 0.78f)),
                ) {
                    Text(
                        text = "Save Draft",
                        style = MaterialTheme.typography.labelMedium,
                        color = primary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    )
                }
            }

            // Slim RPG Forge Progress Bar (5 glowing gilded step segments — no duplicate tab labels!)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                STUDIO_TABS.forEachIndexed { idx, _ ->
                    val active = idx == selectedTab
                    val done = idx < selectedTab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(if (active) 5.dp else 4.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    active -> primary
                                    done -> primary.copy(alpha = 0.55f)
                                    else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                                },
                            )
                            .clickable { onStepSelected(idx) },
                    )
                }
            }
        }

        // Bottom gilded hairline
        HorizontalDivider(
            color = primary.copy(alpha = 0.45f),
            thickness = 1.dp,
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}

@Composable
private fun StageQuickIconButton(
    icon: ImageVector,
    contentDescription: String,
    highlighted: Boolean = false,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (highlighted) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.94f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.88f)
        },
        border = BorderStroke(
            width = if (highlighted) 1.5.dp else 1.dp,
            color = if (highlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = Modifier.size(42.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (highlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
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
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            DndRpgSectionHeader("HERO NAME")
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
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f),
                )
                OutlinedButton(
                    onClick = viewModel::onSuggestFantasyName,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.defaultMinSize(minHeight = 52.dp),
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Suggest")
                }
            }
        }

        // 2. VIBRANT RPG GENDER SELECTOR (Blue Male ♂ & Pink Female ♀)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            val isMale = state.appearance.gender.equals("male", ignoreCase = true)
            val isDark = DndThemeTokens.isDark
            val maleAccent = if (isDark) Color(0xFF56A8FF) else Color(0xFF1D6FE2)
            val femaleAccent = if (isDark) Color(0xFFF472B6) else Color(0xFFD63888)
            DndRpgSectionHeader(
                title = "AVATAR GENDER",
                trailing = {
                    Surface(
                        shape = CircleShape,
                        color = (if (isMale) maleAccent else femaleAccent).copy(alpha = 0.16f),
                        border = BorderStroke(
                            1.dp,
                            (if (isMale) maleAccent else femaleAccent).copy(alpha = 0.50f),
                        ),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = if (isMale) Icons.Rounded.Male else Icons.Rounded.Female,
                                contentDescription = null,
                                tint = if (isMale) maleAccent else femaleAccent,
                                modifier = Modifier.size(13.dp),
                            )
                            Text(
                                text = if (isMale) "Male" else "Female",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isMale) maleAccent else femaleAccent,
                            )
                        }
                    }
                },
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
            ) {
                GenderSelectorCard(
                    label = "Male",
                    icon = Icons.Rounded.Male,
                    accentColor = maleAccent,
                    selected = isMale,
                    onClick = { viewModel.onGenderSelected("male") },
                    modifier = Modifier.weight(1f),
                )
                GenderSelectorCard(
                    label = "Female",
                    icon = Icons.Rounded.Female,
                    accentColor = femaleAccent,
                    selected = !isMale,
                    onClick = { viewModel.onGenderSelected("female") },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            val activeLineageShort = state.subspecies.substringAfter(": ", "").ifBlank { state.subspecies }
            DndRpgSectionHeader(
                title = "CHOOSE SPECIES",
                trailing = {
                    if (state.species.isNotBlank()) {
                        Text(
                            text = if (activeLineageShort.isNotBlank()) {
                                "${state.species} · $activeLineageShort"
                            } else {
                                state.species
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
            )
            val speciesList = state.srdSpecies
            if (speciesList.isEmpty()) {
                Text("Loading species catalog...", style = MaterialTheme.typography.bodySmall)
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(DndDimens.sm)) {
                    speciesList.chunked(3).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
                        ) {
                            rowItems.forEach { sp ->
                                val selected = state.species.equals(sp.name, ignoreCase = true)
                                val lineageCount = sp.subspecies.size
                                Surface(
                                    onClick = { viewModel.onSpeciesSelected(sp) },
                                    color = MaterialTheme.colorScheme.surfaceContainer,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(
                                        width = if (selected) 2.2.dp else 1.dp,
                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                    ),
                                    shadowElevation = if (selected) 4.dp else 1.dp,
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(0.80f),
                                ) {
                                    Box(modifier = Modifier.fillMaxSize()) {
                                        Image(
                                            painter = painterResource(id = SrdArtMapper.speciesCardDrawable(sp.index)),
                                            contentDescription = sp.name,
                                            contentScale = ContentScale.Crop,
                                            alignment = Alignment.TopCenter,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(
                                                    Brush.verticalGradient(
                                                        0.0f to Color.Transparent,
                                                        0.58f to Color.Transparent,
                                                        1.0f to Color(0xFF0E0D0C).copy(alpha = 0.90f),
                                                    ),
                                                ),
                                        )
                                        if (lineageCount > 0) {
                                            Surface(
                                                color = Color(0xFF10241E).copy(alpha = 0.88f),
                                                shape = CircleShape,
                                                border = BorderStroke(
                                                    0.8.dp,
                                                    Color(0xFF56D4A8).copy(alpha = 0.72f),
                                                ),
                                                modifier = Modifier
                                                    .align(Alignment.TopStart)
                                                    .padding(6.dp),
                                            ) {
                                                Text(
                                                    text = "$lineageCount Lineages",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontSize = 8.5.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                    ),
                                                    color = Color(0xFF8EF5CF),
                                                    maxLines = 1,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                )
                                            }
                                        }
                                        if (selected) {
                                            Surface(
                                                color = MaterialTheme.colorScheme.primary,
                                                shape = CircleShape,
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .padding(6.dp)
                                                    .size(20.dp),
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Check,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.onPrimary,
                                                        modifier = Modifier.size(13.dp),
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = sp.name,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                                            ),
                                            color = if (selected) Color(0xFFF6D98B) else Color(0xFFF5EFE6),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier
                                                .align(Alignment.BottomCenter)
                                                .padding(horizontal = 6.dp, vertical = 7.dp),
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

                // Interactive RPG Species Codex Card (Embedded Lineage Picker + Lore & Style / Traits tabs)
                state.selectedSpeciesObj?.let { activeSp ->
                    SpeciesCodexCard(
                        species = activeSp,
                        speedFt = state.selectedSpeciesSpeed,
                        availableSubspecies = state.availableSubspecies,
                        selectedSubspecies = state.subspecies,
                        traitDetails = state.selectedSpeciesTraitDetails,
                        onSelectSubspecies = viewModel::onSubspeciesSelected,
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
    var lookSection by rememberSaveable { mutableIntStateOf(0) }
    val lookSections = listOf("Face & Skin", "Hair", "Style & Gear")
    val isDark = DndThemeTokens.isDark
    val panelBorder = Brush.verticalGradient(
        if (isDark) {
            listOf(
                MaterialTheme.colorScheme.primary.copy(alpha = 0.42f),
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f),
            )
        } else {
            listOf(
                Color(0xFFD6B36A).copy(alpha = 0.72f),
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.85f),
            )
        },
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(DndDimens.md),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Compact 3-pill sub-filter so 3D Stage stays visible without endless vertical scrolling
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            lookSections.forEachIndexed { idx, label ->
                SegmentedButton(
                    selected = lookSection == idx,
                    onClick = { lookSection = idx },
                    shape = SegmentedButtonDefaults.itemShape(index = idx, count = lookSections.size),
                ) {
                    Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }

        when (lookSection) {
            0 -> {
                // FACE & SKIN
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, panelBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        DndRpgSectionHeader("EXPRESSION & EYES")
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(DndDimens.xs),
                            verticalArrangement = Arrangement.spacedBy(DndDimens.xs),
                        ) {
                            EXPRESSIONS.forEach { (id, label) ->
                                FilterChip(
                                    selected = state.appearance.expression.equals(id, ignoreCase = true),
                                    onClick = { viewModel.onExpressionSelected(id) },
                                    label = { Text(label) },
                                )
                            }
                        }
                        Text("Eye Color", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        StudioColorSwatchRow(
                            swatches = EYE_COLORS,
                            selectedHex = state.appearance.eyeColor,
                            onSelect = viewModel::onEyeColorSelected,
                        )
                        Text("Complexion / Skin Tone", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        StudioColorSwatchRow(
                            swatches = SKIN_TONES,
                            selectedHex = state.appearance.skinTone,
                            onSelect = viewModel::onSkinToneSelected,
                        )
                    }
                }
            }

            1 -> {
                // HAIR STYLE & COLOR
                val curatedHairStyles = if (state.appearance.gender.equals("female", ignoreCase = true)) {
                    HAIR_STYLES_FEMALE_ORDER
                } else {
                    HAIR_STYLES_MALE_ORDER
                }
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, panelBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        DndRpgSectionHeader("HAIR STYLE & COLOR")
                        Text(
                            text = if (state.appearance.gender.equals("female", ignoreCase = true)) {
                                "Curated for Female heroes first — all styles can be mixed freely"
                            } else {
                                "Curated for Male heroes first — all styles can be mixed freely"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(DndDimens.xs),
                            verticalArrangement = Arrangement.spacedBy(DndDimens.xs),
                        ) {
                            curatedHairStyles.forEach { opt ->
                                FilterChip(
                                    selected = state.appearance.hairStyle == opt.id,
                                    onClick = { viewModel.onHairStyleSelected(opt.id) },
                                    label = { Text(opt.label) },
                                )
                            }
                        }
                        Text("Hair Color", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        StudioColorSwatchRow(
                            swatches = HAIR_COLORS,
                            selectedHex = state.appearance.hairColor,
                            onSelect = viewModel::onHairColorSelected,
                        )
                    }
                }
            }

            else -> {
                // STYLE & GEAR (Accessories + Cloak + Outfit)
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, panelBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        DndRpgSectionHeader("COSMETIC ACCESSORIES")
                        Text(
                            text = "Cosmetic flair displayed on your hero — does not alter combat stats.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(DndDimens.xs),
                            verticalArrangement = Arrangement.spacedBy(DndDimens.xs),
                        ) {
                            COSMETIC_ACCESSORIES.forEach { (id, label) ->
                                FilterChip(
                                    selected = state.appearance.cosmeticAccessory.equals(id, ignoreCase = true),
                                    onClick = { viewModel.onCosmeticAccessorySelected(id) },
                                    label = { Text(label) },
                                )
                            }
                        }
                    }
                }

                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, panelBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        DndRpgSectionHeader("CLOAK & CLASS OUTFIT")
                        Text("Back Cloak / Cape", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        StudioColorSwatchRow(
                            swatches = CLOAK_COLORS,
                            selectedHex = state.appearance.cloakColor,
                            onSelect = viewModel::onCloakColorSelected,
                        )
                        Text(
                            text = "Outfit Style (auto-matches Class, or preview any style)",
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
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StudioColorSwatchRow(
    swatches: List<HairColorOption>,
    selectedHex: String,
    onSelect: (String) -> Unit,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        swatches.forEach { swatch ->
            val selected = selectedHex.equals(swatch.hex, ignoreCase = true)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier.clickable { onSelect(swatch.hex) },
            ) {
                Surface(
                    shape = CircleShape,
                    color = swatch.color,
                    border = BorderStroke(
                        width = if (selected) 2.5.dp else 1.2.dp,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                    ),
                    modifier = Modifier.size(36.dp),
                ) {
                    if (selected) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = swatch.label,
                                tint = if (swatch.hex in listOf("#D9DCE3", "#E2B75B", "#F5DAC5", "#9BD3E6", "default")) Color.Black else Color.White,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
                Text(swatch.label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            DndRpgSectionHeader(
                title = "CHOOSE CLASS",
                trailing = {
                    if (state.className.isNotBlank()) {
                        Text(
                            text = "${state.className} · d${state.selectedClassHitDie}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                },
            )
            Text(
                text = "Selecting a Class updates your default outfit, starting weapon, 3D aura lighting, and recommended stats.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Column(verticalArrangement = Arrangement.spacedBy(DndDimens.sm)) {
                state.srdClasses.chunked(3).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
                    ) {
                        rowItems.forEach { cls ->
                            val selected = state.className.equals(cls.name, ignoreCase = true)
                            Surface(
                                onClick = { viewModel.onClassSelected(cls) },
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(
                                    width = if (selected) 2.2.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                ),
                                shadowElevation = if (selected) 4.dp else 1.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(0.80f),
                            ) {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    Image(
                                        painter = painterResource(id = SrdArtMapper.classCardDrawable(cls.index)),
                                        contentDescription = cls.name,
                                        contentScale = ContentScale.Crop,
                                        alignment = Alignment.TopCenter,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.verticalGradient(
                                                    0.0f to Color.Transparent,
                                                    0.54f to Color.Transparent,
                                                    1.0f to Color(0xFF0E0D0C).copy(alpha = 0.92f),
                                                ),
                                            ),
                                    )
                                    Surface(
                                        color = Color(0xFF14110F).copy(alpha = 0.78f),
                                        shape = CircleShape,
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(6.dp),
                                    ) {
                                        Text(
                                            text = "d${cls.hitDie}",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 9.5.sp,
                                                fontWeight = FontWeight.Bold,
                                            ),
                                            color = Color(0xFFF6D98B),
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        )
                                    }
                                    if (selected) {
                                        Surface(
                                            color = MaterialTheme.colorScheme.primary,
                                            shape = CircleShape,
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(6.dp)
                                                .size(20.dp),
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.onPrimary,
                                                    modifier = Modifier.size(13.dp),
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = cls.name,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                                        ),
                                        color = if (selected) Color(0xFFF6D98B) else Color(0xFFF5EFE6),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .padding(horizontal = 6.dp, vertical = 7.dp),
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

            // Selected Class Concise Role & Playstyle Spotlight
            state.selectedClassObj?.let { activeCls ->
                val (roleTag, classSummary) = classConciseOverview(activeCls.name)
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = activeCls.name,
                                    style = DndTextStyles.titleBar,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = roleTag,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                shape = CircleShape,
                            ) {
                                Text(
                                    text = "Hit Die d${activeCls.hitDie}" +
                                        if (state.classSavingThrows.isNotEmpty()) " · Saves: ${state.classSavingThrows.joinToString("/")}" else "",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                )
                            }
                        }
                        Text(
                            text = classSummary,
                            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            DndRpgSectionHeader("ORIGIN BACKGROUND")
            Text(
                text = "Choose your hero's past life — grants starting skills, ability bonuses, and a Level 1 Origin Feat.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                state.srdBackgrounds.forEach { bg ->
                    val selected = state.background.equals(bg.name, ignoreCase = true)
                    val (friendlyTitle, friendlyDesc, friendlyPerk) = beginnerBackgroundCopy(bg.name)
                    Surface(
                        onClick = { viewModel.onBackgroundSelected(bg) },
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f) else MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(14.dp),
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
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            DndRpgSectionHeader(
                title = "WEAPON IN HAND",
                trailing = {
                    Text(
                        text = "Live 3D Preview",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                },
            )
            Column(verticalArrangement = Arrangement.spacedBy(DndDimens.sm)) {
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
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                ),
                                modifier = Modifier.weight(1f),
                            ) {
                                Column(modifier = Modifier.padding(DndDimens.sm), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = w.label,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                                        ),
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
            }
        }

        // Armor Class Summary + Starting Equipment List
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            shape = RoundedCornerShape(14.dp),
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
                    Text("Armor Class: ${state.computedAc}", style = DndTextStyles.statCompact, color = MaterialTheme.colorScheme.primary)
                    Text(state.computedAcResult.formula, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                TextButton(onClick = viewModel::resetStartingEquipmentKit) {
                    Text("Reset Kit")
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            DndRpgSectionHeader("ADD ARMOR & GEAR")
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
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            searchResults.forEach { item ->
                Surface(
                    onClick = { viewModel.addSrdEquipmentItem(item) },
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(12.dp),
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
        }

        if (state.equipment.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                DndRpgSectionHeader(
                    title = "HERO INVENTORY",
                    trailing = {
                        Text(
                            text = "${state.equipment.size} items",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    },
                )
                state.equipment.forEachIndexed { idx, entry ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(12.dp),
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
        }

        if (eligibleStartingSpells.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                DndRpgSectionHeader(
                    title = "STARTING SPELLS",
                    trailing = {
                        Text(
                            text = "${state.selectedStartingSpells.size} picked",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    },
                )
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
}

@Composable
private fun HeroStatsBioTab(
    state: CharacterWizardUiState,
    viewModel: CharacterWizardViewModel,
    onJumpToName: () -> Unit,
) {
    var manualMode by rememberSaveable { mutableStateOf(false) }
    val lineageShort = state.subspecies.substringAfter(": ", "").ifBlank { state.subspecies }
    val activeWeaponLabel = WEAPON_OPTIONS.firstOrNull {
        it.id.equals(state.appearance.weaponId, ignoreCase = true)
    }?.label ?: "Standard"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(DndDimens.md),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        // 1. HERO SANCTUARY REVIEW SUMMARY CARD (Before Save Hero)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            DndRpgSectionHeader(
                title = "HERO SUMMARY",
                trailing = {
                    Text(
                        text = if (state.canComplete) "Ready ✓" else "Name Required",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (state.canComplete) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                    )
                },
            )
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                    1.2.dp,
                    if (state.canComplete) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f) else MaterialTheme.colorScheme.error.copy(alpha = 0.6f),
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = state.name.ifBlank { "Unnamed Hero" },
                                style = DndTextStyles.displayHero,
                                color = if (state.name.isBlank()) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = buildString {
                                    append(state.species.ifBlank { "Human" })
                                    if (lineageShort.isNotBlank()) append(" ($lineageShort)")
                                    append(" · ")
                                    append(state.className.ifBlank { "Fighter" })
                                    if (state.background.isNotBlank()) append(" · ${state.background}")
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (state.name.isBlank()) {
                            Surface(
                                onClick = onJumpToName,
                                color = MaterialTheme.colorScheme.errorContainer,
                                shape = RoundedCornerShape(10.dp),
                            ) {
                                Text(
                                    text = "Add Name →",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        SummaryStatChip("LEVEL", "Lv ${state.baseLevel}", Modifier.weight(1f))
                        SummaryStatChip("MAX HP", "${state.computedMaxHp}", Modifier.weight(1f))
                        SummaryStatChip("ARMOR", "AC ${state.computedAc}", Modifier.weight(1f))
                        SummaryStatChip("INIT", formatSignedModifier(state.computedInitiative), Modifier.weight(1f))
                    }

                    Text(
                        text = buildString {
                            append("Weapon: $activeWeaponLabel")
                            if (state.selectedOriginFeatName.isNotBlank()) append(" · Feat: ${state.selectedOriginFeatName}")
                            if (state.selectedStartingSpells.isNotEmpty()) append(" · ${state.selectedStartingSpells.size} Spells")
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        // 2. BUILD MODE & LEVEL
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            DndRpgSectionHeader("STATS & LEVEL")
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
                    shape = RoundedCornerShape(14.dp),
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
                shape = RoundedCornerShape(14.dp),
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
        }

        // 3. ABILITY SCORES
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            DndRpgSectionHeader("ABILITY SCORES")
            val abilities = listOf(
                Triple("STR", "Strength", state.finalStrength),
                Triple("DEX", "Dexterity", state.finalDexterity),
                Triple("CON", "Constitution", state.finalConstitution),
                Triple("INT", "Intelligence", state.finalIntelligence),
                Triple("WIS", "Wisdom", state.finalWisdom),
                Triple("CHA", "Charisma", state.finalCharisma),
            )
            Column(verticalArrangement = Arrangement.spacedBy(DndDimens.sm)) {
                abilities.chunked(3).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
                    ) {
                        rowItems.forEach { (abbr, _, totalScore) ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.weight(1f),
                            ) {
                                Column(
                                    modifier = Modifier.padding(DndDimens.sm),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Text(abbr, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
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
            }
        }

        // 4. HERO BACKSTORY
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            DndRpgSectionHeader("HERO BACKSTORY (OPTIONAL)")
            OutlinedTextField(
                value = state.backstory,
                onValueChange = viewModel::onBackstoryChanged,
                placeholder = { Text("Write a short personality note or quest goal...") },
                minLines = 3,
                maxLines = 5,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun SummaryStatChip(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(1.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, letterSpacing = 0.5.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = value,
                style = DndTextStyles.statCompact.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun GenderSelectorCard(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accentColor: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val soundManager = LocalDndSoundManager.current
    val surfaceBg = if (selected) {
        accentColor.copy(alpha = if (DndThemeTokens.isDark) 0.20f else 0.14f)
    } else {
        MaterialTheme.colorScheme.surfaceContainer
    }
    val borderColor = if (selected) {
        accentColor.copy(alpha = 0.88f)
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }

    Surface(
        onClick = {
            soundManager?.play(DndSfx.UI_TAB)
            onClick()
        },
        color = surfaceBg,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(if (selected) 2.dp else 1.dp, borderColor),
        shadowElevation = if (selected) 3.dp else 0.dp,
        modifier = modifier.height(60.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = accentColor.copy(alpha = if (selected) 0.28f else 0.14f),
                border = BorderStroke(1.2.dp, accentColor.copy(alpha = if (selected) 0.90f else 0.45f)),
                modifier = Modifier.size(38.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = accentColor,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                )
                Text(
                    text = if (selected) "Selected" else "Tap to switch",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = if (selected) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
            if (selected) {
                Surface(
                    shape = CircleShape,
                    color = accentColor,
                    modifier = Modifier.size(20.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(13.dp),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SpeciesCodexCard(
    species: com.dndcompanion.core.data.rules.SrdSpecies,
    speedFt: Int,
    availableSubspecies: List<com.dndcompanion.core.data.rules.SrdSubspecies>,
    selectedSubspecies: String,
    traitDetails: List<com.dndcompanion.core.data.rules.SrdTrait>,
    onSelectSubspecies: (String) -> Unit,
) {
    val soundManager = LocalDndSoundManager.current
    val codex = remember(species.name) { speciesCodexEntry(species.name) }
    var codexTab by rememberSaveable(species.index) { mutableIntStateOf(0) }
    var selectedTraitIndex by rememberSaveable(species.index) { mutableIntStateOf(0) }
    val emeraldAccent = MaterialTheme.colorScheme.secondary

    // Build combined displayable traits (from SRD JSON + curated fallback hints)
    val displayTraits = remember(species.index, traitDetails, codex) {
        if (traitDetails.isNotEmpty()) {
            traitDetails.map { tr ->
                val cleanDesc = tr.description.trim().ifBlank {
                    codex.traitHints[tr.name.lowercase()] ?: "Signature ${species.name} racial ability in D&D 5e (2024)."
                }
                tr.name to cleanDesc
            }
        } else {
            codex.traitHints.entries.map { (k, v) ->
                k.split(" ").joinToString(" ") { p -> p.replaceFirstChar { c -> c.uppercase() } } to v
            }
        }
    }
    val safeTraitIdx = if (displayTraits.isEmpty()) 0 else selectedTraitIndex.coerceIn(0, displayTraits.lastIndex)

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.50f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // 1. Species Portrait + Name + Speed/Size + Tagline
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)),
                    modifier = Modifier.size(width = 52.dp, height = 62.dp),
                ) {
                    Image(
                        painter = painterResource(id = SrdArtMapper.speciesCardDrawable(species.index)),
                        contentDescription = species.name,
                        contentScale = ContentScale.Crop,
                        alignment = Alignment.TopCenter,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = species.name,
                            style = DndTextStyles.titleBar,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = CircleShape,
                            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                        ) {
                            Text(
                                text = "$speedFt ft · ${species.size.ifBlank { "Medium" }}",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                    }
                    Text(
                        text = codex.tagline,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            // 2. EMBEDDED ELEMENTAL RPG LINEAGE PICKER (Crest Cards + Live Boon Preview)
            if (availableSubspecies.isNotEmpty()) {
                val activeSub = availableSubspecies.firstOrNull {
                    selectedSubspecies.equals(it.name, ignoreCase = true)
                } ?: availableSubspecies.first()
                val activeMeta = remember(activeSub.name, activeSub.damageType?.name) {
                    lineageVisualMeta(activeSub.name, activeSub.damageType?.name)
                }

                Surface(
                    color = activeMeta.color.copy(alpha = if (DndThemeTokens.isDark) 0.10f else 0.07f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, activeMeta.color.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(
                                    painter = painterResource(id = activeMeta.iconRes),
                                    contentDescription = null,
                                    tint = activeMeta.color,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = "CHOOSE LINEAGE (${availableSubspecies.size})",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = activeMeta.color,
                                )
                            }
                            if (availableSubspecies.size > 3) {
                                Text(
                                    text = "Swipe ›",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        if (availableSubspecies.size <= 3) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                availableSubspecies.forEach { sub ->
                                    val isPicked = selectedSubspecies.equals(sub.name, ignoreCase = true)
                                    val meta = lineageVisualMeta(sub.name, sub.damageType?.name)
                                    LineageCrestCard(
                                        title = meta.shortTitle,
                                        tag = meta.tag,
                                        iconRes = meta.iconRes,
                                        accentColor = meta.color,
                                        selected = isPicked,
                                        onClick = {
                                            soundManager?.play(DndSfx.UI_TAB)
                                            onSelectSubspecies(sub.name)
                                        },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        } else {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                lazyItems(
                                    items = availableSubspecies,
                                    key = { it.index.ifBlank { it.name } },
                                ) { sub ->
                                    val isPicked = selectedSubspecies.equals(sub.name, ignoreCase = true)
                                    val meta = lineageVisualMeta(sub.name, sub.damageType?.name)
                                    LineageCrestCard(
                                        title = meta.shortTitle,
                                        tag = meta.tag,
                                        iconRes = meta.iconRes,
                                        accentColor = meta.color,
                                        selected = isPicked,
                                        onClick = {
                                            soundManager?.play(DndSfx.UI_TAB)
                                            onSelectSubspecies(sub.name)
                                        },
                                        modifier = Modifier.width(104.dp),
                                    )
                                }
                            }
                        }

                        // Live Selected Lineage Boon Strip
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.88f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(0.8.dp, activeMeta.color.copy(alpha = 0.40f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = activeMeta.color.copy(alpha = 0.18f),
                                    modifier = Modifier.size(28.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            painter = painterResource(id = activeMeta.iconRes),
                                            contentDescription = null,
                                            tint = activeMeta.color,
                                            modifier = Modifier.size(15.dp),
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${activeMeta.shortTitle} · ${activeMeta.tag}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = activeMeta.color,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = activeMeta.boonSummary,
                                        style = MaterialTheme.typography.labelSmall.copy(lineHeight = 15.sp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. CRISP RPG 2-TAB CODEX SWITCHER ("Lore & Style" | "Traits")
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    val tabs = listOf(
                        Triple(0, "Lore & Style", R.drawable.ic_gi_open_book),
                        Triple(1, "Traits (${displayTraits.size})", R.drawable.ic_gi_sparkles),
                    )
                    tabs.forEach { (idx, tabLabel, tabIcon) ->
                        val active = codexTab == idx
                        Surface(
                            onClick = {
                                if (!active) soundManager?.play(DndSfx.UI_TAB)
                                codexTab = idx
                            },
                            shape = RoundedCornerShape(9.dp),
                            color = if (active) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                            border = if (active) {
                                BorderStroke(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.50f))
                            } else {
                                null
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    painter = painterResource(id = tabIcon),
                                    contentDescription = null,
                                    tint = if (active) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = tabLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                    color = if (active) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }

            if (codexTab == 0) {
                // TAB 0: LORE & PLAYSTYLE
                Text(
                    text = codex.lore,
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "AT THE TABLE",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = codex.playstyle,
                            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            codex.bestFor.forEach { tag ->
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.50f),
                                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                                ) {
                                    Text(
                                        text = tag,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // TAB 1: INTERACTIVE TAPPABLE TRAITS
                if (displayTraits.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        displayTraits.forEachIndexed { idx, (tName, _) ->
                            val picked = idx == safeTraitIdx
                            Surface(
                                onClick = {
                                    soundManager?.play(DndSfx.UI_TAB)
                                    selectedTraitIndex = idx
                                },
                                color = if (picked) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerHigh
                                },
                                shape = CircleShape,
                                border = BorderStroke(
                                    1.dp,
                                    if (picked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                ),
                            ) {
                                Text(
                                    text = tName,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.5.sp,
                                        fontWeight = if (picked) FontWeight.Bold else FontWeight.Medium,
                                    ),
                                    color = if (picked) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                )
                            }
                        }
                    }

                    val (activeTraitName, activeTraitDesc) = displayTraits[safeTraitIdx]
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.78f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = activeTraitName,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = activeTraitDesc,
                                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class SpeciesCodexEntry(
    val tagline: String,
    val lore: String,
    val playstyle: String,
    val bestFor: List<String>,
    val traitHints: Map<String, String>,
)

private fun speciesCodexEntry(speciesName: String): SpeciesCodexEntry = when (speciesName.lowercase().trim()) {
    "dragonborn" -> SpeciesCodexEntry(
        tagline = "Draconic Breath & Elemental Heritage",
        lore = "Born with the pride and shimmering scales of ancient dragons, Dragonborn carry elemental fire, frost, or lightning in their very veins. Whether sworn to a noble clan or wandering solo, they command respect the moment they step onto the battlefield.",
        playstyle = "Unleash a cone or line of elemental breath against clustered foes, shrug off your chosen element, and soar on spectral wings at level 5.",
        bestFor = listOf("Elemental Burst", "Frontline Presence", "Paladin / Fighter / Sorcerer"),
        traitHints = mapOf(
            "breath weapon" to "Replace one attack to exhale a 15-ft cone or 30-ft line of elemental energy tied to your draconic ancestry.",
            "damage resistance" to "Take half damage from the elemental damage type matching your chosen draconic lineage.",
            "darkvision" to "See clearly in dim light and darkness up to 60 feet.",
            "draconic flight" to "Starting at level 5, sprout spectral dragon wings for 10 minutes to gain a flying speed.",
        ),
    )
    "dwarf" -> SpeciesCodexEntry(
        tagline = "Unbreakable Grit & Stonecraft",
        lore = "Forged in deep mountain citadels and ancient halls of granite, Dwarves are renowned for fierce loyalty, master smithing, and stubborn endurance. When the line threatens to break, a Dwarf plants their boots and refuses to yield.",
        playstyle = "Outlast heavy blows with bonus HP every level, resist poison, and sense hidden creatures or passages through solid stone.",
        bestFor = listOf("High Durability", "Dungeon Delving", "Cleric / Fighter / Barbarian"),
        traitHints = mapOf(
            "darkvision" to "See in darkness out to 120 feet — twice as far as most underground travelers.",
            "dwarven resilience" to "Resistance to Poison damage and Advantage on saving throws against being Poisoned.",
            "dwarven toughness" to "Your maximum HP increases by 1 at level 1 and by +1 every time you level up.",
            "stonecunning" to "Gain 60-ft Tremorsense on stone surfaces as a Bonus Action to detect hidden foes or movement.",
        ),
    )
    "elf" -> SpeciesCodexEntry(
        tagline = "Fey Grace & Timeless Magic",
        lore = "Touched by the ageless beauty of the Feywild, Elves move with effortless poise and perceive details others miss. Each Elven lineage channels a different facet of their heritage — from High Elf arcane study to Wood Elf swiftness and Drow shadowcraft.",
        playstyle = "Stay sharp with keen senses, resist magical charms, finish a Long Rest in just 4 hours of Trance, and cast lineage spells.",
        bestFor = listOf("Mobility & Stealth", "Innate Cantrips", "Ranger / Wizard / Rogue"),
        traitHints = mapOf(
            "darkvision" to "See in dim light and darkness up to 60 feet (120 feet for Drow).",
            "elven lineage" to "Gain lineage-specific cantrips, leveled spells, and speed or vision upgrades as you level.",
            "fey ancestry" to "Advantage on saving throws to avoid or end the Charmed condition.",
            "keen senses" to "Gain proficiency in Insight, Perception, or Survival.",
            "trance" to "Meditate deeply for 4 hours instead of sleeping 8 hours to complete a Long Rest.",
        ),
    )
    "gnome" -> SpeciesCodexEntry(
        tagline = "Inventive Wit & Arcane Cunning",
        lore = "Endlessly curious and bursting with clever ideas, Gnomes delight in clockwork contraptions, woodland secrets, and playful illusions. Their quick minds and stubborn optimism make them surprisingly tough to outsmart or bewitch.",
        playstyle = "Shrug off mental spells with Advantage on INT, WIS, and CHA saves, while using lineage tricks to talk to beasts or craft tiny devices.",
        bestFor = listOf("Magic Defense", "Clever Utility", "Wizard / Bard / Artificer"),
        traitHints = mapOf(
            "darkvision" to "See in dim light and darkness up to 60 feet.",
            "gnomish cunning" to "Advantage on all Intelligence, Wisdom, and Charisma saving throws against magic.",
            "gnomish lineage" to "Choose Forest Gnome for Minor Illusion & Speak with Animals, or Rock Gnome for Mending, Prestidigitation & clockwork toys.",
        ),
    )
    "goliath" -> SpeciesCodexEntry(
        tagline = "Giant-Kin Might & Mountain Endurance",
        lore = "Towering above most folk, Goliaths descend from the primordial giants of storm, frost, fire, and stone. Raised on windswept peaks where every step is a test of strength, they treat great challenges as a chance to prove their legend.",
        playstyle = "Trigger supernatural Giant Ancestry powers in combat — teleport like mist, chill attackers, or shrug off damage — and haul massive loads.",
        bestFor = listOf("High-Impact Boons", "35 ft Speed", "Barbarian / Fighter / Paladin"),
        traitHints = mapOf(
            "giant ancestry" to "Invoke your chosen giant lineage (Cloud, Fire, Frost, Hill, Stone, or Storm) to teleport, deal bonus elemental damage, or reduce incoming hits.",
            "large form" to "At level 5, grow to Large size for 10 minutes, gaining Advantage on Strength checks and +10 ft speed.",
            "powerful build" to "Advantage on checks to end the Grappled condition and doubled carrying capacity.",
        ),
    )
    "halfling" -> SpeciesCodexEntry(
        tagline = "Uncanny Luck & Nimble Courage",
        lore = "Warm-hearted lovers of hearth, good food, and quiet roads, Halflings nonetheless step up when the world needs heroes most. What they lack in height they make up for in steady nerves and an almost miraculous streak of good fortune.",
        playstyle = "Turn natural 1 disasters into second chances with Luck, stand firm against fear, and weave right through larger enemies' spaces.",
        bestFor = listOf("Reroll Nat 1s", "Agile Positioning", "Rogue / Bard / Monk"),
        traitHints = mapOf(
            "brave" to "Advantage on saving throws to avoid or end the Frightened condition.",
            "halfling nimbleness" to "Move freely through the space of any creature larger than you.",
            "luck" to "Whenever you roll a 1 on a d20 Attack, Ability Check, or Saving Throw, reroll the die.",
            "naturally stealthy" to "Attempt to Hide even when obscured only by a creature larger than you.",
        ),
    )
    "human" -> SpeciesCodexEntry(
        tagline = "Bold Ambition & Boundless Versatility",
        lore = "Driven by curiosity, grit, and the urge to leave a mark on history, Humans adapt faster than any other people in the multiverse. From humble village scouts to legendary archmages, no single destiny defines a Human adventurer.",
        playstyle = "Customize your build early with a bonus Origin Feat, an extra Skill proficiency, and fresh Heroic Inspiration after every Long Rest.",
        bestFor = listOf("Bonus Origin Feat", "Any Class Build", "All-Rounder"),
        traitHints = mapOf(
            "resourceful" to "Gain Heroic Inspiration after every Long Rest so you can reroll a crucial d20.",
            "skillful" to "Gain proficiency in one additional Skill of your choice.",
            "versatile" to "Pick an extra Origin Feat right at level 1 to specialize your hero early.",
        ),
    )
    "orc" -> SpeciesCodexEntry(
        tagline = "Relentless Drive & Battlefield Stamina",
        lore = "Forged by harsh frontiers and fierce camaraderie, Orcs face danger head-on with unmatched stamina and determination. When exhaustion or mortal wounds would fell another warrior, an Orc finds one more surge of strength.",
        playstyle = "Sprint into the fray with Bonus Action Adrenaline Dash (+Temp HP) and refuse to fall by dropping to 1 HP instead of 0 once per Long Rest.",
        bestFor = listOf("Aggressive Rush", "Clutch Survival", "Barbarian / Fighter / Monk"),
        traitHints = mapOf(
            "adrenaline rush" to "Take the Dash action as a Bonus Action and gain Temporary HP equal to your Proficiency Bonus.",
            "darkvision" to "See in dim light and darkness up to 120 feet.",
            "relentless endurance" to "Once per Long Rest, when reduced to 0 HP without being killed outright, stay standing at 1 HP.",
        ),
    )
    "tiefling" -> SpeciesCodexEntry(
        tagline = "Fiendish Legacy & Innate Planar Magic",
        lore = "Marked with horns, tails, and eyes that gleam with otherworldly fire, Tieflings carry an ancient link to the Lower Planes — yet choose their own path. Their striking presence and innate planar magic make them unforgettable heroes.",
        playstyle = "Resist your legacy's elemental damage and unlock free innate cantrips and leveled spells from Abyssal, Chthonic, or Infernal lineages.",
        bestFor = listOf("Innate Spells", "Elemental Resistance", "Warlock / Sorcerer / Bard"),
        traitHints = mapOf(
            "darkvision" to "See in dim light and darkness up to 60 feet.",
            "fiendish legacy" to "Gain damage resistance, a cantrip, and leveled spells tied to your Abyssal, Chthonic, or Infernal heritage.",
            "otherworldly presence" to "Know the Thaumaturgy cantrip to create dramatic booming voices, flickering flames, or trembling doors.",
        ),
    )
    else -> SpeciesCodexEntry(
        tagline = "D&D 2024 Playable Species",
        lore = "A distinct fantasy heritage with its own traditions, movement speed, and signature abilities at the tabletop.",
        playstyle = "Combine your species traits and lineage powers with your chosen class to shape your hero's identity.",
        bestFor = listOf("Custom Heritage", "D&D 5e (2024)"),
        traitHints = emptyMap(),
    )
}

private fun classConciseOverview(className: String): Pair<String, String> = when (className.lowercase().trim()) {
    "barbarian" -> "Frontline Berserker · Primary: STR" to
        "Channel primal Rage to shrug off physical damage and unleash devastating heavy weapon strikes."
    "bard" -> "Arcane Support & Performer · Primary: CHA" to
        "Weave music and magic to inspire allies with Bardic Inspiration, control foes, and master versatile skills."
    "cleric" -> "Divine Healer & Protector · Primary: WIS" to
        "Wield sacred Channel Divinity and restorative spells to mend wounds, shield allies, and smite the undead."
    "druid" -> "Primal Caster & Shapeshifter · Primary: WIS" to
        "Command nature's elements and transform into beasts with Wild Shape to scout, heal, or control the battlefield."
    "fighter" -> "Master of Arms · Primary: STR / DEX" to
        "Unmatched weapon technician with Second Wind recovery, Weapon Mastery, and relentless multi-attack pressure."
    "monk" -> "Martial Artist & Skirmisher · Primary: DEX / WIS" to
        "Strike with lightning-fast unarmed flurries, deflect incoming attacks, and dash across the field using Focus."
    "paladin" -> "Oathbound Vanguard · Primary: STR / CHA" to
        "Armored holy champion combining Divine Smite bursts, Lay on Hands healing, and protective auras."
    "ranger" -> "Wilderness Hunter · Primary: DEX / WIS" to
        "Track quarry across any terrain using Hunter's Mark, deadly archery or dual blades, and primal utility magic."
    "rogue" -> "Stealth Striker & Specialist · Primary: DEX" to
        "Outmaneuver enemies with Cunning Action, disarm traps, and land lethal precision Sneak Attacks."
    "sorcerer" -> "Innate Arcane Blaster · Primary: CHA" to
        "Shape raw inner magic with Metamagic to twin, quicken, or empower devastating spells on the fly."
    "warlock" -> "Eldritch Pact-Weaver · Primary: CHA" to
        "Wield customizable Eldritch Invocations and high-impact Pact Magic slots that recharge on a Short Rest."
    "wizard" -> "Scholarly Spellmaster · Primary: INT" to
        "Command the broadest arcane spellbook in D&D, adapting to any encounter with rituals and tactical control."
    else -> "D&D 2024 Adventuring Class" to
        "Defines your hero's combat role, Hit Die, starting proficiencies, and level progression."
}


@Composable
private fun LineageCrestCard(
    title: String,
    tag: String,
    @DrawableRes iconRes: Int,
    accentColor: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bgColor = if (selected) {
        accentColor.copy(alpha = if (DndThemeTokens.isDark) 0.24f else 0.16f)
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.85f)
    }
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        border = BorderStroke(
            width = if (selected) 1.8.dp else 1.dp,
            color = if (selected) accentColor else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = modifier.height(82.dp),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (selected) {
                Surface(
                    shape = CircleShape,
                    color = accentColor,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(5.dp)
                        .size(16.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(10.dp),
                        )
                    }
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp, vertical = 7.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically),
            ) {
                Surface(
                    shape = CircleShape,
                    color = accentColor.copy(alpha = if (selected) 0.28f else 0.14f),
                    border = BorderStroke(1.dp, accentColor.copy(alpha = if (selected) 0.85f else 0.40f)),
                    modifier = Modifier.size(30.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            painter = painterResource(id = iconRes),
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = tag,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                    color = if (selected) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

private data class LineageVisualMeta(
    val shortTitle: String,
    val tag: String,
    @DrawableRes val iconRes: Int,
    val color: Color,
    val boonSummary: String,
)

private fun lineageVisualMeta(rawName: String, damageType: String?): LineageVisualMeta {
    val short = rawName.substringAfter(": ", "").ifBlank { rawName }
    val key = short.lowercase().trim()
    val dmg = damageType?.trim().orEmpty()

    return when {
        // Dragonborn Ancestries
        key.contains("black") -> LineageVisualMeta(
            shortTitle = "Black",
            tag = dmg.ifBlank { "Acid" },
            iconRes = R.drawable.ic_gi_poison_bottle,
            color = Color(0xFF7FD957),
            boonSummary = "Acid Breath Weapon & Acid Damage Resistance.",
        )
        key.contains("copper") -> LineageVisualMeta(
            shortTitle = "Copper",
            tag = dmg.ifBlank { "Acid" },
            iconRes = R.drawable.ic_gi_poison_bottle,
            color = Color(0xFFD98B4E),
            boonSummary = "Acid Breath Weapon & Acid Damage Resistance.",
        )
        key.contains("blue") -> LineageVisualMeta(
            shortTitle = "Blue",
            tag = dmg.ifBlank { "Lightning" },
            iconRes = R.drawable.ic_gi_lightning_trio,
            color = Color(0xFF4DA3FF),
            boonSummary = "Lightning Breath Weapon & Lightning Damage Resistance.",
        )
        key.contains("bronze") -> LineageVisualMeta(
            shortTitle = "Bronze",
            tag = dmg.ifBlank { "Lightning" },
            iconRes = R.drawable.ic_gi_lightning_trio,
            color = Color(0xFF66B8E8),
            boonSummary = "Lightning Breath Weapon & Lightning Damage Resistance.",
        )
        key.contains("brass") -> LineageVisualMeta(
            shortTitle = "Brass",
            tag = dmg.ifBlank { "Fire" },
            iconRes = R.drawable.ic_gi_fire_ray,
            color = Color(0xFFE8A44A),
            boonSummary = "Fire Breath Weapon & Fire Damage Resistance.",
        )
        key.contains("gold") -> LineageVisualMeta(
            shortTitle = "Gold",
            tag = dmg.ifBlank { "Fire" },
            iconRes = R.drawable.ic_gi_fire_ray,
            color = Color(0xFFF0C24B),
            boonSummary = "Fire Breath Weapon & Fire Damage Resistance.",
        )
        key.contains("red") -> LineageVisualMeta(
            shortTitle = "Red",
            tag = dmg.ifBlank { "Fire" },
            iconRes = R.drawable.ic_gi_fire_ray,
            color = Color(0xFFE85A4F),
            boonSummary = "Fire Breath Weapon & Fire Damage Resistance.",
        )
        key.contains("green") -> LineageVisualMeta(
            shortTitle = "Green",
            tag = dmg.ifBlank { "Poison" },
            iconRes = R.drawable.ic_gi_poison_bottle,
            color = Color(0xFF4CD97B),
            boonSummary = "Poison Breath Weapon & Poison Damage Resistance.",
        )
        key.contains("silver") -> LineageVisualMeta(
            shortTitle = "Silver",
            tag = dmg.ifBlank { "Cold" },
            iconRes = R.drawable.ic_gi_sparkles,
            color = Color(0xFF8CD6FF),
            boonSummary = "Cold Breath Weapon & Cold Damage Resistance.",
        )
        key.contains("white") -> LineageVisualMeta(
            shortTitle = "White",
            tag = dmg.ifBlank { "Cold" },
            iconRes = R.drawable.ic_gi_sparkles,
            color = Color(0xFFA8E2FF),
            boonSummary = "Cold Breath Weapon & Cold Damage Resistance.",
        )
        // Elf Lineages
        key.contains("high") -> LineageVisualMeta(
            shortTitle = "High Elf",
            tag = "Arcane",
            iconRes = R.drawable.ic_gi_sparkles,
            color = Color(0xFFE8C25A),
            boonSummary = "Prestidigitation cantrip (swappable on Long Rest), Detect Magic (Lv 3), & Misty Step (Lv 5).",
        )
        key.contains("wood") -> LineageVisualMeta(
            shortTitle = "Wood Elf",
            tag = "35 ft Speed",
            iconRes = R.drawable.ic_gi_oak_leaf,
            color = Color(0xFF56C972),
            boonSummary = "35 ft walking speed, Druidcraft cantrip, Longstrider (Lv 3), & Pass without Trace (Lv 5).",
        )
        key.contains("drow") -> LineageVisualMeta(
            shortTitle = "Drow",
            tag = "120 ft Vision",
            iconRes = R.drawable.ic_gi_magic_swirl,
            color = Color(0xFFA67BFF),
            boonSummary = "120 ft Darkvision, Dancing Lights cantrip, Faerie Fire (Lv 3), & Darkness (Lv 5).",
        )
        // Goliath Giant Ancestries
        key.contains("cloud") -> LineageVisualMeta(
            shortTitle = "Cloud",
            tag = "Teleport",
            iconRes = R.drawable.ic_gi_magic_swirl,
            color = Color(0xFF8CD6FF),
            boonSummary = "Bonus Action: magically teleport up to 30 feet to an unoccupied space you can see.",
        )
        key.contains("fire") -> LineageVisualMeta(
            shortTitle = "Fire",
            tag = "+1d10 Fire",
            iconRes = R.drawable.ic_gi_fire_ray,
            color = Color(0xFFFF6B3D),
            boonSummary = "Deal an extra 1d10 Fire damage when you hit a target with an attack roll.",
        )
        key.contains("frost") -> LineageVisualMeta(
            shortTitle = "Frost",
            tag = "+1d6 Cold",
            iconRes = R.drawable.ic_gi_sparkles,
            color = Color(0xFF66CCFF),
            boonSummary = "Deal +1d6 Cold damage on a hit and reduce the target's speed by 10 feet.",
        )
        key.contains("hill") -> LineageVisualMeta(
            shortTitle = "Hill",
            tag = "Knock Prone",
            iconRes = R.drawable.ic_gi_fist,
            color = Color(0xFFD9A05B),
            boonSummary = "When you hit a Large or smaller creature, knock it Prone without a saving throw.",
        )
        key.contains("stone") -> LineageVisualMeta(
            shortTitle = "Stone",
            tag = "Reduce Hit",
            iconRes = R.drawable.ic_gi_shield,
            color = Color(0xFFA8B4C2),
            boonSummary = "Reaction: roll 1d12 + CON modifier to reduce incoming damage you take.",
        )
        key.contains("storm") -> LineageVisualMeta(
            shortTitle = "Storm",
            tag = "1d8 Thunder",
            iconRes = R.drawable.ic_gi_lightning_trio,
            color = Color(0xFF7B9EFF),
            boonSummary = "Reaction: retaliate for 1d8 Thunder damage when a creature within 60 ft damages you.",
        )
        // Tiefling Fiendish Legacies
        key.contains("abyssal") -> LineageVisualMeta(
            shortTitle = "Abyssal",
            tag = "Poison",
            iconRes = R.drawable.ic_gi_poison_bottle,
            color = Color(0xFF56C972),
            boonSummary = "Poison Resistance, Poison Spray cantrip, Ray of Sickness (Lv 3), & Hold Person (Lv 5).",
        )
        key.contains("chthonic") -> LineageVisualMeta(
            shortTitle = "Chthonic",
            tag = "Necrotic",
            iconRes = R.drawable.ic_gi_magic_swirl,
            color = Color(0xFFA67BFF),
            boonSummary = "Necrotic Resistance, Chill Touch cantrip, False Life (Lv 3), & Ray of Enfeeblement (Lv 5).",
        )
        key.contains("infernal") -> LineageVisualMeta(
            shortTitle = "Infernal",
            tag = "Fire",
            iconRes = R.drawable.ic_gi_fire_ray,
            color = Color(0xFFE85A4F),
            boonSummary = "Fire Resistance, Fire Bolt cantrip, Hellish Rebuke (Lv 3), & Darkness (Lv 5).",
        )
        // Gnome Lineages
        key.contains("forest") -> LineageVisualMeta(
            shortTitle = "Forest",
            tag = "Illusion",
            iconRes = R.drawable.ic_gi_oak_leaf,
            color = Color(0xFF56C972),
            boonSummary = "Know Minor Illusion cantrip and always have Speak with Animals prepared.",
        )
        key.contains("rock") -> LineageVisualMeta(
            shortTitle = "Rock",
            tag = "Tinker",
            iconRes = R.drawable.ic_gi_anvil,
            color = Color(0xFFE8B84B),
            boonSummary = "Know Mending & Prestidigitation cantrips and craft tiny clockwork devices.",
        )
        else -> LineageVisualMeta(
            shortTitle = short,
            tag = dmg.ifBlank { "Lineage" },
            iconRes = R.drawable.ic_gi_sparkles,
            color = Color(0xFF56D4A8),
            boonSummary = "Grants specialized heritage powers and spells tied to your chosen lineage.",
        )
    }
}
