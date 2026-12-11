package com.dndcompanion.core.designsystem

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import com.dndcompanion.R
import com.dndcompanion.core.audio.DndSfx
import com.dndcompanion.core.audio.LocalDndSoundManager
import com.dndcompanion.core.data.rules.SrdArtMapper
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
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
    val iconRes = SrdArtMapper.conditionIconDrawable(name, category.name)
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
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = prefix,
                modifier = Modifier.size(16.dp),
            )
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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    painter = painterResource(
                        id = if (tier == HealthTier.CRITICAL) R.drawable.ic_gi_death_skull else R.drawable.ic_gi_hearts,
                    ),
                    contentDescription = null,
                    tint = barColor,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = "$currentHp / $maxHp HP",
                    style = DndTextStyles.statCompact,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                if (tempHp > 0) {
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

/**
 * Subtle vellum / obsidian grain backdrop matching Design v0.4 foundations.
 */
@Composable
fun TexturedBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val isDark = DndThemeTokens.isDark
    val texRes = if (isDark) R.drawable.ui_texture_obsidian_grain else R.drawable.ui_texture_vellum_grain
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Image(
            painter = painterResource(id = texRes),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alpha = if (isDark) 0.14f else 0.22f,
            modifier = Modifier.fillMaxSize(),
        )
        content()
    }
}

/**
 * High-hierarchy fantasy sanctuary container framed with 4 brass/bronze ornamental corners (Design v0.4).
 */
@Composable
fun OrnamentalCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    borderColor: Color = MaterialTheme.colorScheme.primary.copy(alpha = 0.65f),
    shape: Shape = MaterialTheme.shapes.medium,
    cornerSize: androidx.compose.ui.unit.Dp = 14.dp,
    content: @Composable BoxScope.() -> Unit,
) {
    val isDark = DndThemeTokens.isDark
    val tl = if (isDark) R.drawable.ui_corner_002_tl_brass else R.drawable.ui_corner_002_tl_bronze
    val tr = if (isDark) R.drawable.ui_corner_002_tr_brass else R.drawable.ui_corner_002_tr_bronze
    val bl = if (isDark) R.drawable.ui_corner_002_bl_brass else R.drawable.ui_corner_002_bl_bronze
    val br = if (isDark) R.drawable.ui_corner_002_br_brass else R.drawable.ui_corner_002_br_bronze

    Surface(
        color = containerColor,
        shape = shape,
        border = BorderStroke(1.25.dp, borderColor),
        modifier = modifier,
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            content()
            Image(
                painter = painterResource(id = tl),
                contentDescription = null,
                alpha = 0.72f,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(3.dp)
                    .size(cornerSize),
            )
            Image(
                painter = painterResource(id = tr),
                contentDescription = null,
                alpha = 0.72f,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(3.dp)
                    .size(cornerSize),
            )
            Image(
                painter = painterResource(id = bl),
                contentDescription = null,
                alpha = 0.72f,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(3.dp)
                    .size(cornerSize),
            )
            Image(
                painter = painterResource(id = br),
                contentDescription = null,
                alpha = 0.72f,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(3.dp)
                    .size(cornerSize),
            )
        }
    }
}

/**
 * Clean tactical fantasy RPG bevel card without corner-overlapping filigree overlays,
 * ensuring dense controls and action buttons never collide with borders.
 */
@Composable
fun DndRpgTacticalCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    borderColor: Color = accentColor.copy(alpha = 0.55f),
    shape: Shape = RoundedCornerShape(16.dp),
    showTopAccentBar: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        color = containerColor,
        shape = shape,
        border = BorderStroke(1.25.dp, borderColor),
        shadowElevation = 3.dp,
        modifier = modifier,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            if (showTopAccentBar) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    accentColor.copy(alpha = 0.18f),
                                    accentColor.copy(alpha = 0.92f),
                                    accentColor.copy(alpha = 0.18f),
                                ),
                            ),
                        ),
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(contentPadding),
                verticalArrangement = Arrangement.spacedBy(DndDimens.sm),
                content = content,
            )
        }
    }
}

/**
 * Symmetrical brass/bronze scroll divider used between hero/sheet/auth sections (Design v0.4).
 */
