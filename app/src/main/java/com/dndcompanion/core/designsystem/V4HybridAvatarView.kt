package com.dndcompanion.core.designsystem

import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlinx.coroutines.isActive
import java.io.IOException
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/** Canonical keys are independent of the app's enum/display-name implementation. */
object V4HybridAvatarSupport {
    private val speciesKeys = setOf("human", "elf", "dwarf", "tiefling", "orc", "dragonborn", "gnome", "goliath", "halfling")
    private val genderKeys = setOf("male", "female")
    private val outfitKeys = setOf("fighter", "bard", "cleric", "paladin", "ranger", "rogue", "sorcerer", "barbarian", "druid", "monk", "warlock", "wizard")
    private val hairStyleKeys = setOf("spiky", "swept", "warrior", "mohawk", "braid", "hood", "long", "ponytail", "bob", "waves", "twintails", "bald")
    private val accessoryKeys = setOf("circlet", "scarf", "pauldrons", "scar", "eyepatch", "glasses", "halo")

    fun resolveBaseKey(species: String, gender: String): String? {
        val s = normalize(species)
        val g = normalize(gender)
        return if (s in speciesKeys && g in genderKeys) "${s}_$g" else null
    }

    fun resolveOutfitKey(outfitOrClass: String): String? =
        normalize(outfitOrClass).takeIf { it in outfitKeys }

    fun resolveHairStyleKey(hairStyle: String?): String? =
        hairStyle?.let(::normalize)?.takeIf { it in hairStyleKeys }

    fun resolveAccessoryKey(accessory: String?): String? =
        accessory?.let(::normalize)?.takeIf { it in accessoryKeys }

    fun resolveEquipmentKey(weaponIdOrName: String): String? = when (normalize(weaponIdOrName)) {
        "greatsword", "great_sword" -> "greatsword"
        "longsword", "long_sword", "shortsword", "short_sword", "scimitar", "rapier", "sword" -> "sword"
        "greataxe", "great_axe", "battleaxe", "battle_axe", "handaxe", "hand_axe", "axe" -> "axe"
        "quarterstaff", "quarter_staff" -> "quarterstaff"
        "arcane_focus", "wand", "staff" -> "staff"
        "dagger", "twin_daggers" -> "dagger"
        "bow", "longbow", "long_bow", "shortbow", "short_bow" -> "bow"
        "mace", "warhammer" -> "mace"
        "bard_instrument", "lute", "flute", "drum", "lyre", "harp", "instrument" -> "bard_instrument"
        "fire_magic", "fire", "flame_orb" -> "fire_magic"
        else -> null
    }

    /** Unknown/none is an unarmed V4 preview, never a fallback request. */
    fun resolveHeldWeaponKey(weaponId: String?): String? = weaponId?.let(::resolveEquipmentKey)

    private fun normalize(value: String): String = value.trim().lowercase(Locale.ROOT)
        .replace(Regex("[\\s-]+"), "_")
}

internal class V4HybridComposedArm(
    val bitmap: Bitmap,
    val shoulderPivotX: Float,
    val shoulderPivotY: Float,
    val swayDeg: Float,
    val phaseOffset: Float,
    val vfxBitmap: Bitmap? = null,
    val vfxPivotX: Float = 0f,
    val vfxPivotY: Float = 0f,
    val vfxBobPx: Float = 0f,
    val vfxPulseScale: Float = 0f
)

internal class V4HybridComposedAvatar(
    val backAndBody: Bitmap,
    val posedArms: List<V4HybridComposedArm>,
    val frontOverlay: Bitmap?
)

/**
 * Pure bitmap assembly. Called only by V4HybridAssetRepository on Dispatchers.IO.
 * The load callback returns cropped PNGs; coordinates are always full-canvas pixels.
 */
internal object V4HybridCompositor {
    private val armSides = listOf("screen_left", "screen_right")

