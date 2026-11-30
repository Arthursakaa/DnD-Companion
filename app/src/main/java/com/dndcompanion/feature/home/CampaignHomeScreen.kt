package com.dndcompanion.feature.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.dndcompanion.R
import com.dndcompanion.core.data.repository.CampaignRepository
import com.dndcompanion.core.data.repository.CharacterRepository
import com.dndcompanion.core.data.rules.SrdArtMapper
import com.dndcompanion.core.data.rules.SrdCatalogLoader
import com.dndcompanion.core.designsystem.BannerSeverity
import com.dndcompanion.core.designsystem.BevelPrimaryButton
import com.dndcompanion.core.designsystem.DndDimens
import com.dndcompanion.core.designsystem.DndSectionHeader
import com.dndcompanion.core.designsystem.DndThemeTokens
import com.dndcompanion.core.designsystem.Hero25DStageView
import com.dndcompanion.core.designsystem.OrnamentalCard
import com.dndcompanion.core.designsystem.TexturedBackground
import com.dndcompanion.core.designsystem.DndTextStyles
import com.dndcompanion.core.designsystem.DndThemeMode
import com.dndcompanion.core.designsystem.StatusFeedbackBanner
import com.dndcompanion.core.model.AvatarAppearance
import com.dndcompanion.core.model.CampaignRole
import com.dndcompanion.core.model.CampaignStatus
import com.dndcompanion.core.model.CampaignSummary
import com.dndcompanion.core.model.CharacterProfile
import com.dndcompanion.feature.character.CharacterLibraryContent
import kotlinx.coroutines.launch

private enum class GlobalTab(val label: String) {
    CAMPAIGNS("Campaigns"),
    CHARACTERS("Characters"),
}

private enum class CampaignFilter(val label: String) {
    ALL("All"),
    ACTIVE("Active"),
    ARCHIVED("Archived"),
}