@Composable
fun OrnamentalDivider(
    modifier: Modifier = Modifier,
) {
    val isDark = DndThemeTokens.isDark
    val res = if (isDark) R.drawable.ui_divider_sym_scroll_brass else R.drawable.ui_divider_sym_scroll_bronze
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = DndDimens.xs),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(id = res),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth(0.72f)
                .height(18.dp),
        )
    }
}

data class DndNavDestination(
    val label: String,
    @DrawableRes val iconRes: Int,
    @DrawableRes val darkArtRes: Int? = null,
    @DrawableRes val lightArtRes: Int? = null,
    val hasAlertPip: Boolean = false,
) {
    @DrawableRes
    fun resolvedArtRes(isDark: Boolean): Int? = if (isDark) darkArtRes else lightArtRes
}

/**
 * Bespoke Fantasy RPG Adaptive Navigation Scaffold:
 * - Mobile (< 600dp): Floating gilded obsidian/vellum dock with diamond filigree crest & spring-animated tabs.
 * - Tablet (>= 600dp): Ornate left-edge RPG Crest Rail with D20 seal & spring-animated gilded pills.
 */
@Composable
fun DndRpgNavigationScaffold(
    destinations: List<DndNavDestination>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        if (useRail) {
            Row(modifier = Modifier.fillMaxSize()) {
                DndRpgNavigationRail(
                    destinations = destinations,
                    selectedIndex = selectedIndex,
                    onSelect = onSelect,
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                ) {
                    content()
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                ) {
                    content()
                }
                DndRpgBottomDock(
                    destinations = destinations,
                    selectedIndex = selectedIndex,
                    onSelect = onSelect,
                )
            }
        }
    }
}

@Composable
private fun DndRpgBottomDock(
    destinations: List<DndNavDestination>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
) {
    val isDark = DndThemeTokens.isDark
    val colorScheme = MaterialTheme.colorScheme
    val barTopColor = if (isDark) colorScheme.surfaceContainer else colorScheme.surface
    val barBotColor = if (isDark) colorScheme.surface else colorScheme.surfaceContainer
    val subtleEdgeColor = colorScheme.outlineVariant.copy(alpha = if (isDark) 0.90f else 0.78f)
    val grainRes = if (isDark) R.drawable.ui_texture_obsidian_grain else R.drawable.ui_texture_vellum_grain

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Transparent),
        contentAlignment = Alignment.BottomCenter,
    ) {
        // 1. Textured Game Navigation Dock Surface (clean sculpted top bevel)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .matchParentSize()
                .background(Brush.verticalGradient(listOf(barTopColor, barBotColor))),
        ) {
            Image(
                painter = painterResource(id = grainRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alpha = if (isDark) 0.14f else 0.18f,
                modifier = Modifier.matchParentSize(),
            )
            // Top subtle metallic engraved border + inner highlight
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.2.dp)
                    .align(Alignment.TopCenter)
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                subtleEdgeColor.copy(alpha = 0.45f),
                                colorScheme.primary.copy(alpha = if (isDark) 0.55f else 0.42f),
                                subtleEdgeColor.copy(alpha = 0.45f),
                            ),
                        ),
                    ),
            )
        }

        // 2. Raised Pedestal Pill Tabs + Subtle Vertical Filigree Dividers
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            destinations.forEachIndexed { idx, dest ->
                DndRpgMedallionNavItem(
                    destination = dest,
                    selected = idx == selectedIndex,
                    onClick = { onSelect(idx) },
                    modifier = Modifier.weight(1f),
                )
                // Subtle vertical filigree separator between tabs
                if (idx < destinations.lastIndex) {
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(34.dp)
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color.Transparent,
                                        colorScheme.outlineVariant.copy(alpha = 0.75f),
                                        Color.Transparent,
                                    ),
                                ),
                            ),
                    )
                }
            }
        }
    }
}

