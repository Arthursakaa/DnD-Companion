package com.dndcompanion.core.data.rules

import androidx.annotation.DrawableRes
import com.dndcompanion.R

data class SpellSchoolMeta(
    val key: String,
    val label: String,
    val accentHex: Long,
    @DrawableRes val iconRes: Int,
)

/**
 * Curated D&D 5e (2024) Spell Copywriting Codex, School visuals, Level 1 spell budget rules,
 * and 3D/SVG icon mappers for Step 4 (Loadout, Add Gear & Spells).
 */
object Dnd2024SpellCatalog {

    fun schoolMeta(schoolName: String): SpellSchoolMeta = when (schoolName.lowercase().trim()) {
        "evocation" -> SpellSchoolMeta("evocation", "Evocation", 0xFFFF7A45, R.drawable.ic_gi_fire_ray)
        "abjuration" -> SpellSchoolMeta("abjuration", "Abjuration", 0xFF56C8FF, R.drawable.ic_gi_magic_shield)
        "divination" -> SpellSchoolMeta("divination", "Divination", 0xFFF5CF6B, R.drawable.ic_gi_eye_target)
        "conjuration" -> SpellSchoolMeta("conjuration", "Conjuration", 0xFFA67BFF, R.drawable.ic_gi_magic_swirl)
        "enchantment" -> SpellSchoolMeta("enchantment", "Enchantment", 0xFFF078B8, R.drawable.ic_gi_sparkles)
        "illusion" -> SpellSchoolMeta("illusion", "Illusion", 0xFFB084FF, R.drawable.ic_gi_ghost)
        "necromancy" -> SpellSchoolMeta("necromancy", "Necromancy", 0xFF4CD97B, R.drawable.ic_gi_death_skull)
        "transmutation" -> SpellSchoolMeta("transmutation", "Transmutation", 0xFFE5B85C, R.drawable.ic_gi_anvil)
        else -> SpellSchoolMeta("evocation", schoolName.ifBlank { "Arcane" }, 0xFFEBC254, R.drawable.ic_gi_sparkles)
    }

    /**
     * Returns recommended Level 1 (Cantrips, Level 1 Spells) pick counts per D&D 5e (2024) rules,
     * including bonus spells from the Magic Initiate Origin Feat.
     */
    fun recommendedStartingCounts(className: String, originFeatName: String): Pair<Int, Int> {
        val (baseC, baseL1) = when (className.lowercase().trim()) {
            "bard" -> 2 to 4
            "cleric" -> 3 to 4
            "druid" -> 2 to 4
            "paladin" -> 0 to 2
            "ranger" -> 0 to 2
            "sorcerer" -> 4 to 2
            "warlock" -> 2 to 2
            "wizard" -> 3 to 6
            else -> 0 to 0
        }
        val hasMagicInitiate = originFeatName.contains("Magic Initiate", ignoreCase = true)
        return (baseC + if (hasMagicInitiate) 2 else 0) to (baseL1 + if (hasMagicInitiate) 1 else 0)
    }

    /**
     * Concise, game-style tactical explanation for Cantrips & Level 1 Spells.
     */
    fun tacticalSummary(spell: SrdSpell): String {
        val key = spell.name.lowercase().trim()
        CURATED_SUMMARIES[key]?.let { return it }
        val firstSentence = spell.description
            .replace("\n", " ")
            .trim()
            .substringBefore(". ")
            .trim()
        return if (firstSentence.length in 10..120) "$firstSentence." else {
            if (spell.level == 0) {
                "At-will ${spell.school.name} cantrip (${spell.castingTime} · ${spell.range})."
            } else {
                "Level ${spell.level} ${spell.school.name} spell (${spell.castingTime} · ${spell.range})."
            }
        }
    }

