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
data class SrdSpecies(
    val index: String,
    val name: String,
    val size: String = "Medium",
    val speed: Int = 30,
)

@Serializable
data class SrdPrimaryAbility(
    val desc: String = "",
)

@Serializable
data class SrdClass(
    val index: String,
    val name: String,
    @SerialName("hit_die") val hitDie: Int = 8,
    @SerialName("primary_ability") val primaryAbility: SrdPrimaryAbility = SrdPrimaryAbility(),
)

@Serializable
data class SrdRefItem(
    val index: String = "",
    val name: String = "",
    val note: String? = null,
)

@Serializable
data class SrdEquipmentOption(
    val desc: String = "",
)

@Serializable
data class SrdBackground(
    val index: String,
    val name: String,
    val feat: SrdRefItem? = null,
    val proficiencies: List<SrdRefItem> = emptyList(),
    @SerialName("equipment_options") val equipmentOptions: List<SrdEquipmentOption> = emptyList(),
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
}

/**
 * Read-only SRD 5.2.1 (D&D 5e 2024, CC BY 4.0) asset catalog loader.
 * Keeps rules data cleanly decoupled from application logic (AGENTS.md §6).
 */
class SrdCatalogLoader(private val context: Context) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun loadConditions(): List<SrdNamedEntry> = loadTypedList("srd/5e-SRD-Conditions.json")

    suspend fun loadSpecies(): List<SrdSpecies> = loadTypedList("srd/5e-SRD-Species.json")

    suspend fun loadClasses(): List<SrdClass> = loadTypedList("srd/5e-SRD-Classes.json")

    suspend fun loadBackgrounds(): List<SrdBackground> = loadTypedList("srd/5e-SRD-Backgrounds.json")

    private suspend inline fun <reified T> loadTypedList(assetPath: String): List<T> =
        withContext(Dispatchers.IO) {
            runCatching {
                context.assets.open(assetPath).bufferedReader().use { reader ->
                    json.decodeFromString<List<T>>(reader.readText())
                }
            }.getOrDefault(emptyList())
        }
}
