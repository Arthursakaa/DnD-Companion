package com.dndcompanion.core.designsystem

import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.io.DataInputStream

/** Local JVM JUnit 4 tests. No emulator, Android Bitmap or new dependency required. */
class V4HybridManifestTest {
    private val baseKeys = setOf("human", "elf", "dwarf", "tiefling", "orc", "dragonborn", "gnome", "goliath", "halfling")
        .flatMap { species -> listOf("${species}_male", "${species}_female") }.toSet()
    private val outfitKeys = setOf("fighter", "bard", "cleric", "paladin", "ranger", "rogue", "sorcerer", "barbarian", "druid", "monk", "warlock", "wizard")
    private val equipmentKeys = setOf("axe", "bard_instrument", "bow", "dagger", "mace", "staff", "sword", "fire_magic", "greatsword", "quarterstaff")
    private val hairStyleKeys = setOf("spiky", "swept", "warrior", "mohawk", "braid", "hood", "long", "ponytail", "bob", "waves", "twintails", "bald")
    private val accessoryKeys = setOf("circlet", "scarf", "pauldrons", "scar", "eyepatch", "glasses", "halo")
    private val activePoseSlots = listOf(
        "one_hand_out" to "screen_left",
        "staff_hold" to "screen_left",
        "dual_stance" to "screen_left",
        "dual_stance" to "screen_right",
        "bow_stance" to "screen_right",
        "cast_magic" to "screen_left"
    )
    private val basePartKeys = setOf("head_hair", "torso_neck", "arm_screen_left", "arm_screen_right",
        "hand_screen_left", "hand_screen_right", "lower_body")
    private val expectedBaseOrder = listOf("lower_body", "torso_neck", "arm_screen_left", "arm_screen_right",
        "hand_screen_left", "hand_screen_right", "head_hair")
    private val commonOutfitParts = setOf("collar_shoulders", "chest", "armwear_screen_left",
        "armwear_screen_right", "lower_outfit", "boots_screen_left", "boots_screen_right")

    private val root: File by lazy {
        // Android Gradle may start a local test from app/, repository root, or a module.
        val start = File(System.getProperty("user.dir")).absoluteFile
        generateSequence(start) { it.parentFile }.flatMap { directory ->
            sequenceOf(File(directory, "app/src/main/assets/sprites/v4_hybrid"),
                File(directory, "src/main/assets/sprites/v4_hybrid"))
        }.firstOrNull { File(it, "manifest.json").isFile }
            ?: throw AssertionError("Cannot find app/src/main/assets/sprites/v4_hybrid/manifest.json from $start")
    }
    private val json = Json { ignoreUnknownKeys = true }
    private val manifest by lazy {
        json.decodeFromString<V4HybridManifest>(File(root, "manifest.json").readText(Charsets.UTF_8))
    }
    private val fitting by lazy {
        json.decodeFromString<Map<String, BaseFitting>>(File(root, "configs/fitting.json").readText(Charsets.UTF_8))
    }
    private val poses by lazy {
        val path = manifest.poses_config ?: "configs/poses.json"
        json.decodeFromString<V4HybridPosesConfig>(File(root, path).readText(Charsets.UTF_8))
    }
    private val colorMasks by lazy {
        json.decodeFromString<V4HybridColorMasksConfig>(File(root, "configs/color_masks.json").readText(Charsets.UTF_8))
    }
    private val hairConfig by lazy {
        json.decodeFromString<V4HybridHairConfig>(File(root, "configs/hair.json").readText(Charsets.UTF_8))
    }
    private val accessoriesConfig by lazy {
        json.decodeFromString<V4HybridAccessoriesConfig>(File(root, "configs/accessories.json").readText(Charsets.UTF_8))
    }

