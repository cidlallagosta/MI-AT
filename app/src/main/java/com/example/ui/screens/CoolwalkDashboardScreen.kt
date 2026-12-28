package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ActiveMediaState
import com.example.model.AutoLinkUiState
import com.example.model.FavoriteDestination
import com.example.ui.theme.ActiveEmerald
import com.example.ui.theme.CoolwalkAccentBlue
import com.example.ui.theme.CoolwalkCanvasBg
import com.example.ui.theme.CoolwalkCardBg
import com.example.ui.theme.CoolwalkCardBorder
import com.example.ui.theme.CoolwalkCardElevated
import com.example.ui.theme.CoolwalkMapNightBg
import com.example.ui.theme.CoolwalkMapNightMajor
import com.example.ui.theme.CoolwalkMapNightPark
import com.example.ui.theme.CoolwalkMapNightRoad
import com.example.ui.theme.CoolwalkSearchBg
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MapPinTeal
import com.example.ui.theme.MapRouteBlue
import com.example.ui.theme.MirrorAmber

/**
 * Android Auto Coolwalk panoramic split-screen dashboard (1280x720):
 * - Left (~65%): Interactive Navigation / Map card with "Buscar destino..." bar.
 * - Right (~35%):
 *     - Top: Configurable frequent/favorite destination quick chips.
 *     - Bottom: Live MediaSession player card (Audible, Spotify, Mi RADIO, etc.).
 */
