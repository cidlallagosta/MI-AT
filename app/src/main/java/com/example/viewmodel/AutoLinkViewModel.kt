package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.provider.Settings
import android.view.KeyEvent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.CarAudioFocusHelper
import com.example.autofix.AppUpdateManager
import com.example.autofix.CrashRecoveryManager
import com.example.autofix.ReleaseInfo
import com.example.autofix.UpdateUiState
import androidx.compose.ui.graphics.ImageBitmap
import com.example.data.HardwareStatusMonitor
import com.example.data.InstalledAppsRepository
import com.example.data.PreferencesRepository
import com.example.media.ActiveMediaMonitor
import com.example.model.AppScreen
import com.example.power.AccSleepAndNetworkMonitor
import com.example.model.AudioRoute
import com.example.model.AuditEvent
import com.example.model.AuditEventType
import com.example.model.AutoLinkUiState
import com.example.model.CoolwalkViewMode
import com.example.model.DisplayPreset
import com.example.model.DockSide
import com.example.model.FavoriteDestination
import com.example.model.LanguagePreference
import com.example.model.LinkMode
import com.example.model.ThemePreference
import com.example.overlay.FloatingDockService
import com.example.overlay.FloatingReturnBubbleService
import com.example.util.LocaleHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AutoLinkViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PreferencesRepository(application.applicationContext)
    private val installedAppsRepository = InstalledAppsRepository(application.applicationContext)

    private val hardwareMonitor = HardwareStatusMonitor(
        context = application.applicationContext,
        onExternalDeviceSignal = { source, detail ->
            handleExternalConnectionSignal(source, detail)
        },
    )

    private val audioFocusHelper = CarAudioFocusHelper(
        context = application.applicationContext,
        onStatusChange = { ducking ->
            _uiState.update { it.copy(isVoiceDucking = ducking) }
        },
    )

    private val accSleepMonitor = AccSleepAndNetworkMonitor(
        context = application.applicationContext,
        onAccSleep = { handleAccOffSleep() },
        onAccWake = { handleAccOnWake() },
        onNetworkChanged = { online -> handleNetworkStateChanged(online) },
    )

    private val activeMediaMonitor = ActiveMediaMonitor(
        context = application.applicationContext,
        onMediaStateChanged = { mediaState ->
            _uiState.update { it.copy(activeMedia = mediaState) }
        },
    )

    private val _uiState = MutableStateFlow(
        AutoLinkUiState(
            currentTimeText = formatClockNow(),
            isSessionActive = false,
            activeMode = null,
            currentScreen = AppScreen.HUB,
        )
    )
    val uiState: StateFlow<AutoLinkUiState> = _uiState.asStateFlow()

    companion object {
        private const val OTA_PREFS_NAME = "miat_ota_prefs"
        private const val KEY_AUTO_CHECK_UPDATES = "auto_check_updates"
        private const val AUTO_UPDATE_CHECK_COOLDOWN_MS = 3 * 60_000L

        private const val MEDIA_PREFS_NAME = "miat_media_prefs"
        private const val KEY_LINKED_MEDIA_PACKAGE = "linked_media_package"
        private const val KEY_MEDIA_HINT_DISMISSED = "media_access_hint_dismissed"
        const val AUDIBLE_PACKAGE = "com.audible.application"
    }

    private val otaPrefs = application.applicationContext.getSharedPreferences(
        OTA_PREFS_NAME,
        Context.MODE_PRIVATE,
    )

    private val mediaPrefs = application.applicationContext.getSharedPreferences(
        MEDIA_PREFS_NAME,
        Context.MODE_PRIVATE,
    )

    private var lastAutoUpdateCheckMs: Long = 0L

    init {
        hardwareMonitor.startListening()
        accSleepMonitor.start()
        activeMediaMonitor.start()
        val appCtx = getApplication<Application>().applicationContext
        val safeModeOnBoot = CrashRecoveryManager.isSafeModeActive(appCtx)
        val (lastSummary, lastTrace) = CrashRecoveryManager.getLastCrashInfo(appCtx)
        val ghConfig = CrashRecoveryManager.getGitHubConfig()
        val savedReports = CrashRecoveryManager.loadReports(appCtx)
        val onlineNow = accSleepMonitor.isCurrentlyOnline()
        val autoCheckEnabled = otaPrefs.getBoolean(KEY_AUTO_CHECK_UPDATES, true)
        val notifGranted = activeMediaMonitor.isPermissionGranted()
        val overlayGranted = Settings.canDrawOverlays(appCtx)
        val initialLinkedMedia = resolveInitialLinkedMediaPackage(appCtx)
        val hintDismissed = mediaPrefs.getBoolean(KEY_MEDIA_HINT_DISMISSED, false)
        activeMediaMonitor.setPreferredPackage(initialLinkedMedia)

        _uiState.update { state ->
            state.copy(
                currentScreen = if (safeModeOnBoot) AppScreen.SAFE_MODE else AppScreen.HUB,
                isSafeMode = safeModeOnBoot,
                lastCrashSummary = lastSummary,
                lastCrashTrace = lastTrace,
                githubConfig = ghConfig,
                crashReports = savedReports,
                isOnline = onlineNow,
                autoCheckUpdatesEnabled = autoCheckEnabled,
                isNotificationListenerGranted = notifGranted,
                isMediaAccessHintDismissed = hintDismissed,
                isOverlayPermissionGranted = overlayGranted,
                linkedMediaPackage = initialLinkedMedia,
            )
        }

        // Only clear the startup crash counter after staying alive cleanly for 8 seconds
        if (!safeModeOnBoot) {
            viewModelScope.launch {
                delay(8_000L)
                CrashRecoveryManager.markStartupHealthy(appCtx)
            }
        }

        viewModelScope.launch {
            val (persisted, existingLog) = repository.getSnapshot()
            val telemetry = hardwareMonitor.readTelemetry(persisted.preferredBtAddress)

            // CORE PREMISE: Even if the previous trip used MI🤖AT, NEVER auto-activate on launch.
            val blockedLastTrip = persisted.lastTripWasActive && persisted.lastTripMode != null
            val initialMode = persisted.lastTripMode ?: LinkMode.ANDROID_AUTO

            _uiState.update { state ->
                state.copy(
                    selectedMode = initialMode,
                    isSessionActive = false,
                    activeMode = null,
                    currentScreen = if (state.isSafeMode) AppScreen.SAFE_MODE else AppScreen.HUB,
                    lastTripResumeBlockedOnLaunch = blockedLastTrip,
                    settings = persisted,
                    telemetry = telemetry,
                    auditLog = existingLog,
                )
            }

            if (blockedLastTrip) {
                logEvent(
                    type = AuditEventType.AUTO_START_BLOCKED,
                    message = "Inicio automático bloqueado: se usó ${persisted.lastTripMode?.shortLabel} en el último viaje."
                )
            }
        }

        // Observe persisted settings and audit log updates reactively
        viewModelScope.launch {
            repository.settingsFlow.collect { settings ->
                _uiState.update { state ->
                    val effectiveMedia = state.linkedMediaPackage.ifBlank { settings.defaultMusicPackage }
                    state.copy(
                        settings = settings,
                        linkedMediaPackage = effectiveMedia,
                    )
                }
                FloatingDockService.sync(
                    context = appCtx,
                    enabled = settings.floatingDockEnabled,
                    recents = settings.recentAppPackages,
                )
                FloatingReturnBubbleService.sync(
                    context = appCtx,
                    enabled = settings.floatingReturnBubbleEnabled,
                    linkedMediaPackage = _uiState.value.linkedMediaPackage,
                )
            }
        }
        viewModelScope.launch {
            repository.auditLogFlow.collect { events ->
                _uiState.update { it.copy(auditLog = events) }
            }
        }

        // Preload installed launchable apps on IO thread for instant drawer opening
        refreshInstalledApps()

        // Check GitHub Releases silently at startup when auto-check is enabled
        if (autoCheckEnabled && onlineNow && ghConfig.canCheckReleases) {
            checkForUpdatesOnStartupOrReconnect()
        }

        // Lightweight clock & hardware telemetry refresh loop (pauses cleanly on ACC OFF)
        viewModelScope.launch {
            while (isActive) {
                if (!_uiState.value.isAccSleeping) {
                    refreshTelemetry()
                    refreshAutoFixReports()
                    _uiState.update { it.copy(currentTimeText = formatClockNow()) }
                }
                delay(5_000L)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        hardwareMonitor.stopListening()
        accSleepMonitor.stop()
        activeMediaMonitor.stop()
        audioFocusHelper.release()
    }

    private fun handleAccOffSleep() {
        if (_uiState.value.isAccSleeping) return
        _uiState.update { it.copy(isAccSleeping = true) }
        hardwareMonitor.stopListening()
        audioFocusHelper.stopSpeakingAndReleaseFocus()
        logEvent(
            AuditEventType.SYSTEM_INFO,
            "ACC OFF · Sensores y audio en pausa para ahorrar batería."
        )
    }

    private fun handleAccOnWake() {
        if (!_uiState.value.isAccSleeping) return
        val onlineNow = accSleepMonitor.isCurrentlyOnline()
        _uiState.update {
            it.copy(
                isAccSleeping = false,
                isOnline = onlineNow,
                currentTimeText = formatClockNow(),
            )
        }
        hardwareMonitor.startListening()
        refreshTelemetry()
        CrashRecoveryManager.enqueueUploadWorker(getApplication<Application>().applicationContext)
        if (onlineNow) {
            checkForUpdatesOnStartupOrReconnect()
        }
        logEvent(
            AuditEventType.SYSTEM_INFO,
            "ACC ON · Monitor reanudado (sesión sigue estrictamente manual)."
        )
    }

    private fun handleNetworkStateChanged(online: Boolean) {
        _uiState.update { it.copy(isOnline = online) }
        refreshTelemetry()
        if (online && !_uiState.value.isAccSleeping) {
            CrashRecoveryManager.enqueueUploadWorker(getApplication<Application>().applicationContext)
            checkForUpdatesOnStartupOrReconnect()
            logEvent(AuditEventType.SYSTEM_INFO, "Red reconectada · Cola de reportes y Releases verificados.")
        }
    }

    fun onAppResumed() {
        val appCtx = getApplication<Application>().applicationContext
        val onlineNow = accSleepMonitor.isCurrentlyOnline()
        val notifGranted = activeMediaMonitor.isPermissionGranted()
        val overlayGranted = Settings.canDrawOverlays(appCtx)
        val refreshedLinked = if (_uiState.value.linkedMediaPackage.isBlank()) {
            resolveInitialLinkedMediaPackage(appCtx)
        } else {
            _uiState.value.linkedMediaPackage
        }
        activeMediaMonitor.setPreferredPackage(refreshedLinked)
        _uiState.update {
            it.copy(
                isOnline = onlineNow,
                isNotificationListenerGranted = notifGranted,
                isOverlayPermissionGranted = overlayGranted,
                linkedMediaPackage = refreshedLinked,
            )
        }
        activeMediaMonitor.refresh()
        FloatingDockService.sync(
            context = appCtx,
            enabled = _uiState.value.settings.floatingDockEnabled,
            recents = _uiState.value.settings.recentAppPackages,
        )
        FloatingReturnBubbleService.sync(
            context = appCtx,
            enabled = _uiState.value.settings.floatingReturnBubbleEnabled,
            linkedMediaPackage = refreshedLinked,
        )
        if (_uiState.value.autoCheckUpdatesEnabled && onlineNow && !_uiState.value.isAccSleeping) {
            checkForUpdatesOnStartupOrReconnect()
        }
    }

    fun setAutoCheckUpdatesEnabled(enabled: Boolean) {
        otaPrefs.edit().putBoolean(KEY_AUTO_CHECK_UPDATES, enabled).apply()
        _uiState.update { it.copy(autoCheckUpdatesEnabled = enabled) }
    }

    fun dismissUpdateBanner() {
        val tag = when (val upd = _uiState.value.updateState) {
            is UpdateUiState.UpdateAvailable -> upd.release.tagName
            is UpdateUiState.Downloading -> upd.release.tagName
            is UpdateUiState.ReadyToInstall -> upd.release.tagName
            else -> null
        }
        if (tag != null) {
            _uiState.update { it.copy(dismissedUpdateTag = tag) }
        }
    }

    private fun checkForUpdatesOnStartupOrReconnect() {
        if (!_uiState.value.autoCheckUpdatesEnabled) return
        val currentUpd = _uiState.value.updateState
        if (
            currentUpd is UpdateUiState.Checking ||
            currentUpd is UpdateUiState.Downloading ||
            currentUpd is UpdateUiState.ReadyToInstall ||
            currentUpd is UpdateUiState.UpdateAvailable
        ) {
            return
        }
        val cfg = CrashRecoveryManager.getGitHubConfig()
        if (!cfg.canCheckReleases) return
        val now = System.currentTimeMillis()
        if (now - lastAutoUpdateCheckMs < AUTO_UPDATE_CHECK_COOLDOWN_MS) return
        lastAutoUpdateCheckMs = now
        viewModelScope.launch {
            AppUpdateManager.checkLatestRelease().onSuccess { release ->
                if (release.isNewerThanCurrent && release.apkDownloadUrl != null) {
                    _uiState.update { state ->
                        val nextDismissed = if (state.dismissedUpdateTag == release.tagName) {
                            state.dismissedUpdateTag
                        } else {
                            null
                        }
                        state.copy(
                            updateState = UpdateUiState.UpdateAvailable(release),
                            dismissedUpdateTag = nextDismissed,
                        )
                    }
                }
            }
        }
    }

    fun requestVoiceFocusBriefly() {
        audioFocusHelper.requestDuckingFocus()
        viewModelScope.launch {
            delay(2_500L)
            audioFocusHelper.abandonFocus()
        }
    }

    fun speakIfEnabled(message: String) {
        if (!_uiState.value.settings.voiceAnnouncementsEnabled) return
        if (_uiState.value.isAccSleeping) return
        val locale = LocaleHelper.resolveLocale(_uiState.value.settings.languagePreference)
        audioFocusHelper.speakAnnouncement(message, locale)
    }

    fun testVoiceAudioFocus() {
        val locale = LocaleHelper.resolveLocale(_uiState.value.settings.languagePreference)
        val msg = if (locale.language == "en") {
            "Audio focus test active. Radio volume temporarily lowered."
        } else {
            "Prueba de foco de audio activa. Atenuando radio o música del coche."
        }
        audioFocusHelper.speakAnnouncement(msg, locale)
        showSnackbar("Foco de audio temporal (ducking) solicitado al MCU")
    }

    fun updateVoiceAnnouncements(enabled: Boolean) {
        viewModelScope.launch { repository.updateVoiceAnnouncements(enabled) }
    }

    /**
     * External BT/USB signals NEVER activate a session. They only refresh telemetry
     * and record an audit entry confirming the manual-only policy blocked auto-start.
     */
    private fun handleExternalConnectionSignal(source: String, detail: String) {
        refreshTelemetry()
        val type = if (detail.contains("bloqueado", ignoreCase = true) ||
            detail.contains("omitida", ignoreCase = true)
        ) {
            AuditEventType.AUTO_START_BLOCKED
        } else {
            AuditEventType.SYSTEM_INFO
        }
        logEvent(type, "[$source] $detail")
        if (type == AuditEventType.AUTO_START_BLOCKED && !_uiState.value.isSessionActive) {
            showSnackbar("$source detectado · En espera (pulsa Activar si deseas usarlo)")
        }
    }

    fun refreshTelemetry() {
        val selectedBt = _uiState.value.settings.preferredBtAddress
        val latest = hardwareMonitor.readTelemetry(selectedBt)
        _uiState.update { it.copy(telemetry = latest) }
    }

    fun selectModeOnHub(mode: LinkMode) {
        if (_uiState.value.selectedMode == mode) return
        _uiState.update { it.copy(selectedMode = mode) }
        logEvent(AuditEventType.MODE_SWITCH, "Vista previa cambiada a ${mode.shortLabel}.")
    }

    fun togglePrimaryHubMode() {
        val next = _uiState.value.selectedMode.togglePrimaryMode()
        selectModeOnHub(next)
    }

    fun toggleMirrorTransport() {
        val next = _uiState.value.selectedMode.toggleMirrorTransport()
        selectModeOnHub(next)
    }

    /**
     * THE ONLY WAY a car sync / projection session becomes active:
     * direct explicit user tap on the screen.
     */
    fun activateSessionManually(mode: LinkMode = _uiState.value.selectedMode) {
        val now = formatFullTimestamp()
        _uiState.update {
            it.copy(
                selectedMode = mode,
                isSessionActive = true,
                activeMode = mode,
                activeSessionStartedAt = formatClockNow(),
                lastTripResumeBlockedOnLaunch = false,
                currentScreen = AppScreen.ACTIVE_CONSOLE,
                statusSnackbar = "Sesión ${mode.shortLabel} activada manualmente",
            )
        }
        viewModelScope.launch {
            repository.recordTripUsage(mode, now)
            logEvent(
                type = AuditEventType.MANUAL_ACTIVATION,
                message = "Activación manual de ${mode.shortLabel} confirmada en pantalla."
            )
        }
        speakIfEnabled("${mode.shortLabel} activado manualmente.")
    }

    fun deactivateSessionAndReturnToStandby() {
        val previous = _uiState.value.activeMode ?: _uiState.value.selectedMode
        _uiState.update {
            it.copy(
                isSessionActive = false,
                activeMode = null,
                activeSessionStartedAt = null,
                currentScreen = AppScreen.HUB,
                lastTripResumeBlockedOnLaunch = true,
                statusSnackbar = "Viaje finalizado · Próximo inicio permanecerá en espera manual",
            )
        }
        logEvent(
            type = AuditEventType.MANUAL_DEACTIVATION,
            message = "Sesión ${previous.shortLabel} finalizada. Auto-inicio desactivado."
        )
        speakIfEnabled("Sesión finalizada. En espera manual.")
    }

    fun navigateTo(screen: AppScreen) {
        // Guardrail: never enter ACTIVE_CONSOLE unless user manually activated a session
        val target = if (screen == AppScreen.ACTIVE_CONSOLE && !_uiState.value.isSessionActive) {
            AppScreen.HUB
        } else {
            screen
        }
        _uiState.update { it.copy(currentScreen = target) }
        if (target == AppScreen.DIAGNOSTICS || target == AppScreen.SETTINGS) {
            refreshTelemetry()
        }
    }

    fun navigateBack() {
        val state = _uiState.value
        val previous = when (state.currentScreen) {
            AppScreen.SETTINGS -> if (state.isSessionActive) AppScreen.ACTIVE_CONSOLE else AppScreen.HUB
            AppScreen.DIAGNOSTICS -> if (state.isSessionActive) AppScreen.ACTIVE_CONSOLE else AppScreen.HUB
            AppScreen.ACTIVE_CONSOLE -> AppScreen.HUB
            AppScreen.HUB -> AppScreen.HUB
            AppScreen.SAFE_MODE -> AppScreen.SAFE_MODE
        }
        _uiState.update { it.copy(currentScreen = previous) }
    }

    fun simulateCarReconnectTest() {
        val btLabel = _uiState.value.settings.preferredBtName.ifBlank { "Radio del coche (BT)" }
        logEvent(
            type = AuditEventType.AUTO_START_BLOCKED,
            message = "Prueba de reconexión: '$btLabel' detectado. Auto-inicio bloqueado."
        )
        showSnackbar("Auto-inicio bloqueado: el sistema sigue en espera manual")
    }

    fun openBtPicker(open: Boolean) {
        if (open) refreshTelemetry()
        _uiState.update { it.copy(showBtPickerDialog = open) }
    }

    fun selectPreferredBtDevice(name: String, address: String) {
        viewModelScope.launch {
            repository.setPreferredBluetoothDevice(name, address)
            refreshTelemetry()
            logEvent(
                AuditEventType.SYSTEM_INFO,
                "Coche BT seleccionado: $name (solo referencia, nunca auto-inicia)."
            )
            _uiState.update {
                it.copy(
                    showBtPickerDialog = false,
                    statusSnackbar = "Vehículo vinculado: $name (modo manual)",
                )
            }
        }
    }

    fun updateThemePreference(pref: ThemePreference) {
        viewModelScope.launch { repository.updateThemePreference(pref) }
    }

    fun updateLanguagePreference(pref: LanguagePreference) {
        LocaleHelper.syncSystemPerAppLocale(getApplication<Application>().applicationContext, pref)
        viewModelScope.launch { repository.updateLanguagePreference(pref) }
    }

    fun updateDockSide(side: DockSide) {
        viewModelScope.launch { repository.updateDockSide(side) }
    }

    fun updateAudioRoute(route: AudioRoute) {
        viewModelScope.launch {
            repository.updateAudioRoute(route)
            logEvent(AuditEventType.SYSTEM_INFO, "Ruta de audio: ${route.label}")
        }
    }

    fun updateDisplayPreset(preset: DisplayPreset) {
        viewModelScope.launch { repository.updateDisplayPreset(preset) }
    }

    fun updateKeepScreenOn(enabled: Boolean) {
        viewModelScope.launch { repository.updateKeepScreenOn(enabled) }
    }

    fun updateRecommend5Ghz(enabled: Boolean) {
        viewModelScope.launch { repository.updateRecommend5Ghz(enabled) }
    }

    fun updateNotifyUsbOnly(enabled: Boolean) {
        viewModelScope.launch { repository.updateNotifyUsbOnly(enabled) }
    }

    fun clearAuditLog() {
        viewModelScope.launch {
            repository.clearAuditLog()
            showSnackbar("Registro de eventos limpiado")
        }
    }

    fun refreshInstalledApps() {
        if (_uiState.value.isLoadingApps) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingApps = true) }
            val apps = installedAppsRepository.loadLaunchableApps()
            _uiState.update { it.copy(installedApps = apps, isLoadingApps = false) }
        }
    }

    suspend fun loadAppIcon(packageName: String): ImageBitmap? {
        return installedAppsRepository.loadAppIcon(packageName)
    }

    fun setCustomizeAppsDialogVisible(visible: Boolean) {
        if (visible && _uiState.value.installedApps.isEmpty()) {
            refreshInstalledApps()
        }
        _uiState.update { it.copy(showCustomizeAppsDialog = visible) }
    }

    fun toggleAppVisibility(packageName: String) {
        viewModelScope.launch {
            val current = _uiState.value.settings.hiddenAppPackages.toMutableSet()
            if (current.contains(packageName)) {
                current.remove(packageName)
            } else {
                current.add(packageName)
            }
            repository.updateHiddenAppPackages(current)
            if (!_uiState.value.settings.showCustomAppsOnly) {
                repository.updateShowCustomAppsOnly(true)
            }
        }
    }

    fun setShowCustomAppsOnly(customOnly: Boolean) {
        viewModelScope.launch { repository.updateShowCustomAppsOnly(customOnly) }
    }

    fun showAllAppsInDrawer() {
        viewModelScope.launch {
            repository.updateHiddenAppPackages(emptySet())
            repository.updateShowCustomAppsOnly(false)
        }
    }

    fun releaseAudioBeforeExit() {
        audioFocusHelper.stopSpeakingAndReleaseFocus()
        logEvent(AuditEventType.SYSTEM_INFO, "Salida manual de la app MI🤖AT.")
    }

    fun setMediaVolume(volume: Int) {
        hardwareMonitor.setMediaVolume(volume)
        _uiState.update { state ->
            state.copy(telemetry = state.telemetry.copy(mediaVolume = volume))
        }
    }

    fun toggleCoolwalkViewMode() {
        _uiState.update { state ->
            if (state.currentScreen != AppScreen.HUB) {
                state.copy(
                    currentScreen = AppScreen.HUB,
                    coolwalkViewMode = CoolwalkViewMode.DASHBOARD,
                )
            } else {
                val next = if (state.coolwalkViewMode == CoolwalkViewMode.DASHBOARD) {
                    CoolwalkViewMode.APP_DRAWER
                } else {
                    CoolwalkViewMode.DASHBOARD
                }
                state.copy(coolwalkViewMode = next)
            }
        }
    }

    fun showCoolwalkView(mode: CoolwalkViewMode) {
        _uiState.update {
            it.copy(
                currentScreen = AppScreen.HUB,
                coolwalkViewMode = mode,
            )
        }
    }

    fun recordRecentAppLaunch(packageName: String) {
        val selfPkg = getApplication<Application>().packageName
        if (packageName.isBlank() || packageName == selfPkg) return
        val current = _uiState.value.settings.recentAppPackages
        val updated = (listOf(packageName) + current.filterNot { it == packageName }).take(4)
        viewModelScope.launch {
            repository.updateRecentAppPackages(updated)
        }
    }

    fun setDefaultMapPackage(pkg: String) {
        viewModelScope.launch { repository.updateDefaultMapPackage(pkg) }
        _uiState.update { it.copy(showDefaultAppPickerFor = null) }
    }

    fun setDefaultMusicPackage(pkg: String) {
        val cleaned = pkg.trim()
        val appCtx = getApplication<Application>().applicationContext
        mediaPrefs.edit().putString(KEY_LINKED_MEDIA_PACKAGE, cleaned).apply()
        activeMediaMonitor.setPreferredPackage(cleaned)
        FloatingReturnBubbleService.sync(
            context = appCtx,
            enabled = _uiState.value.settings.floatingReturnBubbleEnabled,
            linkedMediaPackage = cleaned,
        )
        viewModelScope.launch { repository.updateDefaultMusicPackage(cleaned) }
        _uiState.update {
            it.copy(
                linkedMediaPackage = cleaned,
                showDefaultAppPickerFor = null,
            )
        }
    }

    fun dismissMediaAccessHint() {
        mediaPrefs.edit().putBoolean(KEY_MEDIA_HINT_DISMISSED, true).apply()
        _uiState.update { it.copy(isMediaAccessHintDismissed = true) }
    }

    private fun resolveInitialLinkedMediaPackage(context: Context): String {
        val hasSavedKey = mediaPrefs.contains(KEY_LINKED_MEDIA_PACKAGE)
        val saved = mediaPrefs.getString(KEY_LINKED_MEDIA_PACKAGE, "").orEmpty().trim()
        if (hasSavedKey) return saved
        val audibleInstalled = runCatching {
            context.packageManager.getLaunchIntentForPackage(AUDIBLE_PACKAGE) != null
        }.getOrDefault(false)
        return if (audibleInstalled) {
            mediaPrefs.edit().putString(KEY_LINKED_MEDIA_PACKAGE, AUDIBLE_PACKAGE).apply()
            AUDIBLE_PACKAGE
        } else {
            ""
        }
    }

    fun setFloatingDockEnabled(enabled: Boolean): Boolean {
        val appCtx = getApplication<Application>().applicationContext
        val hasOverlay = Settings.canDrawOverlays(appCtx)
        if (enabled && !hasOverlay) {
            _uiState.update { it.copy(isOverlayPermissionGranted = false) }
            showSnackbar("Concede permiso «Mostrar sobre otras apps» para activar la barra flotante")
            return false
        }
        viewModelScope.launch {
            repository.updateFloatingDockEnabled(enabled)
        }
        FloatingDockService.sync(appCtx, enabled, _uiState.value.settings.recentAppPackages)
        return true
    }

    fun setFloatingReturnBubbleEnabled(enabled: Boolean): Boolean {
        val appCtx = getApplication<Application>().applicationContext
        val hasOverlay = Settings.canDrawOverlays(appCtx)
        if (enabled && !hasOverlay) {
            _uiState.update { it.copy(isOverlayPermissionGranted = false) }
            showSnackbar("Concede permiso «Mostrar sobre otras apps» para activar el botón flotante de retorno")
            return false
        }
        viewModelScope.launch {
            repository.updateFloatingReturnBubbleEnabled(enabled)
        }
        FloatingReturnBubbleService.sync(appCtx, enabled, _uiState.value.linkedMediaPackage)
        return true
    }

    fun openFavoriteEditor(open: Boolean) {
        _uiState.update { it.copy(showFavoriteEditorDialog = open) }
    }

    fun saveFavoriteDestinations(destinations: List<FavoriteDestination>) {
        viewModelScope.launch {
            repository.updateFavoriteDestinations(destinations)
        }
        _uiState.update {
            it.copy(
                showFavoriteEditorDialog = false,
                statusSnackbar = "Destinos frecuentes actualizados",
            )
        }
    }

    fun openDefaultAppPicker(target: String?) {
        if (target != null && _uiState.value.installedApps.isEmpty()) {
            refreshInstalledApps()
        }
        _uiState.update { it.copy(showDefaultAppPickerFor = target) }
    }

    fun mediaPlayPause() {
        val targetPkg = _uiState.value.linkedMediaPackage.ifBlank {
            _uiState.value.activeMedia.packageName.orEmpty()
        }.ifBlank { null }
        val handled = activeMediaMonitor.togglePlayPause()
        if (!handled) {
            hardwareMonitor.dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE, targetPkg)
        }
        _uiState.update { it.copy(isPlayingIndicator = !it.isPlayingIndicator) }
    }

    fun mediaNext() {
        val targetPkg = _uiState.value.linkedMediaPackage.ifBlank {
            _uiState.value.activeMedia.packageName.orEmpty()
        }.ifBlank { null }
        val handled = activeMediaMonitor.skipNext()
        if (!handled) {
            hardwareMonitor.dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT, targetPkg)
        }
        _uiState.update { it.copy(isPlayingIndicator = true) }
    }

    fun mediaPrevious() {
        val targetPkg = _uiState.value.linkedMediaPackage.ifBlank {
            _uiState.value.activeMedia.packageName.orEmpty()
        }.ifBlank { null }
        val handled = activeMediaMonitor.skipPrevious()
        if (!handled) {
            hardwareMonitor.dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS, targetPkg)
        }
        _uiState.update { it.copy(isPlayingIndicator = true) }
    }

    fun showSnackbar(message: String) {
        _uiState.update { it.copy(statusSnackbar = message) }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(statusSnackbar = null) }
    }

    fun refreshAutoFixReports() {
        val appCtx = getApplication<Application>().applicationContext
        _uiState.update {
            it.copy(
                githubConfig = CrashRecoveryManager.getGitHubConfig(),
                crashReports = CrashRecoveryManager.loadReports(appCtx),
            )
        }
    }

    fun exitSafeMode() {
        val appCtx = getApplication<Application>().applicationContext
        CrashRecoveryManager.exitSafeMode(appCtx)
        _uiState.update {
            it.copy(
                isSafeMode = false,
                currentScreen = AppScreen.HUB,
                isSessionActive = false,
                activeMode = null,
                statusSnackbar = "Modo Seguro desactivado · Arranque en espera manual",
            )
        }
    }

    fun sendTestAutoFixReport() {
        val appCtx = getApplication<Application>().applicationContext
        val record = CrashRecoveryManager.queueManualOrTestReport(
            context = appCtx,
            title = "[Prueba Auto-Fix] Verificación desde MI🤖AT",
            note = "Reporte de prueba solicitado manualmente desde Ajustes para validar el flujo auto-fix.",
        )
        refreshAutoFixReports()
        val msg = if (CrashRecoveryManager.getGitHubConfig().canReportIssues) {
            "Reporte #${record.id} en cola para GitHub Issues (etiqueta auto-fix)"
        } else {
            "Guardado localmente: configura GITHUB_AUTO_FIX_TOKEN y GITHUB_REPO_SLUG en Secrets"
        }
        showSnackbar(msg)
    }

    fun retryAutoFixReports() {
        val appCtx = getApplication<Application>().applicationContext
        CrashRecoveryManager.retryFailedReports(appCtx)
        refreshAutoFixReports()
        showSnackbar(
            if (CrashRecoveryManager.getGitHubConfig().canReportIssues) {
                "Reintentando envío de reportes en segundo plano…"
            } else {
                "Falta configurar GITHUB_AUTO_FIX_TOKEN y GITHUB_REPO_SLUG"
            }
        )
    }

    fun checkForUpdates() {
        lastAutoUpdateCheckMs = System.currentTimeMillis()
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    updateState = UpdateUiState.Checking,
                    dismissedUpdateTag = null,
                )
            }
            AppUpdateManager.checkLatestRelease()
                .onSuccess { release ->
                    val next = if (release.isNewerThanCurrent && release.apkDownloadUrl != null) {
                        UpdateUiState.UpdateAvailable(release)
                    } else if (release.isNewerThanCurrent) {
                        UpdateUiState.Error("Hay un release (${release.tagName}) sin archivo APK adjunto.")
                    } else {
                        UpdateUiState.UpToDate(release.tagName)
                    }
                    _uiState.update { it.copy(updateState = next) }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            updateState = UpdateUiState.Error(
                                err.message ?: "No se pudo comprobar actualizaciones."
                            )
                        )
                    }
                }
        }
    }

    fun downloadUpdate(release: ReleaseInfo, autoInstall: Boolean = true) {
        if (_uiState.value.updateState is UpdateUiState.Downloading) return
        val appCtx = getApplication<Application>().applicationContext
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    updateState = UpdateUiState.Downloading(release, 0),
                    dismissedUpdateTag = null,
                )
            }
            AppUpdateManager.downloadApk(
                context = appCtx,
                release = release,
                onProgress = { pct ->
                    _uiState.update {
                        it.copy(updateState = UpdateUiState.Downloading(release, pct))
                    }
                },
            ).onSuccess { file ->
                _uiState.update {
                    it.copy(
                        updateState = UpdateUiState.ReadyToInstall(release, file.absolutePath),
                        statusSnackbar = "APK ${release.tagName} descargado y listo para instalar",
                    )
                }
                if (autoInstall) {
                    installDownloadedApk(file.absolutePath)
                }
            }.onFailure { err ->
                val errorMsg = err.message ?: "Error al descargar el APK."
                _uiState.update {
                    it.copy(
                        updateState = UpdateUiState.Error(errorMsg),
                        statusSnackbar = errorMsg,
                    )
                }
            }
        }
    }

    fun installDownloadedApk(filePath: String) {
        val appCtx = getApplication<Application>().applicationContext
        AppUpdateManager.launchApkInstaller(appCtx, java.io.File(filePath))
            .onSuccess { launched ->
                if (!launched) {
                    showSnackbar("Concede permiso de instalación para MI🤖AT y vuelve a pulsar Instalar")
                }
            }
            .onFailure { err ->
                showSnackbar(err.message ?: "No se pudo iniciar el instalador del APK")
            }
    }

    private fun logEvent(type: AuditEventType, message: String) {
        val event = AuditEvent(
            timestamp = formatClockWithSeconds(),
            type = type,
            message = message,
        )
        viewModelScope.launch {
            repository.appendAuditEvent(event)
        }
    }

    private fun formatClockNow(): String {
        return SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
    }

    private fun formatClockWithSeconds(): String {
        return SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
    }

    private fun formatFullTimestamp(): String {
        return SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
    }
}
