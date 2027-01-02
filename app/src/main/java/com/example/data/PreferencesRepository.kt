package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AudioRoute
import com.example.model.AuditEvent
import com.example.model.AuditEventType
import com.example.model.DisplayPreset
import com.example.model.DockSide
import com.example.model.FavoriteDestination
import com.example.model.LanguagePreference
import com.example.model.LinkMode
import com.example.model.PersistedSettings
import com.example.model.ThemePreference
import com.example.model.defaultFavoriteDestinations
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.autoLinkDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "autolink5_preferences"
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val LAST_TRIP_MODE = stringPreferencesKey("last_trip_mode")
        val LAST_TRIP_TIMESTAMP = stringPreferencesKey("last_trip_timestamp")
        val LAST_TRIP_WAS_ACTIVE = booleanPreferencesKey("last_trip_was_active")
        val PREFERRED_BT_ADDRESS = stringPreferencesKey("preferred_bt_address")
        val PREFERRED_BT_NAME = stringPreferencesKey("preferred_bt_name")
        val THEME_PREF = stringPreferencesKey("theme_pref")
        val LANGUAGE_PREF = stringPreferencesKey("language_pref")
        val DOCK_SIDE = stringPreferencesKey("dock_side")
        val AUDIO_ROUTE = stringPreferencesKey("audio_route")
        val DISPLAY_PRESET = stringPreferencesKey("display_preset")
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
        val RECOMMEND_5GHZ = booleanPreferencesKey("recommend_5ghz")
        val NOTIFY_USB_ONLY = booleanPreferencesKey("notify_usb_only")
        val VOICE_ANNOUNCEMENTS = booleanPreferencesKey("voice_announcements")
        val HIDDEN_APP_PACKAGES = stringSetPreferencesKey("hidden_app_packages")
        val SHOW_CUSTOM_APPS_ONLY = booleanPreferencesKey("show_custom_apps_only")
        val RECENT_APP_PACKAGES = stringPreferencesKey("recent_app_packages")
        val DEFAULT_MAP_PACKAGE = stringPreferencesKey("default_map_package")
        val DEFAULT_MUSIC_PACKAGE = stringPreferencesKey("default_music_package")
        val FLOATING_DOCK_ENABLED = booleanPreferencesKey("floating_dock_enabled")
        val FLOATING_RETURN_BUBBLE_ENABLED = booleanPreferencesKey("floating_return_bubble_enabled")
        val FAVORITE_DESTINATIONS = stringPreferencesKey("favorite_destinations_raw")
        val AUDIT_LOG_RAW = stringPreferencesKey("audit_log_raw")
    }

    val settingsFlow: Flow<PersistedSettings> = context.autoLinkDataStore.data.map { prefs ->
        mapSettings(prefs)
    }

    val auditLogFlow: Flow<List<AuditEvent>> = context.autoLinkDataStore.data.map { prefs ->
        deserializeAuditLog(prefs[Keys.AUDIT_LOG_RAW].orEmpty())
    }

    suspend fun getSnapshot(): Pair<PersistedSettings, List<AuditEvent>> {
        val prefs = context.autoLinkDataStore.data.first()
        return mapSettings(prefs) to deserializeAuditLog(prefs[Keys.AUDIT_LOG_RAW].orEmpty())
    }

    private fun mapSettings(prefs: Preferences): PersistedSettings {
        val recents = prefs[Keys.RECENT_APP_PACKAGES].orEmpty()
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        val favoritesRaw = prefs[Keys.FAVORITE_DESTINATIONS].orEmpty()
        val favorites = if (favoritesRaw.isBlank()) {
            defaultFavoriteDestinations()
        } else {
            deserializeFavorites(favoritesRaw).ifEmpty { defaultFavoriteDestinations() }
        }
        return PersistedSettings(
            lastTripMode = prefs[Keys.LAST_TRIP_MODE]?.let { safeEnum<LinkMode>(it) },
            lastTripTimestamp = prefs[Keys.LAST_TRIP_TIMESTAMP],
            lastTripWasActive = prefs[Keys.LAST_TRIP_WAS_ACTIVE] ?: false,
            preferredBtAddress = prefs[Keys.PREFERRED_BT_ADDRESS] ?: "",
            preferredBtName = prefs[Keys.PREFERRED_BT_NAME] ?: "",
            themePreference = prefs[Keys.THEME_PREF]?.let { safeEnum<ThemePreference>(it) }
                ?: ThemePreference.DARK,
            languagePreference = prefs[Keys.LANGUAGE_PREF]?.let { safeEnum<LanguagePreference>(it) }
                ?: LanguagePreference.SPANISH,
            dockSide = prefs[Keys.DOCK_SIDE]?.let { safeEnum<DockSide>(it) } ?: DockSide.LEFT,
            audioRoute = prefs[Keys.AUDIO_ROUTE]?.let { safeEnum<AudioRoute>(it) }
                ?: AudioRoute.BLUETOOTH_A2DP,
            displayPreset = prefs[Keys.DISPLAY_PRESET]?.let { safeEnum<DisplayPreset>(it) }
                ?: DisplayPreset.ORIGINAL,
            keepScreenOnWhileActive = prefs[Keys.KEEP_SCREEN_ON] ?: true,
            recommend5GhzHotspot = prefs[Keys.RECOMMEND_5GHZ] ?: true,
            notifyUsbOnly = prefs[Keys.NOTIFY_USB_ONLY] ?: true,
            voiceAnnouncementsEnabled = prefs[Keys.VOICE_ANNOUNCEMENTS] ?: true,
            hiddenAppPackages = prefs[Keys.HIDDEN_APP_PACKAGES] ?: emptySet(),
            showCustomAppsOnly = prefs[Keys.SHOW_CUSTOM_APPS_ONLY] ?: false,
            recentAppPackages = recents,
            defaultMapPackage = prefs[Keys.DEFAULT_MAP_PACKAGE] ?: "",
            defaultMusicPackage = prefs[Keys.DEFAULT_MUSIC_PACKAGE] ?: "",
            floatingDockEnabled = prefs[Keys.FLOATING_DOCK_ENABLED] ?: false,
            floatingReturnBubbleEnabled = prefs[Keys.FLOATING_RETURN_BUBBLE_ENABLED] ?: true,
            favoriteDestinations = favorites,
        )
    }

    suspend fun recordTripUsage(mode: LinkMode, timestamp: String) {
        context.autoLinkDataStore.edit { prefs ->
            prefs[Keys.LAST_TRIP_MODE] = mode.name
            prefs[Keys.LAST_TRIP_TIMESTAMP] = timestamp
            prefs[Keys.LAST_TRIP_WAS_ACTIVE] = true
        }
    }

    suspend fun setPreferredBluetoothDevice(name: String, address: String) {
        context.autoLinkDataStore.edit { prefs ->
            prefs[Keys.PREFERRED_BT_NAME] = name
            prefs[Keys.PREFERRED_BT_ADDRESS] = address
        }
    }

    suspend fun updateThemePreference(pref: ThemePreference) {
        context.autoLinkDataStore.edit { prefs -> prefs[Keys.THEME_PREF] = pref.name }
    }

    suspend fun updateLanguagePreference(pref: LanguagePreference) {
        context.autoLinkDataStore.edit { prefs -> prefs[Keys.LANGUAGE_PREF] = pref.name }
    }

    suspend fun updateDockSide(side: DockSide) {
        context.autoLinkDataStore.edit { prefs -> prefs[Keys.DOCK_SIDE] = side.name }
    }

    suspend fun updateAudioRoute(route: AudioRoute) {
        context.autoLinkDataStore.edit { prefs -> prefs[Keys.AUDIO_ROUTE] = route.name }
    }

    suspend fun updateDisplayPreset(preset: DisplayPreset) {
        context.autoLinkDataStore.edit { prefs -> prefs[Keys.DISPLAY_PRESET] = preset.name }
    }

    suspend fun updateKeepScreenOn(enabled: Boolean) {
        context.autoLinkDataStore.edit { prefs -> prefs[Keys.KEEP_SCREEN_ON] = enabled }
    }

    suspend fun updateRecommend5Ghz(enabled: Boolean) {
        context.autoLinkDataStore.edit { prefs -> prefs[Keys.RECOMMEND_5GHZ] = enabled }
    }

    suspend fun updateNotifyUsbOnly(enabled: Boolean) {
        context.autoLinkDataStore.edit { prefs -> prefs[Keys.NOTIFY_USB_ONLY] = enabled }
    }

    suspend fun updateVoiceAnnouncements(enabled: Boolean) {
        context.autoLinkDataStore.edit { prefs -> prefs[Keys.VOICE_ANNOUNCEMENTS] = enabled }
    }

    suspend fun updateHiddenAppPackages(packages: Set<String>) {
        context.autoLinkDataStore.edit { prefs -> prefs[Keys.HIDDEN_APP_PACKAGES] = packages }
    }

    suspend fun updateShowCustomAppsOnly(customOnly: Boolean) {
        context.autoLinkDataStore.edit { prefs -> prefs[Keys.SHOW_CUSTOM_APPS_ONLY] = customOnly }
    }

    suspend fun updateRecentAppPackages(packages: List<String>) {
        context.autoLinkDataStore.edit { prefs ->
            prefs[Keys.RECENT_APP_PACKAGES] = packages.distinct().take(6).joinToString(",")
        }
    }

    suspend fun updateDefaultMapPackage(pkg: String) {
        context.autoLinkDataStore.edit { prefs -> prefs[Keys.DEFAULT_MAP_PACKAGE] = pkg }
    }

    suspend fun updateDefaultMusicPackage(pkg: String) {
        context.autoLinkDataStore.edit { prefs -> prefs[Keys.DEFAULT_MUSIC_PACKAGE] = pkg }
    }

    suspend fun updateFloatingDockEnabled(enabled: Boolean) {
        context.autoLinkDataStore.edit { prefs -> prefs[Keys.FLOATING_DOCK_ENABLED] = enabled }
    }

    suspend fun updateFloatingReturnBubbleEnabled(enabled: Boolean) {
        context.autoLinkDataStore.edit { prefs -> prefs[Keys.FLOATING_RETURN_BUBBLE_ENABLED] = enabled }
    }

    suspend fun updateFavoriteDestinations(destinations: List<FavoriteDestination>) {
        context.autoLinkDataStore.edit { prefs ->
            prefs[Keys.FAVORITE_DESTINATIONS] = serializeFavorites(destinations)
        }
    }

    suspend fun appendAuditEvent(event: AuditEvent) {
        context.autoLinkDataStore.edit { prefs ->
            val current = deserializeAuditLog(prefs[Keys.AUDIT_LOG_RAW].orEmpty())
            val updated = (listOf(event) + current).take(MAX_AUDIT_ENTRIES)
            prefs[Keys.AUDIT_LOG_RAW] = serializeAuditLog(updated)
        }
    }

    suspend fun clearAuditLog() {
        context.autoLinkDataStore.edit { prefs -> prefs[Keys.AUDIT_LOG_RAW] = "" }
    }

    private fun serializeFavorites(items: List<FavoriteDestination>): String {
        return items.joinToString(separator = RECORD_SEP) { dest ->
            val cleanLabel = dest.label.replace(FIELD_SEP, " ").replace(RECORD_SEP, " ")
            val cleanQuery = dest.query.replace(FIELD_SEP, " ").replace(RECORD_SEP, " ")
            listOf(dest.id, cleanLabel, cleanQuery, dest.iconKey).joinToString(FIELD_SEP)
        }
    }

    private fun deserializeFavorites(raw: String): List<FavoriteDestination> {
        if (raw.isBlank()) return emptyList()
        return raw.split(RECORD_SEP).mapNotNull { row ->
            val parts = row.split(FIELD_SEP, limit = 4)
            if (parts.size == 4) {
                FavoriteDestination(
                    id = parts[0],
                    label = parts[1],
                    query = parts[2],
                    iconKey = parts[3],
                )
            } else {
                null
            }
        }
    }

    private fun serializeAuditLog(events: List<AuditEvent>): String {
        return events.joinToString(separator = RECORD_SEP) { event ->
            val cleanMsg = event.message.replace(FIELD_SEP, " ").replace(RECORD_SEP, " ")
            listOf(event.timestamp, event.type.name, cleanMsg).joinToString(FIELD_SEP)
        }
    }

    private fun deserializeAuditLog(raw: String): List<AuditEvent> {
        if (raw.isBlank()) return emptyList()
        return raw.split(RECORD_SEP).mapNotNull { row ->
            val parts = row.split(FIELD_SEP, limit = 3)
            if (parts.size == 3) {
                val type = safeEnum<AuditEventType>(parts[1]) ?: AuditEventType.SYSTEM_INFO
                AuditEvent(timestamp = parts[0], type = type, message = parts[2])
            } else {
                null
            }
        }
    }

    private inline fun <reified T : Enum<T>> safeEnum(name: String): T? {
        return runCatching { enumValueOf<T>(name) }.getOrNull()
    }

    companion object {
        private const val MAX_AUDIT_ENTRIES = 40
        private const val FIELD_SEP = "\u001F"
        private const val RECORD_SEP = "\u001E"
    }
}
