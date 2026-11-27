package com.dndcompanion.feature.character

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.dndcompanion.core.data.preferences.ThemePreferencesDataStore
import com.dndcompanion.core.data.repository.CharacterRepository
import com.dndcompanion.core.data.rules.SrdBackground
import com.dndcompanion.core.data.rules.SrdCatalogLoader
import com.dndcompanion.core.data.rules.SrdClass
import com.dndcompanion.core.data.rules.SrdSpecies
import com.dndcompanion.core.model.CharacterProfile
import com.dndcompanion.core.model.EquipmentEntry
import com.dndcompanion.core.model.abilityModifier
import com.dndcompanion.core.model.calculateDnd2024MaxHp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

enum class WizardStep(val stepNumber: Int, val label: String) {
    IDENTITY(1, "Identity"),
    CLASS_LEVEL(2, "Class"),
    ABILITIES(3, "Abilities"),
    GEAR_BIO(4, "Gear & Bio"),
    REVIEW(5, "Review"),
}

data class CharacterWizardUiState(
    val editingId: Long = 0L,
    val step: WizardStep = WizardStep.IDENTITY,
    val name: String = "",
    val species: String = "",
    val background: String = "",
    val className: String = "",
    val baseLevel: Int = 1,
    val strength: Int = 15,
    val dexterity: Int = 14,
    val constitution: Int = 13,
    val intelligence: Int = 12,
    val wisdom: Int = 10,
    val charisma: Int = 8,
    val avatarPresetId: String = "species_human_card",
    val crestTrim: String = "brass",
    val equipment: List<EquipmentEntry> = listOf(
        EquipmentEntry(name = "Explorer's Pack", quantity = 1, category = "Gear"),
    ),
    val newItemName: String = "",
    val backstory: String = "",
    val srdSpecies: List<SrdSpecies> = emptyList(),
    val srdClasses: List<SrdClass> = emptyList(),
    val srdBackgrounds: List<SrdBackground> = emptyList(),
    val hasUnsavedChanges: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
) {
    val selectedClassHitDie: Int
        get() = srdClasses.firstOrNull { it.name.equals(className, ignoreCase = true) }?.hitDie ?: 8

    val selectedSpeciesSpeed: Int
        get() = srdSpecies.firstOrNull { it.name.equals(species, ignoreCase = true) }?.speed ?: 30

    val computedMaxHp: Int
        get() = calculateDnd2024MaxHp(
            hitDie = selectedClassHitDie,
            constitutionScore = constitution,
            level = baseLevel,
        )

    val computedAc: Int
        get() = 10 + abilityModifier(dexterity)

    val canComplete: Boolean
        get() = name.trim().isNotEmpty() && species.isNotBlank() && className.isNotBlank()
}

