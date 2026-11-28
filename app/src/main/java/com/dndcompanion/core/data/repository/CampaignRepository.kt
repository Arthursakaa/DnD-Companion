package com.dndcompanion.core.data.repository

import com.dndcompanion.core.data.remote.SupabaseClientProvider
import com.dndcompanion.core.model.CampaignRole
import com.dndcompanion.core.model.CampaignSummary
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.rpc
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

            campaigns.map { row ->
                CampaignSummary(
                    id = row.id,
                    name = row.name,
                    status = row.status,
                    maxPlayers = row.maxPlayers,
                    inviteCode = row.inviteCode,
                    inviteEnabled = row.inviteEnabled,
                    role = roleByCampaign[row.id] ?: CampaignRole.PLAYER,
                )
            }
        }
    }

    suspend fun createCampaign(name: String, maxPlayers: Int): Result<CreateCampaignResult> {
        val client = provider.client
            ?: return Result.failure(IllegalStateException("Supabase belum dikonfigurasi."))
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
            ?: return Result.failure(IllegalStateException("Supabase belum dikonfigurasi."))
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