/**
 * SCR-G02 — Unified Account Home (Campaign List + Character Library Shell).
 * Uses Material 3 Adaptive NavigationSuiteScaffold (Bottom Bar on Compact, Rail on Medium/Expanded).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CampaignHomeScreen(
    displayName: String,
    email: String,
    isBackendConfigured: Boolean,
    themeMode: DndThemeMode,
    campaignRepository: CampaignRepository,
    characterRepository: CharacterRepository,
    srdCatalogLoader: SrdCatalogLoader,
    characterRefreshKey: Int,
    onOpenCampaign: (CampaignSummary) -> Unit,
    onCreateCharacter: () -> Unit,
    onSelectCharacter: (CharacterProfile) -> Unit,
    onSelectTheme: (DndThemeMode) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    var selectedTabIndex by rememberSaveable { mutableIntStateOf(0) }
    var filter by rememberSaveable { mutableStateOf(CampaignFilter.ALL) }
    var campaigns by remember { mutableStateOf<List<CampaignSummary>>(emptyList()) }
    var characters by remember { mutableStateOf<List<CharacterProfile>>(emptyList()) }
    var statusError by remember { mutableStateOf<String?>(null) }
    var characterError by remember { mutableStateOf<String?>(null) }
    var srdSummary by remember { mutableStateOf("") }

    var showCreateDialog by rememberSaveable { mutableStateOf(false) }
    var showJoinDialog by rememberSaveable { mutableStateOf(false) }
    var showSettingsDialog by rememberSaveable { mutableStateOf(false) }

    fun refreshCampaigns() {
        if (!isBackendConfigured) return
        scope.launch {
            campaignRepository.fetchMyCampaigns().fold(
                onSuccess = {
                    campaigns = it
                    statusError = null
                },
                onFailure = { err ->
                    statusError = err.message ?: "Failed to load campaigns."
                },
            )
        }
    }

    fun refreshCharacters() {
        if (!isBackendConfigured) return
        scope.launch {
            characterRepository.fetchMyCharacters().fold(
                onSuccess = {
                    characters = it
                    characterError = null
                },
                onFailure = { err ->
                    characterError = err.message ?: "Failed to load characters."
                },
            )
        }
    }

    LaunchedEffect(isBackendConfigured, characterRefreshKey) {
        refreshCampaigns()
        refreshCharacters()
        val species = srdCatalogLoader.loadSpecies().size
        val classes = srdCatalogLoader.loadClasses().size
        val conditions = srdCatalogLoader.loadConditions().size
        srdSummary = "SRD 5.2.1 Offline Catalog Ready: $species Species · $classes Classes · $conditions Conditions"
    }

    NavigationSuiteScaffold(
        modifier = modifier,
        navigationSuiteItems = {
            GlobalTab.entries.forEachIndexed { index, tab ->
                item(
                    selected = selectedTabIndex == index,
                    onClick = { selectedTabIndex = index },
                    icon = {
                        Icon(
                            painter = painterResource(
                                id = if (tab == GlobalTab.CAMPAIGNS) R.drawable.ic_gi_tower_flag else R.drawable.ic_gi_person,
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
                    title = {
                        Column {
                            Text(
                                text = if (selectedTabIndex == 0) "CAMPAIGNS" else "CHARACTER LIBRARY",
                                style = DndTextStyles.displayHero,
                            )
                            Text(
                                text = "Signed in as $displayName · Unified Home",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { showSettingsDialog = true },
                            modifier = Modifier.defaultMinSize(
                                minWidth = DndDimens.minTouchTarget,
                                minHeight = DndDimens.minTouchTarget,
                            ),
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_gi_cog),
                                contentDescription = "Settings & Legal Attributions",
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    },
                )
            },
        ) { innerPadding ->
            TexturedBackground {
            if (selectedTabIndex == 0) {
                val visibleCampaigns = remember(campaigns, filter) {
                    campaigns.filter { item ->
                        when (filter) {
                            CampaignFilter.ALL -> true
                            CampaignFilter.ACTIVE -> item.campaignStatus == CampaignStatus.ACTIVE
                            CampaignFilter.ARCHIVED -> item.campaignStatus == CampaignStatus.ARCHIVED
                        }
                    }
                }

                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 320.dp),
                    contentPadding = PaddingValues(
                        start = DndDimens.lg,
                        end = DndDimens.lg,
                        top = innerPadding.calculateTopPadding() + DndDimens.md,
                        bottom = innerPadding.calculateBottomPadding() + DndDimens.xl,
                    ),
                    horizontalArrangement = Arrangement.spacedBy(DndDimens.md),
                    verticalArrangement = Arrangement.spacedBy(DndDimens.md),
                    modifier = Modifier
                        .fillMaxSize()
                        .consumeWindowInsets(innerPadding),
                ) {
                    if (!isBackendConfigured) {
                        item(
                            key = "preview_banner",
                            contentType = "banner",
                            span = { GridItemSpan(maxLineSpan) },
                        ) {
                            StatusFeedbackBanner(
                                severity = BannerSeverity.OFFLINE_WARNING,
                                message = "UI Preview Mode: configure local.properties to connect your Supabase project.",
                            )
                        }
                    }

                    statusError?.let { err ->
                        item(
                            key = "error_banner",
                            contentType = "banner",
                            span = { GridItemSpan(maxLineSpan) },
                        ) {
                            StatusFeedbackBanner(
                                severity = BannerSeverity.ERROR,
                                message = err,
                                actionLabel = "Retry",
                                onAction = ::refreshCampaigns,
                            )
                        }
                    }

                    item(
                        key = "hero_studio_spotlight",
                        contentType = "spotlight",
                        span = { GridItemSpan(maxLineSpan) },
                    ) {
                        val featured = characters.firstOrNull()
                        OrnamentalCard(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                            borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.65f),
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
                                    shape = MaterialTheme.shapes.medium,
                                    color = DndThemeTokens.extendedColors.alcoveBackdrop,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                                    modifier = Modifier
                                        .width(104.dp)
                                        .height(128.dp),
                                ) {
                                    Hero25DStageView(
                                        species = featured?.species?.ifBlank { "Elf" } ?: "Elf",
                                        className = featured?.className?.ifBlank { "Wizard" } ?: "Wizard",
                                        appearance = featured?.resolvedAvatarAppearance() ?: AvatarAppearance(
                                            gender = "male",
                                            hairStyle = "spiky",
                                            hairColor = "#3B2820",
                                            outfitStyle = "wizard",
                                            weaponId = "staff",
                                        ),
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    DndSectionHeader(if (featured != null) "FEATURED HERO" else "HERO STUDIO 2.5D")
                                    Text(
                                        text = featured?.name ?: "Create Your First Hero",
                                        style = DndTextStyles.titleBar,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = if (featured != null) {
                                            "${featured.species} ${featured.className} · Lv ${featured.baseLevel} · HP ${featured.baseMaxHp} · AC ${featured.baseAc}"
                                        } else {
                                            "Customize species, gender, hair, class outfit, and live held weapons."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(DndDimens.xs)) {
                                        BevelPrimaryButton(
                                            text = if (featured != null) "+ New Hero" else "Open Studio",
                                            onClick = onCreateCharacter,
                                            modifier = Modifier.weight(1f),
                                        )
                                        if (featured != null) {
                                            OutlinedButton(
                                                onClick = { onSelectCharacter(featured) },
                                                shape = MaterialTheme.shapes.small,
                                                modifier = Modifier.defaultMinSize(minHeight = DndDimens.minTouchTarget),
                                            ) {
                                                Text("Details")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item(
                        key = "actions_row",
                        contentType = "actions",
                        span = { GridItemSpan(maxLineSpan) },
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
                        ) {
                            BevelPrimaryButton(
                                text = "Create Room",
                                onClick = { showCreateDialog = true },
                                enabled = isBackendConfigured,
                                modifier = Modifier.weight(1f),
                            )
                            OutlinedButton(
                                onClick = { showJoinDialog = true },
                                enabled = isBackendConfigured,
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = DndDimens.minTouchTarget),
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_gi_key),
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Join via Code")
                            }
                        }
                    }

                    item(
                        key = "filter_row",
                        contentType = "filters",
                        span = { GridItemSpan(maxLineSpan) },
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(DndDimens.sm)) {
                            CampaignFilter.entries.forEach { option ->
                                FilterChip(
                                    selected = filter == option,
                                    onClick = { filter = option },
                                    label = { Text(option.label) },
                                )
                            }
                        }
                    }

                    if (visibleCampaigns.isEmpty()) {
                        item(
                            key = "empty_campaigns",
                            contentType = "empty",
                            span = { GridItemSpan(maxLineSpan) },
                        ) {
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
                                    DndSectionHeader("NO CAMPAIGNS YET")
                                    Text(
                                        text = "Create a campaign room as Dungeon Master or join your party using a reusable invite code.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    if (srdSummary.isNotBlank()) {
                                        Text(
                                            text = srdSummary,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.secondary,
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        items(
                            items = visibleCampaigns,
                            key = { it.id },
                            contentType = { "campaign_card" },
                        ) { campaign ->
                            CampaignCardItem(
                                campaign = campaign,
                                onClick = { onOpenCampaign(campaign) },
                            )
                        }
                    }
                }
            } else {
                CharacterLibraryContent(
                    characters = characters,
                    errorMessage = characterError,
                    isBackendConfigured = isBackendConfigured,
                    contentPadding = innerPadding,
                    onRetry = ::refreshCharacters,
                    onCreateCharacter = onCreateCharacter,
                    onSelectCharacter = onSelectCharacter,
                )
            }
            }
        }
    }

    if (showCreateDialog) {
        var name by rememberSaveable { mutableStateOf("") }
        var capacityText by rememberSaveable { mutableStateOf("6") }
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Create Campaign Room") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(DndDimens.sm)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Campaign Name") },
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = capacityText,
                        onValueChange = { capacityText = it.filter(Char::isDigit) },
                        label = { Text("Max Players (1–20)") },
                        singleLine = true,
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val cap = capacityText.toIntOrNull()?.coerceIn(1, 20) ?: 6
                        if (name.isNotBlank()) {
                            showCreateDialog = false
                            scope.launch {
                                campaignRepository.createCampaign(name, cap).fold(
                                    onSuccess = { refreshCampaigns() },
                                    onFailure = { statusError = it.message },
                                )
                            }
                        }
                    },
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Text("Create")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") }
            },
        )
    }

    if (showJoinDialog) {
        var code by rememberSaveable { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showJoinDialog = false },
            title = { Text("Join Campaign Room") },
            text = {
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it.uppercase() },
                    label = { Text("Invite Code (e.g. ABCD-1234)") },
                    singleLine = true,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (code.isNotBlank()) {
                            showJoinDialog = false
                            scope.launch {
                                campaignRepository.joinCampaignByCode(code).fold(
                                    onSuccess = { refreshCampaigns() },
                                    onFailure = { statusError = it.message },
                                )
                            }
                        }
                    },
                ) { Text("Join") }
            },
            dismissButton = {
                TextButton(onClick = { showJoinDialog = false }) { Text("Cancel") }
            },
        )
    }

    if (showSettingsDialog) {
        SettingsDialog(
            displayName = displayName,
            email = email,
            themeMode = DndThemeTokens.themeMode,
            onSelectTheme = onSelectTheme,
            onSignOut = {
                showSettingsDialog = false
                onSignOut()
            },
            onDismiss = { showSettingsDialog = false },
        )
    }
}

@Composable
private fun CampaignCardItem(
    campaign: CampaignSummary,
    onClick: () -> Unit,
) {
    val isDark = DndThemeTokens.isDark
    val isDm = campaign.role == CampaignRole.DM
    val isArchived = campaign.campaignStatus == CampaignStatus.ARCHIVED
    val bannerRes = SrdArtMapper.campaignBannerDrawable(campaign.name, campaign.id, isDark)
    val surfaceColor = MaterialTheme.colorScheme.surfaceContainer

    val cardContent: @Composable () -> Unit = {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 112.dp)
                .clickable(onClick = onClick),
        ) {
            Image(
                painter = painterResource(id = bannerRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alpha = if (isDark) 0.50f else 0.45f,
                modifier = Modifier.matchParentSize(),
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            0.0f to surfaceColor.copy(alpha = 0.96f),
                            0.55f to surfaceColor.copy(alpha = 0.80f),
                            1.0f to surfaceColor.copy(alpha = 0.22f),
                        ),
                    ),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = DndDimens.lg, vertical = DndDimens.md),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = campaign.name.uppercase(),
                        style = DndTextStyles.displayHero,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = if (isDm) {
                            "Code ${campaign.inviteCode} · Control Center"
                        } else if (isArchived) {
                            "History frozen · Private Notes readable"
                        } else {
                            "Code ${campaign.inviteCode} · Hero Sheet Ready"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (isDm) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.secondaryContainer
                            },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(
                                    painter = painterResource(
                                        id = if (isDm) R.drawable.ic_gi_crown else R.drawable.ic_gi_bow_arrow,
                                    ),
                                    contentDescription = null,
                                    tint = if (isDm) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSecondaryContainer
                                    },
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = if (isDm) "DM Role" else "Player Role",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isDm) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSecondaryContainer
                                    },
                                )
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            color = if (isArchived) {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            } else {
                                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.85f)
                            },
                        ) {
                            Text(
                                text = if (isArchived) "Archived · Read-Only" else "Active Room",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isArchived) {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                } else {
                                    MaterialTheme.colorScheme.onSecondaryContainer
                                },
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = "Open Campaign",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
    }

    if (isDm && !isArchived) {
        OrnamentalCard(
            containerColor = surfaceColor,
            modifier = Modifier.fillMaxWidth(),
        ) {
            cardContent()
        }
    } else {
        Surface(
            color = surfaceColor,
            shape = MaterialTheme.shapes.medium,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            cardContent()
        }
    }
}