@Composable
private fun DndRpgMedallionNavItem(
    destination: DndNavDestination,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val soundManager = LocalDndSoundManager.current
    val interactionSource = remember { MutableInteractionSource() }

    val popOffsetY by animateDpAsState(
        targetValue = if (selected) (-2).dp else 0.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "nav_offset",
    )
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.06f else 0.96f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "nav_scale",
    )
    val glowAlpha by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = tween(220),
        label = "nav_glow",
    )

    val isDark = DndThemeTokens.isDark
    val colorScheme = MaterialTheme.colorScheme
    val resolvedArt = destination.resolvedArtRes(isDark)
    val activeAccent = colorScheme.primary
    val inactiveTint = colorScheme.onSurfaceVariant
    val labelColor by animateColorAsState(
        targetValue = if (selected) activeAccent else inactiveTint.copy(alpha = 0.85f),
        label = "nav_label",
    )
    val pedestalBg by animateColorAsState(
        targetValue = if (selected) {
            if (isDark) colorScheme.surfaceContainerHigh else colorScheme.primaryContainer.copy(alpha = 0.58f)
        } else {
            Color.Transparent
        },
        label = "pedestal_bg",
    )
    val pedestalBorder by animateColorAsState(
        targetValue = if (selected) {
            activeAccent.copy(alpha = if (isDark) 0.62f else 0.52f)
        } else {
            Color.Transparent
        },
        label = "pedestal_border",
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .padding(horizontal = 4.dp)
            .offset(y = popOffsetY)
            .clip(RoundedCornerShape(14.dp))
            .background(pedestalBg)
            .drawWithContent {
                drawContent()
                if (selected) {
                    val stroke = 1.dp.toPx()
                    drawRoundRect(
                        color = pedestalBorder,
                        topLeft = Offset(stroke / 2f, stroke / 2f),
                        size = Size(size.width - stroke, size.height - stroke),
                        cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
                        style = Stroke(width = stroke),
                    )
                }
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    if (!selected) soundManager?.play(DndSfx.UI_TAB)
                    onClick()
                },
            ),
    ) {
        Column(
            modifier = Modifier
                .defaultMinSize(minHeight = 56.dp)
                .padding(horizontal = 6.dp, vertical = 5.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            val iconBoxSize = 38.dp
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(iconBoxSize)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    },
            ) {
                // Soft restrained spotlight behind active icon
                if (glowAlpha > 0.01f) {
                    Canvas(modifier = Modifier.size(iconBoxSize + 14.dp)) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    activeAccent.copy(alpha = (if (isDark) 0.28f else 0.18f) * glowAlpha),
                                    Color.Transparent,
                                ),
                                center = center,
                                radius = size.minDimension / 2f,
                            ),
                        )
                    }
                }

                if (resolvedArt != null) {
                    Image(
                        painter = painterResource(id = resolvedArt),
                        contentDescription = destination.label,
                        contentScale = ContentScale.Fit,
                        alpha = if (selected) 1f else 0.72f,
                        modifier = Modifier.size(34.dp),
                    )
                } else {
                    Icon(
                        painter = painterResource(id = destination.iconRes),
                        contentDescription = destination.label,
                        tint = if (selected) activeAccent else inactiveTint,
                        modifier = Modifier.size(22.dp),
                    )
                }

                if (destination.hasAlertPip) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 3.dp, y = (-1).dp)
                            .size(15.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFDC3A3A))
                            .drawWithContent {
                                drawContent()
                                drawCircle(
                                    color = Color(0xFFFFF4DC),
                                    style = Stroke(width = 1.2.dp.toPx()),
                                )
                            },
                    ) {
                        Text(
                            text = "!",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                lineHeight = 9.sp,
                            ),
                            color = Color.White,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = destination.label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = if (selected) 10.5.sp else 9.5.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    letterSpacing = 0.3.sp,
                ),
                color = labelColor,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun DndRpgNavigationRail(
    destinations: List<DndNavDestination>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
) {
    val isDark = DndThemeTokens.isDark
    val railBg = if (isDark) Color(0xFF171411) else Color(0xFFF4EDE0)
    val sealRes = if (isDark) R.drawable.ui_seal_d20_brass else R.drawable.ui_seal_d20_bronze

    Row(
        modifier = Modifier
            .fillMaxHeight()
            .width(104.dp)
            .background(railBg),
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 6.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Image(
                painter = painterResource(id = sealRes),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(34.dp),
            )
            Image(
                painter = painterResource(id = R.drawable.ic_nav_diamond_crest),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .width(44.dp)
                    .height(10.dp),
            )
            Spacer(modifier = Modifier.height(4.dp))
            destinations.forEachIndexed { idx, dest ->
                DndRpgNavItemTile(
                    destination = dest,
                    selected = idx == selectedIndex,
                    onClick = { onSelect(idx) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(1.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.65f),
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                        ),
                    ),
                ),
        )
    }
}

