package com.luna.app

import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiSelector
import com.luna.app.ui.ThemeViewModel
import com.luna.core.data.settings.ThemeSettingsStore
import com.luna.core.domain.model.ThemeMode
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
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
        private const val BLACK = 0xFF000000.toInt()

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

    /**
     * AC-V-07 for the three top-level tabs. One activity instance, no restart: AMOLED must paint pure
     * black on each tab, and Macha dark must not. Now Playing is not covered here (needs a playing track).
     */
    @Test
    fun changingTheThemeUpdatesEveryTopLevelTabWithoutRestart() {
        runBlocking { store.writeMode(ThemeMode.MACHA_DARK) }
        val device = UiDevice.getInstance(instrumentation)
        try {
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                Thread.sleep(SETTLE_MS)
                assertNotEquals("Library, Macha dark: root must not be black", BLACK, DeviceTestSupport.edgePixelArgb())

                scenario.onActivity { viewModelOf(it).setMode(ThemeMode.AMOLED_BLACK) }
                Thread.sleep(SETTLE_MS)
                assertEquals("Library, AMOLED", BLACK, DeviceTestSupport.edgePixelArgb())
                DeviceTestSupport.screenshot("theme-tabs-1-library-amoled")

                tapTab(device, "Liked")
                assertEquals("Liked, AMOLED", BLACK, DeviceTestSupport.edgePixelArgb())
                DeviceTestSupport.screenshot("theme-tabs-2-liked-amoled")

                tapTab(device, "Playlists")
                assertEquals("Playlists, AMOLED", BLACK, DeviceTestSupport.edgePixelArgb())
                DeviceTestSupport.screenshot("theme-tabs-3-playlists-amoled")

                scenario.onActivity { viewModelOf(it).setMode(ThemeMode.MACHA_DARK) }
                Thread.sleep(SETTLE_MS)
                assertNotEquals("Playlists, Macha dark", BLACK, DeviceTestSupport.edgePixelArgb())
                DeviceTestSupport.screenshot("theme-tabs-4-playlists-macha")

                tapTab(device, "Library")
                assertNotEquals("Library, Macha dark after return", BLACK, DeviceTestSupport.edgePixelArgb())
            }
            assertEquals(ThemeMode.MACHA_DARK, runBlocking { store.readMode() })
        } finally {
            restoreDefault()
            device.unfreezeRotation()
        }
    }

    private fun tapTab(device: UiDevice, label: String) {
        val tab = device.findObject(UiSelector().text(label))
        assertTrue("bottom tab '$label' not found", tab.waitForExists(3_000))
        tab.click()
        Thread.sleep(1_000)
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
