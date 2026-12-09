package com.example.update

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class GitHubReleaseInfo(
    val tagName: String,
    val releaseName: String,
    val body: String,
    val publishedAtIso: String,
    val targetCommitish: String,
    val effectiveTimestampIso: String,
    val effectiveTimestampMillis: Long,
    val commitSignature: String,
    val apkAssetName: String,
    val apkDownloadUrl: String,
    val apkSizeBytes: Long
)

sealed interface AppUpdateStatus {
    data object Idle : AppUpdateStatus
    data object Checking : AppUpdateStatus
    data class UpToDate(
        val checkedAtMillis: Long,
        val releaseInfo: GitHubReleaseInfo
    ) : AppUpdateStatus

    data class UpdateAvailable(
        val releaseInfo: GitHubReleaseInfo
    ) : AppUpdateStatus

    data class Downloading(
        val releaseInfo: GitHubReleaseInfo,
        val downloadedBytes: Long,
        val totalBytes: Long,
        val progress: Float
    ) : AppUpdateStatus

    data class ReadyToInstall(
        val releaseInfo: GitHubReleaseInfo,
        val apkFile: File,
        val needsUnknownSourcePermission: Boolean
    ) : AppUpdateStatus

    data class Error(
        val message: String,
        val releaseInfo: GitHubReleaseInfo? = null
    ) : AppUpdateStatus
}

data class AppUpdateUiState(
    val status: AppUpdateStatus = AppUpdateStatus.Idle,
    val showUpdateDialog: Boolean = false,
    val installedVersionName: String = BuildConfig.VERSION_NAME,
    val installedStampDisplay: String = ""
)

sealed interface UpdateCheckResult {
    data class UpToDate(val releaseInfo: GitHubReleaseInfo) : UpdateCheckResult
    data class UpdateAvailable(val releaseInfo: GitHubReleaseInfo) : UpdateCheckResult
    data class Error(val message: String) : UpdateCheckResult
}

class AppUpdateManager(private val context: Context) {

    companion object {
        const val GITHUB_LATEST_RELEASE_API =
            "https://api.github.com/repos/TranLamSung/Cuu_Tieu_Thap_Tuyet/releases/tags/latest"

        private const val PREFS_NAME = "app_update_prefs"
        private const val KEY_INSTALLED_TIMESTAMP_MS = "installed_timestamp_millis"
        private const val KEY_INSTALLED_PUBLISHED_AT = "installed_published_at"
        private const val KEY_INSTALLED_COMMIT_SIG = "installed_commit_signature"

        private const val KEY_PENDING_TIMESTAMP_MS = "pending_timestamp_millis"
        private const val KEY_PENDING_PUBLISHED_AT = "pending_published_at"
        private const val KEY_PENDING_COMMIT_SIG = "pending_commit_signature"
        private const val KEY_PENDING_PACKAGE_UPDATE_TIME = "pending_package_update_time"

        private const val CI_BUILD_TO_UPLOAD_GRACE_MS = 90_000L
        private const val MAX_REDIRECTS = 5
    }

