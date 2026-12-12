package com.dndcompanion.core.designsystem

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import java.io.IOException

@Serializable
data class V4HybridManifest(
    val version: String,
    val canvas_px: List<Int>,
    val root_pivot_px: List<Float>,
    val bases: Map<String, BaseEntry>,
    val outfits: Map<String, OutfitEntry>,
    val equipment: Map<String, EquipmentMeta>,
    val animation: AnimationMeta,
    val poses_config: String? = null
)

@Serializable
data class BaseEntry(
    val parts: Map<String, PartMeta>,
    val order: List<String>,
    val wrist_y: Int
)

@Serializable
data class OutfitEntry(
    val parts: Map<String, PartMeta>,
    val front_order: List<String>,
    val back_order: List<String>,
    val armwear_integrated: Boolean
)

@Serializable
data class PartMeta(
    val path: String,
    val offset_px: List<Int>,
    val size_px: List<Int>,
    val pivot_px: List<Float>,
    val group: String
)

@Serializable
data class EquipmentMeta(
    val path: String,
    val offset_px: List<Int>,
    val size_px: List<Int>,
    val pivot_px: List<Float>,
    val group: String,
    val usage: String,
    val held: HeldWeaponMeta? = null
)

@Serializable
data class HeldAnimMeta(
    val sway_deg: Float = 0f,
    val phase_offset: Float = 0.15f,
    val vfx_bob_px: Float = 0f,
    val vfx_pulse_scale: Float = 0f
)

/** Stage 3 held weapon metadata with pose assignment and smooth idle arm sway. */
@Serializable
data class HeldWeaponMeta(
    val path: String,
    val size_px: List<Int>,
    val grip_px: List<Float>,
    val pose: String = "idle",
    val attach_to: String,
    val layer_z: String,
    val scale: Float,
    val rotation_deg: Float,
    val offset_px: List<Float>,
    val back_anchor_px: List<Float>? = null,
    val mirror_second: Boolean = false,
    val anim: HeldAnimMeta = HeldAnimMeta()
)

@Serializable
data class AnimationMeta(
    val duration_ms: Int,
    val suggested_fps: Int
)

@Serializable
data class BaseFitting(
    val wrist_y: Int,
    val dressed_lower_body: String,
    val tail_clip_polygon: List<List<Float>>? = null,
    val outfits: Map<String, OutfitFitting>,
    val hand_anchors: Map<String, List<Float>> = emptyMap()
)

@Serializable
data class OutfitFitting(
    val cuffs: Map<String, CuffOverride>,
    val outfit_translate_px: List<Float>,
    val outfit_scale: List<Float>,
    val arm_skin_clip_y: Float? = null
)

@Serializable
data class CuffOverride(
    val translate_px: List<Float>,
    val scale_x: Float,
    val pivot_px: List<Float>
)

@Serializable
data class V4HybridPosesConfig(
    val version: String,
    val canvas_px: List<Int>,
    val pose_ids: List<String>,
    val bases: Map<String, Map<String, Map<String, BasePoseArmSlot>>>,
    val outfits: Map<String, Map<String, Map<String, OutfitPoseArmEntry>>>
)

@Serializable
data class BasePoseArmSlot(
    val shoulder_pivot_px: List<Float>,
    val hand_anchor_px: List<Float>,
    val arm: PartMeta,
    val hand_back: PartMeta,
    val fingers_front: PartMeta? = null
)

@Serializable
data class OutfitPoseArmEntry(
    val sleeve: PartMeta? = null,
    val cuffs_by_base: Map<String, PoseCuffOverride> = emptyMap(),
    val source_clip_polygon_px: List<List<Float>>? = null
)

@Serializable
data class PoseCuffOverride(
    val translate_px: List<Float>,
    val rotation_deg: Float = 0f,
    val scale_x: Float = 1f,
    val scale_y: Float = 1f,
    val pivot_px: List<Float>
)

@Serializable
data class V4HybridColorMasksConfig(
    val version: String,
    val bases: Map<String, BaseColorMaskMeta>
)

@Serializable
data class BaseColorMaskMeta(
    val path: String,
    val size_px: List<Int>,
    val arm_skin_y: List<Float>,
    val hair_y: List<Float>? = null,
    val iris_y: List<Float>
)

@Serializable
data class V4HybridHairConfig(
    val version: String,
    val canvas_px: List<Int>,
    val styles: Map<String, HairStyleEntry>,
    val bases: Map<String, BaseHairEntry>
)

