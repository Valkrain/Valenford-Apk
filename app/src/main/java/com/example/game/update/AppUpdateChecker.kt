package com.example.game.update

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.time.Instant
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class AvailableAppUpdate(
    val releaseTitle: String,
    val tagName: String,
    val assetUpdatedAtMs: Long,
    val formattedUpdatedAt: String,
    val downloadUrl: String,
    val releasePageUrl: String,
)

object AppUpdateChecker {
    private const val RELEASES_API_URL =
        "https://api.github.com/repos/valkrain/valenford-apk/releases/latest"
    private const val APK_ASSET_NAME = "Valenford-debug.apk"
    private const val FALLBACK_DOWNLOAD_URL =
        "https://github.com/valkrain/valenford-apk/releases/latest/download/Valenford-debug.apk"
    private const val FALLBACK_RELEASE_PAGE_URL =
        "https://github.com/valkrain/valenford-apk/releases/latest"
    private const val UPDATE_TIME_BUFFER_MS = 5L * 60L * 1000L
    private const val HTTP_TIMEOUT_MS = 6_000

    suspend fun checkForAppUpdate(context: Context): AvailableAppUpdate? = withContext(Dispatchers.IO) {
        val installedLastUpdateMs = readInstalledLastUpdateTimeMs(context) ?: return@withContext null
        val payload = fetchLatestReleaseJson() ?: return@withContext null

        val releaseName = payload.optString("name", "").trim()
        val tagName = payload.optString("tag_name", "").trim()
        val releasePageUrl = payload.optString("html_url", FALLBACK_RELEASE_PAGE_URL)
            .ifBlank { FALLBACK_RELEASE_PAGE_URL }

        val assets = payload.optJSONArray("assets") ?: return@withContext null
        var matchedAsset: JSONObject? = null
        for (i in 0 until assets.length()) {
            val asset = assets.optJSONObject(i) ?: continue
            val name = asset.optString("name", "")
            if (name.equals(APK_ASSET_NAME, ignoreCase = true)) {
                matchedAsset = asset
                break
            }
        }
        val apkAsset = matchedAsset ?: return@withContext null

        val updatedAtRaw = apkAsset.optString("updated_at", "").trim()
        val assetUpdatedAtMs = parseIso8601UtcMillis(updatedAtRaw) ?: return@withContext null
        if (assetUpdatedAtMs <= installedLastUpdateMs + UPDATE_TIME_BUFFER_MS) {
            return@withContext null
        }

        val downloadUrl = apkAsset.optString("browser_download_url", FALLBACK_DOWNLOAD_URL)
            .ifBlank { FALLBACK_DOWNLOAD_URL }

        val displayTitle = releaseName.ifBlank {
            tagName.ifBlank { "Latest Valenford Build" }
        }
        val formattedTime = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
            .format(Date(assetUpdatedAtMs))

        AvailableAppUpdate(
            releaseTitle = displayTitle,
            tagName = tagName,
            assetUpdatedAtMs = assetUpdatedAtMs,
            formattedUpdatedAt = formattedTime,
            downloadUrl = downloadUrl,
            releasePageUrl = releasePageUrl,
        )
    }

