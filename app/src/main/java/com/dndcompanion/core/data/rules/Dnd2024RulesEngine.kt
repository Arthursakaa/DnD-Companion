package com.dndcompanion.core.data.rules

import com.dndcompanion.core.model.EquipmentEntry
import com.dndcompanion.core.model.abilityModifier
import kotlin.math.min

data class AcCalculationResult(
    val totalAc: Int,
    val formula: String,
)

data class LevelGatedTrait(
    val name: String,
    val unlockLevel: Int,
    val description: String,
)

enum class RpgItemCategory(val label: String, val shortLabel: String) {
    WEAPON("Weapons", "Weapons"),
    ARMOR("Armor & Shields", "Armor"),
    CONSUMABLE("Potions & Consumables", "Potions"),
    FOCUS_TOOL("Focus & Tools", "Tools"),
    ADVENTURING_GEAR("Adventuring Gear", "Gear"),
}

data class GameAbilityGuide(
    val actionTag: String,
    val quickSummary: String,
    val highlights: List<String>,
    val fullRules: String,
)

/**
 * Pure D&D 5e (2024 / SRD 5.2.1) character mechanics & lore helper.
 * Grounded in the official CC-BY-4.0 SRD 5.2.1 datasets bundled in assets/srd/.
 */
object Dnd2024RulesEngine {

    val DEFAULT_STANDARD_ARRAY = listOf(15, 14, 13, 12, 10, 8)

    fun standardArrayPriorityForClass(className: String): List<String> = when (className.lowercase().trim()) {
        "barbarian" -> listOf("STR", "CON", "DEX", "WIS", "CHA", "INT")
        "bard" -> listOf("CHA", "DEX", "CON", "WIS", "INT", "STR")
        "cleric" -> listOf("WIS", "CON", "STR", "DEX", "CHA", "INT")
        "druid" -> listOf("WIS", "CON", "DEX", "INT", "CHA", "STR")
        "fighter" -> listOf("STR", "CON", "DEX", "WIS", "CHA", "INT")
        "monk" -> listOf("DEX", "WIS", "CON", "STR", "INT", "CHA")
        "paladin" -> listOf("STR", "CHA", "CON", "WIS", "DEX", "INT")
        "ranger" -> listOf("DEX", "WIS", "CON", "INT", "STR", "CHA")
        "rogue" -> listOf("DEX", "CON", "INT", "WIS", "CHA", "STR")
        "sorcerer" -> listOf("CHA", "CON", "DEX", "WIS", "INT", "STR")
        "warlock" -> listOf("CHA", "CON", "DEX", "WIS", "INT", "STR")
        "wizard" -> listOf("INT", "CON", "DEX", "WIS", "CHA", "STR")
        else -> listOf("STR", "DEX", "CON", "INT", "WIS", "CHA")
    }

    fun recommendedStandardArrayMap(className: String): Map<String, Int> {
        val priority = standardArrayPriorityForClass(className)
        return priority.mapIndexed { idx, ability -> ability to DEFAULT_STANDARD_ARRAY[idx] }.toMap()
    }

    fun backgroundLoreSummary(backgroundName: String): String = when (backgroundName.lowercase().trim()) {
        "acolyte" -> "Devoted servant of a temple or sacred order. Trained in Insight & Religion, gifted with Magic Initiate (Cleric)."
        "criminal" -> "Veteran of back-alley syndicates, smugglers, or thieves' guilds. Trained in Stealth & Sleight of Hand, always ready with Alert."
        "sage" -> "Scholar of forgotten tomes, arcane mysteries, and ancient history. Trained in Arcana & History, armed with Magic Initiate (Wizard)."
        "soldier" -> "Battle-hardened guard, mercenary, or vanguard. Trained in Athletics & Intimidation, striking harder with Savage Attacker."
        else -> "Origin background granting ability bonuses, two skill proficiencies, a tool proficiency, and a Level 1 Origin Feat."
    }

    fun backgroundSkillProficiencies(background: SrdBackground): List<String> =
        background.proficiencies
            .filter { it.index.startsWith("skill-") }
            .map { it.name.removePrefix("Skill: ").trim() }