@Composable
private fun DndRpgNavItemTile(
    destination: DndNavDestination,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.04f else 0.96f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "nav_scale",
    )
    val bgColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
        } else {
            Color.Transparent
        },
        label = "nav_bg",
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.78f)
        } else {
            Color.Transparent
        },
        label = "nav_border",
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        label = "nav_tint",
    )
    val interactionSource = remember { MutableInteractionSource() }
    val soundManager = LocalDndSoundManager.current

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    if (!selected) soundManager?.play(DndSfx.UI_TAB)
                    onClick()
                },
            ),
    ) {
        Column(
            modifier = Modifier
                .defaultMinSize(minHeight = 52.dp)
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            val railArt = destination.resolvedArtRes(DndThemeTokens.isDark)
            if (railArt != null) {
                Image(
                    painter = painterResource(id = railArt),
                    contentDescription = destination.label,
                    contentScale = ContentScale.Fit,
                    alpha = if (selected) 1f else 0.82f,
                    modifier = Modifier.size(30.dp),
                )
            } else {
                Icon(
                    painter = painterResource(id = destination.iconRes),
                    contentDescription = destination.label,
                    tint = contentColor,
                    modifier = Modifier.size(21.dp),
                )
            }
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = destination.label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    letterSpacing = 0.2.sp,
                ),
                color = contentColor,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
            if (selected) {
                Spacer(modifier = Modifier.height(2.dp))
                Box(
                    modifier = Modifier
                        .width(16.dp)
                        .height(2.5.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                )
            }
        }
    }
}

/**
 * Tactile gilded RPG back medallion button (replaces generic Android back arrow).
 */
@Composable
fun DndRpgBackMedallion(
    onClick: () -> Unit,
    contentDescription: String = "Back",
    modifier: Modifier = Modifier,
) {
    val isDark = DndThemeTokens.isDark
    val soundManager = LocalDndSoundManager.current
    Surface(
        onClick = {
            soundManager?.play(DndSfx.UI_CLICK)
            onClick()
        },
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = if (isDark) 0.88f else 0.94f),
        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.72f)),
        shadowElevation = 2.dp,
        modifier = modifier.size(40.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                painter = painterResource(id = R.drawable.ic_rpg_back_chevron),
                contentDescription = contentDescription,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

/**
 * Pulsing Live / Syncing / Archived status badge for compact RPG top headers.
 */
@Composable
fun DndLivePulseBadge(
    label: String,
    isLive: Boolean,
    isWarning: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val pulseAlpha: Float
    val pulseScale: Float
    if (isLive) {
        val infiniteTransition = rememberInfiniteTransition(label = "live_pulse")
        val animatedAlpha by infiniteTransition.animateFloat(
            initialValue = 0.45f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 950),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "pulse_alpha",
        )
        val animatedScale by infiniteTransition.animateFloat(
            initialValue = 0.85f,
            targetValue = 1.25f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 950),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "pulse_scale",
        )
        pulseAlpha = animatedAlpha
        pulseScale = animatedScale
    } else {
        pulseAlpha = 1.0f
        pulseScale = 1.0f
    }

    val dotColor = when {
        isWarning -> MaterialTheme.colorScheme.tertiary
        isLive -> MaterialTheme.colorScheme.secondary
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val containerColor = when {
        isWarning -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.92f)
        isLive -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.92f)
        else -> MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.92f)
    }
    val textColor = when {
        isWarning -> MaterialTheme.colorScheme.onTertiaryContainer
        isLive -> MaterialTheme.colorScheme.onSecondaryContainer
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        shape = CircleShape,
        color = containerColor,
        border = BorderStroke(1.dp, dotColor.copy(alpha = 0.45f)),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .graphicsLayer {
                        if (isLive) {
                            scaleX = pulseScale
                            scaleY = pulseScale
                            alpha = pulseAlpha
                        }
                    }
                    .clip(CircleShape)
                    .background(dotColor),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = textColor,
                maxLines = 1,
            )
        }
    }
}

