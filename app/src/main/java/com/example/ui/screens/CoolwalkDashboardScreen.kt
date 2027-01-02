package com.example.ui.screens

import android.graphics.Rect
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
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
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Splitscreen
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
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
import com.example.ui.theme.CoolwalkSearchBg
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MapPinTeal
import com.example.ui.theme.MirrorAmber

/**
 * Android Auto Coolwalk / Zlink5 panoramic split-screen dashboard (1280x720):
 * - Left (~62%): Real navigation app launcher & split-screen dock target (Google Maps, iGO, Waze, Sygic, OsmAnd).
 *     Tap launches split-screen using exact screen bounds (with SPRD full-screen fallback).
 *     Long-press opens navigator picker.
 * - Right (~38%):
 *     - Top: Configurable frequent/favorite destination quick chips (non-truncating at 853dp).
 *     - Bottom: Clean Audible / Spotify / Mi RADIO MediaSession player card.
 */
@Composable
fun CoolwalkDashboardScreen(
    state: AutoLinkUiState,
    resolvedMapPackage: String,
    defaultMapLabel: String,
    linkedMediaLabel: String,
    loadAppIcon: suspend (String) -> ImageBitmap?,
    onSearchDestination: (String, Rect?) -> Unit,
    onOpenNavSplit: (Rect?) -> Unit,
    onOpenNavFullScreen: () -> Unit,
    onOpenNavPicker: () -> Unit,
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
    var leftPanelBounds by remember { mutableStateOf<Rect?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(if (isDark) CoolwalkCanvasBg else MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars.union(WindowInsets.displayCutout))
            .padding(start = 10.dp, end = 10.dp, top = 10.dp, bottom = 8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // LEFT PANEL (~62%): Real Navigation App dock host (Google Maps / iGO / Waze / Sygic / OsmAnd)
            CoolwalkRealNavPanel(
                isDark = isDark,
                isOnline = state.isOnline,
                resolvedMapPackage = resolvedMapPackage,
                defaultMapLabel = defaultMapLabel,
                loadAppIcon = loadAppIcon,
                onBoundsChanged = { leftPanelBounds = it },
                onSearchDestination = { query -> onSearchDestination(query, leftPanelBounds) },
                onOpenSplit = { onOpenNavSplit(leftPanelBounds) },
                onOpenFullScreen = onOpenNavFullScreen,
                onOpenPicker = onOpenNavPicker,
                onVoiceSearch = onVoiceSearch,
                modifier = Modifier
                    .weight(0.61f)
                    .fillMaxHeight(),
            )

            // RIGHT PANEL (~39%): Favorite destinations (top) + Clean MediaSession player (bottom)
            Column(
                modifier = Modifier
                    .weight(0.39f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                CoolwalkFavoritesCard(
                    favorites = state.settings.favoriteDestinations,
                    onSelectDestination = { onSearchDestination(it.query, leftPanelBounds) },
                    onEditFavorites = onEditFavorites,
                    isDark = isDark,
                    modifier = Modifier
                        .weight(0.41f)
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
                        .weight(0.59f)
                        .fillMaxWidth(),
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CoolwalkRealNavPanel(
    isDark: Boolean,
    isOnline: Boolean,
    resolvedMapPackage: String,
    defaultMapLabel: String,
    loadAppIcon: suspend (String) -> ImageBitmap?,
    onBoundsChanged: (Rect) -> Unit,
    onSearchDestination: (String) -> Unit,
    onOpenSplit: () -> Unit,
    onOpenFullScreen: () -> Unit,
    onOpenPicker: () -> Unit,
    onVoiceSearch: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var searchText by remember { mutableStateOf("") }
    var navIcon by remember(resolvedMapPackage) { mutableStateOf<ImageBitmap?>(null) }
    val rootView = LocalView.current

    LaunchedEffect(resolvedMapPackage, loadAppIcon) {
        navIcon = if (resolvedMapPackage.isNotBlank()) loadAppIcon(resolvedMapPackage) else null
    }

    val hasNavApp = resolvedMapPackage.isNotBlank()
    val panelClickAction = if (hasNavApp) onOpenSplit else onOpenPicker

    val gradientBg = if (isDark) {
        Brush.linearGradient(
            colors = listOf(Color(0xFF101925), Color(0xFF162436), Color(0xFF0E1520))
        )
    } else {
        Brush.linearGradient(
            colors = listOf(Color(0xFFEBF2F9), Color(0xFFDDE8F3), Color(0xFFE9EFF6))
        )
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (isDark) Color(0xFF121C29) else Color(0xFFEBF2F9),
        border = BorderStroke(
            1.dp,
            if (isDark) CoolwalkCardBorder else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
        ),
        shadowElevation = 6.dp,
        modifier = modifier
            .onGloballyPositioned { coords ->
                val b = coords.boundsInRoot()
                val winLoc = IntArray(2)
                rootView.getLocationOnScreen(winLoc)
                val rect = Rect(
                    (b.left + winLoc[0]).toInt(),
                    (b.top + winLoc[1]).toInt(),
                    (b.right + winLoc[0]).toInt(),
                    (b.bottom + winLoc[1]).toInt(),
                )
                onBoundsChanged(rect)
            }
            .clip(RoundedCornerShape(20.dp))
            .combinedClickable(
                onClick = panelClickAction,
                onLongClick = onOpenPicker,
            )
            .testTag("coolwalk_map_panel"),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(gradientBg)
                .padding(14.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                // TOP: "Buscar destino..." rounded search bar -> searches directly in real nav app
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isDark) CoolwalkSearchBg.copy(alpha = 0.96f) else Color.White.copy(alpha = 0.96f),
                    border = BorderStroke(
                        1.25.dp,
                        if (isDark) Color.White.copy(alpha = 0.16f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                    ),
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("coolwalk_map_search_bar"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 14.dp, end = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = if (isDark) CoolwalkAccentBlue else ElectricBlue,
                            modifier = Modifier.size(22.dp),
                        )
                        Box(modifier = Modifier.weight(1f)) {
                            if (searchText.isEmpty()) {
                                Text(
                                    text = stringResource(R.string.coolwalk_search_hint),
                                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                                    color = if (isDark) Color.White.copy(alpha = 0.62f) else Color(0xFF4A5568),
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
                                    fontSize = 15.sp,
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
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                    }
                }

                // CENTER: Real installed navigator badge (icon + name + split/fullscreen launch buttons)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = if (isDark) Color(0xFF1A283A) else Color.White,
                        border = BorderStroke(
                            1.5.dp,
                            if (isDark) CoolwalkAccentBlue.copy(alpha = 0.35f) else ElectricBlue.copy(alpha = 0.25f),
                        ),
                        shadowElevation = 6.dp,
                        modifier = Modifier.size(72.dp),
                    ) {
                        val loaded = navIcon
                        if (loaded != null) {
                            Image(
                                bitmap = loaded,
                                contentDescription = defaultMapLabel,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(20.dp)),
                            )
                        } else {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Map,
                                    contentDescription = null,
                                    tint = MapPinTeal,
                                    modifier = Modifier.size(38.dp),
                                )
                            }
                        }
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = if (hasNavApp) defaultMapLabel else stringResource(R.string.coolwalk_nav_no_app),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = if (isDark) Color.White else Color(0xFF0F172A),
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(if (isOnline) ActiveEmerald else MirrorAmber)
                            )
                            Text(
                                text = if (hasNavApp) {
                                    stringResource(R.string.coolwalk_nav_ready_sub)
                                } else {
                                    stringResource(R.string.coolwalk_nav_no_app_sub)
                                },
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                                color = if (isDark) Color.White.copy(alpha = 0.72f) else Color(0xFF475569),
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    if (hasNavApp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Button(
                                onClick = onOpenSplit,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ElectricBlue,
                                    contentColor = Color.White,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("coolwalk_nav_open_split_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Splitscreen,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.coolwalk_nav_split_action),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }

                            OutlinedButton(
                                onClick = onOpenFullScreen,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (isDark) Color.White.copy(alpha = 0.30f) else ElectricBlue.copy(alpha = 0.45f),
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("coolwalk_nav_open_fullscreen_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.OpenInFull,
                                    contentDescription = null,
                                    tint = if (isDark) Color.White else ElectricBlue,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.coolwalk_nav_fullscreen_action),
                                    color = if (isDark) Color.White else ElectricBlue,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }

                // BOTTOM: Discrete long-press hint + explicit Change Navigator button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.coolwalk_nav_change_hint),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp),
                        color = if (isDark) Color.White.copy(alpha = 0.56f) else Color(0xFF64748B),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Surface(
                        onClick = onOpenPicker,
                        shape = RoundedCornerShape(12.dp),
                        color = if (isDark) Color.White.copy(alpha = 0.10f) else Color.White.copy(alpha = 0.85f),
                        border = BorderStroke(
                            1.dp,
                            if (isDark) Color.White.copy(alpha = 0.16f) else MaterialTheme.colorScheme.outlineVariant,
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("coolwalk_nav_picker_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SwapHoriz,
                                contentDescription = stringResource(R.string.coolwalk_nav_change_hint),
                                tint = if (isDark) CoolwalkAccentBlue else ElectricBlue,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = "Cambiar",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (isDark) Color.White else Color(0xFF0F172A),
                            )
                        }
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
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.coolwalk_favorites_title),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = if (isDark) Color.White else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 4.dp),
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
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            val rows = favorites.take(4).chunked(2)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                rows.forEach { pair ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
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
        shape = RoundedCornerShape(13.dp),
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
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = tint.copy(alpha = 0.20f),
                modifier = Modifier.size(28.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = tint,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
            Text(
                text = dest.label,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 12.5.sp,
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
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                // Top: Generous album art / linked app icon + clean readable metadata
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 36.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFF101318),
                        modifier = Modifier.size(64.dp),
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
                                            colors = listOf(ElectricBlue, Color(0xFF5B3CE8))
                                        )
                                    ),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MusicNote,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(30.dp),
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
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

                // Bottom-center: Big driving-safe transport controls (Anterior / Play-Pause / Siguiente)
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
                            .size(62.dp)
                            .testTag("media_play_pause_button"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (isPlaying) "Pausar" else "Reproducir",
                                tint = if (isDark) Color(0xFF0E1218) else Color.White,
                                modifier = Modifier.size(36.dp),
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

                // Clean, non-overlapping slim permission strip ONLY when notification access is missing
                if (showMediaPermissionHint) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = CoolwalkAccentBlue.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, CoolwalkAccentBlue.copy(alpha = 0.28f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 10.dp),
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
                                text = stringResource(R.string.coolwalk_media_perm_badge),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp),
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
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                    ),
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
