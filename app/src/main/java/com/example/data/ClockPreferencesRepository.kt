package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.clockDataStore: DataStore<Preferences> by preferencesDataStore(name = "simply_clock_prefs")

data class ClockPreferences(
    val is24Hour: Boolean = false,
    val showSeconds: Boolean = true,
    val smoothSecondHand: Boolean = true,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val savedZoneIds: List<String> = DEFAULT_WORLD_ZONES
)

val DEFAULT_WORLD_ZONES = listOf(
    "America/New_York",
    "Europe/London",
    "Asia/Tokyo"
)

class ClockPreferencesRepository(private val context: Context) {

    private object Keys {
        val IS_24_HOUR = booleanPreferencesKey("is_24_hour")
        val SHOW_SECONDS = booleanPreferencesKey("show_seconds")
        val SMOOTH_SECOND_HAND = booleanPreferencesKey("smooth_second_hand")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val SAVED_ZONE_IDS = stringPreferencesKey("saved_zone_ids")
    }

    val preferencesFlow: Flow<ClockPreferences> = context.clockDataStore.data.map { prefs ->
        val themeMode = prefs[Keys.THEME_MODE]?.let { name ->
            ThemeMode.entries.firstOrNull { it.name == name }
        } ?: ThemeMode.SYSTEM

        val zonesRaw = prefs[Keys.SAVED_ZONE_IDS]
        val savedZones = if (zonesRaw == null) {
            DEFAULT_WORLD_ZONES
        } else if (zonesRaw.isBlank()) {
            emptyList()
        } else {
            zonesRaw.split("|").filter { it.isNotBlank() }
        }

        ClockPreferences(
            is24Hour = prefs[Keys.IS_24_HOUR] ?: false,
            showSeconds = prefs[Keys.SHOW_SECONDS] ?: true,
            smoothSecondHand = prefs[Keys.SMOOTH_SECOND_HAND] ?: true,
            themeMode = themeMode,
            savedZoneIds = savedZones
        )
    }

    suspend fun setIs24Hour(is24Hour: Boolean) {
        context.clockDataStore.edit { it[Keys.IS_24_HOUR] = is24Hour }
    }

    suspend fun setShowSeconds(showSeconds: Boolean) {
        context.clockDataStore.edit { it[Keys.SHOW_SECONDS] = showSeconds }
    }

    suspend fun setSmoothSecondHand(smooth: Boolean) {
        context.clockDataStore.edit { it[Keys.SMOOTH_SECOND_HAND] = smooth }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.clockDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun addWorldZone(zoneId: String) {
        context.clockDataStore.edit { prefs ->
            val current = parseZones(prefs[Keys.SAVED_ZONE_IDS])
            if (zoneId !in current) {
                prefs[Keys.SAVED_ZONE_IDS] = (current + zoneId).joinToString("|")
            }
        }
    }

    suspend fun removeWorldZone(zoneId: String) {
        context.clockDataStore.edit { prefs ->
            val current = parseZones(prefs[Keys.SAVED_ZONE_IDS])
            prefs[Keys.SAVED_ZONE_IDS] = current.filterNot { it == zoneId }.joinToString("|")
        }
    }

    private fun parseZones(raw: String?): List<String> = when {
        raw == null -> DEFAULT_WORLD_ZONES
        raw.isBlank() -> emptyList()
        else -> raw.split("|").filter { it.isNotBlank() }
    }
}
