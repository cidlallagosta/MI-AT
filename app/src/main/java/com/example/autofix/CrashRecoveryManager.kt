package com.example.autofix

import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import android.util.Log
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.BuildConfig
import org.json.JSONArray
import org.json.JSONObject
import java.io.PrintWriter
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

object CrashRecoveryManager {
    private const val TAG = "CrashRecovery"
    private const val PREFS_NAME = "miat_crash_recovery"
    private const val KEY_STARTUP_CRASHES = "consecutive_startup_crashes"
    private const val KEY_SAFE_MODE = "safe_mode_active"
    private const val KEY_LAST_CRASH_TIME = "last_crash_time_ms"
    private const val KEY_LAST_CRASH_SUMMARY = "last_crash_summary"
    private const val KEY_LAST_CRASH_TRACE = "last_crash_trace"
    private const val KEY_REPORTS_JSON = "reports_json"

    private const val SAFE_MODE_THRESHOLD = 2
    private const val MAX_STORED_REPORTS = 20
    private const val MAX_TRACE_LENGTH = 6_000
    private const val WORK_NAME = "miat_autofix_report_upload"

    const val DEFAULT_REPO_SLUG = "cidlallagosta/MI-AT"
    private val REPO_SLUG_REGEX = Regex("^[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+$")
    private val TOKEN_PATTERN = Regex("(ghp_[A-Za-z0-9]+|github_pat_[A-Za-z0-9_]+|Bearer\\s+[A-Za-z0-9._-]+)")

    private val initialized = AtomicBoolean(false)

    @Volatile
    private var appStartedHealthy = false

    fun getGitHubConfig(): GitHubConfigStatus {
        val rawSlug = BuildConfig.GITHUB_REPO_SLUG.trim()
        val effectiveSlug = if (
            rawSlug.isNotBlank() &&
            rawSlug != "owner/repo" &&
            REPO_SLUG_REGEX.matches(rawSlug)
        ) {
            rawSlug
        } else {
            DEFAULT_REPO_SLUG
        }

        val rawToken = BuildConfig.GITHUB_AUTO_FIX_TOKEN.trim()
        val validToken = rawToken.isNotBlank() &&
            rawToken != "MY_GITHUB_AUTO_FIX_TOKEN" &&
            !rawToken.startsWith("MY_")
        return GitHubConfigStatus(
            repoSlug = effectiveSlug,
            isRepoConfigured = REPO_SLUG_REGEX.matches(effectiveSlug),
            isTokenConfigured = validToken,
        )
    }

    private fun prefs(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun installGlobalHandler(context: Context) {
        if (!initialized.compareAndSet(false, true)) return
        val appContext = context.applicationContext
        val previousHandler = Thread.getDefaultUncaughtExceptionHandler()

        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            try {
                handleUncaughtCrash(appContext, thread.name, throwable)
            } catch (secondary: Throwable) {
                Log.e(TAG, "Failed to record crash report", secondary)
            } finally {
                previousHandler?.uncaughtException(thread, throwable)
            }
        }
    }

    /**
     * Called on Application start. Tracks repeated startup crashes so the app enters Safe Mode
     * instead of crash-looping on launch.
     */
    fun recordProcessStart(context: Context): Boolean {
        appStartedHealthy = false
        val p = prefs(context)
        val count = p.getInt(KEY_STARTUP_CRASHES, 0)
        val safeMode = p.getBoolean(KEY_SAFE_MODE, false) || count >= SAFE_MODE_THRESHOLD
        p.edit()
            .putBoolean(KEY_SAFE_MODE, safeMode)
            .apply()
        return safeMode
    }

    /**
     * Called after the UI renders cleanly for a short stability window.
     */
    fun markStartupHealthy(context: Context) {
        appStartedHealthy = true
        val p = prefs(context)
        if (p.getInt(KEY_STARTUP_CRASHES, 0) != 0) {
            p.edit().putInt(KEY_STARTUP_CRASHES, 0).apply()
        }
    }

    fun isSafeModeActive(context: Context): Boolean {
        val p = prefs(context)
        return p.getBoolean(KEY_SAFE_MODE, false) ||
            p.getInt(KEY_STARTUP_CRASHES, 0) >= SAFE_MODE_THRESHOLD
    }

    fun exitSafeMode(context: Context) {
        prefs(context).edit()
            .putBoolean(KEY_SAFE_MODE, false)
            .putInt(KEY_STARTUP_CRASHES, 0)
            .apply()
    }

