package com.dndcompanion.feature.character

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material.icons.rounded.ZoomOut
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.CircleShape
import com.dndcompanion.R
import com.dndcompanion.core.data.repository.CharacterRepository
import com.dndcompanion.core.data.rules.SrdArtMapper
import com.dndcompanion.core.designsystem.BannerSeverity
import com.dndcompanion.core.designsystem.BevelPrimaryButton
import com.dndcompanion.core.designsystem.DndCompactRpgTopBar
import com.dndcompanion.core.designsystem.DndDimens
import com.dndcompanion.core.designsystem.DndSectionHeader
import com.dndcompanion.core.designsystem.DndTextStyles
import com.dndcompanion.core.designsystem.DndThemeTokens
import com.dndcompanion.core.designsystem.Hero25DStageView
import com.dndcompanion.core.designsystem.StatusFeedbackBanner
import com.dndcompanion.core.model.CharacterProfile
import com.dndcompanion.core.model.abilityModifier
import com.dndcompanion.core.model.calculateDnd2024InitiativeBonus
import com.dndcompanion.core.model.formatSignedModifier
import com.dndcompanion.core.model.proficiencyBonusForLevel
import com.dndcompanion.core.model.formatSignedModifier
import com.dndcompanion.core.model.proficiencyBonusForLevel
import kotlinx.coroutines.launch

/**
 * SCR-G07 — Global Character Detail.
 * Safeguards permanent deletion when linked to campaigns (offers Archive instead).
 */
