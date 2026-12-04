package com.dndcompanion.app

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import com.dndcompanion.core.audio.LocalDndSoundManager
import com.dndcompanion.core.data.repository.AuthSessionState
import com.dndcompanion.core.designsystem.DndTheme
import com.dndcompanion.core.designsystem.DndThemeMode
import com.dndcompanion.core.model.CampaignRole
import com.dndcompanion.core.model.CampaignSceneBannerCache
import com.dndcompanion.core.model.CampaignSummary
import com.dndcompanion.core.model.CharacterProfile
import com.dndcompanion.feature.auth.AuthScreen
import com.dndcompanion.feature.auth.AuthViewModel
import com.dndcompanion.feature.character.CharacterDetailScreen
import com.dndcompanion.feature.character.CharacterWizardScreen
import com.dndcompanion.feature.character.CharacterWizardViewModel
import com.dndcompanion.feature.dm.DmCampaignShell
import com.dndcompanion.feature.dm.DmCampaignViewModel
import com.dndcompanion.feature.home.CampaignHomeScreen
import com.dndcompanion.feature.player.PlayerCampaignShell
import com.dndcompanion.feature.player.PlayerCampaignViewModel
import kotlinx.coroutines.launch

private sealed interface AuthenticatedRoute {
    data object Home : AuthenticatedRoute
    data class CharacterWizard(val editingProfile: CharacterProfile? = null) : AuthenticatedRoute
    data class CharacterDetail(val profile: CharacterProfile) : AuthenticatedRoute
    data class PlayerCampaign(val campaign: CampaignSummary) : AuthenticatedRoute
    data class DmCampaign(val campaign: CampaignSummary) : AuthenticatedRoute
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }

        val container = (application as DndCompanionApplication).container

        setContent {
            val themeMode by container.themePreferences.themeMode.collectAsStateWithLifecycle(
                initialValue = DndThemeMode.SYSTEM,
            )
            val soundEnabled by container.themePreferences.soundEffectsEnabled.collectAsStateWithLifecycle(
                initialValue = true,
            )
            val isDark = when (themeMode) {
                DndThemeMode.SYSTEM -> isSystemInDarkTheme()
                DndThemeMode.DARK -> true
                DndThemeMode.LIGHT -> false
            }

            val view = LocalView.current
            SideEffect {
                container.soundManager.isEnabled = soundEnabled
                val controller = WindowInsetsControllerCompat(window, view)
                controller.isAppearanceLightStatusBars = !isDark
                controller.isAppearanceLightNavigationBars = !isDark
            }

            CompositionLocalProvider(LocalDndSoundManager provides container.soundManager) {
                DndTheme(themeMode = themeMode) {
                    DndCompanionRoot(
                        container = container,
                        themeMode = themeMode,
                    )
                }
            }
        }
    }
}

@Composable
private fun DndCompanionRoot(
    container: DndAppContainer,
    themeMode: DndThemeMode,
) {
    val scope = rememberCoroutineScope()
    val authState by container.authRepository.authState.collectAsStateWithLifecycle(
        initialValue = AuthSessionState.Loading,
    )
    var previewWithoutBackend by rememberSaveable { mutableStateOf(false) }
    var authSessionGeneration by rememberSaveable { mutableIntStateOf(0) }

    when (val current = authState) {
        AuthSessionState.Loading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }

        AuthSessionState.Unconfigured,
        AuthSessionState.SignedOut,
        -> {
            if (previewWithoutBackend && current is AuthSessionState.Unconfigured) {
                AuthenticatedAppShell(
                    container = container,
                    displayName = "Tabletop Preview",
                    email = "preview",
                    authSessionGeneration = authSessionGeneration,
                    isBackendConfigured = false,
                    themeMode = themeMode,
                    onSelectTheme = { mode ->
                        scope.launch { container.themePreferences.setThemeMode(mode) }
                    },
                    onSignOut = {
                        authSessionGeneration += 1
                        previewWithoutBackend = false
                    },
                )
            } else {
                val authVm: AuthViewModel = viewModel(
                    key = "auth_$authSessionGeneration",
                    factory = AuthViewModel.Factory(container.authRepository),
                )
                AuthScreen(
                    viewModel = authVm,
                    onContinueDemoPreview = { previewWithoutBackend = true },
                )
            }
        }

        is AuthSessionState.SignedIn -> {
            AuthenticatedAppShell(
                container = container,
                displayName = current.displayName,
                email = current.email,
                authSessionGeneration = authSessionGeneration,
                isBackendConfigured = container.authRepository.isBackendConfigured,
                themeMode = themeMode,
                onSelectTheme = { mode ->
                    scope.launch { container.themePreferences.setThemeMode(mode) }
                },
                onSignOut = {
                    scope.launch {
                        container.themePreferences.clearWizardDraft()
                        CampaignSceneBannerCache.clear()
                        authSessionGeneration += 1
                        container.authRepository.signOut()
                    }
                },
            )
        }
    }
}