    fun compose(
        baseKey: String,
        base: BaseEntry,
        outfitKey: String?,
        outfit: OutfitEntry?,
        baseFitting: BaseFitting?,
        outfitFitting: OutfitFitting?,
        poses: V4HybridPosesConfig,
        held: HeldWeaponMeta?,
        loadHeld: (HeldWeaponMeta) -> Bitmap,
        recolorSkin: ((Bitmap) -> Bitmap)? = null,
        recolorHead: ((Bitmap) -> Bitmap)? = null,
        modularHead: V4HybridModularHead? = null,
        cosmetics: V4HybridCosmetics? = null,
        load: (PartMeta) -> Bitmap
    ): V4HybridComposedAvatar {
        val backAndBody = newCanvasBitmap()
        val posedArms = mutableListOf<V4HybridComposedArm>()
        var frontOverlay: Bitmap? = null
        val bodyCanvas = AndroidCanvas(backAndBody)
        val paint = Paint(Paint.FILTER_BITMAP_FLAG)

        fun drawPart(
            targetCanvas: AndroidCanvas,
            part: PartMeta,
            matrix: Matrix,
            transform: ((Bitmap) -> Bitmap)? = null
        ) {
            val orig = load(part)
            val bmp = transform?.invoke(orig) ?: orig
            try {
                targetCanvas.drawBitmap(bmp, matrix, paint)
            } finally {
                if (bmp !== orig) bmp.recycle()
            }
        }

        try {
            val pose = held?.pose?.takeIf { it.isNotBlank() } ?: "idle"
            val activeSlots = if (pose == "idle") {
                emptyMap()
            } else {
                poses.bases[baseKey]?.get(pose)
                    ?: throw IOException("Missing base pose slots: $baseKey/$pose")
            }

            fun drawBackWeapon(targetCanvas: AndroidCanvas) {
                val meta = held ?: return
                if (meta.attach_to != "back") return
                val anchor = meta.back_anchor_px
                    ?: throw IOException("Missing back_anchor_px for back attachment")
                targetCanvas.drawBitmap(
                    loadHeld(meta),
                    heldWeaponMatrix(meta, anchor, "back"),
                    paint
                )
            }

            fun drawInactiveLimbs(targetCanvas: AndroidCanvas, clipY: Float?) {
                if (clipY != null && !clipY.isFinite()) {
                    throw IOException("Invalid arm clip height")
                }
                for (side in armSides) {
                    if (side in activeSlots) continue
                    val arm = findPart(base.parts, "arm_$side")
                    if (clipY != null) {
                        val saved = targetCanvas.save()
                        try {
                            targetCanvas.clipRect(0f, 0f, V4_HYBRID_WIDTH.toFloat(), clipY)
                            drawPart(targetCanvas, arm, offsetMatrix(arm), recolorSkin)
                        } finally {
                            targetCanvas.restoreToCount(saved)
                        }
                    } else {
                        drawPart(targetCanvas, arm, offsetMatrix(arm), recolorSkin)
                    }
                    val hand = findPart(base.parts, "hand_$side")
                    drawPart(targetCanvas, hand, offsetMatrix(hand), recolorSkin)
                }
            }

            fun drawHairBack(targetCanvas: AndroidCanvas) {
                val mh = modularHead ?: return
                val back = mh.back ?: return
                drawPart(
                    targetCanvas,
                    back,
                    hairMatrix(back, mh.translateX, mh.translateY, mh.scaleX, mh.scaleY),
                    mh.recolorHair
                )
            }

            // Layer 1: cloak_back, back outfit parts, back-slung weapon, hair_back, lower body, torso, inactive limbs, body outfit parts.
            cosmetics?.cloakBack?.let { cb ->
                drawPart(bodyCanvas, cb.part, cosmeticMatrix(cb), cb.recolor)
            }
            if (outfit == null) {
                drawBackWeapon(bodyCanvas)
                drawHairBack(bodyCanvas)
                val lowerBody = findPart(base.parts, "lower_body")
                drawPart(bodyCanvas, lowerBody, offsetMatrix(lowerBody), recolorSkin)
                val torso = findPart(base.parts, "torso_neck")
                drawPart(bodyCanvas, torso, offsetMatrix(torso), recolorSkin)
                drawInactiveLimbs(bodyCanvas, clipY = null)
            } else {
                val fit = baseFitting ?: throw IOException("Missing base fitting")
                val outfitFit = outfitFitting ?: throw IOException("Missing outfit fitting")

                for (name in outfit.back_order) {
                    val part = findPart(outfit.parts, name)
                    bodyCanvas.drawBitmap(load(part), outfitMatrix(part, outfitFit), paint)
                }

                drawBackWeapon(bodyCanvas)
                drawHairBack(bodyCanvas)

                when (fit.dressed_lower_body) {
                    "hide" -> Unit
                    "tail_clip" -> fit.tail_clip_polygon?.let { polygon ->
                        val saved = bodyCanvas.save()
                        try {
                            bodyCanvas.clipPath(buildPolygonPath(polygon, "tail clip point"))
                            val lowerBody = findPart(base.parts, "lower_body")
                            drawPart(bodyCanvas, lowerBody, offsetMatrix(lowerBody), recolorSkin)
                        } finally {
                            bodyCanvas.restoreToCount(saved)
                        }
                    }
                    else -> throw IOException("Unknown dressed_lower_body: ${fit.dressed_lower_body}")
                }

                val torso = findPart(base.parts, "torso_neck")
                drawPart(bodyCanvas, torso, offsetMatrix(torso), recolorSkin)

                drawInactiveLimbs(bodyCanvas, clipY = outfitFit.arm_skin_clip_y)

                for (name in outfit.front_order) {
                    if (name == "collar_shoulders") continue
                    if (name.startsWith("armwear_")) {
                        val side = name.removePrefix("armwear_")
                        if (side in activeSlots) continue
                    }
                    val part = findPart(outfit.parts, name)
                    val transform = if (part.group == "detached_cuff") {
                        val side = when (name) {
                            "armwear_screen_left" -> "screen_left"
                            "armwear_screen_right" -> "screen_right"
                            else -> throw IOException("Unexpected detached cuff: $name")
                        }
                        val override = outfitFit.cuffs[side]
                        if (override == null) offsetMatrix(part) else cuffMatrix(part, override)
                    } else {
                        outfitMatrix(part, outfitFit)
                    }
                    bodyCanvas.drawBitmap(load(part), transform, paint)
                }
            }

            // Layer 2: active posed arms (arm, hand_back, sleeve/cuff, held weapon, fingers_front — no DST_OUT).
            for (side in armSides) {
                val slot = activeSlots[side] ?: continue
                val (sx, sy) = floatPair(slot.shoulder_pivot_px, "shoulder pivot $side")
                val (ax, ay) = floatPair(slot.hand_anchor_px, "hand anchor $side")
                val armBitmap = newCanvasBitmap()
                var vfxBitmap: Bitmap? = null
                try {
                    val armCanvas = AndroidCanvas(armBitmap)
                    val outfitEntry = if (outfitKey != null) {
                        poses.outfits[outfitKey]?.get(pose)?.get(side)
                            ?: throw IOException("Missing outfit pose entry: $outfitKey/$pose/$side")
                    } else {
                        null
                    }

                    drawPart(armCanvas, slot.arm, offsetMatrix(slot.arm), recolorSkin)

                    // Clip bare upper-arm skin behind the chest vest silhouette so open/puffed
                    // shoulders (e.g., bard/sorcerer) never paint skin slashes over the torso.
                    if (outfit != null && outfitFitting != null && outfitEntry?.sleeve != null) {
                        outfit.parts["chest"]?.let { chest ->
                            val cutPaint = Paint(Paint.FILTER_BITMAP_FLAG).apply {
                                xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_OUT)
                            }
                            armCanvas.drawBitmap(load(chest), outfitMatrix(chest, outfitFitting), cutPaint)
                        }
                    }

                    // Draw hand_back BEFORE armwear so the straight wrist stump tucks cleanly under cuffs/sleeves.
                    drawPart(armCanvas, slot.hand_back, offsetMatrix(slot.hand_back), recolorSkin)

                    if (outfit != null && outfitEntry != null) {
                        val sleeve = outfitEntry.sleeve
                        if (sleeve != null) {
                            armCanvas.drawBitmap(load(sleeve), offsetMatrix(sleeve), paint)
                        } else {
                            val cuff = outfitEntry.cuffs_by_base[baseKey]
                                ?: throw IOException("Missing cuff pose override: $outfitKey/$pose/$side/$baseKey")
                            val cuffPart = findPart(outfit.parts, "armwear_$side")
                            val matrix = poseCuffMatrix(cuffPart, cuff)
                            val saved = armCanvas.save()
                            try {
                                armCanvas.concat(matrix)
                                outfitEntry.source_clip_polygon_px?.let { polygon ->
                                    if (polygon.size >= 3) {
                                        armCanvas.clipPath(buildPolygonPath(polygon, "cuff clip point"))
                                    }
                                }
                                armCanvas.drawBitmap(load(cuffPart), 0f, 0f, paint)
                            } finally {
                                armCanvas.restoreToCount(saved)
                            }
                        }
                    }

                    var vfxPivotX = 0f
                    var vfxPivotY = 0f
                    var vfxBobPx = 0f
                    var vfxPulseScale = 0f
                    if (held != null && held.attach_to != "back") {
                        val weaponBitmap = loadHeld(held)
                        val weaponMatrix = heldWeaponMatrix(held, slot.hand_anchor_px, side)
                        if (held.anim.vfx_bob_px != 0f || held.anim.vfx_pulse_scale != 0f) {
                            val dedicatedVfx = newCanvasBitmap()
                            vfxBitmap = dedicatedVfx
                            AndroidCanvas(dedicatedVfx).drawBitmap(weaponBitmap, weaponMatrix, paint)
                            val (gx, gy) = floatPair(held.grip_px, "held grip")
                            val (dx, dy) = floatPair(held.offset_px, "held offset")
                            val mirror = held.mirror_second && side == "screen_right"
                            val signedDx = if (mirror) -dx else dx
                            vfxPivotX = ax + signedDx + (held.size_px[0] / 2f - gx) * held.scale
                            vfxPivotY = ay + dy + (held.size_px[1] / 2f - gy) * held.scale
                            vfxBobPx = held.anim.vfx_bob_px
                            vfxPulseScale = held.anim.vfx_pulse_scale
                        } else {
                            armCanvas.drawBitmap(weaponBitmap, weaponMatrix, paint)
                        }
                    }

                    slot.fingers_front?.let { fingers ->
                        drawPart(armCanvas, fingers, offsetMatrix(fingers), recolorSkin)
                    }

                    val swayDeg = when {
                        held == null -> 0f
                        activeSlots.size > 1 && side == "screen_right" -> -held.anim.sway_deg
                        else -> held.anim.sway_deg
                    }
                    posedArms += V4HybridComposedArm(
                        bitmap = armBitmap,
                        shoulderPivotX = sx,
                        shoulderPivotY = sy,
                        swayDeg = swayDeg,
                        phaseOffset = held?.anim?.phase_offset ?: 0.15f,
                        vfxBitmap = vfxBitmap,
                        vfxPivotX = vfxPivotX,
                        vfxPivotY = vfxPivotY,
                        vfxBobPx = vfxBobPx,
                        vfxPulseScale = vfxPulseScale
                    )
                } catch (error: Exception) {
                    vfxBitmap?.recycle()
                    armBitmap.recycle()
                    throw error
                }
            }

            // Layer 3: collar_shoulders -> cloak_front / collar_overlay -> head -> face_under_hair -> hair -> horns/beard -> head_above_hair.
            val overlay = newCanvasBitmap()
            frontOverlay = overlay
            val frontCanvas = AndroidCanvas(overlay)
            if (outfit != null) {
                val outfitFit = outfitFitting ?: throw IOException("Missing outfit fitting")
                val collar = findPart(outfit.parts, "collar_shoulders")
                frontCanvas.drawBitmap(load(collar), outfitMatrix(collar, outfitFit), paint)
            }
            cosmetics?.cloakFront?.let { cf ->
                drawPart(frontCanvas, cf.part, cosmeticMatrix(cf), cf.recolor)
            }
            cosmetics?.collarOverlay?.let { co ->
                drawPart(frontCanvas, co.part, cosmeticMatrix(co), co.recolor)
            }
            if (modularHead != null) {
                drawPart(frontCanvas, modularHead.headBald, offsetMatrix(modularHead.headBald), modularHead.recolorHeadBald)
                cosmetics?.faceUnderHair?.let { fuh ->
                    drawPart(frontCanvas, fuh.part, cosmeticMatrix(fuh), fuh.recolor)
                }
                modularHead.underFront?.let { uf ->
                    drawPart(
                        frontCanvas,
                        uf,
                        hairMatrix(uf, modularHead.translateX, modularHead.translateY, modularHead.scaleX, modularHead.scaleY),
                        modularHead.recolorUnderFront
                    )
                }
                modularHead.front?.let { f ->
                    drawPart(
                        frontCanvas,
                        f,
                        hairMatrix(f, modularHead.translateX, modularHead.translateY, modularHead.scaleX, modularHead.scaleY),
                        modularHead.recolorHair
                    )
                }
                modularHead.hornsFront?.let { horns ->
                    drawPart(frontCanvas, horns, offsetMatrix(horns))
                }
                modularHead.beardFront?.let { beard ->
                    drawPart(frontCanvas, beard, offsetMatrix(beard), modularHead.recolorBeard)
                }
            } else {
                val head = findPart(base.parts, "head_hair")
                drawPart(frontCanvas, head, offsetMatrix(head), recolorHead)
                cosmetics?.faceUnderHair?.let { fuh ->
                    drawPart(frontCanvas, fuh.part, cosmeticMatrix(fuh), fuh.recolor)
                }
            }
            cosmetics?.headAboveHair?.let { hah ->
                drawPart(frontCanvas, hah.part, cosmeticMatrix(hah), hah.recolor)
            }

            return V4HybridComposedAvatar(
                backAndBody = backAndBody,
                posedArms = posedArms,
                frontOverlay = overlay
            )
        } catch (error: Exception) {
            frontOverlay?.recycle()
            for (arm in posedArms) {
                arm.vfxBitmap?.recycle()
                arm.bitmap.recycle()
            }
            backAndBody.recycle()
            throw error
        }
    }

    private fun newCanvasBitmap(): Bitmap =
        Bitmap.createBitmap(V4_HYBRID_WIDTH, V4_HYBRID_HEIGHT, Bitmap.Config.ARGB_8888).apply {
            density = Bitmap.DENSITY_NONE
        }

    private fun findPart(parts: Map<String, PartMeta>, name: String): PartMeta =
        parts[name] ?: throw IOException("Missing required part: $name")

    private fun buildPolygonPath(polygon: List<List<Float>>, label: String): Path {
        if (polygon.size < 3) throw IOException("Invalid $label polygon")
        return Path().apply {
            polygon.forEachIndexed { index, point ->
                val (x, y) = floatPair(point, label)
                if (index == 0) moveTo(x, y) else lineTo(x, y)
            }
            close()
        }
    }

    private fun heldWeaponMatrix(meta: HeldWeaponMeta, anchor: List<Float>, side: String): Matrix {
        val (gx, gy) = floatPair(meta.grip_px, "held grip")
        val (dx, dy) = floatPair(meta.offset_px, "held offset")
        val (ax, ay) = floatPair(anchor, "held anchor $side")
        if (!meta.scale.isFinite() || meta.scale <= 0f || !meta.rotation_deg.isFinite()) {
            throw IOException("Invalid held transform")
        }
        val mirror = meta.mirror_second && side == "screen_right"
        return Matrix().apply {
            postTranslate(-gx, -gy)
            postScale(if (mirror) -meta.scale else meta.scale, meta.scale)
            postRotate(if (mirror) -meta.rotation_deg else meta.rotation_deg)
            postTranslate(ax + (if (mirror) -dx else dx), ay + dy)
        }
    }

    private fun offsetMatrix(part: PartMeta): Matrix {
        if (part.offset_px.size != 2) throw IOException("Invalid offset: ${part.path}")
        return Matrix().apply {
            postTranslate(part.offset_px[0].toFloat(), part.offset_px[1].toFloat())
        }
    }

    private fun cosmeticMatrix(layer: V4HybridCosmeticLayer): Matrix {
        val (px, py) = floatPair(layer.part.pivot_px, "cosmetic pivot ${layer.part.path}")
        return offsetMatrix(layer.part).apply {
            if (layer.sx != 1f || layer.sy != 1f) {
                postScale(layer.sx, layer.sy, px, py)
            }
            if (layer.tx != 0f || layer.ty != 0f) {
                postTranslate(layer.tx, layer.ty)
            }
        }
    }

    private fun hairMatrix(part: PartMeta, tx: Float, ty: Float, sx: Float, sy: Float): Matrix {
        val (px, py) = floatPair(part.pivot_px, "hair pivot")
        if (!sx.isFinite() || sx <= 0f || !sy.isFinite() || sy <= 0f || !tx.isFinite() || !ty.isFinite()) {
            throw IOException("Invalid hair transform")
        }
        return offsetMatrix(part).apply {
            if (sx != 1f || sy != 1f) postScale(sx, sy, px, py)
            if (tx != 0f || ty != 0f) postTranslate(tx, ty)
        }
    }

    private fun outfitMatrix(part: PartMeta, fitting: OutfitFitting): Matrix {
        val (sx, sy) = floatPair(fitting.outfit_scale, "outfit scale")
        val (tx, ty) = floatPair(fitting.outfit_translate_px, "outfit translation")
        if (sx <= 0f || sy <= 0f) throw IOException("Non-positive outfit scale")
        return offsetMatrix(part).apply {
            if (sx != 1f || sy != 1f) postScale(sx, sy)
            if (tx != 0f || ty != 0f) postTranslate(tx, ty)
        }
    }

    private fun cuffMatrix(part: PartMeta, cuff: CuffOverride): Matrix {
        val (px, py) = floatPair(cuff.pivot_px, "cuff pivot")
        val (tx, ty) = floatPair(cuff.translate_px, "cuff translation")
        if (!cuff.scale_x.isFinite() || cuff.scale_x <= 0f) throw IOException("Invalid cuff scale")
        return offsetMatrix(part).apply {
            postScale(cuff.scale_x, 1f, px, py)
            postTranslate(tx, ty)
        }
    }

    private fun poseCuffMatrix(part: PartMeta, cuff: PoseCuffOverride): Matrix {
        val (px, py) = floatPair(cuff.pivot_px, "pose cuff pivot")
        val (tx, ty) = floatPair(cuff.translate_px, "pose cuff translation")
        if (!cuff.scale_x.isFinite() || cuff.scale_x <= 0f ||
            !cuff.scale_y.isFinite() || cuff.scale_y <= 0f ||
            !cuff.rotation_deg.isFinite()
        ) {
            throw IOException("Invalid pose cuff transform")
        }
        return offsetMatrix(part).apply {
            postScale(cuff.scale_x, cuff.scale_y, px, py)
            if (cuff.rotation_deg != 0f) postRotate(cuff.rotation_deg, px, py)
            postTranslate(tx, ty)
        }
    }

    private fun floatPair(values: List<Float>, label: String): Pair<Float, Float> {
        if (values.size != 2 || values.any { !it.isFinite() }) throw IOException("Invalid $label")
        return values[0] to values[1]
    }
}

