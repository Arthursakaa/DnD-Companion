package com.dndcompanion.feature.player

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material.icons.rounded.ZoomOut
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dndcompanion.R
import com.dndcompanion.core.audio.DndSfx
import com.dndcompanion.core.audio.LocalDndSoundManager
import com.dndcompanion.core.data.rules.Dnd2024RulesEngine
import com.dndcompanion.core.data.rules.RpgItemCategory
import com.dndcompanion.core.data.rules.SrdArtMapper
import com.dndcompanion.core.data.rules.SrdEquipmentItem
import com.dndcompanion.core.data.rules.SrdFeat
import com.dndcompanion.core.data.rules.SrdFeature
import com.dndcompanion.core.data.rules.SrdLevelEntry
import com.dndcompanion.core.data.rules.SrdSkill
import com.dndcompanion.core.data.rules.SrdSpecies
import com.dndcompanion.core.data.rules.SrdSpell
import com.dndcompanion.core.data.rules.SrdTrait
import com.dndcompanion.core.designsystem.BannerSeverity
import com.dndcompanion.core.designsystem.BevelPrimaryButton
import com.dndcompanion.core.designsystem.ConditionChip
import com.dndcompanion.core.designsystem.DndDimens
import com.dndcompanion.core.designsystem.DndRpgTabSpec
import com.dndcompanion.core.designsystem.DndRpgTabStrip
import com.dndcompanion.core.designsystem.DndSectionHeader
import com.dndcompanion.core.designsystem.DndTextStyles
import com.dndcompanion.core.designsystem.DndThemeTokens
import com.dndcompanion.core.designsystem.Hero25DStageView
import com.dndcompanion.core.designsystem.Hero2DAvatarPortrait
import com.dndcompanion.core.designsystem.HpBarAndReadout
import com.dndcompanion.core.designsystem.OrnamentalCard
import com.dndcompanion.core.designsystem.OrnamentalDivider
import com.dndcompanion.core.designsystem.StatusFeedbackBanner
import com.dndcompanion.core.model.CampaignCharacterState
import com.dndcompanion.core.model.CharacterProfile
import com.dndcompanion.core.model.EquipmentEntry
import com.dndcompanion.core.model.StatusEffect
import com.dndcompanion.core.model.abilityModifier
import com.dndcompanion.core.model.calculateDnd2024InitiativeBonus
import com.dndcompanion.core.model.calculateDnd2024SkillBonus
import com.dndcompanion.core.model.calculateDnd2024SpellAttackBonus
import com.dndcompanion.core.model.calculateDnd2024SpellSaveDc
import com.dndcompanion.core.model.formatSignedModifier
import com.dndcompanion.core.model.proficiencyBonusForLevel

private data class Mod03DetailPayload(
    val title: String,
    val badge: String,
    val subtitle: String,
    val body: String,
    val highlights: List<String> = emptyList(),
    val fullRules: String? = null,
    val actionLabel: String? = null,
    val onAction: (() -> Unit)? = null,
    val secondaryActionLabel: String? = null,
    val onSecondaryAction: (() -> Unit)? = null,
)

private data class GearSlotDisplay(
    val slotKey: String,
    val label: String,
    val slotKind: String,
    @DrawableRes val iconRes: Int,
    val isEmpty: Boolean = false,
)

@DrawableRes
private fun rpgIconForItem(name: String, category: String = "", weaponId: String = ""): Int {
    val n = name.lowercase().trim()
    val c = category.lowercase().trim()
    val w = weaponId.lowercase().trim()
    return when {
        "dagger" in n || w == "dagger" -> R.drawable.ic_rpg_dagger
        "bow" in n || w == "bow" -> R.drawable.ic_rpg_bow
        "axe" in n || w == "greataxe" -> R.drawable.ic_rpg_axe
        "mace" in n || "hammer" in n || w == "mace" -> R.drawable.ic_rpg_mace
        "holy symbol" in n || "amulet" in n || "pendant" in n -> R.drawable.ic_rpg_holy_symbol
        "staff" in n || "wand" in n || "focus" in n || w == "staff" || w == "quarterstaff" -> R.drawable.ic_rpg_staff
        "fire" in n || w == "fire_magic" -> R.drawable.ic_rpg_spell
        "sword" in n || "rapier" in n || "scimitar" in n || w == "longsword" || w == "greatsword" -> R.drawable.ic_rpg_sword
        "shield" in n || "shield" in c -> R.drawable.ic_rpg_shield
        "armor" in n || "mail" in n || "shirt" in n || "leather" in n || "plate" in n || "armor" in c -> R.drawable.ic_rpg_armor
        "potion" in n || "elixir" in n || "antitoxin" in n -> R.drawable.ic_rpg_potion
        "thieves" in n || "lockpick" in n -> R.drawable.ic_rpg_thieves_tools
        "herbal" in n || "alchemist" in n || "healer" in n -> R.drawable.ic_rpg_herbalism
        "lute" in n || "flute" in n || "drum" in n || "instrument" in c -> R.drawable.ic_rpg_instrument
        "cloak" in n || "mantle" in n || "ring" in n -> R.drawable.ic_rpg_cloak_accessory
        "explorer" in n || "dungeoneer" in n || "torch" in n || "rope" in n -> R.drawable.ic_rpg_torch_gear
        "pack" in n || "gear" in c || "tool" in c -> R.drawable.ic_rpg_pack
        else -> R.drawable.ic_rpg_pack
    }
}

private fun buildSyncedGearSlots(profile: CharacterProfile): List<GearSlotDisplay> {
    val app = profile.resolvedAvatarAppearance()
    val mainWeaponName = app.equippedWeaponName.ifBlank {
        if (app.weaponId != "none" && app.weaponId.isNotBlank()) {
            app.weaponId.replace("_", " ").replaceFirstChar(Char::uppercase)
        } else {
            ""
        }
    }
    val hasMainHand = mainWeaponName.isNotBlank() && app.weaponId != "none"
    val hasOffHand = app.equippedUtilityName.isNotBlank()
    val hasArmor = app.equippedArmorName.isNotBlank()
    val hasAccessory = app.equippedAccessoryName.isNotBlank()

    return listOf(
        GearSlotDisplay(
            slotKey = "mainHand",
            label = if (hasMainHand) mainWeaponName else "Main Hand",
            slotKind = "Main Weapon",
            iconRes = if (hasMainHand) rpgIconForItem(mainWeaponName, "Weapon", app.weaponId) else R.drawable.ic_rpg_slot_empty,
            isEmpty = !hasMainHand,
        ),
        GearSlotDisplay(
            slotKey = "offHand",
            label = if (hasOffHand) app.equippedUtilityName else "Sub Weapon",
            slotKind = "Sub Weapon / Off-Hand",
            iconRes = if (hasOffHand) rpgIconForItem(app.equippedUtilityName, "Shield") else R.drawable.ic_rpg_slot_empty,
            isEmpty = !hasOffHand,
        ),
        GearSlotDisplay(
            slotKey = "armor",
            label = if (hasArmor) app.equippedArmorName else "Armor",
            slotKind = "Body Armor (AC)",
            iconRes = if (hasArmor) rpgIconForItem(app.equippedArmorName, "Armor") else R.drawable.ic_rpg_slot_empty,
            isEmpty = !hasArmor,
        ),
        GearSlotDisplay(
            slotKey = "accessory",
            label = if (hasAccessory) app.equippedAccessoryName else "Accessory",
            slotKind = "Accessory / Belt",
            iconRes = if (hasAccessory) rpgIconForItem(app.equippedAccessoryName, "Potion") else R.drawable.ic_rpg_slot_empty,
            isEmpty = !hasAccessory,
        ),
    )
}

