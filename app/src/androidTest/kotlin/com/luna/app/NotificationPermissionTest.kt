package com.luna.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.SystemClock
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import com.luna.app.ui.audioPermission
import org.junit.Assume.assumeTrue
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Regression test for a real defect: the app declared POST_NOTIFICATIONS but never requested it, so
 * on API 33+ the media notification (and with it the lock-screen controls) was hidden. The shared
 * test setup grants every permission up front, which hid the defect in CI. This test checks that
 * Library asks for the notification permission on a fresh install and records the answer.
 */
@RunWith(AndroidJUnit4::class)
class NotificationPermissionTest {

    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = instrumentation.targetContext

    @Test
    fun libraryRequestsNotificationPermissionWhenMissing() {
        assumeTrue("POST_NOTIFICATIONS exists only from API 33", Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)

        // Revoking the permission here would kill this test's own process (tests run inside the app
        // process), which aborts the whole instrumentation run. So this test runs once, first, on a
        // fresh install, and asserts that the notification permission has not been granted yet.
        instrumentation.uiAutomation.grantRuntimePermission(context.packageName, audioPermission())
        assertEquals(
            "Run this test on a fresh install: POST_NOTIFICATIONS must not be granted yet",
            PackageManager.PERMISSION_DENIED,
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS),
        )

        ActivityScenario.launch(MainActivity::class.java).use {
            val device = UiDevice.getInstance(instrumentation)
            // The dialog is owned by the permission controller. Before waiting for it, confirm the focused
            // window is Luna or the controller; a launcher or other focus means the device is unhealthy, and
            // is reported as environmental instead of as a missing dialog.
            FocusGuard.requireFocus(
                instrumentation.uiAutomation,
                "before permission dialog",
                setOf(context.packageName, "com.google.android.permissioncontroller", "com.android.permissioncontroller"),
                timeoutMs = 10_000,
            )
            val allow = device.wait(
                Until.findObject(By.res("com.android.permissioncontroller", "permission_allow_button")),
                20_000,
            ) ?: device.wait(Until.findObject(By.text("Allow")), 5_000)
            if (allow == null) {
                // Record what is actually on screen, so a CI failure says what happened instead of "not found".
                val device2 = UiDevice.getInstance(instrumentation)
                val buttons = device2.findObjects(By.clazz("android.widget.Button"))
                    .mapNotNull { it.text }
                    .joinToString(prefix = "[", postfix = "]")
                val packageName = device2.currentPackageName
                val notificationState = context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                throw AssertionError(
                    "The system notification permission dialog did not appear. " +
                        "foreground=$packageName buttons=$buttons " +
                        "POST_NOTIFICATIONS=$notificationState (0 = granted, -1 = denied)",
                )
            }
            allow.click()

            val deadline = SystemClock.uptimeMillis() + 10_000
            while (SystemClock.uptimeMillis() < deadline &&
                context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            ) {
                Thread.sleep(200)
            }
            assertEquals(
                "Allowing the dialog must grant POST_NOTIFICATIONS",
                PackageManager.PERMISSION_GRANTED,
                context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS),
            )
        }
    }
}