private sealed class V4HybridLoadState<out T> {
    object Loading : V4HybridLoadState<Nothing>()
    data class Ready<T>(val image: T) : V4HybridLoadState<T>()
    object Failed : V4HybridLoadState<Nothing>()
}

/** Unknown weapon IDs retain the V4 avatar. Loading never invokes fallback.
 * Set active=false for non-visible tabs/list entries. */
@Composable
fun V4HybridAvatarView(
    species: String,
    gender: String,
    outfit: String? = null,
    modifier: Modifier = Modifier,
    animate: Boolean = true,
    active: Boolean = true,
    weaponId: String? = null,
    hairStyle: String? = null,
    skinTone: String? = null,
    hairColor: String? = null,
    eyeColor: String? = null,
    cloakColor: String? = null,
    cosmeticAccessory: String? = null,
    zoomMode: String = "full",
    fallback: @Composable () -> Unit
) {
    val baseKey = V4HybridAvatarSupport.resolveBaseKey(species, gender)
    val outfitKey = outfit?.let(V4HybridAvatarSupport::resolveOutfitKey)
    val weaponKey = V4HybridAvatarSupport.resolveHeldWeaponKey(weaponId)
    if (baseKey == null || (outfit != null && outfitKey == null)) {
        Box(modifier, contentAlignment = Alignment.Center) { fallback() }
        return
    }

    val localContext = LocalContext.current
    val context = localContext.applicationContext ?: localContext
    // Reset loading state on structural changes (species/outfit/weapon); update hairstyles & colors cleanly without blink.
    key(context, baseKey, outfitKey, weaponKey) {
        val state = remember { mutableStateOf<V4HybridLoadState<V4HybridAvatarImage>>(V4HybridLoadState.Loading) }
        LaunchedEffect(hairStyle, skinTone, hairColor, eyeColor, cloakColor, cosmeticAccessory) {
            val avatar = V4HybridAssetRepository.loadAvatar(
                context = context,
                baseKey = baseKey,
                outfitKey = outfitKey,
                weaponKey = weaponKey,
                skinTone = skinTone,
                hairColor = hairColor,
                eyeColor = eyeColor,
                hairStyle = hairStyle,
                cloakColor = cloakColor,
                cosmeticAccessory = cosmeticAccessory
            )
            state.value = if (avatar == null) V4HybridLoadState.Failed else V4HybridLoadState.Ready(avatar)
        }
        when (val current = state.value) {
            V4HybridLoadState.Loading -> Box(modifier)
            V4HybridLoadState.Failed -> Box(modifier, contentAlignment = Alignment.Center) { fallback() }
            is V4HybridLoadState.Ready -> V4HybridAvatarCanvas(
                avatar = current.image,
                modifier = modifier,
                animate = animate,
                active = active,
                zoomMode = zoomMode
            )
        }
    }
}

