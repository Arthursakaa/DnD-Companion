package com.dndcompanion.core.designsystem

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Remove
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.dndcompanion.R
import com.dndcompanion.core.audio.DndSfx
import com.dndcompanion.core.audio.LocalDndSoundManager
import com.dndcompanion.core.model.CoinPouch
import com.dndcompanion.core.model.CoinRequest
import com.dndcompanion.core.model.CoinType

@DrawableRes
fun coinDrawableRes(type: CoinType): Int = when (type) {
    CoinType.PP -> R.drawable.ic_coin_pp
    CoinType.GP -> R.drawable.ic_coin_gp
    CoinType.SP -> R.drawable.ic_coin_sp
    CoinType.CP -> R.drawable.ic_coin_cp
}

fun coinAccentColor(type: CoinType): Color = when (type) {
    CoinType.PP -> Color(0xFFB5E3F7) // Frost Platinum
    CoinType.GP -> Color(0xFFEBC254) // Burnished Gold
    CoinType.SP -> Color(0xFFC8D2DC) // Moon Silver
    CoinType.CP -> Color(0xFFD98752) // Forged Copper
}

@Composable
fun DndCoinIcon(
    type: CoinType,
    size: Dp = 24.dp,
    modifier: Modifier = Modifier,
) {
    Image(
        painter = painterResource(id = coinDrawableRes(type)),
        contentDescription = "${type.label} coin",
        contentScale = ContentScale.Fit,
        modifier = modifier.size(size),
    )
}

@Composable
fun DndCoinInlinePill(
    pouch: CoinPouch,
    pendingCount: Int = 0,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val goldAccent = coinAccentColor(CoinType.GP)
    val content: @Composable () -> Unit = {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            DndCoinIcon(type = CoinType.GP, size = 16.dp)
            Text(
                text = pouch.formattedTotalGp(),
                style = DndTextStyles.statCompact.copy(fontSize = 11.5.sp, fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
            if (pendingCount > 0) {
                Surface(
                    color = Color(0xFFE8A44A),
                    shape = CircleShape,
                ) {
                    Text(
                        text = "+$pendingCount",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                        color = Color(0xFF1A1510),
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                    )
                }
            } else if (onClick != null) {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = "Manage coins",
                    tint = goldAccent,
                    modifier = Modifier.size(12.dp),
                )
            }
        }
    }

    if (onClick != null) {
        Surface(
            onClick = onClick,
            color = goldAccent.copy(alpha = if (DndThemeTokens.isDark) 0.14f else 0.16f),
            shape = CircleShape,
            border = BorderStroke(1.dp, goldAccent.copy(alpha = 0.52f)),
            modifier = modifier,
        ) { content() }
    } else {
        Surface(
            color = goldAccent.copy(alpha = if (DndThemeTokens.isDark) 0.14f else 0.16f),
            shape = CircleShape,
            border = BorderStroke(1.dp, goldAccent.copy(alpha = 0.45f)),
            modifier = modifier,
        ) { content() }
    }
}

