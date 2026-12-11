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
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.dndcompanion.core.data.rules.Dnd2024KitCatalog
import com.dndcompanion.core.data.rules.Dnd2024RulesEngine
import com.dndcompanion.core.data.rules.KitCodexEntry
import com.dndcompanion.core.data.rules.KitKind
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
import com.dndcompanion.core.designsystem.DndCoinAdjustDialog
import com.dndcompanion.core.designsystem.DndCoinInlinePill
import com.dndcompanion.core.designsystem.DndCoinPouchCard
import com.dndcompanion.core.designsystem.DndDimens
import com.dndcompanion.core.designsystem.DndKitInspectorDialog
import com.dndcompanion.core.designsystem.DndRpgSectionHeader
import com.dndcompanion.core.designsystem.DndRpgTabSpec
import com.dndcompanion.core.designsystem.DndRpgTabStrip
import com.dndcompanion.core.designsystem.DndSecondaryFantasyPanel
import com.dndcompanion.core.designsystem.DndSectionHeader
import com.dndcompanion.core.designsystem.DndTextStyles
import com.dndcompanion.core.designsystem.DndThemeTokens
import com.dndcompanion.core.designsystem.Hero25DStageView
import com.dndcompanion.core.designsystem.Hero2DAvatarPortrait
import com.dndcompanion.core.designsystem.HpBarAndReadout
import com.dndcompanion.core.designsystem.OrnamentalCard
import com.dndcompanion.core.designsystem.OrnamentalDivider
import com.dndcompanion.core.designsystem.StatusFeedbackBanner
import com.dndcompanion.core.designsystem.V4HybridEquipmentIcon
import com.dndcompanion.core.model.CampaignCharacterState
import com.dndcompanion.core.model.CharacterProfile
import com.dndcompanion.core.model.EquipmentEntry
import com.dndcompanion.core.model.PrivateJournalCodec
import com.dndcompanion.core.model.PrivateNoteCategory
import com.dndcompanion.core.model.PrivateNoteEntry
import com.dndcompanion.core.model.PrivateNoteRevision
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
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
    val equipmentLookup: String = "",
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
            equipmentLookup = if (hasMainHand) app.weaponId.ifBlank { mainWeaponName } else "",
        ),
        GearSlotDisplay(
            slotKey = "offHand",
            label = if (hasOffHand) app.equippedUtilityName else "Sub Weapon",
            slotKind = "Sub Weapon / Off-Hand",
            iconRes = if (hasOffHand) rpgIconForItem(app.equippedUtilityName, "Shield") else R.drawable.ic_rpg_slot_empty,
            isEmpty = !hasOffHand,
            equipmentLookup = if (hasOffHand) app.equippedUtilityName else "",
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
            equipmentLookup = if (hasAccessory) app.equippedAccessoryName else "",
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
    onUpdateCoinPouch: (com.dndcompanion.core.model.CoinPouch) -> Unit = {},
    onSubmitCoinRequest: (com.dndcompanion.core.model.CoinType, Int, String) -> Unit = { _, _, _ -> },
    onCancelCoinRequest: (String) -> Unit = {},
    onUnpackPack: (EquipmentEntry, KitCodexEntry) -> Unit = { _, _ -> },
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
    var inspectedKitPair by remember { mutableStateOf<Pair<EquipmentEntry, KitCodexEntry>?>(null) }
    var showCoinDialog by rememberSaveable { mutableStateOf(false) }

    val isDark = DndThemeTokens.isDark
    val soundManager = LocalDndSoundManager.current
    val heroArtRes = SrdArtMapper.heroStageDrawable(
        presetId = profile.avatarPresetId,
        speciesFallback = profile.species,
        classFallback = profile.className,
        isDark = isDark,
    )

    val gearSlots = remember(profile.visibleEquipment, profile.className, profile.avatarAppearance) {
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
            isArchived = state.isArchived,
            onOpenCoins = { showCoinDialog = true },
            onTapGear = { slot ->
                if (slot.isEmpty) {
                    selectedTab = 2
                } else {
                    val ownedMatch = (profile.visibleEquipment + ccs.visibleInventory).firstOrNull {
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
                DndRpgTabSpec("Hero", R.drawable.ic_gi_hooded_figure),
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
                coinPouch = ccs.coinPouch,
                pendingCoinRequests = ccs.pendingCoinRequests,
                campaignGrantedGear = ccs.visibleInventory.filterNot { it.category.equals("Spell", ignoreCase = true) },
                srdEquipment = state.srdEquipment,
                isArchived = state.isArchived,
                onOpenCoinDialog = { showCoinDialog = true },
                onCancelCoinRequest = onCancelCoinRequest,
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
                    val kitMatch = Dnd2024KitCatalog.find(item.name, item.category)
                    if (kitMatch != null) {
                        inspectedKitPair = item to kitMatch
                    } else {
                        mod03Payload = buildGearDetailPayload(profile.name, item, srdItem)
                    }
                },
            )

            3 -> SpellsTabSection(
                profile = profile,
                ccs = ccs,
                campaignGrantedSpells = ccs.visibleInventory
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

    inspectedKitPair?.let { (kitItem, kitCodex) ->
        DndKitInspectorDialog(
            kit = kitCodex,
            item = kitItem,
            profile = profile,
            level = ccs.campaignLevel,
            allowCampaignActions = !state.isArchived,
            onDismiss = { inspectedKitPair = null },
            onUseHealersKit = if (kitCodex.kind == KitKind.HEALERS_KIT) {
                { onUseConsumable(kitItem) }
            } else {
                null
            },
            onUnpackPack = if (kitCodex.kind == KitKind.ADVENTURING_PACK) {
                { onUnpackPack(kitItem, kitCodex) }
            } else {
                null
            },
        )
    }

    if (showCoinDialog) {
        DndCoinAdjustDialog(
            heroName = profile.name,
            currentPouch = ccs.coinPouch,
            isDmMode = false,
            requireDmApprovalForReceive = true,
            isSaving = state.isSubmittingAction,
            onDismiss = { showCoinDialog = false },
            onConfirm = { updated ->
                onUpdateCoinPouch(updated)
                showCoinDialog = false
            },
            onSubmitCoinRequest = { coinType, amount, note ->
                onSubmitCoinRequest(coinType, amount, note)
                showCoinDialog = false
            },
        )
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
    isArchived: Boolean = false,
    onOpenCoins: () -> Unit = {},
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
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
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
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        )
                    }
                    DndCoinInlinePill(
                        pouch = ccs.coinPouch,
                        pendingCount = ccs.pendingCoinRequests.size,
                        onClick = if (!isArchived) onOpenCoins else null,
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
            if (!slot.isEmpty && slot.equipmentLookup.isNotBlank()) {
                V4HybridEquipmentIcon(
                    weaponIdOrName = slot.equipmentLookup,
                    modifier = Modifier.size(40.dp),
                    fallback = {
                        Image(
                            painter = painterResource(id = slot.iconRes),
                            contentDescription = slot.label,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(40.dp),
                        )
                    },
                )
            } else {
                Image(
                    painter = painterResource(id = slot.iconRes),
                    contentDescription = slot.label,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(40.dp),
                )
            }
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

    val isDark = DndThemeTokens.isDark
    val panelShape = RoundedCornerShape(16.dp)
    val secondaryBorderBrush = Brush.verticalGradient(
        if (isDark) {
            listOf(
                MaterialTheme.colorScheme.primary.copy(alpha = 0.42f),
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f),
                Color(0xFF0A0908).copy(alpha = 0.85f),
            )
        } else {
            listOf(
                Color(0xFFD6B36A).copy(alpha = 0.72f),
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.85f),
                Color(0xFF9C7B3C).copy(alpha = 0.48f),
            )
        },
    )

    Column(verticalArrangement = Arrangement.spacedBy(22.dp)) {
        // 1. COMBAT READINESS — Tactical RPG Stat Grid
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            DndRpgSectionHeader(
                title = "COMBAT READINESS",
                trailing = {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Text(
                            text = "D&D 2024",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                    }
                },
            )
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = panelShape,
                border = BorderStroke(1.dp, secondaryBorderBrush),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        CombatReadinessStatTile(
                            iconRes = R.drawable.ic_gi_lightning_trio,
                            label = if (hasAlert) "INIT (ALERT)" else "INITIATIVE",
                            value = initMod,
                            accent = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f),
                        )
                        CombatReadinessStatTile(
                            iconRes = R.drawable.ic_gi_boots,
                            label = "SPEED",
                            value = "${profile.speedFt} ft",
                            accent = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.weight(1f),
                        )
                        CombatReadinessStatTile(
                            iconRes = R.drawable.ic_gi_laurel_crown,
                            label = "PROFICIENCY",
                            value = profBonus,
                            accent = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color.Transparent,
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.32f),
                                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.32f),
                                        Color.Transparent,
                                    ),
                                ),
                            ),
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        CombatSecondaryStatCell(
                            iconRes = R.drawable.ic_gi_eye_target,
                            label = "Passive Perc.",
                            value = "$passivePerception",
                            modifier = Modifier.weight(1f),
                        )
                        CombatSecondaryStatCell(
                            iconRes = R.drawable.ic_gi_heart_beats,
                            label = "Hit Dice",
                            value = "${ccs.campaignLevel}${profile.hitDice.removePrefix("1")}",
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        // 2. ORIGIN & LORE IDENTITY
        if (profile.background.isNotBlank() || profile.originFeat.isNotBlank() || profile.languages.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                DndRpgSectionHeader(title = "ORIGIN & LORE IDENTITY")
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = panelShape,
                    border = BorderStroke(1.dp, secondaryBorderBrush),
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        if (profile.background.isNotBlank()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (isDark) 0.45f else 0.65f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                                    modifier = Modifier.size(38.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.ic_gi_scroll_unfurled),
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "ORIGIN BACKGROUND",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 9.5.sp,
                                            letterSpacing = 0.8.sp,
                                        ),
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    Text(
                                        text = profile.background,
                                        style = DndTextStyles.titleBar,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                            Text(
                                text = Dnd2024RulesEngine.backgroundLoreSummary(profile.background),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = FontFamily.SansSerif,
                                    lineHeight = 18.sp,
                                ),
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
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (isDark) 0.42f else 0.58f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.42f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_gi_diamonds),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = "Origin Feat: ${profile.originFeat}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "Rules ›",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }
                        }

                        if (profile.languages.isNotEmpty() || profile.toolProficiencies.isNotEmpty()) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                profile.languages.forEach { lang ->
                                    OriginMetaChip(
                                        iconRes = R.drawable.ic_gi_open_book,
                                        label = lang,
                                    )
                                }
                                profile.toolProficiencies.forEach { tool ->
                                    OriginMetaChip(
                                        iconRes = R.drawable.ic_gi_anvil,
                                        label = tool,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. CLASS ABILITIES & PROGRESSION
        if (unlockedClassFeatures.isNotEmpty() || lockedClassFeatures.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                DndRpgSectionHeader(
                    title = "${profile.className.uppercase()} ABILITIES",
                    trailing = {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (isDark) 0.55f else 0.75f),
                            shape = CircleShape,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                        ) {
                            Text(
                                text = "LV ${ccs.campaignLevel}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                    },
                )
                unlockedClassFeatures.forEach { feature ->
                    val lvNum = Dnd2024RulesEngine.parseFeatureLevel(feature.level.name)
                    val guide = Dnd2024RulesEngine.gameStyleAbilityGuide(feature.name, feature.description)
                    val abilityIconRes = resolveClassAbilityIconRes(feature.name)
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
                        shape = panelShape,
                        border = BorderStroke(1.dp, secondaryBorderBrush),
                        shadowElevation = 2.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .height(38.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.82f)),
                            )
                            Surface(
                                shape = RoundedCornerShape(11.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (isDark) 0.45f else 0.65f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.48f)),
                                modifier = Modifier.size(40.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        painter = painterResource(id = abilityIconRes),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(21.dp),
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = feature.name,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false),
                                    )
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        shape = CircleShape,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                                    ) {
                                        Text(
                                            text = "LV $lvNum",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = FontFamily.SansSerif,
                                                fontSize = 9.5.sp,
                                                fontWeight = FontWeight.Bold,
                                            ),
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                                        )
                                    }
                                    if (guide.actionTag.isNotBlank()) {
                                        Surface(
                                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                                            shape = CircleShape,
                                        ) {
                                            Text(
                                                text = guide.actionTag,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = FontFamily.SansSerif,
                                                    fontSize = 9.5.sp,
                                                ),
                                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                                                maxLines = 1,
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = guide.quickSummary,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = FontFamily.SansSerif,
                                        lineHeight = 17.sp,
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Text(
                                text = "›",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            )
                        }
                    }
                }

                if (lockedClassFeatures.isNotEmpty()) {
                    Surface(
                        onClick = { showUpcomingFeatures = !showUpcomingFeatures },
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_gi_padlock),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = if (showUpcomingFeatures) {
                                    "Hide Upcoming Features"
                                } else {
                                    "Upcoming Class Features"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                shape = CircleShape,
                            ) {
                                Text(
                                    text = "${lockedClassFeatures.size} Locked",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                )
                            }
                            Text(
                                text = if (showUpcomingFeatures) "▴" else "▾",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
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
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = feature.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = "Lv $lvNum ›",
                                        style = DndTextStyles.statCompact,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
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

@Composable
private fun CombatReadinessStatTile(
    @DrawableRes iconRes: Int,
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    val isDark = DndThemeTokens.isDark
    Surface(
        color = if (isDark) Color(0xFF14110F) else MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.85f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = if (isDark) 0.28f else 0.32f)),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = value,
                style = DndTextStyles.statValue.copy(fontSize = 19.sp, fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.5.sp,
                    letterSpacing = 0.5.sp,
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun CombatSecondaryStatCell(
    @DrawableRes iconRes: Int,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    val isDark = DndThemeTokens.isDark
    Surface(
        color = if (isDark) Color(0xFF181512) else MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = value,
                style = DndTextStyles.statCompact.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun OriginMetaChip(
    @DrawableRes iconRes: Int,
    label: String,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.78f),
        shape = CircleShape,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(12.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
        }
    }
}

@DrawableRes
private fun resolveClassAbilityIconRes(featureName: String): Int {
    val lower = featureName.lowercase()
    return when {
        "pact" in lower || "spell" in lower || "cantrip" in lower || "ritual" in lower -> R.drawable.ic_gi_spell_book
        "eldritch" in lower || "arcane" in lower || "magic" in lower || "metamagic" in lower -> R.drawable.ic_gi_magic_swirl
        "rage" in lower || "strike" in lower || "attack" in lower || "smite" in lower || "fighting" in lower || "sneak" in lower -> R.drawable.ic_gi_crossed_swords
        "armor" in lower || "defense" in lower || "shield" in lower || "ward" in lower -> R.drawable.ic_gi_magic_shield
        "heal" in lower || "lay on hands" in lower || "second wind" in lower || "recovery" in lower -> R.drawable.ic_gi_health_potion
        "wild" in lower || "nature" in lower || "druid" in lower -> R.drawable.ic_gi_oak_leaf
        "channel" in lower || "divine" in lower || "oath" in lower -> R.drawable.ic_gi_hand_of_god
        "ki" in lower || "focus" in lower || "martial" in lower -> R.drawable.ic_gi_fist
        "bardic" in lower || "inspiration" in lower -> R.drawable.ic_gi_laurel_crown
        else -> R.drawable.ic_gi_sparkles
    }
}

@Composable
private fun secondaryFantasyBorderBrush(
    accent: Color = MaterialTheme.colorScheme.primary,
): Brush {
    val isDark = DndThemeTokens.isDark
    return Brush.verticalGradient(
        if (isDark) {
            listOf(
                accent.copy(alpha = 0.42f),
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f),
                Color(0xFF0A0908).copy(alpha = 0.85f),
            )
        } else {
            listOf(
                Color(0xFFD6B36A).copy(alpha = 0.72f),
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.85f),
                Color(0xFF9C7B3C).copy(alpha = 0.48f),
            )
        },
    )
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
    val isDark = DndThemeTokens.isDark
    val panelShape = RoundedCornerShape(16.dp)
    val panelBorder = secondaryFantasyBorderBrush()
    val scores = listOf(
        "STR" to profile.strength,
        "DEX" to profile.dexterity,
        "CON" to profile.constitution,
        "INT" to profile.intelligence,
        "WIS" to profile.wisdom,
        "CHA" to profile.charisma,
    )
    Column(verticalArrangement = Arrangement.spacedBy(22.dp)) {
        // 1. ABILITY SCORES & SAVING THROWS
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            DndRpgSectionHeader(
                title = "ABILITY SCORES & SAVES",
                trailing = {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Text(
                            text = "LV ${ccs.campaignLevel} · PROF ${formatSignedModifier(proficiencyBonusForLevel(ccs.campaignLevel))}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                    }
                },
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                scores.chunked(3).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        rowItems.forEach { (abbr, score) ->
                            val isSaveProf = profile.savingThrowProficiencies.any { it.equals(abbr, ignoreCase = true) }
                            val saveBonus = calculateDnd2024SkillBonus(score, ccs.campaignLevel, isSaveProf)
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(
                                    width = if (isSaveProf) 1.35.dp else 1.dp,
                                    brush = if (isSaveProf) {
                                        Brush.verticalGradient(
                                            listOf(
                                                MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                                                MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                                            ),
                                        )
                                    } else {
                                        panelBorder
                                    },
                                ),
                                shadowElevation = 2.dp,
                                modifier = Modifier.weight(1f),
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(
                                        text = abbr,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.8.sp,
                                        ),
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    Text(
                                        text = formatSignedModifier(abilityModifier(score)),
                                        style = DndTextStyles.statValue.copy(fontSize = 22.sp, fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Surface(
                                        color = if (isDark) Color(0xFF14110F) else MaterialTheme.colorScheme.surfaceContainerHigh,
                                        shape = CircleShape,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
                                    ) {
                                        Text(
                                            text = "$score",
                                            style = DndTextStyles.statCompact.copy(fontSize = 11.sp),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 1.dp),
                                        )
                                    }
                                    Surface(
                                        color = if (isSaveProf) {
                                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (isDark) 0.5f else 0.75f)
                                        } else {
                                            Color.Transparent
                                        },
                                        shape = CircleShape,
                                    ) {
                                        Text(
                                            text = (if (isSaveProf) "● " else "○ ") + "Save ${formatSignedModifier(saveBonus)}",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 10.sp,
                                                fontWeight = if (isSaveProf) FontWeight.SemiBold else FontWeight.Normal,
                                            ),
                                            color = if (isSaveProf) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. 18 SRD SKILLS MATRIX
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            DndRpgSectionHeader(
                title = "SKILLS",
                trailing = {
                    Text(
                        text = "Tap for rules",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
            )
            if (srdSkills.isNotEmpty()) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = panelShape,
                    border = BorderStroke(1.dp, panelBorder),
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        srdSkills.forEachIndexed { index, skill ->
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
                                color = if (isProficient) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (isDark) 0.16f else 0.24f)
                                } else {
                                    Color.Transparent
                                },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 9.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = if (isProficient) "●" else "○",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isProficient) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                                    )
                                    Text(
                                        text = skill.name,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = if (isProficient) FontWeight.SemiBold else FontWeight.Normal,
                                        ),
                                        color = if (isProficient) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        shape = RoundedCornerShape(6.dp),
                                    ) {
                                        Text(
                                            text = abilityAbbr,
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        )
                                    }
                                    Text(
                                        text = formatSignedModifier(totalBonus),
                                        style = DndTextStyles.statCompact.copy(
                                            fontWeight = if (isProficient) FontWeight.Bold else FontWeight.Medium,
                                        ),
                                        color = if (isProficient) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.widthIn(min = 28.dp),
                                    )
                                    Text(
                                        text = "›",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                                    )
                                }
                            }
                            if (index < srdSkills.lastIndex) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp)
                                        .height(1.dp)
                                        .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                                )
                            }
                        }
                    }
                }
            } else if (profile.skillProficiencies.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    profile.skillProficiencies.forEach { skillName ->
                        OriginMetaChip(
                            iconRes = R.drawable.ic_gi_dice_twenty_faces_twenty,
                            label = skillName,
                        )
                    }
                }
            }
        }

        // 3. LEVEL-GATED SPECIES TRAITS & ORIGIN FEAT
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
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                DndRpgSectionHeader(
                    title = "SPECIES TRAITS & FEATS",
                    trailing = {
                        Text(
                            text = profile.species,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    },
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    originFeatObj?.let { feat ->
                        Surface(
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
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (isDark) 0.45f else 0.7f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_gi_diamonds),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = "Feat: ${profile.originFeat}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                            }
                        }
                    }
                    levelGatedTraits.forEach { trait ->
                        val unlocked = ccs.campaignLevel >= trait.unlockLevel
                        Surface(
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
                            color = if (unlocked) {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLow
                            },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(
                                1.dp,
                                if (unlocked) MaterialTheme.colorScheme.primary.copy(alpha = 0.42f) else MaterialTheme.colorScheme.outlineVariant,
                            ),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    painter = painterResource(id = if (unlocked) R.drawable.ic_gi_sparkles else R.drawable.ic_gi_padlock),
                                    contentDescription = null,
                                    tint = if (unlocked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(13.dp),
                                )
                                Text(
                                    text = if (unlocked) trait.name else "${trait.name} · Lv ${trait.unlockLevel}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (unlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GearTabSection(
    profile: CharacterProfile,
    coinPouch: com.dndcompanion.core.model.CoinPouch,
    pendingCoinRequests: List<com.dndcompanion.core.model.CoinRequest>,
    campaignGrantedGear: List<EquipmentEntry>,
    srdEquipment: List<SrdEquipmentItem>,
    isArchived: Boolean,
    onOpenCoinDialog: () -> Unit,
    onCancelCoinRequest: (String) -> Unit,
    onToggleEquipItem: (EquipmentEntry) -> Unit,
    onUseConsumable: (EquipmentEntry) -> Unit,
    onInspectItem: (EquipmentEntry, SrdEquipmentItem?) -> Unit,
) {
    val isDark = DndThemeTokens.isDark
    val panelBorder = secondaryFantasyBorderBrush()
    val allOwnedGear = remember(profile.visibleEquipment, campaignGrantedGear) {
        (profile.visibleEquipment + campaignGrantedGear).distinctBy { it.name.lowercase().trim() }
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

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Campaign Coin Pouch (Live Sync with DM & Isolated per Campaign)
        DndCoinPouchCard(
            pouch = coinPouch,
            title = "Campaign Coin Pouch",
            subtitle = if (isArchived) "Archived campaign balance" else "Spend freely · Adding coins requires DM approval",
            actionLabel = "Manage",
            editable = !isArchived,
            pendingRequests = pendingCoinRequests,
            onCancelRequest = onCancelCoinRequest,
            onOpenEditor = onOpenCoinDialog,
        )

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            DndRpgSectionHeader(
                title = "INVENTORY",
                trailing = {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Text(
                            text = "${allOwnedGear.size} ITEMS",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                    }
                },
            )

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
        }

        if (allOwnedGear.isEmpty()) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, panelBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.size(40.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_gi_knapsack),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("Inventory Empty", style = DndTextStyles.titleBar)
                        Text(
                            text = "Equipment is selected during Character Creation or granted by your DM during the campaign.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        } else {
            visibleGrouped.forEach { (category, groupItems) ->
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = category.label.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp,
                            ),
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(1.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f),
                                            Color.Transparent,
                                        ),
                                    ),
                                ),
                        )
                        Text(
                            text = "${groupItems.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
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
                            color = if (isEquipped) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (isDark) 0.24f else 0.34f)
                            } else {
                                MaterialTheme.colorScheme.surfaceContainer
                            },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                width = if (isEquipped) 1.35.dp else 1.dp,
                                brush = if (isEquipped) {
                                    Brush.verticalGradient(
                                        listOf(
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.9f),
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                                        ),
                                    )
                                } else {
                                    panelBorder
                                },
                            ),
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = DndDimens.minTouchTarget),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(11.dp),
                                    color = if (isDark) Color(0xFF14110F) else MaterialTheme.colorScheme.surfaceContainerHigh,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isEquipped) MaterialTheme.colorScheme.primary.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outlineVariant,
                                    ),
                                    modifier = Modifier.size(42.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(5.dp)) {
                                        V4HybridEquipmentIcon(
                                            weaponIdOrName = item.name,
                                            modifier = Modifier.fillMaxSize(),
                                            fallback = {
                                                Image(
                                                    painter = painterResource(id = iconRes),
                                                    contentDescription = item.name,
                                                    contentScale = ContentScale.Fit,
                                                    modifier = Modifier.fillMaxSize(),
                                                )
                                            },
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Text(
                                            text = if (isConsumable) item.name else "${item.name} ×${item.quantity}",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false),
                                        )
                                        if (isConsumable) {
                                            Surface(
                                                color = MaterialTheme.colorScheme.tertiaryContainer,
                                                shape = CircleShape,
                                            ) {
                                                Text(
                                                    text = "${item.quantity} left",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.dp),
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
                                    val kitMatch = Dnd2024KitCatalog.find(item.name, item.category)
                                    val isNonEquippableKit = Dnd2024KitCatalog.isNonEquippableKitOrPack(item.name, item.category)
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        if (kitMatch != null || isNonEquippableKit) {
                                            Surface(
                                                onClick = { onInspectItem(item, matchedSrd) },
                                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
                                                shape = RoundedCornerShape(10.dp),
                                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)),
                                            ) {
                                                Text(
                                                    text = if (kitMatch?.kind == KitKind.ADVENTURING_PACK) "Open Pack" else "Open Kit",
                                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                                                )
                                            }
                                        } else {
                                            if (isConsumable) {
                                                Surface(
                                                    onClick = { onUseConsumable(item) },
                                                    color = MaterialTheme.colorScheme.primary,
                                                    contentColor = MaterialTheme.colorScheme.onPrimary,
                                                    shape = RoundedCornerShape(10.dp),
                                                ) {
                                                    Text(
                                                        text = "Use",
                                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                                                    )
                                                }
                                            }
                                            Surface(
                                                onClick = { onToggleEquipItem(item) },
                                                color = if (isEquipped) {
                                                    MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.22f else 0.16f)
                                                } else {
                                                    MaterialTheme.colorScheme.surfaceContainerHigh
                                                },
                                                shape = RoundedCornerShape(10.dp),
                                                border = BorderStroke(
                                                    1.dp,
                                                    if (isEquipped) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                                ),
                                            ) {
                                                Text(
                                                    text = if (isEquipped) "Equipped" else "Equip",
                                                    style = MaterialTheme.typography.labelMedium.copy(
                                                        fontWeight = if (isEquipped) FontWeight.Bold else FontWeight.Medium,
                                                    ),
                                                    color = if (isEquipped) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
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
    val isDark = DndThemeTokens.isDark
    val panelShape = RoundedCornerShape(16.dp)
    val panelBorder = secondaryFantasyBorderBrush()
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

    Column(verticalArrangement = Arrangement.spacedBy(22.dp)) {
        // 1. SPELLCASTING POWER & SLOTS
        if (spellAbility.isNotBlank() || spellcasting != null) {
            val abilityScore = profile.abilityScoreByAbbr(spellAbility.ifBlank { "INT" })
            val saveDc = calculateDnd2024SpellSaveDc(abilityScore, ccs.campaignLevel)
            val atkBonus = formatSignedModifier(calculateDnd2024SpellAttackBonus(abilityScore, ccs.campaignLevel))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                DndRpgSectionHeader(
                    title = "SPELLCASTING",
                    trailing = {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = CircleShape,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        ) {
                            Text(
                                text = profile.className.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                    },
                )
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = panelShape,
                    border = BorderStroke(1.dp, panelBorder),
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            CombatReadinessStatTile(
                                iconRes = R.drawable.ic_gi_crystal_wand,
                                label = "CASTING",
                                value = spellAbility.ifBlank { "—" },
                                accent = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f),
                            )
                            CombatReadinessStatTile(
                                iconRes = R.drawable.ic_gi_magic_shield,
                                label = "SAVE DC",
                                value = "$saveDc",
                                accent = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.weight(1f),
                            )
                            CombatReadinessStatTile(
                                iconRes = R.drawable.ic_gi_fire_ray,
                                label = "SPELL ATK",
                                value = atkBonus,
                                accent = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        if (spellcasting != null) {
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
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(1.dp)
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(
                                                    Color.Transparent,
                                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.32f),
                                                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.32f),
                                                    Color.Transparent,
                                                ),
                                            ),
                                        ),
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    slotPairs.forEach { (lv, slots) ->
                                        Surface(
                                            color = if (isDark) Color(0xFF181512) else MaterialTheme.colorScheme.surfaceContainerLow,
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                            ) {
                                                Icon(
                                                    painter = painterResource(id = R.drawable.ic_gi_diamonds),
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(11.dp),
                                                )
                                                Text(
                                                    text = "Lv $lv · $slots ${if (slots == 1) "slot" else "slots"}",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                                    color = MaterialTheme.colorScheme.onSurface,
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

        // 2. SPELLBOOK LIST
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            DndRpgSectionHeader(
                title = "SPELLBOOK",
                trailing = {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Text(
                            text = "${allOwnedSpells.size} SPELLS",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                    }
                },
            )

            if (allOwnedSpells.isEmpty()) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = panelShape,
                    border = BorderStroke(1.dp, panelBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.size(40.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_gi_spell_book),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("No Spells Learned Yet", style = DndTextStyles.titleBar)
                            Text(
                                text = "Spells are chosen during Character Creation or granted by your DM during the campaign.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    allOwnedSpells.forEach { spellName ->
                        val spell = srdByLower[spellName.lowercase().trim()]
                        val isCantrip = spell?.level == 0
                        val spellIconRes = resolveSpellSchoolIconRes(spell?.school?.name.orEmpty())
                        val accentBarColor = if (isCantrip) {
                            MaterialTheme.colorScheme.secondary
                        } else {
                            MaterialTheme.colorScheme.primary
                        }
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
                                            body = "Spell known by ${profile.name}.",
                                        ),
                                    )
                                }
                            },
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, panelBorder),
                            shadowElevation = 2.dp,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 11.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(3.dp)
                                        .height(34.dp)
                                        .clip(CircleShape)
                                        .background(accentBarColor.copy(alpha = 0.85f)),
                                )
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = accentBarColor.copy(alpha = if (isDark) 0.16f else 0.14f),
                                    border = BorderStroke(1.dp, accentBarColor.copy(alpha = 0.45f)),
                                    modifier = Modifier.size(38.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            painter = painterResource(id = spellIconRes),
                                            contentDescription = spellName,
                                            tint = accentBarColor,
                                            modifier = Modifier.size(19.dp),
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = spell?.name ?: spellName,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    if (spell != null) {
                                        Text(
                                            text = listOfNotNull(
                                                spell.school.name.takeIf { it.isNotBlank() },
                                                spell.castingTime.takeIf { it.isNotBlank() },
                                                if (spell.concentration) "Conc." else null,
                                                if (spell.ritual) "Ritual" else null,
                                            ).joinToString(" · "),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    shape = CircleShape,
                                    border = BorderStroke(1.dp, accentBarColor.copy(alpha = 0.4f)),
                                ) {
                                    Text(
                                        text = when {
                                            spell == null -> "Spell"
                                            spell.level == 0 -> "Cantrip"
                                            else -> "Lv ${spell.level}"
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                        ),
                                        color = accentBarColor,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    )
                                }
                                Text(
                                    text = "›",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@DrawableRes
private fun resolveSpellSchoolIconRes(schoolName: String): Int {
    return when (schoolName.lowercase().trim()) {
        "evocation" -> R.drawable.ic_gi_fire_ray
        "abjuration" -> R.drawable.ic_gi_magic_shield
        "necromancy" -> R.drawable.ic_gi_death_skull
        "divination" -> R.drawable.ic_gi_eye_target
        "conjuration" -> R.drawable.ic_gi_sparkles
        "illusion", "enchantment" -> R.drawable.ic_gi_magic_swirl
        "transmutation" -> R.drawable.ic_gi_crystal_wand
        else -> R.drawable.ic_gi_spell_book
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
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
    val panelBorder = secondaryFantasyBorderBrush(accent = MaterialTheme.colorScheme.tertiary)
    val neutralBorder = secondaryFantasyBorderBrush()

    val journalDoc = remember(draft) { PrivateJournalCodec.decode(draft) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedFilter by rememberSaveable { mutableStateOf("ALL") }

    // Composer & History Sheet states
    var showComposer by remember { mutableStateOf(false) }
    var editingEntryId by remember { mutableStateOf<String?>(null) }
    var composerTitle by remember { mutableStateOf("") }
    var composerBody by remember { mutableStateOf("") }
    var composerCategory by remember { mutableStateOf(PrivateNoteCategory.GENERAL) }
    var composerPinned by remember { mutableStateOf(false) }

    var historyEntryId by remember { mutableStateOf<String?>(null) }
    var pendingDeleteEntry by remember { mutableStateOf<PrivateNoteEntry?>(null) }

    fun commitDocument(nextDoc: com.dndcompanion.core.model.PrivateJournalDocument) {
        onDraftChanged(PrivateJournalCodec.encode(nextDoc))
        onSave()
    }

    fun openNewNoteComposer() {
        editingEntryId = null
        composerTitle = ""
        composerBody = ""
        composerCategory = PrivateNoteCategory.fromKey(
            if (selectedFilter != "ALL" && selectedFilter != "PINNED") selectedFilter else null,
        )
        composerPinned = false
        showComposer = true
    }

    fun openEditNoteComposer(entry: PrivateNoteEntry) {
        editingEntryId = entry.id
        composerTitle = entry.title
        composerBody = entry.body
        composerCategory = entry.category
        composerPinned = entry.isPinned
        showComposer = true
    }

    val pinnedCount = remember(journalDoc.entries) { journalDoc.entries.count { it.isPinned } }
    val filteredEntries = remember(journalDoc.entries, searchQuery, selectedFilter) {
        val q = searchQuery.trim().lowercase()
        journalDoc.entries
            .filter { entry ->
                val matchesFilter = when (selectedFilter) {
                    "ALL" -> true
                    "PINNED" -> entry.isPinned
                    else -> entry.category.name == selectedFilter
                }
                val matchesQuery = q.isEmpty() ||
                    entry.title.lowercase().contains(q) ||
                    entry.body.lowercase().contains(q) ||
                    entry.category.label.lowercase().contains(q)
                matchesFilter && matchesQuery
            }
            .sortedWith(compareByDescending<PrivateNoteEntry> { it.isPinned }.thenByDescending { it.updatedAtMs })
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // 1. SECTION HEADER + LIVE SYNC STATUS
        DndRpgSectionHeader(
            title = "PRIVATE JOURNAL",
            trailing = {
                Surface(
                    color = when (saveStatus) {
                        NoteSaveStatus.SAVED -> MaterialTheme.colorScheme.surfaceContainerHigh
                        NoteSaveStatus.UNSAVED -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                        NoteSaveStatus.SAVING -> MaterialTheme.colorScheme.surfaceContainerHigh
                        NoteSaveStatus.FAILED -> MaterialTheme.colorScheme.errorContainer
                    },
                    shape = CircleShape,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Text(
                        text = when (saveStatus) {
                            NoteSaveStatus.SAVED -> "SYNCED"
                            NoteSaveStatus.UNSAVED -> "UNSAVED"
                            NoteSaveStatus.SAVING -> "SAVING..."
                            NoteSaveStatus.FAILED -> "RETRY"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = when (saveStatus) {
                            NoteSaveStatus.UNSAVED -> MaterialTheme.colorScheme.onPrimaryContainer
                            NoteSaveStatus.FAILED -> MaterialTheme.colorScheme.onErrorContainer
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                }
            },
        )

        // 2. DECISION 103 WAX SEAL PRIVACY BANNER
        Surface(
            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = if (isDark) 0.45f else 0.72f),
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, panelBorder),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Image(
                    painter = painterResource(id = sealRes),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(24.dp),
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                        text = "SEALED PERSONAL JOURNAL",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.7.sp,
                        ),
                        color = MaterialTheme.colorScheme.tertiary,
                    )
                    Text(
                        text = "Private — Only visible to you, not even the DM.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                    )
                }
            }
        }

        if (errorText != null) {
            StatusFeedbackBanner(
                severity = BannerSeverity.ERROR,
                message = errorText,
                actionLabel = "Retry Save",
                onAction = onSave,
            )
        }

        // 3. NEW NOTE CTA + SEARCH BAR
        BevelPrimaryButton(
            text = "+ New Journal Entry",
            onClick = ::openNewNoteComposer,
            modifier = Modifier.fillMaxWidth(),
        )

        if (journalDoc.entries.isNotEmpty()) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search clues, NPCs, quests...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                },
                trailingIcon = if (searchQuery.isNotBlank()) {
                    {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear search",
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                } else {
                    null
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            // 4. CATEGORY FILTER CHIPS
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                FilterChip(
                    selected = selectedFilter == "ALL",
                    onClick = { selectedFilter = "ALL" },
                    label = { Text("All (${journalDoc.entries.size})") },
                )
                if (pinnedCount > 0) {
                    FilterChip(
                        selected = selectedFilter == "PINNED",
                        onClick = { selectedFilter = "PINNED" },
                        label = { Text("★ Pinned ($pinnedCount)") },
                    )
                }
                PrivateNoteCategory.entries.forEach { cat ->
                    val count = journalDoc.entries.count { it.category == cat }
                    if (count > 0 || selectedFilter == cat.name) {
                        FilterChip(
                            selected = selectedFilter == cat.name,
                            onClick = { selectedFilter = cat.name },
                            label = { Text("${cat.shortLabel} ($count)") },
                        )
                    }
                }
            }
        }

        // 5. JOURNAL ENTRIES LIST OR EMPTY STATE
        if (filteredEntries.isEmpty()) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, neutralBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.size(40.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_gi_quill_ink),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = if (journalDoc.entries.isEmpty()) "Your Journal Is Blank" else "No Matching Notes",
                            style = DndTextStyles.titleBar,
                        )
                        Text(
                            text = if (journalDoc.entries.isEmpty()) {
                                "Record secret clues, NPC motives, quest leads, or combat tactics with categories and edit history."
                            } else {
                                "Try clearing your search or switching category filter."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                filteredEntries.forEach { entry ->
                    val catIconRes = resolveNoteCategoryIconRes(entry.category)
                    val accentColor = if (entry.isPinned) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.secondary
                    }
                    Surface(
                        onClick = { openEditNoteComposer(entry) },
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            width = if (entry.isPinned) 1.35.dp else 1.dp,
                            brush = if (entry.isPinned) {
                                Brush.verticalGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                                    ),
                                )
                            } else {
                                neutralBorder
                            },
                        ),
                        shadowElevation = 2.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = accentColor.copy(alpha = if (isDark) 0.16f else 0.14f),
                                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
                                    modifier = Modifier.size(36.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            painter = painterResource(id = catIconRes),
                                            contentDescription = entry.category.label,
                                            tint = accentColor,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        if (entry.isPinned) {
                                            Text(
                                                text = "★",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.primary,
                                            )
                                        }
                                        Text(
                                            text = entry.title,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false),
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Surface(
                                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                            shape = CircleShape,
                                        ) {
                                            Text(
                                                text = entry.category.shortLabel,
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.dp),
                                            )
                                        }
                                        Text(
                                            text = formatJournalTimestamp(entry.updatedAtMs),
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }

                            if (entry.body.isNotBlank()) {
                                Text(
                                    text = entry.body,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = FontFamily.SansSerif,
                                        lineHeight = 18.sp,
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 4,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                JournalCardActionPill(
                                    label = if (entry.isPinned) "Unpin" else "Pin",
                                    highlighted = entry.isPinned,
                                    onClick = { commitDocument(PrivateJournalCodec.togglePin(journalDoc, entry.id)) },
                                )
                                if (entry.history.isNotEmpty()) {
                                    JournalCardActionPill(
                                        label = "History (${entry.history.size})",
                                        highlighted = false,
                                        onClick = { historyEntryId = entry.id },
                                    )
                                }
                                JournalCardActionPill(
                                    label = "Edit",
                                    highlighted = false,
                                    onClick = { openEditNoteComposer(entry) },
                                )
                                Spacer(modifier = Modifier.weight(1f))
                                Surface(
                                    onClick = { pendingDeleteEntry = entry },
                                    color = Color.Transparent,
                                    shape = RoundedCornerShape(8.dp),
                                ) {
                                    Text(
                                        text = "Delete",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.error.copy(alpha = 0.85f),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // NOTE COMPOSER MODAL SHEET (Create / Edit + Category + Quick Templates)
    if (showComposer) {
        ModalBottomSheet(
            onDismissRequest = { showComposer = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 8.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                DndRpgSectionHeader(
                    title = if (editingEntryId == null) "NEW JOURNAL ENTRY" else "EDIT JOURNAL ENTRY",
                )

                OutlinedTextField(
                    value = composerTitle,
                    onValueChange = { composerTitle = it },
                    label = { Text("Title (optional)") },
                    placeholder = { Text("e.g., Tavern Informant, Ancient Door Clue...") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "CATEGORY",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.7.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        PrivateNoteCategory.entries.forEach { cat ->
                            val picked = composerCategory == cat
                            FilterChip(
                                selected = picked,
                                onClick = { composerCategory = cat },
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource(id = resolveNoteCategoryIconRes(cat)),
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp),
                                    )
                                },
                                label = { Text(cat.shortLabel) },
                            )
                        }
                    }
                }

                // Quick RPG Note Templates
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "QUICK INSERT",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.7.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        val templates = listOf(
                            "+ Session Stamp" to "[${formatJournalTimestamp(System.currentTimeMillis())}] ",
                            "+ NPC Profile" to "NPC Name:\nLocation:\nMotive / Secret:\n",
                            "+ Clue Lead" to "Clue:\nWhere Found:\nNext Step:\n",
                            "+ Combat Note" to "Target / Weakness:\nTactic:\n",
                        )
                        templates.forEach { (chipLabel, snippet) ->
                            Surface(
                                onClick = {
                                    composerBody = if (composerBody.isBlank()) {
                                        snippet
                                    } else {
                                        composerBody.trimEnd() + "\n" + snippet
                                    }
                                },
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                shape = CircleShape,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            ) {
                                Text(
                                    text = chipLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = composerBody,
                    onValueChange = { composerBody = it },
                    label = { Text("Note Details") },
                    placeholder = { Text("Write secret observations, NPC clues, or reminders...") },
                    minLines = 5,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )

                FilterChip(
                    selected = composerPinned,
                    onClick = { composerPinned = !composerPinned },
                    label = { Text(if (composerPinned) "★ Pinned to Top" else "Pin to Top") },
                )

                BevelPrimaryButton(
                    text = if (editingEntryId == null) "Save Journal Entry" else "Save Changes",
                    onClick = {
                        if (composerTitle.isNotBlank() || composerBody.isNotBlank()) {
                            val nextDoc = PrivateJournalCodec.upsertEntry(
                                document = journalDoc,
                                existingId = editingEntryId,
                                title = composerTitle,
                                body = composerBody,
                                category = composerCategory,
                                isPinned = composerPinned,
                            )
                            commitDocument(nextDoc)
                            showComposer = false
                        }
                    },
                    enabled = composerTitle.isNotBlank() || composerBody.isNotBlank(),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }

    // REVISION HISTORY MODAL SHEET
    val activeHistoryEntry = historyEntryId?.let { id -> journalDoc.entries.firstOrNull { it.id == id } }
    if (activeHistoryEntry != null) {
        ModalBottomSheet(
            onDismissRequest = { historyEntryId = null },
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 8.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                DndRpgSectionHeader(
                    title = "EDIT HISTORY",
                    trailing = {
                        Text(
                            text = "${activeHistoryEntry.history.size} previous",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    },
                )
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (isDark) 0.35f else 0.55f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "CURRENT VERSION · ${formatJournalTimestamp(activeHistoryEntry.updatedAtMs)}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(activeHistoryEntry.title, style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = activeHistoryEntry.body,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                activeHistoryEntry.history.forEach { rev: PrivateNoteRevision ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "${PrivateNoteCategory.fromKey(rev.categoryKey).shortLabel} · ${formatJournalTimestamp(rev.savedAtMs)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                JournalCardActionPill(
                                    label = "Restore",
                                    highlighted = true,
                                    onClick = {
                                        val restored = PrivateJournalCodec.restoreRevision(
                                            document = journalDoc,
                                            entryId = activeHistoryEntry.id,
                                            revision = rev,
                                        )
                                        commitDocument(restored)
                                        historyEntryId = null
                                    },
                                )
                            }
                            Text(
                                text = rev.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = rev.body,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }

    // DELETE CONFIRMATION DIALOG
    pendingDeleteEntry?.let { entry ->
        AlertDialog(
            onDismissRequest = { pendingDeleteEntry = null },
            title = { Text("Delete Journal Entry?") },
            text = { Text("\"${entry.title}\" and its edit history will be permanently removed from your private journal.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        commitDocument(PrivateJournalCodec.deleteEntry(journalDoc, entry.id))
                        pendingDeleteEntry = null
                    },
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteEntry = null }) {
                    Text("Cancel")
                }
            },
        )
    }
}

@Composable
private fun JournalCardActionPill(
    label: String,
    highlighted: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        color = if (highlighted) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        },
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(
            1.dp,
            if (highlighted) MaterialTheme.colorScheme.primary.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (highlighted) FontWeight.Bold else FontWeight.Medium,
            ),
            color = if (highlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
        )
    }
}

@DrawableRes
private fun resolveNoteCategoryIconRes(category: PrivateNoteCategory): Int {
    return when (category) {
        PrivateNoteCategory.GENERAL -> R.drawable.ic_gi_quill_ink
        PrivateNoteCategory.CLUE -> R.drawable.ic_gi_eye_target
        PrivateNoteCategory.NPC -> R.drawable.ic_gi_hooded_figure
        PrivateNoteCategory.QUEST -> R.drawable.ic_gi_tower_flag
        PrivateNoteCategory.LOOT -> R.drawable.ic_gi_gold_bar
        PrivateNoteCategory.COMBAT -> R.drawable.ic_gi_crossed_swords
        PrivateNoteCategory.SESSION -> R.drawable.ic_gi_open_book
    }
}

private fun formatJournalTimestamp(epochMs: Long): String {
    if (epochMs <= 0L) return ""
    val fmt = SimpleDateFormat("MMM d · HH:mm", Locale.US)
    return fmt.format(Date(epochMs))
}

@Composable
private fun CompactStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = DndTextStyles.statValue, color = MaterialTheme.colorScheme.onSurface)
    }
}
