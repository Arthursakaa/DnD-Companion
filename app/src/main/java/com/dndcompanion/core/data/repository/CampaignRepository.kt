package com.dndcompanion.core.data.repository

import com.dndcompanion.core.data.remote.SupabaseClientProvider
import com.dndcompanion.core.model.CampaignRole
import com.dndcompanion.core.model.CampaignSceneBannerCache
import com.dndcompanion.core.model.CampaignSceneBannerCatalog
import com.dndcompanion.core.model.CampaignSummary
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.rpc
import io.github.jan.supabase.realtime.PostgresAction
import io.github.jan.supabase.realtime.RealtimeChannel
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.postgresChangeFlow
import io.github.jan.supabase.realtime.realtime
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

@Serializable
private data class CampaignRowDto(
    val id: Long,
    val name: String,
    val status: String = "active",
    @SerialName("max_players") val maxPlayers: Int = 6,
    @SerialName("invite_code") val inviteCode: String = "",
    @SerialName("invite_enabled") val inviteEnabled: Boolean = true,
)

internal suspend fun SupabaseClient.loadCampaignStatus(campaignId: Long): String =
    postgrest.from("campaigns").select {
        filter { eq("id", campaignId) }
    }.decodeSingle<CampaignRowDto>().status

@Serializable
private data class MembershipRowDto(
    @SerialName("campaign_id") val campaignId: Long,
    val role: String = "player",
    @SerialName("membership_status") val membershipStatus: String = "active",
)

@Serializable
data class CreateCampaignResult(
    @SerialName("campaign_id") val campaignId: Long,
    @SerialName("invite_code") val inviteCode: String,
)

@Serializable
data class JoinCampaignResult(
    @SerialName("campaign_id") val campaignId: Long,
    @SerialName("already_member") val alreadyMember: Boolean,
)

@Serializable
private data class CampaignStatePreviewDto(
    @SerialName("campaign_id") val campaignId: Long,
    @SerialName("character_profile_id") val characterProfileId: Long,
    @SerialName("player_user_id") val playerUserId: String,
    @SerialName("is_active_in_campaign") val isActiveInCampaign: Boolean = true,
    @SerialName("current_hp") val currentHp: Int = 10,
    @SerialName("max_hp") val maxHp: Int = 10,
    @SerialName("campaign_level") val campaignLevel: Int = 1,
)

@Serializable
private data class SessionPreviewDto(
    @SerialName("campaign_id") val campaignId: Long,
    @SerialName("session_number") val sessionNumber: Int = 1,
    val title: String? = null,
    val status: String = "active",
)

class CampaignRepository(
    private val provider: SupabaseClientProvider,
) {
    suspend fun fetchMyCampaigns(): Result<List<CampaignSummary>> {
        val client = provider.client
            ?: return Result.success(emptyList())
        val userId = client.auth.currentUserOrNull()?.id
            ?: return Result.success(emptyList())
        return runCatching {
            val campaigns = client.postgrest.from("campaigns")
                .select()
                .decodeList<CampaignRowDto>()

            val memberships = client.postgrest.from("campaign_members")
                .select {
                    filter {
                        eq("user_id", userId)
                        eq("membership_status", "active")
                    }
                }
                .decodeList<MembershipRowDto>()

            val roleByCampaign = memberships.associate { dto ->
                dto.campaignId to if (dto.role == "dm") CampaignRole.DM else CampaignRole.PLAYER
            }

            val allStates = runCatching {
                client.postgrest.from("campaign_character_states")
                    .select {
                        filter { eq("is_active_in_campaign", true) }
                    }
                    .decodeList<CampaignStatePreviewDto>()
            }.getOrDefault(emptyList())

            val allSessions = runCatching {
                client.postgrest.from("sessions")
                    .select()
                    .decodeList<SessionPreviewDto>()
            }.getOrDefault(emptyList())

            val statesByCampaign = allStates.groupBy { it.campaignId }
            val sessionsByCampaign = allSessions.groupBy { it.campaignId }

            campaigns.map { row ->
                val campaignStates = statesByCampaign[row.id].orEmpty()
                val myHeroState = campaignStates.firstOrNull { it.playerUserId == userId }
                val campaignSessions = sessionsByCampaign[row.id].orEmpty()
                val liveSession = campaignSessions.firstOrNull { row.status == "active" && it.status == "active" }
                val latestSessionWithScene = campaignSessions
                    .sortedByDescending { it.sessionNumber }
                    .firstNotNullOfOrNull { CampaignSceneBannerCatalog.extractSceneKey(it.title) }
                val resolvedSceneKey = latestSessionWithScene ?: CampaignSceneBannerCache.get(row.id)
                if (resolvedSceneKey != null) {
                    CampaignSceneBannerCache.set(row.id, resolvedSceneKey)
                }
                CampaignSummary(
                    id = row.id,
                    name = row.name,
                    status = row.status,
                    maxPlayers = row.maxPlayers,
                    inviteCode = row.inviteCode,
                    inviteEnabled = row.inviteEnabled,
                    role = roleByCampaign[row.id] ?: CampaignRole.PLAYER,
                    hasActiveSession = liveSession != null,
                    activeSessionNumber = liveSession?.sessionNumber,
                    activePartyCount = campaignStates.size,
                    assignedCharacterId = myHeroState?.characterProfileId,
                    assignedHeroLevel = myHeroState?.campaignLevel,
                    assignedHeroCurrentHp = myHeroState?.currentHp,
                    assignedHeroMaxHp = myHeroState?.maxHp,
                    sceneBannerKey = resolvedSceneKey,
                )
            }
        }
    }

    suspend fun observeCampaignUpdates(onRefresh: () -> Unit) {
        val client = provider.client ?: return
        val channel = client.realtime.channel("guild-hall-campaigns")
        val updates = channel.postgresChangeFlow<PostgresAction.Update>(schema = "public") {
            table = "campaigns"
        }

        try {
            coroutineScope {
                launch { updates.collect { onRefresh() } }
                launch {
                    channel.status.collect {
                        if (it == RealtimeChannel.Status.SUBSCRIBED) onRefresh()
                    }
                }
                channel.subscribe()
            }
        } finally {
            withContext(NonCancellable) {
                runCatching { client.realtime.removeChannel(channel) }
            }
        }
    }

    suspend fun createCampaign(name: String, maxPlayers: Int): Result<CreateCampaignResult> {
        val client = provider.client
            ?: return Result.failure(IllegalStateException("Supabase is not configured."))
        return runCatching {
            client.postgrest.rpc(
                function = "create_campaign_with_dm",
                parameters = buildJsonObject {
                    put("p_name", name.trim())
                    put("p_max_players", maxPlayers)
                },
            ).decodeList<CreateCampaignResult>().first()
        }
    }

    suspend fun joinCampaignByCode(inviteCode: String): Result<JoinCampaignResult> {
        val client = provider.client
            ?: return Result.failure(IllegalStateException("Supabase is not configured."))
        return runCatching {
            client.postgrest.rpc(
                function = "join_campaign_by_invite_code",
                parameters = buildJsonObject {
                    put("p_code", inviteCode.trim().uppercase())
                },
            ).decodeList<JoinCampaignResult>().first()
        }
    }
}