    fun backgroundToolProficiencies(background: SrdBackground): List<String> =
        background.proficiencies
            .filter { it.index.startsWith("tool-") }
            .map { it.name.removePrefix("Tool: ").trim() }

    fun classSkillOptions(srdClass: SrdClass): Pair<Int, List<String>> {
        val choice = srdClass.proficiencyChoices.firstOrNull { ch ->
            ch.from.options.any { it.item?.index?.startsWith("skill-") == true }
        } ?: return 0 to emptyList()
        val skills = choice.from.options.mapNotNull { opt ->
            opt.item?.name?.removePrefix("Skill: ")?.trim()?.takeIf { it.isNotBlank() }
        }
        return choice.choose to skills
    }

    fun startingEquipmentFor(
        className: String,
        backgroundName: String,
    ): List<EquipmentEntry> {
        val classGear = when (className.lowercase().trim()) {
            "barbarian" -> listOf(
                EquipmentEntry("Greataxe", 1, "Weapon", "1d12 Slashing · Heavy, Two-Handed, Cleave"),
                EquipmentEntry("Handaxe", 4, "Weapon", "1d6 Slashing · Light, Thrown (20/60)"),
                EquipmentEntry("Explorer's Pack", 1, "Gear", "Travel rations, rope, bedroll & torches"),
            )
            "bard" -> listOf(
                EquipmentEntry("Leather Armor", 1, "Armor", "Light Armor · AC 11 + DEX mod"),
                EquipmentEntry("Dagger", 2, "Weapon", "1d4 Piercing · Finesse, Light, Thrown (20/60)"),
                EquipmentEntry("Lute", 1, "Focus", "Musical Instrument Spellcasting Focus"),
                EquipmentEntry("Entertainer's Pack", 1, "Gear", "Costumes, disguises & travel gear"),
            )
            "cleric" -> listOf(
                EquipmentEntry("Chain Shirt", 1, "Armor", "Medium Armor · AC 13 + DEX mod (max 2)"),
                EquipmentEntry("Shield", 1, "Shield", "+2 AC while wielded"),
                EquipmentEntry("Mace", 1, "Weapon", "1d6 Bludgeoning · Sap"),
                EquipmentEntry("Holy Symbol", 1, "Focus", "Sacred focus for Cleric spells"),
                EquipmentEntry("Priest's Pack", 1, "Gear", "Censer, incense, vestments & rations"),
            )
            "druid" -> listOf(
                EquipmentEntry("Leather Armor", 1, "Armor", "Light Armor · AC 11 + DEX mod"),
                EquipmentEntry("Shield", 1, "Shield", "+2 AC while wielded"),
                EquipmentEntry("Quarterstaff", 1, "Weapon", "1d6 Bludgeoning (Versatile 1d8) · Druidic Focus"),
                EquipmentEntry("Sickle", 1, "Weapon", "1d4 Slashing · Light, Nick"),
                EquipmentEntry("Herbalism Kit", 1, "Tool", "Used to craft Antitoxin & Healing Potions"),
            )
            "fighter" -> listOf(
                EquipmentEntry("Chain Mail", 1, "Armor", "Heavy Armor · AC 16 (No DEX mod)"),
                EquipmentEntry("Greatsword", 1, "Weapon", "2d6 Slashing · Heavy, Two-Handed, Graze"),
                EquipmentEntry("Flail", 1, "Weapon", "1d8 Bludgeoning · Sap"),
                EquipmentEntry("Javelin", 8, "Weapon", "1d6 Piercing · Thrown (30/120), Slow"),
                EquipmentEntry("Dungeoneer's Pack", 1, "Gear", "Crowbar, hammer, pitons & torches"),
            )
            "monk" -> listOf(
                EquipmentEntry("Spear", 1, "Weapon", "1d6 Piercing (Versatile 1d8) · Thrown (20/60)"),
                EquipmentEntry("Dagger", 5, "Weapon", "1d4 Piercing · Finesse, Light, Thrown"),
                EquipmentEntry("Explorer's Pack", 1, "Gear", "Travel rations, rope & waterskin"),
            )
            "paladin" -> listOf(
                EquipmentEntry("Chain Mail", 1, "Armor", "Heavy Armor · AC 16"),
                EquipmentEntry("Shield", 1, "Shield", "+2 AC while wielded"),
                EquipmentEntry("Longsword", 1, "Weapon", "1d8 Slashing (Versatile 1d10) · Sap"),
                EquipmentEntry("Javelin", 6, "Weapon", "1d6 Piercing · Thrown (30/120), Slow"),
                EquipmentEntry("Holy Symbol", 1, "Focus", "Oath emblem & Spellcasting Focus"),
            )
            "ranger" -> listOf(
                EquipmentEntry("Studded Leather Armor", 1, "Armor", "Light Armor · AC 12 + DEX mod"),
                EquipmentEntry("Longbow", 1, "Weapon", "1d8 Piercing · Range 150/600, Slow"),
                EquipmentEntry("Shortsword", 1, "Weapon", "1d6 Piercing · Finesse, Light, Vex"),
                EquipmentEntry("Scimitar", 1, "Weapon", "1d6 Slashing · Finesse, Light, Nick"),
                EquipmentEntry("Arrows", 20, "Ammunition", "Quiver of 20 arrows"),
            )
            "rogue" -> listOf(
                EquipmentEntry("Leather Armor", 1, "Armor", "Light Armor · AC 11 + DEX mod"),
                EquipmentEntry("Shortsword", 1, "Weapon", "1d6 Piercing · Finesse, Light, Vex"),
                EquipmentEntry("Shortbow", 1, "Weapon", "1d6 Piercing · Range 80/320, Vex"),
                EquipmentEntry("Dagger", 2, "Weapon", "1d4 Piercing · Finesse, Light, Thrown"),
                EquipmentEntry("Thieves' Tools", 1, "Tool", "Pick locks & disarm traps"),
            )
            "sorcerer" -> listOf(
                EquipmentEntry("Spear", 1, "Weapon", "1d6 Piercing (Versatile 1d8)"),
                EquipmentEntry("Dagger", 2, "Weapon", "1d4 Piercing · Finesse, Light, Thrown"),
                EquipmentEntry("Arcane Focus (Crystal)", 1, "Focus", "Innate arcane conduit"),
                EquipmentEntry("Dungeoneer's Pack", 1, "Gear", "Travel & delve essentials"),
            )
            "warlock" -> listOf(
                EquipmentEntry("Arcane Focus (Staff)", 1, "Focus", "Main Hand · Pact focus for Warlock spells"),
                EquipmentEntry("Dagger", 1, "Weapon", "Sub Weapon · 1d4 Piercing · Finesse, Light"),
                EquipmentEntry("Leather Armor", 1, "Armor", "Light Armor · AC 11 + DEX mod"),
                EquipmentEntry("Scholar's Pack", 1, "Gear", "Tome, ink, parchment & travel supplies"),
            )
            "wizard" -> listOf(
                EquipmentEntry("Spellbook", 1, "Focus", "Contains prepared Wizard spells"),
                EquipmentEntry("Quarterstaff", 1, "Weapon", "1d6 Bludgeoning (Versatile 1d8) · Arcane Focus"),
                EquipmentEntry("Dagger", 2, "Weapon", "1d4 Piercing · Finesse, Light"),
                EquipmentEntry("Scholar's Pack", 1, "Gear", "Research tome, ink, parchment"),
            )
            else -> listOf(EquipmentEntry("Explorer's Pack", 1, "Gear"))
        }

        val bgGear = when (backgroundName.lowercase().trim()) {
            "acolyte" -> listOf(
                EquipmentEntry("Calligrapher's Supplies", 1, "Tool", "Acolyte Origin Tool"),
                EquipmentEntry("Book of Prayers", 1, "Gear", "Acolyte Origin Gear"),
            )
            "criminal" -> listOf(
                EquipmentEntry("Thieves' Tools", 1, "Tool", "Criminal Origin Tool"),
                EquipmentEntry("Crowbar", 1, "Gear", "Grants advantage on leverage checks"),
            )
            "sage" -> listOf(
                EquipmentEntry("Calligrapher's Supplies", 1, "Tool", "Sage Origin Tool"),
                EquipmentEntry("Book of History", 1, "Gear", "Sage Origin Research Tome"),
            )
            "soldier" -> listOf(
                EquipmentEntry("Gaming Set", 1, "Tool", "Soldier Origin Tool"),
                EquipmentEntry("Healer's Kit", 1, "Gear", "10 uses · Stabilize dying allies"),
            )
            else -> emptyList()
        }

        val merged = linkedMapOf<String, EquipmentEntry>()
        (classGear + bgGear).forEach { entry ->
            val key = entry.name.lowercase()
            val existing = merged[key]
            if (existing == null) {
                merged[key] = entry
            } else {
                merged[key] = existing.copy(quantity = existing.quantity + entry.quantity)
            }
        }
        return merged.values.toList()
    }

