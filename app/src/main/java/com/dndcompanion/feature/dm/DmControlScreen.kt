package com.dndcompanion.feature.dm

import android.content.ClipData
import android.content.ClipboardManager
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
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
import androidx.compose.runtime.LaunchedEffect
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
import com.dndcompanion.core.designsystem.BannerSeverity
import com.dndcompanion.core.designsystem.BevelPrimaryButton
import com.dndcompanion.core.designsystem.DndCoinIcon
import com.dndcompanion.core.designsystem.DndCoinInlinePill
import com.dndcompanion.core.designsystem.DndDimens
import com.dndcompanion.core.designsystem.DndRpgSectionHeader
import com.dndcompanion.core.designsystem.DndRpgTacticalCard
import com.dndcompanion.core.designsystem.DndSectionHeader
import com.dndcompanion.core.designsystem.DndTextStyles
import com.dndcompanion.core.designsystem.DndThemeTokens
import com.dndcompanion.core.designsystem.Hero2DAvatarPortrait
import com.dndcompanion.core.designsystem.StatusFeedbackBanner
import com.dndcompanion.core.model.CampaignSceneBannerCatalog
import kotlinx.coroutines.delay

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
    var inviteCopied by remember { mutableStateOf(false) }
    LaunchedEffect(inviteCopied) {
        if (inviteCopied) {
            delay(2000)
            inviteCopied = false
        }
    }
    val activeSceneBanner = remember(state.campaign.sceneBannerKey, state.campaign.name, state.campaign.id) {
        CampaignSceneBannerCatalog.resolveBanner(
            state.campaign.sceneBannerKey,
            state.campaign.name,
            state.campaign.id,
        )
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .consumeWindowInsets(contentPadding),
        contentAlignment = Alignment.TopCenter,
    ) {
        val isTablet = maxWidth >= 760.dp

    LazyVerticalGrid(
        columns = if (isTablet) GridCells.Fixed(2) else GridCells.Fixed(1),
        contentPadding = PaddingValues(
            start = DndDimens.lg,
            end = DndDimens.lg,
            top = contentPadding.calculateTopPadding() + DndDimens.md,
            bottom = contentPadding.calculateBottomPadding() + DndDimens.xl,
        ),
        horizontalArrangement = Arrangement.spacedBy(DndDimens.md),
        verticalArrangement = Arrangement.spacedBy(DndDimens.md),
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 1120.dp),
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

        // 1. War Table "Next Move" Command Card (Zero corner border collision)
        item(
            key = "dm_session_card",
            contentType = "session_card",
            span = if (isTablet) null else ({ GridItemSpan(maxLineSpan) }),
        ) {
            val activeSession = state.activeSession
            val cardAccent = if (activeSession != null) {
                MaterialTheme.colorScheme.secondary
            } else {
                MaterialTheme.colorScheme.primary
            }
            DndRpgTacticalCard(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                accentColor = cardAccent,
                borderColor = cardAccent.copy(alpha = 0.62f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = cardAccent.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, cardAccent.copy(alpha = 0.45f)),
                            modifier = Modifier.size(34.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_gi_campfire),
                                    contentDescription = null,
                                    tint = cardAccent,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text(
                                text = activeSession?.let { "Session #${it.sessionNumber} · At the Table" }
                                    ?: "Tavern Doors Closed",
                                style = DndTextStyles.titleBar,
                                color = if (activeSession != null) cardAccent else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "WAR TABLE COMMAND",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.5.sp,
                                    letterSpacing = 0.8.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Surface(
                        shape = CircleShape,
                        color = cardAccent.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, cardAccent.copy(alpha = 0.55f)),
                    ) {
                        Text(
                            text = if (activeSession != null) "Live Table" else "Prep Mode",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = cardAccent,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }

                Text(
                    text = when {
                        state.isArchived -> "This campaign is archived. Reactivate it in Campaign settings to resume."
                        activeSession != null -> "Session live — command the Battle Board or open a Merchant Bazaar."
                        else -> "Open the session when your party is seated, or prep an encounter now."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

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
                                .weight(1.25f)
                                .defaultMinSize(minHeight = DndDimens.minTouchTarget),
                        ) {
                            Icon(Icons.Rounded.Stop, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("End Session")
                        }
                    } else {
                        BevelPrimaryButton(
                            text = "Begin Session",
                            onClick = onToggleSession,
                            enabled = !state.isArchived,
                            loading = state.isSubmitting,
                            modifier = Modifier.weight(1.25f),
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

        // 2. Battle Readiness Card (Tappable -> Jumps to Battle Board)
        item(
            key = "dm_battle_readiness",
            contentType = "battle_readiness",
            span = if (isTablet) null else ({ GridItemSpan(maxLineSpan) }),
        ) {
            val activeEnc = state.activeEncounter
            val downHeroes = state.partyRoster.count { it.state.currentHp <= 0 }
            val readyHeroes = (state.partyRoster.size - downHeroes).coerceAtLeast(0)
            val encounterAccent = if (activeEnc != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary

            Surface(
                onClick = onJumpToCombat,
                color = if (activeEnc != null) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
                } else {
                    MaterialTheme.colorScheme.surfaceContainer
                },
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                    width = if (activeEnc != null) 1.5.dp else 1.dp,
                    color = if (activeEnc != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                ),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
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
                                color = encounterAccent.copy(alpha = 0.18f),
                                border = BorderStroke(1.dp, encounterAccent.copy(alpha = 0.5f)),
                                modifier = Modifier.size(38.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_gi_crossed_swords),
                                        contentDescription = null,
                                        tint = encounterAccent,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = activeEnc?.let {
                                        "Battle Board Live · Round ${it.roundNumber}"
                                    } ?: "Battle Board Ready",
                                    style = DndTextStyles.titleBar,
                                    color = if (activeEnc != null) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = activeEnc?.let {
                                        "${state.initiativeEntries.size} combatants in turn order · Tap to command"
                                    } ?: "Prep monsters, roll initiative & command turns →",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (activeEnc != null) {
                                        MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.82f)
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Open Battle Board",
                            tint = encounterAccent,
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        WarTableMetricPill(
                            label = "Party",
                            value = if (downHeroes > 0) "$downHeroes Down!" else "$readyHeroes/${state.partyRoster.size} Up",
                            accent = if (downHeroes > 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f),
                        )
                        WarTableMetricPill(
                            label = "Foes",
                            value = "${state.encounterMonsters.size}",
                            accent = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.weight(1f),
                        )
                        WarTableMetricPill(
                            label = "Stage",
                            value = activeEnc?.let { "R${it.roundNumber}" } ?: "Prep",
                            accent = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        // 3. Current Scene Banner Card (Syncs to Players' Home & TopBar)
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
                        .height(100.dp),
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
                                    text = "CURRENT SCENE",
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
                                text = "${activeSceneBanner.biomeTag} · Shown to all Players",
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
                                    text = "Change",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. Table Utilities: Invite Code & Merchant Bazaar
        item(key = "dm_invite_card", contentType = "invite_card") {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        DndSectionHeader("TABLE INVITE CODE")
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
                                inviteCopied = true
                            },
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.defaultMinSize(minHeight = DndDimens.minTouchTarget),
                        ) {
                            Icon(
                                imageVector = if (inviteCopied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                                contentDescription = "Copy Invite Code",
                                tint = if (inviteCopied) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (inviteCopied) "Copied!" else "Copy")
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

        item(key = "dm_merchant_shop_card", contentType = "merchant_shop") {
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
                                text = if (activeShop != null) "BAZAAR OPEN · ${activeShop.preset.title}" else "Merchant Bazaar",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = if (activeShop != null) {
                                    "${activeShop.priceTierLabel} · Live on Players' screens"
                                } else {
                                    "Summon a 3D Blacksmith, Alchemist, Market, or Arcane stall"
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

        // 5. Pending Player Coin Requests (DM Treasury Approval Queue)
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
                                text = "TREASURY REQUESTS (${pendingCoinItems.size})",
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
                                        Surface(
                                            shape = CircleShape,
                                            border = BorderStroke(1.dp, amberAccent.copy(alpha = 0.7f)),
                                            modifier = Modifier.size(28.dp),
                                        ) {
                                            Hero2DAvatarPortrait(
                                                species = hero.species,
                                                className = hero.className,
                                                appearance = hero.avatarAppearance,
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .clip(CircleShape),
                                            )
                                        }
                                        DndCoinIcon(type = req.coinType, size = 22.dp)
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

        // 6. Party Roster Header
        item(key = "dm_roster_header", contentType = "header", span = { GridItemSpan(maxLineSpan) }) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val heroWord = if (state.partyRoster.size == 1) "HERO" else "HEROES"
                DndSectionHeader("PARTY ROSTER (${state.partyRoster.size} $heroWord)")
                Text(
                    text = "Tap a hero's tools",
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
                        DndSectionHeader("EMPTY TABLE")
                        Text(
                            text = "No heroes seated yet. Share invite code ${state.campaign.inviteCode} so your party can join.",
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
    } // end BoxWithConstraints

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
private fun WarTableMetricPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.65f),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.30f)),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = value,
                style = DndTextStyles.statCompact,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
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
    val rawProgress = if (hero.state.maxHp > 0) {
        (hero.state.currentHp.toFloat() / hero.state.maxHp.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    val hpProgress by animateFloatAsState(targetValue = rawProgress, label = "party_hp_bar_${hero.state.id}")
    val hpBarColor = when {
        isDying -> MaterialTheme.colorScheme.error
        rawProgress <= 0.5f -> DndThemeTokens.extendedColors.hpBloodied
        else -> DndThemeTokens.extendedColors.hpHealthy
    }
    val speciesLabel = hero.subspecies.ifBlank { hero.species }.ifBlank { "Adventurer" }

    DndRpgTacticalCard(
        containerColor = if (isDying) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceContainer,
        accentColor = if (isDying) MaterialTheme.colorScheme.error else hpBarColor,
        borderColor = if (isDying) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outlineVariant,
        contentPadding = PaddingValues(14.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        // Tier 1: Hero Avatar (with status ring + LV crest) & Core Identity / HP / Coins
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(modifier = Modifier.size(62.dp)) {
                Surface(
                    shape = CircleShape,
                    border = BorderStroke(2.dp, hpBarColor),
                    modifier = Modifier.size(56.dp),
                ) {
                    Hero2DAvatarPortrait(
                        species = hero.species,
                        className = hero.className,
                        appearance = hero.avatarAppearance,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape),
                    )
                }
                Surface(
                    onClick = onEditLevel,
                    enabled = enabled,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                    modifier = Modifier.align(Alignment.BottomEnd),
                ) {
                    Text(
                        text = "LV ${hero.state.campaignLevel}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = hero.name,
                        style = DndTextStyles.titleBar,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    DndCoinInlinePill(
                        pouch = hero.state.coinPouch,
                        pendingCount = hero.state.pendingCoinRequests.size,
                        onClick = if (enabled) onEditCoins else null,
                    )
                }

                Text(
                    text = "AC ${hero.baseAc} · $speciesLabel ${hero.className}".trim(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    LinearProgressIndicator(
                        progress = { hpProgress },
                        color = hpBarColor,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        modifier = Modifier
                            .weight(1f)
                            .height(7.dp)
                            .clip(CircleShape),
                    )
                    Text(
                        text = if (isDying) {
                            "DOWN · S:${hero.state.deathSaveSuccesses} F:${hero.state.deathSaveFailures}"
                        } else {
                            "${hero.state.currentHp}/${hero.state.maxHp}" +
                                if (hero.state.tempHp > 0) " (+${hero.state.tempHp})" else ""
                        },
                        style = DndTextStyles.statCompact,
                        color = hpBarColor,
                    )
                }

                if (hero.effects.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        hero.effects.take(4).forEach { fx ->
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.8f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.4f)),
                            ) {
                                Text(
                                    text = fx.name,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                )
                            }
                        }
                        if (hero.effects.size > 4) {
                            Text(
                                text = "+${hero.effects.size - 4} more",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.tertiary,
                            )
                        }
                    }
                }
            }
        }

        // Tier 2: 4 Evenly-Weighted Tactile RPG Tool Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            PartyRosterToolButton(
                iconRes = R.drawable.ic_gi_heart_beats,
                label = "HP",
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                borderColor = null,
                enabled = enabled,
                onClick = onEditHp,
                modifier = Modifier.weight(1f),
            )
            PartyRosterToolButton(
                iconRes = R.drawable.ic_gi_sparkles,
                label = if (hero.effects.isNotEmpty()) "FX (${hero.effects.size})" else "Effects",
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.onSurface,
                borderColor = MaterialTheme.colorScheme.outlineVariant,
                enabled = enabled,
                onClick = onEditEffects,
                modifier = Modifier.weight(1f),
            )
            PartyRosterToolButton(
                iconRes = R.drawable.ic_rpg_pack,
                label = "Loot",
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                borderColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f),
                enabled = enabled,
                onClick = onGrantLoot,
                modifier = Modifier.weight(1f),
            )
            PartyRosterToolButton(
                iconRes = R.drawable.ic_gi_laurel_crown,
                label = "Level",
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.primary,
                borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                enabled = enabled,
                onClick = onEditLevel,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun PartyRosterToolButton(
    iconRes: Int,
    label: String,
    containerColor: Color,
    contentColor: Color,
    borderColor: Color?,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        color = containerColor,
        contentColor = contentColor,
        shape = RoundedCornerShape(10.dp),
        border = borderColor?.let { BorderStroke(1.dp, it) },
        modifier = modifier.defaultMinSize(minHeight = 44.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = label,
                modifier = Modifier.size(15.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
