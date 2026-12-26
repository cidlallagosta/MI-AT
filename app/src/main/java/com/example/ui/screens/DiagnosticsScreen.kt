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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.BatteryStd
import androidx.compose.material.icons.outlined.Bluetooth
import androidx.compose.material.icons.outlined.Cast
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.PowerSettingsNew
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Usb
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AutoLinkUiState
import com.example.ui.theme.ActiveEmerald
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MirrorAmber

@Composable
fun DiagnosticsScreen(
    state: AutoLinkUiState,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onRequestBtPermission: () -> Unit,
    onOpenWifiSettings: () -> Unit,
    onOpenBtSettings: () -> Unit,
    onOpenCastSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onBack() }
    val t = state.telemetry

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("diag_back_button")) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Volver",
                )
            }
            Text(
                text = stringResource(R.string.diagnostics_title),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = onRefresh, modifier = Modifier.testTag("diag_refresh_button")) {
                Icon(
                    imageVector = Icons.Outlined.Refresh,
                    contentDescription = "Actualizar sensores",
                )
            }
        }

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                TelemetryCard(
                    title = "Bluetooth",
                    icon = Icons.Outlined.Bluetooth,
                    accent = if (t.btEnabled) ElectricBlue else MaterialTheme.colorScheme.onSurfaceVariant,
                    primaryValue = if (t.btEnabled) "Activado · ${t.btAdapterName}" else "Desactivado o sin permiso",
                    detail = if (!t.hasBtPermission) {
                        "Concede permiso de Bluetooth para leer dispositivos vinculados del coche."
                    } else {
                        "Dispositivos vinculados: ${t.bondedDevices.size}" +
                            (t.connectedBtName?.let { " · Preferido: $it" } ?: "")
                    },
                    actionLabel = if (!t.hasBtPermission) "Conceder permiso" else "Abrir ajustes BT",
                    onAction = if (!t.hasBtPermission) onRequestBtPermission else onOpenBtSettings,
                )

                TelemetryCard(
                    title = "Wi-Fi / Banda inalámbrica",
                    icon = Icons.Outlined.Wifi,
                    accent = if (t.isWifi5Ghz) ActiveEmerald else MirrorAmber,
                    primaryValue = t.wifiBandLabel,
                    detail = if (t.wifiConnected) {
                        "Velocidad enlace: ${t.wifiLinkSpeedMbps} Mbps · Señal: ${t.wifiSignalPercent}%"
                    } else {
                        "Para espejo o proyección fluida se recomienda banda 5 GHz."
                    },
                    progress = if (t.wifiConnected) t.wifiSignalPercent / 100f else null,
                    actionLabel = "Ajustes Wi-Fi",
                    onAction = onOpenWifiSettings,
                )

                TelemetryCard(
                    title = "USB / Cable de datos",
                    icon = Icons.Outlined.Usb,
                    accent = if (t.usbDevices.isNotEmpty()) ActiveEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                    primaryValue = if (t.usbDevices.isNotEmpty()) {
                        "${t.usbDevices.size} dispositivo(s) detectado(s)"
                    } else {
                        "Ningún dispositivo USB conectado"
                    },
                    detail = if (t.usbDevices.isNotEmpty()) {
                        t.usbDevices.joinToString("\n") { "• ${it.productName}" }
                    } else {
                        "Al conectar un cable USB, MI🤖AT te avisará sin activarse automáticamente."
                    },
                )

                TelemetryCard(
                    title = "Batería del terminal",
                    icon = if (t.isCharging) Icons.Outlined.BatteryChargingFull else Icons.Outlined.BatteryStd,
                    accent = if (t.batteryPercent >= 30) ActiveEmerald else MirrorAmber,
                    primaryValue = "${t.batteryPercent}% · " + if (t.isCharging) "Cargando" else "En descarga",
                    detail = "Proyección y espejo consumen más energía; en viajes largos conviene cable USB.",
                    progress = (t.batteryPercent.coerceIn(0, 100)) / 100f,
                )

                TelemetryCard(
                    title = "Energía ACC, red y foco de audio",
                    icon = Icons.Outlined.PowerSettingsNew,
                    accent = if (state.isAccSleeping) MirrorAmber else ActiveEmerald,
                    primaryValue = (if (state.isAccSleeping) "ACC OFF (En suspensión)" else "ACC ON (Activo)") +
                        " · " + (if (state.isOnline) "Red conectada" else "Sin red"),
                    detail = "Foco de voz MCU (MAY_DUCK): " +
                        (if (state.isVoiceDucking) "Atenuando radio ahora" else "En espera") +
                        "\nAl quitar el contacto se pausan lecturas y audio; al volver ACC ON y red se reanuda el monitoreo pasivo y la comprobación de APK.",
                )

                TelemetryCard(
                    title = "Perfil de hardware del coche",
                    icon = Icons.Outlined.Memory,
                    accent = ElectricBlue,
                    primaryValue = "${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL} · Android ${android.os.Build.VERSION.RELEASE}",
                    detail = "ABIs: ${android.os.Build.SUPPORTED_ABIS.joinToString(", ")}\n" +
                        "Sin dependencia obligatoria de Google Play Services (compatible con SPRD s9863a1h10_Natv / XYAuto / Topway / FYT).",
                )

                OutlinedButton(
                    onClick = onOpenCastSettings,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Cast,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Abrir ajustes de proyección / Cast")
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun TelemetryCard(
    title: String,
    icon: ImageVector,
    accent: Color,
    primaryValue: String,
    detail: String,
    progress: Float? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(22.dp),
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Text(
                text = primaryValue,
                style = MaterialTheme.typography.titleSmall,
                color = accent,
                fontWeight = FontWeight.SemiBold,
            )
            if (progress != null) {
                LinearProgressIndicator(
                    progress = { progress },
                    color = accent,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp),
                )
            }
            Text(
                text = detail,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (actionLabel != null && onAction != null) {
                Button(
                    onClick = onAction,
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text(actionLabel)
                }
            }
        }
    }
}