@Composable
fun CoolwalkDashboardScreen(
    state: AutoLinkUiState,
    defaultMapLabel: String,
    linkedMediaLabel: String,
    loadAppIcon: suspend (String) -> ImageBitmap?,
    onSearchDestination: (String) -> Unit,
    onOpenDefaultMaps: () -> Unit,
    onVoiceSearch: () -> Unit,
    onEditFavorites: () -> Unit,
    onOpenMediaApp: () -> Unit,
    onOpenMediaPicker: () -> Unit,
    onMediaPrev: () -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaNext: () -> Unit,
    onGrantMediaAccess: () -> Unit,
    onDismissMediaHint: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = MaterialTheme.colorScheme.background.let {
        (0.299f * it.red + 0.587f * it.green + 0.114f * it.blue) < 0.5f
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(if (isDark) CoolwalkCanvasBg else MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars.union(WindowInsets.displayCutout))
            .padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // LEFT PANEL (~65% width): Map / Navigation card with "Buscar destino..." top bar
            CoolwalkMapPanel(
                isDark = isDark,
                isOnline = state.isOnline,
                defaultMapLabel = defaultMapLabel,
                onSearchDestination = onSearchDestination,
                onOpenDefaultMaps = onOpenDefaultMaps,
                onVoiceSearch = onVoiceSearch,
                modifier = Modifier
                    .weight(0.65f)
                    .fillMaxHeight(),
            )

            // RIGHT PANEL (~35% width): Favorite destinations (top) + Active MediaSession (bottom)
            Column(
                modifier = Modifier
                    .weight(0.35f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CoolwalkFavoritesCard(
                    favorites = state.settings.favoriteDestinations,
                    onSelectDestination = { onSearchDestination(it.query) },
                    onEditFavorites = onEditFavorites,
                    isDark = isDark,
                    modifier = Modifier
                        .weight(0.46f)
                        .fillMaxWidth(),
                )

                CoolwalkMediaPlayerCard(
                    media = state.activeMedia,
                    linkedPackage = state.linkedMediaPackage,
                    linkedAppLabel = linkedMediaLabel,
                    loadAppIcon = loadAppIcon,
                    showMediaPermissionHint = !state.isNotificationListenerGranted && !state.isMediaAccessHintDismissed,
                    fallbackPlaying = state.isPlayingIndicator,
                    isDark = isDark,
                    onOpenMediaApp = onOpenMediaApp,
                    onOpenMediaPicker = onOpenMediaPicker,
                    onPrev = onMediaPrev,
                    onPlayPause = onMediaPlayPause,
                    onNext = onMediaNext,
                    onGrantAccess = onGrantMediaAccess,
                    onDismissHint = onDismissMediaHint,
                    modifier = Modifier
                        .weight(0.54f)
                        .fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun CoolwalkMapPanel(
    isDark: Boolean,
    isOnline: Boolean,
    defaultMapLabel: String,
    onSearchDestination: (String) -> Unit,
    onOpenDefaultMaps: () -> Unit,
    onVoiceSearch: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var searchText by remember { mutableStateOf("") }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (isDark) CoolwalkMapNightBg else Color(0xFFEAEFE8),
        border = BorderStroke(
            1.dp,
            if (isDark) CoolwalkCardBorder else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
        ),
        shadowElevation = 6.dp,
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onOpenDefaultMaps)
            .testTag("coolwalk_map_panel"),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Crisp automotive vector road canvas
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val parkColor = if (isDark) CoolwalkMapNightPark else Color(0xFFD5E6D0)
                val minorRoad = if (isDark) CoolwalkMapNightRoad else Color(0xFFD5DCD3)
                val majorRoad = if (isDark) CoolwalkMapNightMajor else Color.White

                drawRoundRect(
                    color = parkColor,
                    topLeft = Offset(w * 0.05f, h * 0.22f),
                    size = Size(w * 0.24f, h * 0.24f),
                    cornerRadius = CornerRadius(24f, 24f),
                )
                drawRoundRect(
                    color = parkColor,
                    topLeft = Offset(w * 0.66f, h * 0.58f),
                    size = Size(w * 0.28f, h * 0.30f),
                    cornerRadius = CornerRadius(24f, 24f),
                )
                drawRoundRect(
                    color = parkColor.copy(alpha = 0.7f),
                    topLeft = Offset(w * 0.54f, h * 0.14f),
                    size = Size(w * 0.18f, h * 0.18f),
                    cornerRadius = CornerRadius(20f, 20f),
                )

                listOf(
                    Offset(0f, h * 0.26f) to Offset(w, h * 0.38f),
                    Offset(0f, h * 0.62f) to Offset(w, h * 0.46f),
                    Offset(0f, h * 0.84f) to Offset(w, h * 0.74f),
                    Offset(w * 0.14f, 0f) to Offset(w * 0.30f, h),
                    Offset(w * 0.44f, 0f) to Offset(w * 0.62f, h),
                    Offset(w * 0.78f, 0f) to Offset(w * 0.92f, h),
                ).forEach { (start, end) ->
                    drawLine(minorRoad, start, end, strokeWidth = 8f, cap = StrokeCap.Round)
                }

                listOf(
                    Offset(0f, h * 0.44f) to Offset(w, h * 0.24f),
                    Offset(0f, h * 0.76f) to Offset(w, h * 0.56f),
                    Offset(w * 0.28f, 0f) to Offset(w * 0.42f, h),
                    Offset(w * 0.62f, 0f) to Offset(w * 0.78f, h),
                    Offset(w * 0.08f, h) to Offset(w * 0.92f, 0f),
                ).forEach { (start, end) ->
                    drawLine(majorRoad, start, end, strokeWidth = 19f, cap = StrokeCap.Round)
                }

                // Active blue GPS route highlight
                val route = Path().apply {
                    moveTo(w * 0.34f, h * 0.76f)
                    cubicTo(w * 0.46f, h * 0.62f, w * 0.52f, h * 0.58f, w * 0.58f, h * 0.44f)
                    cubicTo(w * 0.62f, h * 0.34f, w * 0.70f, h * 0.36f, w * 0.78f, h * 0.28f)
                }
                drawPath(
                    path = route,
                    color = MapRouteBlue.copy(alpha = 0.28f),
                    style = Stroke(width = 30f, cap = StrokeCap.Round, join = StrokeJoin.Round),
                )
                drawPath(
                    path = route,
                    color = if (isDark) CoolwalkAccentBlue else MapRouteBlue,
                    style = Stroke(width = 14f, cap = StrokeCap.Round, join = StrokeJoin.Round),
                )

                // Current vehicle puck
                val carOrigin = Offset(w * 0.34f, h * 0.76f)
                drawCircle(color = MapRouteBlue.copy(alpha = 0.22f), radius = 42f, center = carOrigin)
                drawCircle(color = Color.White, radius = 20f, center = carOrigin)
                drawCircle(color = MapRouteBlue, radius = 13f, center = carOrigin)

                // Destination pin
                val destPin = Offset(w * 0.78f, h * 0.28f)
                drawCircle(color = Color.White, radius = 22f, center = destPin)
                drawCircle(color = MapPinTeal, radius = 16f, center = destPin)
            }

            // TOP: "Buscar destino..." rounded search bar (Coolwalk signature)
            Surface(
                shape = RoundedCornerShape(50),
                color = if (isDark) CoolwalkSearchBg.copy(alpha = 0.94f) else Color.White.copy(alpha = 0.96f),
                border = BorderStroke(
                    1.25.dp,
                    if (isDark) Color.White.copy(alpha = 0.14f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                ),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 14.dp)
                    .height(54.dp)
                    .testTag("coolwalk_map_search_bar"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 16.dp, end = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = if (isDark) CoolwalkAccentBlue else MapRouteBlue,
                        modifier = Modifier.size(24.dp),
                    )
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchText.isEmpty()) {
                            Text(
                                text = stringResource(R.string.coolwalk_search_hint),
                                style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp),
                                color = if (isDark) Color.White.copy(alpha = 0.60f) else Color(0xFF4A5568),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        BasicTextField(
                            value = searchText,
                            onValueChange = { searchText = it },
                            singleLine = true,
                            textStyle = TextStyle(
                                color = if (isDark) Color.White else Color(0xFF0F172A),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                            ),
                            cursorBrush = SolidColor(CoolwalkAccentBlue),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(
                                onSearch = {
                                    onSearchDestination(searchText.trim())
                                    searchText = ""
                                }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("coolwalk_map_search_input"),
                        )
                    }

                    if (searchText.isNotBlank()) {
                        Surface(
                            onClick = {
                                onSearchDestination(searchText.trim())
                                searchText = ""
                            },
                            shape = CircleShape,
                            color = ElectricBlue,
                            modifier = Modifier
                                .size(44.dp)
                                .testTag("coolwalk_map_search_go"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Navigation,
                                    contentDescription = "Ir",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    } else {
                        IconButton(
                            onClick = onVoiceSearch,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("coolwalk_map_mic_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Mic,
                                contentDescription = stringResource(R.string.coolwalk_dock_mic),
                                tint = if (isDark) Color.White.copy(alpha = 0.85f) else Color(0xFF1F2937),
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    }
                }
            }

            // BOTTOM-LEFT: Active map app quick-launch chip
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xD911161F),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(14.dp),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MapPinTeal.copy(alpha = 0.22f),
                        modifier = Modifier.size(34.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Navigation,
                                contentDescription = null,
                                tint = MapPinTeal,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                    Column {
                        Text(
                            text = defaultMapLabel,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            maxLines = 1,
                        )
                        Text(
                            text = stringResource(R.string.coolwalk_nav_open) +
                                if (isOnline) " · Online" else " · Offline",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isOnline) ActiveEmerald else MirrorAmber,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CoolwalkFavoritesCard(
    favorites: List<FavoriteDestination>,
    onSelectDestination: (FavoriteDestination) -> Unit,
    onEditFavorites: () -> Unit,
    isDark: Boolean,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (isDark) CoolwalkCardBg else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (isDark) CoolwalkCardBorder else MaterialTheme.colorScheme.outline),
        shadowElevation = 4.dp,
        modifier = modifier.testTag("coolwalk_favorites_card"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.coolwalk_favorites_title),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = if (isDark) Color.White else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                IconButton(
                    onClick = onEditFavorites,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("coolwalk_edit_favorites_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = stringResource(R.string.coolwalk_favorites_edit),
                        tint = if (isDark) CoolwalkAccentBlue else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            val rows = favorites.take(4).chunked(2)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                rows.forEach { pair ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        pair.forEach { dest ->
                            FavoriteDestinationChip(
                                dest = dest,
                                isDark = isDark,
                                onClick = { onSelectDestination(dest) },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FavoriteDestinationChip(
    dest: FavoriteDestination,
    isDark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val icon: ImageVector
    val tint: Color
    when (dest.iconKey) {
        "home" -> {
            icon = Icons.Rounded.Home
            tint = MapPinTeal
        }
        "work" -> {
            icon = Icons.Rounded.Work
            tint = CoolwalkAccentBlue
        }
        "gas" -> {
            icon = Icons.Rounded.LocalGasStation
            tint = MirrorAmber
        }
        "star" -> {
            icon = Icons.Rounded.Star
            tint = ActiveEmerald
        }
        else -> {
            icon = Icons.Rounded.Place
            tint = ElectricBlue
        }
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (isDark) CoolwalkCardElevated else MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(
            1.dp,
            if (isDark) Color.White.copy(alpha = 0.08f) else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = modifier.testTag("coolwalk_fav_${dest.id}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = tint.copy(alpha = 0.20f),
                modifier = Modifier.size(34.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = tint,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Text(
                text = dest.label,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = if (isDark) Color.White else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun CoolwalkMediaPlayerCard(
    media: ActiveMediaState,
    linkedPackage: String,
    linkedAppLabel: String,
    loadAppIcon: suspend (String) -> ImageBitmap?,
    showMediaPermissionHint: Boolean,
    fallbackPlaying: Boolean,
    isDark: Boolean,
    onOpenMediaApp: () -> Unit,
    onOpenMediaPicker: () -> Unit,
    onPrev: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onGrantAccess: () -> Unit,
    onDismissHint: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var linkedAppIcon by remember(linkedPackage) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(linkedPackage, loadAppIcon) {
        linkedAppIcon = if (linkedPackage.isNotBlank()) loadAppIcon(linkedPackage) else null
    }

    val hasLinkedApp = linkedPackage.isNotBlank()
    val useActiveSession = media.hasActiveSession &&
        media.title.isNotBlank() &&
        (media.isPlaying || linkedPackage.isBlank() || media.packageName == linkedPackage)

    val isPlaying = if (media.hasActiveSession) media.isPlaying else fallbackPlaying

    val displayTitle = when {
        useActiveSession -> media.title
        hasLinkedApp -> linkedAppLabel.ifBlank { linkedPackage }
        else -> stringResource(R.string.coolwalk_media_link_title)
    }

    val displaySubtitle = when {
        useActiveSession && media.artist.isNotBlank() && media.appLabel.isNotBlank() && media.artist != media.appLabel ->
            "${media.artist} · ${media.appLabel}"
        useActiveSession && media.artist.isNotBlank() -> media.artist
        useActiveSession && media.appLabel.isNotBlank() -> media.appLabel
        hasLinkedApp -> stringResource(R.string.coolwalk_media_tap_open_or_play)
        else -> stringResource(R.string.coolwalk_media_link_subtitle)
    }

    val cardClickAction = if (hasLinkedApp) onOpenMediaApp else onOpenMediaPicker

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (isDark) CoolwalkCardBg else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (isDark) CoolwalkCardBorder else MaterialTheme.colorScheme.outline),
        shadowElevation = 4.dp,
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = cardClickAction)
            .testTag("coolwalk_media_card"),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                // Top: Real app icon / album art + track metadata (leaves space on right for picker button)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 38.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFF101318),
                        modifier = Modifier.size(60.dp),
                    ) {
                        val art = if (useActiveSession) media.albumArt else null
                        val iconToDisplay = art ?: linkedAppIcon
                        if (iconToDisplay != null) {
                            Image(
                                bitmap = iconToDisplay,
                                contentDescription = displayTitle,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        } else {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(
                                                ElectricBlue,
                                                Color(0xFF5B3CE8),
                                            )
                                        )
                                    ),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MusicNote,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(28.dp),
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = displayTitle,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = if (isDark) Color.White else MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = displaySubtitle,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                            color = if (isDark) Color.White.copy(alpha = 0.72f) else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                // Compact & dismissible notification access pill
                if (showMediaPermissionHint) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = CoolwalkAccentBlue.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, CoolwalkAccentBlue.copy(alpha = 0.30f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 8.dp, end = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.NotificationsActive,
                                contentDescription = null,
                                tint = CoolwalkAccentBlue,
                                modifier = Modifier.size(15.dp),
                            )
                            Text(
                                text = stringResource(R.string.coolwalk_media_permission_compact),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isDark) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Surface(
                                onClick = onGrantAccess,
                                shape = RoundedCornerShape(8.dp),
                                color = CoolwalkAccentBlue.copy(alpha = 0.22f),
                                modifier = Modifier.testTag("coolwalk_grant_media_access_button"),
                            ) {
                                Text(
                                    text = stringResource(R.string.coolwalk_media_grant),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = CoolwalkAccentBlue,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                )
                            }
                            IconButton(
                                onClick = onDismissHint,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("coolwalk_dismiss_media_hint_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.coolwalk_media_dismiss_hint),
                                    tint = if (isDark) Color.White.copy(alpha = 0.65f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                }

                // Bottom: Big driving-safe transport controls (Prev / Play-Pause / Next)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = onPrev,
                        modifier = Modifier
                            .size(52.dp)
                            .testTag("media_prev_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SkipPrevious,
                            contentDescription = "Pista anterior",
                            tint = if (isDark) Color.White else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(34.dp),
                        )
                    }

                    Surface(
                        onClick = onPlayPause,
                        shape = CircleShape,
                        color = if (isDark) Color.White else ElectricBlue,
                        modifier = Modifier
                            .size(58.dp)
                            .testTag("media_play_pause_button"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (isPlaying) "Pausar" else "Reproducir",
                                tint = if (isDark) Color(0xFF0E1218) else Color.White,
                                modifier = Modifier.size(34.dp),
                            )
                        }
                    }

                    IconButton(
                        onClick = onNext,
                        modifier = Modifier
                            .size(52.dp)
                            .testTag("media_next_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SkipNext,
                            contentDescription = "Siguiente pista",
                            tint = if (isDark) Color.White else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(34.dp),
                        )
                    }
                }
            }

            // Discrete top-right button to link or switch the media app (Audible / Mi RADIO / Spotify / etc.)
            IconButton(
                onClick = onOpenMediaPicker,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .size(48.dp)
                    .testTag("coolwalk_media_picker_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.SwapHoriz,
                    contentDescription = stringResource(R.string.coolwalk_media_change_app),
                    tint = if (isDark) Color.White.copy(alpha = 0.72f) else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}
