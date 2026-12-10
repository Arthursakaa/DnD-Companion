package com.dndcompanion.feature.character

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dndcompanion.R
import com.dndcompanion.core.audio.DndSfx
import com.dndcompanion.core.audio.LocalDndSoundManager
import com.dndcompanion.core.data.rules.SrdArtMapper
import com.dndcompanion.core.designsystem.DndThemeTokens

fun parseHexColorSafe(hex: String, fallback: Color): Color {
    val clean = hex.trim().removePrefix("#")
    if (clean.length != 6 && clean.length != 8) return fallback
    return runCatching {
        val parsed = clean.toLong(16)
        if (clean.length == 6) Color(0xFF000000L or parsed) else Color(parsed)
    }.getOrDefault(fallback)
}

/**
 * Tactile RPG Category Card for Step 3 (Look) sub-sections:
 * Face & Skin, Hair, and Style & Gear.
 * Shows bespoke medallion art, what can be customized, and a live active value preview.
 */
@Composable
fun LookStudioCategoryCard(
    title: String,
    customizeHint: String,
    activePreview: String,
    activeDotColor: Color?,
    @DrawableRes iconRes: Int,
    accentColor: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val soundManager = LocalDndSoundManager.current
    val bgColor = if (selected) {
        accentColor.copy(alpha = if (DndThemeTokens.isDark) 0.22f else 0.16f)
    } else {
        MaterialTheme.colorScheme.surfaceContainer
    }
    Surface(
        onClick = {
            soundManager?.play(DndSfx.UI_TAB)
            onClick()
        },
        color = bgColor,
        shape = RoundedCornerShape(15.dp),
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) accentColor else MaterialTheme.colorScheme.outlineVariant,
        ),
        shadowElevation = if (selected) 4.dp else 1.dp,
        modifier = modifier,
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            if (selected) {
                Surface(
                    shape = CircleShape,
                    color = accentColor,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(16.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = Color(0xFF1A1510),
                            modifier = Modifier.size(10.dp),
                        )
                    }
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = accentColor.copy(alpha = if (selected) 0.24f else 0.12f),
                    border = BorderStroke(1.dp, accentColor.copy(alpha = if (selected) 0.85f else 0.35f)),
                    modifier = Modifier.size(44.dp),
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(4.dp)) {
                        Image(
                            painter = painterResource(id = iconRes),
                            contentDescription = title,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(36.dp),
                        )
                    }
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = customizeHint,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = CircleShape,
                    border = BorderStroke(0.8.dp, if (selected) accentColor.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        if (activeDotColor != null) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .background(activeDotColor, CircleShape),
                            )
                        }
                        Text(
                            text = activePreview,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                            color = if (selected) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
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
 * Stylized RPG Face Expression Preview Card with live Eye Color tinting.
 */
@Composable
fun ExpressionVisualCard(
    id: String,
    label: String,
    eyeColor: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val soundManager = LocalDndSoundManager.current
    val accent = MaterialTheme.colorScheme.primary
    val inkColor = if (DndThemeTokens.isDark) Color(0xFFF2E8D8) else Color(0xFF2B231C)

    Surface(
        onClick = {
            soundManager?.play(DndSfx.UI_TAB)
            onClick()
        },
        color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.78f) else MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(13.dp),
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) accent else MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Canvas(modifier = Modifier.size(36.dp)) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val r = size.minDimension * 0.44f

                // Soft medallion face circle
                drawCircle(
                    color = if (selected) accent.copy(alpha = 0.16f) else inkColor.copy(alpha = 0.08f),
                    radius = r,
                    center = Offset(cx, cy),
                )
                drawCircle(
                    color = inkColor.copy(alpha = 0.55f),
                    radius = r,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.6.dp.toPx()),
                )

                val eyeY = cy - r * 0.08f
                val eyeGap = r * 0.38f
                val eyeR = r * 0.16f

                // Eyes tinted with hero's live Eye Color
                for (dir in listOf(-1f, 1f)) {
                    val ex = cx + dir * eyeGap
                    drawCircle(color = eyeColor, radius = eyeR, center = Offset(ex, eyeY))
                    drawCircle(color = Color.White, radius = eyeR * 0.35f, center = Offset(ex - eyeR * 0.3f, eyeY - eyeR * 0.3f))

                    // Eyebrows per expression
                    val browY = eyeY - r * 0.30f
                    val browPath = Path()
                    when (id.lowercase()) {
                        "fierce" -> {
                            browPath.moveTo(ex - dir * eyeR * 1.4f, browY - r * 0.10f)
                            browPath.lineTo(ex + dir * eyeR * 1.3f, browY + r * 0.12f)
                        }
                        "determined" -> {
                            browPath.moveTo(ex - dir * eyeR * 1.3f, browY - r * 0.04f)
                            browPath.lineTo(ex + dir * eyeR * 1.3f, browY + r * 0.06f)
                        }
                        "confident" -> {
                            if (dir > 0f) {
                                browPath.moveTo(ex - eyeR * 1.2f, browY + r * 0.03f)
                                browPath.lineTo(ex + eyeR * 1.2f, browY - r * 0.10f)
                            } else {
                                browPath.moveTo(ex - eyeR * 1.2f, browY)
                                browPath.lineTo(ex + eyeR * 1.2f, browY)
                            }
                        }
                        "cheerful" -> {
                            browPath.moveTo(ex - eyeR * 1.1f, browY)
                            browPath.quadraticTo(ex, browY - r * 0.15f, ex + eyeR * 1.1f, browY)
                        }
                        else -> { // stoic
                            browPath.moveTo(ex - eyeR * 1.2f, browY)
                            browPath.lineTo(ex + eyeR * 1.2f, browY)
                        }
                    }
                    drawPath(browPath, color = inkColor, style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round))
                }

                // Mouth per expression
                val mouthY = cy + r * 0.38f
                val mouthPath = Path()
                when (id.lowercase()) {
                    "cheerful" -> {
                        mouthPath.moveTo(cx - r * 0.32f, mouthY - r * 0.06f)
                        mouthPath.quadraticTo(cx, mouthY + r * 0.24f, cx + r * 0.32f, mouthY - r * 0.06f)
                    }
                    "confident" -> {
                        mouthPath.moveTo(cx - r * 0.28f, mouthY + r * 0.04f)
                        mouthPath.quadraticTo(cx + r * 0.08f, mouthY + r * 0.08f, cx + r * 0.34f, mouthY - r * 0.12f)
                    }
                    "fierce" -> {
                        mouthPath.moveTo(cx - r * 0.30f, mouthY + r * 0.10f)
                        mouthPath.quadraticTo(cx, mouthY - r * 0.10f, cx + r * 0.30f, mouthY + r * 0.10f)
                    }
                    "stoic" -> {
                        mouthPath.moveTo(cx - r * 0.26f, mouthY)
                        mouthPath.lineTo(cx + r * 0.26f, mouthY)
                    }
                    else -> { // determined
                        mouthPath.moveTo(cx - r * 0.26f, mouthY)
                        mouthPath.quadraticTo(cx, mouthY + r * 0.06f, cx + r * 0.26f, mouthY - r * 0.03f)
                    }
                }
                drawPath(mouthPath, color = inkColor, style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                ),
                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Glossy Iris Swatch Row for Eye Color selection.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EyeIrisSwatchRow(
    swatches: List<Pair<String, Pair<String, Color>>>,
    selectedHex: String,
    onSelect: (String) -> Unit,
) {
    val soundManager = LocalDndSoundManager.current
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        swatches.forEach { (hex, labelAndColor) ->
            val (label, irisColor) = labelAndColor
            val selected = selectedHex.equals(hex, ignoreCase = true)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier.clickable {
                    soundManager?.play(DndSfx.UI_TAB)
                    onSelect(hex)
                },
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(38.dp),
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val c = Offset(size.width / 2f, size.height / 2f)
                        val outerR = size.minDimension / 2f
                        if (selected) {
                            drawCircle(color = Color(0xFFEBC254), radius = outerR, center = c)
                        }
                        // Dark limbal ring
                        drawCircle(color = Color(0xFF1A1715), radius = outerR - 2.5.dp.toPx(), center = c)
                        // Vibrant iris
                        drawCircle(color = irisColor, radius = outerR - 4.5.dp.toPx(), center = c)
                        // Pupil
                        drawCircle(color = Color(0xFF100E12), radius = outerR * 0.28f, center = c)
                        // Specular catchlight
                        drawCircle(
                            color = Color.White.copy(alpha = 0.90f),
                            radius = outerR * 0.14f,
                            center = Offset(c.x - outerR * 0.24f, c.y - outerR * 0.24f),
                        )
                    }
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                    ),
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/**
 * Visual Hair Silhouette Card dynamically tinted with the hero's live Hair Color.
 */