/**
 * Compact Illustrated RPG Top Bar (~64dp content height) with gilded Back Medallion,
 * crisp readable scrim in Obsidian & Vellum, and optional right-side badge/action slot.
 */
@Composable
fun DndCompactRpgTopBar(
    title: String,
    subtitle: String,
    @DrawableRes bannerRes: Int,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    backContentDescription: String = "Back",
    trailing: @Composable () -> Unit = {},
) {
    val isDark = DndThemeTokens.isDark
    val surfaceColor = MaterialTheme.colorScheme.surface

    Surface(
        color = surfaceColor,
        tonalElevation = 2.dp,
        modifier = modifier.fillMaxWidth(),
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = bannerRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alpha = if (isDark) 0.52f else 0.85f,
                modifier = Modifier.matchParentSize(),
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            0.0f to surfaceColor.copy(alpha = if (isDark) 0.92f else 0.90f),
                            0.55f to surfaceColor.copy(alpha = if (isDark) 0.72f else 0.65f),
                            1.0f to surfaceColor.copy(alpha = if (isDark) 0.35f else 0.25f),
                        ),
                    ),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = DndDimens.md, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
            ) {
                DndRpgBackMedallion(
                    onClick = onBack,
                    contentDescription = backContentDescription,
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = DndTextStyles.titleBar,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (subtitle.isNotBlank()) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                trailing()
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.20f),
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.75f),
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.20f),
                            ),
                        ),
                    ),
            )
        }
    }
}

data class DndRpgTabSpec(
    val label: String,
    @DrawableRes val iconRes: Int,
    @DrawableRes val badgeIconRes: Int? = null,
)

/**
 * Tactile RPG Crest Pill Tab Strip with open-source RPG icons, gilded active border,
 * and spring-animated selection feel (replaces flat Material PrimaryTabRow).
 */
