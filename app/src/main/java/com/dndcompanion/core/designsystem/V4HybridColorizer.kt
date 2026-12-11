package com.dndcompanion.core.designsystem

import android.graphics.Bitmap
import java.util.Locale
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Pure-Kotlin cel-shaded recoloring engine for V4 Hybrid modular sprites.
 * Pixel math is framework-free so JVM unit tests verify color ramps without Robolectric.
 */
internal object V4HybridColorizer {
    private val SKIN_TONES: Map<String, Int> = mapOf(
        "porcelain" to 0xF6DFCE,
        "warm" to 0xE5B790,
        "olive" to 0xCCA47C,
        "bronze" to 0xA8744F,
        "ebony" to 0x674736,
        "ashen" to 0x9EA8B4,
        "crimson" to 0xB84C48,
        "jade" to 0x7A9A70,
        "obsidian" to 0x5C546E
    )

    private val CLOAK_COLORS: Map<String, Int> = mapOf(
        "crimson" to 0x7A202A,
        "forest" to 0x224D3A,
        "royal" to 0x223D66,
        "shadow" to 0x232226,
        "gilded" to 0x9E7428,
        "arcane" to 0x4D2B63
    )

    private const val SKIN_HIGHLIGHT_TARGET = 0xFFF8F2
    private const val SNOUT_HIGHLIGHT_TARGET = 0xFFF8F0
    private const val HAIR_HIGHLIGHT_TARGET = 0xFCF9F4
    private const val IRIS_HIGHLIGHT_TARGET = 0xF5F8FF

    fun resolveSkinToneRgb(skinTone: String?): Int? {
        val norm = skinTone?.trim()?.lowercase(Locale.ROOT).orEmpty()
        if (norm.isEmpty() || norm == "default") return null
        return SKIN_TONES[norm] ?: parseHexRgb(skinTone)
    }

    fun resolveCloakColorRgb(cloakColor: String?): Int? {
        val norm = cloakColor?.trim()?.lowercase(Locale.ROOT).orEmpty()
        if (norm.isEmpty() || norm == "none") return null
        return CLOAK_COLORS[norm] ?: parseHexRgb(cloakColor)
    }

    fun parseHexRgb(hex: String?): Int? {
        val trimmed = hex?.trim()?.removePrefix("#").orEmpty()
        if (trimmed.length != 6) return null
        val parsed = trimmed.toIntOrNull(16) ?: return null
        return parsed and 0xFFFFFF
    }

    internal fun luma(rgb: Int): Float {
        val r = (rgb ushr 16) and 0xFF
        val g = (rgb ushr 8) and 0xFF
        val b = rgb and 0xFF
        return 0.299f * r + 0.587f * g + 0.114f * b
    }

    internal fun recolorSkinPixelArgb(
        argb: Int,
        baseMidY: Float,
        targetRgb: Int,
        isHead: Boolean,
        baseKey: String
    ): Int {
        val alpha = (argb ushr 24) and 0xFF
        if (alpha < 10) return argb
        val r = (argb ushr 16) and 0xFF
        val g = (argb ushr 8) and 0xFF
        val b = argb and 0xFF
        val y = 0.299f * r + 0.587f * g + 0.114f * b

        var inkW = smoothstep(if (isHead) 28f else 36f, 58f, y)
        if (inkW <= 0.01f) return argb

        if (!isHead) {
            val chroma = max(r, max(g, b)) - min(r, min(g, b))
            if (chroma < 20 && y < 114f) return argb
            if (baseKey.contains("goliath") && y < 126f) {
                inkW *= smoothstep(106f, 126f, y)
                if (inkW <= 0.01f) return argb
            }
        }

        val tr = (targetRgb ushr 16) and 0xFF
        val tg = (targetRgb ushr 8) and 0xFF
        val tb = targetRgb and 0xFF
        val sh = packRgb(
            (tr * 0.68f).roundToInt(),
            (tg * 0.62f).roundToInt(),
            (tb * 0.60f).roundToInt()
        )
        val hi = lerpRgb(targetRgb, SKIN_HIGHLIGHT_TARGET, 0.34f)
        val snoutHi = lerpRgb(targetRgb, SNOUT_HIGHLIGHT_TARGET, 0.48f)

        val ratio = y / max(60f, baseMidY)
        val newRgb = when {
            ratio <= 1.0f -> lerpRgb(sh, targetRgb, clamp((ratio - 0.52f) / 0.48f, 0f, 1f))
            ratio <= 1.18f -> lerpRgb(targetRgb, hi, clamp((ratio - 1.0f) / 0.18f, 0f, 1f))
            else -> lerpRgb(hi, snoutHi, clamp((ratio - 1.18f) / 0.42f, 0f, 1f))
        }
        val blended = lerpRgb(argb and 0xFFFFFF, newRgb, inkW)
        return (alpha shl 24) or blended
    }

