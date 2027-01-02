package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Bluetooth
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.DisplaySettings
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Usb
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AudioRoute
import com.example.model.AuditEvent
import com.example.model.AuditEventType
import com.example.model.AutoLinkUiState
import com.example.model.DisplayPreset
import com.example.model.DockSide
import androidx.compose.ui.res.stringResource
import androidx.compose.material.icons.outlined.Language
import com.example.R
import com.example.autofix.ReleaseInfo
import com.example.model.LanguagePreference
import com.example.model.ThemePreference
import com.example.ui.components.AutoFixAndUpdatesCard
import com.example.ui.theme.ActiveEmerald
import com.example.ui.theme.AlertCoral
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MirrorAmber

import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.EditLocationAlt
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.NotificationsActive

@Composable
fun SettingsScreen(
    state: AutoLinkUiState,
    defaultMapLabel: String,
    defaultMusicLabel: String,
    onBack: () -> Unit,
    onOpenBtPicker: () -> Unit,
    onOpenHotspotSettings: () -> Unit,
    onSimulateReconnectTest: () -> Unit,
    onSelectTheme: (ThemePreference) -> Unit,
    onSelectLanguage: (LanguagePreference) -> Unit,
    onSelectDockSide: (DockSide) -> Unit,
    onSelectAudioRoute: (AudioRoute) -> Unit,
    onSelectDisplayPreset: (DisplayPreset) -> Unit,
    onToggleKeepScreenOn: (Boolean) -> Unit,
    onToggleRecommend5Ghz: (Boolean) -> Unit,
    onToggleNotifyUsbOnly: (Boolean) -> Unit,
    onToggleVoiceAnnouncements: (Boolean) -> Unit,
    onTestVoiceAudioFocus: () -> Unit,
    onClearAuditLog: () -> Unit,
    onToggleFloatingDock: (Boolean) -> Unit,
    onToggleFloatingReturnBubble: (Boolean) -> Unit,
    onOpenOverlayPermission: () -> Unit,
    onOpenMapPicker: () -> Unit,
    onOpenMusicPicker: () -> Unit,
    onOpenMediaListenerSettings: () -> Unit,
    onOpenFavoritesEditor: () -> Unit,
    onToggleAutoCheckUpdates: (Boolean) -> Unit,
    onCheckUpdates: () -> Unit,
    onDownloadUpdate: (ReleaseInfo) -> Unit,
    onInstallUpdate: (String) -> Unit,
    onSendTestAutoFixReport: () -> Unit,
    onRetryAutoFixReports: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onBack() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars.union(WindowInsets.displayCutout)),
    ) {
        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("settings_back_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Volver",
                    tint = MaterialTheme.colorScheme.onBackground,
                )
            }
            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f),
            )
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = ActiveEmerald.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, ActiveEmerald.copy(alpha = 0.45f)),
                modifier = Modifier.padding(end = 12.dp),
            ) {
                Text(
                    text = stringResource(R.string.settings_manual_badge),
                    style = MaterialTheme.typography.labelSmall,
                    color = ActiveEmerald,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // 1. LOCKED CORE POLICY CARD
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = ActiveEmerald.copy(alpha = 0.10f),
                        border = BorderStroke(1.dp, ActiveEmerald.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = ActiveEmerald.copy(alpha = 0.22f),
                                    modifier = Modifier.size(40.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Outlined.Shield,
                                            contentDescription = null,
                                            tint = ActiveEmerald,
                                            modifier = Modifier.size(22.dp),
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Activación estrictamente manual",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = ActiveEmerald,
                                    )
                                    Text(
                                        text = "Bloqueado de forma permanente",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Outlined.Lock,
                                    contentDescription = "Política bloqueada",
                                    tint = ActiveEmerald,
                                    modifier = Modifier.size(20.dp),
                                )
                            }

                            Text(
                                text = "MI🤖AT nunca recordará ni reactivará la consola por sí solo, incluso si la usaste en el último viaje del coche o si se conecta automáticamente tu Bluetooth o cable USB.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )

                            val lastTripText = if (state.settings.lastTripMode != null) {
                                "Último uso registrado: ${state.settings.lastTripMode.shortLabel} (${state.settings.lastTripTimestamp ?: "reciente"}) · Auto-inicio desactivado"
                            } else {
                                "Aún no hay viajes registrados."
                            }
                            Text(
                                text = lastTripText,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )

                            OutlinedButton(
                                onClick = onSimulateReconnectTest,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, ActiveEmerald.copy(alpha = 0.6f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("test_reconnect_block_button"),
                            ) {
                                Text(
                                    text = "Probar bloqueo de auto-inicio (BT)",
                                    color = ActiveEmerald,
                                )
                            }
                        }
                    }
                }

                // 1.2 COOLWALK DOCK, FLOATING BAR OVER APPS & DEFAULT APPS
                item {
                    SettingsSectionCard(
                        title = stringResource(R.string.coolwalk_section_title),
                        icon = Icons.Outlined.Dashboard,
                    ) {
                        SettingsToggleRow(
                            title = stringResource(R.string.coolwalk_floating_dock_title),
                            subtitle = if (state.isOverlayPermissionGranted) {
                                stringResource(R.string.coolwalk_overlay_status_on)
                            } else {
                                stringResource(R.string.coolwalk_overlay_status_off)
                            },
                            checked = state.settings.floatingDockEnabled && state.isOverlayPermissionGranted,
                            onCheckedChange = onToggleFloatingDock,
                        )
                        SettingsToggleRow(
                            title = stringResource(R.string.coolwalk_return_bubble_title),
                            subtitle = stringResource(R.string.coolwalk_return_bubble_subtitle),
                            checked = state.settings.floatingReturnBubbleEnabled && state.isOverlayPermissionGranted,
                            onCheckedChange = onToggleFloatingReturnBubble,
                        )
                        if (!state.isOverlayPermissionGranted) {
                            OutlinedButton(
                                onClick = onOpenOverlayPermission,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("settings_grant_overlay_button"),
                            ) {
                                Icon(Icons.Outlined.Layers, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Conceder permiso de superposición")
                            }
                        }
                        SettingsActionRow(
                            title = stringResource(R.string.coolwalk_default_map_title),
                            subtitle = defaultMapLabel,
                            actionLabel = "Cambiar",
                            onClick = onOpenMapPicker,
                            testTag = "settings_map_picker_button",
                        )
                        SettingsActionRow(
                            title = stringResource(R.string.coolwalk_default_music_title),
                            subtitle = defaultMusicLabel,
                            actionLabel = "Cambiar",
                            onClick = onOpenMusicPicker,
                            testTag = "settings_music_picker_button",
                        )
                        SettingsActionRow(
                            title = stringResource(R.string.coolwalk_media_listener_title),
                            subtitle = if (state.isNotificationListenerGranted) {
                                stringResource(R.string.coolwalk_media_listener_on)
                            } else {
                                stringResource(R.string.coolwalk_media_listener_off)
                            },
                            actionLabel = if (state.isNotificationListenerGranted) "Ajustes" else "Activar",
                            onClick = onOpenMediaListenerSettings,
                            testTag = "settings_media_listener_button",
                        )
                        SettingsActionRow(
                            title = stringResource(R.string.coolwalk_favorites_title),
                            subtitle = state.settings.favoriteDestinations.joinToString(" · ") { it.label },
                            actionLabel = stringResource(R.string.coolwalk_favorites_edit),
                            onClick = onOpenFavoritesEditor,
                            testTag = "settings_edit_favorites_button",
                        )
                    }
                }

                // 1.5 UPDATES & AUTO-FIX INFRASTRUCTURE
                item {
                    AutoFixAndUpdatesCard(
                        state = state,
                        autoCheckUpdatesEnabled = state.autoCheckUpdatesEnabled,
                        onToggleAutoCheckUpdates = onToggleAutoCheckUpdates,
                        onCheckUpdates = onCheckUpdates,
                        onDownloadUpdate = onDownloadUpdate,
                        onInstallUpdate = onInstallUpdate,
                        onSendTestReport = onSendTestAutoFixReport,
                        onRetryReports = onRetryAutoFixReports,
                    )
                }

                // 2. CONNECTION & VEHICLE
                item {
                    SettingsSectionCard(title = "Conexión y vehículo", icon = Icons.Outlined.Bluetooth) {
                        SettingsActionRow(
                            title = "Bluetooth del coche",
                            subtitle = state.settings.preferredBtName.ifBlank { "Ningún vehículo seleccionado" },
                            actionLabel = "Elegir",
                            onClick = onOpenBtPicker,
                            testTag = "settings_bt_picker_button",
                        )
                        SettingsActionRow(
                            title = "Zona Wi-Fi / Hotspot 5 GHz",
                            subtitle = if (state.telemetry.wifiConnected) {
                                "${state.telemetry.wifiBandLabel} · ${state.telemetry.wifiLinkSpeedMbps} Mbps"
                            } else {
                                "Configura red de 5 GHz para menor latencia"
                            },
                            actionLabel = "Abrir",
                            onClick = onOpenHotspotSettings,
                            testTag = "settings_hotspot_button",
                        )
                        SettingsToggleRow(
                            title = "Recordar usar Wi-Fi 5 GHz",
                            subtitle = "Muestra sugerencia en la pantalla principal",
                            checked = state.settings.recommend5GhzHotspot,
                            onCheckedChange = onToggleRecommend5Ghz,
                        )
                        SettingsToggleRow(
                            title = "USB: solo notificar",
                            subtitle = "Detectar cable sin lanzar la consola automáticamente",
                            checked = state.settings.notifyUsbOnly,
                            onCheckedChange = onToggleNotifyUsbOnly,
                        )
                    }
                }

                // 3. DISPLAY & DRIVING
                item {
                    SettingsSectionCard(title = "Pantalla y conducción", icon = Icons.Outlined.DisplaySettings) {
                        Text(
                            text = "Posición de la barra lateral",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            DockSide.entries.forEach { side ->
                                FilterChip(
                                    selected = state.settings.dockSide == side,
                                    onClick = { onSelectDockSide(side) },
                                    label = { Text(side.label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = ElectricBlue.copy(alpha = 0.24f),
                                        selectedLabelColor = MaterialTheme.colorScheme.onSurface,
                                    ),
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Distribución de pantalla",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            DisplayPreset.entries.forEach { preset ->
                                FilterChip(
                                    selected = state.settings.displayPreset == preset,
                                    onClick = { onSelectDisplayPreset(preset) },
                                    label = { Text(preset.label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = ElectricBlue.copy(alpha = 0.24f),
                                        selectedLabelColor = MaterialTheme.colorScheme.onSurface,
                                    ),
                                )
                            }
                        }

                        SettingsToggleRow(
                            title = "Mantener pantalla encendida",
                            subtitle = "Solo mientras la sesión manual esté activa",
                            checked = state.settings.keepScreenOnWhileActive,
                            onCheckedChange = onToggleKeepScreenOn,
                        )
                    }
                }

                // 4. LANGUAGE, THEME & AUDIO
                item {
                    SettingsSectionCard(
                        title = stringResource(R.string.settings_section_theme_audio),
                        icon = Icons.Outlined.Palette,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Language,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = stringResource(R.string.settings_language_title),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        Text(
                            text = stringResource(R.string.settings_language_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = state.settings.languagePreference == LanguagePreference.SPANISH,
                                onClick = { onSelectLanguage(LanguagePreference.SPANISH) },
                                label = { Text(stringResource(R.string.lang_spanish)) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ActiveEmerald.copy(alpha = 0.24f),
                                    selectedLabelColor = MaterialTheme.colorScheme.onSurface,
                                ),
                                modifier = Modifier.testTag("lang_chip_spanish"),
                            )
                            FilterChip(
                                selected = state.settings.languagePreference == LanguagePreference.SYSTEM_DEFAULT,
                                onClick = { onSelectLanguage(LanguagePreference.SYSTEM_DEFAULT) },
                                label = { Text(stringResource(R.string.lang_system)) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ElectricBlue.copy(alpha = 0.24f),
                                    selectedLabelColor = MaterialTheme.colorScheme.onSurface,
                                ),
                                modifier = Modifier.testTag("lang_chip_system"),
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.settings_theme_title),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ThemePreference.entries.forEach { pref ->
                                FilterChip(
                                    selected = state.settings.themePreference == pref,
                                    onClick = { onSelectTheme(pref) },
                                    label = { Text(pref.label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MirrorAmber.copy(alpha = 0.24f),
                                        selectedLabelColor = MaterialTheme.colorScheme.onSurface,
                                    ),
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.GraphicEq,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "Canal de audio",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            AudioRoute.entries.forEach { route ->
                                FilterChip(
                                    selected = state.settings.audioRoute == route,
                                    onClick = { onSelectAudioRoute(route) },
                                    label = {
                                        Text(
                                            text = route.label,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = ElectricBlue.copy(alpha = 0.24f),
                                        selectedLabelColor = MaterialTheme.colorScheme.onSurface,
                                    ),
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        SettingsToggleRow(
                            title = "Avisos por voz (atenuación MCU)",
                            subtitle = "Usa AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK para bajar la radio al hablar",
                            checked = state.settings.voiceAnnouncementsEnabled,
                            onCheckedChange = onToggleVoiceAnnouncements,
                        )
                        OutlinedButton(
                            onClick = onTestVoiceAudioFocus,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                1.dp,
                                if (state.isVoiceDucking) ActiveEmerald else ElectricBlue.copy(alpha = 0.7f),
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .testTag("test_audio_focus_button"),
                        ) {
                            Text(
                                text = if (state.isVoiceDucking) {
                                    "Atenuando radio / emitiendo aviso..."
                                } else {
                                    "Probar aviso de voz y foco de audio"
                                },
                                color = if (state.isVoiceDucking) ActiveEmerald else ElectricBlue,
                            )
                        }
                    }
                }

                // 5. AUDIT LOG HEADER
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.History,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = "Registro de activaciones",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                        }
                        if (state.auditLog.isNotEmpty()) {
                            TextButton(
                                onClick = onClearAuditLog,
                                modifier = Modifier.testTag("clear_audit_log_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Limpiar")
                            }
                        }
                    }
                }

                if (state.auditLog.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "Sin eventos aún. Aquí verás cada activación manual y cada intento de auto-inicio bloqueado.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp),
                            )
                        }
                    }
                } else {
                    items(state.auditLog) { event ->
                        AuditLogRow(event = event)
                    }
                }

                item { Spacer(modifier = Modifier.height(24.dp)) }
            }
        }
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    icon: ImageVector,
    content: @Composable () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            content()
        }
    }
}

@Composable
private fun SettingsActionRow(
    title: String,
    subtitle: String,
    actionLabel: String,
    onClick: () -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        TextButton(
            onClick = onClick,
            modifier = Modifier.testTag(testTag),
        ) {
            Text(actionLabel)
        }
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = ElectricBlue,
            ),
        )
    }
}

@Composable
private fun AuditLogRow(event: AuditEvent) {
    val badgeColor = when (event.type) {
        AuditEventType.MANUAL_ACTIVATION -> ActiveEmerald
        AuditEventType.MANUAL_DEACTIVATION -> AlertCoral
        AuditEventType.AUTO_START_BLOCKED -> MirrorAmber
        AuditEventType.MODE_SWITCH -> ElectricBlue
        AuditEventType.SYSTEM_INFO -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = badgeColor.copy(alpha = 0.16f),
                ) {
                    Text(
                        text = event.type.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = badgeColor,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
                Text(
                    text = event.timestamp,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = event.message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}
