package com.dndcompanion.core.designsystem

import android.annotation.SuppressLint
import android.graphics.Color
import android.view.View
import android.view.ViewGroup
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.dndcompanion.core.audio.DndSfx
import com.dndcompanion.core.audio.LocalDndSoundManager
import com.dndcompanion.core.data.rules.Dnd2024RulesEngine
import com.dndcompanion.core.data.rules.Dnd2024SpellCatalog
import com.dndcompanion.core.data.rules.SrdEquipmentItem
import com.dndcompanion.core.model.ActiveMerchantShopState
import com.dndcompanion.core.model.CampaignMerchantCatalog
import com.dndcompanion.core.model.CoinPouch
import com.dndcompanion.core.model.CoinType
import com.dndcompanion.core.model.EquipmentEntry
import org.json.JSONObject

/**
 * Interactive 3D Three.js Merchant Shop Stall WebView.
 * Renders 4 bespoke bazaar stalls (Blacksmith, Alchemist, General Market, Arcane Shop)
 * with animated forge/cauldron/crystal props and Gold Coin Sparkle Burst VFX on buy!
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun ThreeDMerchantStallViewer(
    shopId: String,
    purchaseBurstSeq: Int = 0,
    modifier: Modifier = Modifier,
) {
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var isLoaded by remember { mutableStateOf(false) }

    LaunchedEffect(isLoaded, shopId) {
        if (isLoaded) {
            webViewRef?.evaluateJavascript(
                "if (window.setMerchantShop) { window.setMerchantShop(${JSONObject.quote(shopId)}); }",
                null,
            )
        }
    }

    LaunchedEffect(isLoaded, purchaseBurstSeq) {
        if (isLoaded && purchaseBurstSeq > 0) {
            webViewRef?.evaluateJavascript(
                "if (window.triggerPurchaseBurst) { window.triggerPurchaseBurst(); }",
                null,
            )
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) {
        webViewRef?.evaluateJavascript("if (window.setPaused) { window.setPaused(true); }", null)
        webViewRef?.onPause()
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        webViewRef?.onResume()
        webViewRef?.evaluateJavascript("if (window.setPaused) { window.setPaused(false); }", null)
    }

    DisposableEffect(Unit) {
        onDispose {
            webViewRef?.let { wv ->
                wv.evaluateJavascript("if (window.setPaused) { window.setPaused(true); }", null)
                wv.onPause()
                wv.stopLoading()
                wv.destroy()
            }
            webViewRef = null
            isLoaded = false
        }
    }

    AndroidView(
        modifier = modifier,
        factory = { context ->
            WebView(context).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT,
                )
                setBackgroundColor(Color.TRANSPARENT)
                setLayerType(View.LAYER_TYPE_HARDWARE, null)
                overScrollMode = View.OVER_SCROLL_NEVER
                settings.javaScriptEnabled = true
                settings.allowFileAccess = true
                settings.cacheMode = WebSettings.LOAD_DEFAULT
                webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView?, url: String?) {
                        isLoaded = true
                    }
                }
                loadUrl("file:///android_asset/hero_stage/merchant_shop.html")
                webViewRef = this
            }
        },
    )
}

/**
 * DM Merchant Shop Launcher Dialog: lets the DM pick 1 of 4 3D shops, set price tier (75%/100%/125%),
 * and push the interactive shop pop-up live to all Players in the campaign.
 */
