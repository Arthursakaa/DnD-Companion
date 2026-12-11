package com.dndcompanion.core.data.repository

import com.dndcompanion.core.data.remote.SupabaseClientProvider
import com.dndcompanion.core.model.AvatarAppearance
import com.dndcompanion.core.model.CampaignCharacterState
import com.dndcompanion.core.model.CampaignSceneBannerCache
import com.dndcompanion.core.model.CampaignSceneBannerCatalog
import com.dndcompanion.core.model.CharacterProfile
import com.dndcompanion.core.model.EquipmentEntry
import com.dndcompanion.core.model.StatusEffect
import com.dndcompanion.core.model.abilityModifier
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.postgrest.query.filter.FilterOperator
import io.github.jan.supabase.postgrest.rpc
import io.github.jan.supabase.realtime.PostgresAction
import io.github.jan.supabase.realtime.RealtimeChannel
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.postgresChangeFlow
import io.github.jan.supabase.realtime.realtime
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

@Serializable
data class MonsterTemplateDto(
    val id: Long,
    @SerialName("campaign_id") val campaignId: Long? = null,
    @SerialName("source_type") val sourceType: String = "srd_5_2_1",
    val name: String,
    val cr: String = "0",
    @SerialName("creature_type") val creatureType: String = "",
    val size: String = "Medium",
    @SerialName("max_hp") val maxHp: Int = 10,
    val ac: Int = 10,
    @SerialName("initiative_mod") val initiativeMod: Int = 0,
)

@Serializable
data class EncounterDto(
    val id: Long,
    @SerialName("campaign_id") val campaignId: Long,
    @SerialName("session_id") val sessionId: Long? = null,
    val title: String = "Combat Encounter",
    @SerialName("round_number") val roundNumber: Int = 1,
    @SerialName("active_turn_index") val activeTurnIndex: Int = 0,
    val status: String = "prep",
)

@Serializable
data class MonsterVisibilityConfig(
    val name: Boolean = true,
    @SerialName("health_tier") val healthTier: Boolean = true,
    @SerialName("exact_hp") val exactHp: Boolean = false,
    val ac: Boolean = false,
    val abilities: Boolean = false,
    val weaknesses: Boolean = false,
)

@Serializable
data class EncounterMonsterDto(
    val id: Long,
    @SerialName("encounter_id") val encounterId: Long,
    @SerialName("campaign_id") val campaignId: Long,
    @SerialName("source_monster_id") val sourceMonsterId: Long? = null,
    @SerialName("instance_label") val instanceLabel: String,
    @SerialName("current_hp") val currentHp: Int,
    @SerialName("max_hp") val maxHp: Int,
    val ac: Int,
    @SerialName("visibility_config") val visibilityConfig: MonsterVisibilityConfig = MonsterVisibilityConfig(),
)

@Serializable
data class InitiativeEntryDto(
    val id: Long,
    @SerialName("encounter_id") val encounterId: Long,
    @SerialName("campaign_id") val campaignId: Long,
    @SerialName("participant_type") val participantType: String,
    @SerialName("participant_id") val participantId: Long,
    @SerialName("initiative_score") val initiativeScore: Int,
    @SerialName("sort_order") val sortOrder: Int = 0,
    @SerialName("is_locked_by_player") val isLockedByPlayer: Boolean = false,
)

data class PartyMemberRosterItem(
    val state: CampaignCharacterState,
    val name: String,
    val species: String,
    val subspecies: String = "",
    val className: String,
    val baseAc: Int,
    val dexModifier: Int = 0,
    val avatarPresetId: String,
    val avatarAppearance: AvatarAppearance = AvatarAppearance(),
    val effects: List<StatusEffect>,
)

data class DmCampaignSnapshot(
    val campaignStatus: String,
    val sessions: List<SessionInfo>,
    val partyRoster: List<PartyMemberRosterItem>,
    val members: List<CampaignMemberInfo>,
    val activeEncounter: EncounterDto?,
    val encounterMonsters: List<EncounterMonsterDto>,
    val initiativeEntries: List<InitiativeEntryDto>,
    val allActiveEffects: List<StatusEffect>,
)

@Serializable
private data class PartyBioDto(
    @SerialName("avatar_appearance") val avatarAppearance: AvatarAppearance? = null,
)

