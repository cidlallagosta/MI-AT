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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.FavoriteDestination
import com.example.model.InstalledAppInfo
import com.example.ui.theme.ActiveEmerald
import com.example.ui.theme.ElectricBlue

private val KNOWN_MEDIA_PACKAGES = listOf(
    "com.audible.application",
    "com.miradio.v2",
    "com.aistudio.miradio.v2",
    "com.spotify.music",
    "com.google.android.apps.youtube.music",
    "com.syu.radio",
    "com.xyauto.radio",
    "com.tw.radio",
    "com.android.fmradio",
    "deezer.android.app",
    "com.apple.android.music",
    "com.amazon.mp3",
    "com.soundcloud.android",
    "tunein.player",
    "org.videolan.vlc",
)

private val KNOWN_NAV_PACKAGES = listOf(
    "com.google.android.apps.maps",
    "com.navngo.igo.javaclient",
    "com.basarsoft.igo.javaclient",
    "com.nng.igoprimoisrael.javaclient",
    "com.nng.igo.primong.igoworld",
    "com.nng.igo.primong.palestine",
    "com.waze",
    "com.sygic.aura",
    "net.osmand.plus",
    "net.osmand",
    "com.generalmagic.magicearth",
)

private fun isKnownNavApp(app: InstalledAppInfo): Boolean {
    if (KNOWN_NAV_PACKAGES.contains(app.packageName)) return true
    val lowerLabel = app.label.lowercase()
    val lowerPkg = app.packageName.lowercase()
    return lowerLabel.contains("maps") ||
        lowerLabel.contains("mapas") ||
        lowerLabel.contains("igo") ||
        lowerLabel.contains("waze") ||
        lowerLabel.contains("sygic") ||
        lowerLabel.contains("osmand") ||
        lowerLabel.contains("magic earth") ||
        lowerLabel.contains("navega") ||
        lowerPkg.contains("maps") ||
        lowerPkg.contains(".igo") ||
        lowerPkg.contains("waze") ||
        lowerPkg.contains("sygic") ||
        lowerPkg.contains("osmand")
}

private fun isKnownMediaApp(app: InstalledAppInfo): Boolean {
    if (KNOWN_MEDIA_PACKAGES.contains(app.packageName)) return true
    val lowerLabel = app.label.lowercase()
    val lowerPkg = app.packageName.lowercase()
    return lowerLabel.contains("audible") ||
        lowerLabel.contains("radio") ||
        lowerLabel.contains("spotify") ||
        lowerLabel.contains("youtube music") ||
        lowerLabel.contains("music") ||
        lowerLabel.contains("música") ||
        lowerLabel.contains("musica") ||
        lowerLabel.contains("podcast") ||
        lowerPkg.contains("audible") ||
        lowerPkg.contains("radio") ||
        lowerPkg.contains("spotify") ||
        lowerPkg.contains("music")
}

@Composable
fun FavoriteDestinationsEditorDialog(
    destinations: List<FavoriteDestination>,
    onSave: (List<FavoriteDestination>) -> Unit,
    onDismiss: () -> Unit,
) {
    val editable = remember(destinations) {
        mutableStateListOf<FavoriteDestination>().apply { addAll(destinations) }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.coolwalk_favorites_dialog_title),
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 320.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(editable.size) { index ->
                    val item = editable[index]
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            OutlinedTextField(
                                value = item.label,
                                onValueChange = { editable[index] = item.copy(label = it) },
                                label = { Text(stringResource(R.string.coolwalk_fav_label)) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            OutlinedTextField(
                                value = item.query,
                                onValueChange = { editable[index] = item.copy(query = it) },
                                label = { Text(stringResource(R.string.coolwalk_fav_query)) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleaned = editable.map {
                        it.copy(
                            label = it.label.trim().ifBlank { "Destino" },
                            query = it.query.trim().ifBlank { it.label.trim() },
                        )
                    }
                    onSave(cleaned)
                },
                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = Color.White),
                modifier = Modifier.testTag("favorites_save_button"),
            ) {
                Text(stringResource(R.string.coolwalk_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.coolwalk_cancel))
            }
        },
    )
}

