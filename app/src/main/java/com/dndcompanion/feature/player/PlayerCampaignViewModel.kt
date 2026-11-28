package com.dndcompanion.feature.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.dndcompanion.core.data.repository.CampaignMemberInfo
import com.dndcompanion.core.data.repository.CharacterRepository
import com.dndcompanion.core.data.repository.EncounterDto
import com.dndcompanion.core.data.repository.InitiativeEntryDto
import com.dndcompanion.core.data.repository.PlayerAllyCombatSummary
import com.dndcompanion.core.data.repository.PlayerCampaignRepository
import com.dndcompanion.core.data.repository.SessionInfo
import com.dndcompanion.core.data.repository.SharedMonsterStateDto
import com.dndcompanion.core.model.CampaignCharacterState
import com.dndcompanion.core.model.CampaignStatus
import com.dndcompanion.core.model.CampaignSummary
import com.dndcompanion.core.model.CharacterProfile
import com.dndcompanion.core.model.StatusEffect
import io.github.jan.supabase.realtime.RealtimeChannel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class NoteSaveStatus {
    SAVED,
    UNSAVED,
    SAVING,
    FAILED,
}

data class PlayerCampaignUiState(
    val campaign: CampaignSummary,
    val isLoading: Boolean = true,
    val isRealtimeLive: Boolean = false,
    val errorMessage: String? = null,
    val activeState: CampaignCharacterState? = null,
    val linkedProfile: CharacterProfile? = null,
    val statusEffects: List<StatusEffect> = emptyList(),
    val activeSession: SessionInfo? = null,
    val members: List<CampaignMemberInfo> = emptyList(),
    val activeEncounter: EncounterDto? = null,
    val initiativeEntries: List<InitiativeEntryDto> = emptyList(),
    val sharedMonsters: List<SharedMonsterStateDto> = emptyList(),
    val partyAllies: List<PlayerAllyCombatSummary> = emptyList(),
    val availableCharacters: List<CharacterProfile> = emptyList(),
    val privateNoteDraft: String = "",
    val noteSaveStatus: NoteSaveStatus = NoteSaveStatus.SAVED,
    val noteError: String? = null,
    val isSubmittingAction: Boolean = false,
) {
    val isArchived: Boolean
        get() = campaign.campaignStatus == CampaignStatus.ARCHIVED

    val needsCharacterAssignment: Boolean
        get() = !isLoading && activeState == null
}

