package com.example

import android.content.Context
import androidx.core.content.FileProvider
import androidx.test.core.app.ApplicationProvider
import com.example.update.AppUpdateManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AppUpdateManagerTest {

    @Test
    fun `parseReleaseJson extracts apk asset and effective timestamp`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val manager = AppUpdateManager(context)

        val sampleJson = """
            {
              "tag_name": "latest",
              "target_commitish": "main",
              "name": "Bản Cập Nhật Mới Nhất",
              "published_at": "2025-05-01T10:00:00Z",
              "body": "Tự động đóng gói từ GitHub Actions (Commit: 1234567890abcdef)",
              "assets": [
                {
                  "name": "app-debug.apk",
                  "size": 15728640,
                  "updated_at": "2026-01-15T12:30:00Z",
                  "browser_download_url": "https://github.com/TranLamSung/Cuu_Tieu_Thap_Tuyet/releases/download/latest/app-debug.apk"
                }
              ]
            }
        """.trimIndent()

        val parsed = manager.parseReleaseJson(sampleJson)
        assertNotNull(parsed)
        parsed!!
        assertEquals("latest", parsed.tagName)
        assertEquals("app-debug.apk", parsed.apkAssetName)
        assertEquals(
            "https://github.com/TranLamSung/Cuu_Tieu_Thap_Tuyet/releases/download/latest/app-debug.apk",
            parsed.apkDownloadUrl
        )
        assertEquals("1234567890abcdef", parsed.commitSignature)
        assertEquals("2026-01-15T12:30:00Z", parsed.effectiveTimestampIso)
        assertTrue(parsed.effectiveTimestampMillis > 0L)
    }

    @Test
    fun `isRemoteNewerThanInstalled compares against SharedPreferences milestone`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("app_update_prefs", Context.MODE_PRIVATE)
        prefs.edit()
            .putLong("installed_timestamp_millis", 1700000000000L)
            .putString("installed_published_at", "2023-11-14T22:13:20Z")
            .putString("installed_commit_signature", "aaaa111")
            .commit()

        val manager = AppUpdateManager(context)
        val sameReleaseJson = """
            {
              "tag_name": "latest",
              "target_commitish": "main",
              "name": "Bản Cập Nhật Mới Nhất",
              "published_at": "2023-11-14T22:13:20Z",
              "body": "Commit: aaaa111",
              "assets": [{
                "name": "app-debug.apk",
                "size": 1000,
                "updated_at": "2023-11-14T22:13:20Z",
                "browser_download_url": "https://example.com/app-debug.apk"
              }]
            }
        """.trimIndent()
        val newerReleaseJson = """
            {
              "tag_name": "latest",
              "target_commitish": "main",
              "name": "Bản Cập Nhật Mới Nhất",
              "published_at": "2023-11-14T22:13:20Z",
              "body": "Commit: bbbb222",
              "assets": [{
                "name": "app-debug.apk",
                "size": 1000,
                "updated_at": "2026-01-15T12:30:00Z",
                "browser_download_url": "https://example.com/app-debug.apk"
              }]
            }
        """.trimIndent()

        val sameInfo = manager.parseReleaseJson(sameReleaseJson)!!
        val newerInfo = manager.parseReleaseJson(newerReleaseJson)!!

        assertFalse(manager.isRemoteNewerThanInstalled(sameInfo))
        assertTrue(manager.isRemoteNewerThanInstalled(newerInfo))
    }

    @Test
    fun `fileProvider resolves cached apk uri without exception`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
        val apkFile = File(updatesDir, "app-debug.apk").apply { writeText("stub") }

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile
        )
        assertTrue(uri.toString().contains("apk_updates_cache"))
        assertTrue(uri.toString().endsWith("app-debug.apk"))
    }
}