    /**
     * Calculates D&D 5e (2024) Armor Class using equipped armor, shield, and class Unarmored Defense.
     */
    fun calculateArmorClass(
        className: String,
        dexterity: Int,
        constitution: Int,
        wisdom: Int,
        equipment: List<EquipmentEntry>,
        srdEquipment: List<SrdEquipmentItem> = emptyList(),
    ): AcCalculationResult {
        val dexMod = abilityModifier(dexterity)
        val conMod = abilityModifier(constitution)
        val wisMod = abilityModifier(wisdom)
        val hasShield = equipment.any { it.name.contains("shield", ignoreCase = true) }
        val shieldBonus = if (hasShield) 2 else 0

        val armorLookup = srdEquipment
            .filter { it.armorClass != null && !it.equipmentCategories.any { c -> c.index == "shields" } }
            .associateBy { it.name.lowercase() }

        var bestArmorName: String? = null
        var bestArmorBaseAc = -1

        equipment.forEach { entry ->
            val key = entry.name.lowercase().trim()
            val spec = armorLookup[key]?.armorClass ?: fallbackArmorSpec(key)
            if (spec != null) {
                val dexPart = if (!spec.dexBonus) 0 else spec.maxBonus?.let { min(dexMod, it) } ?: dexMod
                val candidate = spec.base + dexPart
                if (candidate > bestArmorBaseAc) {
                    bestArmorBaseAc = candidate
                    bestArmorName = entry.name
                }
            }
        }

        val cls = className.lowercase().trim()
        val unarmoredAc = when (cls) {
            "barbarian" -> (10 + dexMod + conMod) to "Unarmored Defense (10 + DEX + CON)"
            "monk" -> (10 + dexMod + wisMod) to "Unarmored Defense (10 + DEX + WIS)"
            else -> (10 + dexMod) to "Unarmored (10 + DEX)"
        }

        // Monk Unarmored Defense requires no shield; Barbarian allows a shield
        val effectiveUnarmoredTotal = if (cls == "monk") unarmoredAc.first else unarmoredAc.first + shieldBonus

        return if (bestArmorBaseAc >= 0 && bestArmorBaseAc + shieldBonus >= effectiveUnarmoredTotal) {
            val total = bestArmorBaseAc + shieldBonus
            val desc = if (hasShield) "$bestArmorName ($bestArmorBaseAc) + Shield (+2)" else "$bestArmorName ($total)"
            AcCalculationResult(totalAc = total, formula = desc)
        } else {
            val desc = if (hasShield && cls != "monk") "${unarmoredAc.second} + Shield (+2)" else unarmoredAc.second
            AcCalculationResult(totalAc = effectiveUnarmoredTotal, formula = desc)
        }
    }

