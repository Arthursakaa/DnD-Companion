package com.dndcompanion.feature.dm

import android.content.ClipData
import android.content.ClipboardManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dndcompanion.R
import com.dndcompanion.core.data.repository.PartyMemberRosterItem
import com.dndcompanion.core.data.rules.SrdArtMapper
import com.dndcompanion.core.designsystem.BannerSeverity
import com.dndcompanion.core.designsystem.BevelPrimaryButton
import com.dndcompanion.core.designsystem.DndCoinIcon
import com.dndcompanion.core.designsystem.DndCoinInlinePill
import com.dndcompanion.core.designsystem.DndDimens
import com.dndcompanion.core.designsystem.DndRpgSectionHeader
import com.dndcompanion.core.designsystem.DndSectionHeader
import com.dndcompanion.core.designsystem.DndTextStyles
import com.dndcompanion.core.designsystem.DndThemeTokens
import com.dndcompanion.core.designsystem.OrnamentalCard
import com.dndcompanion.core.designsystem.StatusFeedbackBanner
import com.dndcompanion.core.model.CampaignSceneBannerCatalog

/**
 * SCR-D01 — DM Control Center & Party Cockpit (Design v0.4).
 * Matches scr-d01-mobile.png: Session Control, Copyable Invite Code, Encounter Banner,
 * and Party Roster with >=48.dp [LV X], [HP], and [FX] action buttons.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DmControlTabContent(
    state: DmCampaignUiState,
    contentPadding: PaddingValues,
    onToggleSession: () -> Unit,
    onOpenSessions: () -> Unit,
    onSelectSceneBanner: (String) -> Unit = {},
    onJumpToCombat: () -> Unit,
    onJumpToSettings: () -> Unit,
    onEditHp: (PartyMemberRosterItem) -> Unit,
    onEditEffects: (PartyMemberRosterItem) -> Unit,
    onEditLevel: (PartyMemberRosterItem) -> Unit,
    onGrantLoot: (PartyMemberRosterItem) -> Unit = {},
    onEditCoins: (PartyMemberRosterItem) -> Unit = {},
    onApproveCoinRequest: (PartyMemberRosterItem, String) -> Unit = { _, _ -> },
    onRejectCoinRequest: (PartyMemberRosterItem, String) -> Unit = { _, _ -> },
    onOpenMerchantShop: () -> Unit = {},
    onCloseMerchantShop: () -> Unit = {},
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var showScenePicker by remember { mutableStateOf(false) }
    val activeSceneBanner = remember(state.campaign.sceneBannerKey, state.campaign.name, state.campaign.id) {
        CampaignSceneBannerCatalog.resolveBanner(
            state.campaign.sceneBannerKey,
            state.campaign.name,
            state.campaign.id,
        )
    }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 340.dp),
        contentPadding = PaddingValues(
            start = DndDimens.lg,
            end = DndDimens.lg,
            top = contentPadding.calculateTopPadding() + DndDimens.md,
            bottom = contentPadding.calculateBottomPadding() + DndDimens.xl,
        ),
        horizontalArrangement = Arrangement.spacedBy(DndDimens.md),
        verticalArrangement = Arrangement.spacedBy(DndDimens.md),
        modifier = modifier
            .fillMaxSize()
            .consumeWindowInsets(contentPadding),
    ) {
        state.errorMessage?.let { err ->
            item(key = "dm_error", contentType = "banner", span = { GridItemSpan(maxLineSpan) }) {
                StatusFeedbackBanner(
                    severity = BannerSeverity.ERROR,
                    message = err,
                    actionLabel = "Retry",
                    onAction = onRetry,
                )
            }
        }

        // 1. Session Control Card
        item(key = "dm_session_card", contentType = "session_card", span = { GridItemSpan(maxLineSpan) }) {
            val activeSession = state.activeSession
            OrnamentalCard(
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                borderColor = if (activeSession != null) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_gi_campfire),
                                contentDescription = null,
                                tint = if (activeSession != null) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = activeSession?.let { "Session #${it.sessionNumber} · Live" } ?: "No Active Session",
                                style = DndTextStyles.titleBar,
                                color = if (activeSession != null) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        Text(
                            text = if (activeSession != null) "State Saved" else "Prep Mode",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
                    ) {
                        if (activeSession != null) {
                            Button(
                                onClick = onToggleSession,
                                enabled = !state.isArchived && !state.isSubmitting,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.errorContainer,
                                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                                ),
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier
                                    .weight(1.2f)
                                    .defaultMinSize(minHeight = DndDimens.minTouchTarget),
                            ) {
                                Icon(Icons.Rounded.Stop, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("End Session")
                            }
                        } else {
                            BevelPrimaryButton(
                                text = "Start Session",
                                onClick = onToggleSession,
                                enabled = !state.isArchived,
                                loading = state.isSubmitting,
                                modifier = Modifier.weight(1.2f),
                            )
                        }
                        OutlinedButton(
                            onClick = onOpenSessions,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = DndDimens.minTouchTarget),
                        ) {
                            Text("Sessions (${state.sessions.size})")
                        }
                    }
                }
            }
        }

        // 1B. DM Campaign Scene Banner Card (Syncs to Players' Home & TopBar so everyone remembers last location)
        item(key = "dm_scene_banner_card", contentType = "scene_card", span = { GridItemSpan(maxLineSpan) }) {
            val isDark = DndThemeTokens.isDark
            val scrimBase = MaterialTheme.colorScheme.surfaceContainer
            Surface(
                onClick = { if (!state.isArchived) showScenePicker = true },
                color = scrimBase,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
                shadowElevation = 3.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(104.dp),
                ) {
                    Image(
                        painter = painterResource(id = activeSceneBanner.drawableRes),
                        contentDescription = activeSceneBanner.title,
                        contentScale = ContentScale.Crop,
                        alpha = if (isDark) 0.85f else 0.94f,
                        modifier = Modifier.matchParentSize(),
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    0.0f to scrimBase.copy(alpha = if (isDark) 0.94f else 0.90f),
                                    0.62f to scrimBase.copy(alpha = if (isDark) 0.68f else 0.56f),
                                    1.0f to scrimBase.copy(alpha = 0.16f),
                                ),
                            ),
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_gi_compass),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(13.dp),
                                )
                                Text(
                                    text = "SESSION LOCATION BANNER",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.7.sp,
                                    ),
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                            Text(
                                text = activeSceneBanner.title,
                                style = DndTextStyles.titleBar,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${activeSceneBanner.biomeTag} · Synced to all Players",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (!state.isArchived) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.94f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                            ) {
                                Text(
                                    text = "Change Scene",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Copyable Campaign Invite Code Card
        item(key = "dm_invite_card", contentType = "invite_card", span = { GridItemSpan(maxLineSpan) }) {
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
                    Column(modifier = Modifier.weight(1f)) {
                        DndSectionHeader("CAMPAIGN INVITE CODE")
                        Text(
                            text = state.campaign.inviteCode.ifBlank { "—" },
                            style = DndTextStyles.statValue,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(DndDimens.xs)) {
                        OutlinedButton(
                            onClick = {
                                val cm = context.getSystemService(ClipboardManager::class.java)
                                cm?.setPrimaryClip(ClipData.newPlainText("Invite Code", state.campaign.inviteCode))
                            },
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.defaultMinSize(minHeight = DndDimens.minTouchTarget),
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy Invite Code", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Copy")
                        }
                        OutlinedButton(
                            onClick = onJumpToSettings,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.defaultMinSize(minHeight = DndDimens.minTouchTarget),
                        ) {
                            Text("Manage")
                        }
                    }
                }
            }
        }

        // 3. Encounter Quick-Jump Banner
        item(key = "dm_encounter_banner", contentType = "encounter_banner", span = { GridItemSpan(maxLineSpan) }) {
            Surface(
                onClick = onJumpToCombat,
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = DndDimens.minTouchTarget),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = DndDimens.md, vertical = DndDimens.md),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_gi_crossed_swords),
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = state.activeEncounter?.let {
                                "Combat Live · Round ${it.roundNumber} · ${state.initiativeEntries.size} Combatants"
                            } ?: "Prep Encounter · Tap to Open Combat Tracker",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                }
            }
        }

        // 3b. Tactical Command Strip
        item(key = "dm_tactical_strip", contentType = "metrics", span = { GridItemSpan(maxLineSpan) }) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp, horizontal = DndDimens.md),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("${state.partyRoster.size}", style = DndTextStyles.statValue, color = MaterialTheme.colorScheme.primary)
                        Text("Party", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("${state.encounterMonsters.size}", style = DndTextStyles.statValue, color = MaterialTheme.colorScheme.tertiary)
                        Text("Monsters", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = state.activeEncounter?.let { "R${it.roundNumber}" } ?: "Prep",
                            style = DndTextStyles.statValue,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                        Text("Encounter", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // 3.4 DM Live Merchant Shop Control Card
        item(key = "dm_merchant_shop_card", contentType = "merchant_shop", span = { GridItemSpan(maxLineSpan) }) {
            val activeShop = state.activeMerchantShop
            val shopAccent = activeShop?.let { Color(it.preset.accentHex) } ?: MaterialTheme.colorScheme.primary
            Surface(
                onClick = if (!state.isArchived) onOpenMerchantShop else ({}),
                color = if (activeShop != null) shopAccent.copy(alpha = if (DndThemeTokens.isDark) 0.16f else 0.12f)
                else MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                    width = if (activeShop != null) 1.4.dp else 1.dp,
                    color = if (activeShop != null) shopAccent.copy(alpha = 0.70f) else MaterialTheme.colorScheme.outlineVariant,
                ),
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
                            shape = RoundedCornerShape(11.dp),
                            color = shopAccent.copy(alpha = 0.20f),
                            border = BorderStroke(1.dp, shopAccent.copy(alpha = 0.55f)),
                            modifier = Modifier.size(40.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource(id = activeShop?.preset?.iconRes ?: R.drawable.ic_rpg_pack),
                                    contentDescription = null,
                                    tint = shopAccent,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = if (activeShop != null) "SHOP OPEN · ${activeShop.preset.title}" else "Merchant Shop (Pop-Up)",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = if (activeShop != null) {
                                    "${activeShop.priceTierLabel} · Live on Players' screens"
                                } else {
                                    "Open a 3D Blacksmith, Alchemist, Market, or Arcane Shop"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (activeShop != null) shopAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (activeShop != null && !state.isArchived) {
                            Surface(
                                onClick = onCloseMerchantShop,
                                color = MaterialTheme.colorScheme.errorContainer,
                                shape = RoundedCornerShape(10.dp),
                            ) {
                                Text(
                                    text = "Close",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                )
                            }
                        }
                        if (!state.isArchived) {
                            Surface(
                                onClick = onOpenMerchantShop,
                                color = shopAccent,
                                shape = RoundedCornerShape(10.dp),
                            ) {
                                Text(
                                    text = if (activeShop != null) "Switch" else "Open",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color(0xFF1A1510),
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3.5 Pending Player Coin Requests (DM Approval Queue)
        val pendingCoinItems = state.partyRoster.flatMap { hero ->
            hero.state.pendingCoinRequests.map { req -> hero to req }
        }
        if (pendingCoinItems.isNotEmpty()) {
            item(key = "dm_coin_requests", contentType = "coin_requests", span = { GridItemSpan(maxLineSpan) }) {
                val amberAccent = Color(0xFFE8A44A)
                Surface(
                    color = amberAccent.copy(alpha = if (DndThemeTokens.isDark) 0.14f else 0.11f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.3.dp, amberAccent.copy(alpha = 0.65f)),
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
                            Text(
                                text = "COIN REQUESTS AWAITING APPROVAL (${pendingCoinItems.size})",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp,
                                ),
                                color = amberAccent,
                            )
                        }
                        pendingCoinItems.forEach { (hero, req) ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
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
                                        DndCoinIcon(type = req.coinType, size = 24.dp)
                                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                            Text(
                                                text = "${hero.name} · ${req.formattedSummary()}",
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                text = req.note.ifBlank { "Player requested coin addition" },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Surface(
                                            onClick = { onRejectCoinRequest(hero, req.id) },
                                            enabled = !state.isArchived && !state.isSubmitting,
                                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                            shape = RoundedCornerShape(8.dp),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                        ) {
                                            Text(
                                                text = "Deny",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                            )
                                        }
                                        Surface(
                                            onClick = { onApproveCoinRequest(hero, req.id) },
                                            enabled = !state.isArchived && !state.isSubmitting,
                                            color = Color(0xFF2E8B57),
                                            shape = RoundedCornerShape(8.dp),
                                        ) {
                                            Text(
                                                text = "Approve",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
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

        // 4. Party Roster Header
        item(key = "dm_roster_header", contentType = "header", span = { GridItemSpan(maxLineSpan) }) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val heroWord = if (state.partyRoster.size == 1) "HERO" else "HEROES"
                DndSectionHeader("PARTY ROSTER (${state.partyRoster.size} $heroWord)")
                Text(
                    text = "Tap LV, HP, or FX",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        if (state.partyRoster.isEmpty()) {
            item(key = "dm_empty_party", contentType = "empty", span = { GridItemSpan(maxLineSpan) }) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(DndDimens.lg),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        DndSectionHeader("WAITING FOR PLAYERS")
                        Text(
                            text = "Share your invite code (${state.campaign.inviteCode}) so players can join and assign their heroes.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        } else {
            items(
                items = state.partyRoster,
                key = { it.state.id },
                contentType = { "party_card" },
            ) { hero ->
                DmPartyRosterCard(
                    hero = hero,
                    enabled = !state.isArchived,
                    onEditLevel = { onEditLevel(hero) },
                    onEditHp = { onEditHp(hero) },
                    onEditEffects = { onEditEffects(hero) },
                    onGrantLoot = { onGrantLoot(hero) },
                    onEditCoins = { onEditCoins(hero) },
                )
            }
        }
    }

    if (showScenePicker) {
        ModalBottomSheet(
            onDismissRequest = { showScenePicker = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                DndRpgSectionHeader(
                    title = "CHOOSE SESSION LOCATION",
                    trailing = {
                        Text(
                            text = "${CampaignSceneBannerCatalog.all.size} Scenes",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    },
                )
                Text(
                    text = "Set where the party is right now. Syncs to every Player's Guild Hall banner and campaign header.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(bottom = 28.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(440.dp),
                ) {
                    items(
                        items = CampaignSceneBannerCatalog.all,
                        key = { it.key },
                    ) { scene ->
                        val isSelected = scene.key == activeSceneBanner.key
                        Surface(
                            onClick = {
                                onSelectSceneBanner(scene.key)
                                showScenePicker = false
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                            ),
                            shadowElevation = if (isSelected) 4.dp else 1.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(106.dp),
                        ) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                Image(
                                    painter = painterResource(id = scene.drawableRes),
                                    contentDescription = scene.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                0.0f to Color.Transparent,
                                                0.45f to Color(0xFF0E0D0C).copy(alpha = 0.28f),
                                                1.0f to Color(0xFF0E0D0C).copy(alpha = 0.88f),
                                            ),
                                        ),
                                )
                                if (isSelected) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.primary,
                                        shape = CircleShape,
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(6.dp),
                                    ) {
                                        Text(
                                            text = "Active",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 9.5.sp,
                                                fontWeight = FontWeight.Bold,
                                            ),
                                            color = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                        )
                                    }
                                }
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(horizontal = 9.dp, vertical = 7.dp),
                                ) {
                                    Text(
                                        text = scene.title,
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = Color(0xFFF5EFE6),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = scene.biomeTag,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                        color = Color(0xFFD6C4A4),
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

@Composable
private fun DmPartyRosterCard(
    hero: PartyMemberRosterItem,
    enabled: Boolean,
    onEditLevel: () -> Unit,
    onEditHp: () -> Unit,
    onEditEffects: () -> Unit,
    onGrantLoot: () -> Unit,
    onEditCoins: () -> Unit,
) {
    val isDying = hero.state.currentHp <= 0
    val artRes = SrdArtMapper.portraitForPreset(
        presetId = hero.avatarPresetId,
        speciesFallback = hero.species,
        classFallback = hero.className,
    )

    Surface(
        color = if (isDying) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(
            width = 1.dp,
            color = if (isDying) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(DndDimens.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
        ) {
            Surface(
                shape = CircleShape,
                border = BorderStroke(
                    width = 1.5.dp,
                    color = if (isDying) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                ),
                modifier = Modifier.size(50.dp),
            ) {
                Image(
                    painter = painterResource(id = artRes),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = hero.name,
                    style = DndTextStyles.titleBar,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "AC ${hero.baseAc} · ${hero.className}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                val hpProgress = if (hero.state.maxHp > 0) {
                    (hero.state.currentHp.toFloat() / hero.state.maxHp.toFloat()).coerceIn(0f, 1f)
                } else {
                    0f
                }
                val hpBarColor = when {
                    isDying -> MaterialTheme.colorScheme.error
                    hpProgress <= 0.5f -> DndThemeTokens.extendedColors.hpBloodied
                    else -> DndThemeTokens.extendedColors.hpHealthy
                }
                LinearProgressIndicator(
                    progress = { hpProgress },
                    color = hpBarColor,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(MaterialTheme.shapes.extraSmall),
                )
                Text(
                    text = if (isDying) {
                        "0 / ${hero.state.maxHp} HP · S:${hero.state.deathSaveSuccesses}/3 F:${hero.state.deathSaveFailures}/3"
                    } else {
                        "HP ${hero.state.currentHp} / ${hero.state.maxHp}" +
                            if (hero.state.tempHp > 0) " (+${hero.state.tempHp})" else ""
                    },
                    style = DndTextStyles.statCompact,
                    color = hpBarColor,
                )
                if (hero.effects.isNotEmpty()) {
                    Text(
                        text = hero.effects.joinToString(" · ") { it.name },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.tertiary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                DndCoinInlinePill(
                    pouch = hero.state.coinPouch,
                    pendingCount = hero.state.pendingCoinRequests.size,
                    onClick = if (enabled) onEditCoins else null,
                )
            }

            // >=48.dp DM Quick Action Buttons: [LV X], [HP], [FX]
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(
                    onClick = onEditLevel,
                    enabled = enabled,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.defaultMinSize(minWidth = DndDimens.minTouchTarget, minHeight = DndDimens.minTouchTarget),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Text("LV ${hero.state.campaignLevel}", style = DndTextStyles.statCompact)
                    }
                }
                Surface(
                    onClick = onEditHp,
                    enabled = enabled,
                    color = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.defaultMinSize(minWidth = DndDimens.minTouchTarget, minHeight = DndDimens.minTouchTarget),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Text("HP", style = MaterialTheme.typography.labelLarge)
                    }
                }
                Surface(
                    onClick = onEditEffects,
                    enabled = enabled,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    shape = MaterialTheme.shapes.small,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.defaultMinSize(minWidth = DndDimens.minTouchTarget, minHeight = DndDimens.minTouchTarget),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Text("FX", style = MaterialTheme.typography.labelMedium)
                    }
                }
                Surface(
                    onClick = onGrantLoot,
                    enabled = enabled,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.defaultMinSize(minWidth = DndDimens.minTouchTarget, minHeight = DndDimens.minTouchTarget),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Text("Loot", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}