    suspend fun downloadAndInstallApk(
        context: Context,
        downloadUrl: String,
        onProgress: (Float?) -> Unit,
        onError: (String) -> Unit,
    ): Boolean = withContext(Dispatchers.IO) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (!context.packageManager.canRequestPackageInstalls()) {
                withContext(Dispatchers.Main) {
                    runCatching {
                        val intent = Intent(
                            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                            Uri.parse("package:${context.packageName}")
                        ).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        context.startActivity(intent)
                    }
                    onError("Please enable \"Install unknown apps\" permission for Valenford and tap Update Now again.")
                }
                return@withContext false
            }
        }

        var conn: HttpURLConnection? = null
        val apkFile = File(context.cacheDir, "Valenford-debug-update.apk")
        val tempFile = File(context.cacheDir, "Valenford-debug-update.apk.tmp")
        try {
            val url = URL(downloadUrl)
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 15_000
                readTimeout = 30_000
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "Valenford-Android")
            }
            conn.connect()
            val responseCode = conn.responseCode
            if (responseCode !in 200..299) {
                withContext(Dispatchers.Main) {
                    onError("Failed to download update (HTTP $responseCode)")
                }
                return@withContext false
            }

            val fileLength = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                conn.contentLengthLong
            } else {
                conn.contentLength.toLong()
            }
            if (fileLength <= 0L) {
                withContext(Dispatchers.Main) { onProgress(null) }
            }

            val data = ByteArray(8192)
            var total = 0L
            var lastReportedPct = -1f
            conn.inputStream.use { inputStream ->
                tempFile.outputStream().use { outputStream ->
                    var count: Int
                    while (inputStream.read(data).also { count = it } != -1) {
                        coroutineContext.ensureActive()
                        total += count.toLong()
                        outputStream.write(data, 0, count)
                        if (fileLength > 0L) {
                            val progress = ((total * 100f) / fileLength).coerceIn(0f, 100f)
                            if (progress - lastReportedPct >= 1f || progress >= 100f) {
                                lastReportedPct = progress
                                withContext(Dispatchers.Main) { onProgress(progress) }
                            }
                        }
                    }
                    outputStream.flush()
                }
            }

            if (apkFile.exists()) {
                apkFile.delete()
            }
            if (!tempFile.renameTo(apkFile)) {
                tempFile.copyTo(apkFile, overwrite = true)
                tempFile.delete()
            }

            withContext(Dispatchers.Main) {
                if (fileLength > 0L && lastReportedPct < 100f) {
                    onProgress(100f)
                }
                val success = installApkFile(context, apkFile)
                if (!success) {
                    onError("Could not launch package installer.")
                }
                success
            }
        } catch (e: CancellationException) {
            tempFile.delete()
            throw e
        } catch (e: Exception) {
            tempFile.delete()
            withContext(Dispatchers.Main) {
                onError(e.localizedMessage ?: "Download error")
            }
            false
        } finally {
            conn?.disconnect()
        }
    }

    private fun installApkFile(context: Context, file: File): Boolean {
        return runCatching {
            val authority = "${context.packageName}.fileprovider"
            val uri = FileProvider.getUriForFile(context, authority, file)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    private fun readInstalledLastUpdateTimeMs(context: Context): Long? {
        return runCatching {
            val pm = context.packageManager
            val pkgInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(context.packageName, PackageManager.PackageInfoFlags.of(0L))
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(context.packageName, 0)
            }
            pkgInfo.lastUpdateTime
        }.getOrNull()
    }

    private fun fetchLatestReleaseJson(): JSONObject? {
        var conn: HttpURLConnection? = null
        return runCatching {
            conn = (URL(RELEASES_API_URL).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = HTTP_TIMEOUT_MS
                readTimeout = HTTP_TIMEOUT_MS
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "Valenford-Android")
            }
            val activeConn = conn ?: return@runCatching null
            if (activeConn.responseCode !in 200..299) return@runCatching null
            val body = activeConn.inputStream.bufferedReader().use { it.readText() }
            JSONObject(body)
        }.getOrNull().also {
            conn?.disconnect()
        }
    }

    private fun parseIso8601UtcMillis(raw: String): Long? {
        if (raw.isBlank()) return null
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                Instant.parse(raw).toEpochMilli()
            } else {
                val patterns = listOf(
                    "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
                    "yyyy-MM-dd'T'HH:mm:ss'Z'",
                )
                for (pattern in patterns) {
                    val parsed = runCatching {
                        SimpleDateFormat(pattern, Locale.US).apply {
                            timeZone = TimeZone.getTimeZone("UTC")
                        }.parse(raw)?.time
                    }.getOrNull()
                    if (parsed != null) return@runCatching parsed
                }
                null
            }
        }.getOrNull()
    }
}
