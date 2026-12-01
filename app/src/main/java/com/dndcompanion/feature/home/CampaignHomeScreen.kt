package com.dndcompanion.feature.home

import androidx.annotation.DrawableRes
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items as lazyRowItems
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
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
import com.dndcompanion.core.designsystem.DndGameFrameCard
import com.dndcompanion.core.designsystem.DndNavDestination
import com.dndcompanion.core.designsystem.DndRpgNavigationScaffold
import com.dndcompanion.core.designsystem.DndSectionHeader
import com.dndcompanion.core.designsystem.DndThemeTokens
import com.dndcompanion.core.designsystem.Hero25DStageView
import com.dndcompanion.core.designsystem.Hero2DAvatarPortrait
import com.dndcompanion.core.designsystem.Hero2DHalfBodyWatermark
import com.dndcompanion.core.designsystem.OrnamentalCard
import com.dndcompanion.core.designsystem.OrnamentalDivider
import com.dndcompanion.core.designsystem.TexturedBackground
import com.dndcompanion.core.designsystem.DndTextStyles
import com.dndcompanion.core.designsystem.DndThemeMode
import com.dndcompanion.core.designsystem.StatusFeedbackBanner
import com.dndcompanion.core.model.AvatarAppearance
import com.dndcompanion.core.model.CampaignRole
import com.dndcompanion.core.model.CampaignStatus
import com.dndcompanion.core.model.CampaignSummary
import com.dndcompanion.core.model.CharacterProfile
import com.dndcompanion.core.model.HealthTier
import com.dndcompanion.core.model.healthTierForHp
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
    onToggleSoundEffects: (Boolean) -> Unit = {},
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

    val homeDestinations = remember {
        listOf(
            DndNavDestination("Campaigns", R.drawable.ic_gi_tower_flag),
            DndNavDestination("Characters", R.drawable.ic_gi_person),
        )
    }

    DndRpgNavigationScaffold(
        destinations = homeDestinations,
        selectedIndex = selectedTabIndex,
        onSelect = { selectedTabIndex = it },
        modifier = modifier,
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                HomeGuildHeaderBanner(
                    title = if (selectedTabIndex == 0) "GUILD HALL" else "HERO LIBRARY",
                    displayName = displayName,
                    heroCount = characters.size,
                    campaignCount = campaigns.size,
                    onOpenSettings = { showSettingsDialog = true },
                )
            },
        ) { innerPadding ->
            TexturedBackground {
            if (selectedTabIndex == 0) {
                var spotlightHeroIndex by rememberSaveable { mutableIntStateOf(0) }
                val safeSpotlightIndex = if (characters.isEmpty()) 0 else spotlightHeroIndex.coerceIn(0, characters.lastIndex)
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

                    // 1. HERO SANCTUARY SPOTLIGHT (Primary Hook — Hero Studio 2.5D)
                    item(
                        key = "hero_studio_spotlight",
                        contentType = "spotlight",
                        span = { GridItemSpan(maxLineSpan) },
                    ) {
                        val featured = characters.getOrNull(safeSpotlightIndex)
                        val isDark = DndThemeTokens.isDark
                        val sanctuaryBgRes = if (isDark) R.drawable.ui_banner_sanctuary_dark else R.drawable.ui_banner_sanctuary_vellum
                        val surfaceColor = MaterialTheme.colorScheme.surfaceContainer

                        OrnamentalCard(
                            containerColor = surfaceColor,
                            borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.72f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Box(modifier = Modifier.fillMaxWidth()) {
                                Image(
                                    painter = painterResource(id = sanctuaryBgRes),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    alpha = if (isDark) 0.38f else 0.85f,
                                    modifier = Modifier.matchParentSize(),
                                )
                                Box(
                                    modifier = Modifier
                                        .matchParentSize()
                                        .background(
                                            Brush.horizontalGradient(
                                                0.0f to surfaceColor.copy(alpha = if (isDark) 0.88f else 0.55f),
                                                0.65f to surfaceColor.copy(alpha = if (isDark) 0.78f else 0.32f),
                                                1.0f to surfaceColor.copy(alpha = if (isDark) 0.45f else 0.08f),
                                            ),
                                        ),
                                )
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 22.dp, vertical = 20.dp),
                                    verticalArrangement = Arrangement.spacedBy(DndDimens.sm),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(DndDimens.md),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(
                                                topStart = 28.dp,
                                                topEnd = 28.dp,
                                                bottomStart = 10.dp,
                                                bottomEnd = 10.dp,
                                            ),
                                            color = DndThemeTokens.extendedColors.alcoveBackdrop,
                                            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.75f)),
                                            modifier = Modifier
                                                .width(104.dp)
                                                .height(132.dp)
                                                .clickable {
                                                    if (featured != null) onSelectCharacter(featured) else onCreateCharacter()
                                                },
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
                                                isDark = isDark,
                                                modifier = Modifier.fillMaxSize(),
                                            )
                                        }
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(5.dp),
                                        ) {
                                            Surface(
                                                shape = CircleShape,
                                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.9f),
                                            ) {
                                                Text(
                                                    text = if (featured != null) "ACTIVE CHAMPION" else "HERO STUDIO 2.5D",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                                )
                                            }
                                            Text(
                                                text = featured?.name ?: "Forge Your First Hero",
                                                style = DndTextStyles.displayHero,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                text = if (featured != null) {
                                                    "${featured.species} ${featured.className} · Lv ${featured.baseLevel} · HP ${featured.baseMaxHp} · AC ${featured.baseAc}"
                                                } else {
                                                    "Customize species, hair, class outfit, starting spells & held weapons."
                                                },
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(DndDimens.xs),
                                                modifier = Modifier
                                                    .padding(top = 4.dp)
                                                    .widthIn(max = 380.dp),
                                            ) {
                                                BevelPrimaryButton(
                                                    text = if (featured != null) "+ Forge Hero" else "Open Studio",
                                                    onClick = onCreateCharacter,
                                                    modifier = Modifier.weight(1f),
                                                )
                                                if (featured != null) {
                                                    OutlinedButton(
                                                        onClick = { onSelectCharacter(featured) },
                                                        shape = MaterialTheme.shapes.small,
                                                        modifier = Modifier.defaultMinSize(minHeight = DndDimens.minTouchTarget),
                                                    ) {
                                                        Text("Inspect")
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    // Interactive Hero Switcher Pills when user owns 2+ heroes
                                    if (characters.size > 1) {
                                        LazyRow(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            items(characters.size) { idx ->
                                                val hero = characters[idx]
                                                val isPicked = idx == safeSpotlightIndex
                                                Surface(
                                                    onClick = { spotlightHeroIndex = idx },
                                                    shape = CircleShape,
                                                    color = if (isPicked) {
                                                        MaterialTheme.colorScheme.primaryContainer
                                                    } else {
                                                        MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.85f)
                                                    },
                                                    border = BorderStroke(
                                                        1.dp,
                                                        if (isPicked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                                    ),
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                                                    ) {
                                                        Hero2DAvatarPortrait(
                                                            species = hero.species,
                                                            className = hero.className,
                                                            appearance = hero.resolvedAvatarAppearance(),
                                                            modifier = Modifier
                                                                .size(20.dp)
                                                                .clip(CircleShape),
                                                        )
                                                        Text(
                                                            text = hero.name,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = if (isPicked) {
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
                                }
                            }
                        }
                    }

                    // 2. ILLUSTRATED RPG ROLE ACTION CARDS (Host DM vs Join Player)
                    item(
                        key = "actions_row",
                        contentType = "actions",
                        span = { GridItemSpan(maxLineSpan) },
                    ) {
                        val isDark = DndThemeTokens.isDark
                        Column(verticalArrangement = Arrangement.spacedBy(DndDimens.xs)) {
                            DndSectionHeader("CHOOSE YOUR ROLE AT THE TABLE")
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
                            ) {
                                HomeRoleActionCard(
                                    badge = "DM HOST",
                                    title = "Host Table",
                                    subtitle = "Run combat, HP & monsters",
                                    artRes = if (isDark) R.drawable.ui_card_home_host_dm else R.drawable.ui_card_home_host_dm_vellum,
                                    iconRes = R.drawable.ic_gi_crown,
                                    accentColor = MaterialTheme.colorScheme.primary,
                                    enabled = isBackendConfigured,
                                    onClick = { showCreateDialog = true },
                                    modifier = Modifier.weight(1f),
                                )
                                HomeRoleActionCard(
                                    badge = "PLAYER",
                                    title = "Join via Code",
                                    subtitle = "Enter code & bring hero",
                                    artRes = if (isDark) R.drawable.ui_card_home_join_party else R.drawable.ui_card_home_join_party_vellum,
                                    iconRes = R.drawable.ic_gi_key,
                                    accentColor = MaterialTheme.colorScheme.secondary,
                                    enabled = isBackendConfigured,
                                    onClick = { showJoinDialog = true },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }

                    // 3. CAMPAIGN TABLES HEADER + FILTER CHIPS
                    item(
                        key = "filter_row",
                        contentType = "filters",
                        span = { GridItemSpan(maxLineSpan) },
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                DndSectionHeader("YOUR CAMPAIGN TABLES (${visibleCampaigns.size})")
                                if (campaigns.isNotEmpty()) {
                                    Text(
                                        text = "Tap a table to enter",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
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
                                        text = "Host a campaign room as Dungeon Master or join your party using an invite code.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    } else {
                        items(
                            items = visibleCampaigns,
                            key = { it.id },
                            contentType = { "campaign_card" },
                        ) { campaign ->
                            val assignedHero = remember(characters, campaign.assignedCharacterId) {
                                campaign.assignedCharacterId?.let { id -> characters.firstOrNull { it.id == id } }
                            }
                            CampaignCardItem(
                                campaign = campaign,
                                assignedHero = assignedHero,
                                onClick = { onOpenCampaign(campaign) },
                            )
                        }
                    }

                    // 4. YOUR HERO ROSTER STRIP (Quick access to every character + Forge New Hero)
                    item(
                        key = "home_hero_roster",
                        contentType = "roster",
                        span = { GridItemSpan(maxLineSpan) },
                    ) {
                        HomeHeroRosterStrip(
                            characters = characters,
                            onSelectCharacter = onSelectCharacter,
                            onCreateCharacter = onCreateCharacter,
                            onViewAllCharacters = { selectedTabIndex = 1 },
                        )
                    }

                    // 5. ADVENTURER'S QUICK-START & RULES PULSE (Fills void with helpful RPG onboarding)
                    item(
                        key = "home_quick_start",
                        contentType = "guide",
                        span = { GridItemSpan(maxLineSpan) },
                    ) {
                        TabletopQuickStartCard(
                            srdSummary = srdSummary,
                            onOpenStudio = onCreateCharacter,
                        )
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
            onToggleSoundEffects = onToggleSoundEffects,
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
    assignedHero: CharacterProfile?,
    onClick: () -> Unit,
) {
    val isDark = DndThemeTokens.isDark
    val isDm = campaign.role == CampaignRole.DM
    val isArchived = campaign.campaignStatus == CampaignStatus.ARCHIVED
    val bannerRes = SrdArtMapper.campaignBannerDrawable(campaign.name, campaign.id, isDark)
    val surfaceColor = MaterialTheme.colorScheme.surfaceContainer
    val frameAccent = when {
        isArchived -> MaterialTheme.colorScheme.outline
        isDm -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.secondary
    }

    DndGameFrameCard(
        containerColor = surfaceColor,
        accentColor = frameAccent,
        cornerRadius = 18.dp,
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 132.dp),
        ) {
            Image(
                painter = painterResource(id = bannerRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alpha = if (isDark) 0.72f else 0.92f,
                modifier = Modifier.matchParentSize(),
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            0.0f to surfaceColor.copy(alpha = if (isDark) 0.92f else 0.78f),
                            0.62f to surfaceColor.copy(alpha = if (isDark) 0.72f else 0.42f),
                            1.0f to surfaceColor.copy(alpha = if (isDark) 0.18f else 0.05f),
                        ),
                    ),
            )
            // RIGHT-SIDE SEMI-TRANSPARENT CHARACTER / DM WATERMARK PREVIEW
            if (isDm) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .width(156.dp)
                        .height(132.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(
                            id = if (isDark) R.drawable.ui_card_home_host_dm else R.drawable.ui_card_home_host_dm_vellum,
                        ),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        alpha = if (isDark) 0.50f else 0.58f,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Icon(
                        painter = painterResource(id = R.drawable.ic_gi_crown),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.30f else 0.24f),
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = 22.dp)
                            .size(76.dp),
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    0.0f to surfaceColor,
                                    0.32f to surfaceColor.copy(alpha = 0.55f),
                                    1.0f to Color.Transparent,
                                ),
                            ),
                    )
                }
            } else if (assignedHero != null) {
                Hero2DHalfBodyWatermark(
                    species = assignedHero.species,
                    className = assignedHero.className,
                    appearance = assignedHero.resolvedAvatarAppearance(),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 20.dp)
                        .width(126.dp)
                        .height(132.dp)
                        .graphicsLayer { alpha = if (isDark) 0.56f else 0.52f },
                )
            } else {
                Icon(
                    painter = painterResource(id = R.drawable.ic_gi_helmet),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary.copy(alpha = 0.20f),
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 26.dp)
                        .size(82.dp),
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, top = 18.dp, bottom = 18.dp, end = 128.dp),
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

                    // Clear role & hero hook subtitle
                    val identityLine = when {
                        isDm -> {
                            val partyLabel = "${campaign.activePartyCount} ${if (campaign.activePartyCount == 1) "Hero" else "Heroes"} Ready"
                            if (campaign.hasActiveSession) {
                                "DM Control · $partyLabel · Session #${campaign.activeSessionNumber ?: 1} Live"
                            } else {
                                "DM Control · $partyLabel · Code ${campaign.inviteCode}"
                            }
                        }
                        assignedHero != null -> {
                            val lvl = campaign.assignedHeroLevel ?: assignedHero.baseLevel
                            "Playing as ${assignedHero.name} · Lv $lvl ${assignedHero.className}"
                        }
                        else -> "Code ${campaign.inviteCode} · Tap to Assign Hero"
                    }
                    Text(
                        text = identityLine,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        // Role Pill
                        Surface(
                            shape = CircleShape,
                            color = if (isDm) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.secondaryContainer
                            },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    painter = painterResource(
                                        id = if (isDm) R.drawable.ic_gi_crown else R.drawable.ic_gi_crossed_swords,
                                    ),
                                    contentDescription = null,
                                    tint = if (isDm) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSecondaryContainer
                                    },
                                    modifier = Modifier.size(12.dp),
                                )
                                Text(
                                    text = if (isDm) "DM" else "Player",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isDm) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSecondaryContainer
                                    },
                                )
                            }
                        }

                        // Player Hero Live HP Pill OR DM Live Session Pill
                        if (!isDm && assignedHero != null && campaign.assignedHeroCurrentHp != null && campaign.assignedHeroMaxHp != null) {
                            val tier = healthTierForHp(campaign.assignedHeroCurrentHp, campaign.assignedHeroMaxHp)
                            val hpColor = when (tier) {
                                HealthTier.HEALTHY -> DndThemeTokens.extendedColors.hpHealthy
                                HealthTier.BLOODIED -> DndThemeTokens.extendedColors.hpBloodied
                                HealthTier.CRITICAL -> DndThemeTokens.extendedColors.hpCritical
                            }
                            Surface(
                                shape = CircleShape,
                                color = hpColor.copy(alpha = 0.16f),
                                border = BorderStroke(0.8.dp, hpColor.copy(alpha = 0.55f)),
                            ) {
                                Text(
                                    text = "${campaign.assignedHeroCurrentHp}/${campaign.assignedHeroMaxHp} HP",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = hpColor,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                )
                            }
                        } else {
                            Surface(
                                shape = CircleShape,
                                color = if (isArchived) {
                                    MaterialTheme.colorScheme.surfaceContainerHigh
                                } else if (campaign.hasActiveSession) {
                                    MaterialTheme.colorScheme.secondaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.9f)
                                },
                            ) {
                                Text(
                                    text = when {
                                        isArchived -> "Archived"
                                        campaign.hasActiveSession -> "● Session Live"
                                        else -> "Code ${campaign.inviteCode}"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isArchived) {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    } else if (campaign.hasActiveSession) {
                                        MaterialTheme.colorScheme.onSecondaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Crisp corner chevron pinned to bottom-right so it NEVER blocks the hero face/torso
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.92f),
                border = BorderStroke(1.1.dp, frameAccent.copy(alpha = 0.72f)),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 10.dp, bottom = 10.dp)
                    .size(28.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = "Open Campaign",
                        tint = frameAccent,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeGuildHeaderBanner(
    title: String,
    displayName: String,
    heroCount: Int,
    campaignCount: Int,
    onOpenSettings: () -> Unit,
) {
    val isDark = DndThemeTokens.isDark
    val sealRes = if (isDark) R.drawable.ui_seal_d20_brass else R.drawable.ui_seal_d20_bronze
    val surfaceColor = MaterialTheme.colorScheme.surface

    Surface(
        color = surfaceColor,
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(surfaceColor),
        ) {
            Image(
                painter = painterResource(
                    id = if (isDark) R.drawable.ui_banner_home_tavern else R.drawable.ui_banner_home_tavern_vellum,
                ),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alpha = if (isDark) 0.75f else 0.96f,
                modifier = Modifier.matchParentSize(),
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            0.0f to surfaceColor.copy(alpha = if (isDark) 0.92f else 0.94f),
                            0.50f to surfaceColor.copy(alpha = if (isDark) 0.72f else 0.78f),
                            0.74f to surfaceColor.copy(alpha = if (isDark) 0.30f else 0.12f),
                            1.0f to surfaceColor.copy(alpha = if (isDark) 0.18f else 0.0f),
                        ),
                    ),
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = DndDimens.lg, vertical = DndDimens.md),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
                ) {
                    Image(
                        painter = painterResource(id = sealRes),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(38.dp),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = DndTextStyles.displayHero,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "Welcome back, $displayName",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Surface(
                        onClick = onOpenSettings,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.88f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)),
                        modifier = Modifier.size(42.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_gi_cog),
                                contentDescription = "Settings & Legal Attributions",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(DndDimens.xs),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    HeaderStatPill(
                        iconRes = R.drawable.ic_gi_person,
                        label = "$heroCount ${if (heroCount == 1) "Hero" else "Heroes"}",
                    )
                    HeaderStatPill(
                        iconRes = R.drawable.ic_gi_tower_flag,
                        label = "$campaignCount ${if (campaignCount == 1) "Table" else "Tables"}",
                    )
                    HeaderStatPill(
                        iconRes = R.drawable.ic_gi_rolling_dices,
                        label = "5e · 2024",
                    )
                }
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
            )
        }
    }
}

