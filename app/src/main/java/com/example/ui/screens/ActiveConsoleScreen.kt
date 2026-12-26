package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Cast
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.BatteryStd
import androidx.compose.material.icons.outlined.Bluetooth
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.autofix.UpdateUiState
import com.example.model.AutoLinkUiState
import com.example.model.DisplayPreset
import com.example.model.DockSide
import com.example.ui.components.CarEcosystemQuickBar
import com.example.ui.components.UpdateAvailableBanner
import com.example.ui.theme.ActiveEmerald
import com.example.ui.theme.AlertCoral
import com.example.ui.theme.CockpitTealDeep
import com.example.ui.theme.CockpitTealGlow
import com.example.ui.theme.CockpitTealMid
import com.example.ui.theme.DockMessageGreen
import com.example.ui.theme.DockSpotifyGreen
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MirrorAmber
import com.example.ui.theme.TileAutoIndigo
import com.example.ui.theme.TileCalendarRed
import com.example.ui.theme.TileCastOrange
import com.example.ui.theme.TileDiagCyan
import com.example.ui.theme.TileMapsBlue
import com.example.ui.theme.TileMediaPurple
import com.example.ui.theme.TileMessagesTeal
import com.example.ui.theme.TileMusicRose
import com.example.ui.theme.TilePhoneGreen
import com.example.ui.theme.TileSettingsSlate

private data class ConsoleAppTile(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val color: Color,
    val action: () -> Unit,
)

