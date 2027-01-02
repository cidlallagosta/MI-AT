package com.example.model

import androidx.compose.ui.graphics.ImageBitmap
import com.example.autofix.CrashReportRecord
import com.example.autofix.GitHubConfigStatus
import com.example.autofix.UpdateUiState

enum class LinkMode(
    val title: String,
    val badge: String,
    val shortLabel: String,
    val instruction: String,
) {
    ANDROID_AUTO(
        title = "MI🤖AT",
        badge = "Android Auto / CarPlay",
        shortLabel = "Android Auto",
        instruction = "Vincula tu teléfono por USB o Bluetooth y pulsa Activar cuando quieras iniciar la consola."
    ),
    WIRED_MIRROR(
        title = "Espejo por Cable",
        badge = "USB Mirroring",
        shortLabel = "Espejo USB",
        instruction = "Conecta el cable USB para preparar la pantalla y pulsa Activar para iniciar el modo espejo."
    ),
    WIRELESS_MIRROR(
        title = "Espejo Inalámbrico",
        badge = "Wi-Fi 5G / Cast",
        shortLabel = "Espejo Wi-Fi",
        instruction = "Usa una red Wi-Fi de 5 GHz o proyección Cast y pulsa Activar cuando estés listo."
    );

    val isMirror: Boolean
        get() = this == WIRED_MIRROR || this == WIRELESS_MIRROR

    fun togglePrimaryMode(): LinkMode = when (this) {
        ANDROID_AUTO -> WIRED_MIRROR
        WIRED_MIRROR, WIRELESS_MIRROR -> ANDROID_AUTO
    }

    fun toggleMirrorTransport(): LinkMode = when (this) {
        WIRED_MIRROR -> WIRELESS_MIRROR
        WIRELESS_MIRROR -> WIRED_MIRROR
        ANDROID_AUTO -> WIRELESS_MIRROR
    }
}

enum class AppScreen {
    HUB,
    ACTIVE_CONSOLE,
    SETTINGS,
    DIAGNOSTICS,
    SAFE_MODE,
}

enum class CoolwalkViewMode {
    DASHBOARD,
    APP_DRAWER,
}

data class FavoriteDestination(
    val id: String,
    val label: String,
    val query: String,
    val iconKey: String = "place",
)

data class ActiveMediaState(
    val title: String = "",
    val artist: String = "",
    val appLabel: String = "",
    val packageName: String? = null,
    val isPlaying: Boolean = false,
    val hasActiveSession: Boolean = false,
    val albumArt: ImageBitmap? = null,
)

enum class ThemePreference(val label: String) {
    DARK("Nocturno"),
    LIGHT("Diurno"),
    SYSTEM("Sistema"),
}

enum class LanguagePreference {
    SPANISH,
    SYSTEM_DEFAULT,
}

enum class DockSide(val label: String) {
    LEFT("Conductor Izq."),
    RIGHT("Conductor Der."),
}

enum class AudioRoute(val label: String, val detail: String) {
    BLUETOOTH_A2DP("Bluetooth A2DP", "Audio estéreo del coche"),
    MEDIA_DEFAULT("Sistema", "Salida multimedia actual"),
    SPEAKER("Altavoz", "Altavoz del teléfono"),
}

enum class DisplayPreset(val label: String, val aspectInfo: String) {
    ORIGINAL("Original", "16:9 estándar"),
    WIDE("Panorámica", "12.3\" ultra-ancha"),
    COMPACT("Compacta", "Cuadrícula ampliada"),
}

data class BtDeviceItem(
    val name: String,
    val address: String,
    val isSelectedCar: Boolean = false,
)

data class UsbDeviceItem(
    val productName: String,
    val vendorId: Int,
    val productId: Int,
    val isAccessory: Boolean = false,
)

data class InstalledAppInfo(
    val packageName: String,
    val activityName: String,
    val label: String,
    val isSystemApp: Boolean = false,
)

enum class AuditEventType(val label: String) {
    MANUAL_ACTIVATION("ACTIVADO"),
    MANUAL_DEACTIVATION("FINALIZADO"),
    AUTO_START_BLOCKED("AUTO BLOQUEADO"),
    MODE_SWITCH("MODO"),
    SYSTEM_INFO("INFO"),
}

data class AuditEvent(
    val timestamp: String,
    val type: AuditEventType,
    val message: String,
)