@Composable
fun HairStyleVisualCard(
    styleId: String,
    label: String,
    hairColor: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val soundManager = LocalDndSoundManager.current
    val accent = MaterialTheme.colorScheme.primary
    val skinHint = if (DndThemeTokens.isDark) Color(0xFFD8B89E).copy(alpha = 0.55f) else Color(0xFFC89E7E).copy(alpha = 0.65f)
    val outline = if (DndThemeTokens.isDark) Color(0xFF14110F) else Color(0xFF2B2118)

    Surface(
        onClick = {
            soundManager?.play(DndSfx.UI_TAB)
            onClick()
        },
        color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f) else MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(13.dp),
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) accent else MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Canvas(modifier = Modifier.size(40.dp)) {
                val cx = size.width / 2f
                val cy = size.height * 0.56f
                val hr = size.minDimension * 0.27f

                // Back hair volume (for long styles)
                when (styleId) {
                    "long", "waves" -> {
                        val back = Path().apply {
                            moveTo(cx - hr * 1.15f, cy - hr * 0.4f)
                            quadraticTo(cx - hr * 1.45f, cy + hr * 1.1f, cx - hr * 0.95f, size.height * 0.95f)
                            lineTo(cx + hr * 0.95f, size.height * 0.95f)
                            quadraticTo(cx + hr * 1.45f, cy + hr * 1.1f, cx + hr * 1.15f, cy - hr * 0.4f)
                            close()
                        }
                        drawPath(back, color = hairColor)
                    }
                    "ponytail" -> {
                        val tail = Path().apply {
                            moveTo(cx + hr * 0.55f, cy - hr * 0.9f)
                            quadraticTo(cx + hr * 1.75f, cy - hr * 0.6f, cx + hr * 1.35f, cy + hr * 1.1f)
                            quadraticTo(cx + hr * 0.95f, cy + hr * 0.4f, cx + hr * 0.45f, cy - hr * 0.3f)
                            close()
                        }
                        drawPath(tail, color = hairColor)
                    }
                    "twintails" -> {
                        for (dir in listOf(-1f, 1f)) {
                            val tail = Path().apply {
                                moveTo(cx + dir * hr * 0.85f, cy - hr * 0.5f)
                                quadraticTo(cx + dir * hr * 1.75f, cy + hr * 0.2f, cx + dir * hr * 1.25f, cy + hr * 1.35f)
                                quadraticTo(cx + dir * hr * 0.85f, cy + hr * 0.7f, cx + dir * hr * 0.75f, cy)
                                close()
                            }
                            drawPath(tail, color = hairColor)
                        }
                    }
                    "braid" -> {
                        for (i in 0..3) {
                            drawCircle(
                                color = hairColor,
                                radius = hr * (0.36f - i * 0.05f),
                                center = Offset(cx + hr * 0.95f, cy + hr * (0.15f + i * 0.38f)),
                            )
                        }
                    }
                }

                // Base head silhouette
                drawCircle(color = skinHint, radius = hr, center = Offset(cx, cy))
                drawCircle(color = outline.copy(alpha = 0.45f), radius = hr, center = Offset(cx, cy), style = Stroke(1.2.dp.toPx()))

                // Front hair cap / silhouette
                when (styleId) {
                    "bald" -> {
                        // Subtle specular gleam on shaved head
                        drawArc(
                            color = Color.White.copy(alpha = 0.65f),
                            startAngle = 210f,
                            sweepAngle = 55f,
                            useCenter = false,
                            topLeft = Offset(cx - hr * 0.72f, cy - hr * 0.72f),
                            size = Size(hr * 1.44f, hr * 1.44f),
                            style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round),
                        )
                    }
                    "spiky" -> {
                        val p = Path().apply {
                            moveTo(cx - hr * 1.05f, cy - hr * 0.1f)
                            lineTo(cx - hr * 1.25f, cy - hr * 0.95f)
                            lineTo(cx - hr * 0.45f, cy - hr * 0.75f)
                            lineTo(cx, cy - hr * 1.48f)
                            lineTo(cx + hr * 0.45f, cy - hr * 0.75f)
                            lineTo(cx + hr * 1.25f, cy - hr * 0.95f)
                            lineTo(cx + hr * 1.05f, cy - hr * 0.1f)
                            quadraticTo(cx, cy - hr * 0.45f, cx - hr * 1.05f, cy - hr * 0.1f)
                            close()
                        }
                        drawPath(p, color = hairColor)
                    }
                    "mohawk" -> {
                        val p = Path().apply {
                            moveTo(cx - hr * 0.38f, cy - hr * 0.45f)
                            lineTo(cx - hr * 0.45f, cy - hr * 1.38f)
                            lineTo(cx, cy - hr * 1.62f)
                            lineTo(cx + hr * 0.45f, cy - hr * 1.38f)
                            lineTo(cx + hr * 0.38f, cy - hr * 0.45f)
                            close()
                        }
                        drawPath(p, color = hairColor)
                    }
                    "hood" -> {
                        val hood = Path().apply {
                            moveTo(cx, cy - hr * 1.55f)
                            quadraticTo(cx + hr * 1.55f, cy - hr * 1.05f, cx + hr * 1.35f, cy + hr * 1.15f)
                            lineTo(cx + hr * 0.75f, cy + hr * 1.15f)
                            quadraticTo(cx + hr * 1.0f, cy - hr * 0.75f, cx, cy - hr * 0.85f)
                            quadraticTo(cx - hr * 1.0f, cy - hr * 0.75f, cx - hr * 0.75f, cy + hr * 1.15f)
                            lineTo(cx - hr * 1.35f, cy + hr * 1.15f)
                            quadraticTo(cx - hr * 1.55f, cy - hr * 1.05f, cx, cy - hr * 1.55f)
                            close()
                        }
                        drawPath(hood, color = Color(0xFF4A3D35))
                        drawPath(hood, color = accent.copy(alpha = 0.7f), style = Stroke(1.4.dp.toPx()))
                    }
                    "bob" -> {
                        val p = Path().apply {
                            moveTo(cx - hr * 1.25f, cy + hr * 0.75f)
                            quadraticTo(cx - hr * 1.35f, cy - hr * 1.25f, cx, cy - hr * 1.25f)
                            quadraticTo(cx + hr * 1.35f, cy - hr * 1.25f, cx + hr * 1.25f, cy + hr * 0.75f)
                            lineTo(cx + hr * 0.85f, cy + hr * 0.55f)
                            quadraticTo(cx + hr * 0.85f, cy - hr * 0.55f, cx, cy - hr * 0.55f)
                            quadraticTo(cx - hr * 0.85f, cy - hr * 0.55f, cx - hr * 0.85f, cy + hr * 0.55f)
                            close()
                        }
                        drawPath(p, color = hairColor)
                    }
                    "warrior" -> {
                        val p = Path().apply {
                            moveTo(cx - hr * 1.3f, cy + hr * 0.5f)
                            lineTo(cx - hr * 1.05f, cy - hr * 1.15f)
                            lineTo(cx - hr * 0.25f, cy - hr * 1.32f)
                            lineTo(cx + hr * 0.35f, cy - hr * 1.28f)
                            lineTo(cx + hr * 1.15f, cy - hr * 1.05f)
                            lineTo(cx + hr * 1.3f, cy + hr * 0.5f)
                            lineTo(cx + hr * 0.85f, cy - hr * 0.2f)
                            quadraticTo(cx, cy - hr * 0.55f, cx - hr * 0.85f, cy - hr * 0.2f)
                            close()
                        }
                        drawPath(p, color = hairColor)
                    }
                    else -> { // swept, long, waves, ponytail, twintails, braid
                        val p = Path().apply {
                            moveTo(cx - hr * 1.10f, cy + hr * 0.05f)
                            quadraticTo(cx - hr * 1.15f, cy - hr * 1.28f, cx, cy - hr * 1.25f)
                            quadraticTo(cx + hr * 1.15f, cy - hr * 1.28f, cx + hr * 1.10f, cy + hr * 0.05f)
                            quadraticTo(cx + hr * 0.35f, cy - hr * 0.55f, cx - hr * 0.15f, cy - hr * 0.35f)
                            quadraticTo(cx - hr * 0.65f, cy - hr * 0.55f, cx - hr * 1.10f, cy + hr * 0.05f)
                            close()
                        }
                        drawPath(p, color = hairColor)
                    }
                }
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                ),
                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
        }
    }
}

