package com.dndcompanion.core.data.repository

import com.dndcompanion.core.data.remote.SupabaseClientProvider
import com.dndcompanion.core.model.CharacterProfile
import com.dndcompanion.core.model.EquipmentEntry
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
private data class AbilityScoresDto(
    val str: Int = 10,
    val dex: Int = 10,
    val con: Int = 10,
    @SerialName("int") val intScore: Int = 10,
    val wis: Int = 10,
    val cha: Int = 10,
)

@Serializable
private data class BaseCombatDto(
    val maxHp: Int = 10,
    val ac: Int = 10,
    val speedFt: Int = 30,
    val hitDice: String = "1d8",
)

@Serializable
private data class BioDto(
    val backstory: String = "",
)

@Serializable
private data class CharacterProfileRowDto(
    val id: Long,
    @SerialName("owner_user_id") val ownerUserId: String,
    val name: String = "",
    val species: String = "",
    val background: String = "",
    @SerialName("class_name") val className: String = "",
    @SerialName("base_level") val baseLevel: Int = 1,
    @SerialName("ability_scores") val abilityScores: AbilityScoresDto = AbilityScoresDto(),
    @SerialName("base_combat") val baseCombat: BaseCombatDto = BaseCombatDto(),
    @SerialName("base_equipment") val baseEquipment: List<EquipmentEntry> = emptyList(),
    val bio: BioDto = BioDto(),
    @SerialName("avatar_preset_id") val avatarPresetId: String = "species_human_card",
    @SerialName("crest_trim") val crestTrim: String = "brass",
    @SerialName("is_draft") val isDraft: Boolean = true,
    @SerialName("is_archived") val isArchived: Boolean = false,
)

@Serializable
private data class CharacterProfileWriteDto(
    @SerialName("owner_user_id") val ownerUserId: String,
    val name: String,
    val species: String,
    val background: String,
    @SerialName("class_name") val className: String,
    @SerialName("base_level") val baseLevel: Int,
    @SerialName("ability_scores") val abilityScores: AbilityScoresDto,
    @SerialName("base_combat") val baseCombat: BaseCombatDto,
    @SerialName("base_equipment") val baseEquipment: List<EquipmentEntry>,
    val bio: BioDto,
    @SerialName("avatar_preset_id") val avatarPresetId: String,
    @SerialName("crest_trim") val crestTrim: String,
    @SerialName("is_draft") val isDraft: Boolean,
    @SerialName("is_archived") val isArchived: Boolean,
)

@Serializable
private data class LinkedCampaignStateDto(
    val id: Long,
    @SerialName("campaign_id") val campaignId: Long,
)

/**
 * Global Character Library Repository (FR-04 & FR-05, Decision 2).
 * Strictly manages reusable public.character_profiles owned by the current user;
 * never mutates campaign-specific HP, Death Saves, or conditions.
 */
