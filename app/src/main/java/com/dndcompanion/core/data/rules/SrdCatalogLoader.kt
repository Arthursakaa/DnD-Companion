package com.dndcompanion.core.data.rules

import android.content.Context
import androidx.annotation.DrawableRes
import com.dndcompanion.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class SrdNamedEntry(
    val index: String = "",
    val name: String,
    val desc: List<String> = emptyList(),
)

@Serializable
data class SrdRefItem(
    val index: String = "",
    val name: String = "",
    val note: String? = null,
)

@Serializable
data class SrdSpecies(
    val index: String,
    val name: String,
    val size: String = "Medium",
    val speed: Int = 30,
    val subspecies: List<SrdRefItem> = emptyList(),
    val traits: List<SrdRefItem> = emptyList(),
)

@Serializable
data class SrdSubspecies(
    val index: String,
    val name: String,
    @SerialName("damage_type") val damageType: SrdRefItem? = null,
    val species: SrdRefItem = SrdRefItem(),
    val traits: List<SrdRefItem> = emptyList(),
)

@Serializable
data class SrdTrait(
    val index: String,
    val name: String,
    val description: String = "",
    val species: List<SrdRefItem> = emptyList(),
)

@Serializable
data class SrdPrimaryAbility(
    val desc: String = "",
)

@Serializable
data class SrdProficiencyOptionItem(
    val item: SrdRefItem? = null,
)

@Serializable
data class SrdProficiencyFrom(
    val options: List<SrdProficiencyOptionItem> = emptyList(),
)

@Serializable
data class SrdProficiencyChoice(
    val desc: String = "",
    val choose: Int = 0,
    val type: String = "",
    val from: SrdProficiencyFrom = SrdProficiencyFrom(),
)

@Serializable
data class SrdClassSpellcasting(
    val level: Int = 1,
    @SerialName("spellcasting_ability") val spellcastingAbility: SrdRefItem = SrdRefItem(),
)

@Serializable
data class SrdClass(
    val index: String,
    val name: String,
    @SerialName("hit_die") val hitDie: Int = 8,
    @SerialName("primary_ability") val primaryAbility: SrdPrimaryAbility = SrdPrimaryAbility(),
    @SerialName("saving_throws") val savingThrows: List<SrdRefItem> = emptyList(),
    val proficiencies: List<SrdRefItem> = emptyList(),
    @SerialName("proficiency_choices") val proficiencyChoices: List<SrdProficiencyChoice> = emptyList(),
    @SerialName("starting_equipment_options") val startingEquipmentOptions: List<SrdEquipmentOption> = emptyList(),
    val spellcasting: SrdClassSpellcasting? = null,
    val subclasses: List<SrdRefItem> = emptyList(),
)

@Serializable
data class SrdEquipmentOption(
    val desc: String = "",
)

@Serializable
data class SrdBackground(
    val index: String,
    val name: String,
    @SerialName("ability_scores") val abilityScores: List<SrdRefItem> = emptyList(),
    val feat: SrdRefItem? = null,
    val proficiencies: List<SrdRefItem> = emptyList(),
    @SerialName("equipment_options") val equipmentOptions: List<SrdEquipmentOption> = emptyList(),
)

@Serializable
data class SrdFeat(
    val index: String,
    val name: String,
    val type: String = "origin",
    val description: String = "",
)

@Serializable
data class SrdSkill(
    val index: String,
    val name: String,
    val description: String = "",
    @SerialName("ability_score") val abilityScore: SrdRefItem = SrdRefItem(),
)

@Serializable
data class SrdArmorClassSpec(
    val base: Int = 10,
    @SerialName("dex_bonus") val dexBonus: Boolean = true,
    @SerialName("max_bonus") val maxBonus: Int? = null,
)

@Serializable
data class SrdWeaponDamageSpec(
    @SerialName("damage_dice") val damageDice: String = "",
    @SerialName("damage_type") val damageType: SrdRefItem = SrdRefItem(),
)

@Serializable
data class SrdWeaponRangeSpec(
    val normal: Int = 5,
    val long: Int? = null,
)

@Serializable
data class SrdCostSpec(
    val quantity: Int = 0,
    val unit: String = "gp",
)