@OptIn(ExperimentalMaterial3Api::class)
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
    var linkedCampaignCount by remember(profile.id) { mutableIntStateOf(0) }
    var actionError by remember { mutableStateOf<String?>(null) }
    var showDeleteConfirm by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(profile.id) {
        characterRepository.countLinkedCampaigns(profile.id).onSuccess { count ->
            linkedCampaignCount = count
        }
    }

    val artRes = SrdArtMapper.portraitForPreset(
        presetId = profile.avatarPresetId,
        speciesFallback = profile.species,
        classFallback = profile.className,
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            val isDark = DndThemeTokens.isDark
            val bannerRes = SrdArtMapper.stageBackdropDrawable(profile.className, isDark)
            DndCompactRpgTopBar(
                title = profile.name.ifBlank { "Character Profile" }.uppercase(),
                subtitle = "${profile.subspecies.ifBlank { profile.species }} ${profile.className} · Base Lv ${profile.baseLevel}",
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
            val resolvedAppearance = profile.resolvedAvatarAppearance()

            val heroStageCard: @Composable () -> Unit = {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = MaterialTheme.shapes.large,
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(if (isTablet) 300.dp else 236.dp),
                        ) {
                            Hero25DStageView(
                                species = profile.species,
                                subspecies = profile.subspecies,
                                className = profile.className,
                                appearance = resolvedAppearance,
                                zoomMode = zoomMode,
                                modifier = Modifier.fillMaxSize(),
                            )
                            Surface(
                                onClick = { zoomMode = if (zoomMode == "face") "full" else "face" },
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.88f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(DndDimens.sm),
                            ) {
                                Icon(
                                    imageVector = if (zoomMode == "face") Icons.Rounded.ZoomOut else Icons.Rounded.ZoomIn,
                                    contentDescription = "Toggle Zoom",
                                    modifier = Modifier
                                        .padding(8.dp)
                                        .size(20.dp),
                                )
                            }
                        }
                        Column(
                            modifier = Modifier.padding(DndDimens.md),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(profile.name, style = DndTextStyles.displayHero)
                            val speciesLine = profile.subspecies.ifBlank { profile.species }
                            Text(
                                text = "$speciesLine · ${if (resolvedAppearance.gender == "female") "Female" else "Male"} · ${profile.className} · Base Lv ${profile.baseLevel}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            val originSubtitle = listOfNotNull(
                                profile.background.takeIf { it.isNotBlank() }?.let { "Origin: $it" },
                                profile.originFeat.takeIf { it.isNotBlank() }?.let { "Feat: $it" },
                                profile.alignment.takeIf { it.isNotBlank() },
                            ).joinToString(" · ")
                            if (originSubtitle.isNotBlank()) {
                                Text(
                                    text = originSubtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            BevelPrimaryButton(
                                text = "Customize in Hero Sanctuary",
                                onClick = { onEdit(profile) },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }

            if (isTablet) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 1040.dp)
                        .padding(DndDimens.lg),
                    horizontalArrangement = Arrangement.spacedBy(DndDimens.lg),
                ) {
                    Column(
                        modifier = Modifier
                            .width(360.dp)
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
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(DndDimens.md),
                    ) {
                        CharacterDetailStatsBody(
                            profile = profile,
                            linkedCampaignCount = linkedCampaignCount,
                            onEdit = { onEdit(profile) },
                            onArchive = {
                                scope.launch {
                                    characterRepository.archiveCharacter(profile.id).fold(
                                        onSuccess = { onMutatedAndClose() },
                                        onFailure = { actionError = it.message },
                                    )
                                }
                            },
                            onRequestDelete = { showDeleteConfirm = true },
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 640.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(DndDimens.lg),
                    verticalArrangement = Arrangement.spacedBy(DndDimens.md),
                ) {
                    actionError?.let { err ->
                        StatusFeedbackBanner(severity = BannerSeverity.ERROR, message = err)
                    }
                    heroStageCard()
                    CharacterDetailStatsBody(
                        profile = profile,
                        linkedCampaignCount = linkedCampaignCount,
                        onEdit = { onEdit(profile) },
                        onArchive = {
                            scope.launch {
                                characterRepository.archiveCharacter(profile.id).fold(
                                    onSuccess = { onMutatedAndClose() },
                                    onFailure = { actionError = it.message },
                                )
                            }
                        },
                        onRequestDelete = { showDeleteConfirm = true },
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

@Composable
private fun CharacterDetailStatsBody(
    profile: CharacterProfile,
    linkedCampaignCount: Int,
    onEdit: () -> Unit,
    onArchive: () -> Unit,
    onRequestDelete: () -> Unit,
) {

            DndSectionHeader("BASE COMBAT READINESS")
            val initBonus = calculateDnd2024InitiativeBonus(profile.dexterity, profile.baseLevel, profile.originFeat)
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
                    DetailMetric("Max HP", "${profile.baseMaxHp}")
                    DetailMetric("Base AC", "${profile.baseAc}")
                    DetailMetric("Init", formatSignedModifier(initBonus))
                    DetailMetric("Speed", "${profile.speedFt} ft.")
                    DetailMetric("Prof", formatSignedModifier(proficiencyBonusForLevel(profile.baseLevel)))
                }
            }

            DndSectionHeader("ABILITY SCORES")
            val scores = listOf(
                "STR" to profile.strength,
                "DEX" to profile.dexterity,
                "CON" to profile.constitution,
                "INT" to profile.intelligence,
                "WIS" to profile.wisdom,
                "CHA" to profile.charisma,
            )
            scores.chunked(3).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
                ) {
                    rowItems.forEach { (abbr, score) ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            shape = MaterialTheme.shapes.small,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.weight(1f),
                        ) {
                            Column(
                                modifier = Modifier.padding(DndDimens.md),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(abbr, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                Text(formatSignedModifier(abilityModifier(score)), style = DndTextStyles.statValue)
                                Text("$score", style = DndTextStyles.statCompact, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            if (profile.savingThrowProficiencies.isNotEmpty() ||
                profile.skillProficiencies.isNotEmpty() ||
                profile.toolProficiencies.isNotEmpty()
            ) {
                DndSectionHeader("SAVING THROWS & PROFICIENCIES")
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(DndDimens.md),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        if (profile.savingThrowProficiencies.isNotEmpty()) {
                            Text(
                                text = "Saving Throws: ${profile.savingThrowProficiencies.joinToString(", ")}",
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                        if (profile.skillProficiencies.isNotEmpty()) {
                            Text(
                                text = "Skills: ${profile.skillProficiencies.joinToString(", ")}",
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                        if (profile.toolProficiencies.isNotEmpty()) {
                            Text(
                                text = "Tools: ${profile.toolProficiencies.joinToString(", ")}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (profile.languages.isNotEmpty()) {
                            Text(
                                text = "Languages: ${profile.languages.joinToString(", ")}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            if (profile.equipment.isNotEmpty()) {
                DndSectionHeader("BASE EQUIPMENT")
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(DndDimens.md),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        profile.equipment.forEach { item ->
                            Column {
                                Text(
                                    text = "• ${item.name} ×${item.quantity}",
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                                if (item.notes.isNotBlank()) {
                                    Text(
                                        text = "   ${item.notes}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (profile.backstory.isNotBlank()) {
                DndSectionHeader("BACKSTORY")
                Text(
                    text = profile.backstory,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Spacer(modifier = Modifier.height(DndDimens.sm))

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
                BevelPrimaryButton(
                    text = "Edit Hero",
                    onClick = onEdit,
                    modifier = Modifier.weight(1f),
                )
                OutlinedButton(
                    onClick = onArchive,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = DndDimens.minTouchTarget),
                ) {
                    Icon(Icons.Rounded.Archive, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Archive")
                }
            }

            if (linkedCampaignCount == 0) {
                TextButton(
                    onClick = onRequestDelete,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = DndDimens.minTouchTarget),
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Delete Permanently", color = MaterialTheme.colorScheme.error)
                }
            }
}

@Composable
private fun DetailMetric(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = DndTextStyles.statValue)
    }
}