@Serializable
data class HairStyleEntry(
    val recolorable: Boolean = true,
    val hair_y: List<Float>? = null,
    val front: PartMeta? = null,
    val back: PartMeta? = null,
    val under_front: PartMeta? = null,
    val under_front_recolorable: Boolean = false,
    val under_front_hair_y: List<Float>? = null
)

@Serializable
data class HairTransformOverride(
    val hair_translate_px: List<Float>? = null,
    val hair_scale: List<Float>? = null
)

@Serializable
data class MaskPartMeta(
    val path: String,
    val size_px: List<Int>
)

@Serializable
data class BaseHairEntry(
    val head_bald: PartMeta,
    val head_bald_mask: MaskPartMeta,
    val horns_front: PartMeta? = null,
    val beard_front: PartMeta? = null,
    val beard_front_mask: MaskPartMeta? = null,
    val hair_translate_px: List<Float>,
    val hair_scale: List<Float>,
    val style_overrides: Map<String, HairTransformOverride> = emptyMap(),
    val hood_show_bangs: Boolean = false,
    val bald_uses_default_head: Boolean = false
)

@Serializable
data class V4HybridAccessoriesConfig(
    val version: String,
    val canvas_px: List<Int>,
    val cloak: CloakConfig,
    val accessories: Map<String, AccessoryStyleEntry>,
    val bases: Map<String, BaseAccessoryEntry>
)

@Serializable
data class CloakConfig(
    val recolorable: Boolean = true,
    val cloak_y: List<Float>,
    val back: PartMeta,
    val front: PartMeta
)

@Serializable
data class AccessoryStyleEntry(
    val recolorable: Boolean = false,
    val part: PartMeta
)

@Serializable
data class AccessoryTransformOverride(
    val translate_px: List<Float>,
    val scale: List<Float>
)

@Serializable
data class BaseAccessoryEntry(
    val head_translate_px: List<Float>,
    val head_scale: List<Float>,
    val collar_translate_px: List<Float>,
    val collar_scale: List<Float>,
    val accessory_overrides: Map<String, AccessoryTransformOverride> = emptyMap()
)

internal class V4HybridCosmeticLayer(
    val part: PartMeta,
    val tx: Float,
    val ty: Float,
    val sx: Float,
    val sy: Float,
    val recolor: ((Bitmap) -> Bitmap)? = null
)

internal class V4HybridCosmetics(
    val cloakBack: V4HybridCosmeticLayer? = null,
    val cloakFront: V4HybridCosmeticLayer? = null,
    val collarOverlay: V4HybridCosmeticLayer? = null,
    val faceUnderHair: V4HybridCosmeticLayer? = null,
    val headAboveHair: V4HybridCosmeticLayer? = null
)

internal class V4HybridModularHead(
    val headBald: PartMeta,
    val front: PartMeta?,
    val back: PartMeta?,
    val underFront: PartMeta?,
    val hornsFront: PartMeta?,
    val beardFront: PartMeta?,
    val translateX: Float,
    val translateY: Float,
    val scaleX: Float,
    val scaleY: Float,
    val recolorHeadBald: ((Bitmap) -> Bitmap)? = null,
    val recolorHair: ((Bitmap) -> Bitmap)? = null,
    val recolorUnderFront: ((Bitmap) -> Bitmap)? = null,
    val recolorBeard: ((Bitmap) -> Bitmap)? = null
)

/** Shared JSON decoder; preserves the names used by the production pack. */
internal val v4HybridJson = Json { ignoreUnknownKeys = true }

internal const val V4_HYBRID_ASSET_ROOT = "sprites/v4_hybrid"
internal const val V4_HYBRID_WIDTH = 256
internal const val V4_HYBRID_HEIGHT = 384

/** Animated posed arm layer rendered around its normalized shoulder pivot. */
data class V4HybridPosedArmLayer(
    val image: ImageBitmap,
    val shoulderPivotX: Float,
    val shoulderPivotY: Float,
    val swayDeg: Float,
    val phaseOffset: Float,
    val vfxImage: ImageBitmap? = null,
    val vfxPivotX: Float = 0f,
    val vfxPivotY: Float = 0f,
    val vfxBobPx: Float = 0f,
    val vfxPulseScale: Float = 0f
)

/** Cached, immutable-by-convention result. Never recycle it while UI can retain it. */
data class V4HybridAvatarImage(
    val image: ImageBitmap,
    val posedArms: List<V4HybridPosedArmLayer> = emptyList(),
    val frontOverlay: ImageBitmap? = null,
    val rootPivotX: Float,
    val rootPivotY: Float,
    val durationMs: Int,
    val suggestedFps: Int
)

