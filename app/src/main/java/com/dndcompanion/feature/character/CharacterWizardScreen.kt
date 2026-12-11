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
import com.dndcompanion.core.data.rules.BackgroundCodexEntry
import com.dndcompanion.core.data.rules.Dnd2024BackgroundCatalog
import com.dndcompanion.core.data.rules.Dnd2024ClassCatalog
import com.dndcompanion.core.data.rules.Dnd2024RulesEngine
import com.dndcompanion.core.data.rules.Dnd2024SpellCatalog
import com.dndcompanion.core.data.rules.RpgItemCategory
import com.dndcompanion.core.data.rules.SrdArtMapper
import com.dndcompanion.core.data.rules.SrdEquipmentItem
import com.dndcompanion.core.data.rules.SrdSpell
import com.dndcompanion.core.designsystem.BannerSeverity
import com.dndcompanion.core.designsystem.BevelPrimaryButton
import com.dndcompanion.core.designsystem.DndCoinAdjustDialog
import com.dndcompanion.core.designsystem.DndCoinIcon
import com.dndcompanion.core.designsystem.DndCoinInlinePill
import com.dndcompanion.core.designsystem.DndCoinPouchCard
import com.dndcompanion.core.designsystem.V4HybridAvatarSupport
import com.dndcompanion.core.designsystem.V4HybridEquipmentIcon
import com.dndcompanion.core.designsystem.DndCompactRpgTopBar
import com.dndcompanion.core.designsystem.DndDimens
import com.dndcompanion.core.designsystem.DndEquipmentInspectorDialog
import com.dndcompanion.core.designsystem.DndGameFrameCard
import com.dndcompanion.core.designsystem.DndRpgBackMedallion
import com.dndcompanion.core.designsystem.DndRpgSectionHeader
import com.dndcompanion.core.designsystem.DndRpgTabSpec
import com.dndcompanion.core.designsystem.DndRpgTabStrip
import com.dndcompanion.core.designsystem.DndSectionHeader
import com.dndcompanion.core.designsystem.DndSpellInspectorDialog
import com.dndcompanion.core.designsystem.DndTextStyles
import com.dndcompanion.core.designsystem.DndThemeTokens
import com.dndcompanion.core.designsystem.Hero25DStageView
import com.dndcompanion.core.designsystem.StatusFeedbackBanner
import com.dndcompanion.core.designsystem.TexturedBackground
import com.dndcompanion.core.designsystem.coinAccentColor
import com.dndcompanion.core.model.CharacterProfile
import com.dndcompanion.core.model.CoinType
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
    val scrollState = rememberScrollState()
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

    // Smart camera synergy: Face/Hair zooms to close-up portrait, Style & Gear zooms to full hero!
    LaunchedEffect(lookSection) {
        viewModel.setZoomMode(if (lookSection == 2) "full" else "face")
        scrollState.scrollTo(0)
    }

    val liveEyeColor = remember(state.appearance.eyeColor) {
        parseHexColorSafe(state.appearance.eyeColor, Color(0xFF2B7A5B))
    }
    val liveHairColor = remember(state.appearance.hairColor) {
        parseHexColorSafe(state.appearance.hairColor, Color(0xFF3B2820))
    }
    val liveCloakColor = remember(state.appearance.cloakColor) {
        CLOAK_COLORS.firstOrNull { it.hex.equals(state.appearance.cloakColor, ignoreCase = true) }?.color
    }
    val activeExpressionLabel = remember(state.appearance.expression) {
        EXPRESSIONS.firstOrNull { it.first.equals(state.appearance.expression, ignoreCase = true) }?.second ?: "Determined"
    }
    val activeHairLabel = remember(state.appearance.hairStyle, state.appearance.gender) {
        (HAIR_STYLES_MALE_ORDER + HAIR_STYLES_FEMALE_ORDER)
            .firstOrNull { it.id.equals(state.appearance.hairStyle, ignoreCase = true) }?.label ?: "Spiky"
    }
    val activeOutfitLabel = remember(state.appearance.outfitStyle, state.className) {
        val target = state.appearance.outfitStyle.ifBlank { state.className.lowercase() }
        OUTFIT_STYLES.firstOrNull { it.first.equals(target, ignoreCase = true) }?.second?.substringBefore(" ")
            ?: state.className.ifBlank { "Fighter" }
    }

    val lookSections = listOf("Face & Skin", "Hair", "Style & Gear")
    val soundManager = LocalDndSoundManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(DndDimens.md),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Compact 3-pill sub-filter so 3D Stage stays visible without endless vertical scrolling
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            lookSections.forEachIndexed { idx, label ->
                SegmentedButton(
                    selected = lookSection == idx,
                    onClick = {
                        soundManager?.play(DndSfx.UI_TAB)
                        lookSection = idx
                    },
                    shape = SegmentedButtonDefaults.itemShape(index = idx, count = lookSections.size),
                ) {
                    Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }

        when (lookSection) {
            0 -> {
                // FACE & SKIN — Visual Expression Cards + Glossy Eye Iris Swatches + Skin Tone
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, panelBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        DndRpgSectionHeader(
                            title = "EXPRESSION & MOOD",
                            trailing = {
                                Text(
                                    text = activeExpressionLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            },
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            EXPRESSIONS.forEach { (id, label) ->
                                ExpressionVisualCard(
                                    id = id,
                                    label = label,
                                    eyeColor = liveEyeColor,
                                    selected = state.appearance.expression.equals(id, ignoreCase = true),
                                    onClick = { viewModel.onExpressionSelected(id) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                        DndRpgSectionHeader("EYE COLOR")
                        EyeIrisSwatchRow(
                            swatches = EYE_COLORS.map { it.hex to (it.label to it.color) },
                            selectedHex = state.appearance.eyeColor,
                            onSelect = viewModel::onEyeColorSelected,
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                        DndRpgSectionHeader("COMPLEXION / SKIN TONE")
                        StudioColorSwatchRow(
                            swatches = SKIN_TONES,
                            selectedHex = state.appearance.skinTone,
                            onSelect = viewModel::onSkinToneSelected,
                        )
                    }
                }
            }

            1 -> {
                // HAIR STYLE & COLOR — Live-Tinted 12 Hair Silhouette Cards + 8 Color Swatches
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
                        DndRpgSectionHeader(
                            title = "HAIR STYLE (12)",
                            trailing = {
                                Text(
                                    text = activeHairLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            },
                        )
                        Text(
                            text = if (state.appearance.gender.equals("female", ignoreCase = true)) {
                                "Curated for Female heroes first — silhouettes preview your active hair color live."
                            } else {
                                "Curated for Male heroes first — silhouettes preview your active hair color live."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            curatedHairStyles.chunked(3).forEach { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    rowItems.forEach { opt ->
                                        HairStyleVisualCard(
                                            styleId = opt.id,
                                            label = opt.label,
                                            hairColor = liveHairColor,
                                            selected = state.appearance.hairStyle == opt.id,
                                            onClick = { viewModel.onHairStyleSelected(opt.id) },
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                    repeat(3 - rowItems.size) { Spacer(Modifier.weight(1f)) }
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                        DndRpgSectionHeader("HAIR COLOR")
                        StudioColorSwatchRow(
                            swatches = HAIR_COLORS,
                            selectedHex = state.appearance.hairColor,
                            onSelect = viewModel::onHairColorSelected,
                        )
                    }
                }
            }

            else -> {
                // STYLE & GEAR — Visual Cosmetic Accessories + Cloak + Illustrated Class Outfits
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, panelBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        DndRpgSectionHeader("COSMETIC ACCESSORIES (8)")
                        Text(
                            text = "Visual flair displayed on your hero — purely cosmetic, never alters combat stats.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            COSMETIC_ACCESSORIES.chunked(2).forEach { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    rowItems.forEach { (id, label) ->
                                        AccessoryVisualCard(
                                            id = id,
                                            label = label,
                                            selected = state.appearance.cosmeticAccessory.equals(id, ignoreCase = true),
                                            onClick = { viewModel.onCosmeticAccessorySelected(id) },
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                    if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                                }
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
                        DndRpgSectionHeader("BACK CLOAK / CAPE")
                        StudioColorSwatchRow(
                            swatches = CLOAK_COLORS,
                            selectedHex = state.appearance.cloakColor,
                            onSelect = viewModel::onCloakColorSelected,
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                        DndRpgSectionHeader(
                            title = "CLASS OUTFIT STYLE (12)",
                            trailing = {
                                Text(
                                    text = activeOutfitLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            },
                        )
                        Text(
                            text = "Auto-matches your Class by default — tap any class armor or robes to mix styles.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OUTFIT_STYLES.chunked(3).forEach { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    rowItems.forEach { (id, label) ->
                                        OutfitVisualCard(
                                            styleId = id,
                                            label = label.substringBefore(" "),
                                            selected = state.appearance.outfitStyle.equals(id, ignoreCase = true),
                                            onClick = { viewModel.onOutfitStyleSelected(id) },
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                    repeat(3 - rowItems.size) { Spacer(Modifier.weight(1f)) }
                                }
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
    val soundManager = LocalDndSoundManager.current
    val scrollState = rememberScrollState()
    var subTab by rememberSaveable { mutableIntStateOf(0) } // 0 = Class, 1 = Background
    var visitedBackground by rememberSaveable { mutableStateOf(false) }
    var expandAllBackgrounds by rememberSaveable { mutableStateOf(false) }
    var showCoinDialog by rememberSaveable { mutableStateOf(false) }

    val activeBgCodex = remember(state.background) {
        Dnd2024BackgroundCatalog.find(state.background) ?: Dnd2024BackgroundCatalog.all.first()
    }
    val goldAccent = coinAccentColor(CoinType.GP)

    LaunchedEffect(subTab) {
        if (subTab == 1) visitedBackground = true
        scrollState.scrollTo(0)
    }

    if (showCoinDialog) {
        DndCoinAdjustDialog(
            heroName = state.name.ifBlank { "New Hero" },
            currentPouch = state.coinPouch,
            isDmMode = false,
            onDismiss = { showCoinDialog = false },
            onConfirm = { updated ->
                viewModel.onCoinPouchChanged(updated)
                showCoinDialog = false
            },
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(DndDimens.md),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // 2-PART STEP 2 SUB-TABS (Prevents skipping Origin Background!)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Step2SubTabCard(
                stepLabel = "1. CLASS",
                selectedTitle = state.className.ifBlank { "Pick Class" },
                subtitle = "Hit Die d${state.selectedClassHitDie}",
                iconRes = Dnd2024ClassCatalog.findByName(state.className).iconRes,
                accentColor = MaterialTheme.colorScheme.primary,
                selected = subTab == 0,
                showPulseBadge = false,
                onClick = {
                    soundManager?.play(DndSfx.UI_TAB)
                    subTab = 0
                },
                modifier = Modifier.weight(1f),
            )
            Step2SubTabCard(
                stepLabel = "2. ORIGIN",
                selectedTitle = state.background.ifBlank { "Pick Origin" },
                subtitle = "${state.coinPouch.formattedTotalGp()} · 16 Origins",
                iconRes = activeBgCodex.iconRes,
                accentColor = goldAccent,
                selected = subTab == 1,
                showPulseBadge = !visitedBackground && subTab == 0,
                onClick = {
                    soundManager?.play(DndSfx.UI_TAB)
                    subTab = 1
                },
                modifier = Modifier.weight(1f),
            )
        }

        if (subTab == 0) {
            // ================= SUB-TAB 1: CHOOSE CLASS =================
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                DndRpgSectionHeader(
                    title = "CHOOSE CLASS (12)",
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
                    text = "Tap any class to inspect its combat role, Level 1 features, and update your hero's live outfit & weapon.",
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
                                    onClick = {
                                        soundManager?.play(DndSfx.UI_TAB)
                                        viewModel.onClassSelected(cls)
                                    },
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

                // INTERACTIVE CLASS CODEX CARD (Playstyle & Lore + Level 1 Kit)
                state.selectedClassObj?.let { activeCls ->
                    ClassCodexCard(
                        cls = activeCls,
                        savingThrows = state.classSavingThrows,
                        skillChoiceCountAndPool = state.classSkillChoiceCountAndPool,
                        backgroundSkills = state.backgroundSkills,
                        selectedClassSkills = state.selectedClassSkills,
                        onToggleClassSkill = viewModel::toggleClassSkill,
                    )
                }

                // NEXT STEP BANNER -> DIRECTLY INTO ORIGIN BACKGROUND SUB-TAB
                Surface(
                    onClick = {
                        soundManager?.play(DndSfx.UI_TAB)
                        subTab = 1
                    },
                    color = goldAccent.copy(alpha = if (DndThemeTokens.isDark) 0.16f else 0.14f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.3.dp, goldAccent.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_coin_pouch),
                                contentDescription = null,
                                modifier = Modifier.size(30.dp),
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Next: Choose Origin Background",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "Current: ${activeBgCodex.name} · ${activeBgCodex.fullOriginFeatLabel} · ${state.coinPouch.formattedTotalGp()}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        Surface(
                            color = goldAccent,
                            shape = CircleShape,
                        ) {
                            Text(
                                text = "Open ›",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFF1A1510),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            )
                        }
                    }
                }
            }
        } else {
            // ================= SUB-TAB 2: ORIGIN BACKGROUND & STARTING GOLD =================
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                DndRpgSectionHeader(
                    title = "ORIGIN BACKGROUND (16)",
                    trailing = {
                        Surface(
                            onClick = {
                                soundManager?.play(DndSfx.UI_TAB)
                                expandAllBackgrounds = !expandAllBackgrounds
                            },
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = CircleShape,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        ) {
                            Text(
                                text = if (expandAllBackgrounds) "Compact Shelf" else "View All 16",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    },
                )
                Text(
                    text = "Your hero's past life grants Ability Boosts (+2/+1), a Level 1 Origin Feat, Skills, and Starting Wealth.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                val allCodex = Dnd2024BackgroundCatalog.all
                val srdByIndex = remember(state.srdBackgrounds) {
                    state.srdBackgrounds.associateBy { it.index.lowercase() }
                }

                if (!expandAllBackgrounds) {
                    // Compact 2-Row Horizontal RPG Shelf (keeps "What You Get" Codex visible without endless scrolling!)
                    val pairedColumns = remember(allCodex) { allCodex.chunked(2) }
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        lazyItems(pairedColumns) { colPair ->
                            Column(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.width(156.dp),
                            ) {
                                colPair.forEach { bgCodex ->
                                    val selected = state.background.equals(bgCodex.name, ignoreCase = true)
                                    BackgroundCrestTile(
                                        entry = bgCodex,
                                        selected = selected,
                                        usePureGold = state.usePureGoldPackage,
                                        onClick = {
                                            soundManager?.play(DndSfx.UI_TAB)
                                            val srdObj = srdByIndex[bgCodex.index.lowercase()] ?: bgCodex.toSrdBackground()
                                            viewModel.onBackgroundSelected(srdObj)
                                        },
                                    )
                                }
                            }
                        }
                    }
                    Text(
                        text = "← Swipe to explore all 16 D&D 2024 Origins, or tap \"View All 16\" above →",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                } else {
                    // Expanded 2-Column Grid of all 16 Backgrounds
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        allCodex.chunked(2).forEach { rowPair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                rowPair.forEach { bgCodex ->
                                    val selected = state.background.equals(bgCodex.name, ignoreCase = true)
                                    BackgroundCrestTile(
                                        entry = bgCodex,
                                        selected = selected,
                                        usePureGold = state.usePureGoldPackage,
                                        onClick = {
                                            soundManager?.play(DndSfx.UI_TAB)
                                            val srdObj = srdByIndex[bgCodex.index.lowercase()] ?: bgCodex.toSrdBackground()
                                            viewModel.onBackgroundSelected(srdObj)
                                        },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                if (rowPair.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }

                // INTERACTIVE "WHAT YOU GET" BACKGROUND CODEX + STARTING WEALTH PACKAGE TOGGLE
                BackgroundCodexCard(
                    entry = activeBgCodex,
                    usePureGoldPackage = state.usePureGoldPackage,
                    onTogglePureGold = { usePure ->
                        soundManager?.play(DndSfx.UI_TAB)
                        viewModel.onTogglePureGoldPackage(usePure)
                    },
                )

                // LIVE STARTING COIN POUCH PREVIEW (Editable)
                DndCoinPouchCard(
                    pouch = state.coinPouch,
                    title = "Starting Coin Pouch",
                    subtitle = if (state.usePureGoldPackage) {
                        "Package B · 50 GP Pure Gold"
                    } else {
                        "Package A · ${activeBgCodex.name} Gear + ${activeBgCodex.startingPackGp} GP"
                    },
                    actionLabel = "Edit Coins",
                    editable = true,
                    onOpenEditor = { showCoinDialog = true },
                )
            }
        }
    }
}

@Composable
private fun Step2SubTabCard(
    stepLabel: String,
    selectedTitle: String,
    subtitle: String,
    @DrawableRes iconRes: Int,
    accentColor: Color,
    selected: Boolean,
    showPulseBadge: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        color = if (selected) accentColor.copy(alpha = if (DndThemeTokens.isDark) 0.20f else 0.16f)
        else MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) accentColor else MaterialTheme.colorScheme.outlineVariant,
        ),
        shadowElevation = if (selected) 3.dp else 0.dp,
        modifier = modifier,
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = accentColor.copy(alpha = if (selected) 0.28f else 0.14f),
                    border = BorderStroke(1.dp, accentColor.copy(alpha = if (selected) 0.85f else 0.40f)),
                    modifier = Modifier.size(34.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            painter = painterResource(id = iconRes),
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                        text = stepLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.7.sp,
                        ),
                        color = if (selected) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = selectedTitle,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (showPulseBadge) {
                Surface(
                    color = accentColor,
                    shape = CircleShape,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp),
                ) {
                    Text(
                        text = "NEW",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, fontWeight = FontWeight.Bold),
                        color = Color(0xFF1A1510),
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ClassCodexCard(
    cls: com.dndcompanion.core.data.rules.SrdClass,
    savingThrows: List<String>,
    skillChoiceCountAndPool: Pair<Int, List<String>>,
    backgroundSkills: List<String>,
    selectedClassSkills: List<String>,
    onToggleClassSkill: (String) -> Unit,
) {
    val soundManager = LocalDndSoundManager.current
    val codex = remember(cls.name) { Dnd2024ClassCatalog.findByName(cls.name) }
    val accentColor = Color(codex.accentHex)
    var codexTab by rememberSaveable(cls.index) { mutableIntStateOf(0) } // 0 = Playstyle & Lore, 1 = Level 1 Kit
    var activeFeatureIdx by rememberSaveable(cls.index) { mutableIntStateOf(0) }
    val safeFeatureIdx = if (codex.level1Features.isEmpty()) 0 else activeFeatureIdx.coerceIn(0, codex.level1Features.lastIndex)

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.2.dp, accentColor.copy(alpha = 0.52f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp),
        ) {
            // Portrait + Class Header + Role + Hit Die / Primary pills
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.3.dp, accentColor.copy(alpha = 0.72f)),
                    modifier = Modifier.size(width = 52.dp, height = 62.dp),
                ) {
                    Image(
                        painter = painterResource(id = SrdArtMapper.classCardDrawable(cls.index)),
                        contentDescription = cls.name,
                        contentScale = ContentScale.Crop,
                        alignment = Alignment.TopCenter,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = cls.name,
                            style = DndTextStyles.titleBar,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Surface(
                            color = accentColor.copy(alpha = if (DndThemeTokens.isDark) 0.22f else 0.16f),
                            shape = CircleShape,
                            border = BorderStroke(0.8.dp, accentColor.copy(alpha = 0.55f)),
                        ) {
                            Text(
                                text = "d${cls.hitDie} · ${codex.primaryAbility}",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                color = accentColor,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            painter = painterResource(id = codex.iconRes),
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = "${codex.roleBadge} · ${codex.complexityTag}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            // Mini-Tab Switcher: Playstyle & Lore vs Level 1 Kit
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    listOf("Playstyle & Lore", "Level 1 Kit & Skills").forEachIndexed { idx, label ->
                        val active = codexTab == idx
                        Surface(
                            onClick = {
                                soundManager?.play(DndSfx.UI_TAB)
                                codexTab = idx
                            },
                            color = if (active) accentColor.copy(alpha = if (DndThemeTokens.isDark) 0.26f else 0.20f) else Color.Transparent,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                ),
                                color = if (active) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 7.dp),
                            )
                        }
                    }
                }
            }

            if (codexTab == 0) {
                Text(
                    text = codex.lore,
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Surface(
                    color = accentColor.copy(alpha = if (DndThemeTokens.isDark) 0.12f else 0.08f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(0.9.dp, accentColor.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Text(
                            text = "AT THE TABLE",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.7.sp),
                            color = accentColor,
                        )
                        Text(
                            text = codex.atTheTable,
                            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 17.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    codex.pillars.forEach { pillar ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = CircleShape,
                            border = BorderStroke(0.8.dp, accentColor.copy(alpha = 0.40f)),
                        ) {
                            Text(
                                text = "✦ $pillar",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
                // Compact Training & Saves Strip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ClassTrainingChip("ARMOR", codex.armorTraining, Modifier.weight(1f))
                    ClassTrainingChip(
                        label = "SAVES",
                        value = savingThrows.joinToString(" / ").ifBlank { codex.primaryAbility },
                        modifier = Modifier.weight(0.68f),
                    )
                }
                if (codex.spellcastingTag != null) {
                    Text(
                        text = "Spellcasting: ${codex.spellcastingTag} · Weapons: ${codex.weaponTraining}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    Text(
                        text = "Weapon Training: ${codex.weaponTraining}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                // TAB 2: Tappable Level 1 Features + Class Skills Picker
                if (codex.level1Features.isNotEmpty()) {
                    Text(
                        text = "LEVEL 1 SIGNATURE FEATURES (TAP TO INSPECT)",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, letterSpacing = 0.7.sp),
                        color = accentColor,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        codex.level1Features.forEachIndexed { idx, feat ->
                            val picked = idx == safeFeatureIdx
                            Surface(
                                onClick = {
                                    soundManager?.play(DndSfx.UI_TAB)
                                    activeFeatureIdx = idx
                                },
                                color = if (picked) accentColor.copy(alpha = 0.24f) else MaterialTheme.colorScheme.surfaceContainerHigh,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(
                                    width = if (picked) 1.4.dp else 0.9.dp,
                                    color = if (picked) accentColor else MaterialTheme.colorScheme.outlineVariant,
                                ),
                            ) {
                                Text(
                                    text = feat.name,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (picked) FontWeight.Bold else FontWeight.Medium,
                                    ),
                                    color = if (picked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }
                    val currentFeature = codex.level1Features[safeFeatureIdx]
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(0.9.dp, accentColor.copy(alpha = 0.40f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Text(
                                text = currentFeature.name,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = accentColor,
                            )
                            Text(
                                text = currentFeature.summary,
                                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 17.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                // Inline Class Skill Picker (No hidden veteran accordion required!)
                val (pickCount, pool) = skillChoiceCountAndPool
                if (pool.isNotEmpty()) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    Text(
                        text = "CLASS SKILLS (${selectedClassSkills.size}/$pickCount SELECTED)",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, letterSpacing = 0.7.sp),
                        color = MaterialTheme.colorScheme.primary,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        pool.forEach { sk ->
                            val lockedByBg = sk in backgroundSkills
                            val isPicked = sk in selectedClassSkills || lockedByBg
                            FilterChip(
                                selected = isPicked,
                                enabled = !lockedByBg,
                                onClick = {
                                    soundManager?.play(DndSfx.UI_TAB)
                                    onToggleClassSkill(sk)
                                },
                                label = {
                                    Text(
                                        text = if (lockedByBg) "$sk (Origin)" else sk,
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ClassTrainingChip(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(1.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, letterSpacing = 0.6.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun BackgroundCrestTile(
    entry: BackgroundCodexEntry,
    selected: Boolean,
    usePureGold: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = Color(entry.accentHex)
    val gpShown = if (usePureGold) entry.pureGoldGp else entry.startingPackGp
    Surface(
        onClick = onClick,
        color = if (selected) accent.copy(alpha = if (DndThemeTokens.isDark) 0.22f else 0.16f)
        else MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(13.dp),
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) accent else MaterialTheme.colorScheme.outlineVariant,
        ),
        shadowElevation = if (selected) 3.dp else 0.dp,
        modifier = modifier.height(74.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 9.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = accent.copy(alpha = if (selected) 0.28f else 0.15f),
                border = BorderStroke(1.dp, accent.copy(alpha = if (selected) 0.90f else 0.42f)),
                modifier = Modifier.size(34.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(id = entry.iconRes),
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = entry.name,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = entry.originFeatName,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                    color = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    DndCoinIcon(type = CoinType.GP, size = 12.dp)
                    Text(
                        text = "$gpShown GP",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Bold),
                        color = coinAccentColor(CoinType.GP),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BackgroundCodexCard(
    entry: BackgroundCodexEntry,
    usePureGoldPackage: Boolean,
    onTogglePureGold: (Boolean) -> Unit,
) {
    val accent = Color(entry.accentHex)
    val goldAccent = coinAccentColor(CoinType.GP)

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.52f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = accent.copy(alpha = if (DndThemeTokens.isDark) 0.22f else 0.16f),
                    border = BorderStroke(1.2.dp, accent.copy(alpha = 0.72f)),
                    modifier = Modifier.size(46.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            painter = painterResource(id = entry.iconRes),
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = entry.name,
                            style = DndTextStyles.titleBar,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = CircleShape,
                            border = BorderStroke(0.8.dp, accent.copy(alpha = 0.45f)),
                        ) {
                            Text(
                                text = if (entry.isOfficialSrd521) "SRD 5.2.1" else "2024 Origin",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                                color = accent,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            )
                        }
                    }
                    Text(
                        text = entry.tagline,
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                    )
                }
            }

            // Lore + At The Table
            Text(
                text = entry.lore,
                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "✦ ${entry.atTheTable}",
                style = MaterialTheme.typography.labelSmall.copy(lineHeight = 16.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            // WHAT YOU GET — Bento Breakdown
            Text(
                text = "WHAT YOU GAIN AT LEVEL 1",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp),
                color = MaterialTheme.colorScheme.primary,
            )

            // 1. Origin Feat Highlight Card
            Surface(
                color = accent.copy(alpha = if (DndThemeTokens.isDark) 0.13f else 0.09f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        text = "ORIGIN FEAT · ${entry.fullOriginFeatLabel.uppercase()}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp),
                        color = accent,
                    )
                    Text(
                        text = entry.originFeatSummary,
                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 17.sp),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            // 2. Ability Boosts + Skills & Tool Bento Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.weight(0.46f),
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Text(
                            text = "ABILITY BOOSTS",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, letterSpacing = 0.6.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = entry.abilityScores.joinToString(" · "),
                            style = DndTextStyles.statCompact.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = "Auto +2 / +1 applied",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.weight(0.54f),
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Text(
                            text = "SKILLS & TOOL",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, letterSpacing = 0.6.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = entry.skills.joinToString(", "),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                        )
                        Text(
                            text = "Tool: ${entry.toolProficiency}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            // 3. STARTING WEALTH PACKAGE TOGGLE (D&D 2024 Rule: Option A Pack + X GP vs Option B 50 GP)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "CHOOSE STARTING WEALTH PACKAGE",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp),
                    color = goldAccent,
                )
                Text(
                    text = "D&D 2024 PHB: Every Origin's Option A equals 50 GP total value (Starter Gear + Leftover Gold).",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    // Option A: Starter Pack + X GP
                    Surface(
                        onClick = { onTogglePureGold(false) },
                        color = if (!usePureGoldPackage) goldAccent.copy(alpha = if (DndThemeTokens.isDark) 0.20f else 0.16f)
                        else MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            width = if (!usePureGoldPackage) 2.dp else 1.dp,
                            color = if (!usePureGoldPackage) goldAccent else MaterialTheme.colorScheme.outlineVariant,
                        ),
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                DndCoinIcon(type = CoinType.GP, size = 18.dp)
                                Text(
                                    text = "Pack + ${entry.startingPackGp} GP",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                            Text(
                                text = "Includes ${entry.starterGear.size} origin items & ${entry.startingPackGp} Gold.",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    // Option B: 50 GP Pure Gold
                    Surface(
                        onClick = { onTogglePureGold(true) },
                        color = if (usePureGoldPackage) goldAccent.copy(alpha = if (DndThemeTokens.isDark) 0.20f else 0.16f)
                        else MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            width = if (usePureGoldPackage) 2.dp else 1.dp,
                            color = if (usePureGoldPackage) goldAccent else MaterialTheme.colorScheme.outlineVariant,
                        ),
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_coin_pouch),
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = "${entry.pureGoldGp} GP Flat",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                            Text(
                                text = "Skip origin pack & buy custom gear at the table.",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                // Starter Gear Item Chips Preview (when Option A is active)
                if (!usePureGoldPackage && entry.starterGear.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        entry.starterGear.forEach { gear ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                shape = CircleShape,
                                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                            ) {
                                Text(
                                    text = if (gear.quantity > 1) "${gear.name} ×${gear.quantity}" else gear.name,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HeroWeaponGearTab(
    state: CharacterWizardUiState,
    viewModel: CharacterWizardViewModel,
) {
    val soundManager = LocalDndSoundManager.current
    val scrollState = rememberScrollState()
    var subTab by rememberSaveable { mutableIntStateOf(0) } // 0 = Loadout, 1 = Add Gear, 2 = Spells
    var selectedArmoryCat by rememberSaveable { mutableStateOf("ALL") }
    var selectedPriceFilter by rememberSaveable { mutableStateOf("ALL") } // ALL | AFFORDABLE | UNDER_10 | UNDER_30 | OVER_30
    var armoryLimit by rememberSaveable(selectedArmoryCat, state.equipmentSearch, selectedPriceFilter) { mutableIntStateOf(16) }
    var showGearCoinDialog by rememberSaveable { mutableStateOf(false) }
    var inspectedSrdItem by remember { mutableStateOf<SrdEquipmentItem?>(null) }
    var inspectedBagEntry by remember { mutableStateOf<com.dndcompanion.core.model.EquipmentEntry?>(null) }
    var inspectedSpell by remember { mutableStateOf<SrdSpell?>(null) }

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
        }.sortedWith(compareBy({ it.level }, { it.name }))
    }
    val hasSpellsTab = eligibleStartingSpells.isNotEmpty()
    if (!hasSpellsTab && subTab == 2) subTab = 0

    val (recCantrips, recLevel1) = remember(state.className, state.selectedOriginFeatName) {
        Dnd2024SpellCatalog.recommendedStartingCounts(state.className, state.selectedOriginFeatName)
    }
    val totalRecSpells = (recCantrips + recLevel1).coerceAtLeast(1)

    val allFilteredArmory = remember(state.equipmentSearch, selectedArmoryCat, selectedPriceFilter, state.srdEquipment, state.coinPouch.totalCp) {
        state.srdEquipment.filter { item ->
            val catMatches = selectedArmoryCat == "ALL" ||
                Dnd2024RulesEngine.categorizeEquipment(item.name, "", item).name == selectedArmoryCat
            val textMatches = state.equipmentSearch.isBlank() ||
                item.name.contains(state.equipmentSearch, ignoreCase = true)
            val costCp = Dnd2024SpellCatalog.costToCp(item.cost)
            val priceMatches = when (selectedPriceFilter) {
                "AFFORDABLE" -> costCp <= state.coinPouch.totalCp
                "UNDER_10" -> costCp <= 1000L
                "UNDER_30" -> costCp <= 3000L
                "OVER_30" -> costCp > 3000L
                else -> true
            }
            catMatches && textMatches && priceMatches
        }.sortedWith(
            compareBy<SrdEquipmentItem> {
                val cp = Dnd2024SpellCatalog.costToCp(it.cost)
                when {
                    cp <= state.coinPouch.totalCp -> 0
                    cp <= 3000L -> 1
                    else -> 2
                }
            }.thenBy { Dnd2024SpellCatalog.costToCp(it.cost) }.thenBy { it.name },
        )
    }
    val visibleArmory = remember(allFilteredArmory, armoryLimit) {
        allFilteredArmory.take(armoryLimit)
    }

    val ownedQtyByLowerName = remember(state.equipment) {
        state.equipment.associate { it.name.lowercase().trim() to it.quantity }
    }
    val srdByLowerName = remember(state.srdEquipment) {
        state.srdEquipment.associateBy { it.name.lowercase().trim() }
    }

    LaunchedEffect(subTab) {
        scrollState.scrollTo(0)
    }

    // Modals: Coin Pouch / 3D Item / 3D Spell Orb
    if (showGearCoinDialog) {
        DndCoinAdjustDialog(
            heroName = state.name.ifBlank { "New Hero" },
            currentPouch = state.coinPouch,
            isDmMode = false,
            onDismiss = { showGearCoinDialog = false },
            onConfirm = { updated ->
                viewModel.onCoinPouchChanged(updated)
                showGearCoinDialog = false
            },
        )
    }

    inspectedSrdItem?.let { item ->
        val costCp = Dnd2024SpellCatalog.costToCp(item.cost)
        val costLabel = Dnd2024SpellCatalog.formatSrdCostLabel(item.cost)
        val canAfford = state.sandboxFreeGear || costCp <= state.coinPouch.totalCp
        val qty = ownedQtyByLowerName[item.name.lowercase().trim()] ?: 0
        val cat = item.equipmentCategories.firstOrNull()?.name ?: "Gear"
        val specs = buildList {
            item.damage?.let { add("Damage: ${it.damageDice} ${it.damageType.name}") }
            item.mastery?.let { add("Mastery: ${it.name}") }
            item.armorClass?.let { ac ->
                add(if (ac.dexBonus) "Armor Class: ${ac.base} + DEX" else "Armor Class: ${ac.base}")
            }
            if (item.properties.isNotEmpty()) add("Traits: ${item.properties.joinToString(", ") { it.name }}")
        }.joinToString(" · ")
        val friendlyDesc = Dnd2024RulesEngine.friendlyItemExplanation(item.name)
            .ifBlank { item.description.trim() }
            .ifBlank { "Standard D&D 5e (2024) $cat item." }

        DndEquipmentInspectorDialog(
            name = item.name,
            category = cat,
            costLabel = costLabel,
            weightLabel = item.weight?.let { "Weight: $it lb" } ?: "",
            specs = specs,
            description = friendlyDesc,
            viewerPreset = Dnd2024SpellCatalog.viewerPresetForEquipment(item.name, cat),
            qtyInBag = qty,
            canBuyOrAdd = canAfford,
            buyButtonLabel = if (state.sandboxFreeGear || costCp == 0L) "Add Free" else if (canAfford) "Buy (-$costLabel)" else "Need $costLabel",
            onBuyOrAdd = { viewModel.addSrdEquipmentItem(item) },
            onRemoveOne = if (qty > 0) {
                { viewModel.decrementSrdEquipmentItem(item.name) }
            } else {
                null
            },
            onDismiss = { inspectedSrdItem = null },
        )
    }

    inspectedBagEntry?.let { entry ->
        val matchedSrd = srdByLowerName[entry.name.lowercase().trim()]
        val friendlyDesc = entry.notes.ifBlank {
            Dnd2024RulesEngine.friendlyItemExplanation(entry.name)
        }.ifBlank { "Carried in your hero's starting inventory." }
        DndEquipmentInspectorDialog(
            name = entry.name,
            category = entry.category.ifBlank { "Gear" },
            costLabel = matchedSrd?.cost?.let(Dnd2024SpellCatalog::formatSrdCostLabel) ?: "Starter Gear",
            weightLabel = matchedSrd?.weight?.let { "Weight: $it lb" } ?: "",
            specs = entry.notes,
            description = friendlyDesc,
            viewerPreset = Dnd2024SpellCatalog.viewerPresetForEquipment(entry.name, entry.category),
            qtyInBag = entry.quantity,
            canBuyOrAdd = false,
            buyButtonLabel = "",
            onBuyOrAdd = null,
            onRemoveOne = {
                viewModel.decrementSrdEquipmentItem(entry.name)
                if (entry.quantity <= 1) inspectedBagEntry = null
            },
            onDismiss = { inspectedBagEntry = null },
        )
    }

    inspectedSpell?.let { spell ->
        val picked = spell.name in state.selectedStartingSpells
        DndSpellInspectorDialog(
            spell = spell,
            isPicked = picked,
            onTogglePick = { viewModel.toggleStartingSpell(spell.name) },
            onDismiss = { inspectedSpell = null },
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(DndDimens.md),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // 3 SUB-TABS: Loadout | Add Gear | Spells (shown only for Spellcasters & Magic Initiate per D&D 2024 rules)
        val tabLabels = if (hasSpellsTab) {
            listOf(
                "Loadout (${state.equipment.size})",
                "Add Gear",
                "Spells (${state.selectedStartingSpells.size}/$totalRecSpells)",
            )
        } else {
            listOf(
                "Loadout (${state.equipment.size})",
                "Add Gear",
            )
        }
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            tabLabels.forEachIndexed { idx, label ->
                SegmentedButton(
                    selected = subTab == idx,
                    onClick = {
                        soundManager?.play(DndSfx.UI_TAB)
                        subTab = idx
                    },
                    shape = SegmentedButtonDefaults.itemShape(index = idx, count = tabLabels.size),
                ) {
                    Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }

        when (subTab) {
            0 -> {
                // ================= SUB-TAB 1: LOADOUT, COIN POUCH & VISUAL INVENTORY =================
                val (defaultWeaponName, defaultWeaponSpec, _) = remember(state.className) {
                    com.dndcompanion.core.model.AvatarAppearance.defaultWeaponLabelForClass(state.className)
                }
                val isTwoHandedMain = remember(defaultWeaponName) {
                    Dnd2024RulesEngine.isTwoHandedWeapon(defaultWeaponName)
                }
                val activeOffHandId = remember(state.appearance.equippedUtilityName) {
                    com.dndcompanion.core.model.AvatarAppearance.offHandIdFromItemName(state.appearance.equippedUtilityName)
                }

                // Quick reminder banner for casters who haven't picked spells yet!
                if (hasSpellsTab && state.selectedStartingSpells.isEmpty()) {
                    Surface(
                        onClick = {
                            soundManager?.play(DndSfx.UI_TAB)
                            subTab = 2
                        },
                        color = Color(0xFFA67BFF).copy(alpha = if (DndThemeTokens.isDark) 0.16f else 0.12f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.2.dp, Color(0xFFA67BFF).copy(alpha = 0.65f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_gi_spell_book),
                                    contentDescription = null,
                                    tint = Color(0xFFA67BFF),
                                    modifier = Modifier.size(20.dp),
                                )
                                Column {
                                    Text(
                                        text = "Starting Spells Ready (${state.selectedStartingSpells.size}/$totalRecSpells)",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = "Tap to pick your Cantrips & Level 1 Spells",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            Text(
                                text = "Open ›",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFFA67BFF),
                            )
                        }
                    }
                }

                // 1. MAIN WEAPON — Class Default
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    DndRpgSectionHeader(
                        title = "MAIN WEAPON (CLASS DEFAULT)",
                        trailing = {
                            Text(
                                text = state.className.ifBlank { "Fighter" },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        },
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.50f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                                    modifier = Modifier.size(40.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        V4HybridEquipmentIcon(
                                            weaponIdOrName = defaultWeaponName,
                                            modifier = Modifier.size(32.dp),
                                            fallback = {
                                                Icon(
                                                    painter = painterResource(id = Dnd2024SpellCatalog.rpgIconForEquipment(defaultWeaponName, "Weapon")),
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(20.dp),
                                                )
                                            },
                                        )
                                    }
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = defaultWeaponName,
                                        style = DndTextStyles.titleBar,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = defaultWeaponSpec,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                shape = CircleShape,
                                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                            ) {
                                Text(
                                    text = "Default",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                )
                            }
                        }
                    }
                }

                // 2. SUB-WEAPON / OFF-HAND
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    DndRpgSectionHeader(
                        title = "SUB-WEAPON / OFF-HAND",
                        trailing = {
                            Text(
                                text = "Live 3D Left Hand",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        },
                    )
                    Text(
                        text = if (isTwoHandedMain) {
                            "Your main weapon is Two-Handed — you can still carry a backup Sub-Weapon or Off-Hand item."
                        } else {
                            "Choose what your hero holds in their off-hand. Equipping a Shield immediately grants +2 AC!"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    data class SubWeaponChoice(
                        val id: String,
                        val label: String,
                        val subtitle: String,
                        val itemName: String?,
                        val category: String,
                        @DrawableRes val iconRes: Int,
                    )

                    val subWeaponChoices = remember {
                        listOf(
                            SubWeaponChoice("none", "Free Hand", "No off-hand item", null, "Off-Hand", R.drawable.ic_rpg_slot_empty),
                            SubWeaponChoice("shield", "Shield", "+2 AC · Defensive Guard", "Shield", "Shield", R.drawable.ic_rpg_shield),
                            SubWeaponChoice("dagger", "Off-Hand Dagger", "1d4 Piercing · Light, Finesse", "Dagger", "Weapon", R.drawable.ic_rpg_dagger),
                            SubWeaponChoice("shortsword", "Shortsword", "1d6 Piercing · Light, Finesse", "Shortsword", "Weapon", R.drawable.ic_rpg_sword),
                            SubWeaponChoice("handaxe", "Handaxe", "1d6 Slashing · Light, Thrown", "Handaxe", "Weapon", R.drawable.ic_rpg_axe),
                            SubWeaponChoice("spellbook", "Spellbook", "Arcane Grimoire & Rituals", "Spellbook", "Focus", R.drawable.ic_gi_spell_book),
                            SubWeaponChoice("holy_symbol", "Holy Symbol", "Divine Casting Focus", "Holy Symbol", "Focus", R.drawable.ic_rpg_holy_symbol),
                            SubWeaponChoice("arcane_orb", "Arcane Focus", "Crystal Spellcasting Orb", "Arcane Focus", "Focus", R.drawable.ic_gi_crystal_wand),
                            SubWeaponChoice("lantern", "Hooded Lantern", "Bright 30 ft Dungeon Light", "Hooded Lantern", "Gear", R.drawable.ic_rpg_torch_gear),
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(DndDimens.sm)) {
                        subWeaponChoices.chunked(2).forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
                            ) {
                                rowItems.forEach { sw ->
                                    val selected = activeOffHandId == sw.id
                                    Surface(
                                        onClick = {
                                            soundManager?.play(DndSfx.EQUIP_WEAPON)
                                            viewModel.onSubWeaponSelected(
                                                offHandId = sw.id,
                                                itemName = sw.itemName,
                                                category = sw.category,
                                                notes = sw.subtitle,
                                            )
                                        },
                                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(
                                            width = if (selected) 2.dp else 1.dp,
                                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                        ),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            Icon(
                                                painter = painterResource(id = sw.iconRes),
                                                contentDescription = null,
                                                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(20.dp),
                                            )
                                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                                Text(
                                                    text = sw.label,
                                                    style = MaterialTheme.typography.labelLarge.copy(
                                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                                                    ),
                                                    color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                                Text(
                                                    text = sw.subtitle,
                                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                        }
                                    }
                                }
                                if (rowItems.size == 1) Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                // 3. ARMOR CLASS & RESET KIT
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

                // 4. STARTING COIN POUCH
                DndCoinPouchCard(
                    pouch = state.coinPouch,
                    title = "Starting Coin Pouch",
                    subtitle = if (state.usePureGoldPackage) "50 GP Pure Gold package" else "${state.background.ifBlank { "Origin" }} Starter Pack + Gold",
                    actionLabel = "Edit Coins",
                    editable = true,
                    onOpenEditor = { showGearCoinDialog = true },
                )

                // 5. VISUAL HERO INVENTORY (with RPG Medallion Icons + Tap for 3D Preview)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    DndRpgSectionHeader(
                        title = "HERO INVENTORY (${state.equipment.size})",
                        trailing = {
                            Surface(
                                onClick = {
                                    soundManager?.play(DndSfx.UI_TAB)
                                    subTab = 1
                                },
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = CircleShape,
                            ) {
                                Text(
                                    text = "+ Add Gear",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                )
                            }
                        },
                    )
                    if (state.equipment.isEmpty()) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "Your pack is empty. Open the Add Gear tab to shop with your ${state.coinPouch.formattedTotalGp()}.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(14.dp),
                            )
                        }
                    } else {
                        state.equipment.forEachIndexed { idx, entry ->
                            val iconRes = Dnd2024SpellCatalog.rpgIconForEquipment(entry.name, entry.category)
                            val descLine = entry.notes.ifBlank {
                                Dnd2024RulesEngine.friendlyItemExplanation(entry.name)
                            }.ifBlank { entry.category }
                            val isPurchased = state.purchasedItemRefundsCp[entry.name.lowercase().trim()].orEmpty().isNotEmpty()
                            Surface(
                                onClick = {
                                    soundManager?.play(DndSfx.UI_TAB)
                                    inspectedBagEntry = entry
                                },
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                shape = RoundedCornerShape(13.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 9.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.40f)),
                                        modifier = Modifier.size(38.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                painter = painterResource(id = iconRes),
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(20.dp),
                                            )
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            Text(
                                                text = entry.name,
                                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Surface(
                                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                                shape = CircleShape,
                                            ) {
                                                Text(
                                                    text = "×${entry.quantity}",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Bold),
                                                    color = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                                                )
                                            }
                                            if (isPurchased) {
                                                Surface(
                                                    color = coinAccentColor(CoinType.GP).copy(alpha = 0.16f),
                                                    shape = CircleShape,
                                                ) {
                                                    Text(
                                                        text = "Bought",
                                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                                                        color = coinAccentColor(CoinType.GP),
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = descLine,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    IconButton(
                                        onClick = { viewModel.removeEquipmentItem(idx) },
                                        modifier = Modifier.size(34.dp),
                                    ) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Remove", modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                // ================= SUB-TAB 2: ARMORY SHOP (BUY WITH GOLD OR FREE SANDBOX) =================
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, coinAccentColor(CoinType.GP).copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = if (state.sandboxFreeGear) "FREE SANDBOX MODE" else "STARTING GOLD SHOP",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp),
                                color = MaterialTheme.colorScheme.primary,
                            )
                            DndCoinInlinePill(
                                pouch = state.coinPouch,
                                onClick = { showGearCoinDialog = true },
                            )
                        }
                        Surface(
                            onClick = {
                                soundManager?.play(DndSfx.UI_TAB)
                                viewModel.onToggleSandboxFreeGear(!state.sandboxFreeGear)
                            },
                            color = if (state.sandboxFreeGear) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = CircleShape,
                            border = BorderStroke(
                                1.dp,
                                if (state.sandboxFreeGear) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                            ),
                        ) {
                            Text(
                                text = if (state.sandboxFreeGear) "Free Mode: ON" else "Pay Gold (Tap for Free)",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = if (state.sandboxFreeGear) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }
                    }
                }

                state.shopNotice?.let { notice ->
                    val isError = notice.startsWith("Not enough", ignoreCase = true)
                    Surface(
                        color = if (isError) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.85f)
                        else Color(0xFF2E8B57).copy(alpha = if (DndThemeTokens.isDark) 0.22f else 0.14f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(
                            1.dp,
                            if (isError) MaterialTheme.colorScheme.error else Color(0xFF4CD97B).copy(alpha = 0.65f),
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = notice,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = if (isError) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    DndRpgSectionHeader(
                        title = "ARMORY CATALOG (${allFilteredArmory.size})",
                        trailing = {
                            Text(
                                text = "Tap item for 3D",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        },
                    )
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

                    // Dedicated Price Filter Row (separated from item categories)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        DndCoinIcon(type = CoinType.GP, size = 15.dp)
                        Text(
                            text = "PRICE",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.6.sp,
                            ),
                            color = coinAccentColor(CoinType.GP),
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            val priceOptions = listOf(
                                "ALL" to "Any",
                                "AFFORDABLE" to "Can Afford",
                                "UNDER_10" to "≤ 10 GP",
                                "UNDER_30" to "≤ 30 GP",
                                "OVER_30" to "30+ GP",
                            )
                            lazyItems(priceOptions) { (key, label) ->
                                val active = selectedPriceFilter == key
                                Surface(
                                    onClick = {
                                        soundManager?.play(DndSfx.UI_TAB)
                                        selectedPriceFilter = key
                                    },
                                    color = if (active) {
                                        coinAccentColor(CoinType.GP).copy(alpha = 0.22f)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerHigh
                                    },
                                    shape = CircleShape,
                                    border = BorderStroke(
                                        1.dp,
                                        if (active) coinAccentColor(CoinType.GP) else MaterialTheme.colorScheme.outlineVariant,
                                    ),
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 10.5.sp,
                                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                        ),
                                        color = if (active) coinAccentColor(CoinType.GP) else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    )
                                }
                            }
                        }
                    }
                    if (selectedArmoryCat == RpgItemCategory.WEAPON.name) {
                        Text(
                            text = "Note: Your Main Weapon stays your Class Default — weapons added here are carried as Off-Hand or Backup gear.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    OutlinedTextField(
                        value = state.equipmentSearch,
                        onValueChange = viewModel::onEquipmentSearchChanged,
                        placeholder = { Text("Search Shield, Chain Mail, Potion, Dagger...") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        visibleArmory.forEach { item ->
                            val qty = ownedQtyByLowerName[item.name.lowercase().trim()] ?: 0
                            val costCp = Dnd2024SpellCatalog.costToCp(item.cost)
                            val costLabel = Dnd2024SpellCatalog.formatSrdCostLabel(item.cost)
                            val canAfford = state.sandboxFreeGear || costCp <= state.coinPouch.totalCp
                            val cat = item.equipmentCategories.firstOrNull()?.name ?: "Gear"
                            val iconRes = Dnd2024SpellCatalog.rpgIconForEquipment(item.name, cat)
                            val inlineSpec = buildList {
                                item.damage?.let { add("${it.damageDice} ${it.damageType.name}") }
                                item.armorClass?.let { ac -> add(if (ac.dexBonus) "AC ${ac.base}+DEX" else "AC ${ac.base}") }
                                val friendly = Dnd2024RulesEngine.friendlyItemExplanation(item.name)
                                if (friendly.isNotBlank()) add(friendly)
                            }.joinToString(" · ").ifBlank { cat }

                            Surface(
                                onClick = {
                                    soundManager?.play(DndSfx.UI_TAB)
                                    inspectedSrdItem = item
                                },
                                color = if (qty > 0) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f)
                                else MaterialTheme.colorScheme.surfaceContainer,
                                shape = RoundedCornerShape(13.dp),
                                border = BorderStroke(
                                    width = if (qty > 0) 1.3.dp else 1.dp,
                                    color = if (qty > 0) Color(0xFF4CD97B).copy(alpha = 0.7f) else MaterialTheme.colorScheme.outlineVariant,
                                ),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 9.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                                        modifier = Modifier.size(40.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                painter = painterResource(id = iconRes),
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(21.dp),
                                            )
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            Text(
                                                text = item.name,
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Surface(
                                                color = coinAccentColor(CoinType.GP).copy(alpha = 0.16f),
                                                shape = CircleShape,
                                            ) {
                                                Text(
                                                    text = if (state.sandboxFreeGear) "Free" else costLabel,
                                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                                                    color = coinAccentColor(CoinType.GP),
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                                                )
                                            }
                                            if (qty > 0) {
                                                Surface(
                                                    color = Color(0xFF2E8B57).copy(alpha = 0.25f),
                                                    shape = CircleShape,
                                                ) {
                                                    Text(
                                                        text = "✓ ×$qty",
                                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                                                        color = Color(0xFF4CD97B),
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = inlineSpec,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        if (qty > 0) {
                                            Surface(
                                                onClick = {
                                                    soundManager?.play(DndSfx.UI_TAB)
                                                    viewModel.decrementSrdEquipmentItem(item.name)
                                                },
                                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                                shape = CircleShape,
                                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                                modifier = Modifier.size(32.dp),
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(Icons.Rounded.Remove, contentDescription = "Remove one", modifier = Modifier.size(16.dp))
                                                }
                                            }
                                        }
                                        Surface(
                                            onClick = {
                                                soundManager?.play(DndSfx.UI_CLICK)
                                                viewModel.addSrdEquipmentItem(item)
                                            },
                                            enabled = canAfford,
                                            color = if (canAfford) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                                            shape = RoundedCornerShape(10.dp),
                                        ) {
                                            Text(
                                                text = if (state.sandboxFreeGear || costCp == 0L) "+ Add" else "+ Buy",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = if (canAfford) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (allFilteredArmory.size > visibleArmory.size) {
                            OutlinedButton(
                                onClick = { armoryLimit += 16 },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text("Show More Gear (${allFilteredArmory.size - visibleArmory.size} more)")
                            }
                        }
                    }
                }
            }

            else -> {
                // ================= SUB-TAB 3: STARTING SPELLS GRIMOIRE (3D SPELL ORBS + TACTICAL COPY) =================
                val cantrips = remember(eligibleStartingSpells) { eligibleStartingSpells.filter { it.level == 0 } }
                val level1Spells = remember(eligibleStartingSpells) { eligibleStartingSpells.filter { it.level == 1 } }
                val pickedCantrips = cantrips.count { it.name in state.selectedStartingSpells }
                val pickedLevel1 = level1Spells.count { it.name in state.selectedStartingSpells }

                Surface(
                    color = Color(0xFFA67BFF).copy(alpha = if (DndThemeTokens.isDark) 0.14f else 0.10f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.2.dp, Color(0xFFA67BFF).copy(alpha = 0.50f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "${state.className.ifBlank { "Spellcaster" }.uppercase()} LEVEL 1 GRIMOIRE",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.7.sp),
                            color = Color(0xFFA67BFF),
                        )
                        Text(
                            text = buildString {
                                if (recCantrips > 0) append("Cantrips: $pickedCantrips/$recCantrips")
                                if (recCantrips > 0 && recLevel1 > 0) append("  ·  ")
                                if (recLevel1 > 0) append("Level 1 Spells: $pickedLevel1/$recLevel1")
                            }.ifBlank { "Picked: ${state.selectedStartingSpells.size} spells" },
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Tap any spell card to inspect its 3D Arcane Orb & full rules, or tap Pick to add it.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                @Composable
                fun SpellGrimoireCard(spell: SrdSpell) {
                    val picked = spell.name in state.selectedStartingSpells
                    val school = remember(spell.school.name) { Dnd2024SpellCatalog.schoolMeta(spell.school.name) }
                    val accent = Color(school.accentHex)
                    val summary = remember(spell.name) { Dnd2024SpellCatalog.tacticalSummary(spell) }

                    Surface(
                        onClick = {
                            soundManager?.play(DndSfx.UI_TAB)
                            inspectedSpell = spell
                        },
                        color = if (picked) accent.copy(alpha = if (DndThemeTokens.isDark) 0.20f else 0.14f)
                        else MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            width = if (picked) 1.8.dp else 1.dp,
                            color = if (picked) accent else MaterialTheme.colorScheme.outlineVariant,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = accent.copy(alpha = if (picked) 0.30f else 0.16f),
                                border = BorderStroke(1.dp, accent.copy(alpha = if (picked) 0.90f else 0.45f)),
                                modifier = Modifier.size(38.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        painter = painterResource(id = school.iconRes),
                                        contentDescription = school.label,
                                        tint = accent,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = spell.name,
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "${spell.castingTime.ifBlank { "1 Action" }} · ${spell.range.ifBlank { "Self" }}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                        color = accent,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Text(
                                    text = summary,
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp, lineHeight = 16.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Surface(
                                onClick = {
                                    soundManager?.play(DndSfx.UI_CLICK)
                                    viewModel.toggleStartingSpell(spell.name)
                                },
                                color = if (picked) accent else MaterialTheme.colorScheme.surfaceContainerHigh,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, if (picked) accent else MaterialTheme.colorScheme.outlineVariant),
                            ) {
                                Text(
                                    text = if (picked) "✓ Picked" else "+ Pick",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (picked) Color(0xFF151210) else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                )
                            }
                        }
                    }
                }

                if (cantrips.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        DndRpgSectionHeader(
                            title = "CANTRIPS · AT-WILL (${cantrips.size})",
                            trailing = {
                                Text(
                                    text = "$pickedCantrips picked",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            },
                        )
                        cantrips.forEach { SpellGrimoireCard(it) }
                    }
                }

                if (level1Spells.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        DndRpgSectionHeader(
                            title = "LEVEL 1 SPELLS (${level1Spells.size})",
                            trailing = {
                                Text(
                                    text = "$pickedLevel1 picked",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            },
                        )
                        level1Spells.forEach { SpellGrimoireCard(it) }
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
                        SummaryStatChip("GOLD", state.coinPouch.formattedTotalGp(), Modifier.weight(1.1f))
                    }

                    Text(
                        text = buildString {
                            val mainDefault = com.dndcompanion.core.model.AvatarAppearance.defaultWeaponLabelForClass(state.className).first
                            append("Main: $mainDefault")
                            if (state.appearance.equippedUtilityName.isNotBlank()) {
                                append(" · Sub: ${state.appearance.equippedUtilityName}")
                            }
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
