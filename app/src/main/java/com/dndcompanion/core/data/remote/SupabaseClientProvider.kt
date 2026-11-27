package com.dndcompanion.core.data.remote

import com.dndcompanion.BuildConfig
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.realtime.Realtime
import io.ktor.client.engine.okhttp.OkHttp

/**
 * Provides the single SupabaseClient instance configured from untracked local.properties
 * via BuildConfig. Never uses or embeds service_role keys (AGENTS.md §8 & §11).
 */
class SupabaseClientProvider(
    val supabaseUrl: String = BuildConfig.SUPABASE_URL,
    val publishableKey: String = BuildConfig.SUPABASE_PUBLISHABLE_KEY,
) {
    val isConfigured: Boolean
        get() = supabaseUrl.startsWith("https://") &&
            publishableKey.isNotBlank() &&
            !supabaseUrl.contains("your-project-ref")

    val client: SupabaseClient? by lazy {
        if (!isConfigured) {
            null
        } else {
            createSupabaseClient(
                supabaseUrl = supabaseUrl,
                supabaseKey = publishableKey,
            ) {
                httpEngine = OkHttp.create()
                install(Auth)
                install(Postgrest)
                install(Realtime)
            }
        }
    }
}
