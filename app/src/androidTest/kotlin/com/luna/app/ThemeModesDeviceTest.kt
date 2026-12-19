package com.luna.app

import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.UiDevice
import com.luna.app.ui.ThemeViewModel
import com.luna.core.data.settings.ThemeSettingsStore
import com.luna.core.domain.model.ThemeMode
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.BeforeClass
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Real app, real DataStore, real activity. Each test writes a theme, starts the app, and saves a
 * full-frame screenshot for review in the CI evidence branch (AC-V-03, AC-V-07).
 *
 * The screenshots are evidence for a human to inspect. They are not pixel-asserted, because the
 * layout is not pinned. ARTWORK is captured without a playing track, so it shows the Macha fallback.
 * Artwork-derived colour with a real track is not covered here.
 */
@RunWith(AndroidJUnit4::class)
class ThemeModesDeviceTest {

    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val store = ThemeSettingsStore(instrumentation.targetContext)

    companion object {
        /** Settle time for the splash, the first frame and the theme cross-over. Screenshot-only. */
        private const val SETTLE_MS = 2500L

        @JvmStatic
        @BeforeClass
        fun grantAccess() = DeviceTestSupport.grantAppPermissions()
    }

    /** Restores the default so the other device tests start from Macha dark. */
    private fun restoreDefault() = runBlocking { store.writeMode(ThemeMode.MACHA_DARK) }

    @Test
    fun coldStartShowsTheSavedAmoledTheme() {
        runBlocking { store.writeMode(ThemeMode.AMOLED_BLACK) }
        try {
            ActivityScenario.launch(MainActivity::class.java).use {
                Thread.sleep(SETTLE_MS)
                DeviceTestSupport.screenshot("theme-cold-amoled-portrait")
            }
        } finally {
            restoreDefault()
        }
    }

    @Test
    fun coldStartShowsTheSavedArtworkModeWithMachaFallbackWithoutATrack() {
        runBlocking { store.writeMode(ThemeMode.ARTWORK) }
        try {
            ActivityScenario.launch(MainActivity::class.java).use {
                Thread.sleep(SETTLE_MS)
                DeviceTestSupport.screenshot("theme-cold-artwork-no-track-portrait")
            }
        } finally {
            restoreDefault()
        }
    }

    @Test
    fun changingTheThemeAppliesWithoutRestartAndPersists() {
        runBlocking { store.writeMode(ThemeMode.MACHA_DARK) }
        val device = UiDevice.getInstance(instrumentation)
        try {
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                Thread.sleep(SETTLE_MS)
                DeviceTestSupport.screenshot("theme-live-1-macha")

                scenario.onActivity { activity ->
                    viewModelOf(activity).setMode(ThemeMode.AMOLED_BLACK)
                }
                Thread.sleep(SETTLE_MS)
                DeviceTestSupport.screenshot("theme-live-2-amoled")

                // Same activity instance throughout: no restart happened between the captures.
                scenario.onActivity { activity ->
                    viewModelOf(activity).setMode(ThemeMode.ARTWORK)
                }
                Thread.sleep(SETTLE_MS)
                DeviceTestSupport.screenshot("theme-live-3-artwork-no-track")
            }
            assertEquals(ThemeMode.ARTWORK, runBlocking { store.readMode() })
        } finally {
            restoreDefault()
            device.unfreezeRotation()
        }
    }

    @Test
    fun landscapeShowsTheSavedAmoledTheme() {
        runBlocking { store.writeMode(ThemeMode.AMOLED_BLACK) }
        val device = UiDevice.getInstance(instrumentation)
        try {
            ActivityScenario.launch(MainActivity::class.java).use {
                device.setOrientationLandscape()
                Thread.sleep(SETTLE_MS)
                DeviceTestSupport.screenshot("theme-cold-amoled-landscape")
            }
        } finally {
            device.setOrientationNatural()
            device.unfreezeRotation()
            restoreDefault()
        }
    }

    /** The activity's own view model, built by Hilt, so the test drives the same instance the UI reads. */
    private fun viewModelOf(activity: MainActivity): ThemeViewModel =
        ViewModelProvider(activity, activity.defaultViewModelProviderFactory).get(ThemeViewModel::class.java)
}
