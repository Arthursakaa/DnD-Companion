package com.dndcompanion.core.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.Locale

enum class CoinType(
    val code: String,
    val label: String,
    val cpPerCoin: Int,
) {
    PP("PP", "Platinum", 1000),
    GP("GP", "Gold", 100),
    SP("SP", "Silver", 10),
    CP("CP", "Copper", 1),
}

/**
 * Standard D&D 5e (2024) 4-denomination Coin Pouch (PP / GP / SP / CP).
 * Conversion rates: 1 PP = 10 GP = 100 SP = 1000 CP.
 */
@Serializable
data class CoinPouch(
    val pp: Int = 0,
    val gp: Int = 0,
    val sp: Int = 0,
    val cp: Int = 0,
) {
    val safePp: Int get() = pp.coerceAtLeast(0)
    val safeGp: Int get() = gp.coerceAtLeast(0)
    val safeSp: Int get() = sp.coerceAtLeast(0)
    val safeCp: Int get() = cp.coerceAtLeast(0)

    val totalCp: Long
        get() = safePp * 1000L + safeGp * 100L + safeSp * 10L + safeCp

    val totalGpValue: Double
        get() = totalCp / 100.0

    val isEmpty: Boolean
        get() = totalCp == 0L

    fun amountOf(type: CoinType): Int = when (type) {
        CoinType.PP -> safePp
        CoinType.GP -> safeGp
        CoinType.SP -> safeSp
        CoinType.CP -> safeCp
    }

    fun formattedTotalGp(): String {
        val cpTotal = totalCp
        val wholeGp = cpTotal / 100L
        val remCp = (cpTotal % 100L).toInt()
        return when {
            remCp == 0 -> "$wholeGp GP"
            remCp % 10 == 0 -> "$wholeGp.${remCp / 10} GP"
            else -> String.format(Locale.US, "%d.%02d GP", wholeGp, remCp)
        }
    }

    fun adjust(type: CoinType, delta: Int): CoinPouch = when (type) {
        CoinType.PP -> copy(pp = (safePp + delta).coerceAtLeast(0))
        CoinType.GP -> copy(gp = (safeGp + delta).coerceAtLeast(0))
        CoinType.SP -> copy(sp = (safeSp + delta).coerceAtLeast(0))
        CoinType.CP -> copy(cp = (safeCp + delta).coerceAtLeast(0))
    }

    fun add(
        addPp: Int = 0,
        addGp: Int = 0,
        addSp: Int = 0,
        addCp: Int = 0,
    ): CoinPouch = CoinPouch(
        pp = (safePp + addPp).coerceAtLeast(0),
        gp = (safeGp + addGp).coerceAtLeast(0),
        sp = (safeSp + addSp).coerceAtLeast(0),
        cp = (safeCp + addCp).coerceAtLeast(0),
    )

    /**
     * Spends the requested coin amounts, automatically making change across denominations
     * when the player has enough total wealth (e.g. paying 3 SP with 1 GP leaves 7 SP).
     * Returns null if total wealth is insufficient.
     */
    fun spendSmart(
        costPp: Int = 0,
        costGp: Int = 0,
        costSp: Int = 0,
        costCp: Int = 0,
    ): CoinPouch? {
        val costTotalCp = costPp.coerceAtLeast(0) * 1000L +
            costGp.coerceAtLeast(0) * 100L +
            costSp.coerceAtLeast(0) * 10L +
            costCp.coerceAtLeast(0)
        if (costTotalCp == 0L) return this
        if (costTotalCp > totalCp) return null

        // Fast path: exact denominations available without breaking coins
        if (safePp >= costPp && safeGp >= costGp && safeSp >= costSp && safeCp >= costCp) {
            return CoinPouch(
                pp = safePp - costPp,
                gp = safeGp - costGp,
                sp = safeSp - costSp,
                cp = safeCp - costCp,
            )
        }

        // Smart change path: compute remaining CP and distribute keeping gold as primary unit
        val remCp = totalCp - costTotalCp
        return fromTotalCpPreferringGold(remCp, preservePlatinumCap = safePp)
    }

    /**
     * Auto-converts loose lower coins upward (10 CP -> 1 SP, 10 SP -> 1 GP, 10 GP -> 1 PP).
     * When [convertToPlatinum] is false, stops at GP (common D&D table preference).
     */
    fun consolidate(convertToPlatinum: Boolean = false): CoinPouch {
        val carrySp = safeCp / 10
        val newCp = safeCp % 10
        val totalSp = safeSp + carrySp
        val carryGp = totalSp / 10
        val newSp = totalSp % 10
        val totalGp = safeGp + carryGp
        return if (convertToPlatinum) {
            val carryPp = totalGp / 10
            val newGp = totalGp % 10
            CoinPouch(pp = safePp + carryPp, gp = newGp, sp = newSp, cp = newCp)
        } else {
            CoinPouch(pp = safePp, gp = totalGp, sp = newSp, cp = newCp)
        }
    }

    companion object {
        fun fromGold(gp: Int): CoinPouch = CoinPouch(gp = gp.coerceAtLeast(0))

        private fun fromTotalCpPreferringGold(totalCp: Long, preservePlatinumCap: Int): CoinPouch {
            var remaining = totalCp.coerceAtLeast(0L)
            val keptPp = minOf(preservePlatinumCap.toLong(), remaining / 1000L)
            remaining -= keptPp * 1000L
            val gp = remaining / 100L
            remaining -= gp * 100L
            val sp = remaining / 10L
            val cp = remaining % 10L
            return CoinPouch(
                pp = keptPp.toInt(),
                gp = gp.toInt(),
                sp = sp.toInt(),
                cp = cp.toInt(),
            )
        }
    }
}