/**
 * SCR-P01 — Player Hero Sanctuary Showcase (Design v0.4 + 2.5D Three.js Stage).
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PlayerShowcaseTabContent(
    state: PlayerCampaignUiState,
    contentPadding: PaddingValues,
    onOpenTraditionalSheet: () -> Unit,
    onPrivateNoteChanged: (String) -> Unit,
    onSavePrivateNote: () -> Unit,
    onRetryLoad: () -> Unit,
    onToggleEquipItem: (EquipmentEntry) -> Unit = {},
    onUnequipSlot: (String) -> Unit = {},
    onUseConsumable: (EquipmentEntry) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val profile = state.linkedProfile ?: return
    val ccs = state.activeState ?: return

    val scrollState = rememberScrollState()
    val density = LocalDensity.current
    val collapseThresholdPx = with(density) { 290.dp.toPx() }
    val showStickyVitals by remember {
        derivedStateOf { scrollState.value > collapseThresholdPx }
    }

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var mod03Payload by remember { mutableStateOf<Mod03DetailPayload?>(null) }

    val isDark = DndThemeTokens.isDark
    val soundManager = LocalDndSoundManager.current
    val heroArtRes = SrdArtMapper.heroStageDrawable(
        presetId = profile.avatarPresetId,
        speciesFallback = profile.species,
        classFallback = profile.className,
        isDark = isDark,
    )

    val gearSlots = remember(profile.equipment, profile.className, profile.avatarAppearance) {
        buildSyncedGearSlots(profile)
    }

    val sanctuaryHeroCard: @Composable () -> Unit = {
        HeroSanctuaryStageCard(
            profile = profile,
            ccs = ccs,
            heroArtRes = heroArtRes,
            gearSlots = gearSlots,
            effects = state.statusEffects,
            externalFxEvent = state.consumableFxEvent,
            onTapGear = { slot ->
                if (slot.isEmpty) {
                    selectedTab = 2
                } else {
                    val ownedMatch = (profile.equipment + ccs.basicInventory).firstOrNull {
                        it.name.equals(slot.label, ignoreCase = true)
                    }
                    val isConsumable = ownedMatch != null &&
                        Dnd2024RulesEngine.categorizeEquipment(ownedMatch.name, ownedMatch.category) == RpgItemCategory.CONSUMABLE
                    val friendlyNote = Dnd2024RulesEngine.friendlyItemExplanation(slot.label)
                    mod03Payload = Mod03DetailPayload(
                        title = slot.label,
                        badge = if (isConsumable && ownedMatch != null) "Consumable · ${ownedMatch.quantity} Left" else "Equipped",
                        subtitle = slot.slotKind,
                        body = friendlyNote.ifBlank {
                            "Currently equipped in your ${slot.slotKind} slot. Unequipping updates your 2.5D avatar and combat stats immediately."
                        },
                        actionLabel = if (!state.isArchived && isConsumable && ownedMatch != null) {
                            "Use (${ownedMatch.quantity} Left)"
                        } else if (!state.isArchived) {
                            "Unequip"
                        } else {
                            null
                        },
                        onAction = if (!state.isArchived && isConsumable && ownedMatch != null) {
                            {
                                soundManager?.play(DndSfx.POTION_USE)
                                onUseConsumable(ownedMatch)
                                mod03Payload = null
                            }
                        } else if (!state.isArchived) {
                            {
                                soundManager?.play(DndSfx.UNEQUIP_ITEM)
                                onUnequipSlot(slot.slotKey)
                                mod03Payload = null
                            }
                        } else {
                            null
                        },
                        secondaryActionLabel = if (!state.isArchived && isConsumable) "Unequip" else null,
                        onSecondaryAction = if (!state.isArchived && isConsumable) {
                            {
                                soundManager?.play(DndSfx.UNEQUIP_ITEM)
                                onUnequipSlot(slot.slotKey)
                                mod03Payload = null
                            }
                        } else {
                            null
                        },
                    )
                }
            },
            onTapEffect = { effect ->
                mod03Payload = Mod03DetailPayload(
                    title = effect.name,
                    badge = effect.category.replaceFirstChar(Char::uppercase) + " Effect",
                    subtitle = listOfNotNull(
                        effect.source.takeIf { it.isNotBlank() }?.let { "Source: $it" },
                        effect.durationValue?.let { "$it ${effect.durationUnit}" } ?: effect.durationUnit,
                    ).joinToString(" · "),
                    body = effect.description.ifBlank {
                        if (effect.category == "standard") {
                            "Standard D&D 5e (2024) condition applied by the DM."
                        } else {
                            "DM-managed custom/cosmetic effect. Never silently modifies numeric stats (Decision 8)."
                        }
                    },
                )
            },
        )
    }

    val statusBanners: @Composable () -> Unit = {
        if (!state.isRealtimeLive && state.errorMessage != null) {
            StatusFeedbackBanner(
                severity = BannerSeverity.OFFLINE_WARNING,
                message = "Offline — Cached state shown",
                actionLabel = "Retry",
                onAction = onRetryLoad,
            )
        }
        if (state.isArchived) {
            StatusFeedbackBanner(
                severity = BannerSeverity.INFO,
                message = "Campaign Archived — Read-only view (your Private Notes remain accessible).",
            )
        }
    }

    val tabBar: @Composable () -> Unit = {
        val tabs = remember {
            listOf(
                DndRpgTabSpec("Hero", R.drawable.ic_gi_helmet),
                DndRpgTabSpec("Stats", R.drawable.ic_gi_dice_twenty_faces_twenty),
                DndRpgTabSpec("Inventory", R.drawable.ic_gi_knapsack),
                DndRpgTabSpec("Spells", R.drawable.ic_gi_spell_book),
                DndRpgTabSpec("Notes", R.drawable.ic_gi_quill_ink, badgeIconRes = R.drawable.ic_gi_padlock),
            )
        }
        DndRpgTabStrip(
            tabs = tabs,
            selectedIndex = selectedTab,
            onSelect = { selectedTab = it },
        )
    }

    val activeTabContent: @Composable () -> Unit = {
        when (selectedTab) {
            0 -> OverviewTabSection(
                profile = profile,
                ccs = ccs,
                srdFeatures = state.srdFeatures,
                srdFeats = state.srdFeats,
                onOpenTraditionalSheet = onOpenTraditionalSheet,
                onInspectDetail = { mod03Payload = it },
            )

            1 -> StatsTabSection(
                profile = profile,
                ccs = ccs,
                srdSkills = state.srdSkills,
                srdSpecies = state.srdSpecies,
                srdTraits = state.srdTraits,
                srdFeats = state.srdFeats,
                onInspectDetail = { mod03Payload = it },
            )

            2 -> GearTabSection(
                profile = profile,
                campaignGrantedGear = ccs.basicInventory.filterNot { it.category.equals("Spell", ignoreCase = true) },
                srdEquipment = state.srdEquipment,
                isArchived = state.isArchived,
                onToggleEquipItem = { entry ->
                    val cat = Dnd2024RulesEngine.categorizeEquipment(entry.name, entry.category)
                    soundManager?.play(
                        when (cat) {
                            RpgItemCategory.ARMOR -> DndSfx.EQUIP_ARMOR
                            RpgItemCategory.WEAPON -> DndSfx.EQUIP_WEAPON
                            else -> DndSfx.UNEQUIP_ITEM
                        },
                    )
                    onToggleEquipItem(entry)
                },
                onUseConsumable = { entry ->
                    soundManager?.play(DndSfx.POTION_USE)
                    onUseConsumable(entry)
                },
                onInspectItem = { item, srdItem ->
                    mod03Payload = buildGearDetailPayload(profile.name, item, srdItem)
                },
            )

            3 -> SpellsTabSection(
                profile = profile,
                ccs = ccs,
                campaignGrantedSpells = ccs.basicInventory
                    .filter { it.category.equals("Spell", ignoreCase = true) }
                    .map { it.name },
                srdSpells = state.srdSpells,
                srdLevels = state.srdLevels,
                onInspectDetail = { mod03Payload = it },
            )

            4 -> PrivateNotesTabSection(
                draft = state.privateNoteDraft,
                saveStatus = state.noteSaveStatus,
                errorText = state.noteError,
                onDraftChanged = onPrivateNoteChanged,
                onSave = onSavePrivateNote,
            )
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .consumeWindowInsets(contentPadding),
    ) {
        val isExpandedTablet = maxWidth >= 800.dp

        if (isExpandedTablet) {
            // TABLET TWO-PANE SANCTUARY (Left: Pinned Hero Stage + Sockets + Vitals | Right: Tabs + Details)
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding()
                    .padding(
                        start = DndDimens.lg,
                        end = DndDimens.lg,
                        top = contentPadding.calculateTopPadding() + DndDimens.sm,
                        bottom = contentPadding.calculateBottomPadding() + DndDimens.md,
                    ),
                horizontalArrangement = Arrangement.spacedBy(DndDimens.lg),
            ) {
                Column(
                    modifier = Modifier
                        .width(396.dp)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(DndDimens.md),
                ) {
                    statusBanners()
                    sanctuaryHeroCard()
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(DndDimens.md),
                ) {
                    tabBar()
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(bottom = DndDimens.xl),
                        verticalArrangement = Arrangement.spacedBy(DndDimens.md),
                    ) {
                        activeTabContent()
                    }
                }
            }
        } else {
            // MOBILE / MEDIUM SINGLE-COLUMN SANCTUARY (Constrained width so portrait tablets stay crisp)
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 640.dp)
                        .imePadding()
                        .verticalScroll(scrollState)
                        .padding(
                            start = DndDimens.lg,
                            end = DndDimens.lg,
                            top = contentPadding.calculateTopPadding() + DndDimens.sm,
                            bottom = contentPadding.calculateBottomPadding() + DndDimens.xl,
                        ),
                    verticalArrangement = Arrangement.spacedBy(DndDimens.md),
                ) {
                    statusBanners()
                    sanctuaryHeroCard()
                    tabBar()
                    activeTabContent()
                }

                // Coordinated Sticky Combat Vitals Bar (Draw-phase graphicsLayer deferral)
                StickyCombatVitalsBar(
                    profile = profile,
                    level = ccs.campaignLevel,
                    currentHp = ccs.currentHp,
                    maxHp = ccs.maxHp,
                    tempHp = ccs.tempHp,
                    ac = profile.baseAc,
                    effectCount = state.statusEffects.size,
                    visible = { showStickyVitals },
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .widthIn(max = 640.dp)
                        .padding(
                            top = contentPadding.calculateTopPadding() + DndDimens.xs,
                            start = DndDimens.md,
                            end = DndDimens.md,
                        ),
                )
            }
        }
    }

    // MOD-03 — Game-Style RPG Ability / Item Tooltip Sheet
    mod03Payload?.let { payload ->
        var showFullSrdRules by remember(payload.title) { mutableStateOf(false) }
        ModalBottomSheet(
            onDismissRequest = { mod03Payload = null },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = DndDimens.lg, vertical = DndDimens.sm),
                verticalArrangement = Arrangement.spacedBy(DndDimens.md),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)),
                    ) {
                        Text(
                            text = payload.badge,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(text = payload.title.uppercase(), style = DndTextStyles.displayHero)
                    if (payload.subtitle.isNotBlank()) {
                        Text(
                            text = payload.subtitle,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.Medium,
                            ),
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }

                // Highlighted Game Tooltip Summary Box (Clean Sans-Serif Game UI Font)
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(DndDimens.md),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = payload.body,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = FontFamily.SansSerif,
                                fontSize = 15.sp,
                                lineHeight = 22.sp,
                                fontWeight = FontWeight.Medium,
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        if (payload.highlights.isNotEmpty()) {
                            OrnamentalDivider()
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                payload.highlights.forEach { bullet ->
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.Top,
                                    ) {
                                        Text(
                                            text = "◆",
                                            color = MaterialTheme.colorScheme.primary,
                                            fontSize = 12.sp,
                                            modifier = Modifier.padding(top = 3.dp),
                                        )
                                        Text(
                                            text = bullet,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontFamily = FontFamily.SansSerif,
                                                fontSize = 14.sp,
                                                lineHeight = 20.sp,
                                            ),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Optional Collapsible Full SRD 2024 Rules Text for Veterans
                if (!payload.fullRules.isNullOrBlank() && payload.fullRules != payload.body) {
                    OutlinedButton(
                        onClick = { showFullSrdRules = !showFullSrdRules },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            if (showFullSrdRules) "Hide Full SRD Rules" else "View Full SRD 2024 Rules",
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = FontFamily.SansSerif),
                        )
                    }
                    if (showFullSrdRules) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            shape = MaterialTheme.shapes.small,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = payload.fullRules,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = FontFamily.SansSerif,
                                    lineHeight = 19.sp,
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(DndDimens.md),
                            )
                        }
                    }
                }

                if (payload.actionLabel != null && payload.onAction != null) {
                    BevelPrimaryButton(
                        text = payload.actionLabel,
                        onClick = payload.onAction,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                if (payload.secondaryActionLabel != null && payload.onSecondaryAction != null) {
                    OutlinedButton(
                        onClick = payload.onSecondaryAction,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(payload.secondaryActionLabel)
                    }
                }
                Spacer(modifier = Modifier.height(DndDimens.xl))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HeroSanctuaryStageCard(
    profile: CharacterProfile,
    ccs: CampaignCharacterState,
    @DrawableRes heroArtRes: Int,
    gearSlots: List<GearSlotDisplay>,
    effects: List<StatusEffect>,
    externalFxEvent: Pair<String, Int>? = null,
    onTapGear: (GearSlotDisplay) -> Unit,
    onTapEffect: (StatusEffect) -> Unit,
) {
    val isDying = ccs.currentHp <= 0
    val isDark = DndThemeTokens.isDark
    val trimColor = MaterialTheme.colorScheme.primary
    val backdropRes = SrdArtMapper.stageBackdropDrawable(profile.className, isDark)
    val crestRes = if (isDark) R.drawable.ui_crest_shield_brass else R.drawable.ui_crest_shield_bronze

    var zoomMode by rememberSaveable { mutableStateOf("full") }
    var previousHp by remember(ccs.id) { mutableIntStateOf(ccs.currentHp) }
    var fxSeq by remember { mutableIntStateOf(0) }
    var lastFxType by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(ccs.currentHp) {
        if (ccs.currentHp < previousHp) {
            lastFxType = "hit"
            fxSeq += 1
        } else if (ccs.currentHp > previousHp) {
            lastFxType = "heal"
            fxSeq += 1
        }
        previousHp = ccs.currentHp
    }

    OrnamentalCard(
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        borderColor = if (isDying) MaterialTheme.colorScheme.error else trimColor.copy(alpha = 0.72f),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 22.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(DndDimens.md),
        ) {
            // Hero Name + Level / 0 HP Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = profile.name.uppercase(),
                        style = DndTextStyles.displayHero,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = listOfNotNull(
                            profile.subspecies.takeIf { it.isNotBlank() } ?: profile.species.takeIf { it.isNotBlank() },
                            profile.className.takeIf { it.isNotBlank() },
                        ).joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    val originLine = listOfNotNull(
                        profile.background.takeIf { it.isNotBlank() },
                        profile.originFeat.takeIf { it.isNotBlank() }?.let { "Feat: $it" },
                        profile.alignment.takeIf { it.isNotBlank() },
                    ).joinToString(" · ")
                    if (originLine.isNotBlank()) {
                        Text(
                            text = originLine,
                            style = MaterialTheme.typography.labelSmall,
                            color = trimColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = if (isDying) {
                        MaterialTheme.colorScheme.errorContainer
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    },
                    border = BorderStroke(
                        1.dp,
                        if (isDying) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                    ),
                ) {
                    Text(
                        text = if (isDying) "0 HP" else "LV ${ccs.campaignLevel}",
                        style = DndTextStyles.statCompact,
                        color = if (isDying) {
                            MaterialTheme.colorScheme.onErrorContainer
                        } else {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        },
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }

            // Center Arched Hero Portrait flanked by 2 + 2 Painted Gear Sockets
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 420.dp),
                    horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(DndDimens.sm),
                    modifier = Modifier.width(72.dp),
                ) {
                    GearSocketTile(slot = gearSlots[0], onClick = { onTapGear(gearSlots[0]) })
                    GearSocketTile(slot = gearSlots[1], onClick = { onTapGear(gearSlots[1]) })
                }

                // Arched Sanctuary Hero Frame
                val archShape = RoundedCornerShape(topStart = 76.dp, topEnd = 76.dp, bottomStart = 12.dp, bottomEnd = 12.dp)
                Surface(
                    shape = archShape,
                    color = DndThemeTokens.extendedColors.alcoveBackdrop,
                    border = BorderStroke(
                        width = 2.dp,
                        color = if (isDying) MaterialTheme.colorScheme.error else trimColor,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(220.dp),
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(id = backdropRes),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            alpha = if (isDark) 0.50f else 0.82f,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(archShape),
                        )
                        Hero25DStageView(
                            species = profile.species,
                            subspecies = profile.subspecies,
                            className = profile.className,
                            appearance = profile.resolvedAvatarAppearance(),
                            zoomMode = zoomMode,
                            isDark = isDark,
                            effectEvent = externalFxEvent ?: lastFxType?.let { it to fxSeq },
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(archShape),
                        )
                        Surface(
                            onClick = { zoomMode = if (zoomMode == "face") "full" else "face" },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.82f),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(6.dp)
                                .size(30.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (zoomMode == "face") Icons.Rounded.ZoomOut else Icons.Rounded.ZoomIn,
                                    contentDescription = "Zoom Hero",
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(DndDimens.sm),
                    modifier = Modifier.width(72.dp),
                ) {
                    GearSocketTile(slot = gearSlots[2], onClick = { onTapGear(gearSlots[2]) })
                    GearSocketTile(slot = gearSlots[3], onClick = { onTapGear(gearSlots[3]) })
                }
                }
            }

            // Tabular HP Bar & Readout
            HpBarAndReadout(
                currentHp = ccs.currentHp,
                maxHp = ccs.maxHp,
                tempHp = ccs.tempHp,
                caption = "DM Synced",
            )

            // Contextual 0 HP — Death Saving Throws Block (Read-only for Player — Owner Lock 1)
            if (ccs.isDyingOrHasDeathSaves) {
                DeathSavingThrowsCard(
                    successes = ccs.deathSaveSuccesses,
                    failures = ccs.deathSaveFailures,
                )
            }

            // AC Pill + Condition Chips
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
                verticalArrangement = Arrangement.spacedBy(DndDimens.sm),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.defaultMinSize(minHeight = DndDimens.minTouchTarget),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = DndDimens.md, vertical = DndDimens.sm),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Image(
                            painter = painterResource(id = crestRes),
                            contentDescription = "Armor Class",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "AC ${profile.baseAc}",
                            style = DndTextStyles.statCompact,
                        )
                    }
                }

                effects.forEach { effect ->
                    val durationText = effect.durationValue?.let { "${it}${effect.durationUnit.first()}" }
                    ConditionChip(
                        name = effect.name,
                        category = effect.effectCategory,
                        durationLabel = durationText,
                        onClick = { onTapEffect(effect) },
                    )
                }
            }
        }
    }
}

@Composable
private fun GearSocketTile(
    slot: GearSlotDisplay,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        color = if (slot.isEmpty) {
            MaterialTheme.colorScheme.surfaceContainerLow
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        },
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(
            width = if (slot.isEmpty) 1.dp else 1.25.dp,
            color = if (slot.isEmpty) {
                MaterialTheme.colorScheme.outlineVariant
            } else {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
            },
        ),
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minWidth = DndDimens.minTouchTarget, minHeight = 82.dp),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Image(
                painter = painterResource(id = slot.iconRes),
                contentDescription = slot.label,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(40.dp),
            )
            Text(
                text = slot.label,
                style = MaterialTheme.typography.labelSmall,
                color = if (slot.isEmpty) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun DeathSavingThrowsCard(
    successes: Int,
    failures: Int,
) {
    Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(DndDimens.md),
            verticalArrangement = Arrangement.spacedBy(DndDimens.sm),
        ) {
            Text(
                text = "0 HP — Death Saving Throws (DM Managed)",
                style = MaterialTheme.typography.labelLarge,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text("SUCCESS $successes/3", style = DndTextStyles.statCompact)
                    repeat(3) { i ->
                        Icon(
                            imageVector = if (i < successes) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = DndThemeTokens.extendedColors.hpHealthy,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text("FAILURE $failures/3", style = DndTextStyles.statCompact)
                    repeat(3) { i ->
                        Icon(
                            imageVector = if (i < failures) Icons.Rounded.Close else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StickyCombatVitalsBar(
    profile: CharacterProfile,
    level: Int,
    currentHp: Int,
    maxHp: Int,
    tempHp: Int,
    ac: Int,
    effectCount: Int,
    visible: () -> Boolean,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)),
        shadowElevation = 6.dp,
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                val isShown = visible()
                alpha = if (isShown) 1f else 0f
                translationY = if (isShown) 0f else -40f
            },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = DndDimens.md, vertical = DndDimens.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
        ) {
            Hero2DAvatarPortrait(
                species = profile.species,
                className = profile.className,
                appearance = profile.resolvedAvatarAppearance(),
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${profile.name} · Lv $level",
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "$currentHp/$maxHp HP" + if (tempHp > 0) " (+$tempHp)" else "",
                    style = DndTextStyles.statCompact,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Text(
                text = "AC $ac · $effectCount FX",
                style = DndTextStyles.statCompact,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OverviewTabSection(
    profile: CharacterProfile,
    ccs: CampaignCharacterState,
    srdFeatures: List<SrdFeature>,
    srdFeats: List<SrdFeat>,
    onOpenTraditionalSheet: () -> Unit,
    onInspectDetail: (Mod03DetailPayload) -> Unit,
) {
    val initBonus = calculateDnd2024InitiativeBonus(profile.dexterity, ccs.campaignLevel, profile.originFeat)
    val initMod = formatSignedModifier(initBonus)
    val hasAlert = profile.originFeat.equals("Alert", ignoreCase = true)
    val profBonus = formatSignedModifier(proficiencyBonusForLevel(ccs.campaignLevel))
    val passivePerception = 10 + calculateDnd2024SkillBonus(
        abilityScore = profile.wisdom,
        level = ccs.campaignLevel,
        isProficient = profile.skillProficiencies.any { it.equals("Perception", ignoreCase = true) },
    )
    val allClassFeatures = remember(srdFeatures, profile.className) {
        srdFeatures.filter { feat ->
            feat.classRef.name.equals(profile.className, ignoreCase = true)
        }.distinctBy { it.index }
            .sortedBy { Dnd2024RulesEngine.parseFeatureLevel(it.level.name) }
    }
    val unlockedClassFeatures = remember(allClassFeatures, ccs.campaignLevel) {
        allClassFeatures.filter { Dnd2024RulesEngine.parseFeatureLevel(it.level.name) <= ccs.campaignLevel }
    }
    val lockedClassFeatures = remember(allClassFeatures, ccs.campaignLevel) {
        allClassFeatures.filter { Dnd2024RulesEngine.parseFeatureLevel(it.level.name) > ccs.campaignLevel }
    }
    var showUpcomingFeatures by rememberSaveable { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(DndDimens.md)) {
        DndSectionHeader("COMBAT READINESS · D&D 2024")
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainer,
            shape = MaterialTheme.shapes.medium,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(DndDimens.md),
                verticalArrangement = Arrangement.spacedBy(DndDimens.md),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    CompactStat(if (hasAlert) "Init (Alert)" else "Initiative", initMod)
                    CompactStat("Speed", "${profile.speedFt} ft")
                    CompactStat("Proficiency", profBonus)
                }
                OrnamentalDivider()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Passive Perception", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("$passivePerception", style = DndTextStyles.statCompact)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Hit Dice", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${ccs.campaignLevel}${profile.hitDice.removePrefix("1")}", style = DndTextStyles.statCompact)
                }
            }
        }

        if (profile.background.isNotBlank() || profile.originFeat.isNotBlank() || profile.languages.isNotEmpty()) {
            DndSectionHeader("ORIGIN & LORE IDENTITY")
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(DndDimens.md), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (profile.background.isNotBlank()) {
                        Text("Origin Background: ${profile.background}", style = DndTextStyles.titleBar)
                        Text(
                            text = Dnd2024RulesEngine.backgroundLoreSummary(profile.background),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (profile.originFeat.isNotBlank()) {
                        val matchedFeat = srdFeats.firstOrNull { feat ->
                            profile.originFeat.contains(feat.name, ignoreCase = true) ||
                                feat.name.contains(profile.originFeat.substringBefore(" ("), ignoreCase = true)
                        }
                        Surface(
                            onClick = {
                                onInspectDetail(
                                    Mod03DetailPayload(
                                        title = profile.originFeat,
                                        badge = "Origin Feat (D&D 2024)",
                                        subtitle = "Granted by ${profile.background.ifBlank { "Origin" }}",
                                        body = matchedFeat?.description?.ifBlank { null }
                                            ?: "Level 1 Origin Feat under D&D 2024 rules.",
                                    ),
                                )
                            },
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = DndDimens.sm, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("Origin Feat: ${profile.originFeat}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                Text("Rules ▸", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                    if (profile.toolProficiencies.isNotEmpty()) {
                        Text(
                            text = "Tools: ${profile.toolProficiencies.joinToString(", ")}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (profile.languages.isNotEmpty()) {
                        Text(
                            text = "Languages: ${profile.languages.joinToString(", ")}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        if (unlockedClassFeatures.isNotEmpty() || lockedClassFeatures.isNotEmpty()) {
            DndSectionHeader("${profile.className.uppercase()} ABILITIES (LV ${ccs.campaignLevel})")
            unlockedClassFeatures.forEach { feature ->
                val lvNum = Dnd2024RulesEngine.parseFeatureLevel(feature.level.name)
                val guide = Dnd2024RulesEngine.gameStyleAbilityGuide(feature.name, feature.description)
                Surface(
                    onClick = {
                        onInspectDetail(
                            Mod03DetailPayload(
                                title = feature.name,
                                badge = "${profile.className} · Lv $lvNum · ${guide.actionTag}",
                                subtitle = "Active Class Ability",
                                body = guide.quickSummary,
                                highlights = guide.highlights,
                                fullRules = guide.fullRules,
                            ),
                        )
                    },
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(DndDimens.md),
                        horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                            modifier = Modifier.size(36.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_gi_sparkles),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(feature.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = CircleShape,
                                ) {
                                    Text(
                                        text = "LV $lvNum · ACTIVE",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.SansSerif),
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    )
                                }
                            }
                            Text(
                                text = guide.quickSummary,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = FontFamily.SansSerif,
                                    lineHeight = 18.sp,
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            if (lockedClassFeatures.isNotEmpty()) {
                OutlinedButton(
                    onClick = { showUpcomingFeatures = !showUpcomingFeatures },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        if (showUpcomingFeatures) {
                            "Hide Upcoming Features"
                        } else {
                            "View Upcoming Features (${lockedClassFeatures.size} Locked)"
                        },
                    )
                }
                if (showUpcomingFeatures) {
                    lockedClassFeatures.take(6).forEach { feature ->
                        val lvNum = Dnd2024RulesEngine.parseFeatureLevel(feature.level.name)
                        val guide = Dnd2024RulesEngine.gameStyleAbilityGuide(feature.name, feature.description)
                        Surface(
                            onClick = {
                                onInspectDetail(
                                    Mod03DetailPayload(
                                        title = feature.name,
                                        badge = "Locked · Requires Level $lvNum",
                                        subtitle = "Unlocks automatically when your DM levels you up to Lv $lvNum",
                                        body = guide.quickSummary,
                                        highlights = guide.highlights,
                                        fullRules = guide.fullRules,
                                    ),
                                )
                            },
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            shape = MaterialTheme.shapes.small,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = DndDimens.md, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = feature.name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = "Lv $lvNum",
                                    style = DndTextStyles.statCompact,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }

        BevelPrimaryButton(
            text = "Open Traditional Sheet",
            onClick = onOpenTraditionalSheet,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StatsTabSection(
    profile: CharacterProfile,
    ccs: CampaignCharacterState,
    srdSkills: List<SrdSkill>,
    srdSpecies: List<SrdSpecies>,
    srdTraits: List<SrdTrait>,
    srdFeats: List<SrdFeat>,
    onInspectDetail: (Mod03DetailPayload) -> Unit,
) {
    val scores = listOf(
        "STR" to profile.strength,
        "DEX" to profile.dexterity,
        "CON" to profile.constitution,
        "INT" to profile.intelligence,
        "WIS" to profile.wisdom,
        "CHA" to profile.charisma,
    )
    Column(verticalArrangement = Arrangement.spacedBy(DndDimens.md)) {
        DndSectionHeader("ABILITY SCORES & SAVING THROWS")
        scores.chunked(3).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
            ) {
                rowItems.forEach { (abbr, score) ->
                    val isSaveProf = profile.savingThrowProficiencies.any { it.equals(abbr, ignoreCase = true) }
                    val saveBonus = calculateDnd2024SkillBonus(score, ccs.campaignLevel, isSaveProf)
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(
                            width = if (isSaveProf) 1.5.dp else 1.dp,
                            color = if (isSaveProf) MaterialTheme.colorScheme.primary.copy(alpha = 0.7f) else MaterialTheme.colorScheme.outlineVariant,
                        ),
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(
                            modifier = Modifier.padding(DndDimens.md),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(abbr, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            Text(formatSignedModifier(abilityModifier(score)), style = DndTextStyles.statValue)
                            Box(
                                modifier = Modifier
                                    .padding(top = 4.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                    .padding(horizontal = 10.dp, vertical = 2.dp),
                            ) {
                                Text("$score", style = DndTextStyles.statCompact, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(
                                text = (if (isSaveProf) "● " else "○ ") + "Save ${formatSignedModifier(saveBonus)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSaveProf) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 4.dp),
                            )
                        }
                    }
                }
            }
        }
        Text(
            text = "Campaign Level ${ccs.campaignLevel} · Proficiency ${formatSignedModifier(proficiencyBonusForLevel(ccs.campaignLevel))}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        // 18 SRD Skills Matrix
        DndSectionHeader("SKILLS (TAP TO INSPECT RULES)")
        if (srdSkills.isNotEmpty()) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(DndDimens.xs)) {
                    srdSkills.forEach { skill ->
                        val abilityAbbr = skill.abilityScore.name.uppercase().take(3)
                        val isProficient = profile.skillProficiencies.any { it.equals(skill.name, ignoreCase = true) }
                        val totalBonus = calculateDnd2024SkillBonus(
                            abilityScore = profile.abilityScoreByAbbr(abilityAbbr),
                            level = ccs.campaignLevel,
                            isProficient = isProficient,
                        )
                        Surface(
                            onClick = {
                                onInspectDetail(
                                    Mod03DetailPayload(
                                        title = skill.name,
                                        badge = "$abilityAbbr Skill",
                                        subtitle = (if (isProficient) "Proficient · " else "Not Proficient · ") + formatSignedModifier(totalBonus),
                                        body = skill.description.ifBlank { "SRD 5.2.1 ability check skill." },
                                    ),
                                )
                            },
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = DndDimens.md, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        text = if (isProficient) "●" else "○",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isProficient) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = "${skill.name} ($abilityAbbr)",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (isProficient) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Text(
                                    text = formatSignedModifier(totalBonus),
                                    style = DndTextStyles.statCompact,
                                    color = if (isProficient) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        } else if (profile.skillProficiencies.isNotEmpty()) {
            Text(
                text = "Proficient Skills: ${profile.skillProficiencies.joinToString(", ")}",
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        // Level-Gated Species Traits & Origin Feat (unlocks as DM levels up the hero!)
        val levelGatedTraits = remember(profile.species, profile.subspecies, srdSpecies, srdTraits) {
            Dnd2024RulesEngine.speciesFeaturesWithLevels(
                speciesName = profile.species,
                subspeciesName = profile.subspecies,
                srdSpecies = srdSpecies,
                srdTraits = srdTraits,
            )
        }
        val originFeatObj = srdFeats.firstOrNull { feat ->
            profile.originFeat.isNotBlank() &&
                (profile.originFeat.contains(feat.name, ignoreCase = true) ||
                    feat.name.contains(profile.originFeat.substringBefore(" ("), ignoreCase = true))
        }
        if (levelGatedTraits.isNotEmpty() || originFeatObj != null) {
            DndSectionHeader("SPECIES FEATURES (BY LEVEL)")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(DndDimens.xs),
                verticalArrangement = Arrangement.spacedBy(DndDimens.xs),
            ) {
                originFeatObj?.let { feat ->
                    FilterChip(
                        selected = true,
                        onClick = {
                            onInspectDetail(
                                Mod03DetailPayload(
                                    title = profile.originFeat.ifBlank { feat.name },
                                    badge = "Origin Feat · Lv 1",
                                    subtitle = profile.background.ifBlank { "Level 1 Origin" },
                                    body = feat.description.ifBlank { "D&D 2024 Origin Feat." },
                                ),
                            )
                        },
                        label = { Text("Feat: ${profile.originFeat}") },
                    )
                }
                levelGatedTraits.forEach { trait ->
                    val unlocked = ccs.campaignLevel >= trait.unlockLevel
                    FilterChip(
                        selected = unlocked,
                        onClick = {
                            onInspectDetail(
                                Mod03DetailPayload(
                                    title = trait.name,
                                    badge = if (unlocked) "${profile.species} · Unlocked (Lv ${trait.unlockLevel})" else "Locked · Requires Lv ${trait.unlockLevel}",
                                    subtitle = profile.subspecies.ifBlank { profile.species },
                                    body = trait.description,
                                ),
                            )
                        },
                        label = {
                            Text(if (unlocked) trait.name else "${trait.name} (Lv ${trait.unlockLevel})")
                        },
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GearTabSection(
    profile: CharacterProfile,
    campaignGrantedGear: List<EquipmentEntry>,
    srdEquipment: List<SrdEquipmentItem>,
    isArchived: Boolean,
    onToggleEquipItem: (EquipmentEntry) -> Unit,
    onUseConsumable: (EquipmentEntry) -> Unit,
    onInspectItem: (EquipmentEntry, SrdEquipmentItem?) -> Unit,
) {
    val allOwnedGear = remember(profile.equipment, campaignGrantedGear) {
        (profile.equipment + campaignGrantedGear).distinctBy { it.name.lowercase().trim() }
    }
    val srdByLowerName = remember(srdEquipment) { srdEquipment.associateBy { it.name.lowercase().trim() } }
    val app = profile.resolvedAvatarAppearance()
    val equippedSet = setOf(
        app.equippedWeaponName.lowercase(),
        app.equippedArmorName.lowercase(),
        app.equippedUtilityName.lowercase(),
        app.equippedAccessoryName.lowercase(),
    ).filter { it.isNotBlank() }.toSet()

    var selectedCategoryName by rememberSaveable { mutableStateOf("ALL") }
    val categorizedGear = remember(allOwnedGear, srdByLowerName) {
        allOwnedGear.map { entry ->
            val matchedSrd = srdByLowerName[entry.name.lowercase().trim()]
            val cat = Dnd2024RulesEngine.categorizeEquipment(entry.name, entry.category, matchedSrd)
            Triple(entry, matchedSrd, cat)
        }
    }
    val visibleGrouped = remember(categorizedGear, selectedCategoryName) {
        val filtered = if (selectedCategoryName == "ALL") {
            categorizedGear
        } else {
            categorizedGear.filter { it.third.name == selectedCategoryName }
        }
        RpgItemCategory.entries.mapNotNull { cat ->
            val items = filtered.filter { it.third == cat }
            if (items.isEmpty()) null else cat to items
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(DndDimens.sm)) {
        DndSectionHeader("INVENTORY (${allOwnedGear.size} ITEMS)")

        if (allOwnedGear.isNotEmpty()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(DndDimens.xs),
                verticalArrangement = Arrangement.spacedBy(DndDimens.xs),
            ) {
                FilterChip(
                    selected = selectedCategoryName == "ALL",
                    onClick = { selectedCategoryName = "ALL" },
                    label = { Text("All (${allOwnedGear.size})") },
                )
                RpgItemCategory.entries.forEach { cat ->
                    val count = categorizedGear.count { it.third == cat }
                    if (count > 0) {
                        FilterChip(
                            selected = selectedCategoryName == cat.name,
                            onClick = { selectedCategoryName = cat.name },
                            label = { Text("${cat.shortLabel} ($count)") },
                        )
                    }
                }
            }
        }

        if (allOwnedGear.isEmpty()) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(DndDimens.md), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Inventory Empty", style = DndTextStyles.titleBar)
                    Text(
                        text = "Equipment is selected during Character Creation or granted by your DM during the campaign.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        } else {
            visibleGrouped.forEach { (category, groupItems) ->
                Text(
                    text = category.label.uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 6.dp),
                )
                groupItems.forEach { (item, matchedSrd, itemCat) ->
                    val isEquipped = item.name.lowercase() in equippedSet
                    val isConsumable = itemCat == RpgItemCategory.CONSUMABLE
                    val iconRes = rpgIconForItem(item.name, item.category)
                    val friendlyHint = Dnd2024RulesEngine.friendlyItemExplanation(item.name)
                    val inlineSpec = buildList {
                        matchedSrd?.damage?.let { add("${it.damageDice} ${it.damageType.name}") }
                        matchedSrd?.armorClass?.let { acSpec ->
                            val suffix = when {
                                !acSpec.dexBonus -> ""
                                acSpec.maxBonus != null -> " + DEX (max ${acSpec.maxBonus})"
                                else -> " + DEX"
                            }
                            add("AC ${acSpec.base}$suffix")
                        }
                        if (isEmpty() && friendlyHint.isNotBlank()) add(friendlyHint)
                        else if (isEmpty() && item.notes.isNotBlank()) add(item.notes)
                    }.joinToString(" · ")

                    Surface(
                        onClick = { onInspectItem(item, matchedSrd) },
                        color = if (isEquipped) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.32f) else MaterialTheme.colorScheme.surfaceContainer,
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(
                            width = if (isEquipped) 1.5.dp else 1.dp,
                            color = if (isEquipped) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = DndDimens.minTouchTarget),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = DndDimens.md, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Image(
                                painter = painterResource(id = iconRes),
                                contentDescription = item.name,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(36.dp),
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = if (isConsumable) item.name else "${item.name} ×${item.quantity}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    if (isConsumable) {
                                        Surface(
                                            color = MaterialTheme.colorScheme.tertiaryContainer,
                                            shape = CircleShape,
                                        ) {
                                            Text(
                                                text = "${item.quantity} left",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                            )
                                        }
                                    }
                                }
                                if (inlineSpec.isNotBlank()) {
                                    Text(
                                        text = inlineSpec,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                            if (!isArchived) {
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    if (isConsumable) {
                                        Surface(
                                            onClick = { onUseConsumable(item) },
                                            color = MaterialTheme.colorScheme.primary,
                                            contentColor = MaterialTheme.colorScheme.onPrimary,
                                            shape = MaterialTheme.shapes.small,
                                        ) {
                                            Text(
                                                text = "Use",
                                                style = MaterialTheme.typography.labelMedium,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                            )
                                        }
                                    }
                                    OutlinedButton(
                                        onClick = { onToggleEquipItem(item) },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    ) {
                                        Text(
                                            text = if (isEquipped) "Unequip" else "Equip",
                                            style = MaterialTheme.typography.labelMedium,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun buildGearDetailPayload(
    heroName: String,
    item: EquipmentEntry,
    srdItem: SrdEquipmentItem?,
): Mod03DetailPayload {
    if (srdItem == null) {
        return Mod03DetailPayload(
            title = item.name,
            badge = item.category,
            subtitle = "Qty ×${item.quantity}",
            body = item.notes.ifBlank { "Basic inventory item tracked with $heroName." },
        )
    }
    val subtitleParts = buildList {
        add("Qty ×${item.quantity}")
        srdItem.cost?.let { add("${it.quantity} ${it.unit}") }
        srdItem.weight?.let { add("$it lb") }
    }
    val specLines = buildList {
        srdItem.damage?.let { add("Damage: ${it.damageDice} ${it.damageType.name}") }
        srdItem.mastery?.let { add("Weapon Mastery: ${it.name}") }
        if (srdItem.properties.isNotEmpty()) {
            add("Properties: ${srdItem.properties.joinToString(", ") { it.name }}")
        }
        srdItem.armorClass?.let { acSpec ->
            val mod = when {
                !acSpec.dexBonus -> "No DEX modifier"
                acSpec.maxBonus != null -> "+ DEX mod (max ${acSpec.maxBonus})"
                else -> "+ DEX mod"
            }
            add("Armor Class: ${acSpec.base} $mod")
        }
        if (srdItem.description.isNotBlank()) add("\n${srdItem.description}")
        if (item.notes.isNotBlank() && isEmpty()) add(item.notes)
    }
    return Mod03DetailPayload(
        title = srdItem.name,
        badge = srdItem.equipmentCategories.firstOrNull()?.name ?: item.category,
        subtitle = subtitleParts.joinToString(" · "),
        body = specLines.joinToString("\n").ifBlank { "Standard SRD 5.2.1 equipment carried by $heroName." },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SpellsTabSection(
    profile: CharacterProfile,
    ccs: CampaignCharacterState,
    campaignGrantedSpells: List<String>,
    srdSpells: List<SrdSpell>,
    srdLevels: List<SrdLevelEntry>,
    onInspectDetail: (Mod03DetailPayload) -> Unit,
) {
    val allOwnedSpells = remember(profile.preparedSpells, campaignGrantedSpells) {
        (profile.preparedSpells + campaignGrantedSpells).distinctBy { it.lowercase().trim() }
    }
    val spellAbility = profile.spellcastingAbility.ifBlank {
        Dnd2024RulesEngine.spellcastingAbilityForClass(profile.className)
    }
    val levelEntry = remember(srdLevels, profile.className, ccs.campaignLevel) {
        srdLevels.firstOrNull { entry ->
            entry.classRef.name.equals(profile.className, ignoreCase = true) && entry.level == ccs.campaignLevel
        }
    }
    val spellcasting = levelEntry?.spellcasting
    val srdByLower = remember(srdSpells) { srdSpells.associateBy { it.name.lowercase().trim() } }

    Column(verticalArrangement = Arrangement.spacedBy(DndDimens.md)) {
        DndSectionHeader("SPELLBOOK (${allOwnedSpells.size} SPELLS)")

        if (spellAbility.isNotBlank() || spellcasting != null) {
            val abilityScore = profile.abilityScoreByAbbr(spellAbility.ifBlank { "INT" })
            val saveDc = calculateDnd2024SpellSaveDc(abilityScore, ccs.campaignLevel)
            val atkBonus = formatSignedModifier(calculateDnd2024SpellAttackBonus(abilityScore, ccs.campaignLevel))
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(DndDimens.md), verticalArrangement = Arrangement.spacedBy(DndDimens.sm)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        CompactStat("Casting Stat", spellAbility.ifBlank { "—" })
                        CompactStat("Spell Save DC", "$saveDc")
                        CompactStat("Spell Attack", atkBonus)
                    }
                    if (spellcasting != null) {
                        OrnamentalDivider()
                        val slotPairs = listOf(
                            1 to spellcasting.level1,
                            2 to spellcasting.level2,
                            3 to spellcasting.level3,
                            4 to spellcasting.level4,
                            5 to spellcasting.level5,
                            6 to spellcasting.level6,
                            7 to spellcasting.level7,
                            8 to spellcasting.level8,
                            9 to spellcasting.level9,
                        ).filter { it.second > 0 }
                        if (slotPairs.isNotEmpty()) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                slotPairs.forEach { (lv, slots) ->
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        shape = MaterialTheme.shapes.small,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    ) {
                                        Text(
                                            text = "Lv $lv: $slots slots",
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (allOwnedSpells.isEmpty()) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(DndDimens.md), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("No Spells Learned Yet", style = DndTextStyles.titleBar)
                    Text(
                        text = "Spells are chosen during Character Creation or granted by your DM during the campaign.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        } else {
            allOwnedSpells.forEach { spellName ->
                val spell = srdByLower[spellName.lowercase().trim()]
                Surface(
                    onClick = {
                        if (spell != null) {
                            val levelBadge = if (spell.level == 0) "Cantrip" else "Level ${spell.level}"
                            val tags = listOfNotNull(
                                spell.castingTime.takeIf { it.isNotBlank() },
                                spell.range.takeIf { it.isNotBlank() },
                                spell.components.joinToString(", ").takeIf { it.isNotBlank() },
                                if (spell.concentration) "Concentration" else null,
                                if (spell.ritual) "Ritual" else null,
                            ).joinToString(" · ")
                            val fullBody = buildString {
                                if (spell.duration.isNotBlank()) append("Duration: ${spell.duration}\n")
                                spell.material?.let { append("Materials: $it\n") }
                                if (isNotEmpty()) append("\n")
                                append(spell.description)
                                spell.higherLevel?.let { append("\n\nHigher Levels: $it") }
                            }
                            onInspectDetail(
                                Mod03DetailPayload(
                                    title = spell.name,
                                    badge = "$levelBadge · ${spell.school.name}",
                                    subtitle = tags,
                                    body = fullBody.ifBlank { "SRD 5.2.1 spell entry." },
                                ),
                            )
                        } else {
                            onInspectDetail(
                                Mod03DetailPayload(
                                    title = spellName,
                                    badge = "Known Spell",
                                    subtitle = profile.className,
                                    body = "Spell yang dimiliki oleh ${profile.name}.",
                                ),
                            )
                        }
                    },
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = MaterialTheme.shapes.small,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = DndDimens.md, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                            modifier = Modifier.size(34.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_gi_spell_book),
                                    contentDescription = spellName,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(spell?.name ?: spellName, style = MaterialTheme.typography.bodyMedium)
                            if (spell != null) {
                                Text(
                                    text = listOfNotNull(
                                        spell.school.name.takeIf { it.isNotBlank() },
                                        spell.castingTime.takeIf { it.isNotBlank() },
                                        if (spell.concentration) "Conc." else null,
                                    ).joinToString(" · "),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        Text(
                            text = when {
                                spell == null -> "Spell"
                                spell.level == 0 -> "Cantrip"
                                else -> "Lv ${spell.level}"
                            },
                            style = DndTextStyles.statCompact,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PrivateNotesTabSection(
    draft: String,
    saveStatus: NoteSaveStatus,
    errorText: String?,
    onDraftChanged: (String) -> Unit,
    onSave: () -> Unit,
) {
    val isDark = DndThemeTokens.isDark
    val sealRes = if (isDark) R.drawable.ui_seal_wax_private_dark else R.drawable.ui_seal_wax_private_vellum

    OrnamentalCard(
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        borderColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.65f),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(DndDimens.md),
            verticalArrangement = Arrangement.spacedBy(DndDimens.md),
        ) {
            // Decision 103 explicit privacy badge with Wax Seal
            Surface(
                color = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(DndDimens.md),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
                ) {
                    Image(
                        painter = painterResource(id = sealRes),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(24.dp),
                    )
                    Text(
                        text = "Private — Only visible to you, not even the DM.",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }

            OutlinedTextField(
                value = draft,
                onValueChange = onDraftChanged,
                label = { Text("Personal Campaign Notes") },
                placeholder = { Text("Write secret observations, NPC clues, or personal reminders...") },
                minLines = 5,
                modifier = Modifier.fillMaxWidth(),
            )

            if (errorText != null) {
                StatusFeedbackBanner(
                    severity = BannerSeverity.ERROR,
                    message = errorText,
                    actionLabel = "Retry Save",
                    onAction = onSave,
                )
            }

            BevelPrimaryButton(
                text = when (saveStatus) {
                    NoteSaveStatus.SAVED -> "Saved"
                    NoteSaveStatus.UNSAVED -> "Save Private Notes"
                    NoteSaveStatus.SAVING -> "Saving..."
                    NoteSaveStatus.FAILED -> "Retry Save"
                },
                onClick = onSave,
                enabled = saveStatus != NoteSaveStatus.SAVED,
                loading = saveStatus == NoteSaveStatus.SAVING,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun CompactStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = DndTextStyles.statValue, color = MaterialTheme.colorScheme.onSurface)
    }
}
