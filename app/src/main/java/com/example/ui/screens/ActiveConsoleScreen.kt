package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.example.ui.components.BundledArtworkImage
import com.example.ui.components.CarEcosystemQuickBar
import com.example.ui.components.UpdateAvailableBanner
import com.example.ui.theme.ActiveEmerald
import com.example.ui.theme.AlertCoral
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
    onMediaPrev: () -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaNext: () -> Unit,
    onVolumeChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onBackToHub() }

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
            .background(MaterialTheme.colorScheme.background),
    ) {
        BundledArtworkImage(
            resId = if (isMirror) R.drawable.img_mirror_preview else R.drawable.img_car_hub_bg,
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.background.copy(alpha = 0.80f),
                            MaterialTheme.colorScheme.background.copy(alpha = 0.88f),
                            MaterialTheme.colorScheme.background.copy(alpha = 0.96f),
                        )
                    )
                ),
        )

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
                    onOpenMaps = onOpenMaps,
                    onOpenMusic = onOpenMusic,
                    onOpenPhone = onOpenPhone,
                    onBackToHub = onBackToHub,
                    onEndTrip = onEndTrip,
                )
            }

            val mainDashboard: @Composable (Modifier) -> Unit = { mainModifier ->
                Column(
                    modifier = mainModifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Console Top Status Bar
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
                                    color = MaterialTheme.colorScheme.onBackground,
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
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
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
                                    containerColor = AlertCoral.copy(alpha = 0.22f),
                                    contentColor = AlertCoral,
                                ),
                                border = BorderStroke(1.dp, AlertCoral.copy(alpha = 0.65f)),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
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

                    // CarPlay / Android Auto App Grid
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(gridColumns),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(vertical = 4.dp),
                    ) {
                        items(tiles, key = { it.id }) { tile ->
                            ConsoleAppTileCard(
                                tile = tile,
                                isCompact = state.settings.displayPreset == DisplayPreset.COMPACT,
                            )
                        }
                    }

                    // Bottom Audio / Media Control Strip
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
                    // Compact phone bottom quick dock
                    PhoneBottomQuickDock(
                        state = state,
                        accentColor = accentColor,
                        onOpenMaps = onOpenMaps,
                        onOpenMusic = onOpenMusic,
                        onOpenPhone = onOpenPhone,
                        onBackToHub = onBackToHub,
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
    onOpenMaps: () -> Unit,
    onOpenMusic: () -> Unit,
    onOpenPhone: () -> Unit,
    onBackToHub: () -> Unit,
    onEndTrip: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .width(86.dp)
            .fillMaxHeight(),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = state.currentTimeText,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(
                        imageVector = Icons.Outlined.Wifi,
                        contentDescription = null,
                        tint = if (state.telemetry.wifiConnected) ActiveEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(13.dp),
                    )
                    Icon(
                        imageVector = Icons.Outlined.Bluetooth,
                        contentDescription = null,
                        tint = if (state.telemetry.btEnabled) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(13.dp),
                    )
                    Icon(
                        imageVector = if (state.telemetry.isCharging) {
                            Icons.Outlined.BatteryChargingFull
                        } else {
                            Icons.Outlined.BatteryStd
                        },
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(13.dp),
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                DockShortcutButton(Icons.Filled.Map, TileMapsBlue, "Mapas", onOpenMaps)
                DockShortcutButton(Icons.Filled.MusicNote, TileMusicRose, "Música", onOpenMusic)
                DockShortcutButton(Icons.Filled.Call, TilePhoneGreen, "Teléfono", onOpenPhone)
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                IconButton(
                    onClick = onBackToHub,
                    modifier = Modifier.testTag("dock_home_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Apps,
                        contentDescription = "Ir a pantalla principal",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(26.dp),
                    )
                }
                IconButton(
                    onClick = onEndTrip,
                    modifier = Modifier.testTag("dock_end_trip_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.PowerSettingsNew,
                        contentDescription = "Finalizar viaje",
                        tint = AlertCoral,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun DockShortcutButton(
    icon: ImageVector,
    tint: Color,
    contentDescription: String,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = tint.copy(alpha = 0.22f),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.45f)),
        modifier = Modifier.size(56.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(26.dp),
            )
        }
    }
}

@Composable
private fun PhoneBottomQuickDock(
    state: AutoLinkUiState,
    accentColor: Color,
    onOpenMaps: () -> Unit,
    onOpenMusic: () -> Unit,
    onOpenPhone: () -> Unit,
    onBackToHub: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DockShortcutButton(Icons.Filled.Map, TileMapsBlue, "Mapas", onOpenMaps)
            DockShortcutButton(Icons.Filled.MusicNote, TileMusicRose, "Música", onOpenMusic)
            DockShortcutButton(Icons.Filled.Call, TilePhoneGreen, "Teléfono", onOpenPhone)
            Surface(
                onClick = onBackToHub,
                shape = RoundedCornerShape(16.dp),
                color = accentColor.copy(alpha = 0.22f),
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.55f)),
                modifier = Modifier.size(56.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = state.currentTimeText,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
            DockShortcutButton(Icons.Filled.Settings, TileSettingsSlate, "Ajustes", onOpenSettings)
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
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.86f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.8f)),
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(if (isCompact) 1.05f else 1.18f)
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
                color = MaterialTheme.colorScheme.onSurface,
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
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Control Multimedia",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                    )
                    Text(
                        text = "Salida: $audioRouteLabel",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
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
                            tint = MaterialTheme.colorScheme.onSurface,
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
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = "Volumen multimedia",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
                Slider(
                    value = volume.toFloat(),
                    onValueChange = { onVolumeChange(it.toInt()) },
                    valueRange = 0f..maxVolume.coerceAtLeast(1).toFloat(),
                    colors = SliderDefaults.colors(
                        thumbColor = accentColor,
                        activeTrackColor = accentColor,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("media_volume_slider"),
                )
                Text(
                    text = "${(volume * 100 / maxVolume.coerceAtLeast(1))}%",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.width(40.dp),
                    textAlign = TextAlign.End,
                )
            }
        }
    }
}