@Serializable
data class SrdEquipmentItem(
    val index: String,
    val name: String,
    @SerialName("equipment_categories") val equipmentCategories: List<SrdRefItem> = emptyList(),
    val cost: SrdCostSpec? = null,
    val weight: Double? = null,
    @SerialName("armor_class") val armorClass: SrdArmorClassSpec? = null,
    val damage: SrdWeaponDamageSpec? = null,
    val range: SrdWeaponRangeSpec? = null,
    val properties: List<SrdRefItem> = emptyList(),
    val mastery: SrdRefItem? = null,
    val description: String = "",
)

@Serializable
data class SrdSpell(
    val index: String,
    val name: String,
    val level: Int = 0,
    val school: SrdRefItem = SrdRefItem(),
    val classes: List<SrdRefItem> = emptyList(),
    @SerialName("casting_time") val castingTime: String = "",
    val ritual: Boolean = false,
    val range: String = "",
    val components: List<String> = emptyList(),
    val material: String? = null,
    val duration: String = "",
    val concentration: Boolean = false,
    val description: String = "",
    @SerialName("higher_level") val higherLevel: String? = null,
)

@Serializable
data class SrdFeature(
    val index: String,
    val name: String,
    @SerialName("class") val classRef: SrdRefItem = SrdRefItem(),
    val level: SrdRefItem = SrdRefItem(),
    val description: String = "",
)

@Serializable
data class SrdLevelSpellcasting(
    @SerialName("cantrips_known") val cantripsKnown: Int = 0,
    @SerialName("prepared_spells") val preparedSpells: Int = 0,
    @SerialName("spell_slots_level_1") val level1: Int = 0,
    @SerialName("spell_slots_level_2") val level2: Int = 0,
    @SerialName("spell_slots_level_3") val level3: Int = 0,
    @SerialName("spell_slots_level_4") val level4: Int = 0,
    @SerialName("spell_slots_level_5") val level5: Int = 0,
    @SerialName("spell_slots_level_6") val level6: Int = 0,
    @SerialName("spell_slots_level_7") val level7: Int = 0,
    @SerialName("spell_slots_level_8") val level8: Int = 0,
    @SerialName("spell_slots_level_9") val level9: Int = 0,
) {
    fun maxSlotLevel(): Int = when {
        level9 > 0 -> 9
        level8 > 0 -> 8
        level7 > 0 -> 7
        level6 > 0 -> 6
        level5 > 0 -> 5
        level4 > 0 -> 4
        level3 > 0 -> 3
        level2 > 0 -> 2
        level1 > 0 -> 1
        else -> 0
    }
}

@Serializable
data class SrdLevelEntry(
    val index: String,
    val name: String,
    val level: Int = 1,
    @SerialName("prof_bonus") val profBonus: Int = 2,
    val features: List<SrdRefItem> = emptyList(),
    val spellcasting: SrdLevelSpellcasting? = null,
    @SerialName("class") val classRef: SrdRefItem = SrdRefItem(),
)

/**
 * Maps SRD 5.2.1 Species, Classes, and Avatar Preset IDs to bundled Design v0.4 artwork.
 */
object SrdArtMapper {
    @DrawableRes
    fun speciesCardDrawable(speciesIndexOrName: String): Int = when (speciesIndexOrName.lowercase().trim()) {
        "dragonborn", "species_dragonborn_card" -> R.drawable.art_species_dragonborn_card
        "dwarf", "species_dwarf_card" -> R.drawable.art_species_dwarf_card
        "elf", "species_elf_card" -> R.drawable.art_species_elf_card
        "gnome", "species_gnome_card" -> R.drawable.art_species_gnome_card
        "goliath", "species_goliath_card" -> R.drawable.art_species_goliath_card
        "halfling", "species_halfling_card" -> R.drawable.art_species_halfling_card
        "human", "species_human_card" -> R.drawable.art_species_human_card
        "orc", "species_orc_card" -> R.drawable.art_species_orc_card
        "tiefling", "species_tiefling_card" -> R.drawable.art_species_tiefling_card
        else -> R.drawable.art_species_human_card
    }