@Composable
fun DndRpgTabStrip(
    tabs: List<DndRpgTabSpec>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = DndThemeTokens.isDark
    val trayColor = if (isDark) Color(0xFF1A1714) else Color(0xFFF3ECE0)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = trayColor,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            tabs.forEachIndexed { idx, tab ->
                val selected = idx == selectedIndex
                val scale by animateFloatAsState(
                    targetValue = if (selected) 1.03f else 0.97f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
                    label = "tab_scale_$idx",
                )
                val pillBg by animateColorAsState(
                    targetValue = if (selected) {
                        MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.22f else 0.16f)
                    } else {
                        Color.Transparent
                    },
                    label = "tab_bg_$idx",
                )
                val pillBorder by animateColorAsState(
                    targetValue = if (selected) {
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.80f)
                    } else {
                        Color.Transparent
                    },
                    label = "tab_border_$idx",
                )
                val tint by animateColorAsState(
                    targetValue = if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    label = "tab_tint_$idx",
                )
                val interactionSource = remember { MutableInteractionSource() }
                val soundManager = LocalDndSoundManager.current

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = pillBg,
                    border = BorderStroke(1.dp, pillBorder),
                    modifier = Modifier
                        .weight(1f)
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                        }
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            onClick = {
                                if (!selected) soundManager?.play(DndSfx.UI_TAB)
                                onSelect(idx)
                            },
                        ),
                ) {
                    Column(
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .padding(horizontal = 3.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Box(contentAlignment = Alignment.TopEnd) {
                            Icon(
                                painter = painterResource(id = tab.iconRes),
                                contentDescription = tab.label,
                                tint = tint,
                                modifier = Modifier.size(17.dp),
                            )
                            tab.badgeIconRes?.let { badgeRes ->
                                Icon(
                                    painter = painterResource(id = badgeRes),
                                    contentDescription = null,
                                    tint = tint,
                                    modifier = Modifier
                                        .size(9.dp)
                                        .graphicsLayer {
                                            translationX = 4f
                                            translationY = -2f
                                        },
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            ),
                            color = tint,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Signature Fantasy RPG Beveled Game Frame Card.
 * Replaces plain 1dp flat borders with a double-rimmed metallic bezel, 4 subtle corner rivets,
 * top specular sheen, and optional tactile spring press feedback.
 */
@Composable
fun DndGameFrameCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    cornerRadius: androidx.compose.ui.unit.Dp = 16.dp,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    val isDark = DndThemeTokens.isDark
    val soundManager = LocalDndSoundManager.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && onClick != null && enabled) 0.982f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "game_card_press",
    )

    val outerBrush = Brush.linearGradient(
        listOf(
            accentColor.copy(alpha = if (isDark) 0.85f else 0.78f),
            accentColor.copy(alpha = if (isDark) 0.38f else 0.42f),
            accentColor.copy(alpha = if (isDark) 0.80f else 0.72f),
        ),
    )
    val innerRimColor = accentColor.copy(alpha = if (isDark) 0.28f else 0.30f)
    val rivetColor = accentColor.copy(alpha = if (isDark) 0.90f else 0.85f)
    val specularColor = if (isDark) Color(0x30FFF3D1) else Color(0x55FFFFFF)
    val shape = RoundedCornerShape(cornerRadius)

    Surface(
        shape = shape,
        color = containerColor,
        shadowElevation = if (isDark) 6.dp else 3.dp,
        modifier = modifier
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .clip(shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        enabled = enabled,
                        onClick = {
                            soundManager?.play(DndSfx.UI_CLICK)
                            onClick()
                        },
                    )
                } else {
                    Modifier
                },
            ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .drawWithContent {
                    drawContent()

                    val outerStroke = 1.6.dp.toPx()
                    val outerRadius = cornerRadius.toPx()
                    val inset = 4.5.dp.toPx()
                    val innerRadius = (outerRadius - inset).coerceAtLeast(4f)

                    // 1. Subtle top specular highlight bar
                    drawLine(
                        color = specularColor,
                        start = Offset(outerRadius, outerStroke),
                        end = Offset(size.width - outerRadius, outerStroke),
                        strokeWidth = 1.2.dp.toPx(),
                    )

                    // 2. Outer metallic bezel border
                    drawRoundRect(
                        brush = outerBrush,
                        topLeft = Offset(outerStroke / 2f, outerStroke / 2f),
                        size = Size(size.width - outerStroke, size.height - outerStroke),
                        cornerRadius = CornerRadius(outerRadius, outerRadius),
                        style = Stroke(width = outerStroke),
                    )

                    // 3. Inner engraved filigree hairline
                    drawRoundRect(
                        color = innerRimColor,
                        topLeft = Offset(inset, inset),
                        size = Size(size.width - inset * 2f, size.height - inset * 2f),
                        cornerRadius = CornerRadius(innerRadius, innerRadius),
                        style = Stroke(width = 0.85.dp.toPx()),
                    )

                    // 4. Four tiny metallic corner rivets (strictly in outer rim, never touching content)
                    val rOffset = 7.5.dp.toPx()
                    val rivetRadius = 2.0.dp.toPx()
                    drawCircle(rivetColor, rivetRadius, Offset(rOffset, rOffset))
                    drawCircle(rivetColor, rivetRadius, Offset(size.width - rOffset, rOffset))
                    drawCircle(rivetColor, rivetRadius, Offset(rOffset, size.height - rOffset))
                    drawCircle(rivetColor, rivetRadius, Offset(size.width - rOffset, size.height - rOffset))
                },
            content = content,
        )
    }
}

/**
 * TIER 1 — Primary Fantasy Panel (Champion Showcase & Featured Campaign Cards).
 * Combines subtle Obsidian/Vellum grain texture with a TRUE Android 9-Patch
 * antique brass & emerald filigree frame (ui_frame_primary_rpg.9.png) so the
 * four corner ornaments never distort at any aspect ratio.
 */
@Composable
fun DndPrimaryFantasyPanel(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    content: @Composable BoxScope.() -> Unit,
) {
    val isDark = DndThemeTokens.isDark
    val context = LocalContext.current
    val ninePatchFrame = remember(context) {
        ContextCompat.getDrawable(context, R.drawable.ui_frame_primary_rpg)?.mutate()
    }
    val grainRes = if (isDark) R.drawable.ui_texture_obsidian_grain else R.drawable.ui_texture_vellum_grain
    val innerShape = RoundedCornerShape(12.dp)

    Box(
        modifier = modifier
            .drawWithContent {
                drawContent()
                ninePatchFrame?.let { d ->
                    drawIntoCanvas { canvas ->
                        d.setBounds(0, 0, size.width.toInt(), size.height.toInt())
                        d.draw(canvas.nativeCanvas)
                    }
                }
            },
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp)
                .clip(innerShape)
                .background(containerColor),
        ) {
            Image(
                painter = painterResource(id = grainRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alpha = if (isDark) 0.14f else 0.22f,
                modifier = Modifier.matchParentSize(),
            )
            CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
                content()
            }
        }
    }
}

