package com.example.autofix

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

class AutoFixReportWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .writeTimeout(25, TimeUnit.SECONDS)
        .build()

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val config = CrashRecoveryManager.getGitHubConfig()
        if (!config.canReportIssues) {
            return@withContext Result.failure()
        }

        val token = BuildConfig.GITHUB_AUTO_FIX_TOKEN.trim()
        val url = "https://api.github.com/repos/${config.repoSlug}/issues"
        val pending = CrashRecoveryManager.loadReports(applicationContext)
            .filter { it.state == ReportDeliveryState.PENDING }

        if (pending.isEmpty()) {
            return@withContext Result.success()
        }

        var shouldRetry = false
        for (report in pending) {
            val payload = JSONObject().apply {
                put("title", CrashRecoveryManager.sanitize(report.title))
                put("body", CrashRecoveryManager.sanitize(report.details))
                put("labels", JSONArray().put("auto-fix"))
            }.toString()

            val request = Request.Builder()
                .url(url)
                .header("Authorization", "Bearer $token")
                .header("Accept", "application/vnd.github+json")
                .header("X-GitHub-Api-Version", "2022-11-28")
                .header("User-Agent", "MIAT-Android-AutoFix/${BuildConfig.VERSION_NAME}")
                .post(payload.toRequestBody("application/json; charset=utf-8".toMediaType()))
                .build()

            try {
                client.newCall(request).execute().use { response ->
                    when {
                        response.isSuccessful -> {
                            val bodyStr = response.body?.string().orEmpty()
                            val json = runCatching { JSONObject(bodyStr) }.getOrNull()
                            val issueUrl = json?.optString("html_url")?.takeIf { it.startsWith("https://") }
                            val issueNumber = json?.optInt("number", -1)?.takeIf { it > 0 }
                            CrashRecoveryManager.updateReportStatus(
                                context = applicationContext,
                                id = report.id,
                                newState = ReportDeliveryState.SENT,
                                issueUrl = issueUrl,
                                issueNumber = issueNumber,
                                errorNote = null,
                            )
                        }
                        response.code in 500..599 || response.code == 429 -> {
                            shouldRetry = true
                            CrashRecoveryManager.updateReportStatus(
                                context = applicationContext,
                                id = report.id,
                                newState = ReportDeliveryState.PENDING,
                                errorNote = "Reintentando (HTTP ${response.code})",
                            )
                        }
                        else -> {
                            CrashRecoveryManager.updateReportStatus(
                                context = applicationContext,
                                id = report.id,
                                newState = ReportDeliveryState.FAILED,
                                errorNote = "GitHub rechazó el reporte (HTTP ${response.code})",
                            )
                        }
                    }
                }
            } catch (_: IOException) {
                shouldRetry = true
                CrashRecoveryManager.updateReportStatus(
                    context = applicationContext,
                    id = report.id,
                    newState = ReportDeliveryState.PENDING,
                    errorNote = "Sin conexión estable; se reintentará automáticamente.",
                )
            }
        }

        if (shouldRetry) Result.retry() else Result.success()
    }
}