    @Test
    fun manifestAndAll216FittingsParse() {
        assertEquals("v4_hybrid_0.2", manifest.version)
        assertEquals("configs/poses.json", manifest.poses_config)
        assertEquals(listOf(256, 384), manifest.canvas_px)
        assertEquals(listOf(128f, 363f), manifest.root_pivot_px)
        assertEquals(2600, manifest.animation.duration_ms)
        assertEquals(30, manifest.animation.suggested_fps)
        assertEquals(baseKeys, manifest.bases.keys)
        assertEquals(outfitKeys, manifest.outfits.keys)
        assertEquals(equipmentKeys, manifest.equipment.keys)
        assertEquals(baseKeys, fitting.keys)

        var combinations = 0
        for ((baseKey, base) in manifest.bases) {
            val fit = fitting.getValue(baseKey)
            assertEquals(base.wrist_y, fit.wrist_y)
            assertEquals(outfitKeys, fit.outfits.keys)
            assertTrue("$baseKey wrist", fit.wrist_y in 0..384)
            assertTrue("$baseKey lower body rule", fit.dressed_lower_body in setOf("hide", "tail_clip"))
            if (fit.dressed_lower_body == "tail_clip") {
                val polygon = fit.tail_clip_polygon
                assertNotNull("$baseKey tail polygon", polygon)
                assertTrue("$baseKey polygon vertices", polygon!!.size >= 3)
                polygon.forEach { assertFloatPair("$baseKey polygon point", it) }
            }
            for ((outfitKey, outfitFit) in fit.outfits) {
                combinations++
                val label = "$baseKey/$outfitKey"
                val outfit = manifest.outfits.getValue(outfitKey)
                assertFloatPair("$label translate", outfitFit.outfit_translate_px)
                assertFloatPair("$label scale", outfitFit.outfit_scale)
                assertTrue("$label positive scale", outfitFit.outfit_scale.all { it > 0f })
                outfitFit.arm_skin_clip_y?.let { assertTrue("$label clip Y", it.isFinite() && it in 0f..384f) }
                if (outfit.armwear_integrated) {
                    assertTrue("$label integrated armwear cannot have cuff overrides", outfitFit.cuffs.isEmpty())
                    assertNotNull("$label integrated sleeve clip", outfitFit.arm_skin_clip_y)
                }
                for ((side, cuff) in outfitFit.cuffs) {
                    assertTrue("$label cuff side: $side", side in setOf("screen_left", "screen_right"))
                    assertEquals("$label cuff group", "detached_cuff", outfit.parts["armwear_$side"]?.group)
                    assertFloatPair("$label cuff translate", cuff.translate_px)
                    assertFloatPair("$label cuff pivot", cuff.pivot_px)
                    assertTrue("$label cuff scale", cuff.scale_x.isFinite() && cuff.scale_x > 0f)
                }
            }
        }
        assertEquals(216, combinations)
    }

    @Test
    fun refinedOutfitsKeepExpectedSleeveContracts() {
        for (id in listOf("barbarian", "druid", "monk", "warlock", "wizard")) {
            val integrated = id == "warlock" || id == "wizard"
            val outfit = manifest.outfits.getValue(id)
            assertEquals("$id sleeve mode", integrated, outfit.armwear_integrated)
            for (side in listOf("screen_left", "screen_right")) {
                assertEquals("$id/$side group", if (integrated) "body_shared" else "detached_cuff",
                    outfit.parts.getValue("armwear_$side").group)
            }
            for (baseFit in fitting.values) {
                val fit = baseFit.outfits.getValue(id)
                if (integrated) {
                    assertTrue(fit.cuffs.isEmpty())
                    assertNotNull(fit.arm_skin_clip_y)
                } else {
                    assertEquals(setOf("screen_left", "screen_right"), fit.cuffs.keys)
                    assertNull(fit.arm_skin_clip_y)
                }
            }
        }
    }

    @Test
    fun allDrawOrderKeysExistExactlyOnce() {
        for ((id, base) in manifest.bases) {
            assertEquals("$id parts", basePartKeys, base.parts.keys)
            assertEquals("$id order", expectedBaseOrder, base.order)
            assertEquals("$id order membership", base.parts.keys, base.order.toSet())
        }
        for ((id, outfit) in manifest.outfits) {
            val expected = commonOutfitParts + (if (id == "ranger") "cape_back" else "waist_trim")
            assertEquals("$id parts", expected, outfit.parts.keys)
            val order = outfit.back_order + outfit.front_order
            assertEquals("$id all parts must be drawn", outfit.parts.keys, order.toSet())
            assertEquals("$id no duplicate order keys", order.size, order.distinct().size)
            assertEquals("$id back order", if (id == "ranger") listOf("cape_back") else emptyList<String>(), outfit.back_order)
        }
    }