@Composable
fun ActiveConsoleScreen(
    state: AutoLinkUiState,
    onBackToHub: () -> Unit,
    onEndTrip: () -> Unit,
    onOpenPhone: () -> Unit,
    onOpenMaps: () -> Unit,
    onOpenMusic: () -> Unit,
    onOpenMessages: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenAndroidAuto: () -> Unit,
    onOpenCast: () -> Unit,
    onOpenDiagnostics: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenCarLauncher: () -> Unit,
    onOpenCarRadio: () -> Unit,
    onOpenVoiceCall: () -> Unit,
    loadAppIcon: suspend (String) -> ImageBitmap?,
    onLaunchInstalledApp: (com.example.model.InstalledAppInfo) -> Unit,
    onRefreshApps: () -> Unit,
    onSetCustomFilter: (Boolean) -> Unit,
    onOpenCustomizeApps: () -> Unit,
    onOpenSystemAppSettings: () -> Unit,
    onExitApp: () -> Unit,
    onMediaPrev: () -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaNext: () -> Unit,
    onVolumeChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    // Default to Split Dashboard matching the user's active-screen screenshot;
    // the 3x3 dock icon toggles between Split Dashboard and Full App Grid.
    var showAppGrid by rememberSaveable { mutableStateOf(false) }

    BackHandler {
        if (showAppGrid) {
            showAppGrid = false
        } else {
            onBackToHub()
        }
    }

    val activeMode = state.activeMode ?: state.selectedMode
    val isMirror = activeMode.isMirror
    val accentColor = if (isMirror) MirrorAmber else ElectricBlue

    val tiles = listOf(
        ConsoleAppTile("phone", stringResource(R.string.tile_phone), Icons.Filled.Call, TilePhoneGreen, onOpenPhone),
        ConsoleAppTile("maps", stringResource(R.string.tile_maps), Icons.Filled.Map, TileMapsBlue, onOpenMaps),
        ConsoleAppTile("music", stringResource(R.string.tile_music), Icons.Filled.MusicNote, TileMusicRose, onOpenMusic),
        ConsoleAppTile("messages", stringResource(R.string.tile_messages), Icons.Filled.ChatBubble, TileMessagesTeal, onOpenMessages),
        ConsoleAppTile("media", stringResource(R.string.tile_now_playing), Icons.Filled.GraphicEq, TileMediaPurple, onOpenMusic),
        ConsoleAppTile("cast", stringResource(R.string.tile_cast), Icons.Filled.Cast, TileCastOrange, onOpenCast),
        ConsoleAppTile("calendar", stringResource(R.string.tile_calendar), Icons.Filled.CalendarMonth, TileCalendarRed, onOpenCalendar),
        ConsoleAppTile("auto", stringResource(R.string.tile_android_auto), Icons.Filled.DirectionsCar, TileAutoIndigo, onOpenAndroidAuto),
        ConsoleAppTile("diag", stringResource(R.string.tile_status), Icons.Outlined.Speed, TileDiagCyan, onOpenDiagnostics),
        ConsoleAppTile("settings", stringResource(R.string.tile_settings), Icons.Filled.Settings, TileSettingsSlate, onOpenSettings),
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        CockpitTealDeep,
                        CockpitTealMid,
                        CockpitTealGlow,
                        CockpitTealDeep,
                    )
                )
            ),
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
        ) {
            val isWide = maxWidth >= 600.dp
            val compactEcoBar = maxWidth < 880.dp
            val gridColumns = when {
                isWide && state.settings.displayPreset == DisplayPreset.COMPACT -> 5
                isWide -> 4
                state.settings.displayPreset == DisplayPreset.COMPACT -> 3
                else -> 2
            }

            val dockContent: @Composable () -> Unit = {
                CarSideDock(
                    state = state,
                    accentColor = accentColor,
                    showAppGrid = showAppGrid,
                    onOpenMaps = onOpenMaps,
                    onOpenMusic = onOpenMusic,
                    onOpenMessages = onOpenMessages,
                    onToggleGrid = { showAppGrid = !showAppGrid },
                    onBackToHub = onBackToHub,
                )
            }

            val mainDashboard: @Composable (Modifier) -> Unit = { mainModifier ->
                Column(
                    modifier = mainModifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    // Slim Cockpit Header with Car Ecosystem Quick Bar & End Trip button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(9.dp)
                                        .clip(CircleShape)
                                        .background(ActiveEmerald)
                                )
                                Text(
                                    text = stringResource(R.string.console_active_suffix, activeMode.shortLabel),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Text(
                                text = stringResource(
                                    R.string.console_started_at,
                                    state.activeSessionStartedAt ?: state.currentTimeText,
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.70f),
                            )
                        }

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

                            Button(
                                onClick = onEndTrip,
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AlertCoral.copy(alpha = 0.24f),
                                    contentColor = AlertCoral,
                                ),
                                border = BorderStroke(1.dp, AlertCoral.copy(alpha = 0.65f)),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .height(56.dp)
                                    .testTag("end_trip_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PowerSettingsNew,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.action_end_trip),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }

                    val availUpdate = state.updateState as? UpdateUiState.UpdateAvailable
                    if (availUpdate != null) {
                        UpdateAvailableBanner(
                            release = availUpdate.release,
                            onOpenUpdate = onOpenSettings,
                        )
                    }

                    AnimatedContent(
                        targetState = showAppGrid,
                        transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(180)) },
                        label = "console_mode_switch",
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                    ) { gridVisible ->
                        if (!gridVisible) {
                            CarSplitDashboard(
                                state = state,
                                accentColor = accentColor,
                                isWide = isWide,
                                onOpenMaps = onOpenMaps,
                                onMediaPrev = onMediaPrev,
                                onMediaPlayPause = onMediaPlayPause,
                                onMediaNext = onMediaNext,
                                onVolumeChange = onVolumeChange,
                            )
                        } else {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                ActiveAppDrawerView(
                                    state = state,
                                    isWide = isWide,
                                    accentColor = accentColor,
                                    loadAppIcon = loadAppIcon,
                                    onLaunchInstalledApp = onLaunchInstalledApp,
                                    onRefreshApps = onRefreshApps,
                                    onSetCustomFilter = onSetCustomFilter,
                                    onOpenCustomize = onOpenCustomizeApps,
                                    onOpenSystemAppSettings = onOpenSystemAppSettings,
                                    onExitApp = onExitApp,
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth(),
                                )

                                MediaControlBar(
                                    isPlaying = state.isPlayingIndicator,
                                    volume = state.telemetry.mediaVolume,
                                    maxVolume = state.telemetry.mediaMaxVolume,
                                    audioRouteLabel = state.settings.audioRoute.label,
                                    accentColor = accentColor,
                                    onPrev = onMediaPrev,
                                    onPlayPause = onMediaPlayPause,
                                    onNext = onMediaNext,
                                    onVolumeChange = onVolumeChange,
                                )
                            }
                        }
                    }
                }
            }

            if (isWide) {
                Row(modifier = Modifier.fillMaxSize()) {
                    if (state.settings.dockSide == DockSide.LEFT) {
                        dockContent()
                        mainDashboard(Modifier.weight(1f))
                    } else {
                        mainDashboard(Modifier.weight(1f))
                        dockContent()
                    }
                }
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    mainDashboard(Modifier.weight(1f))
                    PhoneBottomQuickDock(
                        state = state,
                        showAppGrid = showAppGrid,
                        accentColor = accentColor,
                        onOpenMaps = onOpenMaps,
                        onOpenMusic = onOpenMusic,
                        onOpenMessages = onOpenMessages,
                        onToggleGrid = { showAppGrid = !showAppGrid },
                        onOpenSettings = onOpenSettings,
                    )
                }
            }
        }
    }
}

