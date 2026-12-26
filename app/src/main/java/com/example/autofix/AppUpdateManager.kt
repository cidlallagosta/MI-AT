package com.example.autofix

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

object AppUpdateManager {
    private const val UPDATES_DIR = "updates"
    private const val MAX_APK_BYTES = 250L * 1024L * 1024L

    private val ALLOWED_DOWNLOAD_HOSTS = setOf(
        "github.com",
        "api.github.com",
        "objects.githubusercontent.com",
        "github-releases.githubusercontent.com",
    )

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    suspend fun checkLatestRelease(): Result<ReleaseInfo> = withContext(Dispatchers.IO) {
        val config = CrashRecoveryManager.getGitHubConfig()
        if (!config.canCheckReleases) {
            return@withContext Result.failure(
                IllegalStateException("Configura GITHUB_REPO_SLUG (owner/repo) para buscar actualizaciones.")
            )
        }

        val url = "https://api.github.com/repos/${config.repoSlug}/releases/latest"
        val requestBuilder = Request.Builder()
            .url(url)
            .header("Accept", "application/vnd.github+json")
            .header("X-GitHub-Api-Version", "2022-11-28")
            .header("User-Agent", "MIAT-Android-Updater/${BuildConfig.VERSION_NAME}")

        if (config.isTokenConfigured) {
            requestBuilder.header("Authorization", "Bearer ${BuildConfig.GITHUB_AUTO_FIX_TOKEN.trim()}")
        }

        runCatching {
            client.newCall(requestBuilder.build()).execute().use { response ->
                if (!response.isSuccessful) {
                    val reason = when (response.code) {
                        404 -> "Aún no hay Releases publicados en ${config.repoSlug}."
                        401, 403 -> "Sin permisos para leer Releases (verifica tu token)."
                        else -> "Error al consultar Releases (HTTP ${response.code})."
                    }
                    throw IllegalStateException(reason)
                }

                val json = JSONObject(response.body?.string().orEmpty())
                val tag = json.optString("tag_name").trim()
                val title = json.optString("name").ifBlank { tag }
                val body = json.optString("body").trim()
                val publishedAt = json.optString("published_at").take(10)
                val htmlUrl = json.optString("html_url").takeIf { isAllowedGitHubHttpsUrl(it) }.orEmpty()

                var apkName: String? = null
                var apkUrl: String? = null
                var apkSize = 0L

                val assets = json.optJSONArray("assets")
                if (assets != null) {
                    for (i in 0 until assets.length()) {
                        val asset = assets.optJSONObject(i) ?: continue
                        val name = asset.optString("name")
                        val downloadUrl = asset.optString("browser_download_url")
                        if (name.endsWith(".apk", ignoreCase = true) && isAllowedGitHubHttpsUrl(downloadUrl)) {
                            apkName = name
                            apkUrl = downloadUrl
                            apkSize = asset.optLong("size", 0L)
                            break
                        }
                    }
                }

                ReleaseInfo(
                    tagName = tag,
                    title = title,
                    body = body,
                    publishedAt = publishedAt,
                    htmlUrl = htmlUrl,
                    apkName = apkName,
                    apkDownloadUrl = apkUrl,
                    apkSizeBytes = apkSize,
                    isNewerThanCurrent = isTagNewer(tag, BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE),
                )
            }
        }
    }

