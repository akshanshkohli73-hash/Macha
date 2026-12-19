package com.luna.app

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.luna.core.data.settings.ThemeSettingsStore
import com.luna.core.domain.model.ThemeMode
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The saved theme survives a new store instance, which stands in for an app restart (AC-V-03).
 * Runs on the emulator, against the real DataStore file.
 */
@RunWith(AndroidJUnit4::class)
class ThemeSettingsDeviceTest {

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun savedThemeIsReadBackByANewStoreInstance() = runBlocking {
        ThemeSettingsStore(context).writeMode(ThemeMode.AMOLED_BLACK)
        assertEquals(ThemeMode.AMOLED_BLACK, ThemeSettingsStore(context).readMode())

        ThemeSettingsStore(context).writeMode(ThemeMode.ARTWORK)
        assertEquals(ThemeMode.ARTWORK, ThemeSettingsStore(context).readMode())

        // Restore the default so later device tests start from the Macha dark theme.
        ThemeSettingsStore(context).writeMode(ThemeMode.MACHA_DARK)
        assertEquals(ThemeMode.MACHA_DARK, ThemeSettingsStore(context).readMode())
    }
}
