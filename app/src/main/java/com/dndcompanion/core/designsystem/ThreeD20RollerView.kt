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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.dndcompanion.R
import com.dndcompanion.core.audio.DndSfx
import com.dndcompanion.core.audio.LocalDndSoundManager
import com.dndcompanion.core.model.formatSignedModifier
import kotlinx.coroutines.delay
import kotlin.random.Random

/**
 * Interactive Three.js 3D Polyhedral Dice Stage (100% offline).
 * Supports all 7 standard D&D 5e polyhedral dice: d4, d6, d8, d10, d12, d20, d100.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun ThreeD20RollerView(
    rolledResult: Int? = null,
    rollTriggerSeq: Int = 0,
    dieSides: Int = 20,
    modifier: Modifier = Modifier,
) {
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var isLoaded by remember { mutableStateOf(false) }

    LaunchedEffect(isLoaded, dieSides) {
        if (!isLoaded) return@LaunchedEffect
        webViewRef?.evaluateJavascript("if (window.setDieType) { window.setDieType($dieSides); }", null)
    }

    LaunchedEffect(isLoaded, rollTriggerSeq, rolledResult, dieSides) {
        if (!isLoaded) return@LaunchedEffect
        if (rollTriggerSeq > 0 && rolledResult != null) {
            webViewRef?.evaluateJavascript(
                "if (window.rollDieTo) { window.rollDieTo($dieSides, $rolledResult); } else if (window.rollD20To) { window.rollD20To($rolledResult); }",
                null,
            )
        } else if (rolledResult != null) {
            webViewRef?.evaluateJavascript("if (window.setStaticNumber) { window.setStaticNumber($rolledResult); }", null)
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
                isVerticalScrollBarEnabled = false
                isHorizontalScrollBarEnabled = false

                settings.apply {
                    javaScriptEnabled = true
                    allowFileAccess = true
                    @Suppress("DEPRECATION")
                    allowFileAccessFromFileURLs = true
                    cacheMode = WebSettings.LOAD_DEFAULT
                }

                webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView?, url: String?) {
                        super.onPageFinished(view, url)
                        isLoaded = true
                        view?.evaluateJavascript("if (window.setDieType) { window.setDieType($dieSides); }", null)
                        if (rolledResult != null) {
                            view?.evaluateJavascript("if (window.setStaticNumber) { window.setStaticNumber($rolledResult); }", null)
                        }
                    }
                }

                loadUrl("file:///android_asset/hero_stage/d20_roller.html")
                webViewRef = this
            }
        },
        update = { view -> webViewRef = view },
        onRelease = { view ->
            view.stopLoading()
            view.destroy()
            webViewRef = null
        },
    )
}

private val DND_DICE_SIDES = listOf(4, 6, 8, 10, 12, 20, 100)

private data class DiceRollRecord(
    val formula: String,
    val rolls: List<Int>,
    val keptValue: Int,
    val modifier: Int,
    val total: Int,
    val sides: Int,
    val modeTag: String? = null,
)

/**
 * Full interactive 3D Multi-Polyhedral Dice Tray (d4, d6, d8, d10, d12, d20, d100)
 * with quantity stepper, modifier stepper, Advantage/Disadvantage for 1d20, and recent roll history.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DndPolyhedralDiceTray(
    defaultModifier: Int = 0,
    headerLabel: String = "3D POLYHEDRAL DICE TRAY",
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val soundManager = LocalDndSoundManager.current
    var selectedSides by rememberSaveable { mutableIntStateOf(20) }
    var diceCount by rememberSaveable { mutableIntStateOf(1) }
    var rollModifier by rememberSaveable { mutableIntStateOf(defaultModifier) }
    var d20Mode by rememberSaveable { mutableIntStateOf(0) } // 0 = Normal, 1 = Adv, 2 = Dis
    var displayDieResult by rememberSaveable { mutableStateOf<Int?>(null) }
    var rollTriggerSeq by rememberSaveable { mutableIntStateOf(0) }
    val recentRolls = remember { mutableStateListOf<DiceRollRecord>() }

    // Play Crit (Nat 20) or Fumble (Nat 1) chime right as the 3D polyhedron settles
    LaunchedEffect(rollTriggerSeq) {
        if (rollTriggerSeq <= 0) return@LaunchedEffect
        val latestRoll = recentRolls.firstOrNull() ?: return@LaunchedEffect
        if (latestRoll.sides == 20 && latestRoll.rolls.size == 1) {
            if (latestRoll.keptValue == 20) {
                delay(650)
                soundManager?.play(DndSfx.CRIT_NAT20)
            } else if (latestRoll.keptValue == 1) {
                delay(650)
                soundManager?.play(DndSfx.FUMBLE_NAT1)
            }
        }
    }

    val latest = recentRolls.firstOrNull()
    val modText = if (rollModifier == 0) "" else " ${formatSignedModifier(rollModifier)}"
    val formulaLabel = when {
        selectedSides == 20 && diceCount == 1 && d20Mode == 1 -> "Adv d20$modText"
        selectedSides == 20 && diceCount == 1 && d20Mode == 2 -> "Dis d20$modText"
        else -> "${diceCount}d${selectedSides}$modText"
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(DndDimens.sm),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // 1. Live 3D Three.js Polyhedral Stage
        Surface(
            shape = MaterialTheme.shapes.large,
            color = DndThemeTokens.extendedColors.alcoveBackdrop,
            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)),
            modifier = Modifier
                .fillMaxWidth()
                .height(156.dp),
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                ThreeD20RollerView(
                    rolledResult = displayDieResult,
                    rollTriggerSeq = rollTriggerSeq,
                    dieSides = selectedSides,
                    modifier = Modifier.fillMaxSize(),
                )
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.90f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp),
                ) {
                    Text(
                        text = "$headerLabel · d$selectedSides",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }

                latest?.let { rec ->
                    val isCrit = rec.sides == 20 && rec.rolls.size == 1 && rec.keptValue == 20
                    val isFumble = rec.sides == 20 && rec.rolls.size == 1 && rec.keptValue == 1
                    val breakdown = buildString {
                        if (rec.modeTag != null) append("${rec.modeTag} ")
                        append(rec.rolls.joinToString("+", prefix = "[", postfix = "]"))
                        if (rec.modifier != 0) append(" ${formatSignedModifier(rec.modifier)}")
                        append(" = ${rec.total}")
                        if (isCrit) append(" · NAT 20!")
                        else if (isFumble) append(" · NAT 1")
                    }
                    Surface(
                        shape = CircleShape,
                        color = when {
                            isCrit -> MaterialTheme.colorScheme.primaryContainer
                            isFumble -> MaterialTheme.colorScheme.errorContainer
                            else -> MaterialTheme.colorScheme.secondaryContainer
                        },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 8.dp),
                    ) {
                        Text(
                            text = breakdown,
                            style = DndTextStyles.statCompact,
                            color = when {
                                isCrit -> MaterialTheme.colorScheme.onPrimaryContainer
                                isFumble -> MaterialTheme.colorScheme.onErrorContainer
                                else -> MaterialTheme.colorScheme.onSecondaryContainer
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        )
                    }
                }
            }
        }

        // 2. Polyhedral Die Type Selector (d4, d6, d8, d10, d12, d20, d100)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            DND_DICE_SIDES.forEach { sides ->
                val isSelected = selectedSides == sides
                Surface(
                    onClick = {
                        soundManager?.play(DndSfx.UI_CLICK)
                        selectedSides = sides
                        if (sides != 20) d20Mode = 0
                        displayDieResult = null
                    },
                    shape = CircleShape,
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.85f)
                    },
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                    ),
                ) {
                    Text(
                        text = "d$sides",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        ),
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                    )
                }
            }
        }

        // 3. Quantity & Modifier Steppers
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
        ) {
            DiceStepperBox(
                label = "QTY",
                valueText = "${diceCount}x",
                onMinus = { if (diceCount > 1) diceCount -= 1 },
                onPlus = { if (diceCount < 8) diceCount += 1 },
                modifier = Modifier.weight(1f),
            )
            DiceStepperBox(
                label = "MOD",
                valueText = if (rollModifier == 0) "+0" else formatSignedModifier(rollModifier),
                onMinus = { if (rollModifier > -10) rollModifier -= 1 },
                onPlus = { if (rollModifier < 20) rollModifier += 1 },
                modifier = Modifier.weight(1f),
            )
        }

        // 4. Advantage / Disadvantage Selector (when 1d20 is selected)
        if (selectedSides == 20 && diceCount == 1) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                modifier = Modifier.fillMaxWidth(),
            ) {
                listOf("Normal", "Advantage", "Disadvantage").forEachIndexed { idx, label ->
                    FilterChip(
                        selected = d20Mode == idx,
                        onClick = { d20Mode = idx },
                        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }
        }

        // 5. Primary Roll Action Button
        BevelPrimaryButton(
            text = "Roll $formulaLabel",
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                soundManager?.play(DndSfx.DICE_ROLL)
                val record = if (selectedSides == 20 && diceCount == 1 && d20Mode != 0) {
                    val r1 = Random.nextInt(1, 21)
                    val r2 = Random.nextInt(1, 21)
                    val kept = if (d20Mode == 1) maxOf(r1, r2) else minOf(r1, r2)
                    DiceRollRecord(
                        formula = formulaLabel,
                        rolls = listOf(r1, r2),
                        keptValue = kept,
                        modifier = rollModifier,
                        total = kept + rollModifier,
                        sides = 20,
                        modeTag = if (d20Mode == 1) "ADV" else "DIS",
                    )
                } else {
                    val rolls = List(diceCount) { Random.nextInt(1, selectedSides + 1) }
                    val sum = rolls.sum()
                    DiceRollRecord(
                        formula = formulaLabel,
                        rolls = rolls,
                        keptValue = sum,
                        modifier = rollModifier,
                        total = sum + rollModifier,
                        sides = selectedSides,
                    )
                }
                displayDieResult = record.total
                rollTriggerSeq += 1
                recentRolls.add(0, record)
                if (recentRolls.size > 4) recentRolls.removeAt(recentRolls.lastIndex)
            },
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp),
        )

        // 6. Recent Roll History Chips
        if (recentRolls.size > 1) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                recentRolls.drop(1).forEach { prev ->
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Text(
                            text = "${prev.formula} → ${prev.total}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DiceStepperBox(
    label: String,
    valueText: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.78f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Surface(
                onClick = onMinus,
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.size(32.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("−", style = DndTextStyles.statCompact)
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(valueText, style = DndTextStyles.statCompact, color = MaterialTheme.colorScheme.primary)
            }
            Surface(
                onClick = onPlus,
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.size(32.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("+", style = DndTextStyles.statCompact)
                }
            }
        }
    }
}

/**
 * Reusable Modal Bottom Sheet for rolling any D&D 5e polyhedral die (d4–d100) from Player or DM screens.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DndMultiDiceBottomSheet(
    title: String = "3D Tabletop Dice Tray",
    defaultModifier: Int = 0,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = DndDimens.lg, vertical = DndDimens.sm),
            verticalArrangement = Arrangement.spacedBy(DndDimens.md),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_gi_rolling_dices),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
                Text(title, style = DndTextStyles.titleBar)
            }
            DndPolyhedralDiceTray(
                defaultModifier = defaultModifier,
                headerLabel = "3D DICE",
            )
            Spacer(modifier = Modifier.height(DndDimens.lg))
        }
    }
}