    @DrawableRes
    fun classCardDrawable(classIndexOrName: String): Int = when (classIndexOrName.lowercase().trim()) {
        "barbarian", "class_barbarian_card" -> R.drawable.art_class_barbarian_card
        "bard", "class_bard_card" -> R.drawable.art_class_bard_card
        "cleric", "class_cleric_card" -> R.drawable.art_class_cleric_card
        "druid", "class_druid_card" -> R.drawable.art_class_druid_card
        "fighter", "class_fighter_card" -> R.drawable.art_class_fighter_card
        "monk", "class_monk_card" -> R.drawable.art_class_monk_card
        "paladin", "class_paladin_card" -> R.drawable.art_class_paladin_card
        "ranger", "class_ranger_card" -> R.drawable.art_class_ranger_card
        "rogue", "class_rogue_card" -> R.drawable.art_class_rogue_card
        "sorcerer", "class_sorcerer_card" -> R.drawable.art_class_sorcerer_card
        "warlock", "class_warlock_card" -> R.drawable.art_class_warlock_card
        "wizard", "class_wizard_card" -> R.drawable.art_class_wizard_card
        else -> R.drawable.art_class_fighter_card
    }

    @DrawableRes
    fun portraitForPreset(presetId: String, speciesFallback: String = "", classFallback: String = ""): Int {
        return when (presetId.lowercase().trim()) {
            "avatar_lyra_bust" -> R.drawable.art_avatar_lyra_bust
            "avatar_bram_bust" -> R.drawable.art_avatar_bram_bust
            "avatar_elowen_rogue_bust" -> R.drawable.art_avatar_elowen_rogue_bust
            "avatar_kaelen_paladin_bust" -> R.drawable.art_avatar_kaelen_paladin_bust
            "avatar_kaelith_tiefling_bust" -> R.drawable.art_avatar_kaelith_tiefling_bust
            "avatar_seraphina_bust" -> R.drawable.art_avatar_seraphina_bust
            else -> when {
                presetId.startsWith("class_") -> classCardDrawable(presetId)
                presetId.startsWith("species_") -> speciesCardDrawable(presetId)
                classFallback.isNotBlank() -> classCardDrawable(classFallback)
                speciesFallback.isNotBlank() -> speciesCardDrawable(speciesFallback)
                else -> R.drawable.art_species_human_card
            }
        }
    }

    @DrawableRes
    fun heroStageDrawable(presetId: String, speciesFallback: String = "", classFallback: String = "", isDark: Boolean = false): Int {
        return when (presetId.lowercase().trim()) {
            "avatar_lyra_bust" -> if (isDark) R.drawable.ui_stage_hero_lyra_dark else R.drawable.ui_stage_hero_lyra_vellum
            "avatar_bram_bust" -> if (isDark) R.drawable.ui_stage_hero_bram_dark else R.drawable.ui_stage_hero_bram_vellum
            "avatar_kaelith_tiefling_bust" -> if (isDark) R.drawable.ui_stage_hero_kaelith_dark else R.drawable.ui_stage_hero_kaelith_vellum
            else -> portraitForPreset(presetId, speciesFallback, classFallback)
        }
    }

    @DrawableRes
    fun stageBackdropDrawable(className: String, isDark: Boolean): Int {
        if (!isDark) return R.drawable.ui_stage_backdrop_woodland_vellum
        return when (className.lowercase().trim()) {
            "wizard", "warlock", "sorcerer", "bard" -> R.drawable.ui_stage_backdrop_arcane_dark
            "fighter", "paladin", "cleric", "barbarian" -> R.drawable.ui_stage_backdrop_citadel_dark
            else -> R.drawable.ui_stage_backdrop_woodland_dark
        }
    }

    @DrawableRes
    fun monsterPortraitDrawable(monsterName: String): Int? {
        val lower = monsterName.lowercase()
        return when {
            "goblin" in lower -> R.drawable.art_monster_goblin
            "wolf" in lower -> R.drawable.art_monster_dire_wolf
            "owlbear" in lower -> R.drawable.art_monster_owlbear
            "skeleton" in lower -> R.drawable.art_monster_skeleton_warrior
            "vampire" in lower -> R.drawable.art_monster_vampire_spawn
            else -> null
        }
    }

