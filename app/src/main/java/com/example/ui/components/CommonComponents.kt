package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Bluetooth
import androidx.compose.material.icons.outlined.Cast
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Radio
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.outlined.Usb
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.autofix.ReleaseInfo
import com.example.autofix.UpdateUiState
import com.example.model.BtDeviceItem
import com.example.model.LinkMode
import com.example.ui.theme.ActiveEmerald
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MirrorAmber

@Composable
fun BundledArtworkImage(
    @DrawableRes resId: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(resId)
    } else {
        null
    }
    AsyncImage(
        model = resId,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = contentScale,
        modifier = modifier,
    )
}

@Composable
fun CockpitStatusPill(
    label: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    onClick: (() -> Unit)? = null,
) {
    val baseModifier = if (onClick != null) {
        modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
    } else {
        modifier
    }

    Surface(
        modifier = baseModifier,
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(15.dp),
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(accentColor)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun ManualPolicyLockChip(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    CockpitStatusPill(
        label = "Solo activación manual",
        accentColor = ActiveEmerald,
        icon = Icons.Outlined.Lock,
        modifier = modifier,
        onClick = onClick,
    )
}

/**
 * Replicates the iconic bottom-right Z-link5 circular dual-button cluster:
 * - Projection / Mirror mode switch button (ElectricBlue in Android Auto, MirrorAmber in Mirror)
 * - Settings gear button
 */
@Composable
fun ZLinkFabCluster(
    selectedMode: LinkMode,
    onToggleMode: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
    buttonSize: Dp = 60.dp,
) {
    val isMirror = selectedMode.isMirror
    val modeColor = if (isMirror) MirrorAmber else ElectricBlue

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(18.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            onClick = onToggleMode,
            shape = CircleShape,
            color = modeColor,
            shadowElevation = 10.dp,
            border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.30f)),
            modifier = Modifier
                .size(buttonSize)
                .testTag("fab_switch_mode"),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                modeColor,
                                modeColor.copy(alpha = 0.78f),
                            )
                        )
                    ),
            ) {
                Icon(
                    imageVector = if (isMirror) Icons.Outlined.Smartphone else Icons.Outlined.Cast,
                    contentDescription = if (isMirror) {
                        "Cambiar a Android Auto"
                    } else {
                        "Cambiar a Espejo de pantalla"
                    },
                    tint = Color.White,
                    modifier = Modifier.size(28.dp),
                )
            }
        }

        Surface(
            onClick = onOpenSettings,
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.94f),
            shadowElevation = 8.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier
                .size(buttonSize)
                .testTag("fab_open_settings"),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = "Abrir ajustes",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(28.dp),
                )
            }
        }
    }
}

@Composable
fun BluetoothDevicePickerDialog(
    hasPermission: Boolean,
    devices: List<BtDeviceItem>,
    onRequestPermission: () -> Unit,
    onOpenSystemBluetooth: () -> Unit,
    onSelectDevice: (BtDeviceItem) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Bluetooth,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = "Bluetooth del coche",
                    style = MaterialTheme.typography.titleLarge,
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Elige el estéreo o pantalla vinculada solo como referencia. Aunque se conecte, MI🤖AT NO se activará automáticamente.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                when {
                    !hasPermission -> {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = "Necesitamos permiso de Bluetooth para mostrar tus dispositivos vinculados.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                TextButton(
                                    onClick = onRequestPermission,
                                    modifier = Modifier.testTag("bt_dialog_request_permission"),
                                ) {
                                    Text("Conceder permiso")
                                }
                            }
                        }
                    }

                    devices.isEmpty() -> {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Usb,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = "No hay dispositivos Bluetooth vinculados en este teléfono.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }

                    else -> {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height((devices.size * 64).coerceAtMost(240).dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(devices, key = { it.address.ifEmpty { it.name } }) { device ->
                                Surface(
                                    onClick = { onSelectDevice(device) },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (device.isSelectedCar) {
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant
                                    },
                                    border = BorderStroke(
                                        1.dp,
                                        if (device.isSelectedCar) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.outline
                                        },
                                    ),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(
                                            imageVector = if (device.isSelectedCar) {
                                                Icons.Outlined.CheckCircle
                                            } else {
                                                Icons.Outlined.Bluetooth
                                            },
                                            contentDescription = null,
                                            tint = if (device.isSelectedCar) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            modifier = Modifier.size(20.dp),
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = device.name,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                text = device.address,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onOpenSystemBluetooth) {
                Text("Ajustes BT")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar")
            }
        },
    )
}

@Composable
fun ModeSegmentButton(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (selected) accentColor.copy(alpha = 0.24f) else Color.Transparent,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) accentColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.65f),
        ),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(24.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun MirrorTogglePill(
    isWireless: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, MirrorAmber.copy(alpha = 0.6f)),
        modifier = modifier
            .height(52.dp)
            .testTag("toggle_mirror_transport"),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.SwapHoriz,
                contentDescription = null,
                tint = MirrorAmber,
                modifier = Modifier.size(22.dp),
            )
            Text(
                text = if (isWireless) "Cambiar a Espejo USB" else "Espejo Inalámbrico",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
        }
    }
}

