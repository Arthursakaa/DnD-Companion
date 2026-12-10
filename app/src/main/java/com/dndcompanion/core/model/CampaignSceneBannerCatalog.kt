package com.dndcompanion.core.model

import androidx.annotation.DrawableRes
import com.dndcompanion.R

data class CampaignSceneBanner(
    val key: String,
    val title: String,
    val biomeTag: String,
    @DrawableRes val drawableRes: Int,
)

/**
 * Canonical catalog of DM-selectable Campaign Scene Banners (11 compressed WebP locations)
 * plus a zero-migration metadata codec embedded cleanly in session titles (`[scene:<key>]`)
 * so DM scene changes sync in real time to all Players and persist between sessions.
 */
object CampaignSceneBannerCatalog {
    private val SCENE_TAG_REGEX = Regex("""^\[scene:([a-z0-9_]+)]\s*""", RegexOption.IGNORE_CASE)

    val all: List<CampaignSceneBanner> = listOf(
        CampaignSceneBanner(
            key = "tavern_hearth",
            title = "Hearthside Tavern",
            biomeTag = "Town · Rest",
            drawableRes = R.drawable.scene_banner_tavern_hearth,
        ),
        CampaignSceneBanner(
            key = "harbor_port",
            title = "Harbor Port Town",
            biomeTag = "Coast · Trade",
            drawableRes = R.drawable.scene_banner_harbor_port,
        ),
        CampaignSceneBanner(
            key = "royal_hall",
            title = "Royal Throne Hall",
            biomeTag = "Capital · Court",
            drawableRes = R.drawable.scene_banner_royal_hall,
        ),
        CampaignSceneBanner(
            key = "highland_citadel",
            title = "Highland Citadel",
            biomeTag = "Stronghold",
            drawableRes = R.drawable.scene_banner_highland_citadel,
        ),
        CampaignSceneBanner(
            key = "forest_ruins",
            title = "Ancient Forest Ruins",
            biomeTag = "Wilds · Shrine",
            drawableRes = R.drawable.scene_banner_forest_ruins,
        ),
        CampaignSceneBanner(
            key = "autumn_grove",
            title = "Autumn Fey Grove",
            biomeTag = "Feywild · Woods",
            drawableRes = R.drawable.scene_banner_autumn_grove,
        ),
        CampaignSceneBanner(
            key = "sunlit_ruins",
            title = "Sunlit Ruined Aqueduct",
            biomeTag = "Valley · Ruins",
            drawableRes = R.drawable.scene_banner_sunlit_ruins,
        ),
        CampaignSceneBanner(
            key = "dungeon_vault",
            title = "Torchlit Dungeon",
            biomeTag = "Dungeon · Crypt",
            drawableRes = R.drawable.scene_banner_dungeon_vault,
        ),
        CampaignSceneBanner(
            key = "crystal_cavern",
            title = "Crystal Cavern",
            biomeTag = "Cavern · Arcane",
            drawableRes = R.drawable.scene_banner_crystal_cavern,
        ),
        CampaignSceneBanner(
            key = "underdark_bridge",
            title = "Underdark Bridge",
            biomeTag = "Underdark · Chasm",
            drawableRes = R.drawable.scene_banner_underdark_bridge,
        ),
        CampaignSceneBanner(
            key = "volcanic_citadel",
            title = "Volcanic Citadel",
            biomeTag = "Infernal · Peak",
            drawableRes = R.drawable.scene_banner_volcanic_citadel,
        ),
    )

    private val byKey: Map<String, CampaignSceneBanner> = all.associateBy { it.key }

    fun findByKey(key: String?): CampaignSceneBanner? =
        key?.trim()?.lowercase()?.let { byKey[it] }

    fun extractSceneKey(sessionTitle: String?): String? {
        if (sessionTitle.isNullOrBlank()) return null
        val match = SCENE_TAG_REGEX.find(sessionTitle.trim()) ?: return null
        val key = match.groupValues[1].lowercase()
        return if (key in byKey) key else null
    }

    fun stripSceneTag(sessionTitle: String?): String {
        if (sessionTitle.isNullOrBlank()) return ""
        val withoutScene = SCENE_TAG_REGEX.replace(sessionTitle.trim(), "").trim()
        return CampaignMerchantCatalog.stripShopTag(withoutScene)
    }

    fun applySceneTag(sessionTitle: String?, sceneKey: String): String {
        val clean = stripSceneTag(sessionTitle)
        val validKey = findByKey(sceneKey)?.key ?: return clean
        return if (clean.isBlank()) "[scene:$validKey]" else "[scene:$validKey] $clean"
    }

    fun resolveBanner(
        sceneKey: String?,
        campaignName: String,
        campaignId: Long,
    ): CampaignSceneBanner {
        findByKey(sceneKey)?.let { return it }
        val lower = campaignName.lowercase()
        return when {
            "tavern" in lower || "inn" in lower || "pub" in lower -> byKey.getValue("tavern_hearth")
            "port" in lower || "harbor" in lower || "sea" in lower || "pirate" in lower || "coast" in lower -> byKey.getValue("harbor_port")
            "throne" in lower || "king" in lower || "royal" in lower || "crown" in lower -> byKey.getValue("royal_hall")
            "castle" in lower || "citadel" in lower || "keep" in lower -> byKey.getValue("highland_citadel")
            "forest" in lower || "wood" in lower || "grove" in lower || "fey" in lower -> byKey.getValue("forest_ruins")
            "ruin" in lower || "vale" in lower || "temple" in lower -> byKey.getValue("sunlit_ruins")
            "dungeon" in lower || "crypt" in lower || "vault" in lower || "catacomb" in lower -> byKey.getValue("dungeon_vault")
            "crystal" in lower || "cavern" in lower || "cave" in lower -> byKey.getValue("crystal_cavern")
            "underdark" in lower || "chasm" in lower || "abyss" in lower -> byKey.getValue("underdark_bridge")
            "volcan" in lower || "hell" in lower || "avernus" in lower || "lava" in lower || "flame" in lower -> byKey.getValue("volcanic_citadel")
            else -> all[(kotlin.math.abs(campaignId.toInt())) % all.size]
        }
    }
}

/**
 * Lightweight runtime cache so a DM's chosen scene banner is immediately reflected
 * across Home Screen and carried into newly started sessions even before Session #1 exists.
 */
object CampaignSceneBannerCache {
    private val byCampaignId = java.util.concurrent.ConcurrentHashMap<Long, String>()

    fun get(campaignId: Long): String? = byCampaignId[campaignId]

    fun set(campaignId: Long, sceneKey: String) {
        CampaignSceneBannerCatalog.findByKey(sceneKey)?.let {
            byCampaignId[campaignId] = it.key
        }
    }

    fun clear() {
        byCampaignId.clear()
    }
}
