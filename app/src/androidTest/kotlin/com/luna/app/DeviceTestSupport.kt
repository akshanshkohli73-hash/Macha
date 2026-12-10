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
        ui.grantRuntimePermission(context.packageName, audioPermission())
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ui.grantRuntimePermission(context.packageName, Manifest.permission.POST_NOTIFICATIONS)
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
     * Screenshots go to shared storage, not the app's own directory. Hypothesis, not yet verified on
     * a device: takeScreenshot runs with shell rights and may be unable to write into the app's
     * external files dir. The earlier run produced no files there. The logged `ok` value tests this.
     * CI pulls this path.
     */
    const val SCREENSHOT_DIR = "/sdcard/Download/luna-evidence"

    fun screenshot(name: String) {
        val dir = File(SCREENSHOT_DIR).also { it.mkdirs() }
        val ok = UiDevice.getInstance(instrumentation).takeScreenshot(File(dir, "$name.png"))
        android.util.Log.i("LunaEvidence", "screenshot $name ok=$ok size=${File(dir, "$name.png").length()}")
    }
}