    fun classGearSockets(className: String): List<Pair<String, Int>> {
        return when (className.lowercase().trim()) {
            "fighter", "paladin", "barbarian" -> listOf(
                "Greatsword" to R.drawable.art_gear_greatsword,
                "Shield" to R.drawable.art_gear_heater_shield,
                "Armor" to R.drawable.art_gear_leather_armor,
                "Potion" to R.drawable.art_gear_healing_potion,
            )
            "wizard", "sorcerer", "warlock", "cleric", "druid", "bard" -> listOf(
                "Spellbook" to R.drawable.art_gear_spellbook,
                "Dagger" to R.drawable.art_gear_dagger,
                "Potion" to R.drawable.art_gear_healing_potion,
                "Cloak" to R.drawable.art_gear_cloak,
            )
            else -> listOf(
                "Longbow" to R.drawable.art_gear_longbow,
                "Dagger" to R.drawable.art_gear_dagger,
                "Armor" to R.drawable.art_gear_leather_armor,
                "Cloak" to R.drawable.art_gear_cloak,
            )
        }
    }

    @DrawableRes
    fun campaignBannerDrawable(campaignName: String, campaignId: Long, isDark: Boolean): Int {
        val lower = campaignName.lowercase()
        return when {
            "strahd" in lower || "curse" in lower -> if (isDark) R.drawable.ui_banner_campaign_strahd else R.drawable.ui_banner_campaign_vellum
            "storm" in lower -> if (isDark) R.drawable.ui_banner_campaign_stormking_dark else R.drawable.ui_banner_campaign_stormking_vellum
            "icewind" in lower || "rime" in lower -> if (isDark) R.drawable.ui_banner_campaign_icewind_dark else R.drawable.ui_banner_campaign_icewind_vellum
            "phandelver" in lower || "mine" in lower -> if (isDark) R.drawable.ui_banner_campaign_phandelver_dark else R.drawable.ui_banner_campaign_phandelver_vellum
            else -> when ((campaignId % 4).toInt()) {
                0 -> if (isDark) R.drawable.ui_banner_campaign_strahd else R.drawable.ui_banner_campaign_vellum
                1 -> if (isDark) R.drawable.ui_banner_campaign_stormking_dark else R.drawable.ui_banner_campaign_stormking_vellum
                2 -> if (isDark) R.drawable.ui_banner_campaign_icewind_dark else R.drawable.ui_banner_campaign_icewind_vellum
                else -> if (isDark) R.drawable.ui_banner_campaign_phandelver_dark else R.drawable.ui_banner_campaign_phandelver_vellum
            }
        }
    }

    @DrawableRes
    fun conditionIconDrawable(name: String, categoryName: String = "STANDARD"): Int {
        if (categoryName.equals("COSMETIC", ignoreCase = true)) return R.drawable.ic_gi_sparkles
        if (categoryName.equals("CUSTOM", ignoreCase = true)) return R.drawable.ic_gi_magic_swirl
        return when (name.lowercase().trim()) {
            "blinded" -> R.drawable.ic_gi_blindfold
            "charmed" -> R.drawable.ic_gi_chained_heart
            "deafened" -> R.drawable.ic_gi_sound_off
            "exhaustion" -> R.drawable.ic_gi_tired_eye
            "frightened" -> R.drawable.ic_gi_ghost
            "grappled" -> R.drawable.ic_gi_grab
            "incapacitated" -> R.drawable.ic_gi_knockout
            "invisible" -> R.drawable.ic_gi_invisible
            "paralyzed" -> R.drawable.ic_gi_lightning_trio
            "petrified" -> R.drawable.ic_gi_stone_bust
            "poisoned" -> R.drawable.ic_gi_poison_bottle
            "prone" -> R.drawable.ic_gi_boots
            "restrained" -> R.drawable.ic_gi_spider_web
            "stunned" -> R.drawable.ic_gi_stun_grenade
            "unconscious" -> R.drawable.ic_gi_coma
            else -> R.drawable.ic_gi_shield
        }
    }
}

