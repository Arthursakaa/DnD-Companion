package com.dndcompanion.core.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlin.math.floor

enum class CampaignStatus {
    ACTIVE,
    ARCHIVED,
}

enum class CampaignRole {
    DM,
    PLAYER,
}

enum class EffectCategory {
    STANDARD,
    CUSTOM,
    COSMETIC,
}

enum class HealthTier {
    HEALTHY,
    BLOODIED,
    CRITICAL,
}

enum class ExtraVisibility {
    PUBLIC,
    PRIVATE,
}

sealed interface SyncState {
    data object Synced : SyncState
    data object Saving : SyncState
    data class OfflineCached(val message: String) : SyncState
    data class FailedToSave(val message: String) : SyncState
}

@Serializable
data class EquipmentEntry(
    val name: String,
    val quantity: Int = 1,
    val category: String = "Gear",
    val notes: String = "",
)

/**
 * Reusable global Character Profile (Decision 2, FR-04, FR-05).
 * Never mutated by campaign-specific HP, Death Saves, or DM Level updates.
 */
@Serializable
data class CharacterProfile(
    val id: Long,
    @SerialName("owner_user_id") val ownerUserId: String,
    val name: String,
    val species: String = "",
    val background: String = "",
    @SerialName("class_name") val className: String = "",
    @SerialName("base_level") val baseLevel: Int = 1,
    val strength: Int = 10,
    val dexterity: Int = 10,
    val constitution: Int = 10,
    val intelligence: Int = 10,
    val wisdom: Int = 10,
    val charisma: Int = 10,
    val baseMaxHp: Int = 10,
    val baseAc: Int = 10,
    val speedFt: Int = 30,
    val hitDice: String = "1d8",
    val equipment: List<EquipmentEntry> = emptyList(),
    val backstory: String = "",
    @SerialName("avatar_preset_id") val avatarPresetId: String = "species_human_card",
    @SerialName("crest_trim") val crestTrim: String = "brass",
    @SerialName("is_draft") val isDraft: Boolean = true,
    @SerialName("is_archived") val isArchived: Boolean = false,
)

/**
 * Campaign-specific runtime state for a character (Decision 2, FR-07, Owner Lock 1).
 * Strictly isolated from CharacterProfile so a hero can have different HP, level,
 * Death Saves, and conditions in different campaigns without cross-campaign leakage.
 */
@Serializable
data class CampaignCharacterState(
    val id: Long,
    @SerialName("campaign_id") val campaignId: Long,
    @SerialName("character_profile_id") val characterProfileId: Long,
    @SerialName("player_user_id") val playerUserId: String,
    @SerialName("is_active_in_campaign") val isActiveInCampaign: Boolean = true,
    @SerialName("current_hp") val currentHp: Int,
    @SerialName("max_hp") val maxHp: Int,
    @SerialName("temp_hp") val tempHp: Int = 0,
    @SerialName("campaign_level") val campaignLevel: Int = 1,
    @SerialName("death_save_successes") val deathSaveSuccesses: Int = 0,
    @SerialName("death_save_failures") val deathSaveFailures: Int = 0,
    @SerialName("extra_visibility") val extraVisibility: String = "public",
) {
    val healthTier: HealthTier
        get() = healthTierForHp(currentHp, maxHp)

    val isDyingOrHasDeathSaves: Boolean
        get() = currentHp <= 0 || deathSaveSuccesses > 0 || deathSaveFailures > 0
}

/**
 * Author-only Private Character Note (Decision 103).
 * Stored in an isolated PostgreSQL table so even the Campaign DM can never read it.
 */
@Serializable
data class PrivateCharacterNote(
    val id: Long,
    @SerialName("campaign_character_state_id") val campaignCharacterStateId: Long,
    @SerialName("author_user_id") val authorUserId: String,
    val content: String,
)

@Serializable
data class CampaignSummary(
    val id: Long,
    val name: String,
    val status: String = "active",
    @SerialName("max_players") val maxPlayers: Int = 6,
    @SerialName("invite_code") val inviteCode: String = "",
    @SerialName("invite_enabled") val inviteEnabled: Boolean = true,
    val role: CampaignRole = CampaignRole.PLAYER,
    val hasActiveSession: Boolean = false,
    val memberCount: Int = 1,
) {
    val campaignStatus: CampaignStatus
        get() = if (status.equals("archived", ignoreCase = true)) {
            CampaignStatus.ARCHIVED
        } else {
            CampaignStatus.ACTIVE
        }
}

@Serializable
data class StatusEffect(
    val id: Long,
    @SerialName("campaign_id") val campaignId: Long,
    @SerialName("target_type") val targetType: String,
    @SerialName("target_id") val targetId: Long,
    val category: String,
    val name: String,
    val source: String = "",
    val description: String = "",
    @SerialName("duration_value") val durationValue: Int? = null,
    @SerialName("duration_unit") val durationUnit: String = "indefinite",
    @SerialName("is_expired") val isExpired: Boolean = false,
) {
    val effectCategory: EffectCategory
        get() = when (category.lowercase()) {
            "custom" -> EffectCategory.CUSTOM
            "cosmetic" -> EffectCategory.COSMETIC
            else -> EffectCategory.STANDARD
        }
}

/**
 * Pure D&D 5e (2024 / SRD 5.2.1) math helpers decoupled from UI & network.
 */
fun abilityModifier(score: Int): Int = floor((score - 10) / 2.0).toInt()

fun proficiencyBonusForLevel(level: Int): Int {
    val clamped = level.coerceIn(1, 20)
    return 2 + ((clamped - 1) / 4)
}

fun healthTierForHp(currentHp: Int, maxHp: Int): HealthTier {
    if (currentHp <= 0) return HealthTier.CRITICAL
    if (maxHp <= 0) return HealthTier.CRITICAL
    return if (currentHp * 2 <= maxHp) HealthTier.BLOODIED else HealthTier.HEALTHY
}

fun applyDmHpDelta(
    state: CampaignCharacterState,
    delta: Int,
): CampaignCharacterState {
    val nextHp = (state.currentHp + delta).coerceIn(0, state.maxHp)
    return if (nextHp > 0 && state.currentHp == 0) {
        state.copy(
            currentHp = nextHp,
            deathSaveSuccesses = 0,
            deathSaveFailures = 0,
        )
    } else {
        state.copy(currentHp = nextHp)
    }
}

fun applyDmLevelUpdate(
    state: CampaignCharacterState,
    newLevel: Int,
): CampaignCharacterState = state.copy(campaignLevel = newLevel.coerceIn(1, 20))

/**
 * D&D 5e (2024) standard fixed starting HP calculation:
 * Level 1 = max(1, hitDie + CON mod); subsequent levels = avg(hitDie/2 + 1) + CON mod (min 1/level).
 */
fun calculateDnd2024MaxHp(
    hitDie: Int,
    constitutionScore: Int,
    level: Int,
): Int {
    val clampedLevel = level.coerceIn(1, 20)
    val conMod = abilityModifier(constitutionScore)
    val level1Hp = (hitDie + conMod).coerceAtLeast(1)
    if (clampedLevel == 1) return level1Hp
    val perLevelGain = ((hitDie / 2) + 1 + conMod).coerceAtLeast(1)
    return level1Hp + (clampedLevel - 1) * perLevelGain
}

fun formatSignedModifier(mod: Int): String = if (mod >= 0) "+$mod" else "$mod"
