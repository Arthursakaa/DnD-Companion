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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.dndcompanion.core.audio.DndSfx
import com.dndcompanion.core.audio.LocalDndSoundManager
import com.dndcompanion.core.data.rules.KitCodexEntry
import com.dndcompanion.core.data.rules.KitKind
import com.dndcompanion.core.model.CharacterProfile
import com.dndcompanion.core.model.CoinType
import com.dndcompanion.core.model.EquipmentEntry
import com.dndcompanion.core.model.abilityModifier
import com.dndcompanion.core.model.formatSignedModifier
import com.dndcompanion.core.model.proficiencyBonusForLevel
import org.json.JSONObject
import kotlin.random.Random

/**
 * Interactive 3D Three.js Kit & Pack Diorama WebView.
 * Renders procedural PBR tabletop items (packs, lockpicks, healing vials, compasses, lutes, etc.)
 * with drag-to-orbit 360° rotation and lifecycle pause/resume.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun ThreeDKitViewer(
    preset: String,
    isDark: Boolean = DndThemeTokens.isDark,
    modifier: Modifier = Modifier,
) {
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var isLoaded by remember { mutableStateOf(false) }

    LaunchedEffect(isLoaded, preset, isDark) {
        if (isLoaded) {
            webViewRef?.evaluateJavascript(
                "if (window.setKitPreset) { window.setKitPreset(${JSONObject.quote(preset)}, $isDark); }",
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
                settings.allowFileAccessFromFileURLs = true
                settings.cacheMode = WebSettings.LOAD_DEFAULT
                webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView?, url: String?) {
                        isLoaded = true
                    }
                }
                loadUrl("file:///android_asset/hero_stage/kit_viewer.html")
                webViewRef = this
            }
        },
    )
}

private data class ToolCheckRollResult(
    val d20: Int,
    val bonus: Int,
    val total: Int,
    val dc: Int,
) {
    val passed: Boolean get() = total >= dc
}

/**
 * Interactive RPG Kit, Tool Set & Adventuring Pack Inspector Dialog.
 * Features a live 3D Three.js Diorama, itemized contents list, D&D 2024 Utilize rules,
 * and real tabletop actions (Roll Tool Check, Use Healer's Kit, or Unpack Pack).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DndKitInspectorDialog(
    kit: KitCodexEntry,
    item: EquipmentEntry,
    profile: CharacterProfile,
    level: Int = profile.baseLevel,
    allowCampaignActions: Boolean = true,
    onDismiss: () -> Unit,
    onUseHealersKit: (() -> Unit)? = null,
    onUnpackPack: (() -> Unit)? = null,
) {
    val soundManager = LocalDndSoundManager.current
    val goldAccent = coinAccentColor(CoinType.GP)
    var lastRoll by remember(kit.id) { mutableStateOf<ToolCheckRollResult?>(null) }

    val isProficient = remember(profile.toolProficiencies, kit.displayName) {
        profile.toolProficiencies.any { t ->
            kit.matchKeywords.any { kw -> t.lowercase().contains(kw) || kw.contains(t.lowercase()) }
        }
    }
    val abilityScore = remember(profile, kit.abilityAbbr) {
        when (kit.abilityAbbr?.uppercase()) {
            "STR" -> profile.strength
            "DEX" -> profile.dexterity
            "CON" -> profile.constitution
            "INT" -> profile.intelligence
            "WIS" -> profile.wisdom
            "CHA" -> profile.charisma
            else -> 10
        }
    }
    val pb = proficiencyBonusForLevel(level)
    val checkBonus = abilityModifier(abilityScore) + if (isProficient) pb else 0

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainer,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.4.dp, goldAccent.copy(alpha = 0.55f)),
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
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = CircleShape,
                            ) {
                                Text(
                                    text = kit.kind.badgeLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                )
                            }
                            Surface(
                                color = goldAccent.copy(alpha = 0.16f),
                                shape = CircleShape,
                                border = BorderStroke(0.8.dp, goldAccent.copy(alpha = 0.55f)),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    DndCoinIcon(type = CoinType.GP, size = 12.dp)
                                    Text(
                                        text = "${kit.valueGp} GP",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Bold),
                                        color = goldAccent,
                                    )
                                }
                            }
                            if (isProficient) {
                                Surface(
                                    color = ComposeColor(0xFF2E8B57).copy(alpha = 0.22f),
                                    shape = CircleShape,
                                    border = BorderStroke(0.8.dp, ComposeColor(0xFF4CD97B)),
                                ) {
                                    Text(
                                        text = "Proficient (+$pb)",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Bold),
                                        color = ComposeColor(0xFF4CD97B),
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                    )
                                }
                            }
                        }
                        Text(
                            text = item.name,
                            style = DndTextStyles.displayHero.copy(fontSize = 20.sp),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close")
                    }
                }

                // 3D Three.js Kit Diorama Stage
                Surface(
                    color = if (DndThemeTokens.isDark) ComposeColor(0xFF141720) else ComposeColor(0xFFEDE4D2),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.2.dp, goldAccent.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(196.dp),
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        ThreeDKitViewer(
                            preset = kit.viewerPreset,
                            isDark = DndThemeTokens.isDark,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Surface(
                            color = ComposeColor(0xFF14110F).copy(alpha = 0.72f),
                            shape = CircleShape,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 8.dp),
                        ) {
                            Text(
                                text = "Drag 360° to inspect 3D kit items",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                color = ComposeColor(0xFFF5EFE6),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                            )
                        }
                    }
                }

                // D&D 2024 Utilize Rule & Tabletop Value
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Text(
                            text = "HOW TO USE · ${kit.utilizeTitle.uppercase()}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp),
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = kit.utilizeDescription,
                            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "✦ Tip: ${kit.tabletopTip}",
                            style = MaterialTheme.typography.labelSmall.copy(lineHeight = 16.sp),
                            color = goldAccent,
                        )
                    }
                }

                // What's Inside (Itemized Contents)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "WHAT'S INSIDE (${kit.contents.size} ITEMS)",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.7.sp),
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        kit.contents.forEach { content ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 7.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (content.quantity > 1) "${content.name} ×${content.quantity}" else content.name,
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            text = content.purpose,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    Text(
                                        text = content.category,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }
                        }
                    }
                }

                // Live Tool Check Roll Result Banner (if rolled)
                lastRoll?.let { roll ->
                    val accent = when {
                        roll.d20 == 20 -> goldAccent
                        roll.passed -> ComposeColor(0xFF4CD97B)
                        else -> ComposeColor(0xFFE86A5A)
                    }
                    Surface(
                        color = accent.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.2.dp, accent),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(
                                    text = when {
                                        roll.d20 == 20 -> "NATURAL 20 · CRITICAL SUCCESS!"
                                        roll.d20 == 1 -> "NATURAL 1 · FUMBLE"
                                        roll.passed -> "CHECK SUCCEEDED (vs DC ${roll.dc})"
                                        else -> "CHECK FAILED (vs DC ${roll.dc})"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = accent,
                                )
                                Text(
                                    text = "Rolled d20 (${roll.d20}) ${formatSignedModifier(roll.bonus)} = ${roll.total}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                            Text(
                                text = "${roll.total}",
                                style = DndTextStyles.displayHero,
                                color = accent,
                            )
                        }
                    }
                }

                // Tabletop Action Buttons
                if (allowCampaignActions) {
                    when (kit.kind) {
                        KitKind.TOOL_SET -> {
                            val abbr = kit.abilityAbbr ?: "INT"
                            val dc = kit.utilizeDc ?: 15
                            Button(
                                onClick = {
                                    val d20 = Random.nextInt(1, 21)
                                    soundManager?.play(
                                        when (d20) {
                                            20 -> DndSfx.CRIT_NAT20
                                            1 -> DndSfx.FUMBLE_NAT1
                                            else -> DndSfx.DICE_ROLL
                                        },
                                    )
                                    lastRoll = ToolCheckRollResult(
                                        d20 = d20,
                                        bonus = checkBonus,
                                        total = d20 + checkBonus,
                                        dc = dc,
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(46.dp),
                            ) {
                                Icon(Icons.Rounded.Casino, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Roll $abbr Check (${formatSignedModifier(checkBonus)} vs DC $dc)",
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }

                        KitKind.HEALERS_KIT -> {
                            if (onUseHealersKit != null) {
                                Button(
                                    onClick = {
                                        soundManager?.play(DndSfx.POTION_USE)
                                        onUseHealersKit()
                                        onDismiss()
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ComposeColor(0xFF2E8B57),
                                        contentColor = ComposeColor.White,
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(46.dp),
                                ) {
                                    Icon(Icons.Rounded.MedicalServices, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "Use Healer's Kit (${item.quantity} left)",
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }

                        KitKind.ADVENTURING_PACK -> {
                            if (onUnpackPack != null) {
                                Button(
                                    onClick = {
                                        soundManager?.play(DndSfx.UI_CLICK)
                                        onUnpackPack()
                                        onDismiss()
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary,
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(46.dp),
                                ) {
                                    Icon(Icons.Rounded.Inventory2, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "Unpack ${kit.contents.size} Items into Inventory",
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }
                    }
                }

                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Close")
                }
            }
        }
    }
}