    private val CURATED_SUMMARIES: Map<String, String> = mapOf(
        // Cantrips
        "guidance" to "Touch an ally to add +1d4 to one chosen Skill check for 1 minute.",
        "light" to "Make an object glow like a bright torch (20 ft bright + 20 ft dim) for 1 hour.",
        "mending" to "Magically repair a single break or tear in an object, rope, or cloak.",
        "resistance" to "Shield a touched ally to reduce incoming elemental damage by 1d4 once per turn.",
        "sacred flame" to "Call radiant fire from above (1d8 Radiant, DEX save) — ignores all cover!",
        "spare the dying" to "Instantly stabilize a dying ally at 0 HP from up to 15 ft away.",
        "thaumaturgy" to "Create dramatic divine effects: booming voice, flickering flames, or slamming doors.",
        "fire bolt" to "Hurl a blazing mote of fire up to 120 ft for 1d10 Fire damage.",
        "mage hand" to "Summon a spectral floating hand to open doors, grab keys, or trigger levers from 30 ft.",
        "minor illusion" to "Conjure a deceptive sound or silent 5-ft visual illusion to fool guards.",
        "prestidigitation" to "Perform clever minor tricks: spark flames, clean gear, flavor food, or chill drinks.",
        "ray of frost" to "Fire a freezing beam (1d8 Cold) that slows the target's speed by 10 ft.",
        "shocking grasp" to "Zap a melee foe for 1d8 Lightning and stop them from taking Opportunity Attacks.",
        "eldritch blast" to "Unleash a crackling 120-ft beam of pure Force (1d10 Force — Warlock signature!).",
        "chill touch" to "Strike with ghostly necrotic cold (1d10 Necrotic) and block the foe from healing.",
        "shillelagh" to "Imbue your club or quarterstaff with nature magic (1d8 Force using your spell stat).",
        "produce flame" to "Hold a bright flame in your palm for light, or hurl it 60 ft for 1d8 Fire.",
        "druidcraft" to "Predict weather, bloom flowers, or snuff out torches with subtle primal magic.",
        "vicious mockery" to "Hurl a magical insult (1d6 Psychic, WIS save) giving the foe Disadvantage on their next attack.",
        "true strike" to "Channel arcane aim into a weapon strike using your Spellcasting stat for Radiant damage.",
        "acid splash" to "Hurl a bubble of acid that splashes a 5-ft radius for 1d6 Acid damage (DEX save).",
        "dancing lights" to "Summon 4 floating glowing orbs you can move around dark caverns.",
        "poison spray" to "Blast toxic mist up to 30 ft for 1d12 Poison damage (CON save).",
        // Level 1 Spells
        "bane" to "Curse up to 3 foes so they subtract 1d4 from all Attack rolls and Saving Throws.",
        "bless" to "Empower up to 3 allies with +1d4 to every Attack roll and Saving Throw (top party buff!).",
        "command" to "Speak a one-word order (Drop, Flee, Grovel, Halt) forcing a foe to obey on its turn.",
        "create or destroy water" to "Conjure 10 gallons of clean water, douse flames, or clear fog in a 30-ft cube.",
        "cure wounds" to "Touch an ally to restore 2d8 + Spellcasting Mod HP in the heat of battle.",
        "healing word" to "Bonus Action ranged heal (60 ft) for 2d4 + Spellcasting Mod HP — saves downed allies!",
        "detect evil and good" to "Sense Celestials, Fiends, Undead, Fey, or consecrated ground within 30 ft.",
        "detect magic" to "Sense magical auras and identify their School of Magic within 30 ft (Ritual).",
        "guiding bolt" to "Blast a foe for 4d6 Radiant damage and grant Advantage on the next ally's attack!",
        "shield of faith" to "Bonus Action shimmering ward granting +2 AC to yourself or an ally.",
        "sanctuary" to "Bonus Action ward forcing enemies to pass a WIS save before they can attack your ally.",
        "shield" to "Reaction: +5 AC until your next turn and block Magic Missile completely!",
        "magic missile" to "Fire 3 unerring Force darts (1d4+1 each) that automatically hit without rolling!",
        "mage armor" to "Wrap an unarmored target in force armor setting AC to 13 + DEX mod for 8 hours.",
        "find familiar" to "Summon a loyal spirit owl, cat, or raven to scout and grant Help in combat (Ritual).",
        "burning hands" to "Unleash a 15-ft cone of roaring flames dealing 3d6 Fire damage (DEX save).",
        "thunderwave" to "Emit a thunderous shockwave dealing 2d8 Thunder and blasting foes 10 ft back!",
        "sleep" to "Lull creatures in a 5-ft sphere into Incapacitated slumber (WIS save).",
        "charm person" to "Make a humanoid regard you as a friendly acquaintance for 1 hour (WIS save).",
        "faerie fire" to "Outline invisible or hidden foes in glowing light, granting Advantage on attacks against them!",
        "entangle" to "Sprout grasping vines in a 20-ft square that Restrain enemies (STR save).",
        "goodberry" to "Create 10 magical berries that each heal 1 HP and nourish a hero for a full day.",
        "hunter's mark" to "Bonus Action: mark prey to deal +1d6 extra Force damage on every hit and track them.",
        "hex" to "Bonus Action curse: deal +1d6 Necrotic on every hit and give Disadvantage on one ability's checks.",
        "hellish rebuke" to "Reaction: retaliate with 2d10 Fire flames when a creature damages you!",
        "fog cloud" to "Blanket a 20-ft radius sphere in heavy fog to block line of sight and escape.",
        "identify" to "Learn every magical property and curse of a touched item or spell effect (Ritual).",
        "heroism" to "Make an ally immune to Frightened and grant Temporary HP every turn.",
        "inflict wounds" to "Deliver a devastating necrotic melee strike for 2d10 Necrotic damage (CON save).",
        "purify food and drink" to "Cleanse all poison and disease from food and drink in a 5-ft sphere (Ritual).",
    )

