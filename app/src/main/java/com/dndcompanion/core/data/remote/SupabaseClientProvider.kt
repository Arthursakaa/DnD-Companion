package com.dndcompanion.core.data.remote

import com.dndcompanion.BuildConfig
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.serializer.KotlinXSerializer
import io.ktor.client.engine.okhttp.OkHttp
import kotlinx.serialization.json.Json
import okhttp3.Dns
import java.net.Inet6Address
import java.net.InetAddress
import java.util.concurrent.TimeUnit
import kotlin.time.Duration.Companion.seconds

/**
 * Provides the single SupabaseClient instance configured from untracked local.properties
 * via BuildConfig. Never uses or embeds service_role keys (AGENTS.md §8 & §11).
 *
 * Uses generous timeouts and IPv4-preferred DNS sorting to avoid dual-stack stalls on
 * mobile networks and Android emulators.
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
                defaultSerializer = KotlinXSerializer(
                    Json {
                        ignoreUnknownKeys = true
                        encodeDefaults = true
                    },
                )
                requestTimeout = 30.seconds
                httpEngine = OkHttp.create {
                    config {
                        connectTimeout(20, TimeUnit.SECONDS)
                        readTimeout(30, TimeUnit.SECONDS)
                        writeTimeout(30, TimeUnit.SECONDS)
                        pingInterval(20, TimeUnit.SECONDS)
                        retryOnConnectionFailure(true)
                        dns(
                            object : Dns {
                                override fun lookup(hostname: String): List<InetAddress> {
                                    return Dns.SYSTEM.lookup(hostname).sortedBy { it is Inet6Address }
                                }
                            },
                        )
                    }
                }
                install(Auth)
                install(Postgrest)
                install(Realtime)
            }
        }
    }
}