    @Test
    fun all654PngPathsExistAndMatchDeclaredCroppedDimensions() {
        val paths = mutableSetOf<String>()
        fun check(path: String, offset: List<Int>, size: List<Int>, pivot: List<Float>, checkBounds: Boolean = true) {
            assertTrue("Duplicate manifest path: $path", paths.add(path))
            assertEquals("$path offset", 2, offset.size)
            assertEquals("$path size", 2, size.size)
            assertTrue("$path positive size", size.all { it > 0 })
            assertFloatPair("$path pivot", pivot)
            if (checkBounds) {
                assertTrue("$path offset must be inside canvas", offset.all { it >= 0 })
                assertTrue("$path right bound", offset[0] + size[0] <= 256)
                assertTrue("$path bottom bound", offset[1] + size[1] <= 384)
            }
            assertTrue("$path extension", path.endsWith(".png"))
            val file = File(root, path).canonicalFile
            assertTrue("Path outside asset root: $path", file.toPath().startsWith(root.canonicalFile.toPath()))
            assertTrue("Missing PNG: $path", file.isFile)
            // Verify PNG magic, IHDR dimensions and RGBA color type with JVM stdlib.
            DataInputStream(file.inputStream().buffered()).use { png ->
                assertEquals("$path PNG magic", 0x89504E470D0A1A0AuL.toLong(), png.readLong())
                assertEquals("$path IHDR length", 13, png.readInt())
                assertEquals("$path IHDR type", 0x49484452, png.readInt())
                assertEquals("$path width", size[0], png.readInt())
                assertEquals("$path height", size[1], png.readInt())
                assertEquals("$path bit depth", 8, png.readUnsignedByte())
                assertEquals("$path RGBA color type", 6, png.readUnsignedByte())
            }
        }
        for (base in manifest.bases.values) for (part in base.parts.values) {
            check(part.path, part.offset_px, part.size_px, part.pivot_px)
        }
        for (outfit in manifest.outfits.values) for (part in outfit.parts.values) {
            check(part.path, part.offset_px, part.size_px, part.pivot_px)
        }
        for (equipment in manifest.equipment.values) {
            assertEquals("inventory_only", equipment.usage)
            check(equipment.path, equipment.offset_px, equipment.size_px, equipment.pivot_px)
        }
        for ((id, equipment) in manifest.equipment) {
            val held = equipment.held ?: throw AssertionError("Missing held metadata: $id")
            if (held.path == equipment.path) {
                assertEquals("$id shared PNG dimensions", equipment.size_px, held.size_px)
            } else {
                // Dedicated held sprite may exceed runtime canvas before scaling down via held.scale.
                check(held.path, listOf(0, 0), held.size_px, held.grip_px, checkBounds = false)
            }
        }
        for (poseMap in poses.bases.values) for (sideMap in poseMap.values) for (slot in sideMap.values) {
            check(slot.arm.path, slot.arm.offset_px, slot.arm.size_px, slot.arm.pivot_px)
            check(slot.hand_back.path, slot.hand_back.offset_px, slot.hand_back.size_px, slot.hand_back.pivot_px)
            slot.fingers_front?.let { f -> check(f.path, f.offset_px, f.size_px, f.pivot_px) }
        }
        for (poseMap in poses.outfits.values) for (sideMap in poseMap.values) for (entry in sideMap.values) {
            entry.sleeve?.let { s -> check(s.path, s.offset_px, s.size_px, s.pivot_px) }
        }
        for ((baseKey, mask) in colorMasks.bases) {
            check(mask.path, listOf(0, 0), mask.size_px, listOf(0f, 0f))
            assertEquals("$baseKey mask matches head_hair",
                manifest.bases.getValue(baseKey).parts.getValue("head_hair").size_px, mask.size_px)
        }
        for ((baseKey, baseHair) in hairConfig.bases) {
            check(baseHair.head_bald.path, baseHair.head_bald.offset_px, baseHair.head_bald.size_px, baseHair.head_bald.pivot_px)
            check(baseHair.head_bald_mask.path, listOf(0, 0), baseHair.head_bald_mask.size_px, listOf(0f, 0f))
            assertEquals("$baseKey head_bald mask matches head_bald", baseHair.head_bald.size_px, baseHair.head_bald_mask.size_px)
            baseHair.horns_front?.let { horns -> check(horns.path, horns.offset_px, horns.size_px, horns.pivot_px) }
            baseHair.beard_front?.let { beard -> check(beard.path, beard.offset_px, beard.size_px, beard.pivot_px) }
            baseHair.beard_front_mask?.let { bmask ->
                check(bmask.path, listOf(0, 0), bmask.size_px, listOf(0f, 0f))
                assertEquals("$baseKey beard mask matches beard", baseHair.beard_front?.size_px, bmask.size_px)
            }
        }
        for ((styleKey, style) in hairConfig.styles) {
            style.front?.let { f -> check(f.path, f.offset_px, f.size_px, f.pivot_px) }
            style.back?.let { b -> check(b.path, b.offset_px, b.size_px, b.pivot_px) }
            style.under_front?.let { uf -> check(uf.path, uf.offset_px, uf.size_px, uf.pivot_px) }
            if (styleKey == "bald") {
                assertNull(style.front)
                assertNull(style.back)
            }
        }
        check(accessoriesConfig.cloak.back.path, accessoriesConfig.cloak.back.offset_px, accessoriesConfig.cloak.back.size_px, accessoriesConfig.cloak.back.pivot_px)
        check(accessoriesConfig.cloak.front.path, accessoriesConfig.cloak.front.offset_px, accessoriesConfig.cloak.front.size_px, accessoriesConfig.cloak.front.pivot_px)
        for (entry in accessoriesConfig.accessories.values) {
            check(entry.part.path, entry.part.offset_px, entry.part.size_px, entry.part.pivot_px)
        }
        assertEquals(663, paths.size)
        val files = root.walkTopDown().filter { it.isFile && it.extension.equals("png", ignoreCase = true) }
            .map { it.relativeTo(root).invariantSeparatorsPath }.toSet()
        assertEquals("Manifest and on-disk PNG inventory", paths, files)
    }

