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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Remove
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
import com.dndcompanion.core.data.rules.Dnd2024SpellCatalog
import com.dndcompanion.core.data.rules.SrdSpell
import com.dndcompanion.core.model.CoinType
import org.json.JSONObject

/**
 * Interactive 3D Three.js Spell Orb & Arcane Sigil VFX WebView.
 * Renders school-themed 3D geometry & particles with 360° drag and tap-to-cast burst!
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun ThreeDSpellOrbViewer(
    schoolKey: String,
    modifier: Modifier = Modifier,
) {
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var isLoaded by remember { mutableStateOf(false) }

    LaunchedEffect(isLoaded, schoolKey) {
        if (isLoaded) {
            webViewRef?.evaluateJavascript(
                "if (window.setSpellSchool) { window.setSpellSchool(${JSONObject.quote(schoolKey)}); }",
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
                loadUrl("file:///android_asset/hero_stage/spell_viewer.html")
                webViewRef = this
            }
        },
    )
}

/**
 * Interactive 3D Spell Inspector Dialog for Starting Spells in Character Creation.
 */
@Composable
fun DndSpellInspectorDialog(
    spell: SrdSpell,
    isPicked: Boolean,
    onTogglePick: () -> Unit,
    onDismiss: () -> Unit,
) {
    val soundManager = LocalDndSoundManager.current
    val school = remember(spell.school.name) { Dnd2024SpellCatalog.schoolMeta(spell.school.name) }
    val accent = ComposeColor(school.accentHex)
    val summary = remember(spell.name) { Dnd2024SpellCatalog.tacticalSummary(spell) }

    Dialog(
        onDismissRequest = onDismiss,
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
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(
                                color = accent.copy(alpha = 0.22f),
                                shape = CircleShape,
                                border = BorderStroke(0.8.dp, accent.copy(alpha = 0.65f)),
                            ) {
                                Text(
                                    text = if (spell.level == 0) "Cantrip · At-Will" else "Level ${spell.level} Spell",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Bold),
                                    color = accent,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                )
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                shape = CircleShape,
                            ) {
                                Text(
                                    text = school.label,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                )
                            }
                            if (spell.ritual) {
                                Surface(
                                    color = MaterialTheme.colorScheme.tertiaryContainer,
                                    shape = CircleShape,
                                ) {
                                    Text(
                                        text = "Ritual",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                    )
                                }
                            }
                        }
                        Text(
                            text = spell.name,
                            style = DndTextStyles.displayHero.copy(fontSize = 20.sp),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close")
                    }
                }

                // 3D Three.js Spell Orb Stage
                Surface(
                    color = if (DndThemeTokens.isDark) ComposeColor(0xFF10121B) else ComposeColor(0xFF231F2A),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.2.dp, accent.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(186.dp),
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        ThreeDSpellOrbViewer(
                            schoolKey = school.key,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Surface(
                            color = ComposeColor(0xFF121016).copy(alpha = 0.72f),
                            shape = CircleShape,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 8.dp),
                        ) {
                            Text(
                                text = "Tap orb for Cast VFX · Drag 360°",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                color = ComposeColor(0xFFF5EFE6),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                            )
                        }
                    }
                }

                // Casting Specs Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SpellStatPill("CAST TIME", spell.castingTime.ifBlank { "1 Action" }, Modifier.weight(1f))
                    SpellStatPill("RANGE", spell.range.ifBlank { "Self" }, Modifier.weight(1f))
                    SpellStatPill(
                        "DURATION",
                        if (spell.concentration) "Conc. · ${spell.duration}" else spell.duration.ifBlank { "Instant" },
                        Modifier.weight(1f),
                    )
                }

                // Game-Copywriting Tactical Summary
                Surface(
                    color = accent.copy(alpha = if (DndThemeTokens.isDark) 0.14f else 0.10f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "AT THE TABLE",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.7.sp),
                            color = accent,
                        )
                        Text(
                            text = summary,
                            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }

                if (spell.description.isNotBlank()) {
                    Text(
                        text = spell.description.trim(),
                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                // Pick / Unpick CTA
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(0.38f)
                            .height(46.dp),
                    ) {
                        Text("Close")
                    }
                    Button(
                        onClick = {
                            soundManager?.play(DndSfx.UI_CLICK)
                            onTogglePick()
                            onDismiss()
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isPicked) MaterialTheme.colorScheme.surfaceContainerHighest else MaterialTheme.colorScheme.primary,
                            contentColor = if (isPicked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onPrimary,
                        ),
                        modifier = Modifier
                            .weight(0.62f)
                            .height(46.dp),
                    ) {
                        Icon(
                            imageVector = if (isPicked) Icons.Rounded.Check else Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isPicked) "Picked ✓ (Tap to Remove)" else "Learn Starting Spell",
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SpellStatPill(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(1.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp, letterSpacing = 0.5.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
        }
    }
}

/**
 * Interactive 3D Equipment Item Inspector Dialog for Armory & Hero Inventory.
 */
@Composable
fun DndEquipmentInspectorDialog(
    name: String,
    category: String,
    costLabel: String,
    weightLabel: String,
    specs: String,
    description: String,
    viewerPreset: String,
    qtyInBag: Int,
    canBuyOrAdd: Boolean,
    buyButtonLabel: String,
    onBuyOrAdd: (() -> Unit)? = null,
    onRemoveOne: (() -> Unit)? = null,
    onDismiss: () -> Unit,
) {
    val soundManager = LocalDndSoundManager.current
    val goldAccent = coinAccentColor(CoinType.GP)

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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = CircleShape,
                            ) {
                                Text(
                                    text = category,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                )
                            }
                            if (costLabel.isNotBlank()) {
                                Surface(
                                    color = goldAccent.copy(alpha = 0.16f),
                                    shape = CircleShape,
                                    border = BorderStroke(0.8.dp, goldAccent.copy(alpha = 0.5f)),
                                ) {
                                    Text(
                                        text = costLabel,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Bold),
                                        color = goldAccent,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    )
                                }
                            }
                            if (qtyInBag > 0) {
                                Surface(
                                    color = ComposeColor(0xFF2E8B57).copy(alpha = 0.22f),
                                    shape = CircleShape,
                                    border = BorderStroke(0.8.dp, ComposeColor(0xFF4CD97B)),
                                ) {
                                    Text(
                                        text = "In Bag ×$qtyInBag",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Bold),
                                        color = ComposeColor(0xFF4CD97B),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    )
                                }
                            }
                        }
                        Text(
                            text = name,
                            style = DndTextStyles.displayHero.copy(fontSize = 20.sp),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close")
                    }
                }

                // Live 3D Three.js Item Showcase
                Surface(
                    color = if (DndThemeTokens.isDark) ComposeColor(0xFF141720) else ComposeColor(0xFFEDE4D2),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.2.dp, goldAccent.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        ThreeDKitViewer(
                            preset = viewerPreset,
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
                                text = "Drag 360° to inspect 3D item",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                color = ComposeColor(0xFFF5EFE6),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                            )
                        }
                    }
                }

                if (specs.isNotBlank() || weightLabel.isNotBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            if (specs.isNotBlank()) {
                                Text(
                                    text = specs,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                            if (weightLabel.isNotBlank()) {
                                Text(
                                    text = weightLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }

                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                    color = MaterialTheme.colorScheme.onSurface,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (qtyInBag > 0 && onRemoveOne != null) {
                        OutlinedButton(
                            onClick = {
                                soundManager?.play(DndSfx.UI_TAB)
                                onRemoveOne()
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(0.40f)
                                .height(46.dp),
                        ) {
                            Icon(Icons.Rounded.Remove, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Remove")
                        }
                    } else {
                        OutlinedButton(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(0.38f)
                                .height(46.dp),
                        ) {
                            Text("Close")
                        }
                    }
                    if (onBuyOrAdd != null) {
                        Button(
                            onClick = {
                                soundManager?.play(DndSfx.UI_CLICK)
                                onBuyOrAdd()
                            },
                            enabled = canBuyOrAdd,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                            modifier = Modifier
                                .weight(0.62f)
                                .height(46.dp),
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(buyButtonLabel, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