private data class AccessoryVisualMeta(
    val subtitle: String,
    @DrawableRes val iconRes: Int,
    val accentHex: Long,
)

private fun accessoryVisualMeta(id: String): AccessoryVisualMeta = when (id.lowercase()) {
    "circlet" -> AccessoryVisualMeta("Gilded brow diadem", R.drawable.ic_gi_crown, 0xFFEBC254)
    "scarf" -> AccessoryVisualMeta("Wind-swept neck scarf", R.drawable.ic_rpg_cloak_accessory, 0xFFE86A5A)
    "pauldrons" -> AccessoryVisualMeta("Forged shoulder plates", R.drawable.ic_gi_shield, 0xFF9BA8B8)
    "scar" -> AccessoryVisualMeta("Battle-worn cheek scar", R.drawable.ic_gi_crossed_swords, 0xFFD96B6B)
    "eyepatch" -> AccessoryVisualMeta("Rogue leather eyepatch", R.drawable.ic_gi_blindfold, 0xFFA67BFF)
    "glasses" -> AccessoryVisualMeta("Round scholar lenses", R.drawable.ic_gi_eye_target, 0xFF66C8E8)
    "halo" -> AccessoryVisualMeta("Celestial light crown", R.drawable.ic_gi_sparkles, 0xFFF5CF6B)
    else -> AccessoryVisualMeta("Clean unadorned look", R.drawable.ic_rpg_slot_empty, 0xFF8A837A)
}

