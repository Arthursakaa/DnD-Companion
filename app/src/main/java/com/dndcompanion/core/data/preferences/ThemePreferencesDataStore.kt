package com.dndcompanion.core.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.dndcompanion.core.designsystem.DndThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dndPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "dnd_companion_preferences",
)

/**
 * Lightweight Preferences DataStore (approved Phase 5 Option A):
 * stores Theme preference (System / Dark / Light) and resilient local wizard draft JSON.
 */
class ThemePreferencesDataStore(context: Context) {
    private val dataStore = context.applicationContext.dndPreferencesDataStore

    val themeMode: Flow<DndThemeMode> = dataStore.data.map { prefs ->
        when (prefs[KEY_THEME_MODE]) {
            DndThemeMode.DARK.name -> DndThemeMode.DARK
            DndThemeMode.LIGHT.name -> DndThemeMode.LIGHT
            else -> DndThemeMode.SYSTEM
        }
    }

    val wizardDraftJson: Flow<String?> = dataStore.data.map { prefs ->
        prefs[KEY_WIZARD_DRAFT]
    }

    val soundEffectsEnabled: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[KEY_SOUND_EFFECTS_ENABLED] ?: true
    }

    suspend fun setThemeMode(mode: DndThemeMode) {
        dataStore.edit { prefs ->
            prefs[KEY_THEME_MODE] = mode.name
        }
    }

    suspend fun setSoundEffectsEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[KEY_SOUND_EFFECTS_ENABLED] = enabled
        }
    }

    suspend fun saveWizardDraft(draftJson: String) {
        dataStore.edit { prefs ->
            prefs[KEY_WIZARD_DRAFT] = draftJson
        }
    }

    suspend fun clearWizardDraft() {
        dataStore.edit { prefs ->
            prefs.remove(KEY_WIZARD_DRAFT)
        }
    }

    private companion object {
        val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
        val KEY_WIZARD_DRAFT = stringPreferencesKey("wizard_draft_json")
        val KEY_SOUND_EFFECTS_ENABLED = booleanPreferencesKey("sound_effects_enabled")
    }
}