/**
 * Pending coin addition submitted by a Player that requires DM approval
 * before being credited to the hero's Campaign CoinPouch.
 */
@Serializable
data class CoinRequest(
    val id: String,
    val coinType: CoinType,
    val amount: Int,
    val note: String = "",
    val createdAtMs: Long = 0L,
) {
    val safeAmount: Int get() = amount.coerceAtLeast(0)

    fun formattedSummary(): String = "+$safeAmount ${coinType.code}"

    fun applyTo(pouch: CoinPouch): CoinPouch = pouch.adjust(coinType, safeAmount)
}

/**
 * Persists a character's CoinPouch and pending Player-to-DM CoinRequests cleanly inside existing
 * JSONB equipment/inventory lists (`character_profiles.base_equipment` & `campaign_character_states.basic_inventory`)
 * so currency and approval workflows work immediately with Supabase Realtime & RLS.
 */
object CoinPouchCodec {
    const val COIN_POUCH_MARKER = "__COIN_POUCH__"
    const val COIN_REQUESTS_MARKER = "__COIN_REQUESTS__"
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    fun isCoinMarker(entry: EquipmentEntry): Boolean =
        entry.name == COIN_POUCH_MARKER || entry.name == COIN_REQUESTS_MARKER

    fun visibleEquipment(entries: List<EquipmentEntry>): List<EquipmentEntry> =
        entries.filterNot(::isCoinMarker)

    fun extract(entries: List<EquipmentEntry>): CoinPouch {
        val marker = entries.firstOrNull { it.name == COIN_POUCH_MARKER } ?: return CoinPouch()
        return runCatching {
            json.decodeFromString<CoinPouch>(marker.notes)
        }.getOrDefault(CoinPouch())
    }

    fun extractRequests(entries: List<EquipmentEntry>): List<CoinRequest> {
        val marker = entries.firstOrNull { it.name == COIN_REQUESTS_MARKER } ?: return emptyList()
        return runCatching {
            json.decodeFromString<List<CoinRequest>>(marker.notes)
        }.getOrDefault(emptyList())
    }

    fun embed(entries: List<EquipmentEntry>, pouch: CoinPouch): List<EquipmentEntry> {
        val clean = visibleEquipment(entries)
        val existingRequestsMarker = entries.firstOrNull { it.name == COIN_REQUESTS_MARKER }
        val encodedPouch = EquipmentEntry(
            name = COIN_POUCH_MARKER,
            quantity = 1,
            category = "Currency",
            notes = json.encodeToString(pouch),
        )
        return buildList {
            addAll(clean)
            add(encodedPouch)
            if (existingRequestsMarker != null) add(existingRequestsMarker)
        }
    }

    fun embedRequests(entries: List<EquipmentEntry>, requests: List<CoinRequest>): List<EquipmentEntry> {
        val clean = visibleEquipment(entries)
        val existingPouchMarker = entries.firstOrNull { it.name == COIN_POUCH_MARKER }
        return buildList {
            addAll(clean)
            if (existingPouchMarker != null) add(existingPouchMarker)
            if (requests.isNotEmpty()) {
                add(
                    EquipmentEntry(
                        name = COIN_REQUESTS_MARKER,
                        quantity = requests.size,
                        category = "CurrencyRequest",
                        notes = json.encodeToString(requests),
                    ),
                )
            }
        }
    }

    fun appendRequest(entries: List<EquipmentEntry>, request: CoinRequest): List<EquipmentEntry> {
        val next = extractRequests(entries) + request
        return embedRequests(entries, next)
    }

    fun approveRequest(entries: List<EquipmentEntry>, requestId: String): List<EquipmentEntry> {
        val requests = extractRequests(entries)
        val target = requests.firstOrNull { it.id == requestId } ?: return entries
        val updatedPouch = target.applyTo(extract(entries))
        val remaining = requests.filterNot { it.id == requestId }
        val withUpdatedPouch = embed(entries, updatedPouch)
        return embedRequests(withUpdatedPouch, remaining)
    }

    fun rejectRequest(entries: List<EquipmentEntry>, requestId: String): List<EquipmentEntry> {
        val remaining = extractRequests(entries).filterNot { it.id == requestId }
        return embedRequests(entries, remaining)
    }
}
