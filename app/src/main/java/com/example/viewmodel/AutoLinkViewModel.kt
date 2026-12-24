package com.example.viewmodel

import android.app.Application
import android.view.KeyEvent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.HardwareStatusMonitor
import com.example.data.PreferencesRepository
import com.example.model.AppScreen
import com.example.model.AudioRoute
import com.example.model.AuditEvent
import com.example.model.AuditEventType
import com.example.model.AutoLinkUiState
import com.example.model.DisplayPreset
import com.example.model.DockSide
import com.example.model.LinkMode
import com.example.model.ThemePreference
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

    private val hardwareMonitor = HardwareStatusMonitor(
        context = application.applicationContext,
        onExternalDeviceSignal = { source, detail ->
            handleExternalConnectionSignal(source, detail)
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

    init {
        hardwareMonitor.startListening()

        viewModelScope.launch {
            val (persisted, existingLog) = repository.getSnapshot()
            val telemetry = hardwareMonitor.readTelemetry(persisted.preferredBtAddress)

            // CORE PREMISE: Even if the previous trip used AutoLink5, NEVER auto-activate on launch.
            val blockedLastTrip = persisted.lastTripWasActive && persisted.lastTripMode != null
            val initialMode = persisted.lastTripMode ?: LinkMode.ANDROID_AUTO

            _uiState.update { state ->
                state.copy(
                    selectedMode = initialMode,
                    isSessionActive = false,
                    activeMode = null,
                    currentScreen = AppScreen.HUB,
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
                _uiState.update { it.copy(settings = settings) }
            }
        }
        viewModelScope.launch {
            repository.auditLogFlow.collect { events ->
                _uiState.update { it.copy(auditLog = events) }
            }
        }

        // Lightweight clock & hardware telemetry refresh loop (never triggers activation)
        viewModelScope.launch {
            while (isActive) {
                refreshTelemetry()
                _uiState.update { it.copy(currentTimeText = formatClockNow()) }
                delay(5_000L)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        hardwareMonitor.stopListening()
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

    fun setMediaVolume(volume: Int) {
        hardwareMonitor.setMediaVolume(volume)
        _uiState.update { state ->
            state.copy(telemetry = state.telemetry.copy(mediaVolume = volume))
        }
    }

    fun mediaPlayPause() {
        hardwareMonitor.dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
        _uiState.update { it.copy(isPlayingIndicator = !it.isPlayingIndicator) }
    }

    fun mediaNext() {
        hardwareMonitor.dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT)
        _uiState.update { it.copy(isPlayingIndicator = true) }
    }

    fun mediaPrevious() {
        hardwareMonitor.dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS)
        _uiState.update { it.copy(isPlayingIndicator = true) }
    }

    fun showSnackbar(message: String) {
        _uiState.update { it.copy(statusSnackbar = message) }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(statusSnackbar = null) }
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