class PlayerCampaignViewModel(
    campaign: CampaignSummary,
    private val playerRepository: PlayerCampaignRepository,
    private val characterRepository: CharacterRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(PlayerCampaignUiState(campaign = campaign))
    val uiState: StateFlow<PlayerCampaignUiState> = _uiState.asStateFlow()

    private var realtimeChannel: RealtimeChannel? = null
    private var realtimeJob: Job? = null

    init {
        refreshAll()
        startRealtimeSubscription(campaign.id)
    }

    fun refreshAll() {
        val campaignId = _uiState.value.campaign.id
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = it.activeState == null && it.availableCharacters.isEmpty()) }
            val chars = characterRepository.fetchMyCharacters(includeArchived = false).getOrDefault(emptyList())
            playerRepository.loadPlayerSnapshot(campaignId).fold(
                onSuccess = { snap ->
                    _uiState.update { current ->
                        val shouldKeepLocalDraft = current.noteSaveStatus == NoteSaveStatus.UNSAVED ||
                            current.noteSaveStatus == NoteSaveStatus.FAILED
                        current.copy(
                            isLoading = false,
                            errorMessage = null,
                            activeState = snap.activeState,
                            linkedProfile = snap.linkedProfile,
                            statusEffects = snap.statusEffects,
                            activeSession = snap.activeSession,
                            members = snap.members,
                            activeEncounter = snap.activeEncounter,
                            initiativeEntries = snap.initiativeEntries,
                            sharedMonsters = snap.sharedMonsters,
                            partyAllies = snap.partyAllies,
                            availableCharacters = chars,
                            privateNoteDraft = if (shouldKeepLocalDraft) {
                                current.privateNoteDraft
                            } else {
                                snap.privateNote?.content.orEmpty()
                            },
                            noteSaveStatus = if (shouldKeepLocalDraft) current.noteSaveStatus else NoteSaveStatus.SAVED,
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            availableCharacters = chars,
                            errorMessage = err.message ?: "Failed to load campaign state.",
                        )
                    }
                },
            )
        }
    }

    private fun startRealtimeSubscription(campaignId: Long) {
        realtimeJob?.cancel()
        realtimeJob = viewModelScope.launch {
            val (channel, changesFlow) = playerRepository.createCampaignRealtimeChannel(campaignId)
            realtimeChannel = channel
            if (channel == null) return@launch

            launch {
                var wasSubscribed = false
                channel.status.collectLatest { status ->
                    val isLive = status == RealtimeChannel.Status.SUBSCRIBED
                    _uiState.update { it.copy(isRealtimeLive = isLive) }
                    if (isLive) {
                        if (wasSubscribed) {
                            // Authoritative recovery re-fetch after reconnect (FR-11.6)
                            refreshAll()
                        } else {
                            wasSubscribed = true
                            refreshAll()
                        }
                    }
                }
            }

            launch {
                changesFlow.collectLatest {
                    refreshAll()
                }
            }

            runCatching { channel.subscribe() }
        }
    }

    fun assignHero(profile: CharacterProfile, onDone: () -> Unit = {}) {
        val campaignId = _uiState.value.campaign.id
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingAction = true, errorMessage = null) }
            playerRepository.assignHeroToCampaign(campaignId, profile).fold(
                onSuccess = {
                    _uiState.update { it.copy(isSubmittingAction = false) }
                    refreshAll()
                    onDone()
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isSubmittingAction = false,
                            errorMessage = err.message ?: "Failed to assign hero to campaign.",
                        )
                    }
                },
            )
        }
    }

    fun removeActiveHero() {
        val state = _uiState.value
        val activeId = state.activeState?.id ?: return
        if (state.isArchived) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingAction = true, errorMessage = null) }
            playerRepository.removeActiveHeroFromCampaign(state.campaign.id, activeId).fold(
                onSuccess = {
                    _uiState.update { it.copy(isSubmittingAction = false, activeState = null, linkedProfile = null) }
                    refreshAll()
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isSubmittingAction = false,
                            errorMessage = err.message ?: "Failed to remove hero.",
                        )
                    }
                },
            )
        }
    }

    fun toggleExtraVisibility(newVisibility: String) {
        val state = _uiState.value
        val activeId = state.activeState?.id ?: return
        if (state.isArchived) return
        viewModelScope.launch {
            playerRepository.updateExtraVisibility(activeId, newVisibility).fold(
                onSuccess = { refreshAll() },
                onFailure = { err ->
                    _uiState.update { it.copy(errorMessage = err.message ?: "Failed to update visibility.") }
                },
            )
        }
    }

    fun onPrivateNoteChanged(text: String) {
        _uiState.update {
            it.copy(
                privateNoteDraft = text,
                noteSaveStatus = NoteSaveStatus.UNSAVED,
                noteError = null,
            )
        }
    }

    fun savePrivateNote() {
        val stateId = _uiState.value.activeState?.id ?: return
        val draft = _uiState.value.privateNoteDraft
        viewModelScope.launch {
            _uiState.update { it.copy(noteSaveStatus = NoteSaveStatus.SAVING, noteError = null) }
            playerRepository.savePrivateNote(stateId, draft).fold(
                onSuccess = {
                    _uiState.update { it.copy(noteSaveStatus = NoteSaveStatus.SAVED, noteError = null) }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            noteSaveStatus = NoteSaveStatus.FAILED,
                            noteError = err.message ?: "Draft unsaved (offline). Tap Retry Save.",
                        )
                    }
                },
            )
        }
    }

    fun submitInitiative(totalInitiative: Int, onSubmitted: () -> Unit = {}) {
        val state = _uiState.value
        val encId = state.activeEncounter?.id ?: return
        val ccsId = state.activeState?.id ?: return
        if (state.isArchived) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingAction = true, errorMessage = null) }
            playerRepository.submitPlayerInitiative(encId, state.campaign.id, ccsId, totalInitiative).fold(
                onSuccess = {
                    _uiState.update { it.copy(isSubmittingAction = false) }
                    refreshAll()
                    onSubmitted()
                },
                onFailure = { err ->
                    android.util.Log.e("PlayerCampaignVM", "submitInitiative failed", err)
                    _uiState.update {
                        it.copy(
                            isSubmittingAction = false,
                            errorMessage = err.message ?: "Failed to submit initiative.",
                        )
                    }
                },
            )
        }
    }

    fun leaveCampaign(onLeft: () -> Unit) {
        val campaignId = _uiState.value.campaign.id
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingAction = true, errorMessage = null) }
            playerRepository.leaveCampaignAsPlayer(campaignId).fold(
                onSuccess = {
                    _uiState.update { it.copy(isSubmittingAction = false) }
                    onLeft()
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isSubmittingAction = false,
                            errorMessage = err.message ?: "Failed to leave campaign.",
                        )
                    }
                },
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        realtimeJob?.cancel()
        val ch = realtimeChannel
        if (ch != null) {
            kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                runCatching { ch.unsubscribe() }
            }
        }
    }

    class Factory(
        private val campaign: CampaignSummary,
        private val playerRepository: PlayerCampaignRepository,
        private val characterRepository: CharacterRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PlayerCampaignViewModel(
                campaign = campaign,
                playerRepository = playerRepository,
                characterRepository = characterRepository,
            ) as T
        }
    }
}
