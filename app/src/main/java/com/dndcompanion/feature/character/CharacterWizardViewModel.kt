package com.dndcompanion.feature.character

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.dndcompanion.core.data.preferences.ThemePreferencesDataStore
import com.dndcompanion.core.data.repository.CharacterRepository
import com.dndcompanion.core.data.rules.AcCalculationResult
import com.dndcompanion.core.data.rules.Dnd2024BackgroundCatalog
import com.dndcompanion.core.data.rules.Dnd2024RulesEngine
import com.dndcompanion.core.data.rules.Dnd2024SpellCatalog
import com.dndcompanion.core.data.rules.SrdBackground
import com.dndcompanion.core.data.rules.SrdCatalogLoader
import com.dndcompanion.core.data.rules.SrdClass
import com.dndcompanion.core.data.rules.SrdEquipmentItem
import com.dndcompanion.core.data.rules.SrdFeat
import com.dndcompanion.core.data.rules.SrdRefItem
import com.dndcompanion.core.data.rules.SrdSkill
import com.dndcompanion.core.data.rules.SrdSpecies
import com.dndcompanion.core.data.rules.SrdSpell
import com.dndcompanion.core.data.rules.SrdSubspecies
import com.dndcompanion.core.data.rules.SrdTrait
import com.dndcompanion.core.model.AvatarAppearance
import com.dndcompanion.core.model.CharacterProfile
import com.dndcompanion.core.model.CoinPouch
import com.dndcompanion.core.model.CoinPouchCodec
import com.dndcompanion.core.model.EquipmentEntry
import com.dndcompanion.core.model.calculateDnd2024InitiativeBonus
import com.dndcompanion.core.model.calculateDnd2024MaxHp
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

enum class WizardStep(val stepNumber: Int, val label: String) {
    IDENTITY(1, "Origin & Species"),
    CLASS_LEVEL(2, "Class & Skills"),
    ABILITIES(3, "Abilities"),
    GEAR_BIO(4, "Gear & Bio"),
    REVIEW(5, "Review"),
}

