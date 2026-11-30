package com.dndcompanion.core.designsystem

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import com.dndcompanion.core.model.AvatarAppearance

/**
 * High-performance 60 FPS native Compose Canvas 2D cel-shaded bust portrait.
 * Mirrors the exact species, gender, hair style, hair color, and class outfit palette
 * from hero_stage.html so every character list/card displays the hero's real customized look
 * without spawning multiple WebViews inside scrolling lists.
 */
@Composable
fun Hero2DAvatarPortrait(
    species: String,
    className: String,
    appearance: AvatarAppearance,
    modifier: Modifier = Modifier,
) {
    val outfitKey = appearance.outfitStyle.ifBlank { className.lowercase().trim() }
    val bgAccent = portraitClassAccent(className.ifBlank { outfitKey })
    val outfitColor = portraitOutfitMain(outfitKey)
    val outfitTrim = portraitOutfitTrim(outfitKey)
    val hairColor = parseHexColorSafe(appearance.hairColor, Color(0xFF3B2820))
    val spLower = species.lowercase().trim()
    val isFemale = appearance.gender.equals("female", ignoreCase = true)

    val (skinColor, skinShadow) = when (spLower) {
        "elf" -> Color(0xFFF0CFB8) to Color(0xFFD5A98E)
        "dwarf" -> Color(0xFFE6BDA0) to Color(0xFFC49474)
        "dragonborn" -> Color(0xFFB85A42) to Color(0xFF873A28)
        "tiefling" -> Color(0xFFB589B8) to Color(0xFF8C6291)
        "orc" -> Color(0xFF7C9E6E) to Color(0xFF5A7A4E)
        "goliath" -> Color(0xFFB8C2CC) to Color(0xFF8E9AA6)
        else -> Color(0xFFE8BEA0) to Color(0xFFC69777)
    }

    val ink = Color(0xFF191414)

    Box(
        modifier = modifier.background(
            Brush.verticalGradient(
                listOf(
                    bgAccent.copy(alpha = 0.42f),
                    Color(0xFF1A1D26),
                ),
            ),
        ),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w * 0.5f
            val strokeW = (w * 0.032f).coerceIn(1.8f, 4.5f)
            val outline = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)

            // 1. Back hair for Long / Bob / Ponytail
            val hair = appearance.hairStyle.lowercase().trim()
            if (hair == "long" || hair == "bob" || hair == "ponytail") {
                val backHairPath = Path().apply {
                    if (hair == "ponytail") {
                        moveTo(cx + w * 0.08f, h * 0.34f)
                        quadraticTo(cx + w * 0.42f, h * 0.40f, cx + w * 0.34f, h * 0.84f)
                        lineTo(cx + w * 0.14f, h * 0.72f)
                        close()
                    } else {
                        val bottomY = if (hair == "long") h * 0.94f else h * 0.68f
                        moveTo(cx - w * 0.30f, h * 0.38f)
                        lineTo(cx - w * 0.34f, bottomY)
                        lineTo(cx + w * 0.34f, bottomY)
                        lineTo(cx + w * 0.30f, h * 0.38f)
                        close()
                    }
                }
                drawPath(backHairPath, color = hairColor.copy(alpha = 0.85f))
                drawPath(backHairPath, color = ink, style = outline)
            }

            // 2. Shoulders & Class Outfit Tunic
            val shoulderW = if (isFemale) w * 0.36f else w * 0.42f
            val torsoPath = Path().apply {
                moveTo(cx - shoulderW, h * 0.76f)
                quadraticTo(cx, h * 0.68f, cx + shoulderW, h * 0.76f)
                lineTo(cx + shoulderW * 1.1f, h * 1.04f)
                lineTo(cx - shoulderW * 1.1f, h * 1.04f)
                close()
            }
            drawPath(torsoPath, color = outfitColor)
            drawPath(torsoPath, color = ink, style = outline)

            // Center collar/trim V-panel
            val trimPath = Path().apply {
                moveTo(cx - w * 0.13f, h * 0.74f)
                lineTo(cx + w * 0.13f, h * 0.74f)
                lineTo(cx + w * 0.09f, h * 1.04f)
                lineTo(cx - w * 0.09f, h * 1.04f)
                close()
            }
            drawPath(trimPath, color = outfitTrim)
            drawPath(trimPath, color = ink, style = outline)

            // Neck
            drawRoundRect(
                color = skinShadow,
                topLeft = Offset(cx - w * 0.09f, h * 0.60f),
                size = Size(w * 0.18f, h * 0.17f),
                cornerRadius = CornerRadius(4f, 4f),
            )
            drawRoundRect(
                color = ink,
                topLeft = Offset(cx - w * 0.09f, h * 0.60f),
                size = Size(w * 0.18f, h * 0.17f),
                cornerRadius = CornerRadius(4f, 4f),
                style = outline,
            )

            // 3. Ears (Pointed for Elf / Tiefling / Orc / Gnome)
            val pointedEars = spLower in setOf("elf", "tiefling", "orc", "gnome")
            if (pointedEars) {
                listOf(-1f, 1f).forEach { side ->
                    val earPath = Path().apply {
                        moveTo(cx + side * w * 0.22f, h * 0.40f)
                        lineTo(cx + side * w * 0.39f, h * 0.34f)
                        lineTo(cx + side * w * 0.24f, h * 0.51f)
                        close()
                    }
                    drawPath(earPath, color = skinColor)
                    drawPath(earPath, color = ink, style = outline)
                }
            }

            // 4. Horns (Tiefling / Dragonborn)
            if (spLower == "tiefling" || spLower == "dragonborn") {
                val hornCol = if (spLower == "dragonborn") Color(0xFF7A3224) else Color(0xFF3A2A3B)
                listOf(-1f, 1f).forEach { side ->
                    val hornPath = Path().apply {
                        moveTo(cx + side * w * 0.14f, h * 0.24f)
                        quadraticTo(cx + side * w * 0.32f, h * 0.08f, cx + side * w * 0.22f, h * 0.04f)
                        quadraticTo(cx + side * w * 0.18f, h * 0.16f, cx + side * w * 0.07f, h * 0.22f)
                        close()
                    }
                    drawPath(hornPath, color = hornCol)
                    drawPath(hornPath, color = ink, style = outline)
                }
            }

            // 5. Anime-Fantasy Head
            val jawW = if (isFemale) w * 0.21f else w * 0.23f
            val headPath = Path().apply {
                moveTo(cx - w * 0.24f, h * 0.36f)
                quadraticTo(cx - w * 0.24f, h * 0.17f, cx, h * 0.17f)
                quadraticTo(cx + w * 0.24f, h * 0.17f, cx + w * 0.24f, h * 0.36f)
                lineTo(cx + jawW, h * 0.52f)
                quadraticTo(cx + w * 0.11f, h * 0.64f, cx, h * 0.66f)
                quadraticTo(cx - w * 0.11f, h * 0.64f, cx - jawW, h * 0.52f)
                close()
            }
            drawPath(headPath, color = skinColor)
            drawPath(headPath, color = ink, style = outline)

            // Dwarf beard (male)
            if (spLower == "dwarf" && !isFemale) {
                val beardPath = Path().apply {
                    moveTo(cx - w * 0.20f, h * 0.54f)
                    quadraticTo(cx - w * 0.18f, h * 0.74f, cx, h * 0.79f)
                    quadraticTo(cx + w * 0.18f, h * 0.74f, cx + w * 0.20f, h * 0.54f)
                    quadraticTo(cx, h * 0.62f, cx - w * 0.20f, h * 0.54f)
                    close()
                }
                drawPath(beardPath, color = hairColor)
                drawPath(beardPath, color = ink, style = outline)
            }

            // 6. Crisp Anime Eyes & Determined Mouth
            val irisColor = if (spLower == "dragonborn") Color(0xFFE8A832) else Color(0xFF2C6E7A)
            listOf(-1f, 1f).forEach { side ->
                val ex = cx + side * w * 0.105f
                val ey = h * 0.45f
                drawOval(
                    color = Color(0xFFFBF9F5),
                    topLeft = Offset(ex - w * 0.048f, ey - h * 0.032f),
                    size = Size(w * 0.096f, h * 0.064f),
                )
                drawCircle(color = irisColor, radius = w * 0.028f, center = Offset(ex, ey))
                drawCircle(color = ink, radius = w * 0.015f, center = Offset(ex, ey))
                drawCircle(color = Color.White, radius = w * 0.010f, center = Offset(ex - w * 0.012f, ey - h * 0.01f))
                // Upper lash
                drawLine(
                    color = ink,
                    start = Offset(ex - w * 0.052f, ey - h * 0.025f),
                    end = Offset(ex + w * 0.052f, ey - h * 0.025f),
                    strokeWidth = strokeW * 1.15f,
                    cap = StrokeCap.Round,
                )
            }
            // Compact mouth
            drawLine(
                color = ink,
                start = Offset(cx - w * 0.04f, h * 0.56f),
                end = Offset(cx + w * 0.04f, h * 0.56f),
                strokeWidth = strokeW * 0.75f,
                cap = StrokeCap.Round,
            )

            // 7. Front Hair or Hood
            if (hair == "hood") {
                val hoodPath = Path().apply {
                    moveTo(cx - w * 0.34f, h * 0.64f)
                    quadraticTo(cx - w * 0.36f, h * 0.22f, cx, h * 0.10f)
                    quadraticTo(cx + w * 0.36f, h * 0.22f, cx + w * 0.34f, h * 0.64f)
                    lineTo(cx + w * 0.24f, h * 0.56f)
                    quadraticTo(cx + w * 0.24f, h * 0.26f, cx, h * 0.22f)
                    quadraticTo(cx - w * 0.24f, h * 0.26f, cx - w * 0.24f, h * 0.56f)
                    close()
                }
                drawPath(hoodPath, color = outfitColor)
                drawPath(hoodPath, color = ink, style = outline)
            } else {
                val hairPath = Path().apply {
                    moveTo(cx - w * 0.27f, h * 0.44f)
                    quadraticTo(cx - w * 0.30f, h * 0.16f, cx, h * 0.12f)
                    quadraticTo(cx + w * 0.30f, h * 0.16f, cx + w * 0.27f, h * 0.44f)
                    lineTo(cx + w * 0.18f, h * 0.32f)
                    lineTo(cx + w * 0.06f, h * 0.38f)
                    lineTo(cx - w * 0.03f, h * 0.31f)
                    lineTo(cx - w * 0.14f, h * 0.39f)
                    close()
                }
                drawPath(hairPath, color = hairColor)
                drawPath(hairPath, color = ink, style = outline)
            }
        }
    }
}