@Composable
private fun CarSideDock(
    state: AutoLinkUiState,
    accentColor: Color,
    showAppGrid: Boolean,
    onOpenMaps: () -> Unit,
    onOpenMusic: () -> Unit,
    onOpenMessages: () -> Unit,
    onToggleGrid: () -> Unit,
    onBackToHub: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .width(88.dp)
            .fillMaxHeight(),
        color = Color(0xFF041414).copy(alpha = 0.88f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Clock + live Wi-Fi / BT / Battery indicator strip (matching screenshot top-left)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onBackToHub)
                    .padding(4.dp),
            ) {
                Text(
                    text = state.currentTimeText,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(
                        imageVector = Icons.Outlined.Wifi,
                        contentDescription = null,
                        tint = if (state.telemetry.wifiConnected) ActiveEmerald else Color.White.copy(alpha = 0.45f),
                        modifier = Modifier.size(14.dp),
                    )
                    Icon(
                        imageVector = Icons.Outlined.Bluetooth,
                        contentDescription = null,
                        tint = if (state.telemetry.btEnabled) accentColor else Color.White.copy(alpha = 0.45f),
                        modifier = Modifier.size(14.dp),
                    )
                    Icon(
                        imageVector = if (state.telemetry.isCharging) {
                            Icons.Outlined.BatteryChargingFull
                        } else {
                            Icons.Outlined.BatteryStd
                        },
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.80f),
                        modifier = Modifier.size(14.dp),
                    )
                }
            }

            // 3 CarPlay-style stacked rounded square app shortcuts (Maps, Music, Messages)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                DockAppIcon(Icons.Filled.Map, TileMapsBlue, "Mapas", onOpenMaps, "dock_maps_button")
                DockAppIcon(Icons.Filled.MusicNote, DockSpotifyGreen, "Música", onOpenMusic, "dock_music_button")
                DockAppIcon(Icons.Filled.ChatBubble, DockMessageGreen, "Mensajes", onOpenMessages, "dock_messages_button")
            }

            // 3x3 Grid / Split Dashboard toggle button at the bottom (matching screenshot)
            IconButton(
                onClick = onToggleGrid,
                modifier = Modifier
                    .size(56.dp)
                    .testTag("dock_home_button"),
            ) {
                Icon(
                    imageVector = if (showAppGrid) Icons.Filled.Dashboard else Icons.Filled.Apps,
                    contentDescription = if (showAppGrid) {
                        stringResource(R.string.dashboard_toggle_split)
                    } else {
                        stringResource(R.string.dashboard_toggle_grid)
                    },
                    tint = Color.White,
                    modifier = Modifier.size(30.dp),
                )
            }
        }
    }
}

@Composable
private fun DockAppIcon(
    icon: ImageVector,
    bgColor: Color,
    contentDescription: String,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = bgColor,
        shadowElevation = 4.dp,
        modifier = Modifier
            .size(56.dp)
            .testTag(testTag),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = Color.White,
                modifier = Modifier.size(28.dp),
            )
        }
    }
}