    private fun fallbackArmorSpec(lowerName: String): SrdArmorClassSpec? = when {
        "plate armor" in lowerName && "half" !in lowerName -> SrdArmorClassSpec(18, false, 0)
        "splint" in lowerName -> SrdArmorClassSpec(17, false, 0)
        "chain mail" in lowerName -> SrdArmorClassSpec(16, false, 0)
        "half plate" in lowerName -> SrdArmorClassSpec(15, true, 2)
        "breastplate" in lowerName -> SrdArmorClassSpec(14, true, 2)
        "scale mail" in lowerName -> SrdArmorClassSpec(14, true, 2)
        "ring mail" in lowerName -> SrdArmorClassSpec(14, false, 0)
        "chain shirt" in lowerName -> SrdArmorClassSpec(13, true, 2)
        "hide" in lowerName -> SrdArmorClassSpec(12, true, 2)
        "studded leather" in lowerName -> SrdArmorClassSpec(12, true, null)
        "leather" in lowerName -> SrdArmorClassSpec(11, true, null)
        "padded" in lowerName -> SrdArmorClassSpec(11, true, null)
        else -> null
    }

    fun effectiveSpeedFt(speciesName: String, subspeciesName: String, baseSpeciesSpeed: Int): Int {
        return if (subspeciesName.contains("Wood Elf", ignoreCase = true)) {
            35
        } else if (speciesName.equals("Goliath", ignoreCase = true)) {
            35
        } else {
            baseSpeciesSpeed.coerceAtLeast(25)
        }
    }

