package com.dndcompanion.core.data.repository

import com.dndcompanion.core.data.remote.SupabaseClientProvider
import com.dndcompanion.core.model.AvatarAppearance
import com.dndcompanion.core.model.CampaignCharacterState
import com.dndcompanion.core.model.CampaignRole
import com.dndcompanion.core.model.CharacterProfile
import com.dndcompanion.core.model.EquipmentEntry
import com.dndcompanion.core.model.PrivateCharacterNote
import com.dndcompanion.core.model.StatusEffect
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.postgrest.query.filter.FilterOperator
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

@Serializable
data class CampaignMemberInfo(
    val id: Long,
    @SerialName("campaign_id") val campaignId: Long,
    @SerialName("user_id") val userId: String,
    val role: String,
    @SerialName("membership_status") val membershipStatus: String,
    val displayName: String = "Adventurer",
)

@Serializable
data class SessionInfo(
    val id: Long,
    @SerialName("campaign_id") val campaignId: Long,
    @SerialName("session_number") val sessionNumber: Int,
    val title: String = "",
    val status: String = "active",
)

@Serializable
private data class UserProfileNameDto(
    val id: String,
    @SerialName("display_name") val displayName: String = "Adventurer",
)

@Serializable
private data class CcsInsertDto(
    @SerialName("campaign_id") val campaignId: Long,
    @SerialName("character_profile_id") val characterProfileId: Long,
    @SerialName("player_user_id") val playerUserId: String,
    @SerialName("is_active_in_campaign") val isActiveInCampaign: Boolean = true,
    @SerialName("current_hp") val currentHp: Int,
    @SerialName("max_hp") val maxHp: Int,
    @SerialName("temp_hp") val tempHp: Int = 0,
    @SerialName("campaign_level") val campaignLevel: Int,
    @SerialName("basic_inventory") val basicInventory: List<EquipmentEntry> = emptyList(),
    @SerialName("extra_visibility") val extraVisibility: String = "public",
)

@Serializable
private data class PrivateNoteUpsertDto(
    @SerialName("campaign_character_state_id") val campaignCharacterStateId: Long,
    @SerialName("author_user_id") val authorUserId: String,
    val content: String,
)

@Serializable
data class SharedMonsterStateDto(
    @SerialName("encounter_monster_id") val encounterMonsterId: Long,
    @SerialName("encounter_id") val encounterId: Long,
    @SerialName("campaign_id") val campaignId: Long,
    @SerialName("shared_display_name") val sharedDisplayName: String = "Unknown Enemy",
    @SerialName("shared_health_tier") val sharedHealthTier: String? = null,
    @SerialName("shared_hp_text") val sharedHpText: String? = null,
    @SerialName("shared_ac") val sharedAc: Int? = null,
)

@Serializable
private data class PlayerInitiativeInsertDto(
    @SerialName("encounter_id") val encounterId: Long,
    @SerialName("campaign_id") val campaignId: Long,
    @SerialName("participant_type") val participantType: String = "character",
    @SerialName("participant_id") val participantId: Long,
    @SerialName("initiative_score") val initiativeScore: Int,
    @SerialName("sort_order") val sortOrder: Int = 0,
    @SerialName("is_locked_by_player") val isLockedByPlayer: Boolean = true,
    @SerialName("submitted_by") val submittedBy: String,
)

@Serializable
private data class PartyAllyBioDto(
    @SerialName("avatar_appearance") val avatarAppearance: AvatarAppearance? = null,
)

@Serializable
private data class PartyNameDto(
    val id: Long,
    val name: String = "Ally",
    @SerialName("class_name") val className: String = "",
    val species: String = "",
    @SerialName("avatar_preset_id") val avatarPresetId: String = "species_human_card",
    val bio: PartyAllyBioDto? = null,
)

data class PlayerAllyCombatSummary(
    val state: CampaignCharacterState,
    val name: String,
    val className: String,
    val species: String,
    val avatarPresetId: String,
    val avatarAppearance: AvatarAppearance = AvatarAppearance(),
)