data class DeviceTelemetry(
    val btAdapterName: String = "Sin permiso BT",
    val btEnabled: Boolean = false,
    val hasBtPermission: Boolean = false,
    val bondedDevices: List<BtDeviceItem> = emptyList(),
    val connectedBtName: String? = null,
    val usbDevices: List<UsbDeviceItem> = emptyList(),
    val wifiConnected: Boolean = false,
    val wifiBandLabel: String = "Sin Wi-Fi",
    val isWifi5Ghz: Boolean = false,
    val wifiLinkSpeedMbps: Int = 0,
    val wifiSignalPercent: Int = 0,
    val batteryPercent: Int = 0,
    val isCharging: Boolean = false,
    val mediaVolume: Int = 0,
    val mediaMaxVolume: Int = 15,
)

data class PersistedSettings(
    val lastTripMode: LinkMode? = null,
    val lastTripTimestamp: String? = null,
    val lastTripWasActive: Boolean = false,
    val preferredBtAddress: String = "",
    val preferredBtName: String = "",
    val themePreference: ThemePreference = ThemePreference.DARK,
    val languagePreference: LanguagePreference = LanguagePreference.SPANISH,
    val dockSide: DockSide = DockSide.LEFT,
    val audioRoute: AudioRoute = AudioRoute.BLUETOOTH_A2DP,
    val displayPreset: DisplayPreset = DisplayPreset.ORIGINAL,
    val keepScreenOnWhileActive: Boolean = true,
    val recommend5GhzHotspot: Boolean = true,
    val notifyUsbOnly: Boolean = true,
    val voiceAnnouncementsEnabled: Boolean = true,
    val hiddenAppPackages: Set<String> = emptySet(),
    val showCustomAppsOnly: Boolean = false,
    val recentAppPackages: List<String> = emptyList(),
    val defaultMapPackage: String = "",
    val defaultMusicPackage: String = "",
    val floatingDockEnabled: Boolean = false,
    val floatingReturnBubbleEnabled: Boolean = true,
    val favoriteDestinations: List<FavoriteDestination> = defaultFavoriteDestinations(),
)

fun defaultFavoriteDestinations(): List<FavoriteDestination> = listOf(
    FavoriteDestination(id = "home", label = "Casa", query = "Casa", iconKey = "home"),
    FavoriteDestination(id = "work", label = "Trabajo", query = "Trabajo", iconKey = "work"),
    FavoriteDestination(id = "gas", label = "Gasolinera", query = "Gasolinera cercana", iconKey = "gas"),
    FavoriteDestination(id = "fav", label = "Favorito", query = "Centro ciudad", iconKey = "star"),
)

data class AutoLinkUiState(
    val currentScreen: AppScreen = AppScreen.HUB,
    val selectedMode: LinkMode = LinkMode.ANDROID_AUTO,
    // CORE INVARIANT: ALWAYS starts false on launch — never auto-resumed from last trip.
    val isSessionActive: Boolean = false,
    val activeMode: LinkMode? = null,
    val activeSessionStartedAt: String? = null,
    val lastTripResumeBlockedOnLaunch: Boolean = false,
    val settings: PersistedSettings = PersistedSettings(),
    val telemetry: DeviceTelemetry = DeviceTelemetry(),
    val auditLog: List<AuditEvent> = emptyList(),
    val currentTimeText: String = "00:00",
    val statusSnackbar: String? = null,
    val showBtPickerDialog: Boolean = false,
    val isPlayingIndicator: Boolean = false,
    val isSafeMode: Boolean = false,
    val lastCrashSummary: String = "",
    val lastCrashTrace: String = "",
    val githubConfig: GitHubConfigStatus = GitHubConfigStatus(
        repoSlug = "",
        isRepoConfigured = false,
        isTokenConfigured = false,
    ),
    val crashReports: List<CrashReportRecord> = emptyList(),
    val updateState: UpdateUiState = UpdateUiState.Idle,
    val autoCheckUpdatesEnabled: Boolean = true,
    val dismissedUpdateTag: String? = null,
    val isAccSleeping: Boolean = false,
    val isOnline: Boolean = true,
    val isVoiceDucking: Boolean = false,
    val installedApps: List<InstalledAppInfo> = emptyList(),
    val isLoadingApps: Boolean = false,
    val showCustomizeAppsDialog: Boolean = false,
    val coolwalkViewMode: CoolwalkViewMode = CoolwalkViewMode.DASHBOARD,
    val activeMedia: ActiveMediaState = ActiveMediaState(),
    val isNotificationListenerGranted: Boolean = false,
    val isMediaAccessHintDismissed: Boolean = false,
    val isOverlayPermissionGranted: Boolean = false,
    val showFavoriteEditorDialog: Boolean = false,
    val showDefaultAppPickerFor: String? = null, // "map" | "music" | null
    val linkedMediaPackage: String = "",
)