    suspend fun downloadApk(
        context: Context,
        release: ReleaseInfo,
        onProgress: (Int) -> Unit,
    ): Result<File> = withContext(Dispatchers.IO) {
        val downloadUrl = release.apkDownloadUrl
            ?: return@withContext Result.failure(IllegalStateException("Este release no incluye un archivo APK."))

        if (!isAllowedGitHubHttpsUrl(downloadUrl)) {
            return@withContext Result.failure(IllegalStateException("URL de descarga no permitida."))
        }

        val updatesDir = File(context.cacheDir, UPDATES_DIR).apply { mkdirs() }
        val safeFileName = (release.apkName ?: "miat-update.apk")
            .replace(Regex("[^A-Za-z0-9._-]"), "_")
            .let { if (it.endsWith(".apk", ignoreCase = true)) it else "$it.apk" }
        val targetFile = File(updatesDir, safeFileName).canonicalFile

        if (!targetFile.path.startsWith(updatesDir.canonicalPath + File.separator)) {
            return@withContext Result.failure(IllegalStateException("Ruta de descarga inválida."))
        }

        val requestBuilder = Request.Builder()
            .url(downloadUrl)
            .header("User-Agent", "MIAT-Android-Updater/${BuildConfig.VERSION_NAME}")
        val config = CrashRecoveryManager.getGitHubConfig()
        if (config.isTokenConfigured && Uri.parse(downloadUrl).host.equals("api.github.com", ignoreCase = true)) {
            requestBuilder.header("Authorization", "Bearer ${BuildConfig.GITHUB_AUTO_FIX_TOKEN.trim()}")
        }

        runCatching {
            // Clean older cached APKs first to avoid filling cache
            updatesDir.listFiles()?.forEach { old ->
                if (old.isFile && old.canonicalPath != targetFile.canonicalPath) {
                    old.delete()
                }
            }

            client.newCall(requestBuilder.build()).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IllegalStateException("No se pudo descargar el APK (HTTP ${response.code}).")
                }
                val body = response.body ?: throw IllegalStateException("Respuesta de descarga vacía.")
                val totalLength = body.contentLength()
                if (totalLength > MAX_APK_BYTES) {
                    throw IllegalStateException("El archivo APK supera el tamaño máximo permitido.")
                }

                body.byteStream().use { input ->
                    FileOutputStream(targetFile).use { output ->
                        val buffer = ByteArray(8 * 1024)
                        var downloaded = 0L
                        var lastPct = -1
                        while (true) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            downloaded += read
                            if (downloaded > MAX_APK_BYTES) {
                                throw IllegalStateException("Descarga cancelada: archivo demasiado grande.")
                            }
                            output.write(buffer, 0, read)
                            if (totalLength > 0) {
                                val pct = ((downloaded * 100L) / totalLength).toInt().coerceIn(0, 100)
                                if (pct != lastPct) {
                                    lastPct = pct
                                    onProgress(pct)
                                }
                            }
                        }
                        output.flush()
                    }
                }
            }

            if (!targetFile.exists() || targetFile.length() == 0L) {
                throw IllegalStateException("El APK descargado está vacío.")
            }
            onProgress(100)
            targetFile
        }
    }

    /**
     * Returns true if installer intent was launched, false if user must first grant
     * unknown-app-sources permission on Android 8+.
     */
    fun launchApkInstaller(context: Context, apkFile: File): Result<Boolean> = runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !context.packageManager.canRequestPackageInstalls()) {
            val permIntent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}"),
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(permIntent)
            return@runCatching false
        }

        val updatesDir = File(context.cacheDir, UPDATES_DIR).canonicalFile
        val canonicalApk = apkFile.canonicalFile
        require(canonicalApk.path.startsWith(updatesDir.path + File.separator)) {
            "Archivo fuera del directorio seguro de actualizaciones."
        }

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            canonicalApk,
        )

        val installIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(installIntent)
        true
    }

    private fun isAllowedGitHubHttpsUrl(rawUrl: String?): Boolean {
        if (rawUrl.isNullOrBlank()) return false
        val uri = runCatching { Uri.parse(rawUrl) }.getOrNull() ?: return false
        if (!"https".equals(uri.scheme, ignoreCase = true)) return false
        val host = uri.host?.lowercase() ?: return false
        return host in ALLOWED_DOWNLOAD_HOSTS || host.endsWith(".githubusercontent.com")
    }

    internal fun isTagNewer(remoteTag: String, currentVersionName: String, currentVersionCode: Int): Boolean {
        val remoteNums = parseVersionSegments(remoteTag)
        val localRaw = if (currentVersionName.count { it == '.' } < 2) {
            "$currentVersionName.$currentVersionCode"
        } else {
            currentVersionName
        }
        val localNums = parseVersionSegments(localRaw)
        val maxLen = maxOf(remoteNums.size, localNums.size)
        for (i in 0 until maxLen) {
            val r = remoteNums.getOrElse(i) { 0 }
            val l = localNums.getOrElse(i) { 0 }
            if (r != l) return r > l
        }
        return false
    }

    private fun parseVersionSegments(raw: String): List<Int> {
        val cleaned = raw.trim().removePrefix("v").removePrefix("V")
        return Regex("\\d+").findAll(cleaned).mapNotNull { it.value.toIntOrNull() }.toList()
    }
}