    fun spellcastingAbilityForClass(className: String): String = when (className.lowercase().trim()) {
        "wizard" -> "INT"
        "cleric", "druid", "ranger" -> "WIS"
        "bard", "paladin", "sorcerer", "warlock" -> "CHA"
        else -> ""
    }

    fun hasDwarvenToughness(speciesName: String): Boolean =
        speciesName.equals("Dwarf", ignoreCase = true)

    fun isElfHighOrWoodOrDrow(speciesName: String): Boolean =
        speciesName.equals("Elf", ignoreCase = true)

    /**
     * Returns D&D 5e (2024) Species Traits with explicit unlock levels (Lv 1, Lv 3, Lv 5)
     * so racial progression unlocks cleanly as the DM levels up the character.
     */
    fun speciesFeaturesWithLevels(
        speciesName: String,
        subspeciesName: String,
        srdSpecies: List<SrdSpecies>,
        srdTraits: List<SrdTrait>,
    ): List<LevelGatedTrait> {
        val sp = srdSpecies.firstOrNull { it.name.equals(speciesName, ignoreCase = true) }
        val traitIds = sp?.traits?.map { it.index }?.toSet().orEmpty()
        val matched = srdTraits.filter { it.index in traitIds }

        val baseList = matched.map { tr ->
            val lower = tr.name.lowercase()
            val unlockLv = when {
                "draconic flight" in lower -> 5
                "large form" in lower -> 5
                else -> 1
            }
            LevelGatedTrait(
                name = tr.name,
                unlockLevel = unlockLv,
                description = tr.description.ifBlank { "Species trait from SRD 5.2.1." },
            )
        }.toMutableList()

        // Ensure signature D&D 2024 Level 3 & Level 5 racial milestones are represented clearly
        val spLower = speciesName.lowercase().trim()
        if (spLower == "dragonborn" && baseList.none { it.name.contains("Flight", ignoreCase = true) }) {
            baseList.add(
                LevelGatedTrait(
                    name = "Draconic Flight",
                    unlockLevel = 5,
                    description = "At Level 5, as a Bonus Action you sprout spectral wings for 10 minutes, gaining a Fly Speed equal to your Speed (once per Long Rest).",
                ),
            )
        }
        if (spLower == "goliath" && baseList.none { it.name.contains("Large Form", ignoreCase = true) }) {
            baseList.add(
                LevelGatedTrait(
                    name = "Large Form",
                    unlockLevel = 5,
                    description = "At Level 5, as a Bonus Action you become Large for 10 minutes, gaining Advantage on Strength checks and +10 ft Speed (once per Long Rest).",
                ),
            )
        }
        if (spLower == "elf") {
            baseList.add(
                LevelGatedTrait(
                    name = "${subspeciesName.ifBlank { "Elven" }} Lineage Spell (Lv 1)",
                    unlockLevel = 3,
                    description = "At Level 3, you unlock your Elven Lineage Level 1 spell (Detect Magic / Longstrider / Faerie Fire) and can cast it once per Long Rest without a spell slot.",
                ),
            )
            baseList.add(
                LevelGatedTrait(
                    name = "${subspeciesName.ifBlank { "Elven" }} Lineage Spell (Lv 2)",
                    unlockLevel = 5,
                    description = "At Level 5, you unlock your Elven Lineage Level 2 spell (Misty Step / Pass without Trace / Darkness) once per Long Rest without a spell slot.",
                ),
            )
        }
        if (spLower == "tiefling") {
            baseList.add(
                LevelGatedTrait(
                    name = "${subspeciesName.ifBlank { "Fiendish" }} Legacy Spell (Lv 1)",
                    unlockLevel = 3,
                    description = "At Level 3, you unlock your Fiendish Legacy Level 1 spell and can cast it once per Long Rest without expending a spell slot.",
                ),
            )
            baseList.add(
                LevelGatedTrait(
                    name = "${subspeciesName.ifBlank { "Fiendish" }} Legacy Spell (Lv 2)",
                    unlockLevel = 5,
                    description = "At Level 5, you unlock your Fiendish Legacy Level 2 spell once per Long Rest without expending a spell slot.",
                ),
            )
        }

        return baseList.sortedWith(compareBy<LevelGatedTrait> { it.unlockLevel }.thenBy { it.name })
    }