@Composable
private fun PhoneBottomQuickDock(
    state: AutoLinkUiState,
    showAppGrid: Boolean,
    accentColor: Color,
    onOpenMaps: () -> Unit,
    onOpenMusic: () -> Unit,
    onOpenMessages: () -> Unit,
    onToggleGrid: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color(0xFF041414).copy(alpha = 0.94f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DockAppIcon(Icons.Filled.Map, TileMapsBlue, "Mapas", onOpenMaps, "dock_maps_phone")
            DockAppIcon(Icons.Filled.MusicNote, DockSpotifyGreen, "Música", onOpenMusic, "dock_music_phone")
            DockAppIcon(Icons.Filled.ChatBubble, DockMessageGreen, "Mensajes", onOpenMessages, "dock_messages_phone")
            Surface(
                onClick = onToggleGrid,
                shape = RoundedCornerShape(16.dp),
                color = accentColor.copy(alpha = 0.24f),
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.55f)),
                modifier = Modifier
                    .size(56.dp)
                    .testTag("dock_grid_phone"),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (showAppGrid) Icons.Filled.Dashboard else Icons.Filled.Apps,
                        contentDescription = stringResource(R.string.dashboard_toggle_grid),
                        tint = Color.White,
                        modifier = Modifier.size(26.dp),
                    )
                }
            }
            DockAppIcon(Icons.Filled.Settings, TileSettingsSlate, "Ajustes", onOpenSettings, "dock_settings_phone")
        }
    }
}

@Composable
private fun ConsoleAppTileCard(
    tile: ConsoleAppTile,
    isCompact: Boolean,
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color(0xFF102829).copy(alpha = 0.88f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(if (isCompact) 1.05f else 1.22f)
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = tile.action)
            .testTag("tile_${tile.id}"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = tile.color,
                shadowElevation = 6.dp,
                modifier = Modifier.size(if (isCompact) 50.dp else 58.dp),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.background(
                        Brush.linearGradient(
                            colors = listOf(tile.color, tile.color.copy(alpha = 0.72f))
                        )
                    ),
                ) {
                    Icon(
                        imageVector = tile.icon,
                        contentDescription = tile.label,
                        tint = Color.White,
                        modifier = Modifier.size(if (isCompact) 26.dp else 30.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = tile.label,
                style = MaterialTheme.typography.titleSmall,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun MediaControlBar(
    isPlaying: Boolean,
    volume: Int,
    maxVolume: Int,
    audioRouteLabel: String,
    accentColor: Color,
    onPrev: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onVolumeChange: (Int) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color(0xFF0A2223).copy(alpha = 0.90f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(modifier = Modifier.weight(0.9f)) {
                Text(
                    text = stringResource(R.string.media_controls_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White,
                    maxLines = 1,
                )
                Text(
                    text = stringResource(R.string.media_output_label, audioRouteLabel),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.72f),
                    maxLines = 1,
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onPrev,
                    modifier = Modifier
                        .size(56.dp)
                        .testTag("media_prev_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.SkipPrevious,
                        contentDescription = "Pista anterior",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp),
                    )
                }
                Surface(
                    onClick = onPlayPause,
                    shape = CircleShape,
                    color = accentColor,
                    modifier = Modifier
                        .size(56.dp)
                        .testTag("media_play_pause_button"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = if (isPlaying) "Pausar" else "Reproducir",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                }
                IconButton(
                    onClick = onNext,
                    modifier = Modifier
                        .size(56.dp)
                        .testTag("media_next_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.SkipNext,
                        contentDescription = "Siguiente pista",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp),
                    )
                }
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                contentDescription = "Volumen multimedia",
                tint = Color.White.copy(alpha = 0.78f),
                modifier = Modifier.size(20.dp),
            )
            Slider(
                value = volume.toFloat(),
                onValueChange = { onVolumeChange(it.toInt()) },
                valueRange = 0f..maxVolume.coerceAtLeast(1).toFloat(),
                colors = SliderDefaults.colors(
                    thumbColor = Color.White,
                    activeTrackColor = Color.White,
                    inactiveTrackColor = Color.White.copy(alpha = 0.25f),
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("media_volume_slider"),
            )
        }
    }
}
