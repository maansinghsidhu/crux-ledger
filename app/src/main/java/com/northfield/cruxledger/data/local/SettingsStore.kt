package com.northfield.cruxledger.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.northfield.cruxledger.domain.model.GradeScale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.cruxSettingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "crux_ledger_settings",
)

data class UserSettings(
    val preferredScale: GradeScale = GradeScale.V_SCALE,
    val dynamicColorEnabled: Boolean = false,
    val audioCuesEnabled: Boolean = true,
    val keepScreenOn: Boolean = true,
    val proPreviewOverride: Boolean = false,
    val bodyWeightKg: Float = 70f,
    val lastSyncEpochMs: Long? = null,
)

class SettingsStore(context: Context) {
    private val dataStore = context.applicationContext.cruxSettingsDataStore

    val settingsFlow: Flow<UserSettings> = dataStore.data.map { prefs ->
        UserSettings(
            preferredScale = prefs[KEY_GRADE_SCALE]
                ?.let { raw -> runCatching { GradeScale.valueOf(raw) }.getOrNull() }
                ?: GradeScale.V_SCALE,
            dynamicColorEnabled = prefs[KEY_DYNAMIC_COLOR] ?: false,
            audioCuesEnabled = prefs[KEY_AUDIO_CUES] ?: true,
            keepScreenOn = prefs[KEY_KEEP_SCREEN_ON] ?: true,
            proPreviewOverride = prefs[KEY_PRO_PREVIEW] ?: false,
            bodyWeightKg = (prefs[KEY_BODY_WEIGHT_KG] ?: 70f).coerceIn(35f, 160f),
            lastSyncEpochMs = prefs[KEY_LAST_SYNC_MS],
        )
    }

    suspend fun getSnapshot(): UserSettings = withContext(Dispatchers.IO) {
        settingsFlow.first()
    }

    suspend fun setPreferredScale(scale: GradeScale) = withContext(Dispatchers.IO) {
        dataStore.edit { it[KEY_GRADE_SCALE] = scale.name }
    }

    suspend fun setDynamicColorEnabled(enabled: Boolean) = withContext(Dispatchers.IO) {
        dataStore.edit { it[KEY_DYNAMIC_COLOR] = enabled }
    }

    suspend fun setAudioCuesEnabled(enabled: Boolean) = withContext(Dispatchers.IO) {
        dataStore.edit { it[KEY_AUDIO_CUES] = enabled }
    }

    suspend fun setKeepScreenOn(enabled: Boolean) = withContext(Dispatchers.IO) {
        dataStore.edit { it[KEY_KEEP_SCREEN_ON] = enabled }
    }

    suspend fun setProPreviewOverride(enabled: Boolean) = withContext(Dispatchers.IO) {
        dataStore.edit { it[KEY_PRO_PREVIEW] = enabled }
    }

    suspend fun setBodyWeightKg(weightKg: Float) = withContext(Dispatchers.IO) {
        dataStore.edit { it[KEY_BODY_WEIGHT_KG] = weightKg.coerceIn(35f, 160f) }
    }

    suspend fun setLastSyncEpochMs(epochMs: Long) = withContext(Dispatchers.IO) {
        dataStore.edit { it[KEY_LAST_SYNC_MS] = epochMs }
    }

    private companion object {
        val KEY_GRADE_SCALE = stringPreferencesKey("preferred_grade_scale")
        val KEY_DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color_enabled")
        val KEY_AUDIO_CUES = booleanPreferencesKey("audio_cues_enabled")
        val KEY_KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
        val KEY_PRO_PREVIEW = booleanPreferencesKey("pro_preview_override")
        val KEY_BODY_WEIGHT_KG = floatPreferencesKey("body_weight_kg")
        val KEY_LAST_SYNC_MS = longPreferencesKey("last_sync_epoch_ms")
    }
}
