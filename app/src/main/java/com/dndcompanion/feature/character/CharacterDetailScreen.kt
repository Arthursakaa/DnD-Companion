package com.dndcompanion.feature.character

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material.icons.rounded.ZoomOut
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dndcompanion.R
import com.dndcompanion.core.data.repository.CharacterRepository
import com.dndcompanion.core.data.rules.Dnd2024KitCatalog
import com.dndcompanion.core.data.rules.Dnd2024RulesEngine
import com.dndcompanion.core.data.rules.KitCodexEntry
import com.dndcompanion.core.data.rules.SrdArtMapper
import com.dndcompanion.core.designsystem.BannerSeverity
import com.dndcompanion.core.designsystem.BevelPrimaryButton
import com.dndcompanion.core.designsystem.DndCoinPouchCard
import com.dndcompanion.core.designsystem.DndCompactRpgTopBar
import com.dndcompanion.core.designsystem.DndDimens
import com.dndcompanion.core.designsystem.DndKitInspectorDialog
import com.dndcompanion.core.designsystem.DndPrimaryFantasyPanel
import com.dndcompanion.core.designsystem.DndRpgSectionHeader
import com.dndcompanion.core.designsystem.DndRpgTabSpec
import com.dndcompanion.core.designsystem.DndRpgTabStrip
import com.dndcompanion.core.designsystem.DndTextStyles
import com.dndcompanion.core.designsystem.DndThemeTokens
import com.dndcompanion.core.designsystem.Hero25DStageView
import com.dndcompanion.core.designsystem.StatusFeedbackBanner
import com.dndcompanion.core.model.CharacterProfile
import com.dndcompanion.core.model.EquipmentEntry
import com.dndcompanion.core.model.abilityModifier
import com.dndcompanion.core.model.calculateDnd2024InitiativeBonus
import com.dndcompanion.core.model.calculateDnd2024SkillBonus
import com.dndcompanion.core.model.formatSignedModifier
import com.dndcompanion.core.model.proficiencyBonusForLevel
import kotlinx.coroutines.launch

private data class InspectModalContent(
    val title: String,
    val badge: String,
    val subtitle: String,
    val body: String,
    @DrawableRes val imageRes: Int? = null,
    @DrawableRes val iconRes: Int? = null,
)