    @Test
    fun canonicalIdsAndUnsupportedSrdChoicesUseFallback() {
        assertEquals("human_female", V4HybridAvatarSupport.resolveBaseKey(" Human ", "FEMALE"))
        assertEquals("fighter", V4HybridAvatarSupport.resolveOutfitKey(" Fighter "))
        for (species in listOf("unknown")) {
            assertNull(V4HybridAvatarSupport.resolveBaseKey(species, "male"))
        }
        assertNull(V4HybridAvatarSupport.resolveBaseKey("human", "unknown"))
        for (className in listOf("unknown", "")) {
            assertNull(V4HybridAvatarSupport.resolveOutfitKey(className))
        }
        for ((id, expected) in mapOf("Longsword" to "sword", "greatsword" to "greatsword", "greataxe" to "axe",
            "quarterstaff" to "quarterstaff", "staff" to "staff", "dagger" to "dagger", "bow" to "bow",
            "mace" to "mace", "Bard Instrument" to "bard_instrument", "lute" to "bard_instrument")) {
            assertEquals(id, expected, V4HybridAvatarSupport.resolveEquipmentKey(id))
        }
        assertNull(V4HybridAvatarSupport.resolveEquipmentKey("unknown"))
        assertTrue(manifest.bases.containsKey("dragonborn_male"))
        for (key in baseKeys) {
            val (species, gender) = key.split("_")
            assertEquals(key, V4HybridAvatarSupport.resolveBaseKey(species, gender))
        }
        for (key in outfitKeys) assertEquals(key, V4HybridAvatarSupport.resolveOutfitKey(key))
    }

