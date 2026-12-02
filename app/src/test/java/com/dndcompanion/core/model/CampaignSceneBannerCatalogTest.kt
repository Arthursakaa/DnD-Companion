package com.dndcompanion.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CampaignSceneBannerCatalogTest {

    @Test
    fun sceneTagApplyExtractAndStripRoundTripsCleanly() {
        val tagged = CampaignSceneBannerCatalog.applySceneTag("Session #3", "crystal_cavern")
        assertEquals("[scene:crystal_cavern] Session #3", tagged)
        assertEquals("crystal_cavern", CampaignSceneBannerCatalog.extractSceneKey(tagged))
        assertEquals("Session #3", CampaignSceneBannerCatalog.stripSceneTag(tagged))

        // Replacing existing scene tag should never duplicate brackets
        val replaced = CampaignSceneBannerCatalog.applySceneTag(tagged, "volcanic_citadel")
        assertEquals("[scene:volcanic_citadel] Session #3", replaced)
        assertEquals("volcanic_citadel", CampaignSceneBannerCatalog.extractSceneKey(replaced))
        assertEquals("Session #3", CampaignSceneBannerCatalog.stripSceneTag(replaced))
    }

    @Test
    fun unknownOrPlainTitleReturnsNullSceneKey() {
        assertNull(CampaignSceneBannerCatalog.extractSceneKey("Session #1"))
        assertNull(CampaignSceneBannerCatalog.extractSceneKey("[scene:nonexistent_place] Session #2"))
        assertEquals("Session #1", CampaignSceneBannerCatalog.stripSceneTag("Session #1"))
    }
}