/**
 * TIER 2 — Secondary Fantasy Panel (Role Action Cards: Host Table & Join via Code).
 * Clean, understated metallic brass/bronze bevel with subtle inner highlight and
 * tactile press feedback — intentionally NO heavy corner ornaments to preserve
 * visual hierarchy beneath Primary Panels.
 */
@Composable
fun DndSecondaryFantasyPanel(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    content: @Composable BoxScope.() -> Unit,
) {
    val isDark = DndThemeTokens.isDark
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.975f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh,
        ),
        label = "secondary_panel_scale",
    )
    val shape = RoundedCornerShape(16.dp)
    val borderBrush = Brush.verticalGradient(
        listOf(
            accentColor.copy(alpha = if (isDark) 0.72f else 0.58f),
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.85f),
            accentColor.copy(alpha = if (isDark) 0.38f else 0.32f),
        ),
    )

    Surface(
        shape = shape,
        color = containerColor,
        tonalElevation = if (isDark) 2.dp else 1.dp,
        shadowElevation = if (pressed) 1.dp else 4.dp,
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithContent {
                    drawContent()
                    val stroke = 1.25.dp.toPx()
                    val radius = 16.dp.toPx()
                    drawRoundRect(
                        brush = borderBrush,
                        topLeft = Offset(stroke / 2f, stroke / 2f),
                        size = Size(size.width - stroke, size.height - stroke),
                        cornerRadius = CornerRadius(radius, radius),
                        style = Stroke(width = stroke),
                    )
                },
            content = content,
        )
    }
}

/**
 * Hand-Painted RPG Title Ribbon Banner (ui_ribbon_badge_rpg) for Champion Showcase header.
 */
@Composable
fun DndRpgTitleRibbon(
    text: String,
    modifier: Modifier = Modifier,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.height(36.dp),
    ) {
        Image(
            painter = painterResource(id = R.drawable.ui_ribbon_badge_rpg),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.matchParentSize(),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.1.sp,
                fontSize = 10.sp,
                lineHeight = 12.sp,
                platformStyle = PlatformTextStyle(includeFontPadding = false),
            ),
            textAlign = TextAlign.Center,
            color = Color(0xFFF5DC9B),
            maxLines = 1,
            modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 3.dp),
        )
    }
}

/**
 * Fantasy RPG Section Header with diamond emblem, crisp section label,
 * trailing fading hairline rule, and optional compact trailing action.
 * Establishes unmistakable visual separation between distinct dashboard zones.
 */
@Composable
fun DndRpgSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
) {
    val primary = MaterialTheme.colorScheme.primary
    val ruleColor = MaterialTheme.colorScheme.outlineVariant

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Canvas(modifier = Modifier.size(9.dp)) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val r = size.minDimension / 2f
            val star = Path().apply {
                moveTo(cx, cy - r)
                lineTo(cx + r * 0.34f, cy - r * 0.34f)
                lineTo(cx + r, cy)
                lineTo(cx + r * 0.34f, cy + r * 0.34f)
                lineTo(cx, cy + r)
                lineTo(cx - r * 0.34f, cy + r * 0.34f)
                lineTo(cx - r, cy)
                lineTo(cx - r * 0.34f, cy - r * 0.34f)
                close()
            }
            drawPath(path = star, color = primary)
        }
        Text(
            text = title,
            style = DndTextStyles.sectionHeader,
            color = primary,
            maxLines = 1,
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            primary.copy(alpha = 0.48f),
                            ruleColor.copy(alpha = 0.45f),
                            Color.Transparent,
                        ),
                    ),
                ),
        )
        if (trailing != null) {
            trailing()
        }
    }
}
