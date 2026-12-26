package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.outlined.Android
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SettingsApplications
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AutoLinkUiState
import com.example.model.DisplayPreset
import com.example.model.InstalledAppInfo
import com.example.ui.theme.ActiveEmerald
import com.example.ui.theme.AlertCoral
import com.example.ui.theme.ElectricBlue

@Composable
fun ActiveAppDrawerView(
    state: AutoLinkUiState,
    isWide: Boolean,
    accentColor: Color,
    loadAppIcon: suspend (String) -> ImageBitmap?,
    onLaunchInstalledApp: (InstalledAppInfo) -> Unit,
    onRefreshApps: () -> Unit,
    onSetCustomFilter: (Boolean) -> Unit,
    onOpenCustomize: () -> Unit,
    onOpenSystemAppSettings: () -> Unit,
    onExitApp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val showCustomOnly = state.settings.showCustomAppsOnly
    val hiddenPkgs = state.settings.hiddenAppPackages
    val visibleApps = remember(state.installedApps, showCustomOnly, hiddenPkgs) {
        if (showCustomOnly) {
            state.installedApps.filter { it.packageName !in hiddenPkgs }
        } else {
            state.installedApps
        }
    }
    val customCount = remember(state.installedApps, hiddenPkgs) {
        state.installedApps.count { it.packageName !in hiddenPkgs }
    }

    val columns = when {
        isWide && state.settings.displayPreset == DisplayPreset.COMPACT -> 6
        isWide -> 5
        state.settings.displayPreset == DisplayPreset.COMPACT -> 4
        else -> 3
    }

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Drawer Action Bar: Filter pills + Customize + App Settings + Exit MI🤖AT
        androidx.compose.foundation.layout.BoxWithConstraints(
            modifier = Modifier.fillMaxWidth(),
        ) {
            val compactActions = maxWidth < 740.dp

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    FilterChip(
                        selected = !showCustomOnly,
                        onClick = { onSetCustomFilter(false) },
                        label = {
                            Text(
                                text = "${stringResource(R.string.drawer_filter_all)} (${state.installedApps.size})",
                                maxLines = 1,
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = accentColor.copy(alpha = 0.28f),
                            selectedLabelColor = Color.White,
                            labelColor = Color.White.copy(alpha = 0.78f),
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("drawer_filter_all_chip"),
                    )
                    FilterChip(
                        selected = showCustomOnly,
                        onClick = { onSetCustomFilter(true) },
                        label = {
                            Text(
                                text = "${stringResource(R.string.drawer_filter_custom)} ($customCount)",
                                maxLines = 1,
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ActiveEmerald.copy(alpha = 0.26f),
                            selectedLabelColor = Color.White,
                            labelColor = Color.White.copy(alpha = 0.78f),
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("drawer_filter_custom_chip"),
                    )
                    IconButton(
                        onClick = onRefreshApps,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("drawer_refresh_apps_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = stringResource(R.string.drawer_refresh_apps),
                            tint = Color.White.copy(alpha = 0.85f),
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    DrawerActionChip(
                        icon = Icons.Outlined.Tune,
                        label = stringResource(R.string.drawer_customize),
                        tint = ActiveEmerald,
                        compact = compactActions,
                        onClick = onOpenCustomize,
                        testTag = "drawer_customize_button",
                    )
                    DrawerActionChip(
                        icon = Icons.Outlined.SettingsApplications,
                        label = stringResource(R.string.drawer_app_settings),
                        tint = ElectricBlue,
                        compact = compactActions,
                        onClick = onOpenSystemAppSettings,
                        testTag = "drawer_app_settings_button",
                    )
                    DrawerActionChip(
                        icon = Icons.AutoMirrored.Filled.ExitToApp,
                        label = stringResource(R.string.drawer_exit_app),
                        tint = AlertCoral,
                        compact = compactActions,
                        onClick = onExitApp,
                        testTag = "drawer_exit_miat_button",
                    )
                }
            }
        }

        // Main compact app grid (shows 2+ full rows cleanly on car screens)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            when {
                state.isLoadingApps && state.installedApps.isEmpty() -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        CircularProgressIndicator(color = ActiveEmerald)
                        Text(
                            text = stringResource(R.string.drawer_loading),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.85f),
                        )
                    }
                }

                visibleApps.isEmpty() -> {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color(0xFF0E2526).copy(alpha = 0.88f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Apps,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.6f),
                                modifier = Modifier.size(36.dp),
                            )
                            Text(
                                text = if (showCustomOnly) {
                                    stringResource(R.string.drawer_empty_custom)
                                } else {
                                    stringResource(R.string.drawer_empty_all)
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.86f),
                                textAlign = TextAlign.Center,
                            )
                            if (showCustomOnly) {
                                Button(
                                    onClick = onOpenCustomize,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = ActiveEmerald),
                                ) {
                                    Text(
                                        text = stringResource(R.string.drawer_customize),
                                        color = Color(0xFF052116),
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }
                    }
                }

                else -> {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(columns),
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("installed_apps_grid"),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(vertical = 2.dp),
                    ) {
                        items(visibleApps, key = { it.packageName }) { app ->
                            InstalledAppTile(
                                app = app,
                                loadAppIcon = loadAppIcon,
                                onClick = { onLaunchInstalledApp(app) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DrawerActionChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    compact: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = tint.copy(alpha = 0.18f),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.60f)),
        modifier = if (compact) {
            Modifier
                .size(48.dp)
                .testTag(testTag)
        } else {
            Modifier
                .height(48.dp)
                .testTag(testTag)
        },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = if (compact) 0.dp else 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = if (compact) Arrangement.Center else Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(19.dp),
            )
            if (!compact) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun InstalledAppTile(
    app: InstalledAppInfo,
    loadAppIcon: suspend (String) -> ImageBitmap?,
    onClick: () -> Unit,
) {
    var iconBitmap by remember(app.packageName) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(app.packageName) {
        iconBitmap = loadAppIcon(app.packageName)
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFF0E2627).copy(alpha = 0.88f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
        modifier = Modifier
            .fillMaxWidth()
            .height(96.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("installed_app_${app.packageName}"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            if (iconBitmap != null) {
                Image(
                    bitmap = iconBitmap!!,
                    contentDescription = app.label,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(12.dp)),
                )
            } else {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White.copy(alpha = 0.12f),
                    modifier = Modifier.size(46.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Android,
                            contentDescription = app.label,
                            tint = ActiveEmerald,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = app.label,
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
fun CustomizeAppsDialog(
    installedApps: List<InstalledAppInfo>,
    hiddenPackages: Set<String>,
    loadAppIcon: suspend (String) -> ImageBitmap?,
    onToggleApp: (String) -> Unit,
    onShowAll: () -> Unit,
    onOpenSystemAppSettings: () -> Unit,
    onDismiss: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(installedApps, query) {
        if (query.isBlank()) installedApps
        else installedApps.filter { it.label.contains(query.trim(), ignoreCase = true) }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(R.string.customize_title),
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(
                    text = stringResource(R.string.customize_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text(stringResource(R.string.customize_search_hint)) },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("customize_apps_search"),
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 260.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    items(filtered, key = { it.packageName }) { app ->
                        val isVisible = app.packageName !in hiddenPackages
                        CustomizeAppRow(
                            app = app,
                            isVisible = isVisible,
                            loadAppIcon = loadAppIcon,
                            onToggle = { onToggleApp(app.packageName) },
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = onShowAll,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(
                            text = stringResource(R.string.customize_show_all),
                            maxLines = 1,
                        )
                    }
                    OutlinedButton(
                        onClick = onOpenSystemAppSettings,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(
                            text = stringResource(R.string.customize_system_settings),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("customize_apps_done_button"),
            ) {
                Text(stringResource(R.string.customize_done), fontWeight = FontWeight.Bold)
            }
        },
    )
}

@Composable
private fun CustomizeAppRow(
    app: InstalledAppInfo,
    isVisible: Boolean,
    loadAppIcon: suspend (String) -> ImageBitmap?,
    onToggle: () -> Unit,
) {
    var iconBitmap by remember(app.packageName) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(app.packageName) {
        iconBitmap = loadAppIcon(app.packageName)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onToggle)
            .padding(horizontal = 6.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (iconBitmap != null) {
            Image(
                bitmap = iconBitmap!!,
                contentDescription = app.label,
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(8.dp)),
            )
        } else {
            Icon(
                imageVector = Icons.Outlined.Android,
                contentDescription = null,
                tint = ActiveEmerald,
                modifier = Modifier.size(34.dp),
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = app.label,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Checkbox(
            checked = isVisible,
            onCheckedChange = { onToggle() },
        )
    }
}
