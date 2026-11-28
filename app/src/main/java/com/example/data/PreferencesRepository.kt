package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.KeyDensity
import com.example.model.KeyboardPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.nullKeyDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "nullkey_settings_only"
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val FLEX_MODE = booleanPreferencesKey("flex_mode")
        val MULTI_ACTION_MODIFIERS = booleanPreferencesKey("multi_action_modifiers")
        val AUTO_CAPITALIZATION = booleanPreferencesKey("auto_capitalization")
        val HAPTIC_FEEDBACK = booleanPreferencesKey("haptic_feedback")
        val KEY_POPUPS = booleanPreferencesKey("key_popups")
        val SHOW_NUMBER_ROW = booleanPreferencesKey("show_number_row")
        val KEY_DENSITY = stringPreferencesKey("key_density")
    }

    val preferencesFlow: Flow<KeyboardPreferences> = context.nullKeyDataStore.data.map { prefs ->
        val density = prefs[Keys.KEY_DENSITY]?.let { raw ->
            runCatching { KeyDensity.valueOf(raw) }.getOrNull()
        } ?: KeyDensity.STANDARD

        KeyboardPreferences(
            flexMode = prefs[Keys.FLEX_MODE] ?: false,
            multiActionModifiers = prefs[Keys.MULTI_ACTION_MODIFIERS] ?: true,
            autoCapitalization = prefs[Keys.AUTO_CAPITALIZATION] ?: true,
            hapticFeedback = prefs[Keys.HAPTIC_FEEDBACK] ?: true,
            keyPopups = prefs[Keys.KEY_POPUPS] ?: true,
            showNumberRow = prefs[Keys.SHOW_NUMBER_ROW] ?: false,
            keyDensity = density
        )
    }

    suspend fun setFlexMode(enabled: Boolean) {
        context.nullKeyDataStore.edit { it[Keys.FLEX_MODE] = enabled }
    }

    suspend fun setMultiActionModifiers(enabled: Boolean) {
        context.nullKeyDataStore.edit { it[Keys.MULTI_ACTION_MODIFIERS] = enabled }
    }

    suspend fun setAutoCapitalization(enabled: Boolean) {
        context.nullKeyDataStore.edit { it[Keys.AUTO_CAPITALIZATION] = enabled }
    }

    suspend fun setHapticFeedback(enabled: Boolean) {
        context.nullKeyDataStore.edit { it[Keys.HAPTIC_FEEDBACK] = enabled }
    }

    suspend fun setKeyPopups(enabled: Boolean) {
        context.nullKeyDataStore.edit { it[Keys.KEY_POPUPS] = enabled }
    }

    suspend fun setShowNumberRow(enabled: Boolean) {
        context.nullKeyDataStore.edit { it[Keys.SHOW_NUMBER_ROW] = enabled }
    }

    suspend fun setKeyDensity(density: KeyDensity) {
        context.nullKeyDataStore.edit { it[Keys.KEY_DENSITY] = density.name }
    }
}
