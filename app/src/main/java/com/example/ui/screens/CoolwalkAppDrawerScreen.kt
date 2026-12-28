package com.example.ui.screens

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
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AutoLinkUiState
import com.example.model.InstalledAppInfo
import com.example.ui.theme.AlertCoral
import com.example.ui.theme.CoolwalkAccentBlue
import com.example.ui.theme.CoolwalkCanvasBg
import com.example.ui.theme.TileSettingsSlate

private sealed interface DrawerGridItem {
    data object Exit : DrawerGridItem
    data object Settings : DrawerGridItem
    data class App(val info: InstalledAppInfo) : DrawerGridItem
}

/**
 * Android Auto Coolwalk App Drawer:
 * Clean 4 columns x 3 rows grid (12 items per page) with horizontal paging.
 * Slot 1: "Salir" (closes MI-AT or returns to car launcher).
 * Slot 2: "Ajustes" (opens MI-AT Settings).
 * Remaining slots: All real launchable apps installed on the device (excluding MI-AT).
 */
@Composable
fun CoolwalkAppDrawerScreen(
    state: AutoLinkUiState,
    loadAppIcon: suspend (String) -> ImageBitmap?,
    onExitToLauncher: () -> Unit,
    onOpenSettings: () -> Unit,
    onLaunchApp: (InstalledAppInfo) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = MaterialTheme.colorScheme.background.let {
        (0.299f * it.red + 0.587f * it.green + 0.114f * it.blue) < 0.5f
    }

    val allItems = remember(state.installedApps) {
        buildList<DrawerGridItem> {
            add(DrawerGridItem.Exit)
            add(DrawerGridItem.Settings)
            state.installedApps.forEach { add(DrawerGridItem.App(it)) }
        }
    }
    val pages = remember(allItems) { allItems.chunked(12) }
    val pagerState = rememberPagerState(pageCount = { pages.size.coerceAtLeast(1) })

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(if (isDark) CoolwalkCanvasBg else MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars.union(WindowInsets.displayCutout))
            .padding(horizontal = 24.dp, vertical = 14.dp)
            .testTag("coolwalk_app_drawer"),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (state.isLoadingApps && state.installedApps.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    CircularProgressIndicator(color = CoolwalkAccentBlue)
                    Text(
                        text = stringResource(R.string.drawer_loading),
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isDark) Color.White.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        } else {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("coolwalk_drawer_pager"),
            ) { pageIndex ->
                val pageItems = pages.getOrElse(pageIndex) { emptyList() }
                val rows = pageItems.chunked(4)

                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceEvenly,
                ) {
                    for (rowIdx in 0 until 3) {
                        val rowItems = rows.getOrNull(rowIdx).orEmpty()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            for (colIdx in 0 until 4) {
                                val item = rowItems.getOrNull(colIdx)
                                Box(
                                    modifier = Modifier.weight(1f),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    when (item) {
                                        is DrawerGridItem.Exit -> SpecialDrawerTile(
                                            label = stringResource(R.string.coolwalk_drawer_exit),
                                            icon = Icons.AutoMirrored.Rounded.ExitToApp,
                                            bgColor = AlertCoral,
                                            isDark = isDark,
                                            onClick = onExitToLauncher,
                                            testTag = "drawer_tile_exit",
                                        )
                                        is DrawerGridItem.Settings -> SpecialDrawerTile(
                                            label = stringResource(R.string.coolwalk_drawer_settings),
                                            icon = Icons.Rounded.Settings,
                                            bgColor = TileSettingsSlate,
                                            isDark = isDark,
                                            onClick = onOpenSettings,
                                            testTag = "drawer_tile_settings",
                                        )
                                        is DrawerGridItem.App -> InstalledDrawerTile(
                                            app = item.info,
                                            isDark = isDark,
                                            loadAppIcon = loadAppIcon,
                                            onClick = { onLaunchApp(item.info) },
                                        )
                                        null -> Spacer(modifier = Modifier.size(68.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Pagination dots when more than 12 apps exist
        if (pages.size > 1) {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 2.dp),
            ) {
                repeat(pages.size) { index ->
                    val active = pagerState.currentPage == index
                    Box(
                        modifier = Modifier
                            .size(if (active) 10.dp else 7.dp)
                            .clip(CircleShape)
                            .background(
                                if (active) CoolwalkAccentBlue else Color.White.copy(alpha = 0.28f)
                            ),
                    )
                }
            }
        }
    }
}

@Composable
private fun SpecialDrawerTile(
    label: String,
    icon: ImageVector,
    bgColor: Color,
    isDark: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .testTag(testTag),
    ) {
        Surface(
            shape = CircleShape,
            color = bgColor,
            shadowElevation = 6.dp,
            border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.22f)),
            modifier = Modifier.size(72.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = Color.White,
                    modifier = Modifier.size(34.dp),
                )
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall.copy(
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
            ),
            color = if (isDark) Color.White else MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun InstalledDrawerTile(
    app: InstalledAppInfo,
    isDark: Boolean,
    loadAppIcon: suspend (String) -> ImageBitmap?,
    onClick: () -> Unit,
) {
    var iconBitmap by remember(app.packageName) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(app.packageName) {
        iconBitmap = loadAppIcon(app.packageName)
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .testTag("drawer_app_${app.packageName}"),
    ) {
        Surface(
            shape = CircleShape,
            color = if (isDark) Color(0xFF212632) else Color.White,
            shadowElevation = 4.dp,
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
            modifier = Modifier.size(72.dp),
        ) {
            val bmp = iconBitmap
            if (bmp != null) {
                Image(
                    bitmap = bmp,
                    contentDescription = app.label,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape),
                )
            } else {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Apps,
                        contentDescription = app.label,
                        tint = if (isDark) Color.White.copy(alpha = 0.72f) else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(32.dp),
                    )
                }
            }
        }
        Text(
            text = app.label,
            style = MaterialTheme.typography.titleSmall.copy(
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
            ),
            color = if (isDark) Color.White else MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}
