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
import com.dndcompanion.core.data.rules.Dnd2024KitCatalog
import com.dndcompanion.core.data.rules.Dnd2024RulesEngine
import com.dndcompanion.core.data.rules.Dnd2024SpellCatalog
import com.dndcompanion.core.data.rules.KitCodexEntry
import com.dndcompanion.core.data.rules.SrdBackground
import com.dndcompanion.core.data.rules.SrdCatalogLoader
import com.dndcompanion.core.data.rules.SrdClass
import com.dndcompanion.core.data.rules.SrdEquipmentItem
import com.dndcompanion.core.data.rules.SrdFeat
import com.dndcompanion.core.data.rules.SrdFeature
import com.dndcompanion.core.data.rules.SrdLevelEntry
import com.dndcompanion.core.data.rules.SrdSkill
import com.dndcompanion.core.data.rules.SrdSpecies
import com.dndcompanion.core.data.rules.SrdSpell
import com.dndcompanion.core.data.rules.SrdTrait
import com.dndcompanion.core.model.ActiveMerchantShopState
import com.dndcompanion.core.model.CampaignCharacterState
import com.dndcompanion.core.model.CampaignMerchantCatalog
import com.dndcompanion.core.model.CampaignSceneBannerCache
import com.dndcompanion.core.model.CampaignSceneBannerCatalog
import com.dndcompanion.core.model.CampaignStatus
import com.dndcompanion.core.model.CampaignSummary
import com.dndcompanion.core.model.CharacterProfile
import com.dndcompanion.core.model.CoinPouch
import com.dndcompanion.core.model.CoinPouchCodec
import com.dndcompanion.core.model.CoinRequest
import com.dndcompanion.core.model.CoinType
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
    val srdSpells: List<SrdSpell> = emptyList(),
    val srdEquipment: List<SrdEquipmentItem> = emptyList(),
    val srdSkills: List<SrdSkill> = emptyList(),
    val srdTraits: List<SrdTrait> = emptyList(),
    val srdFeats: List<SrdFeat> = emptyList(),
    val srdFeatures: List<SrdFeature> = emptyList(),
    val srdLevels: List<SrdLevelEntry> = emptyList(),
    val srdSpecies: List<SrdSpecies> = emptyList(),
    val srdClasses: List<SrdClass> = emptyList(),
    val srdBackgrounds: List<SrdBackground> = emptyList(),
    val privateNoteDraft: String = "",
    val noteSaveStatus: NoteSaveStatus = NoteSaveStatus.SAVED,
    val noteError: String? = null,
    val isSubmittingAction: Boolean = false,
    val consumableFxEvent: Pair<String, Int>? = null,
    val merchantShopFeedback: String? = null,
) {
    val isArchived: Boolean
        get() = campaign.campaignStatus == CampaignStatus.ARCHIVED

    val needsCharacterAssignment: Boolean
        get() = !isLoading && activeState == null

    val activeMerchantShop: ActiveMerchantShopState?
        get() = activeSession?.let { CampaignMerchantCatalog.extractShopState(it.title) }
}

