package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Cast
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.autofix.UpdateUiState
import com.example.model.AutoLinkUiState
import com.example.model.LinkMode
import com.example.ui.components.CarEcosystemQuickBar
import com.example.ui.components.CockpitStatusPill
import com.example.ui.components.MirrorTogglePill
import com.example.ui.components.ModeSegmentButton
import com.example.ui.components.UpdateAvailableBanner
import com.example.ui.components.ZLinkFabCluster
import com.example.ui.theme.ActiveEmerald
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.LoadingFrameBlack
import com.example.ui.theme.MirrorAmber
import com.example.ui.theme.TileAutoIndigo
import com.example.ui.theme.TileCalendarRed
import com.example.ui.theme.TileCastOrange
import com.example.ui.theme.TileMapsBlue
import com.example.ui.theme.TileMessagesTeal
import com.example.ui.theme.TileMusicRose
import com.example.ui.theme.TilePhoneGreen
import com.example.ui.theme.TileSettingsSlate
import kotlinx.coroutines.delay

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

    // Subtle non-blocking hardware check pulse matching the ZLink5 loading screen aesthetic
    var isCheckingLink by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(1_800L)
        isCheckingLink = false
    }

    val isDarkBg = MaterialTheme.colorScheme.background.let {
        (0.299f * it.red + 0.587f * it.green + 0.114f * it.blue) < 0.5f
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                if (isDarkBg) {
                    Brush.radialGradient(
                        colors = listOf(
                            modeAccent.copy(alpha = 0.14f),
                            LoadingFrameBlack,
                            Color.Black,
                        )
                    )
                } else {
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.background,
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        )
                    )
                }
            ),
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
        ) {
            val isLandscapeWide = maxWidth >= 680.dp
            val compactEcoBar = maxWidth < 800.dp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
            ) {
                // Minimalist ZLink5-style Top Header Bar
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

                // Main ZLink5 loading/standby showcase stage
                if (isLandscapeWide) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(22.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ZLinkLoadingStage(
                            mode = state.selectedMode,
                            accentColor = modeAccent,
                            isSessionActive = state.isSessionActive,
                            isCheckingLink = isCheckingLink,
                            btName = state.telemetry.btAdapterName,
                            usbCount = state.telemetry.usbDevices.size,
                            onStageClick = {
                                if (state.isSessionActive) {
                                    onResumeActiveConsole()
                                } else {
                                    onActivateManual(state.selectedMode)
                                }
                            },
                            modifier = Modifier
                                .weight(1.32f)
                                .fillMaxWidth(),
                        )

                        Column(
                            modifier = Modifier
                                .weight(0.88f)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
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
                        ZLinkLoadingStage(
                            mode = state.selectedMode,
                            accentColor = modeAccent,
                            isSessionActive = state.isSessionActive,
                            isCheckingLink = isCheckingLink,
                            btName = state.telemetry.btAdapterName,
                            usbCount = state.telemetry.usbDevices.size,
                            onStageClick = {
                                if (state.isSessionActive) {
                                    onResumeActiveConsole()
                                } else {
                                    onActivateManual(state.selectedMode)
                                }
                            },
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
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Bottom ZLink5 bar: Wi-Fi 5G hint / Mirror toggle on left, Dual Circular FABs on right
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
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
                            border = BorderStroke(
                                1.25.dp,
                                if (state.telemetry.isWifi5Ghz) {
                                    ActiveEmerald.copy(alpha = 0.65f)
                                } else {
                                    MaterialTheme.colorScheme.outline
                                },
                            ),
                            modifier = Modifier
                                .height(52.dp)
                                .testTag("wifi_5ghz_chip"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 18.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Wifi,
                                    contentDescription = null,
                                    tint = if (state.telemetry.isWifi5Ghz) ActiveEmerald else modeAccent,
                                    modifier = Modifier.size(22.dp),
                                )
                                Text(
                                    text = if (state.telemetry.isWifi5Ghz) {
                                        "Wi-Fi 5 GHz · ${state.telemetry.wifiLinkSpeedMbps} Mbps"
                                    } else {
                                        stringResource(R.string.wifi_5g_hint)
                                    },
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

                    ZLinkFabCluster(
                        selectedMode = state.selectedMode,
                        onToggleMode = onTogglePrimaryMode,
                        onOpenSettings = onOpenSettings,
                        buttonSize = 60.dp,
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
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = modeAccent.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, modeAccent.copy(alpha = 0.70f)),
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
                    stringResource(R.string.loading_hint_connect)
                },
                style = MaterialTheme.typography.bodySmall,
                color = if (state.isSessionActive) ActiveEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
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
                    .height(58.dp)
                    .testTag("bt_status_pill"),
            )

            Surface(
                onClick = onOpenDiagnostics,
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .size(58.dp)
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

/**
 * Matches the user's loading/standby screenshot:
 * Clean black automotive head-unit framing with a vertical smartphone mockup on the left
 * and a glowing car screen mockup on the right displaying a mini 4x2 icon grid + loading pulse.
 */
@Composable
private fun ZLinkLoadingStage(
    mode: LinkMode,
    accentColor: Color,
    isSessionActive: Boolean,
    isCheckingLink: Boolean,
    btName: String,
    usbCount: Int,
    onStageClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val pulse = rememberInfiniteTransition(label = "zlink_pulse")
    val glowAlpha by pulse.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.90f,
        animationSpec = infiniteRepeatable(
            animation = tween(1_100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "glow_alpha",
    )
    val dotScale by pulse.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(1_100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "dot_scale",
    )

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(28.dp))
            .clickable(onClick = onStageClick)
            .testTag("zlink_loading_stage"),
        shape = RoundedCornerShape(28.dp),
        color = Color(0xFF06090F),
        border = BorderStroke(
            width = 1.5.dp,
            color = if (isSessionActive) {
                ActiveEmerald.copy(alpha = 0.75f)
            } else {
                accentColor.copy(alpha = 0.38f)
            },
        ),
    ) {
        AnimatedContent(
            targetState = mode,
            transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(180)) },
            label = "hub_mode_stage",
        ) { currentMode ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                (if (isSessionActive) ActiveEmerald else accentColor).copy(alpha = 0.16f),
                                Color(0xFF05080E),
                            )
                        )
                    )
                    .padding(horizontal = 16.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Top inside stage: subtle status badge + loading indicator
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.Black.copy(alpha = 0.65f),
                        border = BorderStroke(
                            1.dp,
                            (if (isSessionActive) ActiveEmerald else accentColor).copy(alpha = 0.65f),
                        ),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            if (isCheckingLink && !isSessionActive) {
                                CircularProgressIndicator(
                                    color = ActiveEmerald,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(12.dp),
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .scale(if (isSessionActive) dotScale else 1f)
                                        .clip(CircleShape)
                                        .background(if (isSessionActive) ActiveEmerald else accentColor)
                                )
                            }
                            Text(
                                text = when {
                                    isSessionActive -> stringResource(R.string.status_link_active)
                                    isCheckingLink -> stringResource(R.string.loading_checking_hw)
                                    else -> stringResource(R.string.status_manual_wait)
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Usb,
                            contentDescription = null,
                            tint = if (usbCount > 0) ActiveEmerald else Color.White.copy(alpha = 0.55f),
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = if (usbCount > 0) {
                                stringResource(R.string.usb_connected_count, usbCount)
                            } else {
                                stringResource(R.string.usb_not_connected)
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (usbCount > 0) ActiveEmerald else Color.White.copy(alpha = 0.7f),
                        )
                    }
                }

                // Side-by-side Phone + Car Head Unit Screen (faithful to loading screenshot!)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // Phone silhouette on the left
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color(0xFF0E131B),
                        border = BorderStroke(2.dp, Color(0xFF394960)),
                        modifier = Modifier.size(width = 80.dp, height = 152.dp),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 8.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(34.dp)
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(Color.White.copy(alpha = 0.25f)),
                            )
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (currentMode.isMirror) MirrorAmber else ActiveEmerald,
                                modifier = Modifier.size(48.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (currentMode.isMirror) {
                                            Icons.Outlined.Cast
                                        } else {
                                            Icons.Outlined.PhoneAndroid
                                        },
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(28.dp),
                                    )
                                }
                            }
                            Text(
                                text = if (currentMode.isMirror) "Mirror" else currentMode.shortLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.9f),
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    // Car Head-Unit Display frame with mini 4x2 app grid & glowing green center dot
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFF0A0F17),
                        border = BorderStroke(2.5.dp, Color(0xFF334257)),
                        modifier = Modifier
                            .weight(1f)
                            .height(152.dp),
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            // Subtle left mini dock inside car screen preview
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(
                                    modifier = Modifier
                                        .width(18.dp)
                                        .height(126.dp)
                                        .clip(RoundedCornerShape(7.dp))
                                        .background(Color.White.copy(alpha = 0.06f))
                                        .padding(vertical = 8.dp),
                                    verticalArrangement = Arrangement.SpaceBetween,
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    repeat(4) { idx ->
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    when (idx) {
                                                        0 -> Color.White.copy(alpha = 0.65f)
                                                        1 -> TileMapsBlue.copy(alpha = 0.8f)
                                                        2 -> ActiveEmerald.copy(alpha = 0.8f)
                                                        else -> Color.White.copy(alpha = 0.3f)
                                                    }
                                                ),
                                        )
                                    }
                                }

                                // Mini 4x2 CarPlay/Android Auto colorful icon grid
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    val row1 = listOf(
                                        Icons.Filled.Call to TilePhoneGreen,
                                        Icons.Filled.ChatBubble to TileMessagesTeal,
                                        Icons.Filled.MusicNote to TileMusicRose,
                                        Icons.Filled.DirectionsCar to TileAutoIndigo,
                                    )
                                    val row2 = listOf(
                                        Icons.Filled.CalendarMonth to TileCalendarRed,
                                        Icons.Filled.Map to TileMapsBlue,
                                        Icons.Filled.Cast to TileCastOrange,
                                        Icons.Filled.Settings to TileSettingsSlate,
                                    )
                                    MiniIconRow(items = row1)
                                    MiniIconRow(items = row2)
                                }
                            }

                            // Glowing green center pulse dot (echoing the user's loading screenshot!)
                            Box(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .size(46.dp)
                                    .scale(dotScale)
                                    .alpha(if (isCheckingLink || isSessionActive) glowAlpha else 0.45f)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.radialGradient(
                                            colors = listOf(
                                                ActiveEmerald.copy(alpha = 0.85f),
                                                ActiveEmerald.copy(alpha = 0.25f),
                                                Color.Transparent,
                                            )
                                        )
                                    ),
                            )
                        }
                    }
                }

                // Bottom inside stage: BT name & ready label
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "BT: $btName",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.72f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = stringResource(R.string.loading_ready_manual),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSessionActive) ActiveEmerald else Color.White.copy(alpha = 0.8f),
                        fontWeight = FontWeight.Medium,
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniIconRow(items: List<Pair<ImageVector, Color>>) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items.forEach { (icon, color) ->
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = color,
                modifier = Modifier.size(34.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp),
                    )
                }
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
                    modifier = Modifier.size(38.dp),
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
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = if (state.lastTripResumeBlockedOnLaunch && !state.isSessionActive) {
                            stringResource(R.string.policy_blocked_title)
                        } else {
                            stringResource(R.string.policy_banner_title)
                        },
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                        ),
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
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                        ),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.90f),
                    )
                }
            }
        }

        // Quick 3-mode selector tabs (64dp driving touch height, 17sp bold)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            ModeSegmentButton(
                label = stringResource(R.string.tab_auto),
                icon = Icons.Outlined.DirectionsCar,
                selected = state.selectedMode == LinkMode.ANDROID_AUTO,
                accentColor = ElectricBlue,
                onClick = { onSelectMode(LinkMode.ANDROID_AUTO) },
                modifier = Modifier
                    .weight(1f)
                    .height(64.dp)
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
                    .height(64.dp)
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
                    .height(64.dp)
                    .testTag("mode_tab_wifi"),
            )
        }

        // PRIMARY MANUAL ACTIVATION CTA (80dp hero driving touch target, 21sp bold)
        if (state.isSessionActive) {
            Button(
                onClick = onResumeActiveConsole,
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ActiveEmerald,
                    contentColor = Color(0xFF042216),
                ),
                contentPadding = PaddingValues(vertical = 18.dp, horizontal = 22.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .testTag("open_active_console_button"),
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(30.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = stringResource(
                        R.string.action_resume_console,
                        state.activeMode?.shortLabel ?: state.selectedMode.shortLabel,
                    ),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        } else {
            Button(
                onClick = { onActivateManual(state.selectedMode) },
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = accentColor,
                    contentColor = Color.White,
                ),
                contentPadding = PaddingValues(vertical = 18.dp, horizontal = 22.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .testTag("manual_activate_button"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Lock,
                    contentDescription = null,
                    modifier = Modifier.size(28.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = stringResource(R.string.action_activate_mode, state.selectedMode.shortLabel),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        if (state.selectedMode.isMirror) {
            OutlinedButton(
                onClick = onOpenCastSettings,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MirrorAmber.copy(alpha = 0.6f)),
                contentPadding = PaddingValues(vertical = 14.dp, horizontal = 18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .testTag("open_cast_settings_button"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Cast,
                    contentDescription = null,
                    tint = MirrorAmber,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.action_open_cast),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}