data class CharacterWizardUiState(
    val editingId: Long = 0L,
    val step: WizardStep = WizardStep.IDENTITY,
    val name: String = "",
    val species: String = "",
    val subspecies: String = "",
    val background: String = "",
    val alignment: String = "Neutral Good",
    val className: String = "",
    val baseLevel: Int = 1,
    val strength: Int = 15,
    val dexterity: Int = 14,
    val constitution: Int = 13,
    val intelligence: Int = 12,
    val wisdom: Int = 10,
    val charisma: Int = 8,
    val originPlusTwoAbility: String = "",
    val originPlusOneAbility: String = "",
    val selectedClassSkills: List<String> = emptyList(),
    val avatarPresetId: String = "species_human_card",
    val crestTrim: String = "brass",
    val appearance: AvatarAppearance = AvatarAppearance(
        gender = "male",
        hairStyle = "spiky",
        hairColor = "#3B2820",
        outfitStyle = "fighter",
        weaponId = "longsword",
    ),
    val zoomMode: String = "full",
    val userCustomizedHair: Boolean = false,
    val userCustomizedOutfit: Boolean = false,
    val userCustomizedWeapon: Boolean = false,
    val equipment: List<EquipmentEntry> = emptyList(),
    val usePureGoldPackage: Boolean = false,
    val coinPouch: CoinPouch = CoinPouch.fromGold(8),
    val sandboxFreeGear: Boolean = false,
    val purchasedItemRefundsCp: Map<String, List<Long>> = emptyMap(),
    val shopNotice: String? = null,
    val userModifiedCoins: Boolean = false,
    val userModifiedGear: Boolean = false,
    val newItemName: String = "",
    val equipmentSearch: String = "",
    val backstory: String = "",
    val srdSpecies: List<SrdSpecies> = emptyList(),
    val srdSubspecies: List<SrdSubspecies> = emptyList(),
    val srdTraits: List<SrdTrait> = emptyList(),
    val srdClasses: List<SrdClass> = emptyList(),
    val srdBackgrounds: List<SrdBackground> = emptyList(),
    val srdFeats: List<SrdFeat> = emptyList(),
    val srdSkills: List<SrdSkill> = emptyList(),
    val srdEquipment: List<SrdEquipmentItem> = emptyList(),
    val srdSpells: List<SrdSpell> = emptyList(),
    val selectedStartingSpells: List<String> = emptyList(),
    val srdAlignments: List<SrdRefItem> = emptyList(),
    val hasUnsavedChanges: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
) {
    val selectedSpeciesObj: SrdSpecies?
        get() = srdSpecies.firstOrNull { it.name.equals(species, ignoreCase = true) }

    val availableSubspecies: List<SrdSubspecies>
        get() {
            val sp = selectedSpeciesObj ?: return emptyList()
            return srdSubspecies.filter { it.species.index == sp.index }
        }

    val selectedSpeciesTraitDetails: List<SrdTrait>
        get() {
            val sp = selectedSpeciesObj ?: return emptyList()
            val traitIdx = sp.traits.map { it.index }.toSet()
            return srdTraits.filter { it.index in traitIdx }
        }

    val selectedBackgroundObj: SrdBackground?
        get() = srdBackgrounds.firstOrNull { it.name.equals(background, ignoreCase = true) }

    val selectedOriginFeatName: String
        get() {
            val feat = selectedBackgroundObj?.feat ?: return ""
            return if (!feat.note.isNullOrBlank()) "${feat.name} (${feat.note})" else feat.name
        }

    val selectedOriginFeatObj: SrdFeat?
        get() {
            val idx = selectedBackgroundObj?.feat?.index ?: return null
            return srdFeats.firstOrNull { it.index == idx }
        }

    val backgroundSkills: List<String>
        get() = selectedBackgroundObj?.let(Dnd2024RulesEngine::backgroundSkillProficiencies).orEmpty()

    val backgroundTools: List<String>
        get() = selectedBackgroundObj?.let(Dnd2024RulesEngine::backgroundToolProficiencies).orEmpty()

    val backgroundEligibleAbilities: List<String>
        get() = selectedBackgroundObj?.abilityScores?.map { it.name.uppercase() }.orEmpty()

    val selectedClassObj: SrdClass?
        get() = srdClasses.firstOrNull { it.name.equals(className, ignoreCase = true) }

    val classSavingThrows: List<String>
        get() = selectedClassObj?.savingThrows?.map { it.name.uppercase() }.orEmpty()

    val classSkillChoiceCountAndPool: Pair<Int, List<String>>
        get() = selectedClassObj?.let(Dnd2024RulesEngine::classSkillOptions) ?: (0 to emptyList())

    val allSkillProficiencies: List<String>
        get() = (backgroundSkills + selectedClassSkills).distinct()

    val selectedClassHitDie: Int
        get() = selectedClassObj?.hitDie ?: 8

    val selectedSpeciesSpeed: Int
        get() = Dnd2024RulesEngine.effectiveSpeedFt(
            speciesName = species,
            subspeciesName = subspecies,
            baseSpeciesSpeed = selectedSpeciesObj?.speed ?: 30,
        )

    fun originBonusFor(abbr: String): Int = when {
        originPlusTwoAbility.equals(abbr, ignoreCase = true) -> 2
        originPlusOneAbility.equals(abbr, ignoreCase = true) -> 1
        else -> 0
    }

    fun baseScoreFor(abbr: String): Int = when (abbr.uppercase()) {
        "STR" -> strength
        "DEX" -> dexterity
        "CON" -> constitution
        "INT" -> intelligence
        "WIS" -> wisdom
        "CHA" -> charisma
        else -> 10
    }

    fun finalScoreFor(abbr: String): Int = (baseScoreFor(abbr) + originBonusFor(abbr)).coerceIn(3, 20)

    val finalStrength: Int get() = finalScoreFor("STR")
    val finalDexterity: Int get() = finalScoreFor("DEX")
    val finalConstitution: Int get() = finalScoreFor("CON")
    val finalIntelligence: Int get() = finalScoreFor("INT")
    val finalWisdom: Int get() = finalScoreFor("WIS")
    val finalCharisma: Int get() = finalScoreFor("CHA")

    val computedMaxHp: Int
        get() = calculateDnd2024MaxHp(
            hitDie = selectedClassHitDie,
            constitutionScore = finalConstitution,
            level = baseLevel,
            hasDwarvenToughness = Dnd2024RulesEngine.hasDwarvenToughness(species),
            hasToughFeat = selectedOriginFeatName.contains("Tough", ignoreCase = true),
        )

    val computedAcResult: AcCalculationResult
        get() = Dnd2024RulesEngine.calculateArmorClass(
            className = className,
            dexterity = finalDexterity,
            constitution = finalConstitution,
            wisdom = finalWisdom,
            equipment = equipment,
            srdEquipment = srdEquipment,
        )

    val computedAc: Int
        get() = computedAcResult.totalAc

    val computedInitiative: Int
        get() = calculateDnd2024InitiativeBonus(
            dexterityScore = finalDexterity,
            level = baseLevel,
            originFeat = selectedBackgroundObj?.feat?.name.orEmpty(),
        )

    val spellcastingAbility: String
        get() = selectedClassObj?.spellcasting?.spellcastingAbility?.name?.uppercase()
            ?: Dnd2024RulesEngine.spellcastingAbilityForClass(className)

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
                subspecies = initialProfile.subspecies,
                background = initialProfile.background,
                alignment = initialProfile.alignment.ifBlank { "Neutral Good" },
                className = initialProfile.className,
                baseLevel = initialProfile.baseLevel,
                strength = initialProfile.strength,
                dexterity = initialProfile.dexterity,
                constitution = initialProfile.constitution,
                intelligence = initialProfile.intelligence,
                wisdom = initialProfile.wisdom,
                charisma = initialProfile.charisma,
                selectedClassSkills = initialProfile.skillProficiencies,
                avatarPresetId = initialProfile.avatarPresetId.ifBlank { "species_human_card" },
                crestTrim = initialProfile.crestTrim.ifBlank { "brass" },
                appearance = initialProfile.resolvedAvatarAppearance(),
                userCustomizedOutfit = initialProfile.avatarAppearance?.outfitStyle?.isNotBlank() == true,
                userCustomizedWeapon = initialProfile.avatarAppearance?.weaponId?.isNotBlank() == true,
                equipment = initialProfile.visibleEquipment,
                coinPouch = initialProfile.coinPouch,
                userModifiedCoins = !initialProfile.coinPouch.isEmpty,
                selectedStartingSpells = initialProfile.preparedSpells,
                userModifiedGear = initialProfile.visibleEquipment.isNotEmpty(),
                backstory = initialProfile.backstory,
            )
        } else {
            CharacterWizardUiState()
        },
    )
    val uiState: StateFlow<CharacterWizardUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val speciesDef = async { srdCatalogLoader.loadSpecies() }
            val subspeciesDef = async { srdCatalogLoader.loadSubspecies() }
            val traitsDef = async { srdCatalogLoader.loadTraits() }
            val classesDef = async { srdCatalogLoader.loadClasses() }
            val backgroundsDef = async { srdCatalogLoader.loadBackgrounds() }
            val featsDef = async { srdCatalogLoader.loadFeats() }
            val skillsDef = async { srdCatalogLoader.loadSkills() }
            val eqDef = async { srdCatalogLoader.loadEquipment() }
            val spellsDef = async { srdCatalogLoader.loadSpells() }
            val alignDef = async { srdCatalogLoader.loadAlignments() }

            val species = speciesDef.await()
            val subspecies = subspeciesDef.await()
            val traits = traitsDef.await()
            val classes = classesDef.await()
            val backgrounds = backgroundsDef.await()
            val feats = featsDef.await()
            val skills = skillsDef.await()
            val equip = eqDef.await()
            val spells = spellsDef.await()
            val aligns = alignDef.await()

            _uiState.update { state ->
                val resolvedSpecies = state.species.ifBlank { species.firstOrNull()?.name.orEmpty() }
                val resolvedSpeciesObj = species.firstOrNull { it.name.equals(resolvedSpecies, ignoreCase = true) }
                val defaultSubspecies = state.subspecies.ifBlank {
                    subspecies.firstOrNull { it.species.index == resolvedSpeciesObj?.index }?.name.orEmpty()
                }
                val resolvedBg = state.background.ifBlank { backgrounds.firstOrNull()?.name.orEmpty() }
                val resolvedBgObj = backgrounds.firstOrNull { it.name.equals(resolvedBg, ignoreCase = true) }
                val resolvedClass = state.className.ifBlank { classes.firstOrNull()?.name.orEmpty() }
                val resolvedClassObj = classes.firstOrNull { it.name.equals(resolvedClass, ignoreCase = true) }

                val isFresh = state.editingId <= 0L
                val defaultArray = if (isFresh) {
                    Dnd2024RulesEngine.recommendedStandardArrayMap(resolvedClass)
                } else {
                    emptyMap()
                }
                val eligibleOrigin = resolvedBgObj?.abilityScores?.map { it.name.uppercase() }.orEmpty()
                val plusTwo = if (isFresh) eligibleOrigin.getOrElse(0) { "" } else state.originPlusTwoAbility
                val plusOne = if (isFresh) eligibleOrigin.getOrElse(1) { "" } else state.originPlusOneAbility

                val bgSkillNames = resolvedBgObj?.let(Dnd2024RulesEngine::backgroundSkillProficiencies).orEmpty()
                val (pickCount, pool) = resolvedClassObj?.let(Dnd2024RulesEngine::classSkillOptions) ?: (0 to emptyList())
                val defaultClassSkills = if (state.selectedClassSkills.isEmpty() && pickCount > 0) {
                    pool.filterNot { it in bgSkillNames }.take(pickCount)
                } else {
                    state.selectedClassSkills
                }
                val defaultGear = if (state.equipment.isEmpty() && !state.userModifiedGear) {
                    Dnd2024RulesEngine.startingEquipmentFor(
                        className = resolvedClass,
                        backgroundName = resolvedBg,
                        includeBackgroundGear = !state.usePureGoldPackage,
                    )
                } else {
                    state.equipment
                }
                val defaultPouch = if (isFresh && !state.userModifiedCoins) {
                    CoinPouch.fromGold(
                        Dnd2024BackgroundCatalog.startingGoldFor(resolvedBg, state.usePureGoldPackage),
                    )
                } else {
                    state.coinPouch
                }

                state.copy(
                    srdSpecies = species,
                    srdSubspecies = subspecies,
                    srdTraits = traits,
                    srdClasses = classes,
                    srdBackgrounds = backgrounds,
                    srdFeats = feats,
                    srdSkills = skills,
                    srdEquipment = equip,
                    srdSpells = spells,
                    srdAlignments = aligns,
                    species = resolvedSpecies,
                    subspecies = defaultSubspecies,
                    background = resolvedBg,
                    className = resolvedClass,
                    strength = defaultArray["STR"] ?: state.strength,
                    dexterity = defaultArray["DEX"] ?: state.dexterity,
                    constitution = defaultArray["CON"] ?: state.constitution,
                    intelligence = defaultArray["INT"] ?: state.intelligence,
                    wisdom = defaultArray["WIS"] ?: state.wisdom,
                    charisma = defaultArray["CHA"] ?: state.charisma,
                    originPlusTwoAbility = plusTwo,
                    originPlusOneAbility = plusOne,
                    selectedClassSkills = defaultClassSkills,
                    equipment = defaultGear,
                    coinPouch = defaultPouch,
                    appearance = state.appearance.copy(
                        outfitStyle = if (isFresh && !state.userCustomizedOutfit) {
                            resolvedClass.lowercase().ifBlank { "fighter" }
                        } else {
                            state.appearance.outfitStyle.ifBlank { resolvedClass.lowercase().ifBlank { "fighter" } }
                        },
                        weaponId = if (isFresh && !state.userCustomizedWeapon) {
                            AvatarAppearance.defaultWeaponForClass(resolvedClass)
                        } else {
                            state.appearance.weaponId.ifBlank { AvatarAppearance.defaultWeaponForClass(resolvedClass) }
                        },
                    ),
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

    fun onAlignmentSelected(alignment: String) {
        _uiState.update { it.copy(alignment = alignment, hasUnsavedChanges = true) }
    }

    fun onSpeciesSelected(species: SrdSpecies) {
        _uiState.update { state ->
            val firstSub = state.srdSubspecies.firstOrNull { it.species.index == species.index }?.name.orEmpty()
            state.copy(
                species = species.name,
                subspecies = firstSub,
                avatarPresetId = "species_${species.index}_card",
                hasUnsavedChanges = true,
                errorMessage = null,
            )
        }
    }

    fun onSubspeciesSelected(subspeciesName: String) {
        _uiState.update { it.copy(subspecies = subspeciesName, hasUnsavedChanges = true) }
    }

    fun onBackgroundSelected(background: SrdBackground) {
        _uiState.update { state ->
            val eligible = background.abilityScores.map { it.name.uppercase() }
            val priority = Dnd2024RulesEngine.standardArrayPriorityForClass(state.className)
            val orderedEligible = priority.filter { it in eligible } + eligible.filterNot { it in priority }
            val plusTwo = orderedEligible.getOrElse(0) { "" }
            val plusOne = orderedEligible.getOrElse(1) { "" }

            val bgSkills = Dnd2024RulesEngine.backgroundSkillProficiencies(background)
            val (pickCount, pool) = state.selectedClassObj?.let(Dnd2024RulesEngine::classSkillOptions) ?: (0 to emptyList())
            val cleanedSkills = state.selectedClassSkills.filterNot { it in bgSkills }.toMutableList()
            if (cleanedSkills.size < pickCount) {
                pool.filterNot { it in bgSkills || it in cleanedSkills }.take(pickCount - cleanedSkills.size).forEach {
                    cleanedSkills.add(it)
                }
            }

            val updatedGear = if (!state.userModifiedGear && state.editingId <= 0L) {
                Dnd2024RulesEngine.startingEquipmentFor(
                    className = state.className,
                    backgroundName = background.name,
                    includeBackgroundGear = !state.usePureGoldPackage,
                )
            } else {
                state.equipment
            }
            val updatedPouch = if (!state.userModifiedCoins && state.editingId <= 0L) {
                CoinPouch.fromGold(
                    Dnd2024BackgroundCatalog.startingGoldFor(background.name, state.usePureGoldPackage),
                )
            } else {
                state.coinPouch
            }

            state.copy(
                background = background.name,
                originPlusTwoAbility = plusTwo,
                originPlusOneAbility = plusOne,
                selectedClassSkills = cleanedSkills,
                equipment = updatedGear,
                coinPouch = updatedPouch,
                hasUnsavedChanges = true,
            )
        }
    }

    fun onTogglePureGoldPackage(usePureGold: Boolean) {
        _uiState.update { state ->
            val updatedGear = if (!state.userModifiedGear && state.editingId <= 0L) {
                Dnd2024RulesEngine.startingEquipmentFor(
                    className = state.className,
                    backgroundName = state.background,
                    includeBackgroundGear = !usePureGold,
                )
            } else {
                state.equipment
            }
            val updatedPouch = if (state.editingId <= 0L) {
                CoinPouch.fromGold(
                    Dnd2024BackgroundCatalog.startingGoldFor(state.background, usePureGold),
                )
            } else {
                state.coinPouch
            }
            state.copy(
                usePureGoldPackage = usePureGold,
                equipment = updatedGear,
                coinPouch = updatedPouch,
                userModifiedCoins = false,
                hasUnsavedChanges = true,
            )
        }
    }

    fun onCoinPouchChanged(pouch: CoinPouch) {
        _uiState.update {
            it.copy(
                coinPouch = pouch,
                userModifiedCoins = true,
                hasUnsavedChanges = true,
            )
        }
    }

    fun onClassSelected(srdClass: SrdClass) {
        _uiState.update { state ->
            val (pickCount, pool) = Dnd2024RulesEngine.classSkillOptions(srdClass)
            val bgSkills = state.backgroundSkills
            val autoSkills = pool.filterNot { it in bgSkills }.take(pickCount)

            val recArray = if (state.editingId <= 0L) {
                Dnd2024RulesEngine.recommendedStandardArrayMap(srdClass.name)
            } else {
                null
            }
            val eligible = state.backgroundEligibleAbilities
            val priority = Dnd2024RulesEngine.standardArrayPriorityForClass(srdClass.name)
            val orderedEligible = priority.filter { it in eligible } + eligible.filterNot { it in priority }
            val nextGear = if (!state.userModifiedGear && state.editingId <= 0L) {
                Dnd2024RulesEngine.startingEquipmentFor(
                    className = srdClass.name,
                    backgroundName = state.background,
                    includeBackgroundGear = !state.usePureGoldPackage,
                )
            } else {
                state.equipment
            }

            state.copy(
                className = srdClass.name,
                avatarPresetId = "class_${srdClass.index}_card",
                strength = recArray?.get("STR") ?: state.strength,
                dexterity = recArray?.get("DEX") ?: state.dexterity,
                constitution = recArray?.get("CON") ?: state.constitution,
                intelligence = recArray?.get("INT") ?: state.intelligence,
                wisdom = recArray?.get("WIS") ?: state.wisdom,
                charisma = recArray?.get("CHA") ?: state.charisma,
                originPlusTwoAbility = if (state.editingId <= 0L && eligible.isNotEmpty()) orderedEligible.getOrElse(0) { "" } else state.originPlusTwoAbility,
                originPlusOneAbility = if (state.editingId <= 0L && eligible.isNotEmpty()) orderedEligible.getOrElse(1) { "" } else state.originPlusOneAbility,
                selectedClassSkills = autoSkills,
                equipment = nextGear,
                appearance = state.appearance.copy(
                    outfitStyle = if (!state.userCustomizedOutfit) srdClass.name.lowercase() else state.appearance.outfitStyle,
                    weaponId = AvatarAppearance.defaultWeaponForClass(srdClass.name),
                    equippedWeaponName = AvatarAppearance.defaultWeaponLabelForClass(srdClass.name).first,
                ),
                hasUnsavedChanges = true,
                errorMessage = null,
            )
        }
    }

    fun onGenderSelected(gender: String) {
        val clean = if (gender.equals("female", ignoreCase = true)) "female" else "male"
        _uiState.update { state ->
            val currentHair = state.appearance.hairStyle
            val nextHair = if (!state.userCustomizedHair || currentHair == "spiky" || currentHair == "long") {
                if (clean == "female") "long" else "spiky"
            } else {
                currentHair
            }
            state.copy(
                appearance = state.appearance.copy(gender = clean, hairStyle = nextHair),
                hasUnsavedChanges = true,
            )
        }
    }

    fun onHairStyleSelected(hairStyle: String) {
        _uiState.update { state ->
            state.copy(
                appearance = state.appearance.copy(hairStyle = hairStyle),
                userCustomizedHair = true,
                hasUnsavedChanges = true,
            )
        }
    }

    fun onHairColorSelected(hexColor: String) {
        _uiState.update { state ->
            state.copy(
                appearance = state.appearance.copy(hairColor = hexColor),
                hasUnsavedChanges = true,
            )
        }
    }

    fun onOutfitStyleSelected(outfitStyle: String) {
        _uiState.update { state ->
            state.copy(
                appearance = state.appearance.copy(outfitStyle = outfitStyle),
                userCustomizedOutfit = true,
                hasUnsavedChanges = true,
            )
        }
    }

    fun onEyeColorSelected(eyeColorHex: String) {
        _uiState.update { state ->
            state.copy(
                appearance = state.appearance.copy(eyeColor = eyeColorHex),
                hasUnsavedChanges = true,
            )
        }
    }

    fun onSkinToneSelected(skinTone: String) {
        _uiState.update { state ->
            state.copy(
                appearance = state.appearance.copy(skinTone = skinTone),
                hasUnsavedChanges = true,
            )
        }
    }

    fun onExpressionSelected(expression: String) {
        _uiState.update { state ->
            state.copy(
                appearance = state.appearance.copy(expression = expression),
                hasUnsavedChanges = true,
            )
        }
    }

    fun onCloakColorSelected(cloakColor: String) {
        _uiState.update { state ->
            state.copy(
                appearance = state.appearance.copy(cloakColor = cloakColor),
                hasUnsavedChanges = true,
            )
        }
    }

    fun onCosmeticAccessorySelected(accessoryId: String) {
        _uiState.update { state ->
            state.copy(
                appearance = state.appearance.copy(cosmeticAccessory = accessoryId),
                hasUnsavedChanges = true,
            )
        }
    }

    fun onSubWeaponSelected(
        offHandId: String,
        itemName: String?,
        category: String = "Off-Hand",
        notes: String = "",
    ) {
        _uiState.update { state ->
            val cleanedEquipment = state.equipment.filterNot {
                it.notes.contains("Sub-Weapon", ignoreCase = true)
            }
            val updatedEquipment = if (offHandId != "none" && !itemName.isNullOrBlank() &&
                cleanedEquipment.none { it.name.equals(itemName, ignoreCase = true) }
            ) {
                cleanedEquipment + EquipmentEntry(
                    name = itemName,
                    quantity = 1,
                    category = category,
                    notes = if (notes.isBlank()) "Sub-Weapon" else "$notes · Sub-Weapon",
                )
            } else {
                cleanedEquipment
            }
            state.copy(
                appearance = state.appearance.copy(
                    equippedUtilityName = if (offHandId == "none") "" else itemName.orEmpty(),
                ),
                equipment = updatedEquipment,
                hasUnsavedChanges = true,
            )
        }
    }

    fun onWeaponSelected(weaponId: String, equipItemName: String? = null, equipItemNotes: String = "") {
        _uiState.update { state ->
            val updatedEquipment = if (!equipItemName.isNullOrBlank() &&
                state.equipment.none { it.name.equals(equipItemName, ignoreCase = true) }
            ) {
                listOf(EquipmentEntry(equipItemName, 1, "Weapon", equipItemNotes)) + state.equipment
            } else {
                state.equipment
            }
            state.copy(
                appearance = state.appearance.copy(weaponId = weaponId),
                userCustomizedWeapon = true,
                equipment = updatedEquipment,
                hasUnsavedChanges = true,
            )
        }
    }

    fun onToggleZoomMode() {
        _uiState.update { state ->
            state.copy(zoomMode = if (state.zoomMode == "face") "full" else "face")
        }
    }

    fun setZoomMode(mode: String) {
        val clean = if (mode == "face") "face" else "full"
        _uiState.update { state ->
            if (state.zoomMode == clean) state else state.copy(zoomMode = clean)
        }
    }

    fun onSuggestFantasyName() {
        val maleNames = listOf("Kaelen", "Dorian", "Theron", "Rowan", "Alaric", "Bram", "Garrick", "Caelum", "Voren")
        val femaleNames = listOf("Lyra", "Seraphina", "Veyra", "Elara", "Nyx", "Freya", "Kaelith", "Aurelia", "Sora")
        val pool = if (_uiState.value.appearance.gender == "female") femaleNames else maleNames
        val next = pool.filterNot { it.equals(_uiState.value.name, ignoreCase = true) }.randomOrNull() ?: pool.first()
        _uiState.update { it.copy(name = next, hasUnsavedChanges = true, errorMessage = null) }
    }

    fun onRandomizeHero() {
        val current = _uiState.value
        val randGender = listOf("male", "female").random()
        val randHair = if (randGender == "female") {
            listOf("long", "waves", "ponytail", "bob", "twintails", "braid", "hood").random()
        } else {
            listOf("spiky", "swept", "warrior", "mohawk", "braid", "long", "hood").random()
        }
        val randColor = listOf("#3B2820", "#1E2028", "#D9DCE3", "#E2B75B", "#A9442C", "#8E2430", "#2B7A5B", "#2E5A94").random()
        val randEyes = listOf("#2B7A5B", "#E8A832", "#3578C4", "#C93B3B", "#8D52C7", "#23252C", "#9BD3E6").random()
        val randExpr = listOf("determined", "confident", "cheerful", "stoic", "fierce").random()
        val randCloak = listOf("none", "#7A202A", "#224D3A", "#223D66", "#232226", "#9E7428").random()
        val randAccessory = listOf("none", "circlet", "scarf", "scar", "eyepatch", "glasses", "pauldrons", "halo").random()
        val randSpecies = current.srdSpecies.randomOrNull()
        val randClass = current.srdClasses.randomOrNull()
        val randBg = current.srdBackgrounds.randomOrNull()

        randSpecies?.let { sp ->
            onSpeciesSelected(sp)
            val subs = current.srdSubspecies.filter { it.species.index == sp.index }
            subs.randomOrNull()?.let { onSubspeciesSelected(it.name) }
        }
        randBg?.let { onBackgroundSelected(it) }
        if (randClass != null) {
            _uiState.update { it.copy(userCustomizedOutfit = false, userCustomizedWeapon = false) }
            onClassSelected(randClass)
        }
        _uiState.update { state ->
            state.copy(
                appearance = state.appearance.copy(
                    gender = randGender,
                    hairStyle = randHair,
                    hairColor = randColor,
                    eyeColor = randEyes,
                    expression = randExpr,
                    cloakColor = randCloak,
                    cosmeticAccessory = randAccessory,
                ),
                hasUnsavedChanges = true,
            )
        }
    }

    fun toggleClassSkill(skillName: String) {
        _uiState.update { state ->
            if (skillName in state.backgroundSkills) return@update state
            val (maxCount, _) = state.classSkillChoiceCountAndPool
            val current = state.selectedClassSkills.toMutableList()
            if (skillName in current) {
                current.remove(skillName)
            } else {
                if (current.size >= maxCount && current.isNotEmpty()) {
                    current.removeAt(0)
                }
                current.add(skillName)
            }
            state.copy(selectedClassSkills = current, hasUnsavedChanges = true)
        }
    }

    fun onOriginBonusSelected(slot: Int, abbr: String) {
        _uiState.update { state ->
            if (slot == 2) {
                val nextOne = if (state.originPlusOneAbility.equals(abbr, ignoreCase = true)) {
                    state.backgroundEligibleAbilities.firstOrNull { !it.equals(abbr, ignoreCase = true) }.orEmpty()
                } else {
                    state.originPlusOneAbility
                }
                state.copy(originPlusTwoAbility = abbr, originPlusOneAbility = nextOne, hasUnsavedChanges = true)
            } else {
                val nextTwo = if (state.originPlusTwoAbility.equals(abbr, ignoreCase = true)) {
                    state.backgroundEligibleAbilities.firstOrNull { !it.equals(abbr, ignoreCase = true) }.orEmpty()
                } else {
                    state.originPlusTwoAbility
                }
                state.copy(originPlusTwoAbility = nextTwo, originPlusOneAbility = abbr, hasUnsavedChanges = true)
            }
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
        _uiState.update { s ->
            val rec = Dnd2024RulesEngine.recommendedStandardArrayMap(s.className)
            s.copy(
                strength = rec["STR"] ?: 15,
                dexterity = rec["DEX"] ?: 14,
                constitution = rec["CON"] ?: 13,
                intelligence = rec["INT"] ?: 12,
                wisdom = rec["WIS"] ?: 10,
                charisma = rec["CHA"] ?: 8,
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

    fun resetStartingEquipmentKit() {
        _uiState.update { state ->
            val restoredPouch = if (!state.userModifiedCoins && state.editingId <= 0L) {
                CoinPouch.fromGold(
                    Dnd2024BackgroundCatalog.startingGoldFor(state.background, state.usePureGoldPackage),
                )
            } else {
                state.coinPouch
            }
            state.copy(
                equipment = Dnd2024RulesEngine.startingEquipmentFor(
                    className = state.className,
                    backgroundName = state.background,
                    includeBackgroundGear = !state.usePureGoldPackage,
                ),
                coinPouch = restoredPouch,
                purchasedItemRefundsCp = emptyMap(),
                shopNotice = "Starter kit & starting gold restored.",
                userModifiedGear = false,
                hasUnsavedChanges = true,
            )
        }
    }

    fun onToggleSandboxFreeGear(free: Boolean) {
        _uiState.update {
            it.copy(
                sandboxFreeGear = free,
                shopNotice = if (free) "Free Sandbox mode active — items won't deduct gold."
                else "Shop mode active — adding gear deducts from Starting Gold.",
            )
        }
    }

    fun onNewItemNameChanged(value: String) {
        _uiState.update { it.copy(newItemName = value) }
    }

    fun onEquipmentSearchChanged(value: String) {
        _uiState.update { it.copy(equipmentSearch = value) }
    }

    fun addSrdEquipmentItem(item: SrdEquipmentItem) {
        val cat = item.equipmentCategories.firstOrNull()?.name ?: "Gear"
        val note = buildList {
            item.armorClass?.let { ac ->
                add(if (ac.dexBonus) "AC ${ac.base} + DEX" else "AC ${ac.base}")
            }
            item.damage?.let { d ->
                add("${d.damageDice} ${d.damageType.name}")
            }
            item.mastery?.let { m -> add("Mastery: ${m.name}") }
        }.joinToString(" · ")
        val costCp = Dnd2024SpellCatalog.costToCp(item.cost)
        val costLabel = Dnd2024SpellCatalog.formatSrdCostLabel(item.cost)

        _uiState.update { state ->
            val nextPouch = if (!state.sandboxFreeGear && costCp > 0L) {
                val spent = state.coinPouch.spendSmart(costCp = costCp.toInt())
                if (spent == null) {
                    return@update state.copy(
                        shopNotice = "Not enough gold for ${item.name} ($costLabel). Have ${state.coinPouch.formattedTotalGp()}.",
                    )
                }
                spent
            } else {
                state.coinPouch
            }

            val updated = state.equipment.toMutableList()
            val idx = updated.indexOfFirst { it.name.equals(item.name, ignoreCase = true) }
            if (idx >= 0) {
                val cur = updated[idx]
                updated[idx] = cur.copy(quantity = cur.quantity + 1)
            } else {
                updated.add(EquipmentEntry(name = item.name, quantity = 1, category = cat, notes = note))
            }

            val key = item.name.lowercase().trim()
            val nextRefunds = if (!state.sandboxFreeGear && costCp > 0L) {
                val prevList = state.purchasedItemRefundsCp[key].orEmpty()
                state.purchasedItemRefundsCp + (key to (prevList + costCp))
            } else {
                state.purchasedItemRefundsCp
            }

            val notice = if (!state.sandboxFreeGear && costCp > 0L) {
                "Bought ${item.name} (-$costLabel)"
            } else {
                "Added ${item.name} to bag"
            }

            state.copy(
                equipment = updated,
                coinPouch = nextPouch,
                purchasedItemRefundsCp = nextRefunds,
                shopNotice = notice,
                userModifiedGear = true,
                hasUnsavedChanges = true,
            )
        }
    }

    fun decrementSrdEquipmentItem(itemName: String) {
        _uiState.update { state ->
            val idx = state.equipment.indexOfFirst { it.name.equals(itemName, ignoreCase = true) }
            if (idx < 0) return@update state
            val cur = state.equipment[idx]
            val updated = state.equipment.toMutableList()
            if (cur.quantity > 1) {
                updated[idx] = cur.copy(quantity = cur.quantity - 1)
            } else {
                updated.removeAt(idx)
            }

            val key = itemName.lowercase().trim()
            val stack = state.purchasedItemRefundsCp[key].orEmpty()
            val (refundCp, nextRefunds) = if (stack.isNotEmpty()) {
                val lastCost = stack.last()
                val remaining = stack.dropLast(1)
                lastCost to if (remaining.isEmpty()) state.purchasedItemRefundsCp - key else state.purchasedItemRefundsCp + (key to remaining)
            } else {
                0L to state.purchasedItemRefundsCp
            }

            val nextPouch = if (refundCp > 0L) {
                state.coinPouch.add(addCp = refundCp.toInt()).consolidate(convertToPlatinum = false)
            } else {
                state.coinPouch
            }
            val notice = if (refundCp > 0L) {
                val gpVal = CoinPouch(cp = refundCp.toInt()).formattedTotalGp()
                "Removed ${cur.name} (Refunded +$gpVal)"
            } else {
                "Removed ${cur.name}"
            }

            state.copy(
                equipment = updated,
                coinPouch = nextPouch,
                purchasedItemRefundsCp = nextRefunds,
                shopNotice = notice,
                userModifiedGear = true,
                hasUnsavedChanges = true,
            )
        }
    }

    fun addEquipmentItem() {
        val trimmed = _uiState.value.newItemName.trim()
        if (trimmed.isEmpty()) return
        val matchedSrd = _uiState.value.srdEquipment.firstOrNull { it.name.equals(trimmed, ignoreCase = true) }
        if (matchedSrd != null) {
            addSrdEquipmentItem(matchedSrd)
            _uiState.update { it.copy(newItemName = "") }
            return
        }
        _uiState.update { state ->
            state.copy(
                equipment = state.equipment + EquipmentEntry(name = trimmed, quantity = 1, category = "Gear"),
                newItemName = "",
                userModifiedGear = true,
                hasUnsavedChanges = true,
            )
        }
    }

    fun removeEquipmentItem(index: Int) {
        _uiState.update { state ->
            if (index !in state.equipment.indices) return@update state
            val removed = state.equipment[index]
            val key = removed.name.lowercase().trim()
            val stack = state.purchasedItemRefundsCp[key].orEmpty()
            val refundTotalCp = stack.sum()
            val nextPouch = if (refundTotalCp > 0L) {
                state.coinPouch.add(addCp = refundTotalCp.toInt()).consolidate(convertToPlatinum = false)
            } else {
                state.coinPouch
            }
            val notice = if (refundTotalCp > 0L) {
                val gpVal = CoinPouch(cp = refundTotalCp.toInt()).formattedTotalGp()
                "Removed ${removed.name} (Refunded +$gpVal)"
            } else {
                null
            }
            state.copy(
                equipment = state.equipment.filterIndexed { i, _ -> i != index },
                coinPouch = nextPouch,
                purchasedItemRefundsCp = state.purchasedItemRefundsCp - key,
                shopNotice = notice,
                userModifiedGear = true,
                hasUnsavedChanges = true,
            )
        }
    }

    fun onBackstoryChanged(value: String) {
        _uiState.update { it.copy(backstory = value, hasUnsavedChanges = true) }
    }

    fun toggleStartingSpell(spellName: String) {
        _uiState.update { state ->
            val next = if (spellName in state.selectedStartingSpells) {
                state.selectedStartingSpells - spellName
            } else {
                state.selectedStartingSpells + spellName
            }
            state.copy(selectedStartingSpells = next, hasUnsavedChanges = true)
        }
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
            subspecies = current.subspecies,
            background = current.background,
            className = current.className,
            baseLevel = current.baseLevel,
            strength = current.finalStrength,
            dexterity = current.finalDexterity,
            constitution = current.finalConstitution,
            intelligence = current.finalIntelligence,
            wisdom = current.finalWisdom,
            charisma = current.finalCharisma,
            baseMaxHp = current.computedMaxHp,
            baseAc = current.computedAc,
            speedFt = current.selectedSpeciesSpeed,
            hitDice = "${current.baseLevel}d${current.selectedClassHitDie}",
            equipment = CoinPouchCodec.embed(current.equipment, current.coinPouch),
            backstory = current.backstory,
            alignment = current.alignment,
            originFeat = current.selectedOriginFeatName,
            spellcastingAbility = current.spellcastingAbility,
            preparedSpells = current.selectedStartingSpells,
            savingThrowProficiencies = current.classSavingThrows,
            skillProficiencies = current.allSkillProficiencies,
            toolProficiencies = current.backgroundTools,
            languages = listOf("Common"),
            avatarAppearance = current.appearance.copy(
                weaponId = AvatarAppearance.defaultWeaponForClass(current.className),
                equippedWeaponName = AvatarAppearance.defaultWeaponLabelForClass(current.className).first,
                equippedArmorName = current.appearance.equippedArmorName.ifBlank {
                    current.equipment.firstOrNull { it.category.equals("Armor", ignoreCase = true) }?.name.orEmpty()
                },
                equippedUtilityName = current.appearance.equippedUtilityName.ifBlank {
                    current.equipment.firstOrNull { it.category.equals("Shield", ignoreCase = true) }?.name.orEmpty()
                },
            ),
            avatarPresetId = current.avatarPresetId,
            crestTrim = current.crestTrim,
            isDraft = asDraft,
            isArchived = false,
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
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
