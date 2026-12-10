package com.luna.app

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Until
import org.junit.Assert.assertTrue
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
        val instrumentation = DeviceTestSupport.instrumentation
        val device = UiDevice.getInstance(instrumentation)
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${DeviceTestSupport.context.packageName}"))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        // Start from the target app's context: an activity started from the test package's own
        // context is rejected with a SecurityException (the test package is not the caller's uid).
        DeviceTestSupport.context.startActivity(intent)
        val shown = device.wait(Until.hasObject(By.textContains("Luna")), TimeUnit.SECONDS.toMillis(10))
        assertTrue("Application info should show the Luna name", shown)
        Thread.sleep(600L)
        DeviceTestSupport.screenshot("appinfo-api${Build.VERSION.SDK_INT}")
        device.pressBack()
    }
}
