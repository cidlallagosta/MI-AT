package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.BatteryStd
import androidx.compose.material.icons.outlined.SignalWifiOff
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppScreen
import com.example.model.AutoLinkUiState
import com.example.model.CoolwalkViewMode
import com.example.ui.theme.ActiveEmerald
import com.example.ui.theme.CoolwalkAccentBlue
import com.example.ui.theme.CoolwalkDockBg
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MirrorAmber
import com.example.ui.theme.TileMapsBlue
import com.example.ui.theme.TileMusicRose
import com.example.ui.theme.TilePhoneGreen

/**
 * Persistent Android Auto Coolwalk bottom navigation dock (~72dp, translucent #16181D).
 * Left: Dashboard <-> 9-dot App Grid toggle + Voice Mic button.
 * Center: 4-5 circular shortcuts (48dp) for recent apps (defaults: Maps, Music/Radio, Phone)
 *         plus fixed MI-AT Settings gear icon.
 * Right: Large 24h digital clock (HH:mm) + connectivity & battery indicator.
 */
@Composable
fun CoolwalkBottomDock(
    state: AutoLinkUiState,
    loadAppIcon: suspend (String) -> ImageBitmap?,
    onToggleViewMode: () -> Unit,
    onVoiceClick: () -> Unit,
    onLaunchRecentPackage: (String) -> Unit,
    onOpenDefaultMaps: () -> Unit,
    onOpenDefaultMusic: () -> Unit,
    onOpenPhone: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenDiagnostics: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isInDrawer = state.currentScreen == AppScreen.HUB && state.coolwalkViewMode == CoolwalkViewMode.APP_DRAWER
    val isInSettings = state.currentScreen == AppScreen.SETTINGS

    Surface(
        color = CoolwalkDockBg,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.09f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("coolwalk_bottom_dock"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .height(72.dp)
                .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            // LEFT: View toggle (9-dot grid <-> split dashboard) + Mic button
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    onClick = onToggleViewMode,
                    shape = CircleShape,
                    color = if (isInDrawer) CoolwalkAccentBlue.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.10f),
                    border = if (isInDrawer) BorderStroke(1.5.dp, CoolwalkAccentBlue.copy(alpha = 0.7f)) else null,
                    modifier = Modifier
                        .size(52.dp)
                        .testTag("dock_toggle_view_button"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isInDrawer) Icons.Rounded.Dashboard else Icons.Rounded.Apps,
                            contentDescription = stringResource(
                                if (isInDrawer) R.string.coolwalk_dock_dashboard else R.string.coolwalk_dock_apps
                            ),
                            tint = if (isInDrawer) CoolwalkAccentBlue else Color.White,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                }

                Surface(
                    onClick = onVoiceClick,
                    shape = CircleShape,
                    color = if (state.isVoiceDucking) ActiveEmerald.copy(alpha = 0.26f) else ElectricBlue.copy(alpha = 0.20f),
                    border = BorderStroke(
                        1.dp,
                        if (state.isVoiceDucking) ActiveEmerald.copy(alpha = 0.8f) else CoolwalkAccentBlue.copy(alpha = 0.45f),
                    ),
                    modifier = Modifier
                        .size(52.dp)
                        .testTag("dock_mic_button"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Mic,
                            contentDescription = stringResource(R.string.coolwalk_dock_mic),
                            tint = if (state.isVoiceDucking) ActiveEmerald else Color.White,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                }
            }

            // CENTER: 3-4 circular recent app shortcuts (48dp) + fixed Settings gear
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                val recentPackages = state.settings.recentAppPackages.take(4)
                if (recentPackages.isEmpty()) {
                    DockVectorShortcut(
                        icon = Icons.Rounded.Map,
                        label = "Mapas",
                        bgColor = TileMapsBlue,
                        onClick = onOpenDefaultMaps,
                        testTag = "dock_default_maps",
                    )
                    DockVectorShortcut(
                        icon = Icons.Rounded.MusicNote,
                        label = "Música",
                        bgColor = TileMusicRose,
                        onClick = onOpenDefaultMusic,
                        testTag = "dock_default_music",
                    )
                    DockVectorShortcut(
                        icon = Icons.Rounded.Call,
                        label = "Teléfono",
                        bgColor = TilePhoneGreen,
                        onClick = onOpenPhone,
                        testTag = "dock_default_phone",
                    )
                } else {
                    recentPackages.forEach { pkg ->
                        DockRecentAppShortcut(
                            packageName = pkg,
                            loadAppIcon = loadAppIcon,
                            onClick = { onLaunchRecentPackage(pkg) },
                        )
                    }
                }

                // Subtle vertical divider before fixed Settings icon
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(30.dp)
                        .background(Color.White.copy(alpha = 0.16f)),
                )

                Surface(
                    onClick = onOpenSettings,
                    shape = CircleShape,
                    color = if (isInSettings) CoolwalkAccentBlue.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.12f),
                    border = if (isInSettings) BorderStroke(1.5.dp, CoolwalkAccentBlue.copy(alpha = 0.8f)) else null,
                    modifier = Modifier
                        .size(52.dp)
                        .testTag("dock_settings_button"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = stringResource(R.string.coolwalk_dock_settings),
                            tint = if (isInSettings) CoolwalkAccentBlue else Color.White,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                }
            }

            // RIGHT: Large 24h digital clock + connectivity & battery indicators
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onOpenDiagnostics)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .testTag("dock_status_clock"),
            ) {
                Column(horizontalAlignment = Alignment.End) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = if (state.telemetry.wifiConnected || state.isOnline) {
                                Icons.Outlined.Wifi
                            } else {
                                Icons.Outlined.SignalWifiOff
                            },
                            contentDescription = if (state.isOnline) "Conectado" else "Sin conexión",
                            tint = if (state.telemetry.wifiConnected || state.isOnline) {
                                ActiveEmerald
                            } else {
                                MirrorAmber
                            },
                            modifier = Modifier.size(16.dp),
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Icon(
                                imageVector = if (state.telemetry.isCharging) {
                                    Icons.Outlined.BatteryChargingFull
                                } else {
                                    Icons.Outlined.BatteryStd
                                },
                                contentDescription = "Batería",
                                tint = Color.White.copy(alpha = 0.85f),
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "${state.telemetry.batteryPercent}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.82f),
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(2.dp))

                Text(
                    text = state.currentTimeText,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp,
                    ),
                    color = Color.White,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun DockVectorShortcut(
    icon: ImageVector,
    label: String,
    bgColor: Color,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = bgColor,
        modifier = Modifier
            .size(48.dp)
            .testTag(testTag),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(25.dp),
            )
        }
    }
}

@Composable
private fun DockRecentAppShortcut(
    packageName: String,
    loadAppIcon: suspend (String) -> ImageBitmap?,
    onClick: () -> Unit,
) {
    var iconBitmap by remember(packageName) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(packageName) {
        iconBitmap = loadAppIcon(packageName)
    }

    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = Color.White.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
        modifier = Modifier
            .size(48.dp)
            .testTag("dock_recent_$packageName"),
    ) {
        val bmp = iconBitmap
        if (bmp != null) {
            Image(
                bitmap = bmp,
                contentDescription = packageName,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape),
            )
        } else {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Apps,
                    contentDescription = packageName,
                    tint = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}
