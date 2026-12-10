package com.dndcompanion.core.model

import androidx.annotation.DrawableRes
import com.dndcompanion.R
import com.dndcompanion.core.data.rules.Dnd2024RulesEngine
import com.dndcompanion.core.data.rules.RpgItemCategory
import com.dndcompanion.core.data.rules.SrdEquipmentItem

data class MerchantShopPreset(
    val id: String,
    val title: String,
    val keeperName: String,
    val keeperTitle: String,
    val greeting: String,
    val categorySummary: String,
    val accentHex: Long,
    @DrawableRes val iconRes: Int,
    val stockPredicate: (SrdEquipmentItem) -> Boolean,
)

data class ActiveMerchantShopState(
    val shopId: String,
    val pricePercent: Int = 100, // 75 = Bargain, 100 = Standard, 125 = Scarce
    val openNonce: String = "1",
) {
    val preset: MerchantShopPreset
        get() = CampaignMerchantCatalog.findById(shopId) ?: CampaignMerchantCatalog.all.first()

    val priceTierLabel: String
        get() = when {
            pricePercent <= 80 -> "Bargain ($pricePercent%)"
            pricePercent >= 120 -> "Scarce ($pricePercent%)"
            else -> "Standard (100%)"
        }

    fun adjustedCostCp(baseCp: Long): Long {
        if (baseCp <= 0L) return 0L
        return ((baseCp * pricePercent) / 100L).coerceAtLeast(1L)
    }

    fun formattedAdjustedCost(baseCp: Long): String {
        val adj = adjustedCostCp(baseCp)
        if (adj <= 0L) return "Free"
        return CoinPouch(cp = adj.toInt()).consolidate(convertToPlatinum = false).formattedTotalGp()
    }
}

/**
 * DM-Controlled Live Merchant Shop catalog + zero-migration Realtime tag codec
 * embedded cleanly in `sessions.title` alongside `[scene:<key>]`:
 * `[shop:<shopId>:<pricePercent>:<nonce>]`
 */
object CampaignMerchantCatalog {
    private val SHOP_TAG_REGEX = Regex("""\[shop:([a-z0-9_]+):(\d+):([a-z0-9_]+)]\s*""", RegexOption.IGNORE_CASE)

    val all: List<MerchantShopPreset> = listOf(
        MerchantShopPreset(
            id = "blacksmith",
            title = "Ironhearth Armory",
            keeperName = "Torgar Ironbrow",
            keeperTitle = "Master Blacksmith",
            greeting = "Step up to the forge, adventurer! Freshly tempered steel, stout shields, and battle-ready armor.",
            categorySummary = "Weapons, Shields & Armor",
            accentHex = 0xFFE87A45,
            iconRes = R.drawable.ic_gi_anvil,
            stockPredicate = { item ->
                val cat = Dnd2024RulesEngine.categorizeEquipment(item.name, "", item)
                cat == RpgItemCategory.WEAPON || cat == RpgItemCategory.ARMOR
            },
        ),
        MerchantShopPreset(
            id = "alchemist",
            title = "Emerald Vial Apothecary",
            keeperName = "Lyra Mossbloom",
            keeperTitle = "Master Herbalist",
            greeting = "Careful where you lean — those flasks are freshly brewed! Healing tonics, antitoxins, and field kits.",
            categorySummary = "Potions, Kits & Oils",
            accentHex = 0xFF4CD97B,
            iconRes = R.drawable.ic_rpg_potion,
            stockPredicate = { item ->
                val cat = Dnd2024RulesEngine.categorizeEquipment(item.name, "", item)
                val lower = item.name.lowercase()
                cat == RpgItemCategory.CONSUMABLE ||
                    "healer" in lower || "herbalism" in lower || "alchemist" in lower ||
                    "acid" in lower || "antitoxin" in lower || "oil" in lower || "holy water" in lower
            },
        ),
        MerchantShopPreset(
            id = "market",
            title = "Lantern Road Outfitter",
            keeperName = "Bramwell Coppercoin",
            keeperTitle = "Quartermaster & Trader",
            greeting = "Heading into the wilds or a dark crypt? Stock up on packs, lanterns, rope, and trusty adventuring tools!",
            categorySummary = "Packs, Tools & Camp Gear",
            accentHex = 0xFFEBC254,
            iconRes = R.drawable.ic_rpg_pack,
            stockPredicate = { item ->
                val cat = Dnd2024RulesEngine.categorizeEquipment(item.name, "", item)
                cat == RpgItemCategory.ADVENTURING_GEAR || cat == RpgItemCategory.FOCUS_TOOL
            },
        ),
        MerchantShopPreset(
            id = "arcane",
            title = "Astral Quill Curiosities",
            keeperName = "Vespera Starweave",
            keeperTitle = "Arcane Antiquarian",
            greeting = "Ah, a seeker of finer crafts! Spellbooks, arcane focuses, sacred relics, and rare instruments await.",
            categorySummary = "Focuses, Books, Relics & Instruments",
            accentHex = 0xFFA67BFF,
            iconRes = R.drawable.ic_gi_crystal_wand,
            stockPredicate = { item ->
                val lower = item.name.lowercase()
                "focus" in lower || "spellbook" in lower || "book" in lower || "holy symbol" in lower ||
                    "parchment" in lower || "ink" in lower || "scroll" in lower || "wand" in lower ||
                    "orb" in lower || "crystal" in lower || "staff" in lower || "lute" in lower ||
                    "flute" in lower || "lyre" in lower || "horn" in lower || "potion" in lower ||
                    "calligrapher" in lower || "cartographer" in lower || "mirror" in lower
            },
        ),
    )

    private val byId: Map<String, MerchantShopPreset> = all.associateBy { it.id }

    fun findById(id: String?): MerchantShopPreset? =
        id?.trim()?.lowercase()?.let { byId[it] }

    fun extractShopState(sessionTitle: String?): ActiveMerchantShopState? {
        if (sessionTitle.isNullOrBlank()) return null
        val match = SHOP_TAG_REGEX.find(sessionTitle) ?: return null
        val shopId = match.groupValues[1].lowercase()
        val pct = match.groupValues[2].toIntOrNull()?.coerceIn(50, 200) ?: 100
        val nonce = match.groupValues[3]
        if (shopId !in byId) return null
        return ActiveMerchantShopState(shopId = shopId, pricePercent = pct, openNonce = nonce)
    }

    fun stripShopTag(sessionTitle: String?): String {
        if (sessionTitle.isNullOrBlank()) return ""
        return SHOP_TAG_REGEX.replace(sessionTitle, "").replace(Regex("\\s{2,}"), " ").trim()
    }

    fun applyShopTag(
        sessionTitle: String?,
        shopId: String,
        pricePercent: Int,
        nonce: String = (System.currentTimeMillis() % 100000L).toString(),
    ): String {
        val clean = stripShopTag(sessionTitle)
        val validId = findById(shopId)?.id ?: return clean
        val tag = "[shop:$validId:${pricePercent.coerceIn(50, 200)}:$nonce]"
        return if (clean.isBlank()) tag else "$clean $tag"
    }
}