data class PlayerCampaignSnapshot(
    val campaignStatus: String,
    val activeState: CampaignCharacterState?,
    val linkedProfile: CharacterProfile?,
    val statusEffects: List<StatusEffect>,
    val privateNote: PrivateCharacterNote?,
    val activeSession: SessionInfo?,
    val members: List<CampaignMemberInfo>,
    val activeEncounter: EncounterDto? = null,
    val initiativeEntries: List<InitiativeEntryDto> = emptyList(),
    val sharedMonsters: List<SharedMonsterStateDto> = emptyList(),
    val partyAllies: List<PlayerAllyCombatSummary> = emptyList(),
)

/**
 * Authoritative Repository for Player Campaign experience (SCR-C01, SCR-P01, SCR-P02, SCR-P04).
 * - Enforces strict separation between CharacterProfile and CampaignCharacterState (Decision 2).
 * - Reads/writes Private Player Notes strictly via campaign_character_private_notes (Decision 103).
 * - Subscribes to Supabase Realtime for live DM updates (HP, Temp HP, Death Saves, Effects, Sessions).
 */
class PlayerCampaignRepository(
    private val provider: SupabaseClientProvider,
    private val characterRepository: CharacterRepository,
) {
    suspend fun loadPlayerSnapshot(campaignId: Long): Result<PlayerCampaignSnapshot> {
        val client = provider.client
            ?: return Result.failure(IllegalStateException("Supabase belum dikonfigurasi."))
        val userId = client.auth.currentUserOrNull()?.id
            ?: return Result.failure(IllegalStateException("User not signed in."))

        return runCatching {
            val campaignStatus = client.loadCampaignStatus(campaignId)
            val activeState = client.postgrest.from("campaign_character_states")
                .select {
                    filter {
                        eq("campaign_id", campaignId)
                        eq("player_user_id", userId)
                        eq("is_active_in_campaign", true)
                    }
                    limit(1)
                }
                .decodeList<CampaignCharacterState>()
                .firstOrNull()

            val myChars = characterRepository.fetchMyCharacters(includeArchived = true).getOrDefault(emptyList())
            val linkedProfile = activeState?.let { st ->
                myChars.firstOrNull { it.id == st.characterProfileId }
            }

            val effects = if (activeState != null) {
                client.postgrest.from("status_effects")
                    .select {
                        filter {
                            eq("campaign_id", campaignId)
                            eq("target_type", "character")
                            eq("target_id", activeState.id)
                            eq("is_expired", false)
                        }
                        order("applied_at", Order.DESCENDING)
                    }
                    .decodeList<StatusEffect>()
            } else {
                emptyList()
            }

            val privateNote = if (activeState != null) {
                client.postgrest.from("campaign_character_private_notes")
                    .select {
                        filter {
                            eq("campaign_character_state_id", activeState.id)
                            eq("author_user_id", userId)
                        }
                        limit(1)
                    }
                    .decodeList<PrivateCharacterNote>()
                    .firstOrNull()
            } else {
                null
            }

            val activeSession = client.postgrest.from("sessions")
                .select {
                    filter {
                        eq("campaign_id", campaignId)
                        eq("status", "active")
                    }
                    limit(1)
                }
                .decodeList<SessionInfo>()
                .firstOrNull()

            val rawMembers = client.postgrest.from("campaign_members")
                .select {
                    filter {
                        eq("campaign_id", campaignId)
                        eq("membership_status", "active")
                    }
                    order("joined_at", Order.ASCENDING)
                }
                .decodeList<CampaignMemberInfo>()

            val profiles = client.postgrest.from("user_profiles")
                .select()
                .decodeList<UserProfileNameDto>()
                .associate { it.id to it.displayName }

            val hydratedMembers = rawMembers.map { m ->
                m.copy(displayName = profiles[m.userId] ?: "Adventurer")
            }

            // Active Encounter + Initiative + STRICTLY RLS-Filtered Shared Monster Projection (FR-08.5)
            val activeEncounter = client.postgrest.from("encounters")
                .select {
                    filter {
                        eq("campaign_id", campaignId)
                        neq("status", "ended")
                    }
                    order("created_at", Order.DESCENDING)
                    limit(1)
                }
                .decodeList<EncounterDto>()
                .firstOrNull()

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

            // Players read ONLY encounter_monster_shared_state (never encounter_monsters)
            val sharedMonsters = if (activeEncounter != null) {
                client.postgrest.from("encounter_monster_shared_state")
                    .select {
                        filter { eq("encounter_id", activeEncounter.id) }
                    }
                    .decodeList<SharedMonsterStateDto>()
            } else {
                emptyList()
            }

            val visiblePartyStates = if (activeEncounter != null) {
                client.postgrest.from("campaign_character_states")
                    .select {
                        filter {
                            eq("campaign_id", campaignId)
                            eq("is_active_in_campaign", true)
                        }
                    }
                    .decodeList<CampaignCharacterState>()
            } else {
                emptyList()
            }

            val partyProfiles = if (visiblePartyStates.isNotEmpty()) {
                client.postgrest.from("character_profiles")
                    .select()
                    .decodeList<PartyNameDto>()
                    .associateBy { it.id }
            } else {
                emptyMap()
            }

            val partyAllies = visiblePartyStates.map { st ->
                val p = partyProfiles[st.characterProfileId]
                val rawApp = p?.bio?.avatarAppearance ?: AvatarAppearance()
                val resolvedApp = rawApp.copy(
                    gender = if (rawApp.gender.equals("female", ignoreCase = true)) "female" else "male",
                    outfitStyle = rawApp.outfitStyle.ifBlank {
                        p?.className?.lowercase()?.trim().orEmpty().ifBlank { "fighter" }
                    },
                )
                PlayerAllyCombatSummary(
                    state = st,
                    name = p?.name?.ifBlank { "Ally" } ?: "Ally",
                    className = p?.className.orEmpty(),
                    species = p?.species.orEmpty(),
                    avatarPresetId = p?.avatarPresetId ?: "species_human_card",
                    avatarAppearance = resolvedApp,
                )
            }

            PlayerCampaignSnapshot(
                campaignStatus = campaignStatus,
                activeState = activeState,
                linkedProfile = linkedProfile,
                statusEffects = effects,
                privateNote = privateNote,
                activeSession = activeSession,
                members = hydratedMembers,
                activeEncounter = activeEncounter,
                initiativeEntries = initiativeEntries,
                sharedMonsters = sharedMonsters,
                partyAllies = partyAllies,
            )
        }
    }

    /**
     * Binds a completed global CharacterProfile to this campaign with an isolated CampaignCharacterState.
     * Deactivates any previous hero in this campaign first (respecting partial unique index).
     */
    suspend fun assignHeroToCampaign(
        campaignId: Long,
        profile: CharacterProfile,
    ): Result<CampaignCharacterState> {
        val client = provider.client
            ?: return Result.failure(IllegalStateException("Supabase belum dikonfigurasi."))
        val userId = client.auth.currentUserOrNull()?.id
            ?: return Result.failure(IllegalStateException("User not signed in."))

        if (profile.isDraft) {
            return Result.failure(IllegalArgumentException("Complete this hero draft before joining a campaign."))
        }

        return runCatching {
            // Deactivate any currently active hero in this campaign for this player
            client.postgrest.from("campaign_character_states")
                .update({
                    set("is_active_in_campaign", false)
                }) {
                    filter {
                        eq("campaign_id", campaignId)
                        eq("player_user_id", userId)
                        eq("is_active_in_campaign", true)
                    }
                }

            // Re-activate existing state if this hero was previously used in this campaign, else insert fresh isolated state
            val existing = client.postgrest.from("campaign_character_states")
                .select {
                    filter {
                        eq("campaign_id", campaignId)
                        eq("player_user_id", userId)
                        eq("character_profile_id", profile.id)
                    }
                    limit(1)
                }
                .decodeList<CampaignCharacterState>()
                .firstOrNull()

            if (existing != null) {
                client.postgrest.from("campaign_character_states")
                    .update({
                        set("is_active_in_campaign", true)
                    }) {
                        filter {
                            eq("id", existing.id)
                            eq("player_user_id", userId)
                        }
                        select()
                    }
                    .decodeSingle<CampaignCharacterState>()
            } else {
                val payload = CcsInsertDto(
                    campaignId = campaignId,
                    characterProfileId = profile.id,
                    playerUserId = userId,
                    isActiveInCampaign = true,
                    currentHp = profile.baseMaxHp.coerceAtLeast(1),
                    maxHp = profile.baseMaxHp.coerceAtLeast(1),
                    tempHp = 0,
                    campaignLevel = profile.baseLevel.coerceIn(1, 20),
                    basicInventory = profile.equipment,
                    extraVisibility = "public",
                )
                client.postgrest.from("campaign_character_states")
                    .insert(payload) { select() }
                    .decodeSingle<CampaignCharacterState>()
            }
        }
    }

    suspend fun removeActiveHeroFromCampaign(campaignId: Long, stateId: Long): Result<Unit> {
        val client = provider.client
            ?: return Result.failure(IllegalStateException("Supabase belum dikonfigurasi."))
        val userId = client.auth.currentUserOrNull()?.id
            ?: return Result.failure(IllegalStateException("User not signed in."))

        return runCatching {
            client.postgrest.from("campaign_character_states")
                .update({
                    set("is_active_in_campaign", false)
                }) {
                    filter {
                        eq("id", stateId)
                        eq("campaign_id", campaignId)
                        eq("player_user_id", userId)
                    }
                }
        }
    }

    suspend fun updateExtraVisibility(stateId: Long, visibility: String): Result<Unit> {
        val client = provider.client
            ?: return Result.failure(IllegalStateException("Supabase belum dikonfigurasi."))
        val userId = client.auth.currentUserOrNull()?.id
            ?: return Result.failure(IllegalStateException("User not signed in."))

        return runCatching {
            client.postgrest.from("campaign_character_states")
                .update({
                    set("extra_visibility", if (visibility == "private") "private" else "public")
                }) {
                    filter {
                        eq("id", stateId)
                        eq("player_user_id", userId)
                    }
                }
        }
    }

    suspend fun updateBasicInventory(
        stateId: Long,
        updatedInventory: List<EquipmentEntry>,
    ): Result<Unit> {
        val client = provider.client
            ?: return Result.failure(IllegalStateException("Supabase is not configured."))
        val userId = client.auth.currentUserOrNull()?.id
            ?: return Result.failure(IllegalStateException("User not signed in."))

        return runCatching {
            client.postgrest.from("campaign_character_states")
                .update({
                    set("basic_inventory", updatedInventory)
                }) {
                    filter {
                        eq("id", stateId)
                        eq("player_user_id", userId)
                    }
                }
        }
    }

    /**
     * Author-only private character notes (Decision 103 — DM never has read access).
     */
    suspend fun savePrivateNote(
        campaignCharacterStateId: Long,
        content: String,
    ): Result<PrivateCharacterNote> {
        val client = provider.client
            ?: return Result.failure(IllegalStateException("Supabase belum dikonfigurasi."))
        val userId = client.auth.currentUserOrNull()?.id
            ?: return Result.failure(IllegalStateException("User not signed in."))

        return runCatching {
            client.postgrest.from("campaign_character_private_notes")
                .upsert(
                    PrivateNoteUpsertDto(
                        campaignCharacterStateId = campaignCharacterStateId,
                        authorUserId = userId,
                        content = content,
                    ),
                ) {
                    onConflict = "campaign_character_state_id"
                    select()
                }
                .decodeSingle<PrivateCharacterNote>()
        }
    }

    suspend fun leaveCampaignAsPlayer(campaignId: Long): Result<Unit> {
        val client = provider.client
            ?: return Result.failure(IllegalStateException("Supabase belum dikonfigurasi."))
        val userId = client.auth.currentUserOrNull()?.id
            ?: return Result.failure(IllegalStateException("User not signed in."))

        return runCatching {
            client.postgrest.from("campaign_members")
                .update({
                    set("membership_status", "left")
                }) {
                    filter {
                        eq("campaign_id", campaignId)
                        eq("user_id", userId)
                        eq("role", "player")
                    }
                }
        }
    }

    /**
     * Player Initiative Submission (FR-09.3): submits once with is_locked_by_player = true.
     * Backend RLS blocks subsequent Player UPDATEs; DM retains final override authority.
     */
    suspend fun submitPlayerInitiative(
        encounterId: Long,
        campaignId: Long,
        ccsId: Long,
        totalInitiative: Int,
    ): Result<Unit> {
        val client = provider.client
            ?: return Result.failure(IllegalStateException("Supabase belum dikonfigurasi."))
        val userId = client.auth.currentUserOrNull()?.id
            ?: return Result.failure(IllegalStateException("User not signed in."))

        return runCatching {
            client.postgrest.from("initiative_entries")
                .insert(
                    PlayerInitiativeInsertDto(
                        encounterId = encounterId,
                        campaignId = campaignId,
                        participantType = "character",
                        participantId = ccsId,
                        initiativeScore = totalInitiative,
                        isLockedByPlayer = true,
                        submittedBy = userId,
                    ),
                )
        }
    }

    /**
     * Opens a campaign Realtime channel emitting invalidation pings whenever DM updates
     * campaign_character_states, status_effects, sessions, encounters, initiative_entries,
     * or encounter_monster_shared_state (STRICTLY never encounter_monsters — FR-08.5).
     */
    fun createCampaignRealtimeChannel(campaignId: Long): Pair<RealtimeChannel?, Flow<Unit>> {
        val client = provider.client ?: return null to emptyFlow()
        val channel = client.realtime.channel("campaign-player-$campaignId")
        val campaignFlow = channel.postgresChangeFlow<PostgresAction.Update>(schema = "public") {
            table = "campaigns"
            filter("id", FilterOperator.EQ, campaignId)
        }.map { Unit }
        val ccsFlow = channel.postgresChangeFlow<PostgresAction>(schema = "public") {
            table = "campaign_character_states"
            filter("campaign_id", FilterOperator.EQ, campaignId)
        }.map { Unit }

        val effectsFlow = channel.postgresChangeFlow<PostgresAction>(schema = "public") {
            table = "status_effects"
            filter("campaign_id", FilterOperator.EQ, campaignId)
        }.map { Unit }

        val sessionsFlow = channel.postgresChangeFlow<PostgresAction>(schema = "public") {
            table = "sessions"
            filter("campaign_id", FilterOperator.EQ, campaignId)
        }.map { Unit }

        val encountersFlow = channel.postgresChangeFlow<PostgresAction>(schema = "public") {
            table = "encounters"
            filter("campaign_id", FilterOperator.EQ, campaignId)
        }.map { Unit }

        val initFlow = channel.postgresChangeFlow<PostgresAction>(schema = "public") {
            table = "initiative_entries"
            filter("campaign_id", FilterOperator.EQ, campaignId)
        }.map { Unit }

        val sharedMonstersFlow = channel.postgresChangeFlow<PostgresAction>(schema = "public") {
            table = "encounter_monster_shared_state"
            filter("campaign_id", FilterOperator.EQ, campaignId)
        }.map { Unit }

        return channel to merge(campaignFlow, ccsFlow, effectsFlow, sessionsFlow, encountersFlow, initFlow, sharedMonstersFlow)
    }
}