@Composable
private fun HeaderStatPill(
    @DrawableRes iconRes: Int,
    label: String,
) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.82f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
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
            )
        }
    }
}

@Composable
private fun HomeRoleActionCard(
    badge: String,
    title: String,
    subtitle: String,
    @DrawableRes artRes: Int,
    @DrawableRes iconRes: Int,
    accentColor: Color,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = DndThemeTokens.isDark
    val surfaceColor = MaterialTheme.colorScheme.surfaceContainer

    DndGameFrameCard(
        containerColor = surfaceColor,
        accentColor = accentColor,
        cornerRadius = 16.dp,
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(128.dp),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = artRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alpha = if (isDark) 0.80f else 0.88f,
                modifier = Modifier
                    .matchParentSize()
                    .then(if (isDark) Modifier else Modifier.blur(1.0.dp)),
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to surfaceColor.copy(alpha = if (isDark) 0.58f else 0.14f),
                            0.55f to surfaceColor.copy(alpha = if (isDark) 0.80f else 0.36f),
                            1.0f to surfaceColor.copy(alpha = if (isDark) 0.94f else 0.78f),
                        ),
                    ),
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(DndDimens.md),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Surface(
                    shape = CircleShape,
                    color = surfaceColor.copy(alpha = if (isDark) 0.82f else 0.92f),
                    border = BorderStroke(0.8.dp, accentColor.copy(alpha = 0.50f)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            painter = painterResource(id = iconRes),
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = accentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = title,
                        style = DndTextStyles.titleBar,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeHeroRosterStrip(
    characters: List<CharacterProfile>,
    onSelectCharacter: (CharacterProfile) -> Unit,
    onCreateCharacter: () -> Unit,
    onViewAllCharacters: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(DndDimens.xs)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DndSectionHeader("YOUR HERO ROSTER (${characters.size})")
            if (characters.isNotEmpty()) {
                TextButton(onClick = onViewAllCharacters) {
                    Text("View All")
                }
            }
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
        ) {
            lazyRowItems(
                items = characters,
                key = { it.id },
            ) { hero ->
                DndGameFrameCard(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    accentColor = MaterialTheme.colorScheme.primary,
                    cornerRadius = 16.dp,
                    onClick = { onSelectCharacter(hero) },
                    modifier = Modifier.width(128.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = DndThemeTokens.extendedColors.alcoveBackdrop,
                            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.75f)),
                            modifier = Modifier.size(62.dp),
                        ) {
                            Hero2DAvatarPortrait(
                                species = hero.species,
                                className = hero.className,
                                appearance = hero.resolvedAvatarAppearance(),
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape),
                            )
                        }
                        Text(
                            text = hero.name,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = "Lv ${hero.baseLevel} ${hero.className}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }

            item(key = "forge_new_hero_tile") {
                Surface(
                    onClick = onCreateCharacter,
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f),
                    border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .width(124.dp)
                        .height(132.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(44.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "Forge New Hero",
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Forge Hero",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = "2.5D Studio",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TabletopQuickStartCard(
    srdSummary: String,
    onOpenStudio: () -> Unit,
) {
    DndGameFrameCard(
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        accentColor = MaterialTheme.colorScheme.primary,
        cornerRadius = 16.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(DndDimens.md),
            verticalArrangement = Arrangement.spacedBy(DndDimens.sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DndSectionHeader("HOW TO PLAY AT THE TABLE")
                TextButton(onClick = onOpenStudio) {
                    Text("Try Studio →")
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
            ) {
                QuickStepTile(
                    step = "1",
                    iconRes = R.drawable.ic_gi_hood,
                    title = "Forge Hero",
                    caption = "Customize 2.5D look & gear",
                    modifier = Modifier.weight(1f),
                )
                QuickStepTile(
                    step = "2",
                    iconRes = R.drawable.ic_gi_tower_flag,
                    title = "Join Table",
                    caption = "Host as DM or enter code",
                    modifier = Modifier.weight(1f),
                )
                QuickStepTile(
                    step = "3",
                    iconRes = R.drawable.ic_gi_crossed_swords,
                    title = "Sync Live",
                    caption = "Track HP, rolls & turns",
                    modifier = Modifier.weight(1f),
                )
            }
            if (srdSummary.isNotBlank()) {
                OrnamentalDivider()
                Text(
                    text = srdSummary,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
        }
    }
}

@Composable
private fun QuickStepTile(
    step: String,
    @DrawableRes iconRes: Int,
    title: String,
    caption: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.7f),
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = step,
                    style = DndTextStyles.statCompact,
                    color = MaterialTheme.colorScheme.primary,
                )
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                textAlign = TextAlign.Center,
            )
            Text(
                text = caption,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                textAlign = TextAlign.Center,
            )
        }
    }
}
