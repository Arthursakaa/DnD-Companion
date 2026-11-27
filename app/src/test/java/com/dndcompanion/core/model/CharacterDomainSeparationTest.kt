package com.dndcompanion.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Verifies Core MVP domain invariants (AGENTS.md §5, Decisions 2, 7, 102):
 * 1. Global CharacterProfile stays strictly isolated from per-campaign CampaignCharacterState updates.
 * 2. D&D 5e (2024 / SRD 5.2.1) ability modifier, proficiency bonus, HP clamping, and health tiers.
 */
class CharacterDomainSeparationTest {

    @Test
    fun dmCampaignUpdatesNeverMutateGlobalCharacterProfile() {
        val globalProfile = CharacterProfile(
            id = 101L,
            ownerUserId = "user-player-1",
            name = "Lyra Moonwhisper",
            species = "Elf",
            className = "Ranger",
            baseLevel = 1,
            dexterity = 16,
            isDraft = false,
        )

        val campaignAState = CampaignCharacterState(
            id = 501L,
            campaignId = 10L,
            characterProfileId = globalProfile.id,
            playerUserId = globalProfile.ownerUserId,
            currentHp = 28,
            maxHp = 28,
            campaignLevel = 3,
        )

        val campaignBState = CampaignCharacterState(
            id = 502L,
            campaignId = 20L,
            characterProfileId = globalProfile.id,
            playerUserId = globalProfile.ownerUserId,
            currentHp = 12,
            maxHp = 12,
            campaignLevel = 1,
        )

        val updatedCampaignA = applyDmLevelUpdate(
            applyDmHpDelta(campaignAState, -20),
            newLevel = 4,
        )

        // Campaign A updated independently
        assertEquals(8, updatedCampaignA.currentHp)
        assertEquals(HealthTier.BLOODIED, updatedCampaignA.healthTier)
        assertEquals(4, updatedCampaignA.campaignLevel)

        // Global CharacterProfile and Campaign B remain completely untouched
        assertEquals(1, globalProfile.baseLevel)
        assertEquals(12, campaignBState.currentHp)
        assertEquals(1, campaignBState.campaignLevel)
        assertEquals(HealthTier.HEALTHY, campaignBState.healthTier)
    }

    @Test
    fun healingFromZeroHpClearsDeathSavingThrows() {
        val dyingState = CampaignCharacterState(
            id = 503L,
            campaignId = 10L,
            characterProfileId = 101L,
            playerUserId = "user-player-1",
            currentHp = 0,
            maxHp = 30,
            deathSaveSuccesses = 2,
            deathSaveFailures = 1,
        )

        assertTrue(dyingState.isDyingOrHasDeathSaves)
        assertEquals(HealthTier.CRITICAL, dyingState.healthTier)

        val healedState = applyDmHpDelta(dyingState, +7)
        assertEquals(7, healedState.currentHp)
        assertEquals(0, healedState.deathSaveSuccesses)
        assertEquals(0, healedState.deathSaveFailures)
        assertFalse(healedState.isDyingOrHasDeathSaves)
    }

    @Test
    fun dnd2024AbilityModifierAndProficiencyBonusMath() {
        assertEquals(-1, abilityModifier(8))
        assertEquals(-1, abilityModifier(9))
        assertEquals(0, abilityModifier(10))
        assertEquals(0, abilityModifier(11))
        assertEquals(3, abilityModifier(16))
        assertEquals(5, abilityModifier(20))

        assertEquals(2, proficiencyBonusForLevel(1))
        assertEquals(2, proficiencyBonusForLevel(4))
        assertEquals(3, proficiencyBonusForLevel(5))
        assertEquals(4, proficiencyBonusForLevel(9))
        assertEquals(5, proficiencyBonusForLevel(13))
        assertEquals(6, proficiencyBonusForLevel(17))
        assertEquals(6, proficiencyBonusForLevel(20))
    }

    @Test
    fun dnd2024StartingMaxHpAndModifierFormatting() {
        // Level 1 Fighter (d10) with CON 14 (+2) = 12 HP
        assertEquals(12, calculateDnd2024MaxHp(hitDie = 10, constitutionScore = 14, level = 1))
        // Level 5 Fighter (d10) with CON 14 (+2) = 12 + 4 * (6 + 2) = 44 HP
        assertEquals(44, calculateDnd2024MaxHp(hitDie = 10, constitutionScore = 14, level = 5))
        // Level 1 Wizard (d6) with CON 6 (-2) = 4 HP
        assertEquals(4, calculateDnd2024MaxHp(hitDie = 6, constitutionScore = 6, level = 1))
        // Negative CON never drops per-level gain below 1
        assertEquals(5, calculateDnd2024MaxHp(hitDie = 6, constitutionScore = 1, level = 5))

        assertEquals("+3", formatSignedModifier(3))
        assertEquals("+0", formatSignedModifier(0))
        assertEquals("-2", formatSignedModifier(-2))
    }
}
