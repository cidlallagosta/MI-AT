package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Bluetooth
import androidx.compose.material.icons.outlined.Cast
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Usb
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.autofix.UpdateUiState
import com.example.model.AutoLinkUiState
import com.example.model.LinkMode
import com.example.ui.components.BundledArtworkImage
import com.example.ui.components.CarEcosystemQuickBar
import com.example.ui.components.CockpitStatusPill
import com.example.ui.components.MirrorTogglePill
import com.example.ui.components.ModeSegmentButton
import com.example.ui.components.UpdateAvailableBanner
import com.example.ui.components.ZLinkFabCluster
import com.example.ui.theme.ActiveEmerald
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MirrorAmber

@Composable
fun HubScreen(
    state: AutoLinkUiState,
    onSelectMode: (LinkMode) -> Unit,
    onTogglePrimaryMode: () -> Unit,
    onToggleMirrorTransport: () -> Unit,
    onActivateManual: (LinkMode) -> Unit,
    onResumeActiveConsole: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenDiagnostics: () -> Unit,
    onOpenBtPicker: () -> Unit,
    onOpenWifiSettings: () -> Unit,
    onOpenCastSettings: () -> Unit,
    onOpenCarLauncher: () -> Unit,
    onOpenCarRadio: () -> Unit,
    onOpenVoiceCall: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isMirror = state.selectedMode.isMirror
    val modeAccent = if (isMirror) MirrorAmber else ElectricBlue

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        // Ambient automotive cockpit background (switches with mode like Z-link5!)
        BundledArtworkImage(
            resId = if (isMirror) R.drawable.img_mirror_preview else R.drawable.img_car_hub_bg,
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
        )
        // High-contrast scrim for legibility in bright/dark car cabins
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.background.copy(alpha = 0.86f),
                            MaterialTheme.colorScheme.background.copy(alpha = 0.72f),
                            MaterialTheme.colorScheme.background.copy(alpha = 0.94f),
                        )
                    )
                ),
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
        ) {
            val isLandscapeWide = maxWidth >= 680.dp
            val compactEcoBar = maxWidth < 880.dp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
            ) {
                // Top Z-link5 style header bar + discreet car ecosystem quick access
                HubTopBar(
                    state = state,
                    modeAccent = modeAccent,
                    compactEcoBar = compactEcoBar,
                    onOpenBtPicker = onOpenBtPicker,
                    onOpenDiagnostics = onOpenDiagnostics,
                    onOpenCarLauncher = onOpenCarLauncher,
                    onOpenCarRadio = onOpenCarRadio,
                    onOpenVoiceCall = onOpenVoiceCall,
                )

                // Startup GitHub Releases APK update banner
                val availUpdate = state.updateState as? UpdateUiState.UpdateAvailable
                if (availUpdate != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    UpdateAvailableBanner(
                        release = availUpdate.release,
                        onOpenUpdate = onOpenSettings,
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Main content area: adapts cleanly between car landscape screen and phone portrait
                if (isLandscapeWide) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1.1f)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            ConnectionVisualStage(
                                mode = state.selectedMode,
                                accentColor = modeAccent,
                                isSessionActive = state.isSessionActive,
                                btName = state.telemetry.btAdapterName,
                                usbCount = state.telemetry.usbDevices.size,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            ManualActivationPanel(
                                state = state,
                                accentColor = modeAccent,
                                onSelectMode = onSelectMode,
                                onActivateManual = onActivateManual,
                                onResumeActiveConsole = onResumeActiveConsole,
                                onOpenCastSettings = onOpenCastSettings,
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .widthIn(max = 560.dp)
                            .align(Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        ConnectionVisualStage(
                            mode = state.selectedMode,
                            accentColor = modeAccent,
                            isSessionActive = state.isSessionActive,
                            btName = state.telemetry.btAdapterName,
                            usbCount = state.telemetry.usbDevices.size,
                            modifier = Modifier.fillMaxWidth(),
                        )

                        ManualActivationPanel(
                            state = state,
                            accentColor = modeAccent,
                            onSelectMode = onSelectMode,
                            onActivateManual = onActivateManual,
                            onResumeActiveConsole = onResumeActiveConsole,
                            onOpenCastSettings = onOpenCastSettings,
                        )

                        Spacer(modifier = Modifier.height(6.dp))
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Bottom Z-link5 bar: 5GHz hotspot hint / Mirror toggle on left, Dual FAB cluster on right
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (isMirror) {
                        MirrorTogglePill(
                            isWireless = state.selectedMode == LinkMode.WIRELESS_MIRROR,
                            onClick = onToggleMirrorTransport,
                        )
                    } else {
                        Surface(
                            onClick = onOpenWifiSettings,
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                            border = BorderStroke(
                                1.dp,
                                if (state.telemetry.isWifi5Ghz) {
                                    ActiveEmerald.copy(alpha = 0.6f)
                                } else {
                                    MaterialTheme.colorScheme.outline
                                },
                            ),
                            modifier = Modifier.testTag("wifi_5ghz_chip"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Wifi,
                                    contentDescription = null,
                                    tint = if (state.telemetry.isWifi5Ghz) ActiveEmerald else ElectricBlue,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = if (state.telemetry.wifiConnected) {
                                        state.telemetry.wifiBandLabel
                                    } else {
                                        stringResource(R.string.wifi_5g_hint)
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }

                    ZLinkFabCluster(
                        selectedMode = state.selectedMode,
                        onToggleMode = onTogglePrimaryMode,
                        onOpenSettings = onOpenSettings,
                    )
                }
            }
        }
    }
}

@Composable
private fun HubTopBar(
    state: AutoLinkUiState,
    modeAccent: Color,
    compactEcoBar: Boolean,
    onOpenBtPicker: () -> Unit,
    onOpenDiagnostics: () -> Unit,
    onOpenCarLauncher: () -> Unit,
    onOpenCarRadio: () -> Unit,
    onOpenVoiceCall: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = state.selectedMode.title,
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = modeAccent.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, modeAccent.copy(alpha = 0.65f)),
                ) {
                    Text(
                        text = state.selectedMode.badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = modeAccent,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        maxLines = 1,
                    )
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = if (state.isSessionActive) {
                    stringResource(R.string.status_active_since, state.activeSessionStartedAt ?: "--:--")
                } else {
                    stringResource(R.string.status_standby)
                },
                style = MaterialTheme.typography.bodySmall,
                color = if (state.isSessionActive) ActiveEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CarEcosystemQuickBar(
                onOpenLauncher = onOpenCarLauncher,
                onOpenRadio = onOpenCarRadio,
                onOpenVoice = onOpenVoiceCall,
                isVoiceDucking = state.isVoiceDucking,
                compact = compactEcoBar,
            )

            CockpitStatusPill(
                label = if (state.telemetry.connectedBtName != null) {
                    state.telemetry.connectedBtName
                } else {
                    "BT: ${state.telemetry.btAdapterName}"
                }.take(12),
                accentColor = if (state.telemetry.btEnabled) modeAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                icon = Icons.Outlined.Bluetooth,
                onClick = onOpenBtPicker,
                modifier = Modifier
                    .height(56.dp)
                    .testTag("bt_status_pill"),
            )

            Surface(
                onClick = onOpenDiagnostics,
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .size(56.dp)
                    .testTag("hub_diagnostics_button"),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = state.currentTimeText,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}

@Composable
private fun ConnectionVisualStage(
    mode: LinkMode,
    accentColor: Color,
    isSessionActive: Boolean,
    btName: String,
    usbCount: Int,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.82f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.9f)),
    ) {
        AnimatedContent(
            targetState = mode,
            transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(180)) },
            label = "hub_mode_stage",
        ) { currentMode ->
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Visual preview card inspired by Z-link5 phone + car screen layout
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.background),
                ) {
                    BundledArtworkImage(
                        resId = if (currentMode.isMirror) {
                            R.drawable.img_mirror_preview
                        } else {
                            R.drawable.img_car_hub_bg
                        },
                        contentDescription = if (currentMode.isMirror) {
                            "Vista previa de modo espejo"
                        } else {
                            "Vista previa de Android Auto"
                        },
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Black.copy(alpha = 0.25f),
                                        Color.Black.copy(alpha = 0.65f),
                                    )
                                )
                            ),
                    )

                    // Top-left status dot inside preview
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.Black.copy(alpha = 0.62f),
                        border = BorderStroke(
                            1.dp,
                            (if (isSessionActive) ActiveEmerald else accentColor).copy(alpha = 0.7f)
                        ),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(if (isSessionActive) ActiveEmerald else accentColor)
                            )
                            Text(
                                text = if (isSessionActive) "ENLACE ACTIVO" else "ESPERA MANUAL",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }

                    // Stylized Z-link5 phone <-> head-unit diagram overlay
                    Row(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color.Black.copy(alpha = 0.72f),
                            border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.85f)),
                            modifier = Modifier.size(width = 62.dp, height = 98.dp),
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize().padding(6.dp),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.PhoneAndroid,
                                    contentDescription = null,
                                    tint = accentColor,
                                    modifier = Modifier.size(28.dp),
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (currentMode.isMirror) "Mirror" else "Móvil",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    maxLines = 1,
                                )
                            }
                        }

                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.size(26.dp),
                        )

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color.Black.copy(alpha = 0.74f),
                            border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(98.dp),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = currentMode.shortLabel,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color.White,
                                        maxLines = 1,
                                    )
                                    Icon(
                                        imageVector = if (currentMode.isMirror) {
                                            Icons.Outlined.Cast
                                        } else {
                                            Icons.Outlined.DirectionsCar
                                        },
                                        contentDescription = null,
                                        tint = accentColor,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    repeat(4) { idx ->
                                        Box(
                                            modifier = Modifier
                                                .size(20.dp)
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(
                                                    when (idx) {
                                                        0 -> ActiveEmerald.copy(alpha = 0.85f)
                                                        1 -> ElectricBlue.copy(alpha = 0.85f)
                                                        2 -> MirrorAmber.copy(alpha = 0.85f)
                                                        else -> Color.White.copy(alpha = 0.25f)
                                                    }
                                                ),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Bottom telemetry strip inside preview
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "BT: $btName",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.85f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Usb,
                                contentDescription = null,
                                tint = if (usbCount > 0) ActiveEmerald else Color.White.copy(alpha = 0.7f),
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = if (usbCount > 0) "USB conectado ($usbCount)" else "Sin cable USB",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (usbCount > 0) ActiveEmerald else Color.White.copy(alpha = 0.75f),
                            )
                        }
                    }
                }

                Text(
                    text = when (currentMode) {
                        LinkMode.ANDROID_AUTO -> stringResource(R.string.hub_instruction_auto)
                        LinkMode.WIRED_MIRROR -> stringResource(R.string.hub_instruction_usb)
                        LinkMode.WIRELESS_MIRROR -> stringResource(R.string.hub_instruction_wifi)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ManualActivationPanel(
    state: AutoLinkUiState,
    accentColor: Color,
    onSelectMode: (LinkMode) -> Unit,
    onActivateManual: (LinkMode) -> Unit,
    onResumeActiveConsole: () -> Unit,
    onOpenCastSettings: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Explicit Core Premise Card (never auto-activates even if used in the last trip!)
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = ActiveEmerald.copy(alpha = 0.11f),
            border = BorderStroke(1.dp, ActiveEmerald.copy(alpha = 0.45f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("manual_policy_banner"),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = ActiveEmerald.copy(alpha = 0.22f),
                    modifier = Modifier.size(34.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Shield,
                            contentDescription = null,
                            tint = ActiveEmerald,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (state.lastTripResumeBlockedOnLaunch && !state.isSessionActive) {
                            stringResource(R.string.policy_blocked_title)
                        } else {
                            stringResource(R.string.policy_banner_title)
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = ActiveEmerald,
                    )
                    Text(
                        text = if (state.lastTripResumeBlockedOnLaunch &&
                            state.settings.lastTripMode != null &&
                            !state.isSessionActive
                        ) {
                            stringResource(
                                R.string.policy_blocked_subtitle,
                                state.settings.lastTripMode.shortLabel,
                                state.settings.lastTripTimestamp ?: "—",
                            )
                        } else {
                            stringResource(R.string.policy_banner_subtitle)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.86f),
                    )
                }
            }
        }

        // Quick 3-mode selector tabs (>= 56dp driving touch height)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ModeSegmentButton(
                label = stringResource(R.string.tab_auto),
                icon = Icons.Outlined.DirectionsCar,
                selected = state.selectedMode == LinkMode.ANDROID_AUTO,
                accentColor = ElectricBlue,
                onClick = { onSelectMode(LinkMode.ANDROID_AUTO) },
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp)
                    .testTag("mode_tab_auto"),
            )
            ModeSegmentButton(
                label = stringResource(R.string.tab_usb),
                icon = Icons.Outlined.Usb,
                selected = state.selectedMode == LinkMode.WIRED_MIRROR,
                accentColor = MirrorAmber,
                onClick = { onSelectMode(LinkMode.WIRED_MIRROR) },
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp)
                    .testTag("mode_tab_usb"),
            )
            ModeSegmentButton(
                label = stringResource(R.string.tab_wifi),
                icon = Icons.Outlined.Wifi,
                selected = state.selectedMode == LinkMode.WIRELESS_MIRROR,
                accentColor = MirrorAmber,
                onClick = { onSelectMode(LinkMode.WIRELESS_MIRROR) },
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp)
                    .testTag("mode_tab_wifi"),
            )
        }

        // PRIMARY MANUAL ACTIVATION CTA (>= 60dp height for effortless driving tap)
        if (state.isSessionActive) {
            Button(
                onClick = onResumeActiveConsole,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ActiveEmerald,
                    contentColor = Color(0xFF042216),
                ),
                contentPadding = PaddingValues(vertical = 16.dp, horizontal = 20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .testTag("open_active_console_button"),
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(
                        R.string.action_resume_console,
                        state.activeMode?.shortLabel ?: state.selectedMode.shortLabel,
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
        } else {
            Button(
                onClick = { onActivateManual(state.selectedMode) },
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = accentColor,
                    contentColor = Color.White,
                ),
                contentPadding = PaddingValues(vertical = 16.dp, horizontal = 20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .testTag("manual_activate_button"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Lock,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.action_activate_mode, state.selectedMode.shortLabel),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        if (state.selectedMode.isMirror) {
            OutlinedButton(
                onClick = onOpenCastSettings,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MirrorAmber.copy(alpha = 0.6f)),
                contentPadding = PaddingValues(vertical = 13.dp, horizontal = 16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("open_cast_settings_button"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Cast,
                    contentDescription = null,
                    tint = MirrorAmber,
                    modifier = Modifier.size(19.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.action_open_cast),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}