@Serializable
private data class PartyProfileSummaryDto(
    val id: Long,
    val name: String = "Hero",
    val species: String = "",
    val subspecies: String? = null,
    @SerialName("class_name") val className: String = "",
    @SerialName("avatar_preset_id") val avatarPresetId: String = "species_human_card",
    @SerialName("ability_scores") val abilityScores: JsonObject? = null,
    @SerialName("base_combat") val baseCombat: JsonObject? = null,
    val bio: PartyBioDto = PartyBioDto(),
)

@Serializable
private data class UserNameRowDto(
    val id: String,
    @SerialName("display_name") val displayName: String = "Adventurer",
)

@Serializable
private data class SessionInsertDto(
    @SerialName("campaign_id") val campaignId: Long,
    @SerialName("session_number") val sessionNumber: Int,
    val title: String,
    val status: String = "active",
    @SerialName("created_by") val createdBy: String,
)

@Serializable
private data class StatusEffectInsertDto(
    @SerialName("campaign_id") val campaignId: Long,
    @SerialName("target_type") val targetType: String,
    @SerialName("target_id") val targetId: Long,
    val category: String,
    val name: String,
    val source: String,
    val description: String,
    @SerialName("duration_value") val durationValue: Int?,
    @SerialName("duration_unit") val durationUnit: String,
    @SerialName("applied_by") val appliedBy: String,
)

@Serializable
private data class EncounterInsertDto(
    @SerialName("campaign_id") val campaignId: Long,
    @SerialName("session_id") val sessionId: Long?,
    val title: String,
    val status: String = "active",
)

@Serializable
private data class EncounterMonsterInsertDto(
    @SerialName("encounter_id") val encounterId: Long,
    @SerialName("campaign_id") val campaignId: Long,
    @SerialName("source_monster_id") val sourceMonsterId: Long?,
    @SerialName("instance_label") val instanceLabel: String,
    @SerialName("current_hp") val currentHp: Int,
    @SerialName("max_hp") val maxHp: Int,
    val ac: Int,
)

@Serializable
private data class InitiativeInsertDto(
    @SerialName("encounter_id") val encounterId: Long,
    @SerialName("campaign_id") val campaignId: Long,
    @SerialName("participant_type") val participantType: String,
    @SerialName("participant_id") val participantId: Long,
    @SerialName("initiative_score") val initiativeScore: Int,
    @SerialName("sort_order") val sortOrder: Int = 0,
    @SerialName("is_locked_by_player") val isLockedByPlayer: Boolean = false,
    @SerialName("submitted_by") val submittedBy: String,
)

@Serializable
private data class CustomMonsterInsertDto(
    @SerialName("campaign_id") val campaignId: Long,
    @SerialName("source_type") val sourceType: String = "dm_custom",
    val name: String,
    val cr: String,
    @SerialName("creature_type") val creatureType: String,
    val size: String = "Medium",
    @SerialName("max_hp") val maxHp: Int,
    val ac: Int,
    @SerialName("created_by") val createdBy: String,
)

@Serializable
private data class AdvanceTurnResultDto(
    @SerialName("round_number") val roundNumber: Int,
    @SerialName("active_turn_index") val activeTurnIndex: Int,
)

/**
 * Authoritative DM Repository (SCR-D01..D05, MOD-01, MOD-02, MOD-05).
 * Strictly enforces AGENTS.md §5 & §8:
 * - Never reads or subscribes to campaign_character_private_notes (Decision 103).
 * - Never writes to global character_profiles (Decision 2).
 */