    /**
     * Classifies any SRD 5.2.1 equipment or custom hero inventory item into 5 clean RPG categories.
     */
    fun categorizeEquipment(
        name: String,
        rawCategory: String = "",
        srdItem: SrdEquipmentItem? = null,
    ): RpgItemCategory {
        val n = name.lowercase().trim()
        val c = rawCategory.lowercase().trim()
        val srdCats = srdItem?.equipmentCategories?.map { "${it.index} ${it.name}".lowercase() }.orEmpty()
        val allCats = (srdCats + c).joinToString(" ")

        return when {
            srdItem?.armorClass != null ||
                "armor" in allCats || "shield" in allCats ||
                "mail" in n || "armor" in n || "shield" in n || "breastplate" in n || "plate" in n || "leather" in n ->
                RpgItemCategory.ARMOR

            srdItem?.damage != null ||
                "weapon" in allCats || "ammunition" in allCats ||
                "sword" in n || "dagger" in n || "bow" in n || "crossbow" in n || "axe" in n || "mace" in n ||
                "hammer" in n || "spear" in n || "quarterstaff" in n || "rapier" in n || "scimitar" in n ||
                "sickle" in n || "club" in n || "flail" in n || "halberd" in n || "javelin" in n || "lance" in n ->
                RpgItemCategory.WEAPON

            "potion" in allCats || "potion" in n || "antitoxin" in n || "elixir" in n || "ration" in n ||
                "alchemist" in n || "holy water" in n || "acid" in n || "oil" in n || "poison" in n || "healer's kit" in n ->
                RpgItemCategory.CONSUMABLE

            "tool" in allCats || "focus" in allCats || "foci" in allCats || "symbol" in allCats || "instrument" in allCats ||
                "kit" in n || "tools" in n || "focus" in n || "symbol" in n || "spellbook" in n || "wand" in n ||
                "staff" in n || "lute" in n || "flute" in n || "drum" in n ->
                RpgItemCategory.FOCUS_TOOL

            else -> RpgItemCategory.ADVENTURING_GEAR
        }
    }

    /**
     * Accurately parses SRD 5.2.1 feature level strings like "Warlock 20", "Fighter 5", or "1".
     */
    fun parseFeatureLevel(levelName: String): Int =
        Regex("\\d+").find(levelName)?.value?.toIntOrNull() ?: 1

    fun isTwoHandedWeapon(itemName: String): Boolean {
        val n = itemName.lowercase().trim()
        return "greatsword" in n || "greataxe" in n || "longbow" in n || "shortbow" in n ||
            "crossbow" in n || "halberd" in n || "pike" in n || "glaive" in n || "maul" in n
    }