@Composable
private fun V4HybridAvatarCanvas(
    avatar: V4HybridAvatarImage,
    modifier: Modifier,
    animate: Boolean,
    active: Boolean,
    zoomMode: String = "full"
) {
    val zoomProgress by animateFloatAsState(
        targetValue = if (zoomMode.equals("face", ignoreCase = true)) 1f else 0f,
        animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
        label = "v4FaceZoom"
    )
    val phase = remember(avatar) { mutableStateOf(0.0) }
    LaunchedEffect(avatar, animate, active) {
        phase.value = 0.0
        if (!animate || !active) return@LaunchedEffect
        val duration = avatar.durationMs.toLong() * 1_000_000L
        val frameInterval = 1_000_000_000L / avatar.suggestedFps.coerceIn(1, 60)
        var firstFrame = Long.MIN_VALUE
        var lastTick = Long.MIN_VALUE
        while (isActive) {
            val now = withFrameNanos { it }
            if (firstFrame == Long.MIN_VALUE) firstFrame = now
            val elapsed = now - firstFrame
            // Quantize to suggested 30 FPS (rather than accumulate frame drift).
            val tick = elapsed / frameInterval
            if (tick != lastTick) {
                lastTick = tick
                phase.value = (elapsed % duration).toDouble() / duration.toDouble()
            }
        }
    }

    Canvas(modifier.clipToBounds()) {
        // ContentScale.Fit-equivalent: preserve image ratio and center it.
        val fitScale = min(size.width / avatar.image.width, size.height / avatar.image.height)
        if (fitScale <= 0f || !fitScale.isFinite()) return@Canvas
        val width = (avatar.image.width * fitScale).roundToInt().coerceAtLeast(1)
        val height = (avatar.image.height * fitScale).roundToInt().coerceAtLeast(1)
        val left = ((size.width - width) / 2f).roundToInt()
        val top = ((size.height - height) / 2f).roundToInt()
        val dstOffset = IntOffset(left, top)
        val dstSize = IntSize(width, height)
        // Pivot relative to the ACTUAL drawn bitmap, not the surrounding Compose box.
        val pivot = Offset(left + width * avatar.rootPivotX, top + height * avatar.rootPivotY)
        // Read animation state during drawing, not composition. One shared root transform.
        val currentPhase = phase.value
        val scaleY = if (animate && active) {
            (1.0 + 0.018 * (1.0 - cos(2.0 * PI * currentPhase)) / 2.0).toFloat()
        } else {
            1f
        }
        val zoomScale = 1f + 1.25f * zoomProgress
        val headCenterY = top + height * 0.23f
        val shiftY = (size.height * 0.46f - headCenterY) * zoomProgress
        val zoomPivot = Offset(left + width * 0.5f, headCenterY)

        translate(top = shiftY) {
            scale(scaleX = zoomScale, scaleY = zoomScale, pivot = zoomPivot) {
                scale(scaleX = 1f, scaleY = scaleY, pivot = pivot) {
                    drawImage(avatar.image, dstOffset = dstOffset, dstSize = dstSize)
                    for (arm in avatar.posedArms) {
                        val armPhase = (currentPhase - arm.phaseOffset + 1.0) % 1.0
                        val sway = if (animate && active && arm.swayDeg != 0f) {
                            (sin(2.0 * PI * armPhase) * arm.swayDeg).toFloat()
                        } else {
                            0f
                        }
                        val shoulderPivot = Offset(
                            left + width * arm.shoulderPivotX,
                            top + height * arm.shoulderPivotY
                        )
                        rotate(degrees = sway, pivot = shoulderPivot) {
                            drawImage(arm.image, dstOffset = dstOffset, dstSize = dstSize)
                            arm.vfxImage?.let { vfx ->
                                val vfxWave = sin(4.0 * PI * currentPhase)
                                val bobY = if (animate && active && arm.vfxBobPx != 0f) {
                                    (vfxWave * arm.vfxBobPx * fitScale).toFloat()
                                } else {
                                    0f
                                }
                                val pulse = if (animate && active && arm.vfxPulseScale != 0f) {
                                    (1.0 + vfxWave * arm.vfxPulseScale).toFloat()
                                } else {
                                    1f
                                }
                                val vfxPivot = Offset(
                                    left + width * arm.vfxPivotX,
                                    top + height * arm.vfxPivotY
                                )
                                translate(top = bobY) {
                                    scale(scaleX = pulse, scaleY = pulse, pivot = vfxPivot) {
                                        drawImage(vfx, dstOffset = dstOffset, dstSize = dstSize)
                                    }
                                }
                            }
                        }
                    }
                    avatar.frontOverlay?.let { front ->
                        drawImage(front, dstOffset = dstOffset, dstSize = dstSize)
                    }
                }
            }
        }
    }
}