    private val prefs by lazy {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    init {
        ensureBaselineSaved()
        reconcilePendingInstall()
    }

    private fun ensureBaselineSaved() {
        if (!prefs.contains(KEY_INSTALLED_TIMESTAMP_MS)) {
            prefs.edit()
                .putLong(KEY_INSTALLED_TIMESTAMP_MS, BuildConfig.BUILD_TIME_MILLIS)
                .apply()
        }
    }

    /**
     * If the user previously downloaded & started installing an APK and the package's
     * lastUpdateTime advanced, promote the pending release metadata as the installed milestone.
     */
    fun reconcilePendingInstall() {
        val pendingPkgUpdateTime = prefs.getLong(KEY_PENDING_PACKAGE_UPDATE_TIME, 0L)
        if (pendingPkgUpdateTime <= 0L) return

        val currentPkgUpdateTime = getCurrentPackageLastUpdateTime()
        if (currentPkgUpdateTime > pendingPkgUpdateTime) {
            val pendingTs = prefs.getLong(KEY_PENDING_TIMESTAMP_MS, 0L)
            val pendingPublished = prefs.getString(KEY_PENDING_PUBLISHED_AT, "") ?: ""
            val pendingCommit = prefs.getString(KEY_PENDING_COMMIT_SIG, "") ?: ""

            prefs.edit()
                .apply {
                    if (pendingTs > 0L) putLong(KEY_INSTALLED_TIMESTAMP_MS, pendingTs)
                    if (pendingPublished.isNotBlank()) putString(KEY_INSTALLED_PUBLISHED_AT, pendingPublished)
                    if (pendingCommit.isNotBlank()) putString(KEY_INSTALLED_COMMIT_SIG, pendingCommit)
                }
                .remove(KEY_PENDING_TIMESTAMP_MS)
                .remove(KEY_PENDING_PUBLISHED_AT)
                .remove(KEY_PENDING_COMMIT_SIG)
                .remove(KEY_PENDING_PACKAGE_UPDATE_TIME)
                .apply()

            // Remove old cached APK once successfully installed
            runCatching {
                File(context.cacheDir, "updates/app-debug.apk").delete()
            }
        }
    }

    fun getInstalledStampDisplay(): String {
        reconcilePendingInstall()
        val savedCommit = prefs.getString(KEY_INSTALLED_COMMIT_SIG, "")?.trim().orEmpty()
        val savedTs = prefs.getLong(KEY_INSTALLED_TIMESTAMP_MS, BuildConfig.BUILD_TIME_MILLIS)
        val formattedTime = formatLocalDateTime(savedTs)
        return if (savedCommit.length >= 7 && savedCommit != "main") {
            "$formattedTime (${savedCommit.take(7)})"
        } else {
            formattedTime
        }
    }

    suspend fun checkLatestRelease(): UpdateCheckResult = withContext(Dispatchers.IO) {
        reconcilePendingInstall()
        var conn: HttpURLConnection? = null
        try {
            conn = openHttpConnection(
                urlStr = GITHUB_LATEST_RELEASE_API,
                accept = "application/vnd.github+json",
                connectTimeoutMs = 15_000,
                readTimeoutMs = 20_000
            )
            val code = conn.responseCode
            if (code == HttpURLConnection.HTTP_NOT_FOUND) {
                return@withContext UpdateCheckResult.Error(
                    "Chưa tìm thấy bản phát hành (tag: latest) trên GitHub."
                )
            }
            if (code == HttpURLConnection.HTTP_FORBIDDEN || code == 429) {
                return@withContext UpdateCheckResult.Error(
                    "GitHub API tạm giới hạn lượt truy cập, vui lòng thử lại sau."
                )
            }
            if (code !in 200..299) {
                return@withContext UpdateCheckResult.Error(
                    "GitHub phản hồi mã lỗi HTTP $code."
                )
            }

            val jsonText = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            val releaseInfo = parseReleaseJson(jsonText)
                ?: return@withContext UpdateCheckResult.Error(
                    "Không tìm thấy tệp APK trong bản phát hành trên GitHub."
                )

            val hasUpdate = isRemoteNewerThanInstalled(releaseInfo)
            if (hasUpdate) {
                UpdateCheckResult.UpdateAvailable(releaseInfo)
            } else {
                UpdateCheckResult.UpToDate(releaseInfo)
            }
        } catch (e: IOException) {
            UpdateCheckResult.Error(
                "Không thể kết nối tới GitHub: ${e.localizedMessage ?: "lỗi mạng"}."
            )
        } catch (e: Exception) {
            UpdateCheckResult.Error(
                "Lỗi kiểm tra cập nhật: ${e.localizedMessage ?: "không xác định"}."
            )
        } finally {
            conn?.disconnect()
        }
    }

    internal fun parseReleaseJson(rawJson: String): GitHubReleaseInfo? {
        val root = JSONObject(rawJson)
        val tagName = root.optString("tag_name", "latest")
        val releaseName = root.optString("name", "Bản Cập Nhật Mới Nhất").ifBlank { "Bản Cập Nhật Mới Nhất" }
        val body = root.optString("body", "")
        val publishedAt = root.optString("published_at", "")
        val targetCommitish = root.optString("target_commitish", "")

        val assets = root.optJSONArray("assets") ?: return null
        var chosenAsset: JSONObject? = null
        for (i in 0 until assets.length()) {
            val item = assets.optJSONObject(i) ?: continue
            val name = item.optString("name", "")
            if (name.equals("app-debug.apk", ignoreCase = true)) {
                chosenAsset = item
                break
            }
            if (chosenAsset == null && name.endsWith(".apk", ignoreCase = true)) {
                chosenAsset = item
            }
        }

        val asset = chosenAsset ?: return null
        val apkName = asset.optString("name", "app-debug.apk")
        val downloadUrl = asset.optString("browser_download_url", "")
        val sizeBytes = asset.optLong("size", 0L)
        val assetUpdatedAt = asset.optString("updated_at", "")
        if (downloadUrl.isBlank()) return null

        val publishedMillis = parseIsoUtcMillis(publishedAt)
        val assetUpdatedMillis = parseIsoUtcMillis(assetUpdatedAt)
        val effectiveMillis = maxOf(publishedMillis, assetUpdatedMillis)
        val effectiveIso = if (assetUpdatedMillis >= publishedMillis && assetUpdatedAt.isNotBlank()) {
            assetUpdatedAt
        } else {
            publishedAt
        }

        val commitFromBody = extractCommitHashFromBody(body)
        val commitSig = commitFromBody.ifBlank { targetCommitish }

        return GitHubReleaseInfo(
            tagName = tagName,
            releaseName = releaseName,
            body = body,
            publishedAtIso = publishedAt,
            targetCommitish = targetCommitish,
            effectiveTimestampIso = effectiveIso,
            effectiveTimestampMillis = effectiveMillis,
            commitSignature = commitSig,
            apkAssetName = apkName,
            apkDownloadUrl = downloadUrl,
            apkSizeBytes = sizeBytes
        )
    }

    internal fun isRemoteNewerThanInstalled(remote: GitHubReleaseInfo): Boolean {
        if (remote.effectiveTimestampMillis <= 0L) return false

        val savedPublishedAt = prefs.getString(KEY_INSTALLED_PUBLISHED_AT, "") ?: ""
        val savedCommit = prefs.getString(KEY_INSTALLED_COMMIT_SIG, "") ?: ""
        val savedTimestamp = prefs.getLong(KEY_INSTALLED_TIMESTAMP_MS, BuildConfig.BUILD_TIME_MILLIS)

        return if (savedPublishedAt.isNotBlank()) {
            // User previously installed an update tracked by this updater: compare exact GitHub milestones
            val newerTime = remote.effectiveTimestampMillis > (savedTimestamp + 1_000L)
            val changedCommit = savedCommit.isNotBlank() &&
                remote.commitSignature.isNotBlank() &&
                remote.commitSignature != savedCommit &&
                remote.effectiveTimestampMillis >= savedTimestamp
            newerTime || changedCommit
        } else {
            // Fresh APK install: compare against BuildConfig.BUILD_TIME_MILLIS (+ grace window for CI build -> release upload)
            val baseline = maxOf(savedTimestamp, BuildConfig.BUILD_TIME_MILLIS)
            remote.effectiveTimestampMillis > (baseline + CI_BUILD_TO_UPLOAD_GRACE_MS)
        }
    }

    suspend fun downloadApk(
        releaseInfo: GitHubReleaseInfo,
        onProgress: (downloadedBytes: Long, totalBytes: Long, progress: Float) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        var conn: HttpURLConnection? = null
        try {
            val updatesDir = File(context.cacheDir, "updates").apply {
                if (!exists()) mkdirs()
            }
            val tempFile = File(updatesDir, "${releaseInfo.apkAssetName}.tmp")
            val finalFile = File(updatesDir, releaseInfo.apkAssetName)
            if (tempFile.exists()) tempFile.delete()

            conn = openConnectionFollowingRedirects(releaseInfo.apkDownloadUrl)
            val code = conn.responseCode
            if (code !in 200..299) {
                return@withContext Result.failure(IOException("Tải tệp thất bại (HTTP $code)."))
            }

            val contentLength = conn.contentLengthLong.takeIf { it > 0L } ?: releaseInfo.apkSizeBytes
            var downloaded = 0L
            var lastEmitTimeMs = 0L
            var lastPercent = -1

            onProgress(0L, contentLength, 0f)

            conn.inputStream.use { input ->
                FileOutputStream(tempFile).use { output ->
                    val buffer = ByteArray(16 * 1024)
                    while (true) {
                        val read = input.read(buffer)
                        if (read == -1) break
                        output.write(buffer, 0, read)
                        downloaded += read

                        val ratio = if (contentLength > 0L) {
                            (downloaded.toFloat() / contentLength.toFloat()).coerceIn(0f, 1f)
                        } else {
                            0f
                        }
                        val percent = (ratio * 100f).toInt()
                        val now = System.currentTimeMillis()
                        if (percent != lastPercent && (now - lastEmitTimeMs >= 80L || percent >= 100)) {
                            lastPercent = percent
                            lastEmitTimeMs = now
                            onProgress(downloaded, contentLength, ratio)
                        }
                    }
                    output.flush()
                }
            }

            if (finalFile.exists()) finalFile.delete()
            if (!tempFile.renameTo(finalFile)) {
                tempFile.copyTo(finalFile, overwrite = true)
                tempFile.delete()
            }

            onProgress(finalFile.length(), maxOf(contentLength, finalFile.length()), 1f)
            Result.success(finalFile)
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            conn?.disconnect()
        }
    }

    fun canRequestPackageInstalls(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else {
            true
        }
    }

    fun buildManageUnknownAppSourcesIntent(): Intent {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            )
        } else {
            Intent(Settings.ACTION_SECURITY_SETTINGS)
        }
    }

    /**
     * Launches Android Package Installer for the downloaded APK via FileProvider.
     * Records pending release metadata in SharedPreferences so once the overwrite succeeds,
     * the new version timestamp is promoted cleanly.
     */
    fun launchApkInstaller(apkFile: File, releaseInfo: GitHubReleaseInfo): Result<Unit> {
        return try {
            if (!apkFile.exists()) {
                return Result.failure(IOException("Không tìm thấy tệp APK đã tải."))
            }

            prefs.edit()
                .putLong(KEY_PENDING_TIMESTAMP_MS, releaseInfo.effectiveTimestampMillis)
                .putString(KEY_PENDING_PUBLISHED_AT, releaseInfo.effectiveTimestampIso)
                .putString(KEY_PENDING_COMMIT_SIG, releaseInfo.commitSignature)
                .putLong(KEY_PENDING_PACKAGE_UPDATE_TIME, getCurrentPackageLastUpdateTime())
                .apply()

            val apkUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile
            )

            val installIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(apkUri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(installIntent)
            Result.success(Unit)
        } catch (e: ActivityNotFoundException) {
            Result.failure(IOException("Thiết bị không có trình cài đặt gói APK khả dụng."))
        } catch (e: SecurityException) {
            Result.failure(IOException("Chưa được cấp quyền đọc tệp cài đặt APK."))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun openConnectionFollowingRedirects(initialUrl: String): HttpURLConnection {
        var currentUrl = initialUrl
        repeat(MAX_REDIRECTS) {
            val conn = openHttpConnection(
                urlStr = currentUrl,
                accept = "application/octet-stream",
                connectTimeoutMs = 20_000,
                readTimeoutMs = 60_000
            )
            conn.instanceFollowRedirects = false
            val code = conn.responseCode
            if (code in listOf(
                    HttpURLConnection.HTTP_MOVED_PERM,
                    HttpURLConnection.HTTP_MOVED_TEMP,
                    HttpURLConnection.HTTP_SEE_OTHER,
                    307,
                    308
                )
            ) {
                val location = conn.getHeaderField("Location")
                conn.disconnect()
                if (location.isNullOrBlank()) {
                    throw IOException("Chuyển hướng tải tệp không hợp lệ.")
                }
                currentUrl = URL(URL(currentUrl), location).toString()
            } else {
                return conn
            }
        }
        throw IOException("Quá nhiều lượt chuyển hướng khi tải APK.")
    }

    private fun openHttpConnection(
        urlStr: String,
        accept: String,
        connectTimeoutMs: Int,
        readTimeoutMs: Int
    ): HttpURLConnection {
        return (URL(urlStr).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = connectTimeoutMs
            readTimeout = readTimeoutMs
            setRequestProperty("Accept", accept)
            setRequestProperty("User-Agent", "CuuTieuThapTuyet-Android/${BuildConfig.VERSION_NAME}")
        }
    }

    private fun getCurrentPackageLastUpdateTime(): Long {
        return try {
            val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(
                    context.packageName,
                    PackageManager.PackageInfoFlags.of(0L)
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(context.packageName, 0)
            }
            info.lastUpdateTime
        } catch (_: Exception) {
            0L
        }
    }

    private fun extractCommitHashFromBody(body: String): String {
        val match = Regex("Commit:\\s*([0-9a-fA-F]{7,40})").find(body)
        return match?.groupValues?.getOrNull(1).orEmpty()
    }

    private fun parseIsoUtcMillis(iso: String): Long {
        if (iso.isBlank()) return 0L
        val patterns = listOf(
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'"
        )
        for (pattern in patterns) {
            try {
                val sdf = SimpleDateFormat(pattern, Locale.US).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }
                val parsed = sdf.parse(iso.trim())
                if (parsed != null) return parsed.time
            } catch (_: Exception) {
                // try next pattern
            }
        }
        return 0L
    }
}

fun formatLocalDateTime(millis: Long): String {
    if (millis <= 0L) return "Chưa rõ"
    return SimpleDateFormat("HH:mm dd/MM/yyyy", Locale.getDefault()).format(Date(millis))
}

fun formatFileSizeMb(bytes: Long): String {
    if (bytes <= 0L) return "Không rõ dung lượng"
    val mb = bytes / (1024.0 * 1024.0)
    return String.format(Locale.US, "%.1f MB", mb)
}
