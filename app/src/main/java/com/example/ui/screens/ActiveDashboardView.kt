package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.outlined.Wifi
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AutoLinkUiState
import com.example.ui.theme.ActiveEmerald
import com.example.ui.theme.CockpitGlassBorder
import com.example.ui.theme.CockpitGlassCard
import com.example.ui.theme.MapPaperBg
import com.example.ui.theme.MapPinTeal
import com.example.ui.theme.MapRoadMajor
import com.example.ui.theme.MapRoadMinor
import com.example.ui.theme.MapRouteBlue
import com.example.ui.theme.MirrorAmber

/**
 * CarPlay / Android Auto split-screen dashboard layout matching the user's active screenshot:
 * - Left: Large rounded Map quick-launch card with clean route visualization
 * - Right top: Quick Navigation / Active Trip card with circular Home icon
 * - Right bottom: Now Playing Media card with art badge, live audio state, slider & big controls
 */
@Composable
fun CarSplitDashboard(
    state: AutoLinkUiState,
    accentColor: Color,
    isWide: Boolean,
    onOpenMaps: () -> Unit,
    onMediaPrev: () -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaNext: () -> Unit,
    onVolumeChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (isWide) {
        Row(
            modifier = modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            SplitMapCard(
                isOnline = state.isOnline,
                onOpenMaps = onOpenMaps,
                modifier = Modifier
                    .weight(1.18f)
                    .fillMaxHeight(),
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                QuickDestinationCard(
                    startedAt = state.activeSessionStartedAt ?: state.currentTimeText,
                    modeLabel = (state.activeMode ?: state.selectedMode).shortLabel,
                    onClick = onOpenMaps,
                    modifier = Modifier
                        .weight(0.36f)
                        .fillMaxWidth(),
                )

                NowPlayingGlassCard(
                    isPlaying = state.isPlayingIndicator,
                    volume = state.telemetry.mediaVolume,
                    maxVolume = state.telemetry.mediaMaxVolume,
                    audioRouteLabel = state.settings.audioRoute.label,
                    accentColor = accentColor,
                    onPrev = onMediaPrev,
                    onPlayPause = onMediaPlayPause,
                    onNext = onMediaNext,
                    onVolumeChange = onVolumeChange,
                    modifier = Modifier
                        .weight(0.64f)
                        .fillMaxWidth(),
                )
            }
        }
    } else {
        Column(
            modifier = modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SplitMapCard(
                isOnline = state.isOnline,
                onOpenMaps = onOpenMaps,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            )
            QuickDestinationCard(
                startedAt = state.activeSessionStartedAt ?: state.currentTimeText,
                modeLabel = (state.activeMode ?: state.selectedMode).shortLabel,
                onClick = onOpenMaps,
                modifier = Modifier
                    .height(84.dp)
                    .fillMaxWidth(),
            )
            NowPlayingGlassCard(
                isPlaying = state.isPlayingIndicator,
                volume = state.telemetry.mediaVolume,
                maxVolume = state.telemetry.mediaMaxVolume,
                audioRouteLabel = state.settings.audioRoute.label,
                accentColor = accentColor,
                onPrev = onMediaPrev,
                onPlayPause = onMediaPlayPause,
                onNext = onMediaNext,
                onVolumeChange = onVolumeChange,
                modifier = Modifier
                    .height(210.dp)
                    .fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun SplitMapCard(
    isOnline: Boolean,
    onOpenMaps: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = MapPaperBg,
        border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.25f)),
        shadowElevation = 8.dp,
        modifier = modifier
            .clip(RoundedCornerShape(26.dp))
            .clickable(onClick = onOpenMaps)
            .testTag("dashboard_map_card"),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Crisp CarPlay-style road grid + blue route preview
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Base parks/blocks
                drawRoundRect(
                    color = Color(0xFFDCE8D6),
                    topLeft = Offset(w * 0.04f, h * 0.08f),
                    size = Size(w * 0.26f, h * 0.24f),
                    cornerRadius = CornerRadius(18f, 18f),
                )
                drawRoundRect(
                    color = Color(0xFFDCE8D6),
                    topLeft = Offset(w * 0.64f, h * 0.62f),
                    size = Size(w * 0.30f, h * 0.28f),
                    cornerRadius = CornerRadius(18f, 18f),
                )

                // Minor street grid
                val minorStroke = Stroke(width = 7f, cap = StrokeCap.Round)
                listOf(
                    Offset(0f, h * 0.20f) to Offset(w, h * 0.34f),
                    Offset(0f, h * 0.56f) to Offset(w, h * 0.42f),
                    Offset(0f, h * 0.80f) to Offset(w, h * 0.68f),
                    Offset(w * 0.16f, 0f) to Offset(w * 0.32f, h),
                    Offset(w * 0.48f, 0f) to Offset(w * 0.66f, h),
                    Offset(w * 0.78f, 0f) to Offset(w * 0.92f, h),
                ).forEach { (start, end) ->
                    drawLine(color = MapRoadMinor, start = start, end = end, strokeWidth = minorStroke.width)
                }

                // Major white avenues
                val majorStroke = 18f
                listOf(
                    Offset(0f, h * 0.36f) to Offset(w, h * 0.16f),
                    Offset(0f, h * 0.72f) to Offset(w, h * 0.52f),
                    Offset(w * 0.28f, 0f) to Offset(w * 0.44f, h),
                    Offset(w * 0.62f, 0f) to Offset(w * 0.80f, h),
                    Offset(w * 0.08f, h) to Offset(w * 0.92f, 0f),
                ).forEach { (start, end) ->
                    drawLine(
                        color = MapRoadMajor,
                        start = start,
                        end = end,
                        strokeWidth = majorStroke,
                        cap = StrokeCap.Round,
                    )
                }

                // Active blue route polyline (matching screenshot)
                val routePath = Path().apply {
                    moveTo(w * 0.74f, h * 0.72f)
                    cubicTo(
                        w * 0.55f, h * 0.80f,
                        w * 0.52f, h * 0.58f,
                        w * 0.46f, h * 0.44f,
                    )
                    cubicTo(
                        w * 0.42f, h * 0.32f,
                        w * 0.34f, h * 0.38f,
                        w * 0.28f, h * 0.30f,
                    )
                }
                drawPath(
                    path = routePath,
                    color = MapRouteBlue.copy(alpha = 0.28f),
                    style = Stroke(width = 30f, cap = StrokeCap.Round, join = StrokeJoin.Round),
                )
                drawPath(
                    path = routePath,
                    color = MapRouteBlue,
                    style = Stroke(width = 16f, cap = StrokeCap.Round, join = StrokeJoin.Round),
                )

                // Current position halo + blue dot
                val origin = Offset(w * 0.74f, h * 0.72f)
                drawCircle(color = Color.White, radius = 26f, center = origin)
                drawCircle(color = MapRouteBlue, radius = 16f, center = origin)

                // Destination teal halo
                val dest = Offset(w * 0.28f, h * 0.30f)
                drawCircle(color = Color.White, radius = 32f, center = dest)
                drawCircle(color = MapPinTeal, radius = 26f, center = dest)
            }

            // Floating Home icon inside the teal destination pin (aligned top-left area)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
            ) {
                // Live network badge (top-right)
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFF0E1B1F).copy(alpha = 0.82f),
                    modifier = Modifier.align(Alignment.TopEnd),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Wifi,
                            contentDescription = null,
                            tint = if (isOnline) ActiveEmerald else MirrorAmber,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = if (isOnline) "Online" else "Offline",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }

                // Bottom-left quick-launch chip
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF0B1C20).copy(alpha = 0.88f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.20f)),
                    modifier = Modifier.align(Alignment.BottomStart),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Navigation,
                            contentDescription = null,
                            tint = MapPinTeal,
                            modifier = Modifier.size(20.dp),
                        )
                        Column {
                            Text(
                                text = stringResource(R.string.dashboard_map_open),
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = stringResource(R.string.dashboard_map_ready),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.78f),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickDestinationCard(
    startedAt: String,
    modeLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = CockpitGlassCard.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, CockpitGlassBorder.copy(alpha = 0.70f)),
        modifier = modifier
            .clip(RoundedCornerShape(26.dp))
            .clickable(onClick = onClick)
            .testTag("dashboard_destination_card"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = MapPinTeal,
                modifier = Modifier.size(58.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Home,
                        contentDescription = stringResource(R.string.dashboard_nav_title),
                        tint = Color.White,
                        modifier = Modifier.size(30.dp),
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = stringResource(R.string.dashboard_nav_title),
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(R.string.dashboard_nav_subtitle, "$modeLabel · $startedAt"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.78f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun NowPlayingGlassCard(
    isPlaying: Boolean,
    volume: Int,
    maxVolume: Int,
    audioRouteLabel: String,
    accentColor: Color,
    onPrev: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onVolumeChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = CockpitGlassCard.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, CockpitGlassBorder.copy(alpha = 0.70f)),
        modifier = modifier.testTag("dashboard_media_card"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Warm album-style emblem badge
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFF101318),
                    modifier = Modifier.size(68.dp),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        MirrorAmber,
                                        accentColor.copy(alpha = 0.55f),
                                        Color(0xFF0A0D12),
                                    )
                                )
                            ),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MusicNote,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(34.dp),
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = if (isPlaying) {
                            stringResource(R.string.dashboard_media_playing)
                        } else {
                            stringResource(R.string.dashboard_media_paused)
                        },
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = stringResource(R.string.media_output_label, audioRouteLabel),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.78f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            // Sleek white volume / output slider bar matching screenshot
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Slider(
                    value = volume.toFloat(),
                    onValueChange = { onVolumeChange(it.toInt()) },
                    valueRange = 0f..maxVolume.coerceAtLeast(1).toFloat(),
                    colors = SliderDefaults.colors(
                        thumbColor = Color.White,
                        activeTrackColor = Color.White,
                        inactiveTrackColor = Color.White.copy(alpha = 0.28f),
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("media_volume_slider"),
                )
                Text(
                    text = "${(volume * 100 / maxVolume.coerceAtLeast(1))}%",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White.copy(alpha = 0.85f),
                    fontWeight = FontWeight.SemiBold,
                )
            }

            // Big driving-safe Prev / Play-Pause / Next buttons (>= 56dp)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onPrev,
                    modifier = Modifier
                        .size(60.dp)
                        .testTag("media_prev_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.SkipPrevious,
                        contentDescription = "Pista anterior",
                        tint = Color.White,
                        modifier = Modifier.size(38.dp),
                    )
                }

                Surface(
                    onClick = onPlayPause,
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.16f),
                    border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .size(64.dp)
                        .testTag("media_play_pause_button"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = if (isPlaying) "Pausar" else "Reproducir",
                            tint = Color.White,
                            modifier = Modifier.size(38.dp),
                        )
                    }
                }

                IconButton(
                    onClick = onNext,
                    modifier = Modifier
                        .size(60.dp)
                        .testTag("media_next_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.SkipNext,
                        contentDescription = "Siguiente pista",
                        tint = Color.White,
                        modifier = Modifier.size(38.dp),
                    )
                }
            }
        }
    }
}