class CharacterRepository(
    private val provider: SupabaseClientProvider,
) {
    suspend fun fetchMyCharacters(includeArchived: Boolean = false): Result<List<CharacterProfile>> {
        val client = provider.client ?: return Result.success(emptyList())
        val userId = client.auth.currentUserOrNull()?.id
            ?: return Result.failure(IllegalStateException("User not signed in."))

        return runCatching {
            val rows = client.postgrest.from("character_profiles")
                .select {
                    filter {
                        eq("owner_user_id", userId)
                        if (!includeArchived) {
                            eq("is_archived", false)
                        }
                    }
                    order("updated_at", Order.DESCENDING)
                }
                .decodeList<CharacterProfileRowDto>()

            rows.map { it.toDomain() }
        }
    }

    suspend fun saveCharacter(profile: CharacterProfile): Result<CharacterProfile> {
        val client = provider.client
            ?: return Result.failure(IllegalStateException("Supabase belum dikonfigurasi."))
        val userId = client.auth.currentUserOrNull()?.id
            ?: return Result.failure(IllegalStateException("User not signed in."))

        val payload = CharacterProfileWriteDto(
            ownerUserId = userId,
            name = profile.name.trim(),
            species = profile.species.trim(),
            background = profile.background.trim(),
            className = profile.className.trim(),
            baseLevel = profile.baseLevel.coerceIn(1, 20),
            abilityScores = AbilityScoresDto(
                str = profile.strength.coerceIn(1, 30),
                dex = profile.dexterity.coerceIn(1, 30),
                con = profile.constitution.coerceIn(1, 30),
                intScore = profile.intelligence.coerceIn(1, 30),
                wis = profile.wisdom.coerceIn(1, 30),
                cha = profile.charisma.coerceIn(1, 30),
            ),
            baseCombat = BaseCombatDto(
                maxHp = profile.baseMaxHp.coerceAtLeast(1),
                ac = profile.baseAc.coerceAtLeast(1),
                speedFt = profile.speedFt.coerceAtLeast(5),
                hitDice = profile.hitDice.ifBlank { "${profile.baseLevel}d8" },
            ),
            baseEquipment = profile.equipment,
            bio = BioDto(backstory = profile.backstory.trim()),
            avatarPresetId = profile.avatarPresetId.ifBlank { "species_human_card" },
            crestTrim = profile.crestTrim.takeIf { it in VALID_CREST_TRIMS } ?: "brass",
            isDraft = profile.isDraft,
            isArchived = profile.isArchived,
        )

        return runCatching {
            val saved = if (profile.id <= 0L) {
                client.postgrest.from("character_profiles")
                    .insert(payload) { select() }
                    .decodeSingle<CharacterProfileRowDto>()
            } else {
                client.postgrest.from("character_profiles")
                    .update(payload) {
                        filter {
                            eq("id", profile.id)
                            eq("owner_user_id", userId)
                        }
                        select()
                    }
                    .decodeSingle<CharacterProfileRowDto>()
            }
            saved.toDomain()
        }
    }

    suspend fun countLinkedCampaigns(profileId: Long): Result<Int> {
        val client = provider.client ?: return Result.success(0)
        return runCatching {
            client.postgrest.from("campaign_character_states")
                .select {
                    filter {
                        eq("character_profile_id", profileId)
                    }
                }
                .decodeList<LinkedCampaignStateDto>()
                .size
        }
    }

    suspend fun archiveCharacter(profileId: Long): Result<Unit> {
        val client = provider.client
            ?: return Result.failure(IllegalStateException("Supabase belum dikonfigurasi."))
        val userId = client.auth.currentUserOrNull()?.id
            ?: return Result.failure(IllegalStateException("User not signed in."))

        return runCatching {
            client.postgrest.from("character_profiles")
                .update({
                    set("is_archived", true)
                }) {
                    filter {
                        eq("id", profileId)
                        eq("owner_user_id", userId)
                    }
                }
        }
    }

    suspend fun deleteCharacter(profileId: Long): Result<Unit> {
        val client = provider.client
            ?: return Result.failure(IllegalStateException("Supabase belum dikonfigurasi."))
        val userId = client.auth.currentUserOrNull()?.id
            ?: return Result.failure(IllegalStateException("User not signed in."))

        return runCatching {
            client.postgrest.from("character_profiles")
                .delete {
                    filter {
                        eq("id", profileId)
                        eq("owner_user_id", userId)
                    }
                }
        }
    }

    private fun CharacterProfileRowDto.toDomain(): CharacterProfile = CharacterProfile(
        id = id,
        ownerUserId = ownerUserId,
        name = name,
        species = species,
        background = background,
        className = className,
        baseLevel = baseLevel,
        strength = abilityScores.str,
        dexterity = abilityScores.dex,
        constitution = abilityScores.con,
        intelligence = abilityScores.intScore,
        wisdom = abilityScores.wis,
        charisma = abilityScores.cha,
        baseMaxHp = baseCombat.maxHp,
        baseAc = baseCombat.ac,
        speedFt = baseCombat.speedFt,
        hitDice = baseCombat.hitDice,
        equipment = baseEquipment,
        backstory = bio.backstory,
        avatarPresetId = avatarPresetId,
        crestTrim = crestTrim,
        isDraft = isDraft,
        isArchived = isArchived,
    )

    private companion object {
        val VALID_CREST_TRIMS = setOf("brass", "verdigris", "ochre")
    }
}
