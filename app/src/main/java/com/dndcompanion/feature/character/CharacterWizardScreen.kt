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

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            DndRpgSectionHeader("AVATAR GENDER")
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
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            DndRpgSectionHeader(
                title = "CHOOSE SPECIES",
                trailing = {
                    if (state.species.isNotBlank()) {
                        Text(
                            text = state.species,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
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

                // Selected Species Concise Lore & Signature Traits Spotlight
                state.selectedSpeciesObj?.let { activeSp ->
                    val (speciesTagline, speciesSummary) = speciesConciseOverview(activeSp.name)
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Image(
                                    painter = painterResource(id = SrdArtMapper.speciesCardDrawable(activeSp.index)),
                                    contentDescription = activeSp.name,
                                    contentScale = ContentScale.Crop,
                                    alignment = Alignment.TopCenter,
                                    modifier = Modifier
                                        .size(width = 46.dp, height = 56.dp)
                                        .clip(RoundedCornerShape(10.dp)),
                                )
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Text(
                                            text = activeSp.name,
                                            style = DndTextStyles.titleBar,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Surface(
                                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                            shape = CircleShape,
                                        ) {
                                            Text(
                                                text = "${state.selectedSpeciesSpeed} ft · ${activeSp.size.ifBlank { "Medium" }}",
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                            )
                                        }
                                    }
                                    Text(
                                        text = speciesTagline,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }
                            Text(
                                text = speciesSummary,
                                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            val traitNames = state.selectedSpeciesTraitDetails.map { it.name }.take(4)
                            if (traitNames.isNotEmpty()) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    traitNames.forEach { tName ->
                                        Surface(
                                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                            shape = CircleShape,
                                        ) {
                                            Text(
                                                text = tName,
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (state.availableSubspecies.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                DndRpgSectionHeader("LINEAGE (${state.species.uppercase()})")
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

private fun speciesConciseOverview(speciesName: String): Pair<String, String> = when (speciesName.lowercase().trim()) {
    "dragonborn" -> "Draconic Breath & Elemental Heritage" to
        "Proud dragon-blooded warriors with shimmering scales, elemental resistance, and a devastating Breath Weapon tied to their draconic ancestry."
    "dwarf" -> "Stout Resilience & Stonecraft" to
        "Tough, resolute folk blessed with extra vitality (Dwarven Toughness), poison resistance, Darkvision, and keen tremorsense on stone."
    "elf" -> "Fey Grace & Keen Senses" to
        "Agile, long-lived wanderers touched by the Feywild. Gifted with Darkvision, charm resistance, swift trance rest, and lineage-based magic."
    "gnome" -> "Inventive Wit & Arcane Cunning" to
        "Small, endlessly curious tinkerers and illusionists with sharp mental defenses against magic (Gnomish Cunning) and Darkvision."
    "goliath" -> "Giant-Kin Might & Endurance" to
        "Towering mountain-born champions descending from giants, wielding supernatural Giant Ancestry boons and immense carrying strength."
    "halfling" -> "Uncanny Luck & Nimble Courage" to
        "Cheerful, quick-footed adventurers who reroll critical failures (Luck), resist fear, and slip effortlessly through larger foes."
    "human" -> "Versatile Ambition & Resourcefulness" to
        "Adaptable pioneers who excel in any path, gaining Heroic Inspiration after every Long Rest, an extra skill, and a bonus Origin Feat."
    "orc" -> "Fierce Stamina & Relentless Drive" to
        "Bold, tireless survivors able to surge forward with Adrenaline Dash, see in the dark, and stay standing at 1 HP via Relentless Endurance."
    "tiefling" -> "Fiendish Legacy & Innate Spells" to
        "Charismatic planar-touched heroes bearing horns and tails, armed with Darkvision, elemental resistance, and innate Fiendish Legacy magic."
    else -> "D&D 2024 Playable Species" to
        "Distinct fantasy heritage granting unique traits, movement speed, and optional lineage powers."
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
