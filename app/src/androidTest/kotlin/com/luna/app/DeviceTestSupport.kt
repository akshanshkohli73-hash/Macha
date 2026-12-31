package com.luna.app

import android.Manifest
import android.app.NotificationManager
import android.app.Notification
import android.content.Context
import android.media.MediaScannerConnection
import android.os.Build
import android.os.SystemClock
import android.provider.MediaStore
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.UiDevice
import com.luna.app.ui.audioPermission
import java.io.File

/**
 * Shared helpers for on-device tests. Everything here touches the real device: MediaStore, the
 * notification manager and the app's own permissions. Nothing is mocked.
 */
object DeviceTestSupport {
    const val TONE_PREFIX = "luna-test-tone"

    val instrumentation get() = InstrumentationRegistry.getInstrumentation()
    val context: Context get() = instrumentation.targetContext

    /** Grants the runtime permissions the app asks for, through UiAutomation (no UI prompt). */
    fun grantAppPermissions() {
        val ui = instrumentation.uiAutomation
        val permissions = buildList {
            add(audioPermission())
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) add(Manifest.permission.POST_NOTIFICATIONS)
        }
        for (permission in permissions) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ui.grantRuntimePermission(context.packageName, permission)
            } else {
                // UiAutomation.grantRuntimePermission is missing on API 26 to 28; pm grant does the same job.
                ui.executeShellCommand("pm grant ${context.packageName} $permission").close()
            }
        }
    }

    /** Waits for the pushed tone files to appear in MediaStore, scanning them if necessary. */
    fun awaitToneFilesInMediaStore(expected: Int = 2, timeoutMs: Long = 60_000): Int {
        val deadline = SystemClock.uptimeMillis() + timeoutMs
        var found = countTones()
        if (found < expected) {
            val paths = File("/sdcard/Music").listFiles { f -> f.name.startsWith(TONE_PREFIX) }
                ?.map { it.absolutePath }?.toTypedArray().orEmpty()
            if (paths.isNotEmpty()) {
                val latch = java.util.concurrent.CountDownLatch(paths.size)
                MediaScannerConnection.scanFile(context, paths, null) { _, _ -> latch.countDown() }
                latch.await(30, java.util.concurrent.TimeUnit.SECONDS)
            }
        }
        while (found < expected && SystemClock.uptimeMillis() < deadline) {
            SystemClock.sleep(500)
            found = countTones()
        }
        return found
    }

    private fun countTones(): Int {
        context.contentResolver.query(
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
            arrayOf(MediaStore.Audio.Media._ID),
            "${MediaStore.Audio.Media.DISPLAY_NAME} LIKE ?",
            arrayOf("$TONE_PREFIX%"),
            null,
        )?.use { return it.count }
        return 0
    }

    /** Active media-session notifications posted by this app. */
    fun mediaNotification(): Notification? {
        val nm = context.getSystemService(NotificationManager::class.java)
        return nm.activeNotifications
            .firstOrNull { it.packageName == context.packageName && it.notification.extras.containsKey("android.mediaSession") }
            ?.notification
    }

    /**
     * Test-only artwork: the supplied Macha icon at 512 px, copied out of androidTest assets to a
     * file:// URI. CI test media has no embedded album art, so this stands in for artwork. It is not
     * album art and is not shipped in the production APK.
     */
    fun testArtworkUri(): String {
        val out = File(context.cacheDir, "macha-artwork-512.png")
        if (!out.exists()) {
            instrumentation.context.assets.open("macha-artwork-512.png").use { input ->
                out.outputStream().use { input.copyTo(it) }
            }
        }
        return android.net.Uri.fromFile(out).toString()
    }

    /** Shared folder that CI pulls with adb. Files live here after the app is uninstalled. */
    const val EVIDENCE_RELATIVE_PATH = "Download/luna-evidence"

    /**
     * Writes a full-frame PNG to Download/luna-evidence through MediaStore. The bitmap comes from
     * UiAutomation inside this process. MediaStore lets an app add files to its own Downloads entries
     * without storage permission. Earlier attempts failed: an app-private dir was not readable by the
     * shell, and an app-side write to /sdcard/Download was not allowed. Gradle uninstalls the app after
     * the run, so `run-as` cannot reach app-private files.
     */
    /** Writes a small text file next to the screenshots, so it is published with the evidence. */
    fun writeText(name: String, text: String) {
        val resolver = context.contentResolver
        val values = android.content.ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, "$name.txt")
            put(MediaStore.Downloads.MIME_TYPE, "text/plain")
            put(MediaStore.Downloads.RELATIVE_PATH, EVIDENCE_RELATIVE_PATH)
        }
        resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)?.let { uri ->
            resolver.openOutputStream(uri)?.use { it.write(text.toByteArray()) }
        }
    }

    /** Hash of a full-frame capture, used to tell whether two captures show different pixels. */
    fun captureHash(): String {
        val bitmap = instrumentation.uiAutomation.takeScreenshot() ?: return "no-bitmap"
        val out = java.io.ByteArrayOutputStream()
        bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, out)
        bitmap.recycle()
        return java.security.MessageDigest.getInstance("SHA-256").digest(out.toByteArray())
            .joinToString("") { "%02x".format(it) }.take(12)
    }

    /** ARGB of one pixel of the full-frame capture at ([x], [y]), in screen pixels. */
    fun pixelArgb(x: Int, y: Int): Int {
        val bitmap = instrumentation.uiAutomation.takeScreenshot() ?: error("UiAutomation returned no bitmap")
        try {
            return bitmap.getPixel(x, y)
        } finally {
            bitmap.recycle()
        }
    }

    /**
     * ARGB of one pixel on the left edge at mid-height. The edge is the page margin on every top-level
     * tab, so it shows the root background and not list content (AC-V-07 colour check).
     */
    fun edgePixelArgb(): Int {
        val bitmap = instrumentation.uiAutomation.takeScreenshot() ?: error("UiAutomation returned no bitmap")
        try {
            return bitmap.getPixel(2, bitmap.height / 2)
        } finally {
            bitmap.recycle()
        }
    }

    fun screenshot(name: String) {
        val bitmap = instrumentation.uiAutomation.takeScreenshot()
        if (bitmap == null) {
            android.util.Log.w("LunaEvidence", "screenshot $name: UiAutomation returned no bitmap")
            return
        }
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            // MediaStore.Downloads is API 29+. Below that, write the same folder directly.
            val dir = File("/sdcard/$EVIDENCE_RELATIVE_PATH").apply { mkdirs() }
            val ok = runCatching {
                File(dir, "$name.png").outputStream().use {
                    bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it)
                }
            }.getOrDefault(false)
            android.util.Log.i("LunaEvidence", "screenshot $name written=$ok file=${dir.path}/$name.png")
            bitmap.recycle()
            return
        }
        val resolver = context.contentResolver
        val values = android.content.ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, "$name.png")
            put(MediaStore.Downloads.MIME_TYPE, "image/png")
            put(MediaStore.Downloads.RELATIVE_PATH, EVIDENCE_RELATIVE_PATH)
        }
        val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
        if (uri == null) {
            android.util.Log.w("LunaEvidence", "screenshot $name: MediaStore insert returned null")
        } else {
            val ok = resolver.openOutputStream(uri)?.use {
                bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it)
            } ?: false
            android.util.Log.i("LunaEvidence", "screenshot $name written=$ok uri=$uri")
        }
        bitmap.recycle()
    }
}