@Composable
private fun AuthenticatedAppShell(
    container: DndAppContainer,
    displayName: String,
    email: String,
    authSessionGeneration: Int,
    isBackendConfigured: Boolean,
    themeMode: DndThemeMode,
    onSelectTheme: (DndThemeMode) -> Unit,
    onSignOut: () -> Unit,
) {
    val accountScopeKey = "${email.lowercase().trim()}_$authSessionGeneration"
    val backStack = remember(accountScopeKey) { mutableStateListOf<AuthenticatedRoute>(AuthenticatedRoute.Home) }
    val scope = rememberCoroutineScope()
    var characterRefreshKey by rememberSaveable(accountScopeKey) { mutableIntStateOf(0) }
    var wizardSessionId by rememberSaveable(accountScopeKey) { mutableIntStateOf(0) }

    fun popBack() {
        if (backStack.size > 1) {
            backStack.removeAt(backStack.lastIndex)
        }
    }

    NavDisplay(
        backStack = backStack,
        onBack = ::popBack,
        entryProvider = { route ->
            when (route) {
                AuthenticatedRoute.Home -> NavEntry(route) {
                    CampaignHomeScreen(
                        displayName = displayName,
                        email = email,
                        isBackendConfigured = isBackendConfigured,
                        themeMode = themeMode,
                        campaignRepository = container.campaignRepository,
                        characterRepository = container.characterRepository,
                        srdCatalogLoader = container.srdCatalogLoader,
                        characterRefreshKey = characterRefreshKey,
                        onOpenCampaign = { campaign ->
                            if (campaign.role == CampaignRole.DM) {
                                backStack.add(AuthenticatedRoute.DmCampaign(campaign))
                            } else {
                                backStack.add(AuthenticatedRoute.PlayerCampaign(campaign))
                            }
                        },
                        onCreateCharacter = {
                            wizardSessionId += 1
                            backStack.add(AuthenticatedRoute.CharacterWizard(editingProfile = null))
                        },
                        onSelectCharacter = { profile ->
                            backStack.add(AuthenticatedRoute.CharacterDetail(profile))
                        },
                        onSelectTheme = onSelectTheme,
                        onToggleSoundEffects = { enabled ->
                            container.soundManager.isEnabled = enabled
                            scope.launch { container.themePreferences.setSoundEffectsEnabled(enabled) }
                        },
                        onSignOut = onSignOut,
                    )
                }

                is AuthenticatedRoute.CharacterWizard -> NavEntry(route) {
                    val wizardVm: CharacterWizardViewModel = viewModel(
                        key = "wizard_${accountScopeKey}_${route.editingProfile?.id ?: 0L}_${wizardSessionId}",
                        factory = CharacterWizardViewModel.Factory(
                            characterRepository = container.characterRepository,
                            srdCatalogLoader = container.srdCatalogLoader,
                            preferencesDataStore = container.themePreferences,
                            initialProfile = route.editingProfile,
                        ),
                    )
                    CharacterWizardScreen(
                        viewModel = wizardVm,
                        onClose = ::popBack,
                        onCharacterSaved = {
                            characterRefreshKey += 1
                            // Return to Home (Library) cleanly after saving
                            while (backStack.size > 1) {
                                backStack.removeAt(backStack.lastIndex)
                            }
                        },
                    )
                }

                is AuthenticatedRoute.CharacterDetail -> NavEntry(route) {
                    CharacterDetailScreen(
                        profile = route.profile,
                        characterRepository = container.characterRepository,
                        onBack = ::popBack,
                        onEdit = { profileToEdit ->
                            wizardSessionId += 1
                            backStack.add(AuthenticatedRoute.CharacterWizard(editingProfile = profileToEdit))
                        },
                        onMutatedAndClose = {
                            characterRefreshKey += 1
                            popBack()
                        },
                    )
                }

                is AuthenticatedRoute.PlayerCampaign -> NavEntry(route) {
                    val playerVm: PlayerCampaignViewModel = viewModel(
                        key = "player_campaign_${accountScopeKey}_${route.campaign.id}",
                        factory = PlayerCampaignViewModel.Factory(
                            campaign = route.campaign,
                            playerRepository = container.playerCampaignRepository,
                            characterRepository = container.characterRepository,
                            srdCatalogLoader = container.srdCatalogLoader,
                        ),
                    )
                    PlayerCampaignShell(
                        viewModel = playerVm,
                        onExitCampaign = ::popBack,
                        onCreateCharacter = {
                            wizardSessionId += 1
                            backStack.add(AuthenticatedRoute.CharacterWizard(editingProfile = null))
                        },
                    )
                }

                is AuthenticatedRoute.DmCampaign -> NavEntry(route) {
                    val dmVm: DmCampaignViewModel = viewModel(
                        key = "dm_campaign_${accountScopeKey}_${route.campaign.id}",
                        factory = DmCampaignViewModel.Factory(
                            campaign = route.campaign,
                            dmRepository = container.dmCampaignRepository,
                            srdCatalogLoader = container.srdCatalogLoader,
                        ),
                    )
                    DmCampaignShell(
                        viewModel = dmVm,
                        onExitCampaign = ::popBack,
                    )
                }
            }
        },
    )
}
