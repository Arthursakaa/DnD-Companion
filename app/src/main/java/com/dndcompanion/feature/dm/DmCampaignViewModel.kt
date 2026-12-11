package com.dndcompanion.feature.dm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.dndcompanion.core.data.repository.CampaignMemberInfo
import com.dndcompanion.core.data.repository.DmCampaignRepository
import com.dndcompanion.core.data.repository.EncounterDto
import com.dndcompanion.core.data.repository.EncounterMonsterDto
import com.dndcompanion.core.data.repository.InitiativeEntryDto
import com.dndcompanion.core.data.repository.MonsterTemplateDto
import com.dndcompanion.core.data.repository.MonsterVisibilityConfig
import com.dndcompanion.core.data.repository.PartyMemberRosterItem
import com.dndcompanion.core.data.repository.SessionInfo
import com.dndcompanion.core.data.rules.SrdCatalogLoader
import com.dndcompanion.core.data.rules.SrdEquipmentItem
import com.dndcompanion.core.data.rules.SrdNamedEntry
import com.dndcompanion.core.data.rules.SrdSpell
import com.dndcompanion.core.model.ActiveMerchantShopState
import com.dndcompanion.core.model.CampaignMerchantCatalog
import com.dndcompanion.core.model.CampaignSceneBannerCache
import com.dndcompanion.core.model.CampaignSceneBannerCatalog
import com.dndcompanion.core.model.CampaignStatus
import com.dndcompanion.core.model.CampaignSummary
import com.dndcompanion.core.model.CoinPouch
import com.dndcompanion.core.model.CoinPouchCodec
import com.dndcompanion.core.model.EquipmentEntry
import com.dndcompanion.core.model.StatusEffect
import io.github.jan.supabase.realtime.RealtimeChannel
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

data class DmCampaignUiState(
    val campaign: CampaignSummary,
    val isLoading: Boolean = true,
    val isRealtimeLive: Boolean = false,
    val errorMessage: String? = null,
    val sessions: List<SessionInfo> = emptyList(),
    val partyRoster: List<PartyMemberRosterItem> = emptyList(),
    val members: List<CampaignMemberInfo> = emptyList(),
    val activeEncounter: EncounterDto? = null,
    val encounterMonsters: List<EncounterMonsterDto> = emptyList(),
    val initiativeEntries: List<InitiativeEntryDto> = emptyList(),
    val allActiveEffects: List<StatusEffect> = emptyList(),
    val monsterCatalog: List<MonsterTemplateDto> = emptyList(),
    val monsterSearchQuery: String = "",
    val srdConditions: List<SrdNamedEntry> = emptyList(),
    val srdEquipment: List<SrdEquipmentItem> = emptyList(),
    val srdSpells: List<SrdSpell> = emptyList(),
    val isSubmitting: Boolean = false,
    val reactivationError: String? = null,
) {
    val activeSession: SessionInfo?
        get() = sessions.firstOrNull { !isArchived && it.status == "active" }

    val activeMerchantShop: ActiveMerchantShopState?
        get() = activeSession?.let { CampaignMerchantCatalog.extractShopState(it.title) }

    val isArchived: Boolean
        get() = campaign.campaignStatus == CampaignStatus.ARCHIVED
}