    @Test
    fun all108BasePoseSlotsAndOutfitsValidate() {
        assertEquals("v4_hybrid_0.2", poses.version)
        assertEquals(listOf(256, 384), poses.canvas_px)
        assertEquals(baseKeys, poses.bases.keys)
        assertEquals(outfitKeys, poses.outfits.keys)

        var baseSlotCount = 0
        for (baseKey in baseKeys) {
            val poseMap = poses.bases.getValue(baseKey)
            for ((poseId, side) in activePoseSlots) {
                baseSlotCount++
                val slot = poseMap[poseId]?.get(side)
                    ?: throw AssertionError("Missing base pose slot $baseKey/$poseId/$side")
                assertFloatPair("$baseKey/$poseId/$side shoulder", slot.shoulder_pivot_px)
                assertTrue("$baseKey/$poseId/$side shoulder bounds",
                    slot.shoulder_pivot_px[0] in 0f..256f && slot.shoulder_pivot_px[1] in 0f..384f)
                assertFloatPair("$baseKey/$poseId/$side anchor", slot.hand_anchor_px)
                assertTrue("$baseKey/$poseId/$side anchor bounds",
                    slot.hand_anchor_px[0] in 0f..256f && slot.hand_anchor_px[1] in 0f..384f)
                if (poseId == "cast_magic") {
                    assertNull("$baseKey/$poseId/$side cast_magic has open palm", slot.fingers_front)
                } else {
                    assertNotNull("$baseKey/$poseId/$side requires fingers_front", slot.fingers_front)
                }
            }
        }
        assertEquals(108, baseSlotCount)

        var sleeveCount = 0
        var cuffTransformCount = 0
        for (outfitKey in outfitKeys) {
            val integrated = manifest.outfits.getValue(outfitKey).armwear_integrated
            val poseMap = poses.outfits.getValue(outfitKey)
            for ((poseId, side) in activePoseSlots) {
                val entry = poseMap[poseId]?.get(side)
                    ?: throw AssertionError("Missing outfit pose entry $outfitKey/$poseId/$side")
                if (integrated) {
                    sleeveCount++
                    assertNotNull("$outfitKey/$poseId/$side sleeve required", entry.sleeve)
                } else {
                    assertEquals("$outfitKey/$poseId/$side cuff bases", baseKeys, entry.cuffs_by_base.keys)
                    cuffTransformCount += entry.cuffs_by_base.size
                    for ((baseKey, cuff) in entry.cuffs_by_base) {
                        assertFloatPair("$outfitKey/$poseId/$side/$baseKey translate", cuff.translate_px)
                        assertFloatPair("$outfitKey/$poseId/$side/$baseKey pivot", cuff.pivot_px)
                        assertTrue("$outfitKey/$poseId/$side/$baseKey rot", cuff.rotation_deg.isFinite())
                        assertTrue("$outfitKey/$poseId/$side/$baseKey scales",
                            cuff.scale_x.isFinite() && cuff.scale_x > 0f && cuff.scale_y.isFinite() && cuff.scale_y > 0f)
                    }
                    entry.source_clip_polygon_px?.let { polygon ->
                        assertTrue("$outfitKey/$poseId/$side clip vertices", polygon.size >= 3)
                        polygon.forEach { assertFloatPair("$outfitKey/$poseId/$side clip point", it) }
                    }
                }
            }
        }
        assertEquals(24, sleeveCount)
        assertEquals(864, cuffTransformCount)
    }

    @Test
    fun all18HandAnchorsAndTenHeldPropsValidate() {
        for ((id, base) in manifest.bases) {
            val anchors = fitting.getValue(id).hand_anchors
            assertEquals("$id anchor keys", setOf("screen_left", "screen_right", "chest"), anchors.keys)
            for ((side, point) in anchors) {
                assertFloatPair("$id/$side", point)
                assertTrue("$id/$side canvas bounds", point[0] in 0f..256f && point[1] in 0f..384f)
                if (side != "chest") {
                    val hand = base.parts.getValue("hand_$side")
                    val (x, y) = hand.offset_px
                    val (w, h) = hand.size_px
                    assertTrue("$id/$side hand bounds", point[0] >= x && point[0] < x + w &&
                        point[1] >= y && point[1] < y + h)
                }
            }
        }
        val attachment = mapOf(
            "sword" to "screen_left", "greatsword" to "screen_left", "axe" to "screen_left",
            "mace" to "screen_left", "staff" to "screen_left", "quarterstaff" to "screen_left",
            "dagger" to "dual_hands", "bow" to "screen_right", "bard_instrument" to "back",
            "fire_magic" to "screen_left"
        )
        val expectedPose = mapOf(
            "sword" to "one_hand_out", "greatsword" to "one_hand_out", "axe" to "one_hand_out",
            "mace" to "one_hand_out", "staff" to "staff_hold", "quarterstaff" to "staff_hold",
            "dagger" to "dual_stance", "bow" to "bow_stance", "bard_instrument" to "idle",
            "fire_magic" to "cast_magic"
        )
        for ((id, equipment) in manifest.equipment) {
            val held = equipment.held ?: throw AssertionError("Missing held metadata: $id")
            assertEquals("$id inventory unchanged", "inventory_only", equipment.usage)
            assertEquals("$id attachment", attachment[id], held.attach_to)
            assertEquals("$id pose", expectedPose[id], held.pose)
            if (id == "fire_magic") {
                assertEquals("front_of_open_hand", held.layer_z)
                assertTrue(held.anim.vfx_bob_px > 0f)
                assertTrue(held.anim.vfx_pulse_scale > 0f)
            }
            if (id == "bard_instrument") {
                assertEquals("behind_body", held.layer_z)
                val backAnchor = held.back_anchor_px ?: throw AssertionError("Missing back_anchor_px")
                assertFloatPair("$id back_anchor", backAnchor)
                assertTrue("$id back_anchor bounds", backAnchor[0] in 0f..256f && backAnchor[1] in 0f..384f)
            }
            if (id == "dagger") {
                assertTrue("$id dagger mirror_second", held.mirror_second)
            }
            assertTrue("$id layer", held.layer_z in setOf("behind_body", "between_hand_and_fingers", "front_of_open_hand"))
            assertTrue("$id scale", held.scale.isFinite() && held.scale > 0f)
            assertTrue("$id rotation", held.rotation_deg.isFinite())
            assertFloatPair("$id grip", held.grip_px)
            assertFloatPair("$id offset", held.offset_px)
            assertEquals("$id size", 2, held.size_px.size)
            assertTrue("$id positive dimensions", held.size_px.all { it > 0 })
            assertTrue("$id grip bounds", held.grip_px[0] >= 0f && held.grip_px[0] < held.size_px[0] &&
                held.grip_px[1] >= 0f && held.grip_px[1] < held.size_px[1])
        }
    }