class CharacterWizardViewModel(
    private val characterRepository: CharacterRepository,
    private val srdCatalogLoader: SrdCatalogLoader,
    private val preferencesDataStore: ThemePreferencesDataStore,
    initialProfile: CharacterProfile? = null,
) : ViewModel() {

    private val json = Json { ignoreUnknownKeys = true }

    private val _uiState = MutableStateFlow(
        if (initialProfile != null) {
            CharacterWizardUiState(
                editingId = initialProfile.id,
                name = initialProfile.name,
                species = initialProfile.species,
                background = initialProfile.background,
                className = initialProfile.className,
                baseLevel = initialProfile.baseLevel,
                strength = initialProfile.strength,
                dexterity = initialProfile.dexterity,
                constitution = initialProfile.constitution,
                intelligence = initialProfile.intelligence,
                wisdom = initialProfile.wisdom,
                charisma = initialProfile.charisma,
                avatarPresetId = initialProfile.avatarPresetId.ifBlank { "species_human_card" },
                crestTrim = initialProfile.crestTrim.ifBlank { "brass" },
                equipment = initialProfile.equipment.ifEmpty {
                    listOf(EquipmentEntry(name = "Explorer's Pack", quantity = 1, category = "Gear"))
                },
                backstory = initialProfile.backstory,
            )
        } else {
            CharacterWizardUiState()
        },
    )
    val uiState: StateFlow<CharacterWizardUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val species = srdCatalogLoader.loadSpecies()
            val classes = srdCatalogLoader.loadClasses()
            val backgrounds = srdCatalogLoader.loadBackgrounds()
            _uiState.update { state ->
                state.copy(
                    srdSpecies = species,
                    srdClasses = classes,
                    srdBackgrounds = backgrounds,
                    species = state.species.ifBlank { species.firstOrNull()?.name.orEmpty() },
                    background = state.background.ifBlank { backgrounds.firstOrNull()?.name.orEmpty() },
                    className = state.className.ifBlank { classes.firstOrNull()?.name.orEmpty() },
                )
            }
        }
    }

    fun setStep(step: WizardStep) {
        _uiState.update { it.copy(step = step, errorMessage = null) }
    }

    fun nextStep() {
        val current = _uiState.value.step
        val next = WizardStep.entries.getOrNull(current.ordinal + 1) ?: return
        setStep(next)
    }

    fun previousStep() {
        val current = _uiState.value.step
        val prev = WizardStep.entries.getOrNull(current.ordinal - 1) ?: return
        setStep(prev)
    }

    fun onNameChanged(value: String) {
        _uiState.update { it.copy(name = value.take(100), hasUnsavedChanges = true, errorMessage = null) }
    }

    fun onSpeciesSelected(species: SrdSpecies) {
        _uiState.update {
            it.copy(
                species = species.name,
                avatarPresetId = "species_${species.index}_card",
                hasUnsavedChanges = true,
                errorMessage = null,
            )
        }
    }

    fun onBackgroundSelected(background: SrdBackground) {
        _uiState.update { it.copy(background = background.name, hasUnsavedChanges = true) }
    }

    fun onClassSelected(srdClass: SrdClass) {
        _uiState.update {
            it.copy(
                className = srdClass.name,
                avatarPresetId = "class_${srdClass.index}_card",
                hasUnsavedChanges = true,
                errorMessage = null,
            )
        }
    }

    fun onLevelChanged(delta: Int) {
        _uiState.update {
            it.copy(
                baseLevel = (it.baseLevel + delta).coerceIn(1, 20),
                hasUnsavedChanges = true,
            )
        }
    }

    fun onCrestTrimSelected(trim: String) {
        _uiState.update { it.copy(crestTrim = trim, hasUnsavedChanges = true) }
    }

    fun applyStandardArray() {
        _uiState.update {
            it.copy(
                strength = 15,
                dexterity = 14,
                constitution = 13,
                intelligence = 12,
                wisdom = 10,
                charisma = 8,
                hasUnsavedChanges = true,
            )
        }
    }

    fun adjustAbility(abilityKey: String, delta: Int) {
        _uiState.update { s ->
            when (abilityKey) {
                "STR" -> s.copy(strength = (s.strength + delta).coerceIn(3, 20), hasUnsavedChanges = true)
                "DEX" -> s.copy(dexterity = (s.dexterity + delta).coerceIn(3, 20), hasUnsavedChanges = true)
                "CON" -> s.copy(constitution = (s.constitution + delta).coerceIn(3, 20), hasUnsavedChanges = true)
                "INT" -> s.copy(intelligence = (s.intelligence + delta).coerceIn(3, 20), hasUnsavedChanges = true)
                "WIS" -> s.copy(wisdom = (s.wisdom + delta).coerceIn(3, 20), hasUnsavedChanges = true)
                "CHA" -> s.copy(charisma = (s.charisma + delta).coerceIn(3, 20), hasUnsavedChanges = true)
                else -> s
            }
        }
    }

    fun onNewItemNameChanged(value: String) {
        _uiState.update { it.copy(newItemName = value) }
    }

    fun addEquipmentItem() {
        val trimmed = _uiState.value.newItemName.trim()
        if (trimmed.isEmpty()) return
        _uiState.update { state ->
            state.copy(
                equipment = state.equipment + EquipmentEntry(name = trimmed, quantity = 1, category = "Gear"),
                newItemName = "",
                hasUnsavedChanges = true,
            )
        }
    }

    fun removeEquipmentItem(index: Int) {
        _uiState.update { state ->
            if (index !in state.equipment.indices) return@update state
            state.copy(
                equipment = state.equipment.filterIndexed { i, _ -> i != index },
                hasUnsavedChanges = true,
            )
        }
    }

    fun onBackstoryChanged(value: String) {
        _uiState.update { it.copy(backstory = value, hasUnsavedChanges = true) }
    }

    fun saveCharacter(
        asDraft: Boolean,
        onSaved: (CharacterProfile) -> Unit,
    ) {
        val current = _uiState.value
        if (!asDraft && !current.canComplete) {
            _uiState.update {
                it.copy(
                    errorMessage = "Character Name, Species, and Class are required to complete a hero.",
                )
            }
            return
        }

        val profile = CharacterProfile(
            id = current.editingId,
            ownerUserId = "",
            name = current.name.trim().ifEmpty { "Unnamed Hero Draft" },
            species = current.species,
            background = current.background,
            className = current.className,
            baseLevel = current.baseLevel,
            strength = current.strength,
            dexterity = current.dexterity,
            constitution = current.constitution,
            intelligence = current.intelligence,
            wisdom = current.wisdom,
            charisma = current.charisma,
            baseMaxHp = current.computedMaxHp,
            baseAc = current.computedAc,
            speedFt = current.selectedSpeciesSpeed,
            hitDice = "${current.baseLevel}d${current.selectedClassHitDie}",
            equipment = current.equipment,
            backstory = current.backstory,
            avatarPresetId = current.avatarPresetId,
            crestTrim = current.crestTrim,
            isDraft = asDraft,
            isArchived = false,
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            // Keep resilient local draft backup before network write
            runCatching { preferencesDataStore.saveWizardDraft(json.encodeToString(profile)) }

            characterRepository.saveCharacter(profile).fold(
                onSuccess = { saved ->
                    runCatching { preferencesDataStore.clearWizardDraft() }
                    _uiState.update { it.copy(isSaving = false, hasUnsavedChanges = false) }
                    onSaved(saved)
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            errorMessage = err.message ?: "Failed to save character. Local draft preserved — tap Retry.",
                        )
                    }
                },
            )
        }
    }

    class Factory(
        private val characterRepository: CharacterRepository,
        private val srdCatalogLoader: SrdCatalogLoader,
        private val preferencesDataStore: ThemePreferencesDataStore,
        private val initialProfile: CharacterProfile?,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CharacterWizardViewModel(
                characterRepository = characterRepository,
                srdCatalogLoader = srdCatalogLoader,
                preferencesDataStore = preferencesDataStore,
                initialProfile = initialProfile,
            ) as T
        }
    }
}