    internal fun recolorHairPixelArgb(
        argb: Int,
        targetRgb: Int,
        hairLo: Float,
        hairMid: Float,
        hairHi: Float
    ): Int {
        val alpha = (argb ushr 24) and 0xFF
        if (alpha < 10) return argb
        val r = (argb ushr 16) and 0xFF
        val g = (argb ushr 8) and 0xFF
        val b = argb and 0xFF
        val y = 0.299f * r + 0.587f * g + 0.114f * b

        val inkW = smoothstep(22f, 36f, y)
        if (inkW <= 0.01f) return argb

        val tr = (targetRgb ushr 16) and 0xFF
        val tg = (targetRgb ushr 8) and 0xFF
        val tb = targetRgb and 0xFF
        val ty = 0.299f * tr + 0.587f * tg + 0.114f * tb

        val shMul = if (ty > 90f) 0.52f else 0.62f
        val sh = packRgb(
            max(16, (tr * shMul).roundToInt()),
            max(15, (tg * shMul).roundToInt()),
            max(18, (tb * (shMul + 0.03f)).roundToInt())
        )
        val mid = packRgb(max(28, tr), max(26, tg), max(32, tb))
        val hiMix = when {
            ty < 70f -> 0.28f
            ty > 180f -> 0.42f
            else -> 0.34f
        }
        val hi = lerpRgb(mid, HAIR_HIGHLIGHT_TARGET, hiMix)
        val clampedHiY = max(hairMid + 16f, hairHi)

        val cand = if (y <= hairMid) {
            lerpRgb(sh, mid, clamp((y - hairLo) / max(10f, hairMid - hairLo), 0f, 1f))
        } else {
            lerpRgb(mid, hi, clamp((y - hairMid) / max(12f, clampedHiY - hairMid), 0f, 1f))
        }
        val blended = lerpRgb(argb and 0xFFFFFF, cand, inkW)
        return (alpha shl 24) or blended
    }

    internal fun recolorIrisPixelArgb(
        argb: Int,
        targetRgb: Int,
        irisLo: Float,
        irisMid: Float,
        irisHi: Float
    ): Int {
        val alpha = (argb ushr 24) and 0xFF
        if (alpha < 10) return argb
        val r = (argb ushr 16) and 0xFF
        val g = (argb ushr 8) and 0xFF
        val b = argb and 0xFF
        val y = 0.299f * r + 0.587f * g + 0.114f * b

        val wIris = smoothstep(26f, 42f, y) * (1f - smoothstep(168f, 200f, y))
        if (wIris <= 0.02f) return argb

        val tr = (targetRgb ushr 16) and 0xFF
        val tg = (targetRgb ushr 8) and 0xFF
        val tb = targetRgb and 0xFF
        val ty = 0.299f * tr + 0.587f * tg + 0.114f * tb

        val sh = packRgb(
            max(12, (tr * 0.48f).roundToInt()),
            max(12, (tg * 0.48f).roundToInt()),
            max(14, (tb * 0.50f).roundToInt())
        )
        val hi = lerpRgb(targetRgb, IRIS_HIGHLIGHT_TARGET, if (ty > 50f) 0.38f else 0.25f)
        val clampedHiY = max(irisMid + 18f, irisHi)

        val cand = if (y <= irisMid) {
            lerpRgb(sh, targetRgb, clamp((y - irisLo) / max(12f, irisMid - irisLo), 0f, 1f))
        } else {
            lerpRgb(targetRgb, hi, clamp((y - irisMid) / max(14f, clampedHiY - irisMid), 0f, 1f))
        }
        val blended = lerpRgb(argb and 0xFFFFFF, cand, wIris)
        return (alpha shl 24) or blended
    }