class PlayerCampaignViewModel(
    campaign: CampaignSummary,
    private val playerRepository: PlayerCampaignRepository,
    private val characterRepository: CharacterRepository,
    private val srdCatalogLoader: SrdCatalogLoader? = null,
) : ViewModel() {

    private val _uiState = MutableStateFlow(PlayerCampaignUiState(campaign = campaign))
    val uiState: StateFlow<PlayerCampaignUiState> = _uiState.asStateFlow()

    private var realtimeChannel: RealtimeChannel? = null
    private var realtimeJob: Job? = null
    private var refreshJob: Job? = null

    init {
        loadSrdReferenceCatalog()
        refreshAll()
        startRealtimeSubscription(campaign.id)
    }

    private fun loadSrdReferenceCatalog() {
        val loader = srdCatalogLoader ?: return
        viewModelScope.launch {
            val spells = loader.loadSpells()
            val equipment = loader.loadEquipment()
            val skills = loader.loadSkills()
            val traits = loader.loadTraits()
            val feats = loader.loadFeats()
            val features = loader.loadFeatures()
            val levels = loader.loadLevels()
            val species = loader.loadSpecies()
            val classes = loader.loadClasses()
            val backgrounds = loader.loadBackgrounds()
            _uiState.update {
                it.copy(
                    srdSpells = spells,
                    srdEquipment = equipment,
                    srdSkills = skills,
                    srdTraits = traits,
                    srdFeats = feats,
                    srdFeatures = features,
                    srdLevels = levels,
                    srdSpecies = species,
                    srdClasses = classes,
                    srdBackgrounds = backgrounds,
                )
            }
        }
    }

    fun refreshAll() {
        val campaignId = _uiState.value.campaign.id
        refreshJob?.cancel()
        refreshJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = it.activeState == null && it.availableCharacters.isEmpty()) }
            val chars = characterRepository.fetchMyCharacters(includeArchived = false).getOrDefault(emptyList())
            val snapshot = playerRepository.loadPlayerSnapshot(campaignId)
            ensureActive()
            snapshot.fold(
                onSuccess = { snap ->
                    _uiState.update { current ->
                        val shouldKeepLocalDraft = current.noteSaveStatus == NoteSaveStatus.UNSAVED ||
                            current.noteSaveStatus == NoteSaveStatus.FAILED
                        val syncedSceneKey = CampaignSceneBannerCatalog.extractSceneKey(snap.activeSession?.title)
                            ?: current.campaign.sceneBannerKey
                            ?: CampaignSceneBannerCache.get(campaignId)
                        if (syncedSceneKey != null) {
                            CampaignSceneBannerCache.set(campaignId, syncedSceneKey)
                        }
                        current.copy(
                            campaign = current.campaign.copy(status = snap.campaignStatus, sceneBannerKey = syncedSceneKey),
                            isLoading = false,
                            errorMessage = null,
                            activeState = snap.activeState,
                            linkedProfile = snap.linkedProfile,
                            statusEffects = snap.statusEffects,
                            activeSession = snap.activeSession.takeUnless { snap.campaignStatus == "archived" },
                            members = snap.members,
                            activeEncounter = snap.activeEncounter.takeUnless { snap.campaignStatus == "archived" },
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

    fun toggleEquipItem(item: EquipmentEntry) {
        val current = _uiState.value
        val profile = current.linkedProfile ?: return
        if (current.isArchived) return
        // Kits, Tool Sets, and Adventuring Packs are field utilities — never equip them into Weapon/Sub-Weapon/Armor/Accessory slots.
        if (Dnd2024KitCatalog.isNonEquippableKitOrPack(item.name, item.category)) return

        val app = profile.resolvedAvatarAppearance()
        val slotKey = classifyEquipmentSlot(item, app)
        val updatedApp = when (slotKey) {
            "mainHand" -> {
                if (app.equippedWeaponName.equals(item.name, ignoreCase = true)) {
                    app.copy(equippedWeaponName = "", weaponId = "none")
                } else {
                    val clearsOffHand = Dnd2024RulesEngine.isTwoHandedWeapon(item.name)
                    app.copy(
                        equippedWeaponName = item.name,
                        weaponId = com.dndcompanion.core.model.AvatarAppearance.weaponIdFromItemName(item.name),
                        equippedUtilityName = if (clearsOffHand) "" else app.equippedUtilityName,
                    )
                }
            }
            "offHand" -> {
                if (app.equippedUtilityName.equals(item.name, ignoreCase = true)) {
                    app.copy(equippedUtilityName = "")
                } else {
                    val mainIsTwoHanded = Dnd2024RulesEngine.isTwoHandedWeapon(app.equippedWeaponName)
                    app.copy(
                        equippedUtilityName = item.name,
                        equippedWeaponName = if (mainIsTwoHanded) "" else app.equippedWeaponName,
                        weaponId = if (mainIsTwoHanded) "none" else app.weaponId,
                    )
                }
            }
            "armor" -> {
                if (app.equippedArmorName.equals(item.name, ignoreCase = true)) {
                    app.copy(equippedArmorName = "")
                } else {
                    app.copy(equippedArmorName = item.name)
                }
            }
            else -> {
                if (app.equippedAccessoryName.equals(item.name, ignoreCase = true)) {
                    app.copy(equippedAccessoryName = "")
                } else {
                    app.copy(equippedAccessoryName = item.name)
                }
            }
        }

        val allOwned = profile.visibleEquipment + current.activeState?.visibleInventory.orEmpty()
        val equippedForAc = buildList {
            if (updatedApp.equippedArmorName.isNotBlank()) {
                allOwned.firstOrNull { it.name.equals(updatedApp.equippedArmorName, ignoreCase = true) }?.let(::add)
            }
            if (updatedApp.equippedUtilityName.contains("shield", ignoreCase = true)) {
                allOwned.firstOrNull { it.name.equals(updatedApp.equippedUtilityName, ignoreCase = true) }?.let(::add)
            }
        }
        val nextAc = Dnd2024RulesEngine.calculateArmorClass(
            className = profile.className,
            dexterity = profile.dexterity,
            constitution = profile.constitution,
            wisdom = profile.wisdom,
            equipment = equippedForAc,
            srdEquipment = current.srdEquipment,
        ).totalAc

        persistUpdatedHeroProfile(profile.copy(avatarAppearance = updatedApp, baseAc = nextAc))
    }

    fun unequipSlot(slotKey: String) {
        val current = _uiState.value
        val profile = current.linkedProfile ?: return
        if (current.isArchived) return

        val app = profile.resolvedAvatarAppearance()
        val updatedApp = when (slotKey) {
            "mainHand" -> app.copy(equippedWeaponName = "", weaponId = "none")
            "offHand", "utility" -> app.copy(equippedUtilityName = "")
            "armor" -> app.copy(equippedArmorName = "")
            "accessory" -> app.copy(equippedAccessoryName = "")
            else -> app
        }
        val allOwned = profile.visibleEquipment + current.activeState?.visibleInventory.orEmpty()
        val equippedForAc = buildList {
            if (updatedApp.equippedArmorName.isNotBlank()) {
                allOwned.firstOrNull { it.name.equals(updatedApp.equippedArmorName, ignoreCase = true) }?.let(::add)
            }
            if (updatedApp.equippedUtilityName.contains("shield", ignoreCase = true)) {
                allOwned.firstOrNull { it.name.equals(updatedApp.equippedUtilityName, ignoreCase = true) }?.let(::add)
            }
        }
        val nextAc = Dnd2024RulesEngine.calculateArmorClass(
            className = profile.className,
            dexterity = profile.dexterity,
            constitution = profile.constitution,
            wisdom = profile.wisdom,
            equipment = equippedForAc,
            srdEquipment = current.srdEquipment,
        ).totalAc
        persistUpdatedHeroProfile(profile.copy(avatarAppearance = updatedApp, baseAc = nextAc))
    }

    private fun classifyEquipmentSlot(item: EquipmentEntry, app: com.dndcompanion.core.model.AvatarAppearance): String {
        val cat = item.category.lowercase()
        val name = item.name.lowercase()
        if (app.equippedWeaponName.equals(item.name, ignoreCase = true)) return "mainHand"
        if (app.equippedUtilityName.equals(item.name, ignoreCase = true)) return "offHand"
        if (app.equippedArmorName.equals(item.name, ignoreCase = true)) return "armor"
        if (app.equippedAccessoryName.equals(item.name, ignoreCase = true)) return "accessory"

        return when {
            "shield" in name || "shield" in cat || "buckler" in name ||
                "spellbook" in name || "grimoire" in name || "holy symbol" in name ||
                "arcane focus" in name || "orb" in name || "lantern" in name || "torch" in name -> "offHand"
            "armor" in cat || "mail" in name || "armor" in name || "leather" in name || "breastplate" in name || "plate" in name -> "armor"
            "weapon" in cat || "focus" in cat || "sword" in name || "dagger" in name || "bow" in name || "axe" in name || "mace" in name || "staff" in name || "spear" in name || "wand" in name -> {
                val isLightSub = "dagger" in name || "shortsword" in name || "scimitar" in name || "handaxe" in name || "focus" in name || "wand" in name
                if (app.equippedWeaponName.isNotBlank() && isLightSub) {
                    "offHand"
                } else {
                    "mainHand"
                }
            }
            else -> "accessory"
        }
    }

    fun useConsumableItem(item: EquipmentEntry) {
        val current = _uiState.value
        val profile = current.linkedProfile ?: return
        if (current.isArchived) return

        val nextSeq = (current.consumableFxEvent?.second ?: 0) + 1
        val fxType = if (item.name.contains("healing", ignoreCase = true) ||
            item.name.contains("potion", ignoreCase = true) ||
            item.name.contains("antitoxin", ignoreCase = true) ||
            item.name.contains("healer", ignoreCase = true)
        ) {
            "heal"
        } else {
            "equip"
        }

        val updatedEquipment = profile.equipment.mapNotNull { entry ->
            if (entry.name.equals(item.name, ignoreCase = true)) {
                if (entry.quantity > 1) entry.copy(quantity = entry.quantity - 1) else null
            } else {
                entry
            }
        }
        val stillHasItem = updatedEquipment.any { it.name.equals(item.name, ignoreCase = true) }
        val app = profile.resolvedAvatarAppearance()
        val nextApp = if (!stillHasItem) {
            app.copy(
                equippedAccessoryName = if (app.equippedAccessoryName.equals(item.name, ignoreCase = true)) "" else app.equippedAccessoryName,
                equippedUtilityName = if (app.equippedUtilityName.equals(item.name, ignoreCase = true)) "" else app.equippedUtilityName,
            )
        } else {
            app
        }

        _uiState.update { it.copy(consumableFxEvent = fxType to nextSeq) }
        persistUpdatedHeroProfile(profile.copy(equipment = updatedEquipment, avatarAppearance = nextApp))
    }

    private fun persistUpdatedHeroProfile(updatedProfile: CharacterProfile) {
        _uiState.update { it.copy(linkedProfile = updatedProfile, errorMessage = null) }
        viewModelScope.launch {
            characterRepository.saveCharacter(updatedProfile).fold(
                onSuccess = { saved ->
                    _uiState.update { it.copy(linkedProfile = saved) }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(errorMessage = err.message ?: "Gagal menyimpan perubahan gear.") }
                },
            )
        }
    }

    fun updateCampaignCoinPouch(newPouch: CoinPouch) {
        val current = _uiState.value
        val activeState = current.activeState ?: return
        if (current.isArchived) return
        // Security guard: Players may spend or consolidate existing wealth, but increasing total wealth requires DM approval.
        if (newPouch.totalCp > activeState.coinPouch.totalCp) {
            _uiState.update {
                it.copy(errorMessage = "Adding coins requires DM confirmation. Submit a coin request instead.")
            }
            return
        }

        val updatedInventory = CoinPouchCodec.embed(activeState.basicInventory, newPouch)
        val optimisticState = activeState.copy(basicInventory = updatedInventory)
        _uiState.update {
            it.copy(
                activeState = optimisticState,
                isSubmittingAction = true,
                errorMessage = null,
            )
        }
        viewModelScope.launch {
            playerRepository.updateBasicInventory(activeState.id, updatedInventory).fold(
                onSuccess = {
                    _uiState.update { it.copy(isSubmittingAction = false) }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            activeState = activeState,
                            isSubmittingAction = false,
                            errorMessage = err.message ?: "Failed to sync coin pouch update.",
                        )
                    }
                },
            )
        }
    }

    fun submitCoinRequest(coinType: CoinType, amount: Int, note: String) {
        val current = _uiState.value
        val activeState = current.activeState ?: return
        if (current.isArchived || amount <= 0) return

        val request = CoinRequest(
            id = "req_${System.currentTimeMillis()}_${(1000..9999).random()}",
            coinType = coinType,
            amount = amount,
            note = note.trim().take(80),
            createdAtMs = System.currentTimeMillis(),
        )
        val updatedInventory = CoinPouchCodec.appendRequest(activeState.basicInventory, request)
        val optimisticState = activeState.copy(basicInventory = updatedInventory)
        _uiState.update {
            it.copy(
                activeState = optimisticState,
                isSubmittingAction = true,
                errorMessage = null,
            )
        }
        viewModelScope.launch {
            playerRepository.updateBasicInventory(activeState.id, updatedInventory).fold(
                onSuccess = {
                    _uiState.update { it.copy(isSubmittingAction = false) }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            activeState = activeState,
                            isSubmittingAction = false,
                            errorMessage = err.message ?: "Failed to submit coin request to DM.",
                        )
                    }
                },
            )
        }
    }

    fun cancelCoinRequest(requestId: String) {
        val current = _uiState.value
        val activeState = current.activeState ?: return
        if (current.isArchived) return

        val updatedInventory = CoinPouchCodec.rejectRequest(activeState.basicInventory, requestId)
        val optimisticState = activeState.copy(basicInventory = updatedInventory)
        _uiState.update {
            it.copy(
                activeState = optimisticState,
                isSubmittingAction = true,
                errorMessage = null,
            )
        }
        viewModelScope.launch {
            playerRepository.updateBasicInventory(activeState.id, updatedInventory).fold(
                onSuccess = {
                    _uiState.update { it.copy(isSubmittingAction = false) }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            activeState = activeState,
                            isSubmittingAction = false,
                            errorMessage = err.message ?: "Failed to cancel coin request.",
                        )
                    }
                },
            )
        }
    }

    fun unpackAdventuringPack(packItem: EquipmentEntry, kit: KitCodexEntry) {
        val current = _uiState.value
        val activeState = current.activeState ?: return
        if (current.isArchived) return

        val unpacked = Dnd2024KitCatalog.toUnpackedEquipment(kit)
        val mergedVisible = activeState.visibleInventory.toMutableList()
        unpacked.forEach { addEntry ->
            val existingIdx = mergedVisible.indexOfFirst { it.name.equals(addEntry.name, ignoreCase = true) }
            if (existingIdx >= 0) {
                val cur = mergedVisible[existingIdx]
                mergedVisible[existingIdx] = cur.copy(quantity = cur.quantity + addEntry.quantity)
            } else {
                mergedVisible.add(addEntry)
            }
        }
        // Preserve CoinPouch and any pending CoinRequests inside basic_inventory
        val withPouch = CoinPouchCodec.embed(mergedVisible, activeState.coinPouch)
        val finalInventory = CoinPouchCodec.embedRequests(withPouch, activeState.pendingCoinRequests)
        val optimisticState = activeState.copy(basicInventory = finalInventory)

        _uiState.update {
            it.copy(
                activeState = optimisticState,
                isSubmittingAction = true,
                errorMessage = null,
            )
        }
        viewModelScope.launch {
            playerRepository.updateBasicInventory(activeState.id, finalInventory).fold(
                onSuccess = {
                    _uiState.update { it.copy(isSubmittingAction = false) }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            activeState = activeState,
                            isSubmittingAction = false,
                            errorMessage = err.message ?: "Failed to unpack ${packItem.name}.",
                        )
                    }
                },
            )
        }
    }

    fun buyFromMerchantShop(item: SrdEquipmentItem, adjustedCostCp: Long) {
        val current = _uiState.value
        val activeState = current.activeState ?: return
        if (current.isArchived) return

        val nextPouch = activeState.coinPouch.spendSmart(costCp = adjustedCostCp.toInt())
        if (nextPouch == null) {
            _uiState.update {
                it.copy(merchantShopFeedback = "Not enough coin for ${item.name}. Available: ${activeState.coinPouch.formattedTotalGp()}.")
            }
            return
        }

        val cat = item.equipmentCategories.firstOrNull()?.name ?: "Gear"
        val note = buildList {
            item.armorClass?.let { ac -> add(if (ac.dexBonus) "AC ${ac.base} + DEX" else "AC ${ac.base}") }
            item.damage?.let { d -> add("${d.damageDice} ${d.damageType.name}") }
            add("Bought from Merchant")
        }.joinToString(" · ")

        val updatedVisible = activeState.visibleInventory.toMutableList()
        val existingIdx = updatedVisible.indexOfFirst { it.name.equals(item.name, ignoreCase = true) }
        if (existingIdx >= 0) {
            val cur = updatedVisible[existingIdx]
            updatedVisible[existingIdx] = cur.copy(quantity = cur.quantity + 1)
        } else {
            updatedVisible.add(EquipmentEntry(name = item.name, quantity = 1, category = cat, notes = note))
        }
        val withPouch = CoinPouchCodec.embed(updatedVisible, nextPouch)
        val finalInventory = CoinPouchCodec.embedRequests(withPouch, activeState.pendingCoinRequests)
        val optimisticState = activeState.copy(basicInventory = finalInventory)
        val costLabel = CoinPouch(cp = adjustedCostCp.toInt()).consolidate(convertToPlatinum = false).formattedTotalGp()

        _uiState.update {
            it.copy(
                activeState = optimisticState,
                isSubmittingAction = true,
                merchantShopFeedback = "Purchased ${item.name} (-$costLabel)!",
            )
        }
        viewModelScope.launch {
            playerRepository.updateBasicInventory(activeState.id, finalInventory).fold(
                onSuccess = {
                    _uiState.update { it.copy(isSubmittingAction = false) }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            activeState = activeState,
                            isSubmittingAction = false,
                            merchantShopFeedback = err.message ?: "Purchase failed to sync.",
                        )
                    }
                },
            )
        }
    }

    fun sellToMerchantShop(entry: EquipmentEntry, sellCp: Long, shopName: String) {
        val current = _uiState.value
        val activeState = current.activeState ?: return
        if (current.isArchived) return

        val updatedVisible = activeState.visibleInventory.toMutableList()
        val idx = updatedVisible.indexOfFirst { it.name.equals(entry.name, ignoreCase = true) }
        if (idx < 0) return
        val cur = updatedVisible[idx]
        if (cur.quantity > 1) {
            updatedVisible[idx] = cur.copy(quantity = cur.quantity - 1)
        } else {
            updatedVisible.removeAt(idx)
        }

        // Convert sell payout to clean denomination and submit DM Coin Approval request
        val (reqType, reqAmount) = when {
            sellCp >= 100L && sellCp % 100L == 0L -> CoinType.GP to (sellCp / 100L).toInt()
            sellCp >= 10L && sellCp % 10L == 0L -> CoinType.SP to (sellCp / 10L).toInt()
            else -> CoinType.CP to sellCp.toInt().coerceAtLeast(1)
        }
        val request = CoinRequest(
            id = "sell_${System.currentTimeMillis()}_${(1000..9999).random()}",
            coinType = reqType,
            amount = reqAmount,
            note = "Sold ${entry.name} at $shopName (50%)",
            createdAtMs = System.currentTimeMillis(),
        )
        val withPouch = CoinPouchCodec.embed(updatedVisible, activeState.coinPouch)
        val finalInventory = CoinPouchCodec.embedRequests(withPouch, activeState.pendingCoinRequests + request)
        val optimisticState = activeState.copy(basicInventory = finalInventory)

        _uiState.update {
            it.copy(
                activeState = optimisticState,
                isSubmittingAction = true,
                merchantShopFeedback = "Sold ${entry.name}! Payout (+$reqAmount ${reqType.code}) sent to DM for approval.",
            )
        }
        viewModelScope.launch {
            playerRepository.updateBasicInventory(activeState.id, finalInventory).fold(
                onSuccess = {
                    _uiState.update { it.copy(isSubmittingAction = false) }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            activeState = activeState,
                            isSubmittingAction = false,
                            merchantShopFeedback = err.message ?: "Failed to sell item.",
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
        private val srdCatalogLoader: SrdCatalogLoader? = null,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PlayerCampaignViewModel(
                campaign = campaign,
                playerRepository = playerRepository,
                characterRepository = characterRepository,
                srdCatalogLoader = srdCatalogLoader,
            ) as T
        }
    }
}
