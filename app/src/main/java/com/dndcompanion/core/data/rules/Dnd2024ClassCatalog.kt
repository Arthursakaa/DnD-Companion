package com.dndcompanion.core.data.rules

import androidx.annotation.DrawableRes
import com.dndcompanion.R

data class ClassFeatureNote(
    val name: String,
    val summary: String,
)

data class ClassCodexEntry(
    val name: String,
    val roleBadge: String,
    val primaryAbility: String,
    val complexityTag: String,
    val lore: String,
    val atTheTable: String,
    val armorTraining: String,
    val weaponTraining: String,
    val spellcastingTag: String?,
    val pillars: List<String>,
    val level1Features: List<ClassFeatureNote>,
    @DrawableRes val iconRes: Int,
    val accentHex: Long,
)

/**
 * Curated D&D 5e (2024) Class Codex metadata for all 12 core classes.
 * Written in concise, player-friendly RPG prose so both new and veteran players
 * immediately grasp how each class plays at Level 1.
 */
object Dnd2024ClassCatalog {

    fun findByName(className: String): ClassCodexEntry = when (className.lowercase().trim()) {
        "barbarian" -> ClassCodexEntry(
            name = "Barbarian",
            roleBadge = "Frontline Berserker",
            primaryAbility = "STR",
            complexityTag = "Beginner Friendly",
            lore = "Fierce warriors who channel primal fury from ancient spirits, wild storms, or raw battle-focus. Where armored knights rely on steel alone, a Barbarian meets monsters head-on with unstoppable grit.",
            atTheTable = "Activate Rage on Turn 1 to halve incoming physical hits and swing big two-handed weapons with bonus damage.",
            armorTraining = "Light, Medium & Shields",
            weaponTraining = "Simple & Martial Weapons",
            spellcastingTag = null,
            pillars = listOf("Damage Resistance", "Heavy Melee", "High HP (d12)"),
            level1Features = listOf(
                ClassFeatureNote("Rage", "Bonus Action: resist Bludgeoning, Piercing & Slashing damage, deal +2 melee damage, and gain Advantage on STR checks/saves."),
                ClassFeatureNote("Unarmored Defense", "While wearing no armor, your AC equals 10 + DEX mod + CON mod (shields still work)."),
                ClassFeatureNote("Weapon Mastery", "Unlock special mastery effects (like Cleave or Topple) on 2 weapons of your choice."),
            ),
            iconRes = R.drawable.ic_rpg_axe,
            accentHex = 0xFFE85A4F,
        )
        "bard" -> ClassCodexEntry(
            name = "Bard",
            roleBadge = "Arcane Support & Face",
            primaryAbility = "CHA",
            complexityTag = "Versatile Caster",
            lore = "Weavers of story, song, and living magic who turn tavern legends into battlefield miracles. A Bard can rally a faltering ally with a single chord or unravel an enemy's resolve with cutting wit.",
            atTheTable = "Buff teammates with Bardic Inspiration dice, heal downed friends, and lead social encounters with high Charisma.",
            armorTraining = "Light Armor",
            weaponTraining = "Simple Weapons",
            spellcastingTag = "Full Caster (CHA)",
            pillars = listOf("Party Buffs", "Skill Master", "Social Face"),
            level1Features = listOf(
                ClassFeatureNote("Bardic Inspiration", "Bonus Action: grant an ally within 60 ft a d6 Inspiration die they can add to any failed d20 test."),
                ClassFeatureNote("Spellcasting", "Cast 2 cantrips and prepare 4 Level 1 arcane/healing spells using Charisma and a musical instrument."),
            ),
            iconRes = R.drawable.ic_gi_sparkles,
            accentHex = 0xFFD96BE8,
        )
        "cleric" -> ClassCodexEntry(
            name = "Cleric",
            roleBadge = "Divine Healer & Protector",
            primaryAbility = "WIS",
            complexityTag = "Core Party Anchor",
            lore = "Chosen conduits of celestial domains, Clerics carry divine power directly onto the battlefield. Far from fragile healers, they stand clad in armor ready to mend wounds or call down radiant fire.",
            atTheTable = "Keep the party alive with Healing Word, bless allies' rolls, and choose between armored melee or sacred spellcasting.",
            armorTraining = "Light, Medium & Shields",
            weaponTraining = "Simple Weapons",
            spellcastingTag = "Full Caster (WIS)",
            pillars = listOf("Clutch Healing", "Radiant Magic", "Armored Caster"),
            level1Features = listOf(
                ClassFeatureNote("Divine Order", "Choose Protector (Heavy Armor & Martial Weapons) or Thaumaturge (+1 Cantrip & bonus Religion/Arcana)."),
                ClassFeatureNote("Spellcasting", "Prepare 4 Level 1 divine spells daily plus 3 cantrips (like Guidance & Sacred Flame) powered by Wisdom."),
            ),
            iconRes = R.drawable.ic_gi_shield,
            accentHex = 0xFFF0C24B,
        )
        "druid" -> ClassCodexEntry(
            name = "Druid",
            roleBadge = "Primal Caster & Shifter",
            primaryAbility = "WIS",
            complexityTag = "Tactical Utility",
            lore = "Guardians of ancient groves, shifting tides, and untamed wilderness. Druids commune with beasts and weather alike, shaping roots, lightning, and healing winds to protect the natural balance.",
            atTheTable = "Control terrain with Entangle, heal the squad, and unlock iconic beast transformations via Wild Shape at Level 2.",
            armorTraining = "Light Armor & Shields",
            weaponTraining = "Simple Weapons",
            spellcastingTag = "Full Caster (WIS)",
            pillars = listOf("Nature Control", "Healing & Utility", "Wild Shape (Lv 2)"),
            level1Features = listOf(
                ClassFeatureNote("Primal Order", "Choose Magician (+1 Cantrip & Nature/Arcana bonus) or Warden (Medium Armor & Martial Weapons)."),
                ClassFeatureNote("Druidic", "Know the secret language of Druids and always have Speak with Animals prepared."),
                ClassFeatureNote("Spellcasting", "Cast 2 primal cantrips and prepare 4 Level 1 nature spells daily using Wisdom."),
            ),
            iconRes = R.drawable.ic_gi_oak_leaf,
            accentHex = 0xFF56C972,
        )
        "fighter" -> ClassCodexEntry(
            name = "Fighter",
            roleBadge = "Master of Arms",
            primaryAbility = "STR or DEX",
            complexityTag = "Beginner Friendly",
            lore = "Disciplined knights, mercenaries, and duelists who elevate weapon craft into an art form. Whether holding a doorway with shield and spear or loosing arrows with precision, Fighters anchor every battle.",
            atTheTable = "Deal reliable damage every round, heal yourself mid-fight with Second Wind, and master 3 different weapon traits.",
            armorTraining = "All Armor & Shields",
            weaponTraining = "Simple & Martial Weapons",
            spellcastingTag = null,
            pillars = listOf("High Armor (AC)", "Self-Heal", "3 Weapon Masteries"),
            level1Features = listOf(
                ClassFeatureNote("Fighting Style", "Pick a specialized combat feat such as Defense (+1 AC), Archery (+2 ranged hit), or Dueling (+2 damage)."),
                ClassFeatureNote("Second Wind", "Bonus Action: regain 1d10 + Fighter Level HP (2 uses, regains 1 on Short Rest)."),
                ClassFeatureNote("Weapon Mastery", "Master 3 weapons right at Level 1 to trigger tactical effects like Push, Sap, Vex, or Cleave."),
            ),
            iconRes = R.drawable.ic_gi_crossed_swords,
            accentHex = 0xFFD98B4E,
        )
        "monk" -> ClassCodexEntry(
            name = "Monk",
            roleBadge = "Martial Artist & Skirmisher",
            primaryAbility = "DEX & WIS",
            complexityTag = "Fast & Agile",
            lore = "Warriors of breath, balance, and disciplined focus who turn their own body into a living weapon. Monks dart across rooftops, shatter enemy guards with rapid palms, and stay calm inside chaos.",
            atTheTable = "Make 2 attacks right at Level 1 with Martial Arts, scale your AC without armor, and zip around the battlefield.",
            armorTraining = "Unarmored Defense",
            weaponTraining = "Simple & Light Martial",
            spellcastingTag = null,
            pillars = listOf("2 Attacks at Lv 1", "High Mobility", "No Armor Needed"),
            level1Features = listOf(
                ClassFeatureNote("Martial Arts", "Use DEX for unarmed strikes & Monk weapons (d6 damage die) and make an extra Unarmed Strike as a Bonus Action."),
                ClassFeatureNote("Unarmored Defense", "Without armor or shield, your AC equals 10 + DEX mod + WIS mod."),
            ),
            iconRes = R.drawable.ic_gi_fist,
            accentHex = 0xFF56C8D8,
        )
        "paladin" -> ClassCodexEntry(
            name = "Paladin",
            roleBadge = "Oathbound Vanguard",
            primaryAbility = "STR & CHA",
            complexityTag = "Tank & Burst",
            lore = "Sworn champions whose sacred oath grants them radiant steel and indomitable resolve. Paladins lead from the front, shielding wounded comrades and unleashing blazing smites against evil.",
            atTheTable = "Stand on the frontline in heavy armor, heal with Lay on Hands as a Bonus Action, and cast spells right at Level 1.",
            armorTraining = "All Armor & Shields",
            weaponTraining = "Simple & Martial Weapons",
            spellcastingTag = "Half Caster (CHA)",
            pillars = listOf("Heavy Armor Tank", "Burst Smite", "Touch Healing"),
            level1Features = listOf(
                ClassFeatureNote("Lay on Hands", "Bonus Action: restore HP from a healing pool equal to 5 × Paladin Level (or cure Poisoned for 5 points)."),
                ClassFeatureNote("Spellcasting", "Cast 2 prepared Level 1 Paladin spells (like Bless, Cure Wounds, or Searing Smite) right from Level 1."),
                ClassFeatureNote("Weapon Mastery", "Unlock mastery properties on 2 weapons of your choice."),
            ),
            iconRes = R.drawable.ic_gi_shield,
            accentHex = 0xFFEBC254,
        )
        "ranger" -> ClassCodexEntry(
            name = "Ranger",
            roleBadge = "Wilderness Hunter",
            primaryAbility = "DEX & WIS",
            complexityTag = "Agile Striker",
            lore = "Keen-eyed scouts and borderland wardens who know every trail, spoor, and ambush point. Blending deadly archery or twin blades with primal spells, Rangers strike first and never lose their quarry.",
            atTheTable = "Tag priority foes with free Hunter's Mark casts for bonus 1d6 damage per hit, and guide the party through danger.",
            armorTraining = "Light, Medium & Shields",
            weaponTraining = "Simple & Martial Weapons",
            spellcastingTag = "Half Caster (WIS)",
            pillars = listOf("Hunter's Mark", "Ranged or Dual-Wield", "Scout & Tracker"),
            level1Features = listOf(
                ClassFeatureNote("Favored Enemy", "Always have Hunter's Mark prepared and cast it twice per Long Rest without spending a spell slot."),
                ClassFeatureNote("Spellcasting", "Prepare 2 Level 1 primal spells (like Goodberry or Cure Wounds) right from Level 1."),
                ClassFeatureNote("Weapon Mastery", "Apply weapon masteries (like Nick for dual blades or Vex for bows) to 2 weapons."),
            ),
            iconRes = R.drawable.ic_rpg_bow,
            accentHex = 0xFF4CD97B,
        )
        "rogue" -> ClassCodexEntry(
            name = "Rogue",
            roleBadge = "Stealth Striker & Specialist",
            primaryAbility = "DEX",
            complexityTag = "High Skill & Crit",
            lore = "Shadow-walkers, lockpicks, and precision duelists who win battles through timing rather than brute force. A Rogue reads every room for traps, secrets, and the exact gap in a foe's armor.",
            atTheTable = "Land huge Sneak Attack bursts whenever you have Advantage or an ally stands beside your target, and ace skill checks.",
            armorTraining = "Light Armor",
            weaponTraining = "Simple & Finesse/Light Martial",
            spellcastingTag = null,
            pillars = listOf("Sneak Attack (+1d6)", "Double Skill Bonus", "Traps & Stealth"),
            level1Features = listOf(
                ClassFeatureNote("Sneak Attack", "Once per turn, add +1d6 extra damage with a Finesse or Ranged weapon when you have Advantage or an ally is adjacent."),
                ClassFeatureNote("Expertise", "Double your Proficiency Bonus on 2 skills (such as Stealth, Perception, or Sleight of Hand)."),
                ClassFeatureNote("Weapon Mastery & Thieves' Cant", "Master 2 weapons and read hidden guild signals across cities."),
            ),
            iconRes = R.drawable.ic_rpg_dagger,
            accentHex = 0xFF9BA8B8,
        )
        "sorcerer" -> ClassCodexEntry(
            name = "Sorcerer",
            roleBadge = "Innate Arcane Blaster",
            primaryAbility = "CHA",
            complexityTag = "High-Impact Magic",
            lore = "Living vessels of raw magic inherited from dragon blood, wild storms, or planar rifts. Sorcerers don't study dusty spellbooks — they bend arcane power by sheer force of will.",
            atTheTable = "Ignite Innate Sorcery to supercharge spell accuracy and DC, then unleash blazing elemental bursts from the backline.",
            armorTraining = "None (Use Mage Armor)",
            weaponTraining = "Simple Weapons",
            spellcastingTag = "Full Caster (CHA)",
            pillars = listOf("4 Starting Cantrips", "Innate Sorcery Buff", "High Burst Magic"),
            level1Features = listOf(
                ClassFeatureNote("Innate Sorcery", "Bonus Action (2/Long Rest): for 1 minute, gain +1 Spell Save DC and Advantage on all Sorcerer spell attack rolls."),
                ClassFeatureNote("Spellcasting", "Command 4 cantrips and 2 prepared Level 1 arcane spells using Charisma."),
            ),
            iconRes = R.drawable.ic_gi_fire_ray,
            accentHex = 0xFFFF7A45,
        )
        "warlock" -> ClassCodexEntry(
            name = "Warlock",
            roleBadge = "Eldritch Pact-Weaver",
            primaryAbility = "CHA",
            complexityTag = "Customizable Caster",
            lore = "Seekers of forbidden power who forged a binding pact with a Fey sovereign, Fiend, Celestial, or Great Old One. Every Warlock is uniquely shaped by their patron's gifts and eerie invocations.",
            atTheTable = "Blast foes from afar with Eldritch Blast, customize your build with Invocations at Level 1, and recharge spells on Short Rests.",
            armorTraining = "Light Armor",
            weaponTraining = "Simple Weapons",
            spellcastingTag = "Pact Magic (Short Rest)",
            pillars = listOf("Eldritch Invocations", "Short Rest Slots", "Eldritch Blast"),
            level1Features = listOf(
                ClassFeatureNote("Eldritch Invocations", "Pick 1 supernatural boon right at Level 1 — such as Pact of the Blade, Pact of the Tome, or Pact of the Chain."),
                ClassFeatureNote("Pact Magic", "Cast 2 cantrips and 2 prepared Level 1 spells; your Pact Spell Slot recharges on every Short Rest."),
            ),
            iconRes = R.drawable.ic_gi_magic_swirl,
            accentHex = 0xFFA67BFF,
        )
        "wizard" -> ClassCodexEntry(
            name = "Wizard",
            roleBadge = "Scholarly Spellmaster",
            primaryAbility = "INT",
            complexityTag = "Ultimate Spellbook",
            lore = "Dedicated students of the arcane arts who decode the formulas behind reality itself. Armed with an ever-growing spellbook, a Wizard always holds the cleverest answer to any dungeon riddle or boss.",
            atTheTable = "Prepare the widest arcane toolkit in D&D, cast rituals without burning slots, and recover spells during Short Rests.",
            armorTraining = "None (Use Mage Armor)",
            weaponTraining = "Simple Weapons",
            spellcastingTag = "Full Caster (INT)",
            pillars = listOf("6-Spell Spellbook", "Ritual Casting", "Arcane Recovery"),
            level1Features = listOf(
                ClassFeatureNote("Spellbook & Ritual Adept", "Start with 6 Level 1 spells in your book (prepare 4) plus 3 cantrips, and cast Ritual spells straight from your book."),
                ClassFeatureNote("Arcane Recovery", "Once per day during a Short Rest, recover expended spell slots up to half your Wizard level (min 1)."),
            ),
            iconRes = R.drawable.ic_gi_spell_book,
            accentHex = 0xFF5DA9FF,
        )
        else -> ClassCodexEntry(
            name = className.ifBlank { "Adventurer" },
            roleBadge = "D&D 2024 Class",
            primaryAbility = "Varied",
            complexityTag = "Core Class",
            lore = "Your class defines your hero's combat calling, signature features, Hit Die, and growth across adventures.",
            atTheTable = "Pair your class with an Origin Background to lock in starting abilities, skills, and equipment.",
            armorTraining = "Class Standard",
            weaponTraining = "Class Standard",
            spellcastingTag = null,
            pillars = listOf("D&D 5e (2024)"),
            level1Features = emptyList(),
            iconRes = R.drawable.ic_gi_crossed_swords,
            accentHex = 0xFFEBC254,
        )
    }
}