@Composable
fun DmOpenMerchantShopDialog(
    activeShop: ActiveMerchantShopState?,
    isSubmitting: Boolean,
    onOpenShop: (shopId: String, pricePercent: Int) -> Unit,
    onCloseActiveShop: () -> Unit,
    onDismiss: () -> Unit,
) {
    val soundManager = LocalDndSoundManager.current
    var selectedShopId by rememberSaveable { mutableStateOf(activeShop?.shopId ?: "blacksmith") }
    var selectedPricePct by rememberSaveable { mutableIntStateOf(activeShop?.pricePercent ?: 100) }
    val activePreset = remember(selectedShopId) {
        CampaignMerchantCatalog.findById(selectedShopId) ?: CampaignMerchantCatalog.all.first()
    }
    val accent = ComposeColor(activePreset.accentHex)

    Dialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainer,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.4.dp, accent.copy(alpha = 0.65f)),
            shadowElevation = 12.dp,
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .padding(vertical = 16.dp),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "OPEN MERCHANT SHOP",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp),
                            color = accent,
                        )
                        Text(
                            text = "Pop up a live 3D shop on all Players' screens",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(onClick = onDismiss, enabled = !isSubmitting) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close")
                    }
                }

                // Live 3D Merchant Stall Preview
                Surface(
                    color = ComposeColor(0xFF141118),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.2.dp, accent.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(172.dp),
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        ThreeDMerchantStallViewer(
                            shopId = selectedShopId,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Surface(
                            color = ComposeColor(0xFF121015).copy(alpha = 0.78f),
                            shape = CircleShape,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 8.dp),
                        ) {
                            Text(
                                text = "${activePreset.title} · ${activePreset.keeperName}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = accent,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                            )
                        }
                    }
                }

                // 4 Merchant Shop Presets (2x2 Grid)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CampaignMerchantCatalog.all.chunked(2).forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            row.forEach { preset ->
                                val picked = preset.id == selectedShopId
                                val pAccent = ComposeColor(preset.accentHex)
                                Surface(
                                    onClick = {
                                        soundManager?.play(DndSfx.UI_TAB)
                                        selectedShopId = preset.id
                                    },
                                    color = if (picked) pAccent.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceContainerHigh,
                                    shape = RoundedCornerShape(13.dp),
                                    border = BorderStroke(if (picked) 2.dp else 1.dp, if (picked) pAccent else MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Icon(
                                            painter = painterResource(id = preset.iconRes),
                                            contentDescription = null,
                                            tint = pAccent,
                                            modifier = Modifier.size(20.dp),
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = preset.title.substringBefore(" "),
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                            )
                                            Text(
                                                text = preset.categorySummary,
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Price Tier Control (75% Bargain | 100% Standard | 125% Scarce)
                Text(
                    text = "MERCHANT PRICE TIER",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.7.sp),
                    color = MaterialTheme.colorScheme.primary,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(
                        75 to "Bargain (-25%)",
                        100 to "Standard",
                        125 to "Scarce (+25%)",
                    ).forEach { (pct, label) ->
                        val active = selectedPricePct == pct
                        Surface(
                            onClick = {
                                soundManager?.play(DndSfx.UI_TAB)
                                selectedPricePct = pct
                            },
                            color = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(
                                if (active) 1.5.dp else 1.dp,
                                if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                            ),
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (active) FontWeight.Bold else FontWeight.Medium),
                                color = if (active) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 8.dp),
                            )
                        }
                    }
                }

                // Actions
                if (activeShop != null) {
                    OutlinedButton(
                        onClick = {
                            soundManager?.play(DndSfx.UI_TAB)
                            onCloseActiveShop()
                        },
                        enabled = !isSubmitting,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Close Active Shop (${activeShop.preset.title})")
                    }
                }

                Button(
                    onClick = {
                        soundManager?.play(DndSfx.UI_CLICK)
                        onOpenShop(selectedShopId, selectedPricePct)
                    },
                    enabled = !isSubmitting,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(18.dp))
                    } else {
                        Icon(Icons.Rounded.Storefront, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Open ${activePreset.title} for Party", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

/**
 * Live RPG Merchant Shop Pop-Up displayed on Players' screens when the DM opens a shop.
 * Visually styled as an atmospheric bazaar counter with 3D Stall, NPC Greeting, Buy & Sell tabs.
 */
@Composable
fun PlayerMerchantShopPopup(
    shopState: ActiveMerchantShopState,
    heroName: String,
    coinPouch: CoinPouch,
    srdEquipment: List<SrdEquipmentItem>,
    sellableInventory: List<EquipmentEntry>,
    isSubmitting: Boolean,
    shopFeedback: String?,
    onBuyItem: (SrdEquipmentItem, Long) -> Unit,
    onSellItem: (EquipmentEntry, Long, String) -> Unit,
    onMinimize: () -> Unit,
) {
    val soundManager = LocalDndSoundManager.current
    val preset = shopState.preset
    val accent = ComposeColor(preset.accentHex)
    val goldAccent = coinAccentColor(CoinType.GP)
    var shopTab by rememberSaveable { mutableIntStateOf(0) } // 0 = Buy, 1 = Sell
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var purchaseBurstSeq by remember { mutableIntStateOf(0) }
    var displayLimit by rememberSaveable(shopState.shopId, searchQuery) { mutableIntStateOf(16) }

    val srdByLower = remember(srdEquipment) { srdEquipment.associateBy { it.name.lowercase().trim() } }

    val stockItems = remember(srdEquipment, shopState.shopId, searchQuery, coinPouch.totalCp) {
        srdEquipment.filter { item ->
            preset.stockPredicate(item) &&
                (searchQuery.isBlank() || item.name.contains(searchQuery, ignoreCase = true))
        }.sortedWith(
            compareBy<SrdEquipmentItem> {
                val adj = shopState.adjustedCostCp(Dnd2024SpellCatalog.costToCp(it.cost))
                if (adj <= coinPouch.totalCp) 0 else 1
            }.thenBy { Dnd2024SpellCatalog.costToCp(it.cost) },
        )
    }

    Dialog(
        onDismissRequest = onMinimize,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            color = if (DndThemeTokens.isDark) ComposeColor(0xFF1A1614) else ComposeColor(0xFFF7F1E3),
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.8.dp, accent.copy(alpha = 0.78f)),
            shadowElevation = 16.dp,
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .padding(vertical = 14.dp),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Bazaar Top Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Surface(
                                color = accent.copy(alpha = 0.22f),
                                shape = CircleShape,
                                border = BorderStroke(0.8.dp, accent.copy(alpha = 0.7f)),
                            ) {
                                Text(
                                    text = "LIVE MERCHANT · ${shopState.priceTierLabel.uppercase()}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp, fontWeight = FontWeight.Bold),
                                    color = accent,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                )
                            }
                        }
                        Text(
                            text = preset.title,
                            style = DndTextStyles.displayHero.copy(fontSize = 20.sp),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    IconButton(onClick = onMinimize) {
                        Icon(Icons.Rounded.Close, contentDescription = "Minimize Shop")
                    }
                }

                // 3D Three.js Merchant Stall Stage
                Surface(
                    color = ComposeColor(0xFF121016),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.2.dp, accent.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp),
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        ThreeDMerchantStallViewer(
                            shopId = preset.id,
                            purchaseBurstSeq = purchaseBurstSeq,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Surface(
                            color = ComposeColor(0xFF141116).copy(alpha = 0.80f),
                            shape = CircleShape,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(8.dp),
                        ) {
                            Text(
                                text = "${preset.keeperName} · ${preset.keeperTitle}",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Bold),
                                color = accent,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                            )
                        }
                        DndCoinInlinePill(
                            pouch = coinPouch,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp),
                        )
                    }
                }

                // NPC Merchant Greeting Dialogue Bubble
                Surface(
                    color = accent.copy(alpha = if (DndThemeTokens.isDark) 0.13f else 0.10f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.40f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "\"${preset.greeting}\"",
                        style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic, lineHeight = 18.sp),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    )
                }

                if (!shopFeedback.isNullOrBlank()) {
                    val isErr = shopFeedback.startsWith("Not enough", ignoreCase = true)
                    Surface(
                        color = if (isErr) MaterialTheme.colorScheme.errorContainer else ComposeColor(0xFF2E8B57).copy(alpha = 0.22f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, if (isErr) MaterialTheme.colorScheme.error else ComposeColor(0xFF4CD97B)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = shopFeedback,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (isErr) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        )
                    }
                }

                // Buy vs Sell Tab Switcher
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf("Buy Wares (${stockItems.size})", "Sell Bag (50%)").forEachIndexed { idx, label ->
                        val active = shopTab == idx
                        Surface(
                            onClick = {
                                soundManager?.play(DndSfx.UI_TAB)
                                shopTab = idx
                            },
                            color = if (active) accent.copy(alpha = 0.24f) else MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = RoundedCornerShape(11.dp),
                            border = BorderStroke(if (active) 1.6.dp else 1.dp, if (active) accent else MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = if (active) FontWeight.Bold else FontWeight.Medium),
                                color = if (active) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 9.dp),
                            )
                        }
                    }
                }

                if (shopTab == 0) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search ${preset.title} stock...") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        stockItems.take(displayLimit).forEach { item ->
                            val baseCp = Dnd2024SpellCatalog.costToCp(item.cost)
                            val adjCp = shopState.adjustedCostCp(baseCp)
                            val priceText = shopState.formattedAdjustedCost(baseCp)
                            val canAfford = adjCp <= coinPouch.totalCp && !isSubmitting
                            val cat = item.equipmentCategories.firstOrNull()?.name ?: "Gear"
                            val iconRes = Dnd2024SpellCatalog.rpgIconForEquipment(item.name, cat)
                            val spec = buildList {
                                item.damage?.let { add("${it.damageDice} ${it.damageType.name}") }
                                item.armorClass?.let { ac -> add(if (ac.dexBonus) "AC ${ac.base}+DEX" else "AC ${ac.base}") }
                                val friendly = Dnd2024RulesEngine.friendlyItemExplanation(item.name)
                                if (friendly.isNotBlank()) add(friendly)
                            }.joinToString(" · ").ifBlank { cat }

                            Surface(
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
                                        color = accent.copy(alpha = 0.14f),
                                        border = BorderStroke(0.9.dp, accent.copy(alpha = 0.4f)),
                                        modifier = Modifier.size(38.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                painter = painterResource(id = iconRes),
                                                contentDescription = null,
                                                tint = accent,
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
                                                text = item.name,
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Surface(
                                                color = goldAccent.copy(alpha = 0.16f),
                                                shape = CircleShape,
                                            ) {
                                                Text(
                                                    text = priceText,
                                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                                                    color = goldAccent,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                                                )
                                            }
                                        }
                                        Text(
                                            text = spec,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    Surface(
                                        onClick = {
                                            soundManager?.play(DndSfx.UI_CLICK)
                                            purchaseBurstSeq += 1
                                            onBuyItem(item, adjCp)
                                        },
                                        enabled = canAfford,
                                        color = if (canAfford) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                                        shape = RoundedCornerShape(10.dp),
                                    ) {
                                        Text(
                                            text = if (canAfford) "Buy" else "Short",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (canAfford) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                        )
                                    }
                                }
                            }
                        }

                        if (stockItems.size > displayLimit) {
                            OutlinedButton(
                                onClick = { displayLimit += 16 },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text("Show More Stock (${stockItems.size - displayLimit} left)")
                            }
                        }
                    }
                } else {
                    // Sell Tab (50% Resale -> DM Coin Request for Approval!)
                    Text(
                        text = "Sell unwanted campaign gear from $heroName's pack at 50% value. Coin payout is sent to the DM for confirmation.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (sellableInventory.isEmpty()) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "No sellable items in your campaign inventory right now.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(14.dp),
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            sellableInventory.forEach { entry ->
                                val baseCp = srdByLower[entry.name.lowercase().trim()]?.cost?.let(Dnd2024SpellCatalog::costToCp) ?: 200L
                                val sellCp = (baseCp / 2L).coerceAtLeast(10L)
                                val sellLabel = CoinPouch(cp = sellCp.toInt()).consolidate(convertToPlatinum = false).formattedTotalGp()
                                val iconRes = Dnd2024SpellCatalog.rpgIconForEquipment(entry.name, entry.category)
                                Surface(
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
                                        Icon(
                                            painter = painterResource(id = iconRes),
                                            contentDescription = null,
                                            tint = goldAccent,
                                            modifier = Modifier.size(22.dp),
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${entry.name} ×${entry.quantity}",
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                            )
                                            Text(
                                                text = "Resale: +$sellLabel (DM approval)",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = goldAccent,
                                            )
                                        }
                                        Surface(
                                            onClick = {
                                                soundManager?.play(DndSfx.UI_CLICK)
                                                purchaseBurstSeq += 1
                                                onSellItem(entry, sellCp, preset.title)
                                            },
                                            enabled = !isSubmitting,
                                            color = goldAccent.copy(alpha = 0.22f),
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.dp, goldAccent.copy(alpha = 0.7f)),
                                        ) {
                                            Text(
                                                text = "Sell",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                OutlinedButton(
                    onClick = onMinimize,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Minimize Shop (Reopen from Header)")
                }
            }
        }
    }
}