/** Inventory icon only. Unsupported IDs or missing assets show the caller's fallback. */
@Composable
fun V4HybridEquipmentIcon(
    weaponIdOrName: String,
    modifier: Modifier = Modifier,
    fallback: @Composable () -> Unit
) {
    val equipmentKey = V4HybridAvatarSupport.resolveEquipmentKey(weaponIdOrName)
    if (equipmentKey == null) {
        Box(modifier, contentAlignment = Alignment.Center) { fallback() }
        return
    }
    val localContext = LocalContext.current
    val context = localContext.applicationContext ?: localContext
    key(context, equipmentKey) {
        val state by produceState<V4HybridLoadState<ImageBitmap>>(V4HybridLoadState.Loading) {
            val icon = V4HybridAssetRepository.loadEquipmentIcon(context, equipmentKey)
            value = if (icon == null) V4HybridLoadState.Failed else V4HybridLoadState.Ready(icon)
        }
        when (val current = state) {
            V4HybridLoadState.Loading -> Box(modifier)
            V4HybridLoadState.Failed -> Box(modifier, contentAlignment = Alignment.Center) { fallback() }
            is V4HybridLoadState.Ready -> Image(bitmap = current.image, contentDescription = weaponIdOrName,
                modifier = modifier, contentScale = ContentScale.Fit)
        }
    }
}
