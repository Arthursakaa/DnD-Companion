package com.dndcompanion.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CoinPouchCodecTest {

    @Test
    fun `embed and extract round-trips CoinPouch while hiding marker from visibleEquipment`() {
        val gear = listOf(
            EquipmentEntry("Longsword", 1, "Weapon", "1d8 Slashing"),
            EquipmentEntry("Chain Mail", 1, "Armor", "AC 16"),
        )
        val pouch = CoinPouch(pp = 1, gp = 14, sp = 5, cp = 8)
        val embedded = CoinPouchCodec.embed(gear, pouch)

        assertEquals(2, CoinPouchCodec.visibleEquipment(embedded).size)
        assertTrue(CoinPouchCodec.visibleEquipment(embedded).none { CoinPouchCodec.isCoinMarker(it) })
        assertEquals(pouch, CoinPouchCodec.extract(embedded))
        assertEquals("24.58 GP", pouch.formattedTotalGp())
    }

    @Test
    fun `spendSmart breaks larger denominations automatically and rejects overspending`() {
        val pouch = CoinPouch(pp = 0, gp = 2, sp = 0, cp = 0) // 200 CP
        val afterPurchase = pouch.spendSmart(costSp = 3, costCp = 5) // 35 CP -> 165 CP = 1 GP, 6 SP, 5 CP
        assertEquals(CoinPouch(pp = 0, gp = 1, sp = 6, cp = 5), afterPurchase)

        assertNull(pouch.spendSmart(costGp = 3))
    }

    @Test
    fun `consolidate converts lower coins upward cleanly`() {
        val loose = CoinPouch(pp = 0, gp = 12, sp = 25, cp = 34)
        // 34 CP -> 3 SP 4 CP; 28 SP -> 2 GP 8 SP; 14 GP -> 14 GP (or 1 PP 4 GP)
        assertEquals(CoinPouch(pp = 0, gp = 14, sp = 8, cp = 4), loose.consolidate(convertToPlatinum = false))
        assertEquals(CoinPouch(pp = 1, gp = 4, sp = 8, cp = 4), loose.consolidate(convertToPlatinum = true))
    }

    @Test
    fun `coin requests stay hidden from visibleEquipment and approve or reject atomically`() {
        val base = CoinPouchCodec.embed(
            listOf(EquipmentEntry("Dagger", 1, "Weapon")),
            CoinPouch(gp = 10),
        )
        val req1 = CoinRequest(id = "req-1", coinType = CoinType.GP, amount = 25, note = "Goblin chest")
        val req2 = CoinRequest(id = "req-2", coinType = CoinType.SP, amount = 5, note = "Sold arrows")

        val withReqs = CoinPouchCodec.appendRequest(CoinPouchCodec.appendRequest(base, req1), req2)
        assertEquals(1, CoinPouchCodec.visibleEquipment(withReqs).size)
        assertEquals(2, CoinPouchCodec.extractRequests(withReqs).size)
        assertEquals(CoinPouch(gp = 10), CoinPouchCodec.extract(withReqs))

        // Player spending coins must preserve pending requests
        val afterPlayerSpend = CoinPouchCodec.embed(withReqs, CoinPouch(gp = 8))
        assertEquals(2, CoinPouchCodec.extractRequests(afterPlayerSpend).size)

        // DM approves req-1 -> adds +25 GP (8 + 25 = 33 GP) and removes req-1
        val afterApprove = CoinPouchCodec.approveRequest(afterPlayerSpend, "req-1")
        assertEquals(CoinPouch(gp = 33), CoinPouchCodec.extract(afterApprove))
        assertEquals(listOf(req2), CoinPouchCodec.extractRequests(afterApprove))

        // DM rejects req-2 -> removes req-2 without changing pouch
        val afterReject = CoinPouchCodec.rejectRequest(afterApprove, "req-2")
        assertEquals(CoinPouch(gp = 33), CoinPouchCodec.extract(afterReject))
        assertTrue(CoinPouchCodec.extractRequests(afterReject).isEmpty())
    }
}