    @Test
    fun equipmentAliasesAndUnarmedSelectionsAreSafe() {
        val aliases = mapOf(
            "sword" to listOf("longsword", "long_sword", "shortsword", "short_sword", "scimitar", "rapier", "sword"),
            "greatsword" to listOf("greatsword", "great_sword"),
            "axe" to listOf("greataxe", "great_axe", "battleaxe", "battle_axe", "handaxe", "hand_axe", "axe"),
            "staff" to listOf("arcane_focus", "wand", "staff"),
            "quarterstaff" to listOf("quarterstaff", "quarter_staff"),
            "dagger" to listOf("dagger", "twin_daggers", "Twin Daggers"),
            "bow" to listOf("bow", "longbow", "long_bow", "shortbow", "short_bow"),
            "mace" to listOf("mace", "warhammer"),
            "bard_instrument" to listOf("bard_instrument", "lute", "flute", "drum", "lyre", "harp", "instrument"),
            "fire_magic" to listOf("fire_magic", "Fire Magic", "fire", "flame_orb")
        )
        for ((expected, names) in aliases) for (name in names) {
            assertEquals(name, expected, V4HybridAvatarSupport.resolveEquipmentKey(name))
            assertEquals(name, expected, V4HybridAvatarSupport.resolveHeldWeaponKey(name))
        }
        for (name in listOf(null, "none", "unknown", "")) {
            assertNull(V4HybridAvatarSupport.resolveHeldWeaponKey(name))
        }
        // Pure JVM test for ID resolution; UI Loading/Ready/Failed behavior needs Android QA.
    }

