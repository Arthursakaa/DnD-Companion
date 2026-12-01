package com.dndcompanion.core.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.SystemClock
import androidx.annotation.RawRes
import androidx.compose.runtime.staticCompositionLocalOf
import com.dndcompanion.R
import kotlin.random.Random

enum class DndSfx(
    @RawRes val rawRes: Int,
    val baseVolume: Float,
    val varyPitch: Boolean = false,
    val isUiChannel: Boolean = false,
) {
    DICE_ROLL(R.raw.sfx_dice_roll, baseVolume = 0.95f, varyPitch = true, isUiChannel = false),
    CRIT_NAT20(R.raw.sfx_crit_nat20, baseVolume = 0.92f, varyPitch = false, isUiChannel = false),
    FUMBLE_NAT1(R.raw.sfx_fumble_nat1, baseVolume = 0.88f, varyPitch = false, isUiChannel = false),
    EQUIP_WEAPON(R.raw.sfx_equip_weapon, baseVolume = 0.88f, varyPitch = true, isUiChannel = false),
    EQUIP_ARMOR(R.raw.sfx_equip_armor, baseVolume = 0.88f, varyPitch = true, isUiChannel = false),
    UNEQUIP_ITEM(R.raw.sfx_unequip_item, baseVolume = 0.78f, varyPitch = true, isUiChannel = false),
    POTION_USE(R.raw.sfx_potion_use, baseVolume = 0.88f, varyPitch = false, isUiChannel = false),
    UI_TAB(R.raw.sfx_ui_tab, baseVolume = 0.58f, varyPitch = true, isUiChannel = true),
    UI_CLICK(R.raw.sfx_ui_click, baseVolume = 0.56f, varyPitch = true, isUiChannel = true),
}

/**
 * Lightweight offline RPG SoundPool manager powered by Kenney CC0 1.0 audio assets (~125 KB total).
 * Uses dual-channel deduplication (UI vs Action) and load-completion tracking so SFX never collide or drop.
 */
class DndSoundManager(context: Context) {
    private val appContext = context.applicationContext
    private val soundPool: SoundPool
    private val soundIds = mutableMapOf<DndSfx, Int>()
    private val loadedIds = mutableSetOf<Int>()

    private var lastUiStreamId: Int = 0
    private var lastUiPlayMs: Long = 0L
    private var lastActionStreamId: Int = 0
    private var lastActionPlayMs: Long = 0L

    @Volatile
    var isEnabled: Boolean = true

    init {
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        soundPool = SoundPool.Builder()
            .setMaxStreams(6)
            .setAudioAttributes(attrs)
            .build()

        soundPool.setOnLoadCompleteListener { _, sampleId, status ->
            if (status == 0) {
                synchronized(loadedIds) { loadedIds.add(sampleId) }
            }
        }

        DndSfx.entries.forEach { sfx ->
            soundIds[sfx] = soundPool.load(appContext, sfx.rawRes, 1)
        }
    }

    fun play(sfx: DndSfx) {
        if (!isEnabled) return
        val id = soundIds[sfx] ?: return
        val ready = synchronized(loadedIds) { id in loadedIds }
        if (!ready) return

        val now = SystemClock.elapsedRealtime()
        val rate = if (sfx.varyPitch) 0.96f + Random.nextFloat() * 0.09f else 1.0f

        if (sfx.isUiChannel) {
            // Debounce rapid double-triggers (e.g. nested clickables) & stop previous UI sound cleanly
            if (now - lastUiPlayMs < 75L) return
            if (lastUiStreamId != 0) {
                soundPool.stop(lastUiStreamId)
            }
            lastUiPlayMs = now
            lastUiStreamId = soundPool.play(id, sfx.baseVolume, sfx.baseVolume, 1, 0, rate)
        } else {
            // Let Crit / Fumble chimes ring cleanly without being cut off by UI clicks;
            // debounce identical rapid action taps (< 60ms) and stop overlapping action stream
            val isResultChime = sfx == DndSfx.CRIT_NAT20 || sfx == DndSfx.FUMBLE_NAT1
            if (!isResultChime && now - lastActionPlayMs < 60L) return
            if (!isResultChime && lastActionStreamId != 0) {
                soundPool.stop(lastActionStreamId)
            }
            lastActionPlayMs = now
            lastActionStreamId = soundPool.play(id, sfx.baseVolume, sfx.baseVolume, 2, 0, rate)
        }
    }

    fun release() {
        soundPool.release()
    }
}

val LocalDndSoundManager = staticCompositionLocalOf<DndSoundManager?> { null }