@Composable
fun DefaultAppPickerDialog(
    title: String,
    installedApps: List<InstalledAppInfo>,
    selectedPackage: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit,
    prioritizeMediaApps: Boolean = false,
    prioritizeNavApps: Boolean = false,
    showAutoOption: Boolean = true,
    loadAppIcon: (suspend (String) -> ImageBitmap?)? = null,
) {
    var query by remember { mutableStateOf("") }

    val sortedAndFilteredApps = remember(installedApps, query, prioritizeMediaApps, prioritizeNavApps) {
        val trimmed = query.trim().lowercase()
        val filtered = if (trimmed.isEmpty()) {
            installedApps
        } else {
            installedApps.filter {
                it.label.lowercase().contains(trimmed) || it.packageName.lowercase().contains(trimmed)
            }
        }
        when {
            prioritizeNavApps -> filtered.sortedWith(
                compareBy<InstalledAppInfo>(
                    {
                        val exactIdx = KNOWN_NAV_PACKAGES.indexOf(it.packageName)
                        when {
                            exactIdx >= 0 -> 0
                            isKnownNavApp(it) -> 1
                            else -> 2
                        }
                    },
                    {
                        val exactIdx = KNOWN_NAV_PACKAGES.indexOf(it.packageName)
                        if (exactIdx >= 0) exactIdx else Int.MAX_VALUE
                    },
                    { it.label.lowercase() },
                )
            )
            prioritizeMediaApps -> filtered.sortedWith(
                compareBy<InstalledAppInfo>(
                    {
                        val exactIdx = KNOWN_MEDIA_PACKAGES.indexOf(it.packageName)
                        when {
                            exactIdx >= 0 -> 0
                            isKnownMediaApp(it) -> 1
                            else -> 2
                        }
                    },
                    {
                        val exactIdx = KNOWN_MEDIA_PACKAGES.indexOf(it.packageName)
                        if (exactIdx >= 0) exactIdx else Int.MAX_VALUE
                    },
                    { it.label.lowercase() },
                )
            )
            else -> filtered
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    placeholder = { Text(stringResource(R.string.coolwalk_media_picker_search)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Limpiar",
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("app_picker_search_input"),
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 310.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (showAutoOption && query.isBlank()) {
                        item {
                            DefaultAppOptionRow(
                                label = stringResource(R.string.coolwalk_default_auto),
                                sublabel = "Detecta la app compatible instalada",
                                packageName = "",
                                selected = selectedPackage.isBlank(),
                                isAuto = true,
                                badgeLabel = null,
                                loadAppIcon = null,
                                onClick = { onSelect("") },
                            )
                        }
                    }
                    items(sortedAndFilteredApps, key = { it.packageName }) { app ->
                        val badge = when {
                            prioritizeNavApps && isKnownNavApp(app) -> stringResource(R.string.coolwalk_nav_picker_recommended)
                            prioritizeMediaApps && isKnownMediaApp(app) -> stringResource(R.string.coolwalk_media_picker_recommended)
                            else -> null
                        }
                        DefaultAppOptionRow(
                            label = app.label,
                            sublabel = app.packageName,
                            packageName = app.packageName,
                            selected = selectedPackage == app.packageName,
                            isAuto = false,
                            badgeLabel = badge,
                            loadAppIcon = loadAppIcon,
                            onClick = { onSelect(app.packageName) },
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.coolwalk_cancel))
            }
        },
    )
}

@Composable
private fun DefaultAppOptionRow(
    label: String,
    sublabel: String,
    packageName: String,
    selected: Boolean,
    isAuto: Boolean,
    badgeLabel: String?,
    loadAppIcon: (suspend (String) -> ImageBitmap?)?,
    onClick: () -> Unit,
) {
    var appIcon by remember(packageName) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(packageName, loadAppIcon) {
        if (loadAppIcon != null && packageName.isNotBlank()) {
            appIcon = loadAppIcon(packageName)
        }
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) ElectricBlue.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        border = BorderStroke(
            1.dp,
            if (selected) ElectricBlue.copy(alpha = 0.7f) else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("app_picker_row_${packageName.ifBlank { "auto" }}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
            ) {
                if (isAuto) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(ElectricBlue.copy(alpha = 0.16f)),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = ElectricBlue,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                } else {
                    val loaded = appIcon
                    if (loaded != null) {
                        Image(
                            bitmap = loaded,
                            contentDescription = label,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp)),
                        )
                    } else {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Apps,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (badgeLabel != null) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = ElectricBlue.copy(alpha = 0.18f),
                            ) {
                                Text(
                                    text = badgeLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ElectricBlue,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }
                    Text(
                        text = sublabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (selected) {
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Seleccionada",
                    tint = ActiveEmerald,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
    Spacer(modifier = Modifier.height(2.dp))
}
