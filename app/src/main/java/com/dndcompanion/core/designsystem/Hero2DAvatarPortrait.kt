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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.dndcompanion.core.model.AvatarAppearance

/**
 * High-performance 60 FPS native Compose Canvas 2D cel-shaded bust portrait.
 * Uses uniform scaling (minOf width/height) so proportions never stretch on any card size.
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
            drawHero2DCharacter(
                species = species,
                className = className,
                appearance = appearance,
                halfBody = false,
            )
        }
    }
}

/**
 * Transparent-background, uniform-scaled 2D cel-shaded half-body (waist-up, unarmed) hero renderer
 * designed for campaign card watermarks & preview banners with zero aspect-ratio distortion.
 */
@Composable
fun Hero2DHalfBodyWatermark(
    species: String,
    className: String,
    appearance: AvatarAppearance,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        drawHero2DCharacter(
            species = species,
            className = className,
            appearance = appearance,
            halfBody = true,
        )
    }
}

private fun DrawScope.drawHero2DCharacter(
    species: String,
    className: String,
    appearance: AvatarAppearance,
    halfBody: Boolean,
) {
    val outfitKey = appearance.outfitStyle.ifBlank { className.lowercase().trim() }
    val outfitColor = portraitOutfitMain(outfitKey)
    val outfitTrim = portraitOutfitTrim(outfitKey)
    val hairColor = parseHexColorSafe(appearance.hairColor, Color(0xFF3B2820))
    val spLower = species.lowercase().trim()
    val isFemale = appearance.gender.equals("female", ignoreCase = true)

    val (baseSkin, baseShadow) = when (spLower) {
        "elf" -> Color(0xFFF0CFB8) to Color(0xFFD5A98E)
        "dwarf" -> Color(0xFFE6BDA0) to Color(0xFFC49474)
        "dragonborn" -> Color(0xFFB85A42) to Color(0xFF873A28)
        "tiefling" -> Color(0xFFB589B8) to Color(0xFF8C6291)
        "orc" -> Color(0xFF7C9E6E) to Color(0xFF5A7A4E)
        "goliath" -> Color(0xFFB8C2CC) to Color(0xFF8E9AA6)
        else -> Color(0xFFE8BEA0) to Color(0xFFC69777)
    }
    val skinColor = if (appearance.skinTone.startsWith("#")) {
        parseHexColorSafe(appearance.skinTone, baseSkin)
    } else {
        baseSkin
    }
    val skinShadow = if (appearance.skinTone.startsWith("#")) {
        darkenColor(skinColor, 0.82f)
    } else {
        baseShadow
    }
    val irisColor = if (appearance.eyeColor.startsWith("#")) {
        parseHexColorSafe(appearance.eyeColor, if (spLower == "dragonborn") Color(0xFFE8A832) else Color(0xFF2C6E7A))
    } else {
        if (spLower == "dragonborn") Color(0xFFE8A832) else Color(0xFF2C6E7A)
    }

    val ink = Color(0xFF191414)
    val hair = appearance.hairStyle.lowercase().trim()
    val expr = appearance.expression.lowercase().trim()

    // Strict uniform scale unit so avatar NEVER stretches on rectangular containers
    val u = minOf(size.width, size.height)
    val cx = size.width * 0.5f
    val topY = if (halfBody) (size.height - u) * 0.35f else (size.height - u) * 0.5f
    val scale = if (halfBody) 0.72f else 1.0f
    val headShiftY = if (halfBody) -u * 0.04f else 0f

    fun sx(dx: Float): Float = cx + dx * u * scale
    fun sy(yNorm: Float): Float = topY + headShiftY + yNorm * u * scale

    val strokeW = (u * (if (halfBody) 0.022f else 0.032f)).coerceIn(1.5f, 4.0f)
    val outline = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)

    // 0. Back Cloak / Cape (visible in half-body or when custom cloakColor set)
    val customCloak = appearance.cloakColor.takeIf { it.startsWith("#") }?.let { parseHexColorSafe(it, outfitColor) }
    if (halfBody && (customCloak != null || outfitKey in setOf("wizard", "warlock", "ranger", "druid", "paladin", "bard"))) {
        val cloakCol = customCloak ?: darkenColor(outfitColor, 0.70f)
        val cloakPath = Path().apply {
            moveTo(sx(-0.38f), sy(0.76f))
            quadraticTo(sx(-0.52f), sy(1.12f), sx(-0.56f), sy(1.48f))
            lineTo(sx(0.56f), sy(1.48f))
            quadraticTo(sx(0.52f), sy(1.12f), sx(0.38f), sy(0.76f))
            close()
        }
        drawPath(cloakPath, color = cloakCol)
        drawPath(cloakPath, color = ink, style = outline)
    }

    // 1. Back hair for Long / Bob / Ponytail / Braid / Waves
    if (hair in setOf("long", "bob", "ponytail", "braid", "waves")) {
        val backHairPath = Path().apply {
            when (hair) {
                "ponytail" -> {
                    moveTo(sx(0.08f), sy(0.34f))
                    quadraticTo(sx(0.42f), sy(0.40f), sx(0.34f), sy(0.84f))
                    lineTo(sx(0.14f), sy(0.72f))
                    close()
                }
                "braid" -> {
                    moveTo(sx(0.16f), sy(0.42f))
                    quadraticTo(sx(0.30f), sy(0.72f), sx(0.22f), sy(0.98f))
                    lineTo(sx(0.10f), sy(0.92f))
                    close()
                }
                else -> {
                    val bottomY = if (hair == "long" || hair == "waves") sy(0.96f) else sy(0.68f)
                    moveTo(sx(-0.30f), sy(0.38f))
                    lineTo(sx(-0.34f), bottomY)
                    lineTo(sx(0.34f), bottomY)
                    lineTo(sx(0.30f), sy(0.38f))
                    close()
                }
            }
        }
        drawPath(backHairPath, color = darkenColor(hairColor, 0.85f))
        drawPath(backHairPath, color = ink, style = outline)
    }

    // 2. Relaxed Arms (Half-body only, UNARMED — no weapon)
    val shoulderW = if (isFemale) 0.34f else 0.40f
    if (halfBody) {
        listOf(-1f, 1f).forEach { side ->
            val armPath = Path().apply {
                moveTo(sx(side * (shoulderW - 0.04f)), sy(0.77f))
                lineTo(sx(side * (shoulderW + 0.14f)), sy(0.84f))
                lineTo(sx(side * (shoulderW + 0.16f)), sy(1.36f))
                lineTo(sx(side * (shoulderW - 0.02f)), sy(1.36f))
                close()
            }
            drawPath(armPath, color = darkenColor(outfitColor, 0.86f))
            drawPath(armPath, color = ink, style = outline)
        }
    }

    // 3. Shoulders, Torso & Class Outfit Tunic
    val torsoBottom = if (halfBody) 1.46f else 1.06f
    val torsoPath = Path().apply {
        moveTo(sx(-shoulderW), sy(0.76f))
        quadraticTo(sx(0f), sy(0.68f), sx(shoulderW), sy(0.76f))
        lineTo(sx(shoulderW * (if (halfBody) 0.92f else 1.08f)), sy(torsoBottom))
        lineTo(sx(-shoulderW * (if (halfBody) 0.92f else 1.08f)), sy(torsoBottom))
        close()
    }
    drawPath(torsoPath, color = outfitColor)
    drawPath(torsoPath, color = ink, style = outline)

    // Center collar/trim V-panel
    val trimPath = Path().apply {
        moveTo(sx(-0.13f), sy(0.74f))
        lineTo(sx(0.13f), sy(0.74f))
        lineTo(sx(0.09f), sy(torsoBottom))
        lineTo(sx(-0.09f), sy(torsoBottom))
        close()
    }
    drawPath(trimPath, color = outfitTrim)
    drawPath(trimPath, color = ink, style = outline)

    // Waist Belt & Brass Buckle (Half-body detail)
    if (halfBody) {
        val beltTop = sy(1.24f)
        val beltH = u * scale * 0.10f
        val beltW = (shoulderW * 1.84f) * u * scale
        drawRect(
            color = Color(0xFF4A3123),
            topLeft = Offset(cx - beltW / 2f, beltTop),
            size = Size(beltW, beltH),
        )
        drawRect(
            color = ink,
            topLeft = Offset(cx - beltW / 2f, beltTop),
            size = Size(beltW, beltH),
            style = outline,
        )
        val buckleW = u * scale * 0.12f
        drawRect(
            color = Color(0xFFD8A852),
            topLeft = Offset(cx - buckleW / 2f, beltTop - 1.5f),
            size = Size(buckleW, beltH + 3f),
        )
        drawRect(
            color = ink,
            topLeft = Offset(cx - buckleW / 2f, beltTop - 1.5f),
            size = Size(buckleW, beltH + 3f),
            style = outline,
        )
    }

    // Neck
    val neckW = 0.18f * u * scale
    val neckH = 0.17f * u * scale
    drawRoundRect(
        color = skinShadow,
        topLeft = Offset(cx - neckW / 2f, sy(0.60f)),
        size = Size(neckW, neckH),
        cornerRadius = CornerRadius(4f, 4f),
    )
    drawRoundRect(
        color = ink,
        topLeft = Offset(cx - neckW / 2f, sy(0.60f)),
        size = Size(neckW, neckH),
        cornerRadius = CornerRadius(4f, 4f),
        style = outline,
    )

    // 4. Ears (Pointed for Elf / Tiefling / Orc / Gnome)
    val pointedEars = spLower in setOf("elf", "tiefling", "orc", "gnome")
    if (pointedEars) {
        listOf(-1f, 1f).forEach { side ->
            val earPath = Path().apply {
                moveTo(sx(side * 0.22f), sy(0.40f))
                lineTo(sx(side * 0.39f), sy(0.34f))
                lineTo(sx(side * 0.24f), sy(0.51f))
                close()
            }
            drawPath(earPath, color = skinColor)
            drawPath(earPath, color = ink, style = outline)
        }
    }

    // 5. Horns (Tiefling / Dragonborn)
    if (spLower == "tiefling" || spLower == "dragonborn") {
        val hornCol = if (spLower == "dragonborn") Color(0xFF7A3224) else Color(0xFF3A2A3B)
        listOf(-1f, 1f).forEach { side ->
            val hornPath = Path().apply {
                moveTo(sx(side * 0.14f), sy(0.24f))
                quadraticTo(sx(side * 0.32f), sy(0.08f), sx(side * 0.22f), sy(0.04f))
                quadraticTo(sx(side * 0.18f), sy(0.16f), sx(side * 0.07f), sy(0.22f))
                close()
            }
            drawPath(hornPath, color = hornCol)
            drawPath(hornPath, color = ink, style = outline)
        }
    }

    // 6. Anime-Fantasy Head
    val jawW = if (isFemale) 0.21f else 0.23f
    val headPath = Path().apply {
        moveTo(sx(-0.24f), sy(0.36f))
        quadraticTo(sx(-0.24f), sy(0.17f), sx(0f), sy(0.17f))
        quadraticTo(sx(0.24f), sy(0.17f), sx(0.24f), sy(0.36f))
        lineTo(sx(jawW), sy(0.52f))
        quadraticTo(sx(0.11f), sy(0.64f), sx(0f), sy(0.66f))
        quadraticTo(sx(-0.11f), sy(0.64f), sx(-jawW), sy(0.52f))
        close()
    }
    drawPath(headPath, color = skinColor)
    drawPath(headPath, color = ink, style = outline)

    // Dwarf beard (male)
    if (spLower == "dwarf" && !isFemale) {
        val beardPath = Path().apply {
            moveTo(sx(-0.20f), sy(0.54f))
            quadraticTo(sx(-0.18f), sy(0.74f), sx(0f), sy(0.79f))
            quadraticTo(sx(0.18f), sy(0.74f), sx(0.20f), sy(0.54f))
            quadraticTo(sx(0f), sy(0.62f), sx(-0.20f), sy(0.54f))
            close()
        }
        drawPath(beardPath, color = hairColor)
        drawPath(beardPath, color = ink, style = outline)
    }

    // 7. Crisp Anime Eyes & Expression Mouth
    listOf(-1f, 1f).forEach { side ->
        val ex = sx(side * 0.105f)
        val ey = sy(0.45f)
        val ew = 0.096f * u * scale
        val eh = 0.064f * u * scale
        drawOval(
            color = Color(0xFFFBF9F5),
            topLeft = Offset(ex - ew / 2f, ey - eh / 2f),
            size = Size(ew, eh),
        )
        drawCircle(color = irisColor, radius = 0.028f * u * scale, center = Offset(ex, ey))
        drawCircle(color = ink, radius = 0.015f * u * scale, center = Offset(ex, ey))
        drawCircle(
            color = Color.White,
            radius = 0.010f * u * scale,
            center = Offset(ex - 0.012f * u * scale, ey - 0.010f * u * scale),
        )
        val browTilt = when (expr) {
            "fierce" -> side * -0.018f * u * scale
            "cheerful" -> side * 0.010f * u * scale
            else -> 0f
        }
        drawLine(
            color = ink,
            start = Offset(ex - 0.052f * u * scale, ey - 0.025f * u * scale - browTilt),
            end = Offset(ex + 0.052f * u * scale, ey - 0.025f * u * scale + browTilt),
            strokeWidth = strokeW * 1.15f,
            cap = StrokeCap.Round,
        )
    }

    val mouthPath = Path().apply {
        when (expr) {
            "cheerful" -> {
                moveTo(sx(-0.045f), sy(0.55f))
                quadraticTo(sx(0f), sy(0.60f), sx(0.045f), sy(0.55f))
            }
            "confident" -> {
                moveTo(sx(-0.04f), sy(0.565f))
                quadraticTo(sx(0.01f), sy(0.57f), sx(0.05f), sy(0.54f))
            }
            "fierce" -> {
                moveTo(sx(-0.045f), sy(0.575f))
                quadraticTo(sx(0f), sy(0.545f), sx(0.045f), sy(0.575f))
            }
            else -> {
                moveTo(sx(-0.04f), sy(0.56f))
                lineTo(sx(0.04f), sy(0.56f))
            }
        }
    }
    drawPath(mouthPath, color = ink, style = Stroke(width = strokeW * 0.75f, cap = StrokeCap.Round))

    // 8. Front Hair or Hood
    if (hair == "bald") {
        // Shaved / Mystic head
    } else if (hair == "hood") {
        val hoodPath = Path().apply {
            moveTo(sx(-0.34f), sy(0.64f))
            quadraticTo(sx(-0.36f), sy(0.22f), sx(0f), sy(0.10f))
            quadraticTo(sx(0.36f), sy(0.22f), sx(0.34f), sy(0.64f))
            lineTo(sx(0.24f), sy(0.56f))
            quadraticTo(sx(0.24f), sy(0.26f), sx(0f), sy(0.22f))
            quadraticTo(sx(-0.24f), sy(0.26f), sx(-0.24f), sy(0.56f))
            close()
        }
        drawPath(hoodPath, color = outfitColor)
        drawPath(hoodPath, color = ink, style = outline)
    } else if (hair == "mohawk") {
        val crestPath = Path().apply {
            moveTo(sx(-0.08f), sy(0.27f))
            lineTo(sx(-0.09f), sy(0.10f))
            lineTo(sx(0f), sy(0.04f))
            lineTo(sx(0.09f), sy(0.10f))
            lineTo(sx(0.08f), sy(0.27f))
            close()
        }
        drawPath(crestPath, color = hairColor)
        drawPath(crestPath, color = ink, style = outline)
    } else {
        val hairPath = Path().apply {
            moveTo(sx(-0.27f), sy(0.44f))
            quadraticTo(sx(-0.30f), sy(0.16f), sx(0f), sy(0.12f))
            quadraticTo(sx(0.30f), sy(0.16f), sx(0.27f), sy(0.44f))
            lineTo(sx(0.18f), sy(0.32f))
            lineTo(sx(0.06f), sy(0.38f))
            lineTo(sx(-0.03f), sy(0.31f))
            lineTo(sx(-0.14f), sy(0.39f))
            close()
        }
        drawPath(hairPath, color = hairColor)
        drawPath(hairPath, color = ink, style = outline)
    }
}

private fun darkenColor(color: Color, factor: Float): Color = Color(
    red = (color.red * factor).coerceIn(0f, 1f),
    green = (color.green * factor).coerceIn(0f, 1f),
    blue = (color.blue * factor).coerceIn(0f, 1f),
    alpha = color.alpha,
)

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