    /** Returns a new ARGB_8888 bitmap with skin recolored; never mutates cached [src]. */
    fun recolorSkinBitmap(
        src: Bitmap,
        baseKey: String,
        maskMeta: BaseColorMaskMeta,
        skinRgb: Int
    ): Bitmap {
        val w = src.width
        val h = src.height
        val baseMidY = maskMeta.arm_skin_y.getOrNull(1) ?: return src
        val pixels = IntArray(w * h)
        src.getPixels(pixels, 0, w, 0, 0, w, h)
        for (i in pixels.indices) {
            pixels[i] = recolorSkinPixelArgb(pixels[i], baseMidY, skinRgb, isHead = false, baseKey = baseKey)
        }
        return Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).apply {
            density = Bitmap.DENSITY_NONE
            setPixels(pixels, 0, w, 0, 0, w, h)
        }
    }

    /** Returns a new ARGB_8888 bitmap for head_hair using its RGB region mask; never mutates [src]. */
    fun recolorHeadBitmap(
        src: Bitmap,
        mask: Bitmap,
        baseKey: String,
        maskMeta: BaseColorMaskMeta,
        skinRgb: Int?,
        hairRgb: Int?,
        eyeRgb: Int?
    ): Bitmap {
        if (skinRgb == null && hairRgb == null && eyeRgb == null) return src
        if (mask.width != src.width || mask.height != src.height) return src
        val armMid = maskMeta.arm_skin_y.getOrNull(1) ?: return src
        val headMid = if (baseKey.contains("dragonborn")) armMid * 0.88f else armMid
        val hairBand = maskMeta.hair_y
        val hairLo = hairBand?.getOrNull(0) ?: 32f
        val hairMid = hairBand?.getOrNull(1) ?: 60f
        val hairHi = hairBand?.getOrNull(2) ?: 95f
        val irisLo = maskMeta.iris_y.getOrNull(0) ?: 45f
        val irisMid = maskMeta.iris_y.getOrNull(1) ?: 88f
        val irisHi = maskMeta.iris_y.getOrNull(2) ?: 145f

        val w = src.width
        val h = src.height
        val pixels = IntArray(w * h)
        val maskPixels = IntArray(w * h)
        src.getPixels(pixels, 0, w, 0, 0, w, h)
        mask.getPixels(maskPixels, 0, w, 0, 0, w, h)

        for (i in pixels.indices) {
            val argb = pixels[i]
            if (((argb ushr 24) and 0xFF) < 10) continue
            val m = maskPixels[i]
            val mr = (m ushr 16) and 0xFF
            val mg = (m ushr 8) and 0xFF
            val mb = m and 0xFF
            pixels[i] = when {
                mr > 128 && skinRgb != null ->
                    recolorSkinPixelArgb(argb, headMid, skinRgb, isHead = true, baseKey = baseKey)
                mg > 128 && hairRgb != null ->
                    recolorHairPixelArgb(argb, hairRgb, hairLo, hairMid, hairHi)
                mb > 128 && eyeRgb != null ->
                    recolorIrisPixelArgb(argb, eyeRgb, irisLo, irisMid, irisHi)
                else -> argb
            }
        }
        return Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).apply {
            density = Bitmap.DENSITY_NONE
            setPixels(pixels, 0, w, 0, 0, w, h)
        }
    }

    /** Returns a new ARGB_8888 bitmap with hair pixels recolored via [hairBand] (and optional [mask] G-channel). Never mutates [src]. */
    fun recolorHairBitmap(
        src: Bitmap,
        hairRgb: Int,
        hairBand: List<Float>,
        mask: Bitmap? = null
    ): Bitmap {
        if (mask != null && (mask.width != src.width || mask.height != src.height)) return src
        val hairLo = hairBand.getOrNull(0) ?: 32f
        val hairMid = hairBand.getOrNull(1) ?: 60f
        val hairHi = hairBand.getOrNull(2) ?: 95f
        val w = src.width
        val h = src.height
        val pixels = IntArray(w * h)
        src.getPixels(pixels, 0, w, 0, 0, w, h)
        if (mask != null) {
            val maskPixels = IntArray(w * h)
            mask.getPixels(maskPixels, 0, w, 0, 0, w, h)
            for (i in pixels.indices) {
                if (((maskPixels[i] ushr 8) and 0xFF) > 128) {
                    pixels[i] = recolorHairPixelArgb(pixels[i], hairRgb, hairLo, hairMid, hairHi)
                }
            }
        } else {
            for (i in pixels.indices) {
                pixels[i] = recolorHairPixelArgb(pixels[i], hairRgb, hairLo, hairMid, hairHi)
            }
        }
        return Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).apply {
            density = Bitmap.DENSITY_NONE
            setPixels(pixels, 0, w, 0, 0, w, h)
        }
    }

    private fun clamp(v: Float, lo: Float, hi: Float): Float =
        if (v < lo) lo else if (v > hi) hi else v

    private fun smoothstep(edge0: Float, edge1: Float, x: Float): Float {
        val t = clamp((x - edge0) / max(1e-5f, edge1 - edge0), 0f, 1f)
        return t * t * (3f - 2f * t)
    }

    private fun packRgb(r: Int, g: Int, b: Int): Int =
        ((r.coerceIn(0, 255)) shl 16) or ((g.coerceIn(0, 255)) shl 8) or (b.coerceIn(0, 255))

    private fun lerpRgb(a: Int, b: Int, tRaw: Float): Int {
        val t = clamp(tRaw, 0f, 1f)
        val ar = (a ushr 16) and 0xFF
        val ag = (a ushr 8) and 0xFF
        val ab = a and 0xFF
        val br = (b ushr 16) and 0xFF
        val bg = (b ushr 8) and 0xFF
        val bb = b and 0xFF
        return packRgb(
            (ar + (br - ar) * t).roundToInt(),
            (ag + (bg - ag) * t).roundToInt(),
            (ab + (bb - ab) * t).roundToInt()
        )
    }
}
