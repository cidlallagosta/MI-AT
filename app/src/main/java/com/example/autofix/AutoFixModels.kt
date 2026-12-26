package com.example.autofix

enum class ReportDeliveryState(val label: String) {
    PENDING("Pendiente"),
    SENT("Enviado"),
    FAILED("Error"),
    CONFIG_MISSING("Sin configurar"),
}

data class CrashReportRecord(
    val id: String,
    val timestamp: String,
    val title: String,
    val details: String,
    val isStartupCrash: Boolean,
    val state: ReportDeliveryState,
    val issueUrl: String? = null,
    val issueNumber: Int? = null,
    val errorNote: String? = null,
)

data class GitHubConfigStatus(
    val repoSlug: String,
    val isRepoConfigured: Boolean,
    val isTokenConfigured: Boolean,
) {
    val canReportIssues: Boolean
        get() = isRepoConfigured && isTokenConfigured

    val canCheckReleases: Boolean
        get() = isRepoConfigured
}

data class ReleaseInfo(
    val tagName: String,
    val title: String,
    val body: String,
    val publishedAt: String,
    val htmlUrl: String,
    val apkName: String?,
    val apkDownloadUrl: String?,
    val apkSizeBytes: Long,
    val isNewerThanCurrent: Boolean,
)

sealed class UpdateUiState {
    data object Idle : UpdateUiState()
    data object Checking : UpdateUiState()
    data class UpToDate(val latestTag: String) : UpdateUiState()
    data class UpdateAvailable(val release: ReleaseInfo) : UpdateUiState()
    data class Downloading(val release: ReleaseInfo, val progressPercent: Int) : UpdateUiState()
    data class ReadyToInstall(val release: ReleaseInfo, val filePath: String) : UpdateUiState()
    data class Error(val message: String) : UpdateUiState()
}
