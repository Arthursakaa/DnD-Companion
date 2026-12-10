package com.dndcompanion.core.data.rules

import androidx.annotation.DrawableRes
import com.dndcompanion.R
import com.dndcompanion.core.model.EquipmentEntry

data class BackgroundCodexEntry(
    val index: String,
    val name: String,
    val tagline: String,
    val lore: String,
    val atTheTable: String,
    val abilityScores: List<String>,
    val originFeatName: String,
    val originFeatIndex: String,
    val originFeatNote: String? = null,
    val originFeatSummary: String,
    val skills: List<String>,
    val toolProficiency: String,
    val startingPackGp: Int,
    val pureGoldGp: Int = 50,
    val starterGear: List<EquipmentEntry>,
    @DrawableRes val iconRes: Int,
    val accentHex: Long,
    val isOfficialSrd521: Boolean = false,
) {
    val fullOriginFeatLabel: String
        get() = if (!originFeatNote.isNullOrBlank()) "$originFeatName ($originFeatNote)" else originFeatName

    fun toSrdBackground(): SrdBackground = SrdBackground(
        index = index,
        name = name,
        abilityScores = abilityScores.map { abbr ->
            SrdRefItem(index = abbr.lowercase(), name = abbr.uppercase())
        },
        feat = SrdRefItem(
            index = originFeatIndex,
            name = originFeatName,
            note = originFeatNote,
        ),
        proficiencies = skills.map { sk ->
            SrdRefItem(
                index = "skill-${sk.lowercase().replace(" ", "-").replace("'", "")}",
                name = "Skill: $sk",
            )
        } + listOf(
            SrdRefItem(
                index = "tool-${toolProficiency.lowercase().replace(" ", "-").replace("'", "")}",
                name = "Tool: $toolProficiency",
            ),
        ),
        equipmentOptions = listOf(
            SrdEquipmentOption(
                desc = "Choose A or B: (A) ${starterGear.joinToString(", ") { it.name }}, $startingPackGp GP; or (B) $pureGoldGp GP",
            ),
        ),
    )
}

/**
 * Complete 16-archetype D&D 5e (2024) Origin Background catalog.
 * Combines the 4 official SRD 5.2.1 (CC BY 4.0) backgrounds with 12 original-prose 2024 archetypes
 * so players have full tabletop breadth with clear starting wealth (Pack + GP or 50 GP flat).
 */
object Dnd2024BackgroundCatalog {