    fun getLastCrashInfo(context: Context): Pair<String, String> {
        val p = prefs(context)
        val summary = p.getString(KEY_LAST_CRASH_SUMMARY, "").orEmpty()
        val trace = p.getString(KEY_LAST_CRASH_TRACE, "").orEmpty()
        return summary to trace
    }

    private fun handleUncaughtCrash(context: Context, threadName: String, throwable: Throwable) {
        val p = prefs(context)
        val isStartup = !appStartedHealthy
        val newCount = if (isStartup) p.getInt(KEY_STARTUP_CRASHES, 0) + 1 else 0
        val enterSafeMode = newCount >= SAFE_MODE_THRESHOLD

        val summary = sanitize("${throwable.javaClass.simpleName}: ${throwable.message ?: "Sin detalle"}")
        val trace = sanitize(stackTraceToString(throwable)).take(MAX_TRACE_LENGTH)
        val nowTs = formatTimestamp()

        val report = CrashReportRecord(
            id = UUID.randomUUID().toString().take(8),
            timestamp = nowTs,
            title = if (isStartup) {
                "[Crash Arranque] $summary".take(120)
            } else {
                "[Crash] $summary".take(120)
            },
            details = buildIssueBody(
                summary = summary,
                threadName = threadName,
                trace = trace,
                isStartupCrash = isStartup,
                startupCrashCount = newCount,
            ),
            isStartupCrash = isStartup,
            state = if (getGitHubConfig().canReportIssues) {
                ReportDeliveryState.PENDING
            } else {
                ReportDeliveryState.CONFIG_MISSING
            },
        )

        val updatedList = (listOf(report) + loadReports(context)).take(MAX_STORED_REPORTS)
        // Use synchronous commit() because the process is terminating.
        p.edit()
            .putInt(KEY_STARTUP_CRASHES, newCount)
            .putBoolean(KEY_SAFE_MODE, enterSafeMode || p.getBoolean(KEY_SAFE_MODE, false))
            .putLong(KEY_LAST_CRASH_TIME, System.currentTimeMillis())
            .putString(KEY_LAST_CRASH_SUMMARY, summary)
            .putString(KEY_LAST_CRASH_TRACE, trace)
            .putString(KEY_REPORTS_JSON, serializeReports(updatedList))
            .commit()

        runCatching { enqueueUploadWorker(context) }
    }

    fun queueManualOrTestReport(context: Context, title: String, note: String): CrashReportRecord {
        val config = getGitHubConfig()
        val report = CrashReportRecord(
            id = UUID.randomUUID().toString().take(8),
            timestamp = formatTimestamp(),
            title = sanitize(title).take(120),
            details = buildIssueBody(
                summary = sanitize(note),
                threadName = Thread.currentThread().name,
                trace = "Reporte manual de verificación del flujo de autorreparación.",
                isStartupCrash = false,
                startupCrashCount = 0,
            ),
            isStartupCrash = false,
            state = if (config.canReportIssues) {
                ReportDeliveryState.PENDING
            } else {
                ReportDeliveryState.CONFIG_MISSING
            },
            errorNote = if (!config.canReportIssues) {
                "Configura GITHUB_AUTO_FIX_TOKEN y GITHUB_REPO_SLUG en Secrets."
            } else {
                null
            },
        )
        val updated = (listOf(report) + loadReports(context)).take(MAX_STORED_REPORTS)
        saveReports(context, updated)
        if (config.canReportIssues) {
            enqueueUploadWorker(context)
        }
        return report
    }

    fun enqueueUploadWorker(context: Context) {
        val hasPending = loadReports(context).any { it.state == ReportDeliveryState.PENDING }
        if (!hasPending) return
        if (!getGitHubConfig().canReportIssues) return

        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val request = OneTimeWorkRequestBuilder<AutoFixReportWorker>()
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .build()

        WorkManager.getInstance(context.applicationContext).enqueueUniqueWork(
            WORK_NAME,
            ExistingWorkPolicy.KEEP,
            request,
        )
    }