    /**
     * Concise, game-ready English descriptions for D&D packs, kits, tools & consumables.
     */
    fun friendlyItemExplanation(itemName: String): String {
        val n = itemName.lowercase().trim()
        return when {
            "explorer's pack" in n -> "Travel kit: backpack, bedroll, 10 torches, 10 days of rations, waterskin, and 50 ft. rope."
            "dungeoneer's pack" in n -> "Delving kit: crowbar, hammer, pitons, 10 torches, rations, waterskin, and 50 ft. rope."
            "burglar's pack" in n -> "Infiltration kit: ball bearings, bell, candles, crowbar, hooded lantern, and rope."
            "priest's pack" in n -> "Sacred kit: backpack, blanket, 10 candles, tinderbox, incense, vestments, and rations."
            "scholar's pack" in n -> "Research kit: notebook, ink, quill pen, 10 sheets of parchment, and blotting sand."
            "entertainer's pack" in n -> "Performer kit: costumes, 5 candles, disguise supplies, and travel rations."
            "thieves' tools" in n -> "Lockpicks, small mirror, shears, and pliers used to pick locks and disarm traps."
            "herbalism kit" in n -> "Botanical tools used to craft Potions of Healing and Antitoxin."
            "healer's kit" in n -> "Bandages and salves (10 uses) to stabilize a dying ally (0 HP) without a check."
            "holy symbol" in n -> "Sacred focus used by Clerics and Paladins to channel divine spells."
            "arcane focus" in n -> "Arcane conduit used by Wizards, Sorcerers, and Warlocks to cast spells."
            "potion of healing" in n || "healing potion" in n -> "Restores 2d4 + 2 HP when consumed. Tap 'Use' to drink."
            "antitoxin" in n -> "Grants Advantage on Saving Throws against Poison for 1 hour."
            "ration" in n -> "Dry travel food for 1 day. Tap 'Use' when consumed."
            else -> ""
        }
    }