    val all: List<BackgroundCodexEntry> = listOf(
        BackgroundCodexEntry(
            index = "acolyte",
            name = "Acolyte",
            tagline = "Temple Initiate & Keeper of Rites",
            lore = "You spent your formative years beneath vaulted ceilings, copying sacred scrolls, tending altars, and counseling pilgrims. Even far from your sanctuary, your devotion opens doors and steadies allies in dark hours.",
            atTheTable = "Ideal for divine casters or any hero wanting bonus healing & utility cantrips right at Level 1.",
            abilityScores = listOf("INT", "WIS", "CHA"),
            originFeatName = "Magic Initiate",
            originFeatIndex = "magic-initiate",
            originFeatNote = "Cleric",
            originFeatSummary = "Learn 2 Cleric cantrips (like Guidance or Sacred Flame) plus one Level 1 Cleric spell (such as Healing Word) castable once free per Long Rest.",
            skills = listOf("Insight", "Religion"),
            toolProficiency = "Calligrapher's Supplies",
            startingPackGp = 8,
            starterGear = listOf(
                EquipmentEntry("Calligrapher's Supplies", 1, "Tool", "Acolyte Origin Tool"),
                EquipmentEntry("Book of Prayers", 1, "Gear", "Sacred rites & scripture"),
                EquipmentEntry("Holy Symbol", 1, "Focus", "Temple emblem"),
                EquipmentEntry("Parchment", 10, "Gear", "10 crisp writing sheets"),
                EquipmentEntry("Robe", 1, "Gear", "Ceremonial temple vestments"),
            ),
            iconRes = R.drawable.ic_gi_sparkles,
            accentHex = 0xFFE5B85C,
            isOfficialSrd521 = true,
        ),
        BackgroundCodexEntry(
            index = "artisan",
            name = "Artisan",
            tagline = "Guild Maker & Master of Craft",
            lore = "Raised among forges, looms, or workshops, you learned the value of honest steel and sharp bargaining. You spot shoddy work from across a tavern and know how to mend gear on the road.",
            atTheTable = "Starts with the highest pack gold (32 GP) and discounts on everyday supplies — great for resourceful builders.",
            abilityScores = listOf("STR", "DEX", "INT"),
            originFeatName = "Crafter",
            originFeatIndex = "crafter",
            originFeatSummary = "Gain 3 Artisan's Tool proficiencies, a 20% discount on non-magical gear, and the ability to fast-craft useful adventuring items after a Long Rest.",
            skills = listOf("Investigation", "Persuasion"),
            toolProficiency = "Artisan's Tools",
            startingPackGp = 32,
            starterGear = listOf(
                EquipmentEntry("Artisan's Tools", 1, "Tool", "Specialized workshop kit"),
                EquipmentEntry("Pouch", 2, "Gear", "Sturdy belt pouches"),
                EquipmentEntry("Traveler's Clothes", 1, "Gear", "Durable workshop travel wear"),
            ),
            iconRes = R.drawable.ic_gi_anvil,
            accentHex = 0xFFD98B4E,
        ),
        BackgroundCodexEntry(
            index = "charlatan",
            name = "Charlatan",
            tagline = "Silver-Tongued Schemer & Con Artist",
            lore = "You survived on charm, forged seals, and knowing what people want to believe. Whether passing as minor nobility or slipping a mark's purse, you always keep an escape plan up your sleeve.",
            atTheTable = "Shines in social intrigue, infiltration, and skill-heavy parties thanks to 3 extra skill proficiencies.",
            abilityScores = listOf("DEX", "CON", "CHA"),
            originFeatName = "Skilled",
            originFeatIndex = "skilled",
            originFeatSummary = "Gain proficiency in any 3 additional Skills or Tools of your choice, turning you into a versatile specialist.",
            skills = listOf("Deception", "Sleight of Hand"),
            toolProficiency = "Forgery Kit",
            startingPackGp = 15,
            starterGear = listOf(
                EquipmentEntry("Forgery Kit", 1, "Tool", "Seals, wax & counterfeit inks"),
                EquipmentEntry("Costume", 1, "Gear", "Disguise outfit for social cons"),
                EquipmentEntry("Fine Clothes", 1, "Gear", "High-society attire"),
            ),
            iconRes = R.drawable.ic_gi_quill_ink,
            accentHex = 0xFFC87CE8,
        ),
        BackgroundCodexEntry(
            index = "criminal",
            name = "Criminal",
            tagline = "Shadowed Scout & Streetwise Operator",
            lore = "Back alleys, whispered fences, and locked vaults taught you how the city truly breathes. You move lightly, read danger before blades are drawn, and never leave a room without spotting two exits.",
            atTheTable = "Adds your Proficiency Bonus to Initiative and lets you swap turn order with an ally — top tier for combat tempo.",
            abilityScores = listOf("DEX", "CON", "INT"),
            originFeatName = "Alert",
            originFeatIndex = "alert",
            originFeatSummary = "Add your Proficiency Bonus (+2 at Lv 1) to Initiative rolls, and swap your Initiative with a willing ally right after rolling.",
            skills = listOf("Sleight of Hand", "Stealth"),
            toolProficiency = "Thieves' Tools",
            startingPackGp = 16,
            starterGear = listOf(
                EquipmentEntry("Dagger", 2, "Weapon", "1d4 Piercing · Finesse, Light, Thrown"),
                EquipmentEntry("Thieves' Tools", 1, "Tool", "Pick locks & disarm traps"),
                EquipmentEntry("Crowbar", 1, "Gear", "Advantage on leverage checks"),
                EquipmentEntry("Pouch", 2, "Gear", "Concealed belt pouches"),
                EquipmentEntry("Traveler's Clothes", 1, "Gear", "Dark hooded street garb"),
            ),
            iconRes = R.drawable.ic_gi_hood,
            accentHex = 0xFF7B9EFF,
            isOfficialSrd521 = true,
        ),
        BackgroundCodexEntry(
            index = "entertainer",
            name = "Entertainer",
            tagline = "Tavern Storyteller & Stage Virtuoso",
            lore = "You grew up beneath stage lanterns and roaring crowds, turning ballads, acrobatics, and wit into coin and acclaim. Wherever you travel, a single song can turn suspicious strangers into fast friends.",
            atTheTable = "Gives your entire party Heroic Inspiration after every Short or Long Rest through inspiring performances.",
            abilityScores = listOf("STR", "DEX", "CHA"),
            originFeatName = "Musician",
            originFeatIndex = "musician",
            originFeatSummary = "Gain 3 Musical Instrument proficiencies and grant Heroic Inspiration to allies equal to your Proficiency Bonus after any Rest.",
            skills = listOf("Acrobatics", "Performance"),
            toolProficiency = "Musical Instrument",
            startingPackGp = 11,
            starterGear = listOf(
                EquipmentEntry("Musical Instrument", 1, "Tool", "Favorite performance instrument"),
                EquipmentEntry("Costume", 2, "Gear", "Stage outfits"),
                EquipmentEntry("Mirror", 1, "Gear", "Polished hand mirror"),
                EquipmentEntry("Perfume", 1, "Gear", "Fragrant vial"),
                EquipmentEntry("Traveler's Clothes", 1, "Gear", "Colorful road cloak"),
            ),
            iconRes = R.drawable.ic_gi_laurel_crown,
            accentHex = 0xFFF472B6,
        ),
        BackgroundCodexEntry(
            index = "farmer",
            name = "Farmer",
            tagline = "Hearty Homestead Hand & Earthwarden",
            lore = "Dawn-to-dusk labor in fields, barns, and wild borders built iron endurance in your bones. You know the moods of weather and beast alike, and you do not flinch when trouble marches down the lane.",
            atTheTable = "Massive early survivability: Tough adds +2 Max HP per level right from Level 1.",
            abilityScores = listOf("STR", "CON", "WIS"),
            originFeatName = "Tough",
            originFeatIndex = "tough",
            originFeatSummary = "Your Maximum Hit Points increase by +2 per character level (starting with +2 HP at Level 1 and +2 every level-up).",
            skills = listOf("Animal Handling", "Nature"),
            toolProficiency = "Carpenter's Tools",
            startingPackGp = 30,
            starterGear = listOf(
                EquipmentEntry("Sickle", 1, "Weapon", "1d4 Slashing · Light"),
                EquipmentEntry("Carpenter's Tools", 1, "Tool", "Woodworking & field repair"),
                EquipmentEntry("Healer's Kit", 1, "Gear", "10 uses · Homestead first aid"),
                EquipmentEntry("Iron Pot", 1, "Gear", "Camp cooking pot"),
                EquipmentEntry("Shovel", 1, "Gear", "Sturdy iron spade"),
                EquipmentEntry("Traveler's Clothes", 1, "Gear", "Weathered homestead boots & cloak"),
            ),
            iconRes = R.drawable.ic_gi_oak_leaf,
            accentHex = 0xFF56C972,
        ),
        BackgroundCodexEntry(
            index = "guard",
            name = "Guard",
            tagline = "Watchtower Sentinel & City Protector",
            lore = "Long nights on battlements and bustling market gates trained your eyes to catch the faintest glint of steel. You stand steady between danger and the innocent, ready to react the instant chaos erupts.",
            atTheTable = "Combines frontline perception with Alert's Initiative boost so tanks and defenders act first.",
            abilityScores = listOf("STR", "WIS", "CHA"),
            originFeatName = "Alert",
            originFeatIndex = "alert",
            originFeatSummary = "Add your Proficiency Bonus to Initiative rolls and swap turn order with a willing ally at the start of combat.",
            skills = listOf("Athletics", "Perception"),
            toolProficiency = "Gaming Set",
            startingPackGp = 12,
            starterGear = listOf(
                EquipmentEntry("Spear", 1, "Weapon", "1d6 Piercing (Versatile 1d8)"),
                EquipmentEntry("Light Crossbow", 1, "Weapon", "1d8 Piercing · Range 80/320"),
                EquipmentEntry("Crossbow Bolts", 20, "Ammunition", "Case of 20 bolts"),
                EquipmentEntry("Gaming Set", 1, "Tool", "Watchhouse dice or cards"),
                EquipmentEntry("Traveler's Clothes", 1, "Gear", "Sturdy patrol cloak"),
            ),
            iconRes = R.drawable.ic_gi_shield,
            accentHex = 0xFF66B8E8,
        ),
        BackgroundCodexEntry(
            index = "guide",
            name = "Guide",
            tagline = "Wilderness Pathfinder & Trailblazer",
            lore = "Untamed forests, mountain passes, and misty coasts have always been your true home. You read bent twigs and shifting winds like an open map, leading travelers safely where roads end.",
            atTheTable = "Grants primal Druid cantrips & Level 1 magic plus outdoor Stealth and Survival mastery.",
            abilityScores = listOf("DEX", "CON", "WIS"),
            originFeatName = "Magic Initiate",
            originFeatIndex = "magic-initiate",
            originFeatNote = "Druid",
            originFeatSummary = "Learn 2 Druid cantrips (like Shillelagh or Guidance) plus one Level 1 Druid spell (like Goodberry or Entangle) castable free once per Long Rest.",
            skills = listOf("Stealth", "Survival"),
            toolProficiency = "Cartographer's Tools",
            startingPackGp = 3,
            starterGear = listOf(
                EquipmentEntry("Shortbow", 1, "Weapon", "1d6 Piercing · Range 80/320"),
                EquipmentEntry("Arrows", 20, "Ammunition", "Quiver of 20 arrows"),
                EquipmentEntry("Cartographer's Tools", 1, "Tool", "Trail mapping instruments"),
                EquipmentEntry("Bedroll", 1, "Gear", "Warm trail bedroll"),
                EquipmentEntry("Tent", 1, "Gear", "Compact wilderness tent"),
            ),
            iconRes = R.drawable.ic_gi_compass,
            accentHex = 0xFF4CD97B,
        ),
        BackgroundCodexEntry(
            index = "hermit",
            name = "Hermit",
            tagline = "Secluded Seeker & Wild Herbalist",
            lore = "Away from noisy courts and markets, you spent seasons in quiet contemplation among peaks, woods, or ancient ruins. Solitude sharpened your spirit and taught you remedies forgotten by city folk.",
            atTheTable = "Turns any hero into a reliable field medic who can mend wounds with Healer's Kits and reroll low heal dice.",
            abilityScores = listOf("CON", "WIS", "CHA"),
            originFeatName = "Healer",
            originFeatIndex = "healer",
            originFeatSummary = "Use a Healer's Kit in combat to let an ally spend a Hit Die + your Proficiency Bonus to heal, and reroll 1s on your healing dice.",
            skills = listOf("Medicine", "Religion"),
            toolProficiency = "Herbalism Kit",
            startingPackGp = 16,
            starterGear = listOf(
                EquipmentEntry("Quarterstaff", 1, "Weapon", "1d6 Bludgeoning (Versatile 1d8)"),
                EquipmentEntry("Herbalism Kit", 1, "Tool", "Brew salves & healing tonics"),
                EquipmentEntry("Bedroll", 1, "Gear", "Weathered wool roll"),
                EquipmentEntry("Book of Philosophy", 1, "Gear", "Personal meditations & lore"),
                EquipmentEntry("Lamp", 1, "Gear", "Oil lamp + 3 flasks of oil"),
                EquipmentEntry("Traveler's Clothes", 1, "Gear", "Warm hooded cloak"),
            ),
            iconRes = R.drawable.ic_gi_health_potion,
            accentHex = 0xFF56D4A8,
        ),
        BackgroundCodexEntry(
            index = "merchant",
            name = "Merchant",
            tagline = "Caravan Trader & Shrewd Negotiator",
            lore = "You traveled dusty trade roads and bustling harbor bazaars, reading moods, weighing gold, and striking bargains across kingdoms. Luck and sharp instincts kept your wagons rolling through bandit country.",
            atTheTable = "Starts rich (22 GP) with Lucky's clutch d20 Advantage/Disadvantage points for critical moments.",
            abilityScores = listOf("CON", "INT", "CHA"),
            originFeatName = "Lucky",
            originFeatIndex = "lucky",
            originFeatSummary = "Gain Luck Points equal to your Proficiency Bonus per Long Rest to grant yourself Advantage on a d20 or impose Disadvantage on an enemy's attack.",
            skills = listOf("Animal Handling", "Persuasion"),
            toolProficiency = "Navigator's Tools",
            startingPackGp = 22,
            starterGear = listOf(
                EquipmentEntry("Navigator's Tools", 1, "Tool", "Trade route charts & dividers"),
                EquipmentEntry("Merchant's Scale", 1, "Gear", "Weigh gems & coins accurately"),
                EquipmentEntry("Pouch", 2, "Gear", "Heavy coin pouches"),
                EquipmentEntry("Fine Clothes", 1, "Gear", "Prosperous trader attire"),
            ),
            iconRes = R.drawable.ic_gi_gold_bar,
            accentHex = 0xFFF0C24B,
        ),
        BackgroundCodexEntry(
            index = "noble",
            name = "Noble",
            tagline = "Aristocratic Heir & Court Diplomat",
            lore = "Raised in manors of marble and candlelight, you were schooled in lineage, statecraft, and commanding presence. Whether upholding your house's honor or rebelling against it, you carry authority effortlessly.",
            atTheTable = "Generous 29 GP starting purse plus 3 bonus skills via Skilled — perfect for party faces and leaders.",
            abilityScores = listOf("STR", "INT", "CHA"),
            originFeatName = "Skilled",
            originFeatIndex = "skilled",
            originFeatSummary = "Gain proficiency in any 3 additional Skills or Tools of your choice to reflect your broad aristocratic tutoring.",
            skills = listOf("History", "Persuasion"),
            toolProficiency = "Gaming Set",
            startingPackGp = 29,
            starterGear = listOf(
                EquipmentEntry("Signet Ring", 1, "Gear", "Crest ring of your noble house"),
                EquipmentEntry("Fine Clothes", 1, "Gear", "Tailored court garments"),
                EquipmentEntry("Perfume", 1, "Gear", "Rare imported fragrance"),
                EquipmentEntry("Gaming Set", 1, "Tool", "Dragonchess or noble cards"),
            ),
            iconRes = R.drawable.ic_gi_crown,
            accentHex = 0xFFE8B84B,
        ),
        BackgroundCodexEntry(
            index = "sage",
            name = "Sage",
            tagline = "Arcane Scholar & Keeper of Lore",
            lore = "Countless nights among towering library stacks taught you to decipher dead tongues, star charts, and arcane theory. You venture out because the greatest mysteries cannot be answered from books alone.",
            atTheTable = "Unlocks bonus Wizard cantrips & a Level 1 spell (like Shield or Find Familiar) for any class.",
            abilityScores = listOf("CON", "INT", "WIS"),
            originFeatName = "Magic Initiate",
            originFeatIndex = "magic-initiate",
            originFeatNote = "Wizard",
            originFeatSummary = "Learn 2 Wizard cantrips plus one Level 1 Wizard spell (such as Shield or Find Familiar) castable free once per Long Rest.",
            skills = listOf("Arcana", "History"),
            toolProficiency = "Calligrapher's Supplies",
            startingPackGp = 8,
            starterGear = listOf(
                EquipmentEntry("Quarterstaff", 1, "Weapon", "1d6 Bludgeoning (Versatile 1d8)"),
                EquipmentEntry("Calligrapher's Supplies", 1, "Tool", "Sage Origin Tool"),
                EquipmentEntry("Book of History", 1, "Gear", "Annotated research tome"),
                EquipmentEntry("Parchment", 8, "Gear", "8 field-note sheets"),
                EquipmentEntry("Robe", 1, "Gear", "Scholar's hooded robe"),
            ),
            iconRes = R.drawable.ic_gi_spell_book,
            accentHex = 0xFFA67BFF,
            isOfficialSrd521 = true,
        ),
        BackgroundCodexEntry(
            index = "sailor",
            name = "Sailor",
            tagline = "Salt-Sprayed Mariner & Deck Brawler",
            lore = "You learned balance on pitching decks, read storms on the horizon, and held your own in rough portside taverns. Wherever water meets shore, you know the tides, the knots, and how to throw a punch.",
            atTheTable = "Great 20 GP starting purse plus Tavern Brawler for enhanced unarmed strikes, shoves, and improvised weapons.",
            abilityScores = listOf("STR", "DEX", "WIS"),
            originFeatName = "Tavern Brawler",
            originFeatIndex = "tavern-brawler",
            originFeatSummary = "Unarmed Strikes deal 1d4 + STR damage (rerolling 1s), push foes 5 ft once per turn, and grant proficiency with improvised weapons.",
            skills = listOf("Acrobatics", "Perception"),
            toolProficiency = "Navigator's Tools",
            startingPackGp = 20,
            starterGear = listOf(
                EquipmentEntry("Dagger", 1, "Weapon", "1d4 Piercing · Sailor's belt knife"),
                EquipmentEntry("Navigator's Tools", 1, "Tool", "Sextant & sea charts"),
                EquipmentEntry("Rope", 1, "Gear", "50 feet of sturdy hemp rope"),
                EquipmentEntry("Traveler's Clothes", 1, "Gear", "Salt-worn sea coat"),
            ),
            iconRes = R.drawable.ic_gi_fist,
            accentHex = 0xFF4DA3FF,
        ),
        BackgroundCodexEntry(
            index = "scribe",
            name = "Scribe",
            tagline = "Archivist, Clerk & Codebreaker",
            lore = "In royal chancelleries, guild halls, or wizard scriptoriums, your eye caught every forged clause and hidden cipher. You enter adventures with razor-sharp deductive instincts and a knack for uncovering secrets.",
            atTheTable = "Ideal for investigators and tacticians with Investigation, Perception, and 3 bonus skills via Skilled.",
            abilityScores = listOf("DEX", "INT", "WIS"),
            originFeatName = "Skilled",
            originFeatIndex = "skilled",
            originFeatSummary = "Gain proficiency in any 3 additional Skills or Tools of your choice, broadening your investigative toolkit.",
            skills = listOf("Investigation", "Perception"),
            toolProficiency = "Calligrapher's Supplies",
            startingPackGp = 23,
            starterGear = listOf(
                EquipmentEntry("Calligrapher's Supplies", 1, "Tool", "Fine quills, ink & nibs"),
                EquipmentEntry("Fine Clothes", 1, "Gear", "Neat guild clerk attire"),
                EquipmentEntry("Lamp", 1, "Gear", "Bright reading lantern"),
                EquipmentEntry("Parchment", 12, "Gear", "12 archival sheets"),
            ),
            iconRes = R.drawable.ic_gi_scroll_unfurled,
            accentHex = 0xFFC4A886,
        ),
        BackgroundCodexEntry(
            index = "soldier",
            name = "Soldier",
            tagline = "Campaign Veteran & Frontline Vanguard",
            lore = "Drilled in shield walls, forced marches, and battlefield tactics, you learned to keep your head when arrows fly. Scars and campfire stories bind you to your comrades whenever steel meets steel.",
            atTheTable = "Boosts weapon damage reliability via Savage Attacker and comes packed with both melee & ranged starter gear.",
            abilityScores = listOf("STR", "DEX", "CON"),
            originFeatName = "Savage Attacker",
            originFeatIndex = "savage-attacker",
            originFeatSummary = "Once per turn when you hit with a weapon attack, roll the weapon's damage dice twice and use whichever roll is higher.",
            skills = listOf("Athletics", "Intimidation"),
            toolProficiency = "Gaming Set",
            startingPackGp = 14,
            starterGear = listOf(
                EquipmentEntry("Spear", 1, "Weapon", "1d6 Piercing (Versatile 1d8)"),
                EquipmentEntry("Shortbow", 1, "Weapon", "1d6 Piercing · Range 80/320"),
                EquipmentEntry("Arrows", 20, "Ammunition", "Quiver of 20 arrows"),
                EquipmentEntry("Gaming Set", 1, "Tool", "Campfire dice or cards"),
                EquipmentEntry("Healer's Kit", 1, "Gear", "10 uses · Stabilize dying allies"),
            ),
            iconRes = R.drawable.ic_gi_crossed_swords,
            accentHex = 0xFFE85A4F,
            isOfficialSrd521 = true,
        ),
        BackgroundCodexEntry(
            index = "wayfarer",
            name = "Wayfarer",
            tagline = "Street Survivor & Wandering Free Spirit",
            lore = "Growing up between city alleys and open highways taught you to rely on quick wits, nimble fingers, and sheer good fortune. You travel light, trust slowly, and always land on your feet.",
            atTheTable = "Combines Stealth, Insight, and Thieves' Tools with Lucky's clutch rerolls for daring escapes.",
            abilityScores = listOf("DEX", "WIS", "CHA"),
            originFeatName = "Lucky",
            originFeatIndex = "lucky",
            originFeatSummary = "Spend Luck Points (equal to Proficiency Bonus per Long Rest) for Advantage on a d20 roll or to force Disadvantage on an incoming attack.",
            skills = listOf("Insight", "Stealth"),
            toolProficiency = "Thieves' Tools",
            startingPackGp = 16,
            starterGear = listOf(
                EquipmentEntry("Dagger", 2, "Weapon", "1d4 Piercing · Finesse, Light, Thrown"),
                EquipmentEntry("Thieves' Tools", 1, "Tool", "Lockpicks & nimble wire"),
                EquipmentEntry("Bedroll", 1, "Gear", "Lightweight road roll"),
                EquipmentEntry("Pouch", 2, "Gear", "Belt pouches"),
                EquipmentEntry("Traveler's Clothes", 1, "Gear", "Patched travel cloak"),
            ),
            iconRes = R.drawable.ic_gi_boots,
            accentHex = 0xFF38C6B4,
        ),
    )

    private val byKey: Map<String, BackgroundCodexEntry> =
        all.associateBy { it.name.lowercase() } + all.associateBy { it.index.lowercase() }

    fun find(nameOrIndex: String): BackgroundCodexEntry? =
        byKey[nameOrIndex.lowercase().trim()]

    fun startingGoldFor(backgroundName: String, pureGoldPackage: Boolean): Int {
        val entry = find(backgroundName)
        return if (pureGoldPackage) {
            entry?.pureGoldGp ?: 50
        } else {
            entry?.startingPackGp ?: 10
        }
    }

    fun mergeWithSrd(officialSrdBackgrounds: List<SrdBackground>): List<SrdBackground> {
        val byIndex = linkedMapOf<String, SrdBackground>()
        officialSrdBackgrounds.forEach { bg -> byIndex[bg.index.lowercase()] = bg }
        all.forEach { entry ->
            val key = entry.index.lowercase()
            if (key !in byIndex) {
                byIndex[key] = entry.toSrdBackground()
            }
        }
        return byIndex.values.sortedBy { it.name }
    }
}