/**
 * Process-wide cache. No Activity/Context is retained. All asset I/O and
 * composition run on IO, under a coroutine mutex to avoid duplicate decodes.
 */
object V4HybridAssetRepository {
    private const val TAG = "V4HybridAssets"
    private const val PART_CACHE_BYTES = 8 * 1024 * 1024
    private const val COMPOSITE_CACHE_ENTRIES = 24

    private data class AssetData(
        val manifest: V4HybridManifest,
        val fitting: Map<String, BaseFitting>,
        val poses: V4HybridPosesConfig,
        val colorMasks: V4HybridColorMasksConfig,
        val hair: V4HybridHairConfig,
        val accessories: V4HybridAccessoriesConfig
    )

    private data class AvatarKey(
        val base: String,
        val outfit: String?,
        val weapon: String?,
        val hairStyle: String?,
        val skinRgb: Int?,
        val hairRgb: Int?,
        val eyeRgb: Int?,
        val cloakRgb: Int?,
        val accessoryKey: String?
    )

    private val mutex = Mutex()
    private var data: AssetData? = null
    private val partCache = object : LruCache<String, Bitmap>(PART_CACHE_BYTES) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.allocationByteCount
    }
    private val avatarCache = LruCache<AvatarKey, V4HybridAvatarImage>(COMPOSITE_CACHE_ENTRIES)

    /** Keys must be canonical; the composable resolves app IDs via its support helper. */
    suspend fun loadAvatar(
        context: Context,
        baseKey: String,
        outfitKey: String?,
        weaponKey: String? = null,
        skinTone: String? = null,
        hairColor: String? = null,
        eyeColor: String? = null,
        hairStyle: String? = null,
        cloakColor: String? = null,
        cosmeticAccessory: String? = null
    ): V4HybridAvatarImage? =
        safely("avatar $baseKey/$outfitKey/$weaponKey/$hairStyle/$skinTone/$hairColor/$eyeColor/$cloakColor/$cosmeticAccessory") {
            val canonicalWeapon = V4HybridAvatarSupport.resolveHeldWeaponKey(weaponKey)
            val canonicalHair = V4HybridAvatarSupport.resolveHairStyleKey(hairStyle)
            val skinRgb = V4HybridColorizer.resolveSkinToneRgb(skinTone)
            val hairRgb = V4HybridColorizer.parseHexRgb(hairColor)
            val eyeRgb = V4HybridColorizer.parseHexRgb(eyeColor)
            val cloakRgb = V4HybridColorizer.resolveCloakColorRgb(cloakColor)
            val canonicalAccessory = V4HybridAvatarSupport.resolveAccessoryKey(cosmeticAccessory)
            val key = AvatarKey(
                base = baseKey,
                outfit = outfitKey,
                weapon = canonicalWeapon,
                hairStyle = canonicalHair,
                skinRgb = skinRgb,
                hairRgb = hairRgb,
                eyeRgb = eyeRgb,
                cloakRgb = cloakRgb,
                accessoryKey = canonicalAccessory
            )
            avatarCache.get(key)?.let { return@safely it }
            val app = context.applicationContext ?: context
            val loaded = loadData(app)
            val base = loaded.manifest.bases[baseKey] ?: return@safely null
            val outfit = if (outfitKey == null) null else
                loaded.manifest.outfits[outfitKey] ?: return@safely null
            val baseFitting = loaded.fitting[baseKey]
            if (outfit != null && baseFitting == null) return@safely null
            val outfitFitting = if (outfitKey == null) null else
                baseFitting?.outfits?.get(outfitKey) ?: return@safely null

            val maskMeta = loaded.colorMasks.bases[baseKey]
            val hasColorOverrides = skinRgb != null || hairRgb != null || eyeRgb != null
            val recolorSkin: ((Bitmap) -> Bitmap)? = if (maskMeta != null && skinRgb != null) {
                { src -> V4HybridColorizer.recolorSkinBitmap(src, baseKey, maskMeta, skinRgb) }
            } else {
                null
            }

            val baseHair = canonicalHair?.let { loaded.hair.bases[baseKey] }
            val styleEntry = canonicalHair?.let { loaded.hair.styles[it] }
            val useDefaultHead = canonicalHair == "bald" && baseHair?.bald_uses_default_head == true
            val modularHead: V4HybridModularHead? = if (baseHair != null && styleEntry != null && canonicalHair != null && !useDefaultHead) {
                val override = baseHair.style_overrides[canonicalHair]
                val tr = override?.hair_translate_px ?: baseHair.hair_translate_px
                val sc = override?.hair_scale ?: baseHair.hair_scale
                if (tr.size != 2 || tr.any { !it.isFinite() } || sc.size != 2 || sc.any { !it.isFinite() || it <= 0f }) {
                    throw IOException("Invalid hair transform for $baseKey/$canonicalHair")
                }
                val headBaldMaskBitmap = if (maskMeta != null && hasColorOverrides) {
                    loadBitmap(app, baseHair.head_bald_mask.path, baseHair.head_bald_mask.size_px)
                } else {
                    null
                }
                val recolorHeadBald: ((Bitmap) -> Bitmap)? = if (headBaldMaskBitmap != null && maskMeta != null) {
                    { src ->
                        V4HybridColorizer.recolorHeadBitmap(
                            src = src,
                            mask = headBaldMaskBitmap,
                            baseKey = baseKey,
                            maskMeta = maskMeta,
                            skinRgb = skinRgb,
                            hairRgb = hairRgb,
                            eyeRgb = eyeRgb
                        )
                    }
                } else {
                    null
                }
                val styleHairY = styleEntry.hair_y
                val recolorHair: ((Bitmap) -> Bitmap)? = if (styleEntry.recolorable && hairRgb != null && styleHairY != null) {
                    { src -> V4HybridColorizer.recolorHairBitmap(src, hairRgb, styleHairY) }
                } else {
                    null
                }
                val activeUnderFront = if (baseHair.hood_show_bangs) styleEntry.under_front else null
                val underHairY = styleEntry.under_front_hair_y
                val recolorUnderFront: ((Bitmap) -> Bitmap)? =
                    if (activeUnderFront != null && styleEntry.under_front_recolorable && hairRgb != null && underHairY != null) {
                        { src -> V4HybridColorizer.recolorHairBitmap(src, hairRgb, underHairY) }
                    } else {
                        null
                    }
                val beardMaskMeta = baseHair.beard_front_mask
                val beardMaskBitmap = if (baseHair.beard_front != null && beardMaskMeta != null && hairRgb != null) {
                    loadBitmap(app, beardMaskMeta.path, beardMaskMeta.size_px)
                } else {
                    null
                }
                val beardBand = maskMeta?.hair_y ?: listOf(39f, 73f, 81f)
                val recolorBeard: ((Bitmap) -> Bitmap)? = if (beardMaskBitmap != null && hairRgb != null) {
                    { src -> V4HybridColorizer.recolorHairBitmap(src, hairRgb, beardBand, beardMaskBitmap) }
                } else {
                    null
                }
                V4HybridModularHead(
                    headBald = baseHair.head_bald,
                    front = styleEntry.front,
                    back = styleEntry.back,
                    underFront = activeUnderFront,
                    hornsFront = baseHair.horns_front,
                    beardFront = baseHair.beard_front,
                    translateX = tr[0],
                    translateY = tr[1],
                    scaleX = sc[0],
                    scaleY = sc[1],
                    recolorHeadBald = recolorHeadBald,
                    recolorHair = recolorHair,
                    recolorUnderFront = recolorUnderFront,
                    recolorBeard = recolorBeard
                )
            } else {
                null
            }

            val headMaskBitmap = if (modularHead == null && hasColorOverrides && maskMeta != null) {
                loadBitmap(app, maskMeta.path, maskMeta.size_px)
            } else {
                null
            }
            val recolorHead: ((Bitmap) -> Bitmap)? = if (headMaskBitmap != null && maskMeta != null) {
                { src ->
                    V4HybridColorizer.recolorHeadBitmap(
                        src = src,
                        mask = headMaskBitmap,
                        baseKey = baseKey,
                        maskMeta = maskMeta,
                        skinRgb = skinRgb,
                        hairRgb = hairRgb,
                        eyeRgb = eyeRgb
                    )
                }
            } else {
                null
            }

            val held = canonicalWeapon?.let { loaded.manifest.equipment[it]?.held }
            val cosmetics = buildCosmetics(baseKey, loaded.accessories, cloakRgb, canonicalAccessory)
            val composed = V4HybridCompositor.compose(
                baseKey = baseKey,
                base = base,
                outfitKey = outfitKey,
                outfit = outfit,
                baseFitting = baseFitting,
                outfitFitting = outfitFitting,
                poses = loaded.poses,
                held = held,
                loadHeld = { meta -> loadBitmap(app, meta.path, meta.size_px) },
                recolorSkin = recolorSkin,
                recolorHead = recolorHead,
                modularHead = modularHead,
                cosmetics = cosmetics
            ) { part -> loadBitmap(app, part.path, part.size_px) }
            val manifest = loaded.manifest
            val result = V4HybridAvatarImage(
                image = composed.backAndBody.asImageBitmap(),
                posedArms = composed.posedArms.map { arm ->
                    V4HybridPosedArmLayer(
                        image = arm.bitmap.asImageBitmap(),
                        shoulderPivotX = arm.shoulderPivotX / V4_HYBRID_WIDTH,
                        shoulderPivotY = arm.shoulderPivotY / V4_HYBRID_HEIGHT,
                        swayDeg = arm.swayDeg,
                        phaseOffset = arm.phaseOffset,
                        vfxImage = arm.vfxBitmap?.asImageBitmap(),
                        vfxPivotX = arm.vfxPivotX / V4_HYBRID_WIDTH,
                        vfxPivotY = arm.vfxPivotY / V4_HYBRID_HEIGHT,
                        vfxBobPx = arm.vfxBobPx,
                        vfxPulseScale = arm.vfxPulseScale
                    )
                },
                frontOverlay = composed.frontOverlay?.asImageBitmap(),
                rootPivotX = manifest.root_pivot_px[0] / V4_HYBRID_WIDTH,
                rootPivotY = manifest.root_pivot_px[1] / V4_HYBRID_HEIGHT,
                durationMs = manifest.animation.duration_ms,
                suggestedFps = manifest.animation.suggested_fps
            )
            avatarCache.put(key, result)
            result
        }

    /** Original inventory icon; independent of the optional held representation. */
    suspend fun loadEquipmentIcon(context: Context, equipmentKey: String): ImageBitmap? =
        safely("equipment $equipmentKey") {
            val app = context.applicationContext ?: context
            val equipment = loadData(app).manifest.equipment[equipmentKey] ?: return@safely null
            if (equipment.usage != "inventory_only") return@safely null
            loadBitmap(app, equipment.path, equipment.size_px).asImageBitmap()
        }

    /** Optional: call from a memory-trim callback. Existing UI bitmaps remain valid. */
    suspend fun clearCaches() = withContext(Dispatchers.IO) {
        mutex.withLock {
            avatarCache.evictAll()
            partCache.evictAll()
        }
    }

    private suspend fun <T> safely(label: String, block: () -> T?): T? =
        try {
            withContext(Dispatchers.IO) { mutex.withLock { block() } }
        } catch (cancelled: CancellationException) {
            // Never turn lifecycle cancellation into an asset error.
            throw cancelled
        } catch (error: Exception) {
            // Includes missing files, bad JSON, invalid geometry and decode failures.
            Log.w(TAG, "Could not load $label; showing fallback", error)
            null
        }

    private fun loadData(context: Context): AssetData {
        data?.let { return it }
        val manifest = v4HybridJson.decodeFromString<V4HybridManifest>(readText(context, "manifest.json"))
        val fitting = v4HybridJson.decodeFromString<Map<String, BaseFitting>>(
            readText(context, "configs/fitting.json")
        )
        val posesPath = manifest.poses_config ?: "configs/poses.json"
        val poses = v4HybridJson.decodeFromString<V4HybridPosesConfig>(readText(context, posesPath))
        val colorMasks = v4HybridJson.decodeFromString<V4HybridColorMasksConfig>(readText(context, "configs/color_masks.json"))
        val hair = v4HybridJson.decodeFromString<V4HybridHairConfig>(readText(context, "configs/hair.json"))
        val accessories = v4HybridJson.decodeFromString<V4HybridAccessoriesConfig>(readText(context, "configs/accessories.json"))
        if (manifest.canvas_px != listOf(V4_HYBRID_WIDTH, V4_HYBRID_HEIGHT) ||
            poses.canvas_px != listOf(V4_HYBRID_WIDTH, V4_HYBRID_HEIGHT) ||
            hair.canvas_px != listOf(V4_HYBRID_WIDTH, V4_HYBRID_HEIGHT) ||
            accessories.canvas_px != listOf(V4_HYBRID_WIDTH, V4_HYBRID_HEIGHT) ||
            manifest.root_pivot_px.size != 2 ||
            manifest.root_pivot_px.any { !it.isFinite() } ||
            manifest.root_pivot_px[0] !in 0f..V4_HYBRID_WIDTH.toFloat() ||
            manifest.root_pivot_px[1] !in 0f..V4_HYBRID_HEIGHT.toFloat() ||
            manifest.animation.duration_ms <= 0 || manifest.animation.suggested_fps <= 0
        ) throw IOException("Invalid V4 Hybrid canvas or animation metadata")
        return AssetData(manifest, fitting, poses, colorMasks, hair, accessories).also { data = it }
    }

    private fun buildCosmetics(
        baseKey: String,
        config: V4HybridAccessoriesConfig,
        cloakRgb: Int?,
        accessoryKey: String?
    ): V4HybridCosmetics? {
        if (cloakRgb == null && accessoryKey == null) return null
        val baseAcc = config.bases[baseKey] ?: return null

        fun resolveLayer(key: String, part: PartMeta, recolor: ((Bitmap) -> Bitmap)? = null): V4HybridCosmeticLayer {
            val override = baseAcc.accessory_overrides[key]
            val tr = override?.translate_px ?: when (part.group) {
                "cloak_back", "cloak_front", "collar_overlay" -> baseAcc.collar_translate_px
                else -> baseAcc.head_translate_px
            }
            val sc = override?.scale ?: when (part.group) {
                "cloak_back", "cloak_front", "collar_overlay" -> baseAcc.collar_scale
                else -> baseAcc.head_scale
            }
            if (tr.size != 2 || tr.any { !it.isFinite() } || sc.size != 2 || sc.any { !it.isFinite() || it <= 0f }) {
                throw IOException("Invalid cosmetic transform for $baseKey/$key")
            }
            return V4HybridCosmeticLayer(part = part, tx = tr[0], ty = tr[1], sx = sc[0], sy = sc[1], recolor = recolor)
        }

        val cloakCfg = config.cloak
        val cloakRecolor: ((Bitmap) -> Bitmap)? = if (cloakRgb != null && cloakCfg.recolorable) {
            { src -> V4HybridColorizer.recolorHairBitmap(src, cloakRgb, cloakCfg.cloak_y) }
        } else {
            null
        }
        val cloakBack = if (cloakRgb != null) resolveLayer("cloak_back", cloakCfg.back, cloakRecolor) else null
        val cloakFront = if (cloakRgb != null) resolveLayer("cloak_front", cloakCfg.front, cloakRecolor) else null

        val accEntry = accessoryKey?.let { config.accessories[it] }
        val accLayer = if (accessoryKey != null && accEntry != null) resolveLayer(accessoryKey, accEntry.part) else null

        return V4HybridCosmetics(
            cloakBack = cloakBack,
            cloakFront = cloakFront,
            collarOverlay = accLayer?.takeIf { it.part.group == "collar_overlay" },
            faceUnderHair = accLayer?.takeIf { it.part.group == "face_under_hair" },
            headAboveHair = accLayer?.takeIf { it.part.group == "head_above_hair" }
        )
    }

    private fun readText(context: Context, path: String): String =
        context.assets.open("$V4_HYBRID_ASSET_ROOT/$path").bufferedReader(Charsets.UTF_8).use { it.readText() }

    private fun loadBitmap(context: Context, path: String, expectedSize: List<Int>): Bitmap {
        if (path.isBlank() || path.startsWith('/') || path.contains('\\') ||
            path.split('/').any { it == ".." } || expectedSize.size != 2 || expectedSize.any { it <= 0 }
        ) throw IOException("Invalid PNG metadata: $path")

        partCache.get(path)?.let {
            if (it.width != expectedSize[0] || it.height != expectedSize[1]) {
                throw IOException("Unexpected cached PNG dimensions: $path")
            }
            return it
        }

        val options = BitmapFactory.Options().apply {
            inScaled = false
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val bitmap = context.assets.open("$V4_HYBRID_ASSET_ROOT/$path").use {
            BitmapFactory.decodeStream(it, null, options)
        } ?: throw IOException("Could not decode PNG: $path")
        if (bitmap.width != expectedSize[0] || bitmap.height != expectedSize[1]) {
            bitmap.recycle() // Not yet cached or exposed to any caller.
            throw IOException("PNG dimensions differ from manifest: $path")
        }
        // Keep original asset pixels; no density-driven resize on Android Canvas.
        bitmap.density = Bitmap.DENSITY_NONE
        partCache.put(path, bitmap)
        return bitmap
    }
}