/**
 * Visual Cosmetic Accessory Card with RPG Icon & concise description.
 */
@Composable
fun AccessoryVisualCard(
    id: String,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val soundManager = LocalDndSoundManager.current
    val meta = accessoryVisualMeta(id)
    val accent = Color(meta.accentHex)

    Surface(
        onClick = {
            soundManager?.play(DndSfx.UI_TAB)
            onClick()
        },
        color = if (selected) accent.copy(alpha = if (DndThemeTokens.isDark) 0.22f else 0.16f) else MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(13.dp),
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) accent else MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = accent.copy(alpha = if (selected) 0.28f else 0.14f),
                border = BorderStroke(1.dp, accent.copy(alpha = if (selected) 0.85f else 0.40f)),
                modifier = Modifier.size(32.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(id = meta.iconRes),
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(17.dp),
                    )
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = meta.subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * Illustrated Class Outfit Preview Card (reuses high-fantasy class portraits).
 */
@Composable
fun OutfitVisualCard(
    styleId: String,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val soundManager = LocalDndSoundManager.current
    val accent = MaterialTheme.colorScheme.primary
    Surface(
        onClick = {
            soundManager?.play(DndSfx.EQUIP_ARMOR)
            onClick()
        },
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(13.dp),
        border = BorderStroke(if (selected) 2.2.dp else 1.dp, if (selected) accent else MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = if (selected) 3.dp else 1.dp,
        modifier = modifier.aspectRatio(0.95f),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = SrdArtMapper.classCardDrawable(styleId)),
                contentDescription = label,
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopCenter,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color.Transparent,
                            0.48f to Color.Transparent,
                            1.0f to Color(0xFF0E0D0C).copy(alpha = 0.92f),
                        ),
                    ),
            )
            if (selected) {
                Surface(
                    color = accent,
                    shape = CircleShape,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(5.dp)
                        .size(18.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(11.dp),
                        )
                    }
                }
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                ),
                color = if (selected) Color(0xFFF6D98B) else Color(0xFFF5EFE6),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 4.dp, vertical = 6.dp),
            )
        }
    }
}
