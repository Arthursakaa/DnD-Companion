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
 * Modular 2D Paper-Doll Avatar customization configuration (Gender, Hair, Class Outfit, Held Weapon).
 * Persisted cleanly inside character_profiles.bio jsonb without requiring a schema migration.
 */
@Serializable
data class AvatarAppearance(
    val gender: String = "male",
    @SerialName("hair_style") val hairStyle: String = "spiky",
    @SerialName("hair_color") val hairColor: String = "#3B2820",
    @SerialName("eye_color") val eyeColor: String = "#2B7A5B",
    @SerialName("skin_tone") val skinTone: String = "default",
    @SerialName("expression") val expression: String = "determined",
    @SerialName("cloak_color") val cloakColor: String = "none",
    @SerialName("cosmetic_accessory") val cosmeticAccessory: String = "none",
    @SerialName("outfit_style") val outfitStyle: String = "",
    @SerialName("weapon_id") val weaponId: String = "",
    @SerialName("equipped_weapon_name") val equippedWeaponName: String = "",
    @SerialName("equipped_armor_name") val equippedArmorName: String = "",
    @SerialName("equipped_utility_name") val equippedUtilityName: String = "",
    @SerialName("equipped_accessory_name") val equippedAccessoryName: String = "",
) {
    companion object {
        fun defaultWeaponForClass(className: String): String = when (className.lowercase().trim()) {
            "barbarian" -> "greataxe"
            "bard" -> "dagger"
            "cleric" -> "mace"
            "druid" -> "staff"
            "fighter" -> "longsword"
            "monk" -> "quarterstaff"
            "paladin" -> "greatsword"
            "ranger" -> "bow"
            "rogue" -> "dagger"
            "sorcerer" -> "fire_magic"
            "warlock" -> "staff"
            "wizard" -> "staff"
            else -> "longsword"
        }

        fun weaponIdFromItemName(itemName: String): String {
            val lower = itemName.lowercase().trim()
            return when {
                lower.isBlank() -> "none"
                "greatsword" in lower -> "greatsword"
                "longsword" in lower || "shortsword" in lower || "scimitar" in lower || "rapier" in lower || "sword" in lower -> "longsword"
                "greataxe" in lower || "battleaxe" in lower || "handaxe" in lower || "axe" in lower -> "greataxe"
                "longbow" in lower || "shortbow" in lower || "crossbow" in lower || "bow" in lower -> "bow"
                "dagger" in lower -> "dagger"
                "mace" in lower || "warhammer" in lower || "morningstar" in lower -> "mace"
                "quarterstaff" in lower -> "quarterstaff"
                "staff" in lower || "arcane focus" in lower || "spellbook" in lower || "wand" in lower || "holy symbol" in lower -> "staff"
                "fire" in lower -> "fire_magic"
                else -> "longsword"
            }
        }

        fun offHandIdFromItemName(itemName: String): String {
            val lower = itemName.lowercase().trim()
            return when {
                lower.isBlank() || lower == "none" -> "none"
                "shield" in lower || "buckler" in lower -> "shield"
                "dagger" in lower -> "dagger"
                "shortsword" in lower || "scimitar" in lower || "rapier" in lower || "sword" in lower -> "shortsword"
                "handaxe" in lower || "axe" in lower -> "handaxe"
                "spellbook" in lower || "tome" in lower || "grimoire" in lower || "book" in lower -> "spellbook"
                "holy symbol" in lower || "amulet" in lower || "emblem" in lower || "reliquary" in lower -> "holy_symbol"
                "arcane focus" in lower || "orb" in lower || "crystal" in lower || "wand" in lower || "focus" in lower -> "arcane_orb"
                "lantern" in lower || "torch" in lower || "lamp" in lower -> "lantern"
                else -> "none"
            }
        }

        fun defaultWeaponLabelForClass(className: String): Triple<String, String, String> = when (className.lowercase().trim()) {
            "barbarian" -> Triple("Greataxe", "1d12 Slashing · Heavy, Two-Handed", "greataxe")
            "bard" -> Triple("Dagger", "1d4 Piercing · Finesse, Light", "dagger")
            "cleric" -> Triple("Mace", "1d6 Bludgeoning · Simple Melee", "mace")
            "druid" -> Triple("Druidic Staff", "1d6 Bludgeoning · Primal Focus", "staff")
            "fighter" -> Triple("Longsword", "1d8 Slashing · Versatile (1d10)", "longsword")
            "monk" -> Triple("Quarterstaff", "1d6 Bludgeoning · Versatile (1d8)", "quarterstaff")
            "paladin" -> Triple("Greatsword", "2d6 Slashing · Heavy, Two-Handed", "greatsword")
            "ranger" -> Triple("Longbow", "1d8 Piercing · Range 150/600, Two-Handed", "bow")
            "rogue" -> Triple("Dagger", "1d4 Piercing · Finesse, Light, Thrown", "dagger")
            "sorcerer" -> Triple("Arcane Flame", "Innate Fire & Cantrip Focus", "fire_magic")
            "warlock" -> Triple("Arcane Staff", "1d6 Bludgeoning · Pact Focus", "staff")
            "wizard" -> Triple("Arcane Staff", "1d6 Bludgeoning · Arcane Focus", "staff")
            else -> Triple("Longsword", "1d8 Slashing · Versatile (1d10)", "longsword")
        }

        fun weaponIdFromEquipment(equipment: List<EquipmentEntry>, fallbackClass: String): String {
            val names = equipment.map { it.name.lowercase() }
            return when {
                names.any { "greatsword" in it } -> "greatsword"
                names.any { "longsword" in it || "shortsword" in it || "scimitar" in it || "rapier" in it } -> "longsword"
                names.any { "greataxe" in it || "battleaxe" in it || "handaxe" in it } -> "greataxe"
                names.any { "longbow" in it || "shortbow" in it || "crossbow" in it } -> "bow"
                names.any { "dagger" in it } -> "dagger"
                names.any { "mace" in it || "warhammer" in it } -> "mace"
                names.any { "quarterstaff" in it } -> "quarterstaff"
                names.any { "staff" in it || "arcane focus" in it || "spellbook" in it } -> "staff"
                else -> defaultWeaponForClass(fallbackClass)
            }
        }
    }
}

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
    val subspecies: String = "",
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
    val alignment: String = "",
    val originFeat: String = "",
    val spellcastingAbility: String = "",
    val preparedSpells: List<String> = emptyList(),
    val savingThrowProficiencies: List<String> = emptyList(),
    val skillProficiencies: List<String> = emptyList(),
    val toolProficiencies: List<String> = emptyList(),
    val languages: List<String> = listOf("Common"),
    @SerialName("avatar_appearance") val avatarAppearance: AvatarAppearance? = null,
    @SerialName("avatar_preset_id") val avatarPresetId: String = "species_human_card",
    @SerialName("crest_trim") val crestTrim: String = "brass",
    @SerialName("is_draft") val isDraft: Boolean = true,
    @SerialName("is_archived") val isArchived: Boolean = false,
) {
    fun resolvedAvatarAppearance(): AvatarAppearance {
        val raw = avatarAppearance ?: AvatarAppearance()
        val resolvedOutfit = raw.outfitStyle.ifBlank {
            className.lowercase().trim().ifBlank { "fighter" }
        }
        val resolvedWeapon = raw.weaponId.ifBlank {
            AvatarAppearance.weaponIdFromEquipment(equipment, className)
        }
        return raw.copy(
            gender = if (raw.gender.equals("female", ignoreCase = true)) "female" else "male",
            outfitStyle = resolvedOutfit,
            weaponId = resolvedWeapon,
        )
    }

    val coinPouch: CoinPouch
        get() = CoinPouchCodec.extract(equipment)

    val visibleEquipment: List<EquipmentEntry>
        get() = CoinPouchCodec.visibleEquipment(equipment)

    fun abilityScoreByAbbr(abbr: String): Int = when (abbr.uppercase().trim()) {
        "STR" -> strength
        "DEX" -> dexterity
        "CON" -> constitution
        "INT" -> intelligence
        "WIS" -> wisdom
        "CHA" -> charisma
        else -> 10
    }
}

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
    @SerialName("basic_inventory") val basicInventory: List<EquipmentEntry> = emptyList(),
    @SerialName("extra_visibility") val extraVisibility: String = "public",
) {
    val healthTier: HealthTier
        get() = healthTierForHp(currentHp, maxHp)

    val coinPouch: CoinPouch
        get() = CoinPouchCodec.extract(basicInventory)

    val pendingCoinRequests: List<CoinRequest>
        get() = CoinPouchCodec.extractRequests(basicInventory)

    val visibleInventory: List<EquipmentEntry>
        get() = CoinPouchCodec.visibleEquipment(basicInventory)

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
    val activeSessionNumber: Int? = null,
    val memberCount: Int = 1,
    val activePartyCount: Int = 0,
    val assignedCharacterId: Long? = null,
    val assignedHeroLevel: Int? = null,
    val assignedHeroCurrentHp: Int? = null,
    val assignedHeroMaxHp: Int? = null,
    val sceneBannerKey: String? = null,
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
    hasDwarvenToughness: Boolean = false,
    hasToughFeat: Boolean = false,
): Int {
    val clampedLevel = level.coerceIn(1, 20)
    val conMod = abilityModifier(constitutionScore)
    val bonusPerLevel = (if (hasDwarvenToughness) 1 else 0) + (if (hasToughFeat) 2 else 0)
    val level1Hp = (hitDie + conMod).coerceAtLeast(1) + bonusPerLevel
    if (clampedLevel == 1) return level1Hp
    val perLevelGain = ((hitDie / 2) + 1 + conMod).coerceAtLeast(1) + bonusPerLevel
    return level1Hp + (clampedLevel - 1) * perLevelGain
}

/**
 * D&D 5e (2024) Initiative modifier: DEX mod + Proficiency Bonus if hero holds the Alert Origin Feat.
 */
fun calculateDnd2024InitiativeBonus(
    dexterityScore: Int,
    level: Int,
    originFeat: String,
): Int {
    val dexMod = abilityModifier(dexterityScore)
    val alertBonus = if (originFeat.equals("Alert", ignoreCase = true)) {
        proficiencyBonusForLevel(level)
    } else {
        0
    }
    return dexMod + alertBonus
}

fun calculateDnd2024SkillBonus(
    abilityScore: Int,
    level: Int,
    isProficient: Boolean,
): Int = abilityModifier(abilityScore) + if (isProficient) proficiencyBonusForLevel(level) else 0

fun calculateDnd2024SpellSaveDc(abilityScore: Int, level: Int): Int =
    8 + proficiencyBonusForLevel(level) + abilityModifier(abilityScore)

fun calculateDnd2024SpellAttackBonus(abilityScore: Int, level: Int): Int =
    proficiencyBonusForLevel(level) + abilityModifier(abilityScore)

fun formatSignedModifier(mod: Int): String = if (mod >= 0) "+$mod" else "$mod"