/**
 * SCR-G07 — Global Character Detail (Inspect Hero).
 * Interactive RPG Showcase with 3-tier panels, Overview / Stats / Gear tabs,
 * hand-painted item medallions, proficiency badges, and campaign-safe Archive/Delete.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CharacterDetailScreen(
    profile: CharacterProfile,
    characterRepository: CharacterRepository,
    onBack: () -> Unit,
    onEdit: (CharacterProfile) -> Unit,
    onMutatedAndClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    val isDark = DndThemeTokens.isDark
    var linkedCampaignCount by remember(profile.id) { mutableIntStateOf(0) }
    var actionError by remember { mutableStateOf<String?>(null) }
    var showDeleteConfirm by rememberSaveable { mutableStateOf(false) }
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var inspectModal by remember { mutableStateOf<InspectModalContent?>(null) }

    LaunchedEffect(profile.id) {
        characterRepository.countLinkedCampaigns(profile.id).onSuccess { count ->
            linkedCampaignCount = count
        }
    }

    val lineageShort = profile.subspecies.substringAfter(": ", "").ifBlank { profile.subspecies }
    val headerSubtitle = buildString {
        append(profile.species.ifBlank { "Hero" })
        if (lineageShort.isNotBlank()) append(" ($lineageShort)")
        append(" · ${profile.className} · Lv ${profile.baseLevel}")
    }

    Box(modifier = modifier.fillMaxSize()) {
        // Atmospheric Guild Background (consistent with Guild Hall & Hero Library)
        Image(
            painter = painterResource(
                id = if (isDark) R.drawable.bg_home_obsidian else R.drawable.bg_home_vellum,
            ),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (isDark) Color(0xFF0E0D0C).copy(alpha = 0.34f)
                    else Color(0xFFF6EFE2).copy(alpha = 0.20f),
                ),
        )

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            topBar = {
                val bannerRes = SrdArtMapper.stageBackdropDrawable(profile.className, isDark)
                DndCompactRpgTopBar(
                    title = profile.name.ifBlank { "Character Profile" }.uppercase(),
                    subtitle = headerSubtitle,
                    bannerRes = bannerRes,
                    onBack = onBack,
                    backContentDescription = "Back",
                    trailing = {
                        Surface(
                            onClick = { onEdit(profile) },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.90f),
                            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.72f)),
                            modifier = Modifier.size(40.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_gi_quill_ink),
                                    contentDescription = "Edit Character",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    },
                )
            },
        ) { innerPadding ->
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding),
                contentAlignment = Alignment.TopCenter,
            ) {
                val isTablet = maxWidth >= 760.dp
                var zoomMode by rememberSaveable { mutableStateOf("full") }
                var fxSeq by remember { mutableIntStateOf(0) }
                var effectEvent by remember { mutableStateOf<Pair<String, Int>?>(null) }
                val resolvedAppearance = profile.resolvedAvatarAppearance()

                val heroStageCard: @Composable () -> Unit = {
                    DndPrimaryFantasyPanel(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(if (isTablet) 290.dp else 232.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(DndThemeTokens.extendedColors.alcoveBackdrop),
                            ) {
                                Hero25DStageView(
                                    species = profile.species,
                                    subspecies = profile.subspecies,
                                    className = profile.className,
                                    appearance = resolvedAppearance,
                                    zoomMode = zoomMode,
                                    isDark = isDark,
                                    effectEvent = effectEvent,
                                    modifier = Modifier.fillMaxSize(),
                                )
                                // Bottom subtle vignette
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .fillMaxWidth()
                                        .height(32.dp)
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(
                                                    Color.Transparent,
                                                    MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.72f),
                                                ),
                                            ),
                                        ),
                                )
                                // Top-Left Level & Class Crest
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.90f),
                                    shape = CircleShape,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(8.dp),
                                ) {
                                    Text(
                                        text = "LV ${profile.baseLevel} · ${profile.className.uppercase()}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                        ),
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                                // Top-Right Interactive Controls (Flourish VFX + Cycle Zoom)
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(8.dp),
                                ) {
                                    Surface(
                                        onClick = {
                                            fxSeq += 1
                                            effectEvent = "flourish" to fxSeq
                                        },
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.90f),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                                        modifier = Modifier.size(36.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.AutoAwesome,
                                                contentDescription = "Trigger Hero VFX",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    }
                                    Surface(
                                        onClick = {
                                            zoomMode = when (zoomMode) {
                                                "full" -> "face"
                                                "face" -> "weapon"
                                                else -> "full"
                                            }
                                        },
                                        shape = CircleShape,
                                        color = if (zoomMode != "full") {
                                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.92f)
                                        } else {
                                            MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.90f)
                                        },
                                        border = BorderStroke(
                                            1.dp,
                                            if (zoomMode != "full") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                        ),
                                        modifier = Modifier.size(36.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = if (zoomMode == "full") Icons.Rounded.ZoomIn else Icons.Rounded.ZoomOut,
                                                contentDescription = "Cycle Camera Zoom",
                                                tint = if (zoomMode != "full") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    }
                                }
                                // Bottom-Left Subtle Interactive Hint
                                Surface(
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
                                    shape = CircleShape,
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(8.dp),
                                ) {
                                    Text(
                                        text = "Tap for VFX · Drag to tilt",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                    )
                                }
                            }

                            // Hero Name + Scannable Metadata Pills
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = profile.name,
                                    style = DndTextStyles.displayHero,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    HeroIdentityPill(
                                        label = if (lineageShort.isNotBlank()) "${profile.species} ($lineageShort)" else profile.species,
                                        highlighted = true,
                                    )
                                    HeroIdentityPill(
                                        label = if (resolvedAppearance.gender == "female") "Female" else "Male",
                                    )
                                    if (profile.background.isNotBlank()) {
                                        HeroIdentityPill(label = profile.background)
                                    }
                                    if (profile.originFeat.isNotBlank()) {
                                        HeroIdentityPill(label = "Feat: ${profile.originFeat}")
                                    }
                                    if (profile.alignment.isNotBlank()) {
                                        HeroIdentityPill(label = profile.alignment)
                                    }
                                }
                            }

                            BevelPrimaryButton(
                                text = "Customize in Hero Sanctuary",
                                onClick = { onEdit(profile) },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }

                val detailTabs = remember(profile.visibleEquipment.size) {
                    listOf(
                        DndRpgTabSpec("Overview", R.drawable.ic_gi_hooded_figure),
                        DndRpgTabSpec("Stats", R.drawable.ic_gi_dice_twenty_faces_twenty),
                        DndRpgTabSpec("Gear (${profile.visibleEquipment.size})", R.drawable.ic_gi_knapsack),
                    )
                }

                val tabbedDetailsBody: @Composable () -> Unit = {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        DndRpgTabStrip(
                            tabs = detailTabs,
                            selectedIndex = selectedTab,
                            onSelect = { selectedTab = it },
                        )

                        when (selectedTab) {
                            0 -> DetailOverviewTab(
                                profile = profile,
                                onInspect = { inspectModal = it },
                            )
                            1 -> DetailStatsAndProficienciesTab(
                                profile = profile,
                                onInspect = { inspectModal = it },
                            )
                            else -> DetailGearAndSpellsTab(
                                profile = profile,
                                onInspect = { inspectModal = it },
                            )
                        }

                        // Campaign-safe Hero Management Footer (No duplicate Edit button!)
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            DndRpgSectionHeader("HERO MANAGEMENT")
                            if (linkedCampaignCount > 0) {
                                StatusFeedbackBanner(
                                    severity = BannerSeverity.INFO,
                                    message = "Linked to $linkedCampaignCount campaign(s). Permanent delete is disabled to protect campaign history — archive instead.",
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        scope.launch {
                                            characterRepository.archiveCharacter(profile.id).fold(
                                                onSuccess = { onMutatedAndClose() },
                                                onFailure = { actionError = it.message },
                                            )
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = DndDimens.minTouchTarget),
                                ) {
                                    Icon(Icons.Rounded.Archive, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Archive Hero")
                                }
                                if (linkedCampaignCount == 0) {
                                    OutlinedButton(
                                        onClick = { showDeleteConfirm = true },
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.55f)),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = DndDimens.minTouchTarget),
                                    ) {
                                        Icon(
                                            Icons.Rounded.DeleteOutline,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Delete", color = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }

                if (isTablet) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 1060.dp)
                            .padding(DndDimens.lg),
                        horizontalArrangement = Arrangement.spacedBy(DndDimens.lg),
                    ) {
                        Column(
                            modifier = Modifier
                                .width(368.dp)
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(DndDimens.md),
                        ) {
                            actionError?.let { err ->
                                StatusFeedbackBanner(severity = BannerSeverity.ERROR, message = err)
                            }
                            heroStageCard()
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState())
                                .padding(bottom = DndDimens.xl),
                            verticalArrangement = Arrangement.spacedBy(DndDimens.md),
                        ) {
                            tabbedDetailsBody()
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 640.dp)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = DndDimens.md, vertical = DndDimens.md)
                            .padding(bottom = DndDimens.xl),
                        verticalArrangement = Arrangement.spacedBy(18.dp),
                    ) {
                        actionError?.let { err ->
                            StatusFeedbackBanner(severity = BannerSeverity.ERROR, message = err)
                        }
                        heroStageCard()
                        tabbedDetailsBody()
                    }
                }
            }
        }
    }

    // INTERACTIVE INSPECT BOTTOM SHEET (For Stats, Skills, Equipment, Spells)
    inspectModal?.let { modal ->
        ModalBottomSheet(
            onDismissRequest = { inspectModal = null },
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (modal.imageRes != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isDark) Color(0xFF14110F) else MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)),
                            modifier = Modifier.size(54.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(6.dp)) {
                                Image(
                                    painter = painterResource(id = modal.imageRes),
                                    contentDescription = modal.title,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                        }
                    } else if (modal.iconRes != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)),
                            modifier = Modifier.size(48.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource(id = modal.iconRes),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                        }
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = modal.badge.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp,
                            ),
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = modal.title,
                            style = DndTextStyles.displayHero,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        if (modal.subtitle.isNotBlank()) {
                            Text(
                                text = modal.subtitle,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = modal.body,
                        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(14.dp),
                    )
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Character?") },
            text = { Text("Permanently remove ${profile.name} from your global Character Library?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        scope.launch {
                            characterRepository.deleteCharacter(profile.id).fold(
                                onSuccess = { onMutatedAndClose() },
                                onFailure = { actionError = it.message },
                            )
                        }
                    },
                ) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DetailOverviewTab(
    profile: CharacterProfile,
    onInspect: (InspectModalContent) -> Unit,
) {
    val isDark = DndThemeTokens.isDark
    val panelBorder = detailBevelBorder()
    var inspectedKitPair by remember { mutableStateOf<Pair<EquipmentEntry, KitCodexEntry>?>(null) }

    inspectedKitPair?.let { (kitItem, kitCodex) ->
        DndKitInspectorDialog(
            kit = kitCodex,
            item = kitItem,
            profile = profile,
            level = profile.baseLevel,
            allowCampaignActions = false,
            onDismiss = { inspectedKitPair = null },
        )
    }
    val initBonus = calculateDnd2024InitiativeBonus(profile.dexterity, profile.baseLevel, profile.originFeat)
    val profBonus = proficiencyBonusForLevel(profile.baseLevel)
    val passivePerc = 10 + calculateDnd2024SkillBonus(
        abilityScore = profile.wisdom,
        level = profile.baseLevel,
        isProficient = profile.skillProficiencies.any { it.equals("Perception", ignoreCase = true) },
    )

    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        // 1. TACTICAL COMBAT READINESS
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            DndRpgSectionHeader(
                title = "COMBAT READINESS",
                trailing = {
                    Text(
                        text = "Tap any stat",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
            )
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, panelBorder),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        DetailStatTile(
                            iconRes = R.drawable.ic_gi_heart_beats,
                            label = "MAX HP",
                            value = "${profile.baseMaxHp}",
                            accent = DndThemeTokens.extendedColors.hpHealthy,
                            onClick = {
                                onInspect(
                                    InspectModalContent(
                                        title = "Max Hit Points: ${profile.baseMaxHp}",
                                        badge = "Base Vitality",
                                        subtitle = "Hit Die ${profile.hitDice} · CON ${formatSignedModifier(abilityModifier(profile.constitution))}",
                                        body = "Your global character's base maximum HP at Level ${profile.baseLevel}. Inside a campaign, current HP and Temporary HP are tracked independently by your DM.",
                                        iconRes = R.drawable.ic_gi_heart_beats,
                                    ),
                                )
                            },
                            modifier = Modifier.weight(1f),
                        )
                        DetailStatTile(
                            iconRes = R.drawable.ic_gi_shield,
                            label = "BASE AC",
                            value = "${profile.baseAc}",
                            accent = MaterialTheme.colorScheme.primary,
                            onClick = {
                                onInspect(
                                    InspectModalContent(
                                        title = "Armor Class: ${profile.baseAc}",
                                        badge = "Defense",
                                        subtitle = "DEX ${formatSignedModifier(abilityModifier(profile.dexterity))}",
                                        body = "Calculated automatically from your equipped armor, shield, class unarmored defense, and Dexterity modifier under D&D 2024 rules.",
                                        iconRes = R.drawable.ic_gi_shield,
                                    ),
                                )
                            },
                            modifier = Modifier.weight(1f),
                        )
                        DetailStatTile(
                            iconRes = R.drawable.ic_gi_lightning_trio,
                            label = "INITIATIVE",
                            value = formatSignedModifier(initBonus),
                            accent = MaterialTheme.colorScheme.secondary,
                            onClick = {
                                onInspect(
                                    InspectModalContent(
                                        title = "Initiative: ${formatSignedModifier(initBonus)}",
                                        badge = "Turn Order",
                                        subtitle = if (profile.originFeat.equals("Alert", ignoreCase = true)) "Includes Alert (+PB)" else "DEX Modifier",
                                        body = "Added to your d20 roll at the start of combat to determine turn order.",
                                        iconRes = R.drawable.ic_gi_lightning_trio,
                                    ),
                                )
                            },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        DetailMiniCell(
                            iconRes = R.drawable.ic_gi_boots,
                            label = "Speed",
                            value = "${profile.speedFt} ft",
                            modifier = Modifier.weight(1f),
                        )
                        DetailMiniCell(
                            iconRes = R.drawable.ic_gi_laurel_crown,
                            label = "Proficiency",
                            value = formatSignedModifier(profBonus),
                            modifier = Modifier.weight(1f),
                        )
                        DetailMiniCell(
                            iconRes = R.drawable.ic_gi_eye_target,
                            label = "Passive",
                            value = "$passivePerc",
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        // 2. ORIGIN, LORE & BACKSTORY
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            DndRpgSectionHeader("ORIGIN & CHRONICLE")
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, panelBorder),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (isDark) 0.45f else 0.65f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                            modifier = Modifier.size(40.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_gi_scroll_unfurled),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "ORIGIN BACKGROUND",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.5.sp,
                                    letterSpacing = 0.7.sp,
                                ),
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = profile.background.ifBlank { "Wanderer" },
                                style = DndTextStyles.titleBar,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        if (profile.originFeat.isNotBlank()) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                                shape = CircleShape,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_gi_diamonds),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(12.dp),
                                    )
                                    Text(
                                        text = profile.originFeat,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = if (profile.backstory.isNotBlank()) {
                            profile.backstory
                        } else if (profile.background.isNotBlank()) {
                            Dnd2024RulesEngine.backgroundLoreSummary(profile.background)
                        } else {
                            "No personal backstory written yet. Tap Customize in Hero Sanctuary to add lore notes."
                        },
                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DetailStatsAndProficienciesTab(
    profile: CharacterProfile,
    onInspect: (InspectModalContent) -> Unit,
) {
    val isDark = DndThemeTokens.isDark
    val panelBorder = detailBevelBorder()
    var inspectedKitPair by remember { mutableStateOf<Pair<EquipmentEntry, KitCodexEntry>?>(null) }

    inspectedKitPair?.let { (kitItem, kitCodex) ->
        DndKitInspectorDialog(
            kit = kitCodex,
            item = kitItem,
            profile = profile,
            level = profile.baseLevel,
            allowCampaignActions = false,
            onDismiss = { inspectedKitPair = null },
        )
    }
    val scores = listOf(
        Triple("STR", "Strength", profile.strength),
        Triple("DEX", "Dexterity", profile.dexterity),
        Triple("CON", "Constitution", profile.constitution),
        Triple("INT", "Intelligence", profile.intelligence),
        Triple("WIS", "Wisdom", profile.wisdom),
        Triple("CHA", "Charisma", profile.charisma),
    )

    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        // 1. ABILITY SCORES WITH SAVE PROFICIENCY HIGHLIGHTS
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            DndRpgSectionHeader(
                title = "ABILITY SCORES & SAVES",
                trailing = {
                    Text(
                        text = "● = Save Prof.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                },
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                scores.chunked(3).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        rowItems.forEach { (abbr, fullName, score) ->
                            val isSaveProf = profile.savingThrowProficiencies.any { it.equals(abbr, ignoreCase = true) }
                            val saveBonus = calculateDnd2024SkillBonus(score, profile.baseLevel, isSaveProf)
                            Surface(
                                onClick = {
                                    onInspect(
                                        InspectModalContent(
                                            title = "$fullName ($abbr)",
                                            badge = if (isSaveProf) "Saving Throw Proficient" else "Ability Score",
                                            subtitle = "Score $score · Modifier ${formatSignedModifier(abilityModifier(score))} · Save ${formatSignedModifier(saveBonus)}",
                                            body = abilityDescription(abbr),
                                            iconRes = R.drawable.ic_gi_dice_twenty_faces_twenty,
                                        ),
                                    )
                                },
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(
                                    width = if (isSaveProf) 1.4.dp else 1.dp,
                                    brush = if (isSaveProf) {
                                        Brush.verticalGradient(
                                            listOf(
                                                MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                                                MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                                            ),
                                        )
                                    } else {
                                        panelBorder
                                    },
                                ),
                                shadowElevation = 2.dp,
                                modifier = Modifier.weight(1f),
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(
                                        text = abbr,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.8.sp,
                                        ),
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    Text(
                                        text = formatSignedModifier(abilityModifier(score)),
                                        style = DndTextStyles.statValue.copy(fontSize = 22.sp, fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Surface(
                                        color = if (isDark) Color(0xFF14110F) else MaterialTheme.colorScheme.surfaceContainerHigh,
                                        shape = CircleShape,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
                                    ) {
                                        Text(
                                            text = "$score",
                                            style = DndTextStyles.statCompact.copy(fontSize = 11.sp),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 1.dp),
                                        )
                                    }
                                    Text(
                                        text = (if (isSaveProf) "● " else "○ ") + "Save ${formatSignedModifier(saveBonus)}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 10.sp,
                                            fontWeight = if (isSaveProf) FontWeight.SemiBold else FontWeight.Normal,
                                        ),
                                        color = if (isSaveProf) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. VISUAL PROFICIENCIES PANEL (Saving Throw Shields, Skill Chips, Tool & Language Badges)
        if (profile.savingThrowProficiencies.isNotEmpty() ||
            profile.skillProficiencies.isNotEmpty() ||
            profile.toolProficiencies.isNotEmpty() ||
            profile.languages.isNotEmpty()
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                DndRpgSectionHeader("PROFICIENCIES & MASTERY")
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, panelBorder),
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        if (profile.savingThrowProficiencies.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "SAVING THROW MASTERY",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 9.5.sp,
                                        letterSpacing = 0.7.sp,
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    profile.savingThrowProficiencies.forEach { abbr ->
                                        val clean = abbr.uppercase().take(3)
                                        val bonus = calculateDnd2024SkillBonus(
                                            profile.abilityScoreByAbbr(clean),
                                            profile.baseLevel,
                                            isProficient = true,
                                        )
                                        Surface(
                                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (isDark) 0.50f else 0.72f),
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)),
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            ) {
                                                Icon(
                                                    painter = painterResource(id = R.drawable.ic_gi_magic_shield),
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(15.dp),
                                                )
                                                Text(
                                                    text = "$clean ${formatSignedModifier(bonus)}",
                                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (profile.skillProficiencies.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "TRAINED SKILLS (${profile.skillProficiencies.size})",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 9.5.sp,
                                        letterSpacing = 0.7.sp,
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    profile.skillProficiencies.forEach { skillName ->
                                        val statAbbr = skillAbilityAbbr(skillName)
                                        val bonus = calculateDnd2024SkillBonus(
                                            profile.abilityScoreByAbbr(statAbbr),
                                            profile.baseLevel,
                                            isProficient = true,
                                        )
                                        Surface(
                                            onClick = {
                                                onInspect(
                                                    InspectModalContent(
                                                        title = skillName,
                                                        badge = "Proficient Skill · $statAbbr",
                                                        subtitle = "Total Bonus ${formatSignedModifier(bonus)} (includes Proficiency ${formatSignedModifier(proficiencyBonusForLevel(profile.baseLevel))})",
                                                        body = "Add ${formatSignedModifier(bonus)} to your d20 check whenever your DM calls for a $skillName ($statAbbr) check.",
                                                        iconRes = R.drawable.ic_gi_eye_target,
                                                    ),
                                                )
                                            },
                                            color = if (isDark) Color(0xFF181512) else MaterialTheme.colorScheme.surfaceContainerHigh,
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            ) {
                                                Icon(
                                                    painter = painterResource(id = R.drawable.ic_gi_sparkles),
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(13.dp),
                                                )
                                                Text(
                                                    text = skillName,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                )
                                                Text(
                                                    text = formatSignedModifier(bonus),
                                                    style = DndTextStyles.statCompact.copy(
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                    ),
                                                    color = MaterialTheme.colorScheme.primary,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (profile.toolProficiencies.isNotEmpty() || profile.languages.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "TOOLS & LANGUAGES",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 9.5.sp,
                                        letterSpacing = 0.7.sp,
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    profile.toolProficiencies.forEach { tool ->
                                        ProficiencyIconChip(
                                            iconRes = R.drawable.ic_gi_anvil,
                                            label = tool,
                                        )
                                    }
                                    profile.languages.forEach { lang ->
                                        ProficiencyIconChip(
                                            iconRes = R.drawable.ic_gi_open_book,
                                            label = lang,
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
}

@Composable
private fun DetailGearAndSpellsTab(
    profile: CharacterProfile,
    onInspect: (InspectModalContent) -> Unit,
) {
    val isDark = DndThemeTokens.isDark
    val panelBorder = detailBevelBorder()
    var inspectedKitPair by remember { mutableStateOf<Pair<EquipmentEntry, KitCodexEntry>?>(null) }

    inspectedKitPair?.let { (kitItem, kitCodex) ->
        DndKitInspectorDialog(
            kit = kitCodex,
            item = kitItem,
            profile = profile,
            level = profile.baseLevel,
            allowCampaignActions = false,
            onDismiss = { inspectedKitPair = null },
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        // 0. STARTING COIN POUCH (Base Profile Wealth)
        DndCoinPouchCard(
            pouch = profile.coinPouch,
            title = "Starting Coin Pouch",
            subtitle = "Base profile wealth (campaigns track coins separately)",
            editable = false,
        )

        // 1. BASE EQUIPMENT WITH HAND-PAINTED RPG ITEM MEDALLIONS
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            DndRpgSectionHeader(
                title = "BASE EQUIPMENT",
                trailing = {
                    Text(
                        text = "${profile.visibleEquipment.size} items · Tap to inspect",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
            )
            if (profile.visibleEquipment.isEmpty()) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, panelBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_gi_knapsack),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp),
                        )
                        Text(
                            text = "No base equipment carried yet.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    profile.visibleEquipment.forEach { item: EquipmentEntry ->
                        val itemArtRes = resolveDetailItemArt(item.name, item.category)
                        val friendlyNote = item.notes.ifBlank {
                            Dnd2024RulesEngine.friendlyItemExplanation(item.name)
                        }
                        val kitMatch = Dnd2024KitCatalog.find(item.name, item.category)
                        Surface(
                            onClick = {
                                if (kitMatch != null) {
                                    inspectedKitPair = item to kitMatch
                                } else {
                                    onInspect(
                                        InspectModalContent(
                                            title = item.name,
                                            badge = item.category.ifBlank { "Base Equipment" },
                                            subtitle = "Quantity ×${item.quantity}",
                                            body = friendlyNote.ifBlank { "Starting equipment carried by ${profile.name}." },
                                            imageRes = itemArtRes,
                                        ),
                                    )
                                }
                            },
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, panelBorder),
                            shadowElevation = 2.dp,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(11.dp),
                                    color = if (isDark) Color(0xFF14110F) else MaterialTheme.colorScheme.surfaceContainerHigh,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                                    modifier = Modifier.size(44.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(5.dp)) {
                                        Image(
                                            painter = painterResource(id = itemArtRes),
                                            contentDescription = item.name,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier.fillMaxSize(),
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
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false),
                                        )
                                        Surface(
                                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                            shape = CircleShape,
                                        ) {
                                            Text(
                                                text = "×${item.quantity}",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                ),
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.dp),
                                            )
                                        }
                                    }
                                    if (friendlyNote.isNotBlank()) {
                                        Text(
                                            text = friendlyNote,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                                Text(
                                    text = "›",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. PREPARED SPELLS (If Caster)
        if (profile.preparedSpells.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                DndRpgSectionHeader(
                    title = "STARTING SPELLS",
                    trailing = {
                        Text(
                            text = "${profile.preparedSpells.size} known",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    },
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    profile.preparedSpells.forEach { spellName ->
                        Surface(
                            onClick = {
                                onInspect(
                                    InspectModalContent(
                                        title = spellName,
                                        badge = "Prepared Spell",
                                        subtitle = "${profile.className} · Base Lv ${profile.baseLevel}",
                                        body = "This spell is prepared in ${profile.name}'s base profile and will be available automatically inside any campaign.",
                                        iconRes = R.drawable.ic_gi_spell_book,
                                    ),
                                )
                            },
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, panelBorder),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                                    modifier = Modifier.size(36.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.ic_gi_spell_book),
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                                Text(
                                    text = spellName,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    text = "›",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun detailBevelBorder(): Brush {
    val isDark = DndThemeTokens.isDark
    return Brush.verticalGradient(
        if (isDark) {
            listOf(
                MaterialTheme.colorScheme.primary.copy(alpha = 0.42f),
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f),
                Color(0xFF0A0908).copy(alpha = 0.85f),
            )
        } else {
            listOf(
                Color(0xFFD6B36A).copy(alpha = 0.72f),
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.85f),
                Color(0xFF9C7B3C).copy(alpha = 0.48f),
            )
        },
    )
}

@Composable
private fun HeroIdentityPill(
    label: String,
    highlighted: Boolean = false,
) {
    Surface(
        color = if (highlighted) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        },
        shape = CircleShape,
        border = BorderStroke(
            1.dp,
            if (highlighted) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (highlighted) FontWeight.Bold else FontWeight.Medium,
            ),
            color = if (highlighted) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
            maxLines = 1,
        )
    }
}

@Composable
private fun DetailStatTile(
    @DrawableRes iconRes: Int,
    label: String,
    value: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = DndThemeTokens.isDark
    Surface(
        onClick = onClick,
        color = if (isDark) Color(0xFF14110F) else MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.85f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = value,
                style = DndTextStyles.statValue.copy(fontSize = 19.sp, fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, letterSpacing = 0.5.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun DetailMiniCell(
    @DrawableRes iconRes: Int,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    val isDark = DndThemeTokens.isDark
    Surface(
        color = if (isDark) Color(0xFF181512) else MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                    modifier = Modifier.size(12.dp),
                )
                Text(
                    text = value,
                    style = DndTextStyles.statCompact.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun ProficiencyIconChip(
    @DrawableRes iconRes: Int,
    label: String,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = CircleShape,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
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
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
        }
    }
}

@DrawableRes
private fun resolveDetailItemArt(name: String, category: String): Int {
    val n = name.lowercase().trim()
    val c = category.lowercase().trim()
    return when {
        "dagger" in n -> R.drawable.ic_rpg_dagger
        "bow" in n || "arrow" in n -> R.drawable.ic_rpg_bow
        "axe" in n -> R.drawable.ic_rpg_axe
        "mace" in n || "hammer" in n -> R.drawable.ic_rpg_mace
        "holy symbol" in n || "amulet" in n || "pendant" in n -> R.drawable.ic_rpg_holy_symbol
        "staff" in n || "wand" in n || "focus" in n -> R.drawable.ic_rpg_staff
        "sword" in n || "rapier" in n || "scimitar" in n -> R.drawable.ic_rpg_sword
        "shield" in n || "shield" in c -> R.drawable.ic_rpg_shield
        "armor" in n || "mail" in n || "shirt" in n || "leather" in n || "plate" in n || "armor" in c -> R.drawable.ic_rpg_armor
        "potion" in n || "elixir" in n -> R.drawable.ic_rpg_potion
        "thieves" in n || "lockpick" in n || "crowbar" in n -> R.drawable.ic_rpg_thieves_tools
        "herbal" in n || "alchemist" in n || "healer" in n -> R.drawable.ic_rpg_herbalism
        "lute" in n || "flute" in n || "drum" in n -> R.drawable.ic_rpg_instrument
        "cloak" in n || "mantle" in n || "ring" in n -> R.drawable.ic_rpg_cloak_accessory
        "explorer" in n || "dungeoneer" in n || "torch" in n || "rope" in n -> R.drawable.ic_rpg_torch_gear
        else -> R.drawable.ic_rpg_pack
    }
}

private fun skillAbilityAbbr(skillName: String): String = when (skillName.lowercase().trim()) {
    "athletics" -> "STR"
    "acrobatics", "sleight of hand", "stealth" -> "DEX"
    "arcana", "history", "investigation", "nature", "religion" -> "INT"
    "animal handling", "insight", "medicine", "perception", "survival" -> "WIS"
    "deception", "intimidation", "performance", "persuasion" -> "CHA"
    else -> "DEX"
}

private fun abilityDescription(abbr: String): String = when (abbr.uppercase()) {
    "STR" -> "Measures physical power, athletic feats, melee weapon strikes, and carrying capacity."
    "DEX" -> "Measures agility, reflexes, balance, stealth, ranged attacks, Initiative, and Armor Class."
    "CON" -> "Measures health, stamina, Hit Points, and concentration checks when taking damage."
    "INT" -> "Measures analytical acuity, arcane study, investigation, history, and recall."
    "WIS" -> "Measures perception, intuition, insight, survival, and divine/primal spellcasting."
    "CHA" -> "Measures force of personality, persuasion, deception, intimidation, and innate magic."
    else -> "Core D&D 2024 ability score."
}