    /**
     * Converts dense SRD 5.2.1 feature text into crisp, game-style English RPG ability tooltips.
     */
    fun gameStyleAbilityGuide(featureName: String, rawDescription: String): GameAbilityGuide {
        val n = featureName.lowercase().trim()
        val curated: Triple<String, String, List<String>>? = when {
            "eldritch invocations" in n -> Triple(
                "Passive · Pact Perk",
                "Forbidden magical secrets that grant permanent passive buffs or bonus spells to your Warlock.",
                listOf(
                    "Choose 1 Invocation at Level 1 (e.g. Pact of the Tome, Agonizing Blast, or Pact of the Blade).",
                    "Whenever you gain a Warlock level, you may swap 1 existing Invocation for another you qualify for.",
                    "You unlock additional Invocation slots as you level up.",
                ),
            )
            "pact magic" in n -> Triple(
                "Spellcasting · Short Rest",
                "Signature Warlock magic: fewer spell slots, but always cast at maximum power and restored on a Short Rest.",
                listOf(
                    "Uses Charisma (CHA) for Spell Save DC and Spell Attack Rolls.",
                    "All Pact Magic slots recharge after either a Short Rest or a Long Rest.",
                    "Cantrips can be cast at will without spending a slot.",
                ),
            )
            "second wind" in n -> Triple(
                "Bonus Action · Self Heal",
                "Quick battlefield recovery that restores stamina in the heat of combat.",
                listOf(
                    "Spend a Bonus Action to regain 1d10 + Fighter Level HP.",
                    "Regain 1 use on a Short Rest and all uses on a Long Rest.",
                ),
            )
            "weapon mastery" in n -> Triple(
                "Passive · Combat Tech",
                "Unlocks the special Mastery property (Cleave, Vex, Sap, Topple, etc.) of your chosen weapons.",
                listOf(
                    "Triggers special tactical effects whenever you land a hit with a mastered weapon.",
                    "You can change your mastered weapon choices after finishing a Long Rest.",
                ),
            )
            "rage" in n -> Triple(
                "Bonus Action · Combat Buff",
                "Enter a primal fury that boosts melee damage and shrugs off physical blows.",
                listOf(
                    "Gain Resistance (half damage) to Bludgeoning, Piercing, and Slashing damage.",
                    "Add bonus Rage Damage to Strength-based weapon attacks.",
                    "Gain Advantage on Strength checks and Strength Saving Throws while raging.",
                ),
            )
            "unarmored defense" in n -> Triple(
                "Passive · Defense",
                "Natural combat toughness without wearing heavy armor.",
                listOf(
                    "Barbarian: AC = 10 + DEX mod + CON mod (may still wield a Shield).",
                    "Monk: AC = 10 + DEX mod + WIS mod (no Armor and no Shield).",
                ),
            )
            "sneak attack" in n -> Triple(
                "Once/Turn · Burst Damage",
                "Precision strike that adds extra d6 damage dice against distracted or flanked foes.",
                listOf(
                    "Triggers once per turn with Advantage OR when an ally stands within 5 ft. of the target.",
                    "Requires a Finesse weapon (e.g. Dagger, Rapier) or Ranged weapon (e.g. Bow).",
                ),
            )
            "bardic inspiration" in n -> Triple(
                "Bonus Action · Support",
                "Inspire an ally with a bonus die they can add to a crucial roll.",
                listOf(
                    "Target gains 1 Inspiration die (starts at d6) for an Attack Roll, Ability Check, or Saving Throw.",
                    "Total uses equal your Charisma modifier (minimum 1).",
                ),
            )
            "lay on hands" in n -> Triple(
                "Bonus Action · Heal Pool",
                "Sacred healing reservoir equal to 5 × your Paladin Level.",
                listOf(
                    "Touch yourself or an ally to restore any number of HP remaining in your pool.",
                    "Spend 5 points from the pool to cure the Poisoned condition.",
                ),
            )
            "martial arts" in n -> Triple(
                "Passive · Unarmed Combat",
                "Mastery of unarmed strikes and Monk weapons using speed and precision.",
                listOf(
                    "Use DEX instead of STR for Unarmed Strikes and Monk weapon attacks.",
                    "Make 1 extra Unarmed Strike as a Bonus Action.",
                ),
            )
            "innate sorcery" in n -> Triple(
                "Bonus Action · Arcane Surge",
                "Unleash raw innate magic for 1 minute to empower all Sorcerer spells.",
                listOf(
                    "Sorcerer Spell Save DC increases by +1.",
                    "Gain Advantage on all Sorcerer Spell Attack Rolls.",
                ),
            )
            "arcane recovery" in n -> Triple(
                "Short Rest · Slot Restore",
                "Recover expended Wizard spell slots during a brief study break.",
                listOf(
                    "Usable once per day when you finish a Short Rest.",
                    "Recover spell slots whose combined levels equal up to half your Wizard Level (rounded up).",
                ),
            )
            "spellcasting" in n -> Triple(
                "Core Magic · Active",
                "Channel magical energy to cast prepared spells using your Spell Slots.",
                listOf(
                    "Cantrips (Level 0) can be cast at will without spending slots.",
                    "Level 1+ spells consume a Spell Slot and recharge on a Long Rest.",
                ),
            )
            else -> null
        }

        if (curated != null) {
            return GameAbilityGuide(
                actionTag = curated.first,
                quickSummary = curated.second,
                highlights = curated.third,
                fullRules = rawDescription.ifBlank { curated.second },
            )
        }

        val cleanSentences = rawDescription
            .replace("\r\n", "\n")
            .split(Regex("(?<=[.!?])\\s+|\\n+"))
            .map { it.trim() }
            .filter { it.length > 12 }

        return GameAbilityGuide(
            actionTag = "Class Feature",
            quickSummary = cleanSentences.firstOrNull() ?: "Active class ability.",
            highlights = cleanSentences.drop(1).take(3),
            fullRules = rawDescription.ifBlank { "SRD 5.2.1 class feature." },
        )
    }
}