    fun retryFailedReports(context: Context) {
        val config = getGitHubConfig()
        val nextState = if (config.canReportIssues) {
            ReportDeliveryState.PENDING
        } else {
            ReportDeliveryState.CONFIG_MISSING
        }
        val updated = loadReports(context).map { rec ->
            if (rec.state == ReportDeliveryState.FAILED || rec.state == ReportDeliveryState.CONFIG_MISSING) {
                rec.copy(state = nextState, errorNote = null)
            } else {
                rec
            }
        }
        saveReports(context, updated)
        if (config.canReportIssues) {
            enqueueUploadWorker(context)
        }
    }

    fun updateReportStatus(
        context: Context,
        id: String,
        newState: ReportDeliveryState,
        issueUrl: String? = null,
        issueNumber: Int? = null,
        errorNote: String? = null,
    ) {
        val updated = loadReports(context).map { rec ->
            if (rec.id == id) {
                rec.copy(
                    state = newState,
                    issueUrl = issueUrl ?: rec.issueUrl,
                    issueNumber = issueNumber ?: rec.issueNumber,
                    errorNote = errorNote,
                )
            } else {
                rec
            }
        }
        saveReports(context, updated)
    }

    fun loadReports(context: Context): List<CrashReportRecord> {
        val raw = prefs(context).getString(KEY_REPORTS_JSON, "").orEmpty()
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { index ->
                val obj = arr.getJSONObject(index)
                val stateName = obj.optString("state", ReportDeliveryState.PENDING.name)
                val state = runCatching { ReportDeliveryState.valueOf(stateName) }
                    .getOrDefault(ReportDeliveryState.PENDING)
                CrashReportRecord(
                    id = obj.optString("id"),
                    timestamp = obj.optString("timestamp"),
                    title = obj.optString("title"),
                    details = obj.optString("details"),
                    isStartupCrash = obj.optBoolean("isStartupCrash", false),
                    state = state,
                    issueUrl = obj.optString("issueUrl").takeIf { it.isNotBlank() },
                    issueNumber = obj.optInt("issueNumber", -1).takeIf { it > 0 },
                    errorNote = obj.optString("errorNote").takeIf { it.isNotBlank() },
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun saveReports(context: Context, list: List<CrashReportRecord>) {
        prefs(context).edit()
            .putString(KEY_REPORTS_JSON, serializeReports(list.take(MAX_STORED_REPORTS)))
            .apply()
    }

    private fun serializeReports(list: List<CrashReportRecord>): String {
        val arr = JSONArray()
        for (item in list) {
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("timestamp", item.timestamp)
                    put("title", item.title)
                    put("details", item.details)
                    put("isStartupCrash", item.isStartupCrash)
                    put("state", item.state.name)
                    if (item.issueUrl != null) put("issueUrl", item.issueUrl)
                    if (item.issueNumber != null) put("issueNumber", item.issueNumber)
                    if (item.errorNote != null) put("errorNote", item.errorNote)
                }
            )
        }
        return arr.toString()
    }

    private fun buildIssueBody(
        summary: String,
        threadName: String,
        trace: String,
        isStartupCrash: Boolean,
        startupCrashCount: Int,
    ): String {
        return buildString {
            appendLine("## Reporte automático de MI🤖AT")
            appendLine()
            appendLine("- **Resumen:** $summary")
            appendLine("- **Versión app:** `${BuildConfig.VERSION_NAME}` (build `${BuildConfig.VERSION_CODE}`)")
            appendLine("- **Dispositivo:** ${Build.MANUFACTURER} ${Build.MODEL}")
            appendLine("- **Android:** ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
            appendLine("- **Hilo:** `$threadName`")
            appendLine("- **Fallo en arranque:** ${if (isStartupCrash) "Sí (intento #$startupCrashCount)" else "No"}")
            appendLine()
            appendLine("### Stack Trace")
            appendLine("```")
            appendLine(trace)
            appendLine("```")
        }
    }

    private fun stackTraceToString(throwable: Throwable): String {
        val sw = StringWriter()
        throwable.printStackTrace(PrintWriter(sw))
        return sw.toString()
    }

    fun sanitize(input: String): String {
        var result = input.replace(TOKEN_PATTERN, "[REDACTED_TOKEN]")
        val configuredToken = BuildConfig.GITHUB_AUTO_FIX_TOKEN.trim()
        if (configuredToken.length >= 8 && configuredToken != "MY_GITHUB_AUTO_FIX_TOKEN") {
            result = result.replace(configuredToken, "[REDACTED_TOKEN]")
        }
        return result
    }

    private fun formatTimestamp(): String {
        return SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault()).format(Date())
    }
}