private fun parseHexColorSafe(hex: String, fallback: Color): Color = runCatching {
    Color(android.graphics.Color.parseColor(hex.trim()))
}.getOrDefault(fallback)

private fun portraitClassAccent(key: String): Color = when (key.lowercase().trim()) {
    "wizard" -> Color(0xFF38C6B4)
    "sorcerer" -> Color(0xFFEB6B38)
    "warlock" -> Color(0xFF9B6CE8)
    "rogue" -> Color(0xFF5A84B8)
    "ranger", "druid" -> Color(0xFF4EA86B)
    "barbarian" -> Color(0xFFD95338)
    "paladin", "cleric" -> Color(0xFFE5B85C)
    "bard" -> Color(0xFFD86688)
    else -> Color(0xFFD4A15E)
}

private fun portraitOutfitMain(key: String): Color = when (key.lowercase().trim()) {
    "wizard" -> Color(0xFF2F827B)
    "rogue" -> Color(0xFF2B4C6B)
    "ranger" -> Color(0xFF2D4A5E)
    "paladin" -> Color(0xFF2E5382)
    "barbarian" -> Color(0xFF6E3B2E)
    "cleric" -> Color(0xFFE4DDD0)
    "bard" -> Color(0xFF7E2B3E)
    "druid" -> Color(0xFF3E6B47)
    "monk" -> Color(0xFFC47A35)
    "sorcerer" -> Color(0xFF24313D)
    "warlock" -> Color(0xFF3B284D)
    else -> Color(0xFF46586B)
}

private fun portraitOutfitTrim(key: String): Color = when (key.lowercase().trim()) {
    "wizard" -> Color(0xFFF2ECE1)
    "rogue" -> Color(0xFFD85A34)
    "ranger" -> Color(0xFF4F7750)
    "paladin" -> Color(0xFFD94136)
    "barbarian" -> Color(0xFFC9B398)
    "cleric" -> Color(0xFFC9963B)
    "bard" -> Color(0xFFE0B254)
    "druid" -> Color(0xFF8F6B43)
    "monk" -> Color(0xFF2E435A)
    "sorcerer" -> Color(0xFFD95134)
    "warlock" -> Color(0xFF38B89A)
    else -> Color(0xFFB98C4E)
}
