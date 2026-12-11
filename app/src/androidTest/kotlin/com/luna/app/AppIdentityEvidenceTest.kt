package com.luna.app

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Until
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.TimeUnit

/**
 * Captures the system's application-information screen for Luna. It shows the launcher icon and
 * the app name as Android draws them, so it is a real capture of the identity, not a mockup.
 */
@RunWith(AndroidJUnit4::class)
class AppIdentityEvidenceTest {

    @Test
    fun applicationInfoShowsLunaIdentity() {
        // The identity is read from the installed package, not from launcher or Settings UI state. Settings
        // is still captured as evidence, but only after FocusGuard confirms the window that is shown belongs
        // to Settings. A failed capture is recorded, not treated as a pass.
        val context = DeviceTestSupport.context
        val pm = context.packageManager
        val info = pm.getApplicationInfo(context.packageName, 0)
        val label = pm.getApplicationLabel(info).toString()
        assertEquals("Installed application label must be Luna", "Luna", label)
        assertNotNull("Installed application must have a launcher icon", pm.getApplicationIcon(info))

        val instrumentation = DeviceTestSupport.instrumentation
        val device = UiDevice.getInstance(instrumentation)
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
        val settingsFocus = runCatching {
            FocusGuard.requireFocus(
                instrumentation.uiAutomation,
                "app info screen",
                setOf("com.android.settings", "com.google.android.settings.intelligence"),
            )
            true
        }.getOrDefault(false)
        val shown = settingsFocus && device.wait(Until.hasObject(By.textContains("Luna")), TimeUnit.SECONDS.toMillis(10))
        DeviceTestSupport.writeText(
            "appinfo-api${Build.VERSION.SDK_INT}-focus.txt",
            "label=$label settingsFocused=$settingsFocus settingsShowsLuna=$shown " +
                "focus=${FocusGuard.snapshot(instrumentation.uiAutomation)}",
        )
        if (shown) {
            Thread.sleep(600L)
            DeviceTestSupport.screenshot("appinfo-api${Build.VERSION.SDK_INT}")
        }
        device.pressBack()
    }
}
