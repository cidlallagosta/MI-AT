package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.autofix.CrashReportRecord
import com.example.autofix.ReleaseInfo
import com.example.autofix.ReportDeliveryState
import com.example.autofix.UpdateUiState
import com.example.model.AutoLinkUiState
import com.example.ui.theme.ActiveEmerald
import com.example.ui.theme.AlertCoral
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MirrorAmber

@Composable
fun AutoFixAndUpdatesCard(
    state: AutoLinkUiState,
    onCheckUpdates: () -> Unit,
    onDownloadUpdate: (ReleaseInfo) -> Unit,
    onInstallUpdate: (String) -> Unit,
    onSendTestReport: () -> Unit,
    onRetryReports: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cfg = state.githubConfig

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.SystemUpdate,
                    contentDescription = null,
                    tint = ElectricBlue,
                    modifier = Modifier.size(20.dp),
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.updates_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = stringResource(
                            R.string.updates_version_installed,
                            BuildConfig.VERSION_NAME,
                            BuildConfig.VERSION_CODE,
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Repo / Secret configuration status chip
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (cfg.canReportIssues) {
                    ActiveEmerald.copy(alpha = 0.12f)
                } else {
                    MirrorAmber.copy(alpha = 0.12f)
                },
                border = BorderStroke(
                    1.dp,
                    if (cfg.canReportIssues) ActiveEmerald.copy(alpha = 0.45f) else MirrorAmber.copy(alpha = 0.45f),
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        text = if (cfg.canReportIssues) {
                            "GitHub conectado: ${cfg.repoSlug}"
                        } else {
                            "Configuración pendiente en Secrets"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = if (cfg.canReportIssues) ActiveEmerald else MirrorAmber,
                    )
                    Text(
                        text = when {
                            cfg.canReportIssues -> "Issues auto-fix y GitHub Releases activos."
                            cfg.isRepoConfigured -> "Releases listo (${cfg.repoSlug}). Añade GITHUB_AUTO_FIX_TOKEN para enviar crashes."
                            else -> "Define GITHUB_REPO_SLUG y GITHUB_AUTO_FIX_TOKEN en Secrets de AI Studio o GitHub."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Update state UI
            when (val upd = state.updateState) {
                is UpdateUiState.Idle -> {
                    OutlinedButton(
                        onClick = onCheckUpdates,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("check_updates_button"),
                    ) {
                        Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.updates_check_button))
                    }
                }
                is UpdateUiState.Checking -> {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Consultando último Release en GitHub…",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth().height(5.dp))
                    }
                }
                is UpdateUiState.UpToDate -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Estás al día (${upd.latestTag})",
                            style = MaterialTheme.typography.bodySmall,
                            color = ActiveEmerald,
                            fontWeight = FontWeight.SemiBold,
                        )
                        TextButton(onClick = onCheckUpdates) {
                            Text("Reintentar")
                        }
                    }
                }
                is UpdateUiState.UpdateAvailable -> {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ElectricBlue.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = "Nueva versión disponible: ${upd.release.tagName}",
                                style = MaterialTheme.typography.titleSmall,
                                color = ElectricBlue,
                            )
                            if (upd.release.body.isNotBlank()) {
                                Text(
                                    text = upd.release.body.take(220),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 4,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Button(
                                onClick = { onDownloadUpdate(upd.release) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = Color.White),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("download_update_button"),
                            ) {
                                Icon(Icons.Outlined.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Descargar APK (${formatBytes(upd.release.apkSizeBytes)})")
                            }
                        }
                    }
                }
                is UpdateUiState.Downloading -> {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Descargando ${upd.release.tagName}: ${upd.progressPercent}%",
                            style = MaterialTheme.typography.bodySmall,
                            color = ElectricBlue,
                        )
                        LinearProgressIndicator(
                            progress = { upd.progressPercent / 100f },
                            color = ElectricBlue,
                            modifier = Modifier.fillMaxWidth().height(6.dp),
                        )
                    }
                }
                is UpdateUiState.ReadyToInstall -> {
                    Button(
                        onClick = { onInstallUpdate(upd.filePath) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ActiveEmerald, contentColor = Color(0xFF042216)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("install_update_button"),
                    ) {
                        Icon(Icons.Outlined.SystemUpdate, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Instalar ${upd.release.tagName}", fontWeight = FontWeight.Bold)
                    }
                }
                is UpdateUiState.Error -> {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = upd.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = AlertCoral,
                        )
                        OutlinedButton(onClick = onCheckUpdates, shape = RoundedCornerShape(12.dp)) {
                            Text("Reintentar comprobación")
                        }
                    }
                }
            }

            // Auto-fix crash reporter controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedButton(
                    onClick = onSendTestReport,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("send_test_autofix_button"),
                ) {
                    Icon(Icons.Outlined.BugReport, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.updates_test_autofix), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                if (state.crashReports.any {
                        it.state == ReportDeliveryState.FAILED || it.state == ReportDeliveryState.CONFIG_MISSING
                    }
                ) {
                    TextButton(onClick = onRetryReports) {
                        Text("Reintentar")
                    }
                }
            }

            if (state.crashReports.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Últimos reportes (${state.crashReports.size})",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    state.crashReports.take(4).forEach { report ->
                        CrashReportMiniRow(report)
                    }
                }
            }
        }
    }
}

@Composable
private fun CrashReportMiniRow(report: CrashReportRecord) {
    val badgeColor = when (report.state) {
        ReportDeliveryState.SENT -> ActiveEmerald
        ReportDeliveryState.PENDING -> ElectricBlue
        ReportDeliveryState.CONFIG_MISSING -> MirrorAmber
        ReportDeliveryState.FAILED -> AlertCoral
    }
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = report.title,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (report.issueNumber != null) "#${report.issueNumber} · ${report.state.label}" else report.state.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = badgeColor,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Text(
                text = report.errorNote ?: report.timestamp,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private fun formatBytes(bytes: Long): String {
    if (bytes <= 0L) return "APK"
    val mb = bytes / (1024.0 * 1024.0)
    return String.format(java.util.Locale.getDefault(), "%.1f MB", mb)
}