/**
 * Read-only SRD 5.2.1 (D&D 5e 2024, CC BY 4.0) asset catalog loader.
 * Keeps rules data cleanly decoupled from application logic (AGENTS.md §6).
 */
class SrdCatalogLoader(private val context: Context) {
    private val json = Json { ignoreUnknownKeys = true }

    private var cachedConditions: List<SrdNamedEntry>? = null
    private var cachedSpecies: List<SrdSpecies>? = null
    private var cachedSubspecies: List<SrdSubspecies>? = null
    private var cachedTraits: List<SrdTrait>? = null
    private var cachedClasses: List<SrdClass>? = null
    private var cachedBackgrounds: List<SrdBackground>? = null
    private var cachedFeats: List<SrdFeat>? = null
    private var cachedSkills: List<SrdSkill>? = null
    private var cachedEquipment: List<SrdEquipmentItem>? = null
    private var cachedSpells: List<SrdSpell>? = null
    private var cachedFeatures: List<SrdFeature>? = null
    private var cachedLevels: List<SrdLevelEntry>? = null
    private var cachedAlignments: List<SrdRefItem>? = null

    suspend fun loadConditions(): List<SrdNamedEntry> =
        cachedConditions ?: loadTypedList<SrdNamedEntry>("srd/5e-SRD-Conditions.json").also { cachedConditions = it }

    suspend fun loadSpecies(): List<SrdSpecies> =
        cachedSpecies ?: loadTypedList<SrdSpecies>("srd/5e-SRD-Species.json").also { cachedSpecies = it }

    suspend fun loadSubspecies(): List<SrdSubspecies> =
        cachedSubspecies ?: loadTypedList<SrdSubspecies>("srd/5e-SRD-Subspecies.json").also { cachedSubspecies = it }

    suspend fun loadTraits(): List<SrdTrait> =
        cachedTraits ?: loadTypedList<SrdTrait>("srd/5e-SRD-Traits.json").also { cachedTraits = it }

    suspend fun loadClasses(): List<SrdClass> =
        cachedClasses ?: loadTypedList<SrdClass>("srd/5e-SRD-Classes.json").also { cachedClasses = it }

    suspend fun loadBackgrounds(): List<SrdBackground> =
        cachedBackgrounds ?: Dnd2024BackgroundCatalog
            .mergeWithSrd(loadTypedList<SrdBackground>("srd/5e-SRD-Backgrounds.json"))
            .also { cachedBackgrounds = it }

    suspend fun loadFeats(): List<SrdFeat> =
        cachedFeats ?: loadTypedList<SrdFeat>("srd/5e-SRD-Feats.json").also { cachedFeats = it }

    suspend fun loadSkills(): List<SrdSkill> =
        cachedSkills ?: loadTypedList<SrdSkill>("srd/5e-SRD-Skills.json").also { cachedSkills = it }

    suspend fun loadEquipment(): List<SrdEquipmentItem> =
        cachedEquipment ?: loadTypedList<SrdEquipmentItem>("srd/5e-SRD-Equipment.json").also { cachedEquipment = it }

    suspend fun loadSpells(): List<SrdSpell> =
        cachedSpells ?: loadTypedList<SrdSpell>("srd/5e-SRD-Spells.json").also { cachedSpells = it }

    suspend fun loadFeatures(): List<SrdFeature> =
        cachedFeatures ?: loadTypedList<SrdFeature>("srd/5e-SRD-Features.json").also { cachedFeatures = it }

    suspend fun loadLevels(): List<SrdLevelEntry> =
        cachedLevels ?: loadTypedList<SrdLevelEntry>("srd/5e-SRD-Levels.json").also { cachedLevels = it }

    suspend fun loadAlignments(): List<SrdRefItem> =
        cachedAlignments ?: loadTypedList<SrdRefItem>("srd/5e-SRD-Alignments.json").also { cachedAlignments = it }

    private suspend inline fun <reified T> loadTypedList(assetPath: String): List<T> =
        withContext(Dispatchers.IO) {
            runCatching {
                context.assets.open(assetPath).bufferedReader().use { reader ->
                    json.decodeFromString<List<T>>(reader.readText())
                }
            }.getOrDefault(emptyList())
        }
}
