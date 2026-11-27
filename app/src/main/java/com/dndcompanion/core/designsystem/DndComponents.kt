package com.dndcompanion.core.designsystem

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.dndcompanion.core.model.EffectCategory
import com.dndcompanion.core.model.HealthTier
import com.dndcompanion.core.model.healthTierForHp

enum class BannerSeverity {
    INFO,
    OFFLINE_WARNING,
    ERROR,
}

/**
 * Filled brass/bronze primary CTA with 1.dp top specular highlight and 48.dp touch floor.
 */
@Composable
fun BevelPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
) {
    val specular = DndThemeTokens.extendedColors.bevelSpecular
    Button(
        onClick = onClick,
        enabled = enabled && !loading,
        shape = MaterialTheme.shapes.small,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
        ),
        contentPadding = PaddingValues(horizontal = DndDimens.lg, vertical = DndDimens.md),
        modifier = modifier
            .defaultMinSize(minWidth = DndDimens.minTouchTarget, minHeight = DndDimens.minTouchTarget)
            .drawWithCache {
                onDrawWithContent {
                    drawContent()
                    if (enabled && !loading) {
                        drawLine(
                            color = specular,
                            start = Offset(12f, 1.5f),
                            end = Offset(size.width - 12f, 1.5f),
                            strokeWidth = 2f,
                        )
                    }
                }
            },
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.onPrimary,
            )
            Spacer(modifier = Modifier.width(DndDimens.sm))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Non-blocking inline feedback banner (FR-11.5: never masks failed writes or fakes synced state).
 */
@Composable
fun StatusFeedbackBanner(
    severity: BannerSeverity,
    message: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    val container = when (severity) {
        BannerSeverity.INFO -> DndThemeTokens.extendedColors.infoContainer
        BannerSeverity.OFFLINE_WARNING -> MaterialTheme.colorScheme.tertiaryContainer
        BannerSeverity.ERROR -> MaterialTheme.colorScheme.errorContainer
    }
    val content = when (severity) {
        BannerSeverity.INFO -> DndThemeTokens.extendedColors.info
        BannerSeverity.OFFLINE_WARNING -> MaterialTheme.colorScheme.onTertiaryContainer
        BannerSeverity.ERROR -> MaterialTheme.colorScheme.onErrorContainer
    }
    val icon = when (severity) {
        BannerSeverity.INFO -> Icons.Rounded.Info
        BannerSeverity.OFFLINE_WARNING -> Icons.Rounded.CloudOff
        BannerSeverity.ERROR -> Icons.Rounded.ErrorOutline
    }

    Surface(
        color = container,
        contentColor = content,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, content.copy(alpha = 0.25f)),
        modifier = modifier
            .fillMaxWidth()
            .semantics { liveRegion = LiveRegionMode.Polite },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = DndDimens.md, vertical = DndDimens.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(DndDimens.sm))
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.weight(1f),
            )
            if (actionLabel != null && onAction != null) {
                TextButton(
                    onClick = onAction,
                    modifier = Modifier.defaultMinSize(
                        minWidth = DndDimens.minTouchTarget,
                        minHeight = DndDimens.minTouchTarget,
                    ),
                ) {
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = content,
                    )
                }
            }
        }
    }
}

/**
 * Distinct status effect chip honoring Decision 8 (Standard 2024 vs DM Custom vs Cosmetic).
 */
@Composable
fun ConditionChip(
    name: String,
    category: EffectCategory,
    modifier: Modifier = Modifier,
    durationLabel: String? = null,
    onClick: () -> Unit = {},
) {
    val container = when (category) {
        EffectCategory.STANDARD -> MaterialTheme.colorScheme.surfaceContainerHigh
        EffectCategory.CUSTOM -> MaterialTheme.colorScheme.tertiaryContainer
        EffectCategory.COSMETIC -> MaterialTheme.colorScheme.secondaryContainer
    }
    val content = when (category) {
        EffectCategory.STANDARD -> MaterialTheme.colorScheme.onSurface
        EffectCategory.CUSTOM -> MaterialTheme.colorScheme.onTertiaryContainer
        EffectCategory.COSMETIC -> MaterialTheme.colorScheme.onSecondaryContainer
    }
    val icon = when (category) {
        EffectCategory.STANDARD -> Icons.Rounded.Shield
        EffectCategory.CUSTOM -> Icons.Rounded.Tune
        EffectCategory.COSMETIC -> Icons.Rounded.AutoAwesome
    }
    val prefix = when (category) {
        EffectCategory.STANDARD -> "Std"
        EffectCategory.CUSTOM -> "Custom"
        EffectCategory.COSMETIC -> "Cosmetic"
    }

    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = container,
        contentColor = content,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.defaultMinSize(minHeight = DndDimens.minTouchTarget),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = DndDimens.md, vertical = DndDimens.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DndDimens.xs),
        ) {
            Icon(imageVector = icon, contentDescription = prefix, modifier = Modifier.size(16.dp))
            Text(
                text = if (durationLabel != null) "$name · $durationLabel" else name,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Tabular HP bar pairing color with explicit non-color text tier ([Healthy], [Bloodied], [0 HP · Dying]).
 */
@Composable
fun HpBarAndReadout(
    currentHp: Int,
    maxHp: Int,
    tempHp: Int,
    modifier: Modifier = Modifier,
    caption: String = "DM Synced",
) {
    val tier = healthTierForHp(currentHp, maxHp)
    val extended = DndThemeTokens.extendedColors
    val barColor = when (tier) {
        HealthTier.HEALTHY -> extended.hpHealthy
        HealthTier.BLOODIED -> extended.hpBloodied
        HealthTier.CRITICAL -> extended.hpCritical
    }
    val tierLabel = when (tier) {
        HealthTier.HEALTHY -> "Healthy"
        HealthTier.BLOODIED -> "Bloodied"
        HealthTier.CRITICAL -> "0 HP · Dying"
    }
    val progress = if (maxHp > 0) (currentHp.toFloat() / maxHp.toFloat()).coerceIn(0f, 1f) else 0f

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "$currentHp / $maxHp HP",
                    style = DndTextStyles.statCompact,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                if (tempHp > 0) {
                    Spacer(modifier = Modifier.width(DndDimens.sm))
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.secondaryContainer)
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                    ) {
                        Text(
                            text = "+$tempHp Temp",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                }
            }
            Text(
                text = "$tierLabel · $caption",
                style = MaterialTheme.typography.labelMedium,
                color = barColor,
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { progress },
            color = barColor,
            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(MaterialTheme.shapes.extraSmall),
        )
    }
}

@Composable
fun DndSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = title.uppercase(),
        style = DndTextStyles.sectionHeader,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier,
    )
}