    @Test
    fun colorMasksAndColorizerRulesValidate() {
        assertEquals("v4_hybrid_color_0.1", colorMasks.version)
        assertEquals(baseKeys, colorMasks.bases.keys)
        for ((baseKey, meta) in colorMasks.bases) {
            assertEquals("$baseKey arm_skin_y", 3, meta.arm_skin_y.size)
            assertEquals("$baseKey iris_y", 3, meta.iris_y.size)
            if (baseKey.startsWith("dragonborn_")) {
                assertNull("$baseKey dragonborn has no hair_y", meta.hair_y)
            } else {
                assertNotNull("$baseKey hair_y", meta.hair_y)
                assertEquals("$baseKey hair_y", 3, meta.hair_y!!.size)
            }
        }

        // Skin tone ID resolution
        assertNull(V4HybridColorizer.resolveSkinToneRgb(null))
        assertNull(V4HybridColorizer.resolveSkinToneRgb(""))
        assertNull(V4HybridColorizer.resolveSkinToneRgb("default"))
        val expectedTones = mapOf(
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
        for ((id, hex) in expectedTones) {
            assertEquals(id, hex, V4HybridColorizer.resolveSkinToneRgb(id))
        }
        assertEquals(0x2B7A5B, V4HybridColorizer.parseHexRgb("#2B7A5B"))
        assertEquals(0xD9DCE3, V4HybridColorizer.parseHexRgb(" D9DCE3 "))
        assertNull(V4HybridColorizer.parseHexRgb("bad"))
        assertNull(V4HybridColorizer.parseHexRgb("#12345"))

        // Preserve dark ink outline #15100C across skin, hair, and iris passes
        val ink = 0xFF15100C.toInt()
        assertEquals(ink, V4HybridColorizer.recolorSkinPixelArgb(ink, 195f, 0xA8744F, isHead = true, baseKey = "human_male"))
        assertEquals(ink, V4HybridColorizer.recolorHairPixelArgb(ink, 0xD9DCE3, 31f, 50f, 71f))
        assertEquals(ink, V4HybridColorizer.recolorIrisPixelArgb(ink, 0x2B7A5B, 40f, 90f, 150f))

        // Preserve Goliath dark arm tattoo while recoloring stone skin toward Bronze
        val goliathTattoo = 0xFF5A5658.toInt()
        val goliathSkin = 0xFFB4B0B2.toInt()
        assertEquals(goliathTattoo, V4HybridColorizer.recolorSkinPixelArgb(goliathTattoo, 178f, 0xA8744F, isHead = false, baseKey = "goliath_male"))
        val bronzeSkin = V4HybridColorizer.recolorSkinPixelArgb(goliathSkin, 178f, 0xA8744F, isHead = false, baseKey = "goliath_male")
        val bronzeR = (bronzeSkin ushr 16) and 0xFF
        val bronzeB = bronzeSkin and 0xFF
        assertTrue("Goliath Bronze shifts warmer (R=$bronzeR > B=$bronzeB)", bronzeR - bronzeB > 60)

        // Dark hair recolored to Silver brightens into crisp light silver cel shade
        val silverHair = V4HybridColorizer.recolorHairPixelArgb(0xFF342A24.toInt(), 0xD9DCE3, 31f, 50f, 71f)
        assertTrue("Silver hair luminance > 160", V4HybridColorizer.luma(silverHair and 0xFFFFFF) > 160f)

        // Eye sclera catchlight & black pupil remain untouched while iris shifts to Emerald
        val white = 0xFFFFFFFF.toInt()
        val pupil = 0xFF101010.toInt()
        assertEquals(white, V4HybridColorizer.recolorIrisPixelArgb(white, 0x2B7A5B, 40f, 90f, 150f))
        assertEquals(pupil, V4HybridColorizer.recolorIrisPixelArgb(pupil, 0x2B7A5B, 40f, 90f, 150f))
        val emeraldIris = V4HybridColorizer.recolorIrisPixelArgb(0xFF6E4826.toInt(), 0x2B7A5B, 40f, 90f, 150f)
        val irisG = (emeraldIris ushr 8) and 0xFF
        val irisR = (emeraldIris ushr 16) and 0xFF
        assertTrue("Emerald iris green dominates red (G=$irisG > R=$irisR)", irisG > irisR + 20)
    }

    @Test
    fun stage5aHairConfigAndResolutionValidate() {
        assertEquals("v4_hybrid_hair_0.1", hairConfig.version)
        assertEquals(listOf(256, 384), hairConfig.canvas_px)
        assertEquals(hairStyleKeys, hairConfig.styles.keys)
        assertEquals(baseKeys, hairConfig.bases.keys)

        for (styleKey in hairStyleKeys) {
            assertEquals(styleKey, V4HybridAvatarSupport.resolveHairStyleKey(" $styleKey "))
            val entry = hairConfig.styles.getValue(styleKey)
            when (styleKey) {
                "bald" -> {
                    assertEquals(false, entry.recolorable)
                    assertNull(entry.front)
                    assertNull(entry.back)
                }
                "hood" -> {
                    assertEquals(false, entry.recolorable)
                    assertNotNull(entry.front)
                    assertNotNull(entry.back)
                    assertNotNull(entry.under_front)
                    assertTrue(entry.under_front_recolorable)
                    assertEquals(3, entry.under_front_hair_y?.size)
                }
                else -> {
                    assertTrue("$styleKey must be recolorable", entry.recolorable)
                    assertNotNull("$styleKey front required", entry.front)
                    assertEquals("$styleKey hair_y", 3, entry.hair_y?.size)
                }
            }
        }
        assertNull(V4HybridAvatarSupport.resolveHairStyleKey("unknown_style"))
        assertNull(V4HybridAvatarSupport.resolveHairStyleKey(""))

        val hornedBases = setOf("dragonborn_male", "dragonborn_female", "tiefling_male", "tiefling_female")
        val beardedBases = setOf("dwarf_male", "gnome_male")
        val semiMonsterBases = setOf(
            "dragonborn_male", "dragonborn_female",
            "goliath_male", "goliath_female",
            "orc_male", "orc_female",
            "tiefling_male", "tiefling_female"
        )
        for ((baseKey, info) in hairConfig.bases) {
            assertFloatPair("$baseKey hair translate", info.hair_translate_px)
            assertFloatPair("$baseKey hair scale", info.hair_scale)
            assertTrue("$baseKey positive scale", info.hair_scale.all { it > 0f })
            assertEquals("$baseKey bald_uses_default_head", baseKey in semiMonsterBases, info.bald_uses_default_head)
            if (baseKey in hornedBases) {
                assertNotNull("$baseKey horns_front", info.horns_front)
                assertEquals("$baseKey hood_show_bangs", false, info.hood_show_bangs)
            } else {
                assertNull("$baseKey horns_front", info.horns_front)
                assertEquals("$baseKey hood_show_bangs", true, info.hood_show_bangs)
            }
            if (baseKey in beardedBases) {
                assertNotNull("$baseKey beard_front", info.beard_front)
                assertNotNull("$baseKey beard_front_mask", info.beard_front_mask)
            } else {
                assertNull("$baseKey beard_front", info.beard_front)
                assertNull("$baseKey beard_front_mask", info.beard_front_mask)
            }
        }
    }

    @Test
    fun stage5bCloakAndAccessoriesConfigValidate() {
        assertEquals("v4_hybrid_stage5b_0.1", accessoriesConfig.version)
        assertEquals(listOf(256, 384), accessoriesConfig.canvas_px)
        assertTrue("cloak must be recolorable", accessoriesConfig.cloak.recolorable)
        assertEquals(3, accessoriesConfig.cloak.cloak_y.size)
        assertEquals(accessoryKeys, accessoriesConfig.accessories.keys)
        assertEquals(baseKeys, accessoriesConfig.bases.keys)

        for (accKey in accessoryKeys) {
            assertEquals(accKey, V4HybridAvatarSupport.resolveAccessoryKey(" $accKey "))
            assertEquals(false, accessoriesConfig.accessories.getValue(accKey).recolorable)
        }
        assertNull(V4HybridAvatarSupport.resolveAccessoryKey("none"))
        assertNull(V4HybridAvatarSupport.resolveAccessoryKey("unknown_acc"))
        assertNull(V4HybridAvatarSupport.resolveAccessoryKey(""))

        assertNull(V4HybridColorizer.resolveCloakColorRgb("none"))
        assertNull(V4HybridColorizer.resolveCloakColorRgb(""))
        for (hex in listOf("#7A202A", "#224D3A", "#223D66", "#232226", "#9E7428", "#4D2B63")) {
            assertNotNull("Cloak color $hex must resolve", V4HybridColorizer.resolveCloakColorRgb(hex))
        }
        for (name in listOf("Crimson", "Forest", "Royal", "Shadow", "Gilded", "Arcane")) {
            assertNotNull("Cloak color $name must resolve", V4HybridColorizer.resolveCloakColorRgb(name))
        }

        for ((baseKey, entry) in accessoriesConfig.bases) {
            assertFloatPair("$baseKey acc head_translate", entry.head_translate_px)
            assertFloatPair("$baseKey acc head_scale", entry.head_scale)
            assertTrue("$baseKey acc head_scale positive", entry.head_scale.all { it > 0f })
            assertFloatPair("$baseKey acc collar_translate", entry.collar_translate_px)
            assertFloatPair("$baseKey acc collar_scale", entry.collar_scale)
            assertTrue("$baseKey acc collar_scale positive", entry.collar_scale.all { it > 0f })
            for ((ovKey, ov) in entry.accessory_overrides) {
                assertFloatPair("$baseKey/$ovKey ov translate", ov.translate_px)
                assertFloatPair("$baseKey/$ovKey ov scale", ov.scale)
                assertTrue("$baseKey/$ovKey ov scale positive", ov.scale.all { it > 0f })
            }
        }
    }

    private fun assertFloatPair(label: String, values: List<Float>) {
        assertEquals(label, 2, values.size)
        assertTrue(label, values.all { it.isFinite() })
    }
}
