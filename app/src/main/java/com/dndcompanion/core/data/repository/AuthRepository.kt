package com.dndcompanion.core.data.repository

import com.dndcompanion.core.data.remote.SupabaseClientProvider
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

sealed interface AuthSessionState {
    data object Loading : AuthSessionState
    data object Unconfigured : AuthSessionState
    data object SignedOut : AuthSessionState
    data class SignedIn(
        val userId: String,
        val email: String,
        val displayName: String,
    ) : AuthSessionState
}

class AuthRepository(
    private val provider: SupabaseClientProvider,
) {
    val isBackendConfigured: Boolean
        get() = provider.isConfigured

    val authState: Flow<AuthSessionState> = provider.client?.auth?.sessionStatus?.map { status ->
        when (status) {
            is SessionStatus.Authenticated -> {
                val user = status.session.user
                val metadataName = user?.userMetadata?.get("display_name")
                    ?.toString()
                    ?.trim('"')
                    .orEmpty()
                val email = user?.email.orEmpty()
                AuthSessionState.SignedIn(
                    userId = user?.id.orEmpty(),
                    email = email,
                    displayName = metadataName.ifBlank { email.substringBefore("@").ifBlank { "Adventurer" } },
                )
            }
            SessionStatus.Initializing -> AuthSessionState.Loading
            is SessionStatus.NotAuthenticated -> AuthSessionState.SignedOut
            is SessionStatus.RefreshFailure -> AuthSessionState.SignedOut
        }
    } ?: flowOf(AuthSessionState.Unconfigured)

    suspend fun signIn(email: String, password: String): Result<Unit> {
        val client = provider.client
            ?: return Result.failure(IllegalStateException("Supabase belum dikonfigurasi di local.properties."))
        return runCatching {
            client.auth.signInWith(Email) {
                this.email = email.trim()
                this.password = password
            }
        }
    }

    suspend fun signUp(displayName: String, email: String, password: String): Result<Unit> {
        val client = provider.client
            ?: return Result.failure(IllegalStateException("Supabase belum dikonfigurasi di local.properties."))
        return runCatching {
            client.auth.signUpWith(Email) {
                this.email = email.trim()
                this.password = password
                data = buildJsonObject {
                    put("display_name", displayName.trim())
                }
            }
        }
    }

    suspend fun signOut(): Result<Unit> {
        val client = provider.client ?: return Result.success(Unit)
        return runCatching {
            client.auth.signOut()
        }
    }
}