@Composable
fun DndCoinPouchCard(
    pouch: CoinPouch,
    modifier: Modifier = Modifier,
    title: String = "Coin Pouch",
    subtitle: String? = null,
    actionLabel: String = "Manage Coins",
    editable: Boolean = false,
    pendingRequests: List<CoinRequest> = emptyList(),
    onCancelRequest: ((String) -> Unit)? = null,
    onOpenEditor: () -> Unit = {},
) {
    val soundManager = LocalDndSoundManager.current
    val goldAccent = coinAccentColor(CoinType.GP)

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.2.dp, goldAccent.copy(alpha = 0.45f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Header row: Leather Pouch art + Title + Total GP Value badge + Manage CTA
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
                        shape = RoundedCornerShape(12.dp),
                        color = goldAccent.copy(alpha = if (DndThemeTokens.isDark) 0.16f else 0.14f),
                        border = BorderStroke(1.dp, goldAccent.copy(alpha = 0.48f)),
                        modifier = Modifier.size(44.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(4.dp)) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_coin_pouch),
                                contentDescription = "Coin pouch",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(36.dp),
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
                            text = subtitle ?: "Worth ${pouch.formattedTotalGp()} total",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (subtitle != null) MaterialTheme.colorScheme.onSurfaceVariant else goldAccent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                if (editable) {
                    Surface(
                        onClick = {
                            soundManager?.play(DndSfx.UI_TAB)
                            onOpenEditor()
                        },
                        color = goldAccent.copy(alpha = if (DndThemeTokens.isDark) 0.22f else 0.20f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, goldAccent.copy(alpha = 0.65f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = actionLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                } else {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, goldAccent.copy(alpha = 0.45f)),
                    ) {
                        Text(
                            text = pouch.formattedTotalGp(),
                            style = DndTextStyles.statCompact.copy(fontWeight = FontWeight.Bold),
                            color = goldAccent,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            // 4-Denomination Grid (PP / GP / SP / CP)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CoinType.entries.forEach { coin ->
                    val qty = pouch.amountOf(coin)
                    val accent = coinAccentColor(coin)
                    Surface(
                        onClick = if (editable) {
                            {
                                soundManager?.play(DndSfx.UI_TAB)
                                onOpenEditor()
                            }
                        } else {
                            {}
                        },
                        enabled = editable,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            width = if (qty > 0) 1.dp else 0.8.dp,
                            color = if (qty > 0) accent.copy(alpha = 0.48f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                        ),
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 9.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            DndCoinIcon(type = coin, size = 28.dp)
                            Text(
                                text = qty.toString(),
                                style = DndTextStyles.statValue.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold),
                                color = if (qty > 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                                maxLines = 1,
                            )
                            Text(
                                text = coin.code,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.6.sp,
                                ),
                                color = accent,
                            )
                        }
                    }
                }
            }

            if (subtitle != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "1 PP = 10 GP · 1 GP = 10 SP · 1 SP = 10 CP",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "Total: ${pouch.formattedTotalGp()}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = goldAccent,
                    )
                }
            }

            if (pendingRequests.isNotEmpty()) {
                val amberAccent = Color(0xFFE8A44A)
                Surface(
                    color = amberAccent.copy(alpha = if (DndThemeTokens.isDark) 0.14f else 0.12f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, amberAccent.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "PENDING DM APPROVAL (${pendingRequests.size})",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.7.sp,
                            ),
                            color = amberAccent,
                        )
                        pendingRequests.forEach { req ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    DndCoinIcon(type = req.coinType, size = 18.dp)
                                    Column {
                                        Text(
                                            text = "${req.formattedSummary()} requested",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        if (req.note.isNotBlank()) {
                                            Text(
                                                text = req.note,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                }
                                if (editable && onCancelRequest != null) {
                                    Surface(
                                        onClick = { onCancelRequest(req.id) },
                                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        shape = CircleShape,
                                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                                    ) {
                                        Text(
                                            text = "Cancel",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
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
}

private enum class CoinDialogMode(val label: String) {
    RECEIVE("+ Receive"),
    SPEND("- Spend"),
    DIRECT("Set Exact"),
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DndCoinAdjustDialog(
    heroName: String,
    currentPouch: CoinPouch,
    isDmMode: Boolean = false,
    requireDmApprovalForReceive: Boolean = false,
    isSaving: Boolean = false,
    onDismiss: () -> Unit,
    onConfirm: (CoinPouch) -> Unit,
    onSubmitCoinRequest: ((CoinType, Int, String) -> Unit)? = null,
) {
    val soundManager = LocalDndSoundManager.current
    val availableModes = remember(requireDmApprovalForReceive) {
        if (requireDmApprovalForReceive) {
            listOf(CoinDialogMode.RECEIVE, CoinDialogMode.SPEND)
        } else {
            CoinDialogMode.entries.toList()
        }
    }
    var mode by rememberSaveable { mutableStateOf(CoinDialogMode.RECEIVE) }
    if (mode !in availableModes) mode = CoinDialogMode.RECEIVE
    var selectedCoin by rememberSaveable { mutableStateOf(CoinType.GP) }
    var amountText by rememberSaveable { mutableStateOf("10") }
    var requestNote by rememberSaveable { mutableStateOf("") }
    var draftPouch by remember(currentPouch) { mutableStateOf(currentPouch) }

    val parsedAmount = amountText.toIntOrNull()?.coerceAtLeast(0) ?: 0
    val previewPouch: CoinPouch? = remember(mode, selectedCoin, parsedAmount, draftPouch) {
        when (mode) {
            CoinDialogMode.RECEIVE -> draftPouch.adjust(selectedCoin, parsedAmount)
            CoinDialogMode.SPEND -> when (selectedCoin) {
                CoinType.PP -> draftPouch.spendSmart(costPp = parsedAmount)
                CoinType.GP -> draftPouch.spendSmart(costGp = parsedAmount)
                CoinType.SP -> draftPouch.spendSmart(costSp = parsedAmount)
                CoinType.CP -> draftPouch.spendSmart(costCp = parsedAmount)
            }
            CoinDialogMode.DIRECT -> draftPouch
        }
    }

    val goldAccent = coinAccentColor(CoinType.GP)
    val spendNeedsChange = mode == CoinDialogMode.SPEND &&
        previewPouch != null &&
        parsedAmount > draftPouch.amountOf(selectedCoin)

    Dialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainer,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.4.dp, goldAccent.copy(alpha = 0.58f)),
            shadowElevation = 12.dp,
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .padding(vertical = 16.dp),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Dialog Header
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
                        Image(
                            painter = painterResource(id = R.drawable.ic_coin_pouch),
                            contentDescription = null,
                            modifier = Modifier.size(34.dp),
                        )
                        Column {
                            Text(
                                text = if (isDmMode) "DM Treasury · $heroName" else "$heroName's Coin Pouch",
                                style = DndTextStyles.titleBar,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = if (isDmMode) "Award loot, deduct tavern fees, or set exact wealth"
                                else "Track coins spent or earned at the table",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    IconButton(onClick = onDismiss, enabled = !isSaving) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close")
                    }
                }

                // Current Balance Strip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    CoinType.entries.forEach { coin ->
                        val accent = coinAccentColor(coin)
                        val count = draftPouch.amountOf(coin)
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(0.9.dp, accent.copy(alpha = 0.38f)),
                            modifier = Modifier.weight(1f),
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                DndCoinIcon(type = coin, size = 20.dp)
                                Text(
                                    text = "$count",
                                    style = DndTextStyles.statCompact.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = coin.code,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                    color = accent,
                                )
                            }
                        }
                    }
                }

                // Mode Switcher (+ Receive / - Spend / Set Exact)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    availableModes.forEach { tab ->
                        val active = mode == tab
                        val activeColor = when (tab) {
                            CoinDialogMode.RECEIVE -> if (requireDmApprovalForReceive) Color(0xFFE8A44A) else Color(0xFF4CD97B)
                            CoinDialogMode.SPEND -> Color(0xFFE86A5A)
                            CoinDialogMode.DIRECT -> goldAccent
                        }
                        val tabLabel = if (tab == CoinDialogMode.RECEIVE && requireDmApprovalForReceive) {
                            "+ Request DM"
                        } else {
                            tab.label
                        }
                        Surface(
                            onClick = {
                                soundManager?.play(DndSfx.UI_TAB)
                                mode = tab
                            },
                            color = if (active) activeColor.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(
                                width = if (active) 1.5.dp else 1.dp,
                                color = if (active) activeColor else MaterialTheme.colorScheme.outlineVariant,
                            ),
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(
                                text = tabLabel,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                ),
                                color = if (active) activeColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 9.dp),
                            )
                        }
                    }
                }

                if (mode != CoinDialogMode.DIRECT) {
                    // Coin Type Picker
                    Text(
                        text = if (mode == CoinDialogMode.RECEIVE) "CHOOSE COIN TO ADD" else "CHOOSE COIN TO SPEND",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        CoinType.entries.forEach { coin ->
                            val picked = selectedCoin == coin
                            val accent = coinAccentColor(coin)
                            Surface(
                                onClick = {
                                    soundManager?.play(DndSfx.UI_TAB)
                                    selectedCoin = coin
                                },
                                color = if (picked) accent.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceContainerHigh,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(
                                    width = if (picked) 2.dp else 1.dp,
                                    color = if (picked) accent else MaterialTheme.colorScheme.outlineVariant,
                                ),
                                modifier = Modifier.weight(1f),
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    DndCoinIcon(type = coin, size = 26.dp)
                                    Text(
                                        text = coin.code,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (picked) accent else MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                    }

                    // Quick Amount Pills + Custom Amount Input
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        listOf(1, 5, 10, 25, 50, 100).forEach { preset ->
                            val isSelected = parsedAmount == preset
                            Surface(
                                onClick = {
                                    soundManager?.play(DndSfx.UI_TAB)
                                    amountText = preset.toString()
                                },
                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                                shape = CircleShape,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                ),
                            ) {
                                Text(
                                    text = "$preset ${selectedCoin.code}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { raw -> amountText = raw.filter(Char::isDigit).take(6) },
                        label = {
                            Text(
                                when {
                                    mode == CoinDialogMode.RECEIVE && requireDmApprovalForReceive ->
                                        "Amount to request from DM (${selectedCoin.label})"
                                    mode == CoinDialogMode.RECEIVE ->
                                        "Amount to receive (${selectedCoin.label})"
                                    else ->
                                        "Amount to spend (${selectedCoin.label})"
                                },
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        leadingIcon = { DndCoinIcon(type = selectedCoin, size = 22.dp) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )

                    if (mode == CoinDialogMode.RECEIVE && requireDmApprovalForReceive) {
                        OutlinedTextField(
                            value = requestNote,
                            onValueChange = { requestNote = it.take(80) },
                            label = { Text("Reason for DM (optional)") },
                            placeholder = { Text("e.g., Quest reward, sold goblin gear...") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Surface(
                            color = Color(0xFFE8A44A).copy(alpha = if (DndThemeTokens.isDark) 0.14f else 0.12f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Color(0xFFE8A44A).copy(alpha = 0.55f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "DM Confirmation Required: Your request will be sent to the DM. Coins are added only after the DM approves.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(10.dp),
                            )
                        }
                    }

                    // Live Outcome Preview Banner
                    if (previewPouch == null) {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.85f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "Not enough wealth to spend $parsedAmount ${selectedCoin.code}. Available total: ${draftPouch.formattedTotalGp()}.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(10.dp),
                            )
                        }
                    } else {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, goldAccent.copy(alpha = 0.40f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Text(
                                    text = "After update: ${previewPouch.pp} PP · ${previewPouch.gp} GP · ${previewPouch.sp} SP · ${previewPouch.cp} CP (${previewPouch.formattedTotalGp()})",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                if (spendNeedsChange) {
                                    Text(
                                        text = "Auto-change active: larger coins will be broken cleanly to cover the cost.",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = goldAccent,
                                    )
                                }
                            }
                        }
                    }
                } else {
                    // Direct Exact Editor (4 rows)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        CoinType.entries.forEach { coin ->
                            val count = draftPouch.amountOf(coin)
                            val accent = coinAccentColor(coin)
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        DndCoinIcon(type = coin, size = 24.dp)
                                        Column {
                                            Text(
                                                text = coin.label,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = MaterialTheme.colorScheme.onSurface,
                                            )
                                            Text(
                                                text = coin.code,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = accent,
                                            )
                                        }
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        IconButton(
                                            onClick = { draftPouch = draftPouch.adjust(coin, -1) },
                                            enabled = count > 0,
                                            modifier = Modifier.size(34.dp),
                                        ) {
                                            Icon(Icons.Rounded.Remove, contentDescription = "Decrease ${coin.code}", modifier = Modifier.size(18.dp))
                                        }
                                        Text(
                                            text = "$count",
                                            style = DndTextStyles.statValue.copy(fontSize = 16.sp),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.width(44.dp),
                                        )
                                        IconButton(
                                            onClick = { draftPouch = draftPouch.adjust(coin, 1) },
                                            modifier = Modifier.size(34.dp),
                                        ) {
                                            Icon(Icons.Rounded.Add, contentDescription = "Increase ${coin.code}", modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Auto-Convert Utility Strip
                val canConsolidateToGp = draftPouch.safeCp >= 10 || draftPouch.safeSp >= 10
                val canConsolidateToPp = draftPouch.safeGp >= 10 || canConsolidateToGp
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = {
                            soundManager?.play(DndSfx.UI_TAB)
                            draftPouch = draftPouch.consolidate(convertToPlatinum = false)
                        },
                        enabled = canConsolidateToGp && !isSaving,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Rounded.AutoFixHigh, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Roll Up → GP", style = MaterialTheme.typography.labelSmall)
                    }
                    OutlinedButton(
                        onClick = {
                            soundManager?.play(DndSfx.UI_TAB)
                            draftPouch = draftPouch.consolidate(convertToPlatinum = true)
                        },
                        enabled = canConsolidateToPp && !isSaving,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Rounded.AutoFixHigh, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Roll Up → PP", style = MaterialTheme.typography.labelSmall)
                    }
                }

                // Footer Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        enabled = !isSaving,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(0.42f)
                            .height(46.dp),
                    ) {
                        Text("Cancel")
                    }
                    val isPlayerRequestMode = mode == CoinDialogMode.RECEIVE && requireDmApprovalForReceive
                    val targetResult = previewPouch
                    val canSubmit = if (isPlayerRequestMode) {
                        parsedAmount > 0 && !isSaving && onSubmitCoinRequest != null
                    } else {
                        targetResult != null && !isSaving &&
                            (mode == CoinDialogMode.DIRECT || parsedAmount > 0 || targetResult != currentPouch)
                    }
                    Button(
                        onClick = {
                            if (isPlayerRequestMode && onSubmitCoinRequest != null) {
                                soundManager?.play(DndSfx.UI_CLICK)
                                onSubmitCoinRequest(selectedCoin, parsedAmount, requestNote)
                            } else if (targetResult != null) {
                                soundManager?.play(DndSfx.UI_CLICK)
                                onConfirm(targetResult)
                            }
                        },
                        enabled = canSubmit,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                        modifier = Modifier
                            .weight(0.58f)
                            .height(46.dp),
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(18.dp),
                            )
                        } else {
                            val btnText = when {
                                isPlayerRequestMode -> "Request +$parsedAmount ${selectedCoin.code}"
                                mode == CoinDialogMode.RECEIVE -> if (isDmMode) "Award +$parsedAmount ${selectedCoin.code}" else "Add +$parsedAmount ${selectedCoin.code}"
                                mode == CoinDialogMode.SPEND && parsedAmount == 0 && draftPouch != currentPouch -> "Save Roll-Up"
                                mode == CoinDialogMode.SPEND -> "Spend -$parsedAmount ${selectedCoin.code}"
                                else -> "Save Coins"
                            }
                            Text(btnText, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
