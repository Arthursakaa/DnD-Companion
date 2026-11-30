package com.dndcompanion

import com.dndcompanion.core.data.rules.Dnd2024RulesEngine
import com.dndcompanion.core.model.EquipmentEntry
import com.dndcompanion.core.model.calculateDnd2024InitiativeBonus
import com.dndcompanion.core.model.calculateDnd2024MaxHp
import com.dndcompanion.core.model.calculateDnd2024SkillBonus
import com.dndcompanion.core.model.calculateDnd2024SpellAttackBonus
import com.dndcompanion.core.model.calculateDnd2024SpellSaveDc
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Verifies D&D 5e (2024 / SRD 5.2.1) character creation and sheet math:
 * HP with Dwarven Toughness, Alert Initiative, Armor Class & Unarmored Defense,
 * Class Standard Array allocation, Speed lineages, and Spellcasting DC/Attack.
 */
class Dnd2024RulesEngineTest {

    @Test
    fun maxHpWithDwarvenToughnessAndToughFeatScalesPerLevel() {
        // Fighter (d10), CON 14 (+2), Level 1 -> 12 HP; with Dwarven Toughness -> 13 HP
        assertEquals(12, calculateDnd2024MaxHp(hitDie = 10, constitutionScore = 14, level = 1))
        assertEquals(
            13,
            calculateDnd2024MaxHp(
                hitDie = 10,
                constitutionScore = 14,
                level = 1,
                hasDwarvenToughness = true,
            ),
        )

        // Level 5 Fighter (d10), CON 14 (+2):
        // Lv1 = 10 + 2 = 12; Lv2..5 = 4 * (6 + 2) = 32 -> 44 base; +5 Dwarven Toughness = 49
        assertEquals(44, calculateDnd2024MaxHp(hitDie = 10, constitutionScore = 14, level = 5))
        assertEquals(
            49,
            calculateDnd2024MaxHp(
                hitDie = 10,
                constitutionScore = 14,
                level = 5,
                hasDwarvenToughness = true,
            ),
        )
        // With Tough (+2/lv) as well -> +15 total at Lv5 = 59
        assertEquals(
            59,
            calculateDnd2024MaxHp(
                hitDie = 10,
                constitutionScore = 14,
                level = 5,
                hasDwarvenToughness = true,
                hasToughFeat = true,
            ),
        )
    }

    @Test
    fun alertOriginFeatAddsProficiencyBonusToInitiative() {
        // DEX 16 (+3)
        assertEquals(3, calculateDnd2024InitiativeBonus(dexterityScore = 16, level = 1, originFeat = "Savage Attacker"))
        // Criminal (Alert) adds PB (+2 at Lv1 -> +5, +3 at Lv5 -> +6)
        assertEquals(5, calculateDnd2024InitiativeBonus(dexterityScore = 16, level = 1, originFeat = "Alert"))
        assertEquals(6, calculateDnd2024InitiativeBonus(dexterityScore = 16, level = 5, originFeat = "Alert"))
    }

    @Test
    fun armorClassRespectsArmorLimitsShieldsAndUnarmoredDefense() {
        // Fighter in Chain Mail (16) + Shield (+2) = 18 even with DEX 16
        val fighterAc = Dnd2024RulesEngine.calculateArmorClass(
            className = "Fighter",
            dexterity = 16,
            constitution = 14,
            wisdom = 10,
            equipment = listOf(
                EquipmentEntry("Chain Mail", 1, "Armor"),
                EquipmentEntry("Shield", 1, "Shield"),
            ),
        )
        assertEquals(18, fighterAc.totalAc)

        // Cleric in Chain Shirt (13 + max 2 DEX) + Shield (+2) with DEX 18 (+4 -> capped at +2) = 17
        val clericAc = Dnd2024RulesEngine.calculateArmorClass(
            className = "Cleric",
            dexterity = 18,
            constitution = 14,
            wisdom = 16,
            equipment = listOf(
                EquipmentEntry("Chain Shirt", 1, "Armor"),
                EquipmentEntry("Shield", 1, "Shield"),
            ),
        )
        assertEquals(17, clericAc.totalAc)

        // Barbarian Unarmored Defense: 10 + DEX(14->+2) + CON(16->+3) + Shield(+2) = 17
        val barbAc = Dnd2024RulesEngine.calculateArmorClass(
            className = "Barbarian",
            dexterity = 14,
            constitution = 16,
            wisdom = 10,
            equipment = listOf(EquipmentEntry("Shield", 1, "Shield")),
        )
        assertEquals(17, barbAc.totalAc)

        // Monk Unarmored Defense: 10 + DEX(16->+3) + WIS(16->+3) = 16 (ignores Shield)
        val monkAc = Dnd2024RulesEngine.calculateArmorClass(
            className = "Monk",
            dexterity = 16,
            constitution = 12,
            wisdom = 16,
            equipment = listOf(EquipmentEntry("Shield", 1, "Shield")),
        )
        assertEquals(16, monkAc.totalAc)
    }

    @Test
    fun standardArrayAndSpeedAndSpellcastingMatchDnd2024Rules() {
        val wizardArray = Dnd2024RulesEngine.recommendedStandardArrayMap("Wizard")
        assertEquals(15, wizardArray["INT"])
        assertEquals(14, wizardArray["CON"])

        val monkArray = Dnd2024RulesEngine.recommendedStandardArrayMap("Monk")
        assertEquals(15, monkArray["DEX"])
        assertEquals(14, monkArray["WIS"])

        assertEquals(35, Dnd2024RulesEngine.effectiveSpeedFt("Elf", "Wood Elf", 30))
        assertEquals(35, Dnd2024RulesEngine.effectiveSpeedFt("Goliath", "", 30))
        assertEquals(30, Dnd2024RulesEngine.effectiveSpeedFt("Dwarf", "", 30))

        // Level 5 Wizard with INT 18 (+4), PB +3 -> DC 15, Attack +7
        assertEquals(15, calculateDnd2024SpellSaveDc(abilityScore = 18, level = 5))
        assertEquals(7, calculateDnd2024SpellAttackBonus(abilityScore = 18, level = 5))
        assertEquals(6, calculateDnd2024SkillBonus(abilityScore = 16, level = 5, isProficient = true))
        assertEquals(3, calculateDnd2024SkillBonus(abilityScore = 16, level = 5, isProficient = false))

        val gear = Dnd2024RulesEngine.startingEquipmentFor("Cleric", "Acolyte")
        assertTrue(gear.any { it.name == "Mace" })
        assertTrue(gear.any { it.name == "Holy Symbol" })
    }
}
