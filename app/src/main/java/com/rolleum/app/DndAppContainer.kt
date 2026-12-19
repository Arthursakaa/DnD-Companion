package com.rolleum.app

import android.content.Context
import com.rolleum.core.audio.DndSoundManager
import com.rolleum.core.data.preferences.ThemePreferencesDataStore
import com.rolleum.core.data.remote.SupabaseClientProvider
import com.rolleum.core.data.repository.AuthRepository
import com.rolleum.core.data.repository.CampaignRepository
import com.rolleum.core.data.repository.CharacterRepository
import com.rolleum.core.data.repository.DmCampaignRepository
import com.rolleum.core.data.repository.PlayerCampaignRepository
import com.rolleum.core.data.rules.SrdCatalogLoader

/**
 * Lightweight manual Dependency Injection container (approved Phase 5 Option A).
 * Transparent wiring with zero annotation-processing overhead.
 */
class DndAppContainer(context: Context) {
    private val appContext = context.applicationContext

    val supabaseClientProvider: SupabaseClientProvider by lazy {
        SupabaseClientProvider()
    }

    val themePreferences: ThemePreferencesDataStore by lazy {
        ThemePreferencesDataStore(appContext)
    }

    val soundManager: DndSoundManager by lazy {
        DndSoundManager(appContext)
    }

    val srdCatalogLoader: SrdCatalogLoader by lazy {
        SrdCatalogLoader(appContext)
    }

    val authRepository: AuthRepository by lazy {
        AuthRepository(supabaseClientProvider)
    }

    val campaignRepository: CampaignRepository by lazy {
        CampaignRepository(supabaseClientProvider)
    }

    val characterRepository: CharacterRepository by lazy {
        CharacterRepository(supabaseClientProvider)
    }

    val playerCampaignRepository: PlayerCampaignRepository by lazy {
        PlayerCampaignRepository(
            provider = supabaseClientProvider,
            characterRepository = characterRepository,
        )
    }

    val dmCampaignRepository: DmCampaignRepository by lazy {
        DmCampaignRepository(supabaseClientProvider)
    }
}
