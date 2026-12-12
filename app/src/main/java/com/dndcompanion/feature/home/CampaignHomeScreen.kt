package com.dndcompanion.feature.home

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items as lazyRowItems
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Settings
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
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
import com.dndcompanion.core.designsystem.DndPrimaryFantasyPanel
import com.dndcompanion.core.designsystem.DndRpgNavigationScaffold
import com.dndcompanion.core.designsystem.DndRpgSectionHeader
import com.dndcompanion.core.designsystem.DndRpgTitleRibbon
import com.dndcompanion.core.designsystem.DndSecondaryFantasyPanel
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
import com.dndcompanion.core.model.CampaignSceneBannerCatalog
import com.dndcompanion.core.model.CampaignStatus
import com.dndcompanion.core.model.CampaignSummary
import com.dndcompanion.core.model.CharacterProfile
import com.dndcompanion.core.model.HealthTier
import com.dndcompanion.core.model.healthTierForHp
import com.dndcompanion.feature.character.CharacterLibraryContent
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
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
    var isInitialLoading by remember { mutableStateOf(isBackendConfigured) }
    var statusError by remember { mutableStateOf<String?>(null) }
    var characterError by remember { mutableStateOf<String?>(null) }
    var srdSpeciesCount by remember { mutableIntStateOf(0) }
    var srdClassesCount by remember { mutableIntStateOf(0) }
    var srdConditionsCount by remember { mutableIntStateOf(0) }

    var showCreateDialog by rememberSaveable { mutableStateOf(false) }
    var showJoinDialog by rememberSaveable { mutableStateOf(false) }
    var showSettingsDialog by rememberSaveable { mutableStateOf(false) }

    var campaignRefreshJob by remember { mutableStateOf<Job?>(null) }

    fun refreshCampaigns() {
        if (!isBackendConfigured) return
        campaignRefreshJob?.cancel()
        campaignRefreshJob = scope.launch {
            val result = campaignRepository.fetchMyCampaigns()
            kotlinx.coroutines.currentCoroutineContext().ensureActive()
            result.fold(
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
                    isInitialLoading = false
                },
                onFailure = { err ->
                    characterError = err.message ?: "Failed to load characters."
                    isInitialLoading = false
                },
            )
        }
    }

    LaunchedEffect(isBackendConfigured, characterRefreshKey) {
        refreshCampaigns()
        refreshCharacters()
        srdSpeciesCount = srdCatalogLoader.loadSpecies().size
        srdClassesCount = srdCatalogLoader.loadClasses().size
        srdConditionsCount = srdCatalogLoader.loadConditions().size
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { refreshCampaigns() }

    LaunchedEffect(isBackendConfigured, campaignRepository) {
        if (isBackendConfigured) runCatching {
            campaignRepository.observeCampaignUpdates(::refreshCampaigns)
        }
    }

    val homeDestinations = remember(campaigns, characters.size) {
        listOf(
            DndNavDestination(
                label = "Campaigns",
                iconRes = R.drawable.ic_gi_tower_flag,
                darkArtRes = R.drawable.ic_nav_campaigns_vellum,
                lightArtRes = R.drawable.ic_nav_campaigns_vellum,
                hasAlertPip = campaigns.any { it.campaignStatus != CampaignStatus.ARCHIVED && it.activeSessionNumber != null },
            ),
            DndNavDestination(
                label = "Characters",
                iconRes = R.drawable.ic_gi_person,
                darkArtRes = R.drawable.ic_nav_character_vellum,
                lightArtRes = R.drawable.ic_nav_character_vellum,
            ),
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
            val isHomeDark = DndThemeTokens.isDark
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(
                        id = if (isHomeDark) R.drawable.bg_home_obsidian else R.drawable.bg_home_vellum,
                    ),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = if (isHomeDark) {
                                    listOf(
                                        Color(0xFF0E0D0C).copy(alpha = 0.42f),
                                        Color(0xFF0E0D0C).copy(alpha = 0.30f),
                                        Color(0xFF0E0D0C).copy(alpha = 0.38f),
                                    )
                                } else {
                                    listOf(
                                        Color(0xFFF6EFE2).copy(alpha = 0.22f),
                                        Color(0xFFF6EFE2).copy(alpha = 0.14f),
                                        Color(0xFFF6EFE2).copy(alpha = 0.20f),
                                    )
                                },
                            ),
                        ),
                )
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

                        DndPrimaryFantasyPanel(
                            containerColor = surfaceColor,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Box(modifier = Modifier.fillMaxWidth()) {
                                Image(
                                    painter = painterResource(id = sanctuaryBgRes),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    alpha = if (isDark) 0.34f else 0.72f,
                                    modifier = Modifier.matchParentSize(),
                                )
                                Box(
                                    modifier = Modifier
                                        .matchParentSize()
                                        .background(
                                            Brush.horizontalGradient(
                                                0.0f to surfaceColor.copy(alpha = if (isDark) 0.86f else 0.56f),
                                                0.62f to surfaceColor.copy(alpha = if (isDark) 0.74f else 0.34f),
                                                1.0f to surfaceColor.copy(alpha = if (isDark) 0.42f else 0.12f),
                                            ),
                                        ),
                                )
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 18.dp, vertical = 18.dp),
                                    verticalArrangement = Arrangement.spacedBy(DndDimens.sm),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(DndDimens.md),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        // Arch Portrait Alcove framed by hand-painted ui_frame_arch_portrait_rpg
                                        Box(
                                            modifier = Modifier
                                                .width(106.dp)
                                                .height(144.dp)
                                                .clickable {
                                                    if (featured != null) onSelectCharacter(featured) else onCreateCharacter()
                                                },
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(horizontal = 6.dp, vertical = 7.dp)
                                                    .clip(
                                                        RoundedCornerShape(
                                                            topStart = 48.dp,
                                                            topEnd = 48.dp,
                                                            bottomStart = 6.dp,
                                                            bottomEnd = 6.dp,
                                                        ),
                                                    )
                                                    .background(DndThemeTokens.extendedColors.alcoveBackdrop),
                                            ) {
                                                when {
                                                    featured != null -> {
                                                        Hero25DStageView(
                                                            species = featured.species,
                                                            subspecies = featured.subspecies,
                                                            className = featured.className,
                                                            appearance = featured.resolvedAvatarAppearance(),
                                                            isDark = isDark,
                                                            modifier = Modifier.fillMaxSize(),
                                                        )
                                                    }
                                                    isInitialLoading -> {
                                                        Box(
                                                            modifier = Modifier.fillMaxSize(),
                                                            contentAlignment = Alignment.Center,
                                                        ) {
                                                            Icon(
                                                                painter = painterResource(id = R.drawable.ic_gi_sparkles),
                                                                contentDescription = null,
                                                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f),
                                                                modifier = Modifier.size(30.dp),
                                                            )
                                                        }
                                                    }
                                                    else -> {
                                                        Box(
                                                            modifier = Modifier.fillMaxSize(),
                                                            contentAlignment = Alignment.Center,
                                                        ) {
                                                            Icon(
                                                                painter = painterResource(id = R.drawable.ic_gi_hooded_figure),
                                                                contentDescription = "Create Your Hero",
                                                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.72f),
                                                                modifier = Modifier.size(44.dp),
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                            Image(
                                                painter = painterResource(id = R.drawable.ui_frame_arch_portrait_rpg),
                                                contentDescription = null,
                                                contentScale = ContentScale.FillBounds,
                                                modifier = Modifier.fillMaxSize(),
                                            )
                                        }
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(5.dp),
                                        ) {
                                            DndRpgTitleRibbon(
                                                text = if (featured != null) "ACTIVE HERO" else "HERO SANCTUARY",
                                                modifier = Modifier.widthIn(min = 136.dp, max = 172.dp),
                                            )
                                            Text(
                                                text = featured?.name ?: "Create Your Hero",
                                                style = DndTextStyles.displayHero,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                text = if (featured != null) {
                                                    val linShort = featured.subspecies.substringAfter(": ", "").ifBlank { featured.subspecies }
                                                    val spDisplay = if (linShort.isNotBlank()) "${featured.species} ($linShort)" else featured.species
                                                    "$spDisplay ${featured.className} · Lv ${featured.baseLevel} · HP ${featured.baseMaxHp} · AC ${featured.baseAc}"
                                                } else {
                                                    "Customize species, lineage, hair, accessories & weapons on the 3D Rune Stage."
                                                },
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(DndDimens.xs),
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier
                                                    .padding(top = 4.dp)
                                                    .fillMaxWidth()
                                                    .widthIn(max = 380.dp),
                                            ) {
                                                if (featured != null) {
                                                    BevelPrimaryButton(
                                                        text = "Inspect Hero",
                                                        onClick = { onSelectCharacter(featured) },
                                                        modifier = Modifier.weight(1.25f),
                                                    )
                                                    OutlinedButton(
                                                        onClick = onCreateCharacter,
                                                        shape = MaterialTheme.shapes.small,
                                                        border = BorderStroke(
                                                            1.dp,
                                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.65f),
                                                        ),
                                                        contentPadding = PaddingValues(horizontal = 10.dp),
                                                        modifier = Modifier
                                                            .weight(0.85f)
                                                            .height(DndDimens.minTouchTarget),
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.Add,
                                                            contentDescription = null,
                                                            modifier = Modifier.size(16.dp),
                                                        )
                                                        Spacer(modifier = Modifier.width(3.dp))
                                                        Text(
                                                            text = "New",
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                        )
                                                    }
                                                } else {
                                                    BevelPrimaryButton(
                                                        text = "Open Hero Sanctuary",
                                                        onClick = onCreateCharacter,
                                                        modifier = Modifier.fillMaxWidth(),
                                                    )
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
                        Column(
                            modifier = Modifier.padding(top = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            DndRpgSectionHeader("CHOOSE YOUR ROLE AT THE TABLE")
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
                        Column(
                            modifier = Modifier.padding(top = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            DndRpgSectionHeader(
                                title = "YOUR CAMPAIGN TABLES (${visibleCampaigns.size})",
                                trailing = if (campaigns.isNotEmpty()) {
                                    {
                                        Text(
                                            text = "Tap to enter",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                } else {
                                    null
                                },
                            )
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

                    // 5. ADVENTURER'S QUICK-START & RULES PULSE
                    item(
                        key = "home_quick_start",
                        contentType = "guide",
                        span = { GridItemSpan(maxLineSpan) },
                    ) {
                        Box(modifier = Modifier.padding(top = 12.dp)) {
                            TabletopQuickStartCard(
                                speciesCount = srdSpeciesCount,
                                classesCount = srdClassesCount,
                                conditionsCount = srdConditionsCount,
                                onOpenSanctuary = onCreateCharacter,
                                onJoinTable = { if (isBackendConfigured) showJoinDialog = true },
                                onHostTable = { if (isBackendConfigured) showCreateDialog = true },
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
        HostTableDialog(
            onDismiss = { showCreateDialog = false },
            onCreateCampaign = { name, maxPlayers, onDone ->
                scope.launch {
                    campaignRepository.createCampaign(name, maxPlayers).fold(
                        onSuccess = { created ->
                            campaignRepository.fetchMyCampaigns().fold(
                                onSuccess = { list ->
                                    campaigns = list
                                    statusError = null
                                    val target = list.firstOrNull { it.id == created.campaignId }
                                        ?: CampaignSummary(
                                            id = created.campaignId,
                                            name = name.trim(),
                                            status = "active",
                                            maxPlayers = maxPlayers,
                                            inviteCode = created.inviteCode,
                                            inviteEnabled = true,
                                            role = CampaignRole.DM,
                                        )
                                    onDone(null)
                                    showCreateDialog = false
                                    onOpenCampaign(target)
                                },
                                onFailure = {
                                    val fallback = CampaignSummary(
                                        id = created.campaignId,
                                        name = name.trim(),
                                        status = "active",
                                        maxPlayers = maxPlayers,
                                        inviteCode = created.inviteCode,
                                        inviteEnabled = true,
                                        role = CampaignRole.DM,
                                    )
                                    onDone(null)
                                    showCreateDialog = false
                                    onOpenCampaign(fallback)
                                },
                            )
                        },
                        onFailure = { err ->
                            onDone(err.message?.ifBlank { "Unable to create campaign. Please try again." } ?: "Unable to create campaign.")
                        },
                    )
                }
            },
        )
    }

    if (showJoinDialog) {
        JoinTableDialog(
            onDismiss = { showJoinDialog = false },
            onCreateCharacter = {
                showJoinDialog = false
                onCreateCharacter()
            },
            onJoinCampaign = { code, onDone ->
                scope.launch {
                    campaignRepository.joinCampaignByCode(code).fold(
                        onSuccess = { joined ->
                            campaignRepository.fetchMyCampaigns().fold(
                                onSuccess = { list ->
                                    campaigns = list
                                    statusError = null
                                    onDone(null)
                                    showJoinDialog = false
                                    list.firstOrNull { it.id == joined.campaignId }?.let(onOpenCampaign)
                                },
                                onFailure = { err ->
                                    onDone(err.message ?: "Joined, but failed to refresh campaigns.")
                                },
                            )
                        },
                        onFailure = { err ->
                            val raw = err.message.orEmpty()
                            val friendly = when {
                                raw.contains("not found", ignoreCase = true) ||
                                    raw.contains("invalid", ignoreCase = true) ->
                                    "Invite code not found. Double-check the code with your DM."
                                raw.contains("full", ignoreCase = true) ->
                                    "This campaign table is already full."
                                raw.contains("disabled", ignoreCase = true) ->
                                    "Invites are currently paused for this campaign."
                                else -> raw.ifBlank { "Could not join campaign. Please try again." }
                            }
                            onDone(friendly)
                        },
                    )
                }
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
    val hasAlertBadge = !isArchived && campaign.activeSessionNumber != null
    val sceneBanner = remember(campaign.sceneBannerKey, campaign.name, campaign.id) {
        CampaignSceneBannerCatalog.resolveBanner(campaign.sceneBannerKey, campaign.name, campaign.id)
    }
    val hasPlayerHeroWatermark = !isDm && assignedHero != null
    val surfaceColor = MaterialTheme.colorScheme.surfaceContainer
    val frameAccent = when {
        isArchived -> MaterialTheme.colorScheme.outline
        isDm -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.secondary
    }

    DndPrimaryFantasyPanel(
        containerColor = surfaceColor,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 140.dp),
        ) {
            Image(
                painter = painterResource(id = sceneBanner.drawableRes),
                contentDescription = sceneBanner.title,
                contentScale = ContentScale.Crop,
                alpha = if (hasPlayerHeroWatermark) (if (isDark) 0.56f else 0.72f) else (if (isDark) 0.78f else 0.90f),
                modifier = Modifier.matchParentSize(),
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            0.0f to surfaceColor.copy(alpha = if (isDark) 0.94f else 0.90f),
                            0.58f to surfaceColor.copy(alpha = if (isDark) 0.76f else 0.66f),
                            1.0f to surfaceColor.copy(alpha = if (hasPlayerHeroWatermark) (if (isDark) 0.44f else 0.36f) else (if (isDark) 0.14f else 0.08f)),
                        ),
                    ),
            )
            // RIGHT-SIDE CHARACTER PREVIEW (PLAYER) OR SUBTLE DM CREST WATERMARK
            if (isDm) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_gi_crown),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.24f else 0.20f),
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 24.dp)
                        .size(64.dp),
                )
            } else if (assignedHero != null) {
                Hero2DHalfBodyWatermark(
                    species = assignedHero.species,
                    className = assignedHero.className,
                    appearance = assignedHero.resolvedAvatarAppearance(),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 18.dp)
                        .width(126.dp)
                        .height(136.dp)
                        .graphicsLayer { alpha = if (isDark) 0.88f else 0.86f },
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

            if (hasAlertBadge) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xCC12100E),
                    border = BorderStroke(1.dp, Color(0xFFD9383A).copy(alpha = 0.78f)),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 12.dp, end = 14.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(start = 5.dp, end = 9.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(15.dp)
                                .background(Color(0xFFD9383A), CircleShape),
                        ) {
                            Text(
                                text = "!",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color.White,
                            )
                        }
                        Text(
                            text = "LIVE · S#${campaign.activeSessionNumber}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                        )
                    }
                }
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_gi_compass),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(12.dp),
                        )
                        Text(
                            text = sceneBanner.title,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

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
                            val hpRatio = (campaign.assignedHeroCurrentHp.toFloat() / campaign.assignedHeroMaxHp.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
                            Surface(
                                shape = CircleShape,
                                color = hpColor.copy(alpha = 0.16f),
                                border = BorderStroke(0.8.dp, hpColor.copy(alpha = 0.55f)),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(26.dp)
                                            .height(5.dp)
                                            .clip(CircleShape)
                                            .background(hpColor.copy(alpha = 0.25f)),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .height(5.dp)
                                                .fillMaxWidth(hpRatio)
                                                .clip(CircleShape)
                                                .background(hpColor),
                                        )
                                    }
                                    Text(
                                        text = "${campaign.assignedHeroCurrentHp}/${campaign.assignedHeroMaxHp} HP",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = hpColor,
                                    )
                                }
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

    DndSecondaryFantasyPanel(
        containerColor = surfaceColor,
        accentColor = accentColor,
        onClick = { if (enabled) onClick() },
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
    Column(
        modifier = Modifier.padding(top = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        DndRpgSectionHeader(
            title = "YOUR HERO ROSTER (${characters.size})",
            trailing = if (characters.isNotEmpty()) {
                {
                    Text(
                        text = "View All ›",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(onClick = onViewAllCharacters)
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
            } else {
                null
            },
        )

        val rosterListState = rememberLazyListState()
        val firstHeroId = characters.firstOrNull()?.id
        LaunchedEffect(firstHeroId) {
            if (firstHeroId != null) {
                rosterListState.scrollToItem(0)
            }
        }

        LazyRow(
            state = rosterListState,
            horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
        ) {
            lazyRowItems(
                items = characters,
                key = { it.id },
                contentType = { "hero_roster_tile" },
            ) { hero ->
                DndSecondaryFantasyPanel(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    accentColor = MaterialTheme.colorScheme.primary,
                    onClick = { onSelectCharacter(hero) },
                    modifier = Modifier
                        .width(128.dp)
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
                DndSecondaryFantasyPanel(
                    onClick = onCreateCharacter,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.78f),
                    accentColor = MaterialTheme.colorScheme.primary,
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
                                    contentDescription = "Create New Hero",
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Create Hero",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = "Sanctuary",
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
    speciesCount: Int,
    classesCount: Int,
    conditionsCount: Int,
    onOpenSanctuary: () -> Unit,
    onJoinTable: () -> Unit,
    onHostTable: () -> Unit,
) {
    val isDark = DndThemeTokens.isDark
    val surfaceColor = MaterialTheme.colorScheme.surfaceContainer

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        DndRpgSectionHeader(
            title = "AT THE TABLE",
            trailing = {
                Text(
                    text = "Open Sanctuary ›",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onOpenSanctuary)
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                )
            },
        )

        Surface(
            color = surfaceColor,
            shape = MaterialTheme.shapes.large,
            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.42f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Image(
                    painter = painterResource(
                        id = if (isDark) R.drawable.ui_banner_home_tavern else R.drawable.ui_banner_home_tavern_vellum,
                    ),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    alpha = if (isDark) 0.16f else 0.22f,
                    modifier = Modifier.matchParentSize(),
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    surfaceColor.copy(alpha = if (isDark) 0.86f else 0.80f),
                                    surfaceColor.copy(alpha = if (isDark) 0.94f else 0.90f),
                                ),
                            ),
                        ),
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(DndDimens.md),
                    verticalArrangement = Arrangement.spacedBy(DndDimens.sm),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
                    ) {
                        QuickStepTile(
                            step = "1",
                            iconRes = R.drawable.ic_gi_hood,
                            title = "Build Hero",
                            caption = "Pick species, class & look",
                            accentColor = MaterialTheme.colorScheme.primary,
                            onClick = onOpenSanctuary,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                        )
                        QuickStepTile(
                            step = "2",
                            iconRes = R.drawable.ic_gi_tower_flag,
                            title = "Join Table",
                            caption = "Host as DM or enter code",
                            accentColor = MaterialTheme.colorScheme.secondary,
                            onClick = onJoinTable,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                        )
                        QuickStepTile(
                            step = "3",
                            iconRes = R.drawable.ic_gi_crossed_swords,
                            title = "Play Live",
                            caption = "Sync HP, rolls & turns",
                            accentColor = MaterialTheme.colorScheme.primary,
                            onClick = onHostTable,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                        )
                    }

                    if (speciesCount > 0 || classesCount > 0 || conditionsCount > 0) {
                        Image(
                            painter = painterResource(id = R.drawable.ui_divider_auth_emerald),
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(18.dp),
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RulesCatalogChip(
                                iconRes = R.drawable.ic_gi_hood,
                                label = "$speciesCount Species",
                                modifier = Modifier.weight(1f),
                            )
                            RulesCatalogChip(
                                iconRes = R.drawable.ic_gi_spell_book,
                                label = "$classesCount Classes",
                                modifier = Modifier.weight(1f),
                            )
                            RulesCatalogChip(
                                iconRes = R.drawable.ic_gi_magic_swirl,
                                label = "$conditionsCount Conditions",
                                modifier = Modifier.weight(1f),
                            )
                        }
                        Text(
                            text = "D&D 5e (2024) Offline Rules Ready",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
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
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.78f),
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.32f)),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Surface(
                    shape = CircleShape,
                    color = accentColor.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.40f)),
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
                Surface(
                    shape = CircleShape,
                    color = accentColor,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(15.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = step,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                    }
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
            Text(
                text = caption,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun RulesCatalogChip(
    @DrawableRes iconRes: Int,
    label: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.42f)),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(12.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}


@Composable
private fun HostTableDialog(
    onDismiss: () -> Unit,
    onCreateCampaign: (name: String, maxPlayers: Int, onDone: (error: String?) -> Unit) -> Unit,
) {
    val focusManager = LocalFocusManager.current
    var name by rememberSaveable { mutableStateOf("") }
    var maxPlayers by rememberSaveable { mutableIntStateOf(6) }
    var nameError by remember { mutableStateOf<String?>(null) }
    var submitError by remember { mutableStateOf<String?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }

    fun attemptSubmit() {
        if (isSubmitting) return
        val trimmed = name.trim()
        if (trimmed.isEmpty()) {
            nameError = "Enter a name for your campaign table."
            return
        }
        if (trimmed.length < 2) {
            nameError = "Campaign name must be at least 2 characters."
            return
        }
        focusManager.clearFocus()
        nameError = null
        submitError = null
        isSubmitting = true
        onCreateCampaign(trimmed, maxPlayers) { err ->
            isSubmitting = false
            if (err != null) {
                submitError = err
            }
        }
    }

    Dialog(onDismissRequest = { if (!isSubmitting) onDismiss() }) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainer,
            shape = MaterialTheme.shapes.extraLarge,
            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp),
        ) {
            Column(
                modifier = Modifier.padding(DndDimens.lg),
                verticalArrangement = Arrangement.spacedBy(DndDimens.md),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.50f)),
                        modifier = Modifier.size(44.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_gi_crown),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Host a Campaign Table",
                            style = DndTextStyles.titleBar,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "You'll enter as DM with a reusable invite code.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        enabled = !isSubmitting,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                        )
                    }
                }

                submitError?.let { err ->
                    StatusFeedbackBanner(
                        severity = BannerSeverity.ERROR,
                        message = err,
                    )
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        nameError = null
                        submitError = null
                    },
                    label = { Text("Campaign Name") },
                    placeholder = { Text("e.g. Shadows over Phandalin") },
                    leadingIcon = {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_gi_tower_flag),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                    },
                    isError = nameError != null,
                    supportingText = nameError?.let { msg -> { Text(msg) } },
                    singleLine = true,
                    enabled = !isSubmitting,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = { attemptSubmit() },
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )

                // Interactive Party Capacity Stepper + Presets
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Max Players",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Surface(
                                onClick = { if (!isSubmitting && maxPlayers > 1) maxPlayers -= 1 },
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.size(34.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Remove,
                                        contentDescription = "Decrease max players",
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                            Text(
                                text = "$maxPlayers",
                                style = DndTextStyles.statCompact,
                                color = MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.width(34.dp),
                            )
                            Surface(
                                onClick = { if (!isSubmitting && maxPlayers < 20) maxPlayers += 1 },
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.size(34.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = "Increase max players",
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listOf(4, 6, 8).forEach { preset ->
                            val picked = maxPlayers == preset
                            Surface(
                                onClick = { if (!isSubmitting) maxPlayers = preset },
                                shape = CircleShape,
                                color = if (picked) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerHigh
                                },
                                border = BorderStroke(
                                    1.dp,
                                    if (picked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                ),
                                modifier = Modifier.weight(1f),
                            ) {
                                Text(
                                    text = "$preset Players",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (picked) FontWeight.SemiBold else FontWeight.Normal,
                                    color = if (picked) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 7.dp),
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        enabled = !isSubmitting,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .weight(0.75f)
                            .height(DndDimens.minTouchTarget),
                    ) {
                        Text("Cancel")
                    }
                    BevelPrimaryButton(
                        text = "Create & Enter",
                        onClick = ::attemptSubmit,
                        loading = isSubmitting,
                        modifier = Modifier.weight(1.25f),
                    )
                }
            }
        }
    }
}

@Composable
private fun JoinTableDialog(
    onDismiss: () -> Unit,
    onCreateCharacter: () -> Unit,
    onJoinCampaign: (code: String, onDone: (error: String?) -> Unit) -> Unit,
) {
    val focusManager = LocalFocusManager.current
    val clipboard = LocalClipboardManager.current
    var code by rememberSaveable { mutableStateOf("") }
    var codeError by remember { mutableStateOf<String?>(null) }
    var submitError by remember { mutableStateOf<String?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }

    fun attemptJoin() {
        if (isSubmitting) return
        val cleaned = code.trim().uppercase()
        if (cleaned.isEmpty()) {
            codeError = "Enter the invite code from your DM."
            return
        }
        if (cleaned.length < 4) {
            codeError = "Invite code looks too short."
            return
        }
        focusManager.clearFocus()
        codeError = null
        submitError = null
        isSubmitting = true
        onJoinCampaign(cleaned) { err ->
            isSubmitting = false
            if (err != null) {
                submitError = err
            }
        }
    }

    Dialog(onDismissRequest = { if (!isSubmitting) onDismiss() }) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainer,
            shape = MaterialTheme.shapes.extraLarge,
            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.60f)),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp),
        ) {
            Column(
                modifier = Modifier.padding(DndDimens.lg),
                verticalArrangement = Arrangement.spacedBy(DndDimens.md),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.50f)),
                        modifier = Modifier.size(44.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_gi_key),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Join via Invite Code",
                            style = DndTextStyles.titleBar,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Enter your DM's room code. Pick your hero inside.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        enabled = !isSubmitting,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                        )
                    }
                }

                submitError?.let { err ->
                    StatusFeedbackBanner(
                        severity = BannerSeverity.ERROR,
                        message = err,
                    )
                }

                OutlinedTextField(
                    value = code,
                    onValueChange = { raw ->
                        code = raw.uppercase().filter { it.isLetterOrDigit() || it == '-' }.take(16)
                        codeError = null
                        submitError = null
                    },
                    label = { Text("Invite Code") },
                    placeholder = { Text("e.g. ABCD-1234") },
                    leadingIcon = {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_gi_key),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(18.dp),
                        )
                    },
                    trailingIcon = {
                        IconButton(
                            enabled = !isSubmitting,
                            onClick = {
                                val pasted = clipboard.getText()?.text
                                    ?.trim()
                                    ?.uppercase()
                                    ?.filter { it.isLetterOrDigit() || it == '-' }
                                    ?.take(16)
                                    .orEmpty()
                                if (pasted.isNotEmpty()) {
                                    code = pasted
                                    codeError = null
                                    submitError = null
                                }
                            },
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentPaste,
                                contentDescription = "Paste invite code",
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    },
                    isError = codeError != null,
                    supportingText = codeError?.let { msg -> { Text(msg) } },
                    singleLine = true,
                    enabled = !isSubmitting,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Characters,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = { attemptJoin() },
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        enabled = !isSubmitting,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .weight(0.75f)
                            .height(DndDimens.minTouchTarget),
                    ) {
                        Text("Cancel")
                    }
                    BevelPrimaryButton(
                        text = "Join & Enter",
                        onClick = ::attemptJoin,
                        loading = isSubmitting,
                        modifier = Modifier.weight(1.25f),
                    )
                }

                OutlinedButton(
                    onClick = onCreateCharacter,
                    enabled = !isSubmitting,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = DndDimens.minTouchTarget),
                ) {
                    Text("+ Create New Hero First")
                }
            }
        }
    }
}