    @DrawableRes
    fun rpgIconForEquipment(itemName: String, category: String = ""): Int {
        val lower = itemName.lowercase().trim()
        val cat = category.lowercase().trim()
        return when {
            "shield" in lower || "shield" in cat -> R.drawable.ic_rpg_shield
            "potion" in lower || "antitoxin" in lower || "vial" in lower || "holy water" in lower -> R.drawable.ic_rpg_potion
            "bow" in lower || "crossbow" in lower || "arrow" in lower || "bolt" in lower -> R.drawable.ic_rpg_bow
            "axe" in lower -> R.drawable.ic_rpg_axe
            "dagger" in lower -> R.drawable.ic_rpg_dagger
            "mace" in lower || "hammer" in lower || "club" in lower || "flail" in lower -> R.drawable.ic_rpg_mace
            "staff" in lower || "wand" in lower || "rod" in lower -> R.drawable.ic_rpg_staff
            "sword" in lower || "rapier" in lower || "scimitar" in lower || "spear" in lower || "halberd" in lower -> R.drawable.ic_rpg_sword
            "armor" in cat || "mail" in lower || "plate" in lower || "leather" in lower || "hide" in lower -> R.drawable.ic_rpg_armor
            "pack" in lower || "backpack" in lower -> R.drawable.ic_rpg_pack
            "thieves" in lower -> R.drawable.ic_rpg_thieves_tools
            "herbalism" in lower || "healer" in lower -> R.drawable.ic_rpg_herbalism
            "holy symbol" in lower -> R.drawable.ic_rpg_holy_symbol
            "instrument" in lower || "lute" in lower || "flute" in lower -> R.drawable.ic_rpg_instrument
            "spellbook" in lower || "book" in lower -> R.drawable.ic_gi_spell_book
            "cloak" in lower || "robe" in lower || "clothes" in lower -> R.drawable.ic_rpg_cloak_accessory
            "torch" in lower || "lantern" in lower || "lamp" in lower -> R.drawable.ic_rpg_torch_gear
            "tool" in cat || "supplies" in lower || "kit" in lower -> R.drawable.ic_gi_anvil
            else -> R.drawable.ic_gi_knapsack
        }
    }

    fun viewerPresetForEquipment(itemName: String, category: String = ""): String {
        Dnd2024KitCatalog.find(itemName, category)?.let { return it.viewerPreset }
        val lower = itemName.lowercase().trim()
        val cat = category.lowercase().trim()
        return when {
            "shield" in lower || "shield" in cat -> "armor_shield"
            "armor" in cat || "mail" in lower || "plate" in lower || "leather" in lower || "hide" in lower -> "armor_plate"
            "potion" in lower || "antitoxin" in lower || "oil" in lower || "holy water" in lower -> "potion"
            "bow" in lower || "crossbow" in lower -> "weapon_bow"
            "axe" in lower || "halberd" in lower -> "weapon_axe"
            "sword" in lower || "dagger" in lower || "rapier" in lower || "scimitar" in lower || "spear" in lower || "weapon" in cat -> "weapon_sword"
            "book" in lower || "scroll" in lower || "parchment" in lower -> "calligrapher"
            else -> "explorers_pack"
        }
    }

    fun formatSrdCostLabel(cost: SrdCostSpec?): String {
        if (cost == null || cost.quantity <= 0) return "Free"
        return "${cost.quantity} ${cost.unit.uppercase()}"
    }

    fun costToCp(cost: SrdCostSpec?): Long {
        if (cost == null || cost.quantity <= 0) return 0L
        return when (cost.unit.lowercase().trim()) {
            "pp" -> cost.quantity * 1000L
            "gp" -> cost.quantity * 100L
            "sp" -> cost.quantity * 10L
            "cp" -> cost.quantity.toLong()
            else -> cost.quantity * 100L
        }
    }
}