class DmCampaignRepository(
    private val provider: SupabaseClientProvider,
) {
    suspend fun updateHeroBasicInventory(
        ccsId: Long,
        updatedInventory: List<EquipmentEntry>,
    ): Result<Unit> {
        val client = provider.client
            ?: return Result.failure(IllegalStateException("Supabase belum dikonfigurasi."))
        return runCatching {
            @Serializable
            data class InventoryPatch(
                @SerialName("basic_inventory") val basicInventory: List<EquipmentEntry>,
            )
            client.postgrest.from("campaign_character_states")
                .update(InventoryPatch(basicInventory = updatedInventory)) {
                    filter { eq("id", ccsId) }
                }
        }
    }

    suspend fun loadDmSnapshot(campaignId: Long): Result<DmCampaignSnapshot> {
        val client = provider.client
            ?: return Result.failure(IllegalStateException("Supabase belum dikonfigurasi."))

        return runCatching {
            val campaignStatus = client.loadCampaignStatus(campaignId)
            val sessions = client.postgrest.from("sessions")
                .select {
                    filter { eq("campaign_id", campaignId) }
                    order("session_number", Order.DESCENDING)
                }
                .decodeList<SessionInfo>()

            val ccsRows = client.postgrest.from("campaign_character_states")
                .select {
                    filter {
                        eq("campaign_id", campaignId)
                        eq("is_active_in_campaign", true)
                    }
                    order("id", Order.ASCENDING)
                }
                .decodeList<CampaignCharacterState>()

            val allEffects = client.postgrest.from("status_effects")
                .select {
                    filter {
                        eq("campaign_id", campaignId)
                        eq("is_expired", false)
                    }
                    order("applied_at", Order.DESCENDING)
                }
                .decodeList<StatusEffect>()

            val profilesMap = if (ccsRows.isNotEmpty()) {
                client.postgrest.from("character_profiles")
                    .select()
                    .decodeList<PartyProfileSummaryDto>()
                    .associateBy { it.id }
            } else {
                emptyMap()
            }

            val roster = ccsRows.map { st ->
                val prof = profilesMap[st.characterProfileId]
                val ac = prof?.baseCombat?.get("ac")?.toString()?.toIntOrNull() ?: 10
                val dex = prof?.abilityScores?.get("dex")?.toString()?.toIntOrNull() ?: 10
                val rawApp = prof?.bio?.avatarAppearance ?: AvatarAppearance()
                val resolvedApp = rawApp.copy(
                    gender = if (rawApp.gender.equals("female", ignoreCase = true)) "female" else "male",
                    outfitStyle = rawApp.outfitStyle.ifBlank {
                        prof?.className?.lowercase()?.trim().orEmpty().ifBlank { "fighter" }
                    },
                )
                PartyMemberRosterItem(
                    state = st,
                    name = prof?.name?.ifBlank { "Hero #${st.id}" } ?: "Hero #${st.id}",
                    species = prof?.species.orEmpty(),
                    subspecies = prof?.subspecies.orEmpty(),
                    className = prof?.className.orEmpty(),
                    baseAc = ac,
                    dexModifier = abilityModifier(dex),
                    avatarPresetId = prof?.avatarPresetId ?: "species_human_card",
                    avatarAppearance = resolvedApp,
                    effects = allEffects.filter { it.targetType == "character" && it.targetId == st.id },
                )
            }

            val rawMembers = client.postgrest.from("campaign_members")
                .select {
                    filter {
                        eq("campaign_id", campaignId)
                        eq("membership_status", "active")
                    }
                    order("joined_at", Order.ASCENDING)
                }
                .decodeList<CampaignMemberInfo>()

            val userNames = client.postgrest.from("user_profiles")
                .select()
                .decodeList<UserNameRowDto>()
                .associate { it.id to it.displayName }

            val members = rawMembers.map { m ->
                m.copy(displayName = userNames[m.userId] ?: "Adventurer")
            }

            val encounters = client.postgrest.from("encounters")
                .select {
                    filter {
                        eq("campaign_id", campaignId)
                        neq("status", "ended")
                    }
                    order("created_at", Order.DESCENDING)
                    limit(1)
                }
                .decodeList<EncounterDto>()

            val activeEncounter = encounters.firstOrNull()
            val encounterMonsters = if (activeEncounter != null) {
                client.postgrest.from("encounter_monsters")
                    .select {
                        filter { eq("encounter_id", activeEncounter.id) }
                        order("id", Order.ASCENDING)
                    }
                    .decodeList<EncounterMonsterDto>()
            } else {
                emptyList()
            }

            val initiativeEntries = if (activeEncounter != null) {
                client.postgrest.from("initiative_entries")
                    .select {
                        filter { eq("encounter_id", activeEncounter.id) }
                        order("initiative_score", Order.DESCENDING)
                        order("sort_order", Order.ASCENDING)
                    }
                    .decodeList<InitiativeEntryDto>()
            } else {
                emptyList()
            }

            DmCampaignSnapshot(
                campaignStatus = campaignStatus,
                sessions = sessions,
                partyRoster = roster,
                members = members,
                activeEncounter = activeEncounter,
                encounterMonsters = encounterMonsters,
                initiativeEntries = initiativeEntries,
                allActiveEffects = allEffects,
            )
        }
    }

    suspend fun startSession(
        campaignId: Long,
        nextNumber: Int,
        title: String = "",
        sceneBannerKey: String? = null,
    ): Result<SessionInfo> {
        val client = provider.client
            ?: return Result.failure(IllegalStateException("Supabase belum dikonfigurasi."))
        val userId = client.auth.currentUserOrNull()?.id
            ?: return Result.failure(IllegalStateException("User not signed in."))

        val rawTitle = title.trim().ifBlank { "Session #$nextNumber" }
        val resolvedSceneKey = sceneBannerKey ?: CampaignSceneBannerCache.get(campaignId)
        val persistedTitle = if (resolvedSceneKey != null) {
            CampaignSceneBannerCache.set(campaignId, resolvedSceneKey)
            CampaignSceneBannerCatalog.applySceneTag(rawTitle, resolvedSceneKey)
        } else {
            rawTitle
        }

        return runCatching {
            client.postgrest.from("sessions")
                .insert(
                    SessionInsertDto(
                        campaignId = campaignId,
                        sessionNumber = nextNumber,
                        title = persistedTitle,
                        status = "active",
                        createdBy = userId,
                    ),
                ) { select() }
                .decodeSingle<SessionInfo>()
        }
    }

    /**
     * DM updates the campaign's current Scene Banner (embedded cleanly in the latest session's
     * title metadata so all Players receive real-time updates & remember their last location).
     */
    suspend fun updateSessionSceneBanner(
        campaignId: Long,
        sessionId: Long,
        currentTitle: String?,
        sceneKey: String,
    ): Result<Unit> {
        CampaignSceneBannerCache.set(campaignId, sceneKey)
        val client = provider.client
            ?: return Result.failure(IllegalStateException("Supabase belum dikonfigurasi."))
        val existingShop = com.dndcompanion.core.model.CampaignMerchantCatalog.extractShopState(currentTitle)
        var nextTitle = CampaignSceneBannerCatalog.applySceneTag(currentTitle, sceneKey)
        if (existingShop != null) {
            nextTitle = com.dndcompanion.core.model.CampaignMerchantCatalog.applyShopTag(
                nextTitle,
                existingShop.shopId,
                existingShop.pricePercent,
                existingShop.openNonce,
            )
        }
        return runCatching {
            client.postgrest.from("sessions")
                .update({
                    set("title", nextTitle)
                }) {
                    filter { eq("id", sessionId) }
                }
        }
    }

    suspend fun updateSessionMerchantShop(
        sessionId: Long,
        currentTitle: String?,
        shopId: String?,
        pricePercent: Int = 100,
    ): Result<Unit> {
        val client = provider.client
            ?: return Result.failure(IllegalStateException("Supabase is not configured."))
        val nextTitle = if (shopId.isNullOrBlank()) {
            com.dndcompanion.core.model.CampaignMerchantCatalog.stripShopTag(currentTitle)
        } else {
            com.dndcompanion.core.model.CampaignMerchantCatalog.applyShopTag(currentTitle, shopId, pricePercent)
        }
        return runCatching {
            client.postgrest.from("sessions")
                .update({
                    set("title", nextTitle)
                }) {
                    filter { eq("id", sessionId) }
                }
        }
    }

    suspend fun endSession(sessionId: Long): Result<Unit> {
        val client = provider.client
            ?: return Result.failure(IllegalStateException("Supabase belum dikonfigurasi."))
        return runCatching {
            client.postgrest.from("sessions")
                .update({
                    set("status", "ended")
                }) {
                    filter { eq("id", sessionId) }
                }
        }
    }

    /**
     * MOD-01 — DM HP, Temp HP & Death Saving Throws update (Owner Lock 1).
     */
    suspend fun updatePartyHpAndDeathSaves(
        ccsId: Long,
        currentHp: Int,
        tempHp: Int,
        deathSaveSuccesses: Int,
        deathSaveFailures: Int,
    ): Result<Unit> {
        val client = provider.client
            ?: return Result.failure(IllegalStateException("Supabase belum dikonfigurasi."))
        return runCatching {
            client.postgrest.from("campaign_character_states")
                .update({
                    set("current_hp", currentHp.coerceAtLeast(0))
                    set("temp_hp", tempHp.coerceAtLeast(0))
                    set("death_save_successes", deathSaveSuccesses.coerceIn(0, 3))
                    set("death_save_failures", deathSaveFailures.coerceIn(0, 3))
                }) {
                    filter { eq("id", ccsId) }
                }
        }
    }

    /**
     * MOD-05 — DM Manual Campaign Level Update (never mutates global character_profiles).
     */
    suspend fun updateCampaignLevel(ccsId: Long, newLevel: Int): Result<Unit> {
        val client = provider.client
            ?: return Result.failure(IllegalStateException("Supabase belum dikonfigurasi."))
        return runCatching {
            client.postgrest.from("campaign_character_states")
                .update({
                    set("campaign_level", newLevel.coerceIn(1, 20))
                }) {
                    filter { eq("id", ccsId) }
                }
        }
    }

    /**
     * MOD-02 — DM Apply Status Effect (Standard 2024 / DM Custom / Cosmetic — Decision 8).
     */
    suspend fun applyStatusEffect(
        campaignId: Long,
        targetType: String,
        targetId: Long,
        category: String,
        name: String,
        source: String,
        description: String,
        durationValue: Int?,
        durationUnit: String,
    ): Result<Unit> {
        val client = provider.client
            ?: return Result.failure(IllegalStateException("Supabase belum dikonfigurasi."))
        val userId = client.auth.currentUserOrNull()?.id
            ?: return Result.failure(IllegalStateException("User not signed in."))

        return runCatching {
            client.postgrest.from("status_effects")
                .insert(
                    StatusEffectInsertDto(
                        campaignId = campaignId,
                        targetType = targetType,
                        targetId = targetId,
                        category = category,
                        name = name.trim(),
                        source = source.trim(),
                        description = description.trim(),
                        durationValue = durationValue,
                        durationUnit = durationUnit,
                        appliedBy = userId,
                    ),
                )
        }
    }

    suspend fun removeStatusEffect(effectId: Long): Result<Unit> {
        val client = provider.client
            ?: return Result.failure(IllegalStateException("Supabase belum dikonfigurasi."))
        return runCatching {
            client.postgrest.from("status_effects")
                .delete { filter { eq("id", effectId) } }
        }
    }

    suspend fun createEncounter(campaignId: Long, sessionId: Long?, title: String): Result<EncounterDto> {
        val client = provider.client
            ?: return Result.failure(IllegalStateException("Supabase belum dikonfigurasi."))
        return runCatching {
            client.postgrest.from("encounters")
                .update({ set("status", "ended") }) {
                    filter {
                        eq("campaign_id", campaignId)
                        neq("status", "ended")
                    }
                }
            client.postgrest.from("encounters")
                .insert(
                    EncounterInsertDto(
                        campaignId = campaignId,
                        sessionId = sessionId,
                        title = title.trim().ifBlank { "Combat Encounter" },
                        status = "active",
                    ),
                ) { select() }
                .decodeSingle<EncounterDto>()
        }
    }

    suspend fun endEncounter(campaignId: Long, encounterId: Long? = null): Result<Unit> {
        val client = provider.client
            ?: return Result.failure(IllegalStateException("Supabase belum dikonfigurasi."))
        return runCatching {
            client.postgrest.from("encounters")
                .update({ set("status", "ended") }) {
                    filter {
                        eq("campaign_id", campaignId)
                        neq("status", "ended")
                    }
                }
            if (encounterId != null) {
                client.postgrest.from("encounters")
                    .update({ set("status", "ended") }) {
                        filter { eq("id", encounterId) }
                    }
            }
        }
    }

    suspend fun addCharacterToInitiative(
        encounterId: Long,
        campaignId: Long,
        ccsId: Long,
        initiativeScore: Int,
    ): Result<Unit> {
        val client = provider.client
            ?: return Result.failure(IllegalStateException("Supabase belum dikonfigurasi."))
        val userId = client.auth.currentUserOrNull()?.id
            ?: return Result.failure(IllegalStateException("User not signed in."))

        return runCatching {
            client.postgrest.from("initiative_entries")
                .insert(
                    InitiativeInsertDto(
                        encounterId = encounterId,
                        campaignId = campaignId,
                        participantType = "character",
                        participantId = ccsId,
                        initiativeScore = initiativeScore,
                        submittedBy = userId,
                    ),
                )
        }
    }

    suspend fun addMonsterToEncounter(
        encounterId: Long,
        campaignId: Long,
        template: MonsterTemplateDto,
        instanceLabel: String,
        initiativeScore: Int,
    ): Result<EncounterMonsterDto> {
        val client = provider.client
            ?: return Result.failure(IllegalStateException("Supabase belum dikonfigurasi."))
        val userId = client.auth.currentUserOrNull()?.id
            ?: return Result.failure(IllegalStateException("User not signed in."))

        return runCatching {
            val instance = client.postgrest.from("encounter_monsters")
                .insert(
                    EncounterMonsterInsertDto(
                        encounterId = encounterId,
                        campaignId = campaignId,
                        sourceMonsterId = template.id,
                        instanceLabel = instanceLabel,
                        currentHp = template.maxHp,
                        maxHp = template.maxHp,
                        ac = template.ac,
                    ),
                ) { select() }
                .decodeSingle<EncounterMonsterDto>()

            client.postgrest.from("initiative_entries")
                .insert(
                    InitiativeInsertDto(
                        encounterId = encounterId,
                        campaignId = campaignId,
                        participantType = "monster_instance",
                        participantId = instance.id,
                        initiativeScore = initiativeScore,
                        submittedBy = userId,
                    ),
                )
            instance
        }
    }

    suspend fun updateEncounterMonsterHp(monsterId: Long, newHp: Int): Result<Unit> {
        val client = provider.client
            ?: return Result.failure(IllegalStateException("Supabase belum dikonfigurasi."))
        return runCatching {
            client.postgrest.from("encounter_monsters")
                .update({ set("current_hp", newHp.coerceAtLeast(0)) }) {
                    filter { eq("id", monsterId) }
                }
        }
    }

    suspend fun updateEncounterMonsterVisibility(
        monsterId: Long,
        visibility: MonsterVisibilityConfig,
    ): Result<Unit> {
        val client = provider.client
            ?: return Result.failure(IllegalStateException("Supabase belum dikonfigurasi."))
        return runCatching {
            client.postgrest.from("encounter_monsters")
                .update({ set("visibility_config", visibility) }) {
                    filter { eq("id", monsterId) }
                }
        }
    }

    suspend fun swapInitiativeOrder(
        firstEntryId: Long,
        firstNewSortOrder: Int,
        secondEntryId: Long,
        secondNewSortOrder: Int,
    ): Result<Unit> {
        val client = provider.client
            ?: return Result.failure(IllegalStateException("Supabase belum dikonfigurasi."))
        return runCatching {
            client.postgrest.from("initiative_entries")
                .update({ set("sort_order", firstNewSortOrder) }) {
                    filter { eq("id", firstEntryId) }
                }
            client.postgrest.from("initiative_entries")
                .update({ set("sort_order", secondNewSortOrder) }) {
                    filter { eq("id", secondEntryId) }
                }
        }
    }

    suspend fun updateInitiativeScore(entryId: Long, newScore: Int): Result<Unit> {
        val client = provider.client
            ?: return Result.failure(IllegalStateException("Supabase belum dikonfigurasi."))
        return runCatching {
            client.postgrest.from("initiative_entries")
                .update({ set("initiative_score", newScore) }) {
                    filter { eq("id", entryId) }
                }
        }
    }

    suspend fun removeInitiativeEntry(entryId: Long): Result<Unit> {
        val client = provider.client
            ?: return Result.failure(IllegalStateException("Supabase belum dikonfigurasi."))
        return runCatching {
            client.postgrest.from("initiative_entries")
                .delete {
                    filter { eq("id", entryId) }
                }
        }
    }

    suspend fun advanceEncounterTurn(encounterId: Long): Result<Pair<Int, Int>> {
        val client = provider.client
            ?: return Result.failure(IllegalStateException("Supabase belum dikonfigurasi."))
        return runCatching {
            val res = client.postgrest.rpc(
                function = "advance_encounter_turn",
                parameters = buildJsonObject { put("p_encounter_id", encounterId) },
            ).decodeList<AdvanceTurnResultDto>().first()
            res.roundNumber to res.activeTurnIndex
        }
    }

    suspend fun loadMonsterCatalog(campaignId: Long, query: String): Result<List<MonsterTemplateDto>> {
        val client = provider.client
            ?: return Result.failure(IllegalStateException("Supabase belum dikonfigurasi."))
        return runCatching {
            val q = query.trim()
            client.postgrest.from("monsters")
                .select {
                    if (q.isNotEmpty()) {
                        filter { ilike("name", "%$q%") }
                    }
                    order("name", Order.ASCENDING)
                    limit(60)
                }
                .decodeList<MonsterTemplateDto>()
                .filter { it.sourceType == "srd_5_2_1" || it.campaignId == campaignId }
        }
    }

    suspend fun createCustomMonster(
        campaignId: Long,
        name: String,
        cr: String,
        creatureType: String,
        ac: Int,
        maxHp: Int,
    ): Result<MonsterTemplateDto> {
        val client = provider.client
            ?: return Result.failure(IllegalStateException("Supabase belum dikonfigurasi."))
        val userId = client.auth.currentUserOrNull()?.id
            ?: return Result.failure(IllegalStateException("User not signed in."))

        return runCatching {
            client.postgrest.from("monsters")
                .insert(
                    CustomMonsterInsertDto(
                        campaignId = campaignId,
                        name = name.trim(),
                        cr = cr.trim().ifBlank { "1" },
                        creatureType = creatureType.trim().ifBlank { "Humanoid" },
                        maxHp = maxHp.coerceAtLeast(1),
                        ac = ac.coerceAtLeast(1),
                        createdBy = userId,
                    ),
                ) { select() }
                .decodeSingle<MonsterTemplateDto>()
        }
    }

    suspend fun reactivateCampaign(campaignId: Long): Result<Unit> {
        val client = provider.client
            ?: return Result.failure(IllegalStateException("Supabase is not configured."))
        return runCatching {
            val reactivated = client.postgrest.rpc(
                function = "reactivate_campaign",
                parameters = buildJsonObject { put("p_campaign_id", campaignId) },
            ).decodeAs<Boolean>()
            check(reactivated) { "Campaign is still archived." }
        }
    }

    suspend fun archiveCampaign(campaignId: Long): Result<Unit> {
        val client = provider.client
            ?: return Result.failure(IllegalStateException("Supabase belum dikonfigurasi."))
        return runCatching {
            client.postgrest.from("campaigns")
                .update({ set("status", "archived") }) {
                    filter { eq("id", campaignId) }
                }
        }
    }

    /**
     * DM Realtime channel (NEVER subscribes to campaign_character_private_notes — Decision 103).
     */
    fun createDmRealtimeChannel(campaignId: Long): Pair<RealtimeChannel?, Flow<Unit>> {
        val client = provider.client ?: return null to emptyFlow()
        val channel = client.realtime.channel("campaign-dm-$campaignId")
        val campaignFlow = channel.postgresChangeFlow<PostgresAction.Update>(schema = "public") {
            table = "campaigns"
            filter("id", FilterOperator.EQ, campaignId)
        }.map { Unit }

        val sessionsFlow = channel.postgresChangeFlow<PostgresAction>(schema = "public") {
            table = "sessions"
            filter("campaign_id", FilterOperator.EQ, campaignId)
        }.map { Unit }

        val ccsFlow = channel.postgresChangeFlow<PostgresAction>(schema = "public") {
            table = "campaign_character_states"
            filter("campaign_id", FilterOperator.EQ, campaignId)
        }.map { Unit }

        val effectsFlow = channel.postgresChangeFlow<PostgresAction>(schema = "public") {
            table = "status_effects"
            filter("campaign_id", FilterOperator.EQ, campaignId)
        }.map { Unit }

        val encountersFlow = channel.postgresChangeFlow<PostgresAction>(schema = "public") {
            table = "encounters"
            filter("campaign_id", FilterOperator.EQ, campaignId)
        }.map { Unit }

        val monstersFlow = channel.postgresChangeFlow<PostgresAction>(schema = "public") {
            table = "encounter_monsters"
            filter("campaign_id", FilterOperator.EQ, campaignId)
        }.map { Unit }

        val initFlow = channel.postgresChangeFlow<PostgresAction>(schema = "public") {
            table = "initiative_entries"
            filter("campaign_id", FilterOperator.EQ, campaignId)
        }.map { Unit }

        return channel to merge(campaignFlow, sessionsFlow, ccsFlow, effectsFlow, encountersFlow, monstersFlow, initFlow)
    }
}