/**
 * Discreet one-tap quick-access bar for the XYAuto/Topway/FYT car ecosystem:
 * CAR-LAUNCHER-V2, MI-RADIO-V2, and Llamada-por-voz. All buttons enforce >= 56dp targets.
 */
@Composable
fun CarEcosystemQuickBar(
    onOpenLauncher: () -> Unit,
    onOpenRadio: () -> Unit,
    onOpenVoice: () -> Unit,
    modifier: Modifier = Modifier,
    isVoiceDucking: Boolean = false,
    compact: Boolean = false,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        EcosystemShortcutChip(
            icon = Icons.Outlined.Home,
            label = "Salir",
            accentColor = MaterialTheme.colorScheme.onSurface,
            onClick = onOpenLauncher,
            testTag = "eco_launcher_button",
            compact = compact,
            minWidth = 150.dp,
        )
        EcosystemShortcutChip(
            icon = Icons.Outlined.Radio,
            label = "Radio",
            accentColor = MirrorAmber,
            onClick = onOpenRadio,
            testTag = "eco_radio_button",
            compact = compact,
            minWidth = 150.dp,
        )
        EcosystemShortcutChip(
            icon = Icons.Outlined.Mic,
            label = "Voz",
            accentColor = if (isVoiceDucking) ActiveEmerald else ElectricBlue,
            onClick = onOpenVoice,
            testTag = "eco_voice_button",
            compact = compact,
            minWidth = 104.dp,
        )
    }
}

@Composable
private fun EcosystemShortcutChip(
    icon: ImageVector,
    label: String,
    accentColor: Color,
    onClick: () -> Unit,
    testTag: String,
    compact: Boolean = false,
    minWidth: Dp = 150.dp,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
        border = BorderStroke(1.25.dp, accentColor.copy(alpha = 0.55f)),
        modifier = if (compact) {
            Modifier
                .size(58.dp)
                .testTag(testTag)
        } else {
            Modifier
                .height(58.dp)
                .widthIn(min = minWidth)
                .testTag(testTag)
        },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = if (compact) 0.dp else 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = if (compact) Arrangement.Center else Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accentColor,
                modifier = Modifier.size(28.dp),
            )
            if (!compact) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
fun FloatingUpdateBanner(
    updateState: UpdateUiState,
    onDownloadAndInstall: (ReleaseInfo) -> Unit,
    onInstallApk: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accentColor = when (updateState) {
        is UpdateUiState.ReadyToInstall -> ActiveEmerald
        else -> ElectricBlue
    }
    val clickableRelease = (updateState as? UpdateUiState.UpdateAvailable)?.release

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.97f),
        border = BorderStroke(2.dp, accentColor.copy(alpha = 0.88f)),
        shadowElevation = 14.dp,
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 860.dp)
            .clip(RoundedCornerShape(22.dp))
            .then(
                if (clickableRelease != null) {
                    Modifier.clickable { onDownloadAndInstall(clickableRelease) }
                } else {
                    Modifier
                }
            )
            .testTag("floating_update_banner"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = accentColor.copy(alpha = 0.18f),
                modifier = Modifier.size(48.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = when (updateState) {
                            is UpdateUiState.Downloading -> Icons.Outlined.CloudDownload
                            else -> Icons.Outlined.SystemUpdate
                        },
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(26.dp),
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                when (updateState) {
                    is UpdateUiState.UpdateAvailable -> {
                        Text(
                            text = stringResource(R.string.updates_banner_available, updateState.release.tagName),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 22.sp,
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    is UpdateUiState.Downloading -> {
                        Text(
                            text = if (updateState.progressPercent > 0) {
                                stringResource(
                                    R.string.updates_banner_downloading,
                                    updateState.release.tagName,
                                    updateState.progressPercent,
                                )
                            } else {
                                stringResource(
                                    R.string.updates_banner_connecting,
                                    updateState.release.tagName,
                                )
                            },
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (updateState.progressPercent > 0) {
                            LinearProgressIndicator(
                                progress = { updateState.progressPercent / 100f },
                                color = ElectricBlue,
                                trackColor = ElectricBlue.copy(alpha = 0.2f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(50))
                                    .testTag("update_banner_progress"),
                            )
                        } else {
                            LinearProgressIndicator(
                                color = ElectricBlue,
                                trackColor = ElectricBlue.copy(alpha = 0.2f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(50))
                                    .testTag("update_banner_progress"),
                            )
                        }
                    }
                    is UpdateUiState.ReadyToInstall -> {
                        Text(
                            text = stringResource(R.string.updates_banner_ready, updateState.release.tagName),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = ActiveEmerald,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    else -> Unit
                }
            }

            if (updateState is UpdateUiState.ReadyToInstall) {
                Button(
                    onClick = { onInstallApk(updateState.filePath) },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ActiveEmerald,
                        contentColor = Color(0xFF042216),
                    ),
                    modifier = Modifier
                        .height(52.dp)
                        .testTag("update_banner_install_button"),
                ) {
                    Text(
                        text = stringResource(R.string.updates_banner_install_now),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                }
            }

            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .size(56.dp)
                    .testTag("update_banner_dismiss_button"),
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = stringResource(R.string.updates_banner_dismiss),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(26.dp),
                )
            }
        }
    }
}