class DmCampaignViewModel(
    campaign: CampaignSummary,
    private val dmRepository: DmCampaignRepository,
    private val srdCatalogLoader: SrdCatalogLoader,
) : ViewModel() {

    private val _uiState = MutableStateFlow(DmCampaignUiState(campaign = campaign))
    val uiState: StateFlow<DmCampaignUiState> = _uiState.asStateFlow()

    private var realtimeChannel: RealtimeChannel? = null
    private var realtimeJob: Job? = null
    private var refreshJob: Job? = null

    init {
        refreshAll()
        loadMonsterCatalog("")
        viewModelScope.launch {
            val conditions = srdCatalogLoader.loadConditions()
            val equipment = srdCatalogLoader.loadEquipment()
            val spells = srdCatalogLoader.loadSpells()
            _uiState.update {
                it.copy(
                    srdConditions = conditions,
                    srdEquipment = equipment,
                    srdSpells = spells,
                )
            }
        }
        startRealtime(campaign.id)
    }

    fun grantEquipmentToHero(
        hero: PartyMemberRosterItem,
        item: SrdEquipmentItem,
        onDone: () -> Unit = {},
    ) {
        if (_uiState.value.isArchived) return
        val cat = item.equipmentCategories.firstOrNull()?.name ?: "Gear"
        val note = buildList {
            item.armorClass?.let { ac -> add(if (ac.dexBonus) "AC ${ac.base} + DEX" else "AC ${ac.base}") }
            item.damage?.let { d -> add("${d.damageDice} ${d.damageType.name}") }
            add("Granted by DM")
        }.joinToString(" · ")

        val updated = hero.state.basicInventory.toMutableList()
        val idx = updated.indexOfFirst { it.name.equals(item.name, ignoreCase = true) && !it.category.equals("Spell", ignoreCase = true) }
        if (idx >= 0) {
            updated[idx] = updated[idx].copy(quantity = updated[idx].quantity + 1)
        } else {
            updated.add(EquipmentEntry(name = item.name, quantity = 1, category = cat, notes = note))
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            dmRepository.updateHeroBasicInventory(hero.state.id, updated).fold(
                onSuccess = {
                    _uiState.update { it.copy(isSubmitting = false) }
                    refreshAll()
                    onDone()
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = err.message ?: "Gagal memberikan item.") }
                },
            )
        }
    }

    fun grantSpellToHero(
        hero: PartyMemberRosterItem,
        spell: SrdSpell,
        onDone: () -> Unit = {},
    ) {
        if (_uiState.value.isArchived) return
        val updated = hero.state.basicInventory.toMutableList()
        val alreadyHas = updated.any { it.category.equals("Spell", ignoreCase = true) && it.name.equals(spell.name, ignoreCase = true) }
        if (!alreadyHas) {
            updated.add(
                EquipmentEntry(
                    name = spell.name,
                    quantity = 1,
                    category = "Spell",
                    notes = if (spell.level == 0) "Cantrip · Granted by DM" else "Lv ${spell.level} · Granted by DM",
                ),
            )
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            dmRepository.updateHeroBasicInventory(hero.state.id, updated).fold(
                onSuccess = {
                    _uiState.update { it.copy(isSubmitting = false) }
                    refreshAll()
                    onDone()
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = err.message ?: "Gagal memberikan spell.") }
                },
            )
        }
    }

    fun updateHeroCoinPouch(
        hero: PartyMemberRosterItem,
        newPouch: CoinPouch,
        onDone: () -> Unit = {},
    ) {
        if (_uiState.value.isArchived) return
        val updated = CoinPouchCodec.embed(hero.state.basicInventory, newPouch)
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            dmRepository.updateHeroBasicInventory(hero.state.id, updated).fold(
                onSuccess = {
                    _uiState.update { it.copy(isSubmitting = false) }
                    refreshAll()
                    onDone()
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = err.message ?: "Failed to update hero coin pouch.",
                        )
                    }
                },
            )
        }
    }

    fun approveCoinRequest(
        hero: PartyMemberRosterItem,
        requestId: String,
    ) {
        if (_uiState.value.isArchived) return
        val updated = CoinPouchCodec.approveRequest(hero.state.basicInventory, requestId)
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            dmRepository.updateHeroBasicInventory(hero.state.id, updated).fold(
                onSuccess = {
                    _uiState.update { it.copy(isSubmitting = false) }
                    refreshAll()
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = err.message ?: "Failed to approve coin request.",
                        )
                    }
                },
            )
        }
    }

    fun rejectCoinRequest(
        hero: PartyMemberRosterItem,
        requestId: String,
    ) {
        if (_uiState.value.isArchived) return
        val updated = CoinPouchCodec.rejectRequest(hero.state.basicInventory, requestId)
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            dmRepository.updateHeroBasicInventory(hero.state.id, updated).fold(
                onSuccess = {
                    _uiState.update { it.copy(isSubmitting = false) }
                    refreshAll()
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = err.message ?: "Failed to reject coin request.",
                        )
                    }
                },
            )
        }
    }

    fun openMerchantShop(
        shopId: String,
        pricePercent: Int,
        onDone: () -> Unit = {},
    ) {
        val current = _uiState.value
        if (current.isArchived) return
        val active = current.activeSession
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            val result = if (active != null) {
                dmRepository.updateSessionMerchantShop(active.id, active.title, shopId, pricePercent)
            } else {
                val nextNum = (current.sessions.maxOfOrNull { it.sessionNumber } ?: 0) + 1
                val baseTitle = current.campaign.sceneBannerKey?.let {
                    CampaignSceneBannerCatalog.applySceneTag("Session $nextNum", it)
                } ?: "Session $nextNum"
                val taggedTitle = CampaignMerchantCatalog.applyShopTag(baseTitle, shopId, pricePercent)
                dmRepository.startSession(current.campaign.id, nextNum, taggedTitle).map { }
            }
            result.fold(
                onSuccess = {
                    _uiState.update { it.copy(isSubmitting = false) }
                    refreshAll()
                    onDone()
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = err.message ?: "Failed to open merchant shop.",
                        )
                    }
                },
            )
        }
    }

    fun closeMerchantShop(onDone: () -> Unit = {}) {
        val current = _uiState.value
        val active = current.activeSession ?: return
        if (current.isArchived) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            dmRepository.updateSessionMerchantShop(active.id, active.title, shopId = null).fold(
                onSuccess = {
                    _uiState.update { it.copy(isSubmitting = false) }
                    refreshAll()
                    onDone()
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = err.message ?: "Failed to close merchant shop.",
                        )
                    }
                },
            )
        }
    }

    fun refreshAll() {
        val campaignId = _uiState.value.campaign.id
        refreshJob?.cancel()
        refreshJob = viewModelScope.launch {
            val snapshot = dmRepository.loadDmSnapshot(campaignId)
            ensureActive()
            snapshot.fold(
                onSuccess = { snap ->
                    val latestSceneKey = snap.sessions
                        .sortedByDescending { it.sessionNumber }
                        .firstNotNullOfOrNull { CampaignSceneBannerCatalog.extractSceneKey(it.title) }
                        ?: _uiState.value.campaign.sceneBannerKey
                        ?: CampaignSceneBannerCache.get(campaignId)
                    if (latestSceneKey != null) {
                        CampaignSceneBannerCache.set(campaignId, latestSceneKey)
                    }
                    _uiState.update {
                        it.copy(
                            campaign = it.campaign.copy(status = snap.campaignStatus, sceneBannerKey = latestSceneKey),
                            isLoading = false,
                            errorMessage = null,
                            sessions = snap.sessions,
                            partyRoster = snap.partyRoster,
                            members = snap.members,
                            activeEncounter = snap.activeEncounter.takeUnless { snap.campaignStatus == "archived" },
                            encounterMonsters = snap.encounterMonsters,
                            initiativeEntries = snap.initiativeEntries,
                            allActiveEffects = snap.allActiveEffects,
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = err.message ?: "Failed to load DM control center.",
                        )
                    }
                },
            )
        }
    }

    private fun startRealtime(campaignId: Long) {
        realtimeJob?.cancel()
        realtimeJob = viewModelScope.launch {
            val (channel, changesFlow) = dmRepository.createDmRealtimeChannel(campaignId)
            realtimeChannel = channel
            if (channel == null) return@launch

            launch {
                channel.status.collectLatest { status ->
                    val isLive = status == RealtimeChannel.Status.SUBSCRIBED
                    _uiState.update { it.copy(isRealtimeLive = isLive) }
                    if (isLive) {
                        // Authoritative recovery re-fetch on SUBSCRIBED (FR-11.6)
                        refreshAll()
                    }
                }
            }

            launch {
                changesFlow.collectLatest { refreshAll() }
            }

            runCatching { channel.subscribe() }
        }
    }

    fun toggleSession() {
        val state = _uiState.value
        if (state.isArchived) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            val active = state.activeSession
            val res = if (active != null) {
                dmRepository.endSession(active.id)
            } else {
                val nextNum = (state.sessions.maxOfOrNull { it.sessionNumber } ?: 0) + 1
                dmRepository.startSession(
                    campaignId = state.campaign.id,
                    nextNumber = nextNum,
                    sceneBannerKey = state.campaign.sceneBannerKey,
                ).map { Unit }
            }
            res.fold(
                onSuccess = {
                    _uiState.update { it.copy(isSubmitting = false) }
                    refreshAll()
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = err.message) }
                },
            )
        }
    }

    fun updateSceneBanner(sceneKey: String) {
        val state = _uiState.value
        if (state.isArchived) return
        val valid = CampaignSceneBannerCatalog.findByKey(sceneKey) ?: return
        CampaignSceneBannerCache.set(state.campaign.id, valid.key)
        _uiState.update { it.copy(campaign = it.campaign.copy(sceneBannerKey = valid.key)) }

        val targetSession = state.activeSession
            ?: state.sessions.maxByOrNull { it.sessionNumber }
            ?: return

        viewModelScope.launch {
            dmRepository.updateSessionSceneBanner(
                campaignId = state.campaign.id,
                sessionId = targetSession.id,
                currentTitle = targetSession.title,
                sceneKey = valid.key,
            ).fold(
                onSuccess = { refreshAll() },
                onFailure = { err ->
                    _uiState.update { it.copy(errorMessage = err.message ?: "Failed to sync campaign scene banner.") }
                },
            )
        }
    }

    fun savePartyHpAndDeathSaves(
        ccsId: Long,
        currentHp: Int,
        tempHp: Int,
        deathSuccesses: Int,
        deathFailures: Int,
    ) {
        viewModelScope.launch {
            dmRepository.updatePartyHpAndDeathSaves(ccsId, currentHp, tempHp, deathSuccesses, deathFailures).fold(
                onSuccess = { refreshAll() },
                onFailure = { err -> _uiState.update { it.copy(errorMessage = err.message) } },
            )
        }
    }

    fun quickAdjustHeroHp(hero: PartyMemberRosterItem, delta: Int) {
        val newHp = (hero.state.currentHp + delta).coerceIn(0, hero.state.maxHp)
        val shouldResetDeathSaves = hero.state.currentHp <= 0 && newHp > 0
        val succ = if (shouldResetDeathSaves) 0 else hero.state.deathSaveSuccesses
        val fail = if (shouldResetDeathSaves) 0 else hero.state.deathSaveFailures
        savePartyHpAndDeathSaves(
            ccsId = hero.state.id,
            currentHp = newHp,
            tempHp = hero.state.tempHp,
            deathSuccesses = succ,
            deathFailures = fail,
        )
    }

    fun saveCampaignLevel(ccsId: Long, newLevel: Int) {
        viewModelScope.launch {
            dmRepository.updateCampaignLevel(ccsId, newLevel).fold(
                onSuccess = { refreshAll() },
                onFailure = { err -> _uiState.update { it.copy(errorMessage = err.message) } },
            )
        }
    }

    fun applyStatusEffect(
        targetType: String,
        targetId: Long,
        category: String,
        name: String,
        source: String,
        description: String,
        durationValue: Int?,
        durationUnit: String,
    ) {
        val campaignId = _uiState.value.campaign.id
        viewModelScope.launch {
            dmRepository.applyStatusEffect(
                campaignId = campaignId,
                targetType = targetType,
                targetId = targetId,
                category = category,
                name = name,
                source = source,
                description = description,
                durationValue = durationValue,
                durationUnit = durationUnit,
            ).fold(
                onSuccess = { refreshAll() },
                onFailure = { err -> _uiState.update { it.copy(errorMessage = err.message) } },
            )
        }
    }

    fun removeStatusEffect(effectId: Long) {
        viewModelScope.launch {
            dmRepository.removeStatusEffect(effectId).fold(
                onSuccess = { refreshAll() },
                onFailure = { err -> _uiState.update { it.copy(errorMessage = err.message) } },
            )
        }
    }

    fun startNewEncounter(title: String = "Combat Encounter") {
        val state = _uiState.value
        if (state.isArchived) return
        viewModelScope.launch {
            dmRepository.createEncounter(state.campaign.id, state.activeSession?.id, title).fold(
                onSuccess = { refreshAll() },
                onFailure = { err -> _uiState.update { it.copy(errorMessage = err.message) } },
            )
        }
    }

    fun endActiveEncounter() {
        val state = _uiState.value
        val encId = state.activeEncounter?.id
        viewModelScope.launch {
            dmRepository.endEncounter(state.campaign.id, encId).fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            activeEncounter = null,
                            encounterMonsters = emptyList(),
                            initiativeEntries = emptyList(),
                        )
                    }
                    refreshAll()
                },
                onFailure = { err -> _uiState.update { it.copy(errorMessage = err.message) } },
            )
        }
    }

    fun addPartyMemberToEncounter(ccsId: Long, initiativeScore: Int) {
        val state = _uiState.value
        val encId = state.activeEncounter?.id ?: return
        viewModelScope.launch {
            dmRepository.addCharacterToInitiative(encId, state.campaign.id, ccsId, initiativeScore).fold(
                onSuccess = { refreshAll() },
                onFailure = { err -> _uiState.update { it.copy(errorMessage = err.message) } },
            )
        }
    }

    fun addMonsterToEncounter(template: MonsterTemplateDto) {
        val state = _uiState.value
        viewModelScope.launch {
            val enc = state.activeEncounter ?: dmRepository.createEncounter(
                campaignId = state.campaign.id,
                sessionId = state.activeSession?.id,
                title = "Combat Encounter",
            ).getOrElse { err ->
                _uiState.update { it.copy(errorMessage = err.message) }
                return@launch
            }

            val existingCount = state.encounterMonsters.count { it.sourceMonsterId == template.id }
            val label = "${template.name} ${existingCount + 1}"
            val rolledInit = (Random.nextInt(1, 21) + template.initiativeMod).coerceAtLeast(1)

            dmRepository.addMonsterToEncounter(enc.id, state.campaign.id, template, label, rolledInit).fold(
                onSuccess = { refreshAll() },
                onFailure = { err -> _uiState.update { it.copy(errorMessage = err.message) } },
            )
        }
    }

    fun updateMonsterHp(monsterId: Long, newHp: Int) {
        viewModelScope.launch {
            dmRepository.updateEncounterMonsterHp(monsterId, newHp).fold(
                onSuccess = { refreshAll() },
                onFailure = { err -> _uiState.update { it.copy(errorMessage = err.message) } },
            )
        }
    }

    fun updateMonsterVisibility(monsterId: Long, visibility: MonsterVisibilityConfig) {
        viewModelScope.launch {
            dmRepository.updateEncounterMonsterVisibility(monsterId, visibility).fold(
                onSuccess = { refreshAll() },
                onFailure = { err -> _uiState.update { it.copy(errorMessage = err.message) } },
            )
        }
    }

    fun moveInitiativeEntry(index: Int, delta: Int) {
        val entries = _uiState.value.initiativeEntries
        val targetIndex = index + delta
        if (index !in entries.indices || targetIndex !in entries.indices) return
        val a = entries[index]
        val b = entries[targetIndex]
        val newOrderA = if (a.sortOrder == b.sortOrder) targetIndex else b.sortOrder
        val newOrderB = if (a.sortOrder == b.sortOrder) index else a.sortOrder
        viewModelScope.launch {
            dmRepository.swapInitiativeOrder(a.id, newOrderA, b.id, newOrderB).fold(
                onSuccess = { refreshAll() },
                onFailure = { err -> _uiState.update { it.copy(errorMessage = err.message) } },
            )
        }
    }

    fun updateInitiativeScore(entryId: Long, newScore: Int) {
        viewModelScope.launch {
            dmRepository.updateInitiativeScore(entryId, newScore).fold(
                onSuccess = { refreshAll() },
                onFailure = { err -> _uiState.update { it.copy(errorMessage = err.message) } },
            )
        }
    }

    fun removeInitiativeEntry(entryId: Long) {
        viewModelScope.launch {
            dmRepository.removeInitiativeEntry(entryId).fold(
                onSuccess = { refreshAll() },
                onFailure = { err -> _uiState.update { it.copy(errorMessage = err.message) } },
            )
        }
    }

    fun advanceTurn() {
        val encId = _uiState.value.activeEncounter?.id ?: return
        viewModelScope.launch {
            dmRepository.advanceEncounterTurn(encId).fold(
                onSuccess = { refreshAll() },
                onFailure = { err -> _uiState.update { it.copy(errorMessage = err.message) } },
            )
        }
    }

    fun loadMonsterCatalog(query: String) {
        val campaignId = _uiState.value.campaign.id
        _uiState.update { it.copy(monsterSearchQuery = query) }
        viewModelScope.launch {
            dmRepository.loadMonsterCatalog(campaignId, query).onSuccess { list ->
                _uiState.update { it.copy(monsterCatalog = list) }
            }
        }
    }

    fun createCustomMonster(name: String, cr: String, creatureType: String, ac: Int, maxHp: Int) {
        val campaignId = _uiState.value.campaign.id
        viewModelScope.launch {
            dmRepository.createCustomMonster(campaignId, name, cr, creatureType, ac, maxHp).fold(
                onSuccess = { loadMonsterCatalog(_uiState.value.monsterSearchQuery) },
                onFailure = { err -> _uiState.update { it.copy(errorMessage = err.message) } },
            )
        }
    }

    fun reactivateCampaign() {
        val state = _uiState.value
        if (!state.isArchived || state.isSubmitting) return
        _uiState.update { it.copy(isSubmitting = true, reactivationError = null) }
        viewModelScope.launch {
            dmRepository.reactivateCampaign(state.campaign.id).fold(
                onSuccess = {
                    _uiState.update { it.copy(isSubmitting = false) }
                    refreshAll()
                },
                onFailure = {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            reactivationError = "Could not reactivate this campaign. Check your connection and try again.",
                        )
                    }
                },
            )
        }
    }

    fun archiveCampaign(onArchived: () -> Unit) {
        val campaignId = _uiState.value.campaign.id
        viewModelScope.launch {
            dmRepository.archiveCampaign(campaignId).fold(
                onSuccess = { onArchived() },
                onFailure = { err -> _uiState.update { it.copy(errorMessage = err.message) } },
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
        private val dmRepository: DmCampaignRepository,
        private val srdCatalogLoader: SrdCatalogLoader,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return DmCampaignViewModel(campaign, dmRepository, srdCatalogLoader) as T
        }
    }
}
