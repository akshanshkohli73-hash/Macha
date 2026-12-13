package com.luna.app

import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.luna.core.audiodsp.DspController
import com.luna.core.audiodsp.EqStateCodec
import com.luna.core.data.settings.DspSettingsStore
import com.luna.core.dsp.core.EqBand
import com.luna.core.dsp.core.FilterType
import com.luna.core.dsp.core.ParametricEQ
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

/**
 * EQ state through the real DataStore file on the device. Reading back through a fresh controller checks
 * the codec, the store and the restore rule together. This does not kill the process, so it does not prove
 * a restart by itself; the service's onCreate restore path is the part that runs at restart.
 */
@RunWith(AndroidJUnit4::class)
class DspSettingsDeviceTest {

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun savedEqStateIsReadBackExactlyThroughTheStore() = runBlocking {
        val store = DspSettingsStore(context)
        val before = store.read()
        try {
            val state = DspController.State(
                baseEq = ParametricEQ(
                    preampDb = -1.5,
                    bands = listOf(EqBand(FilterType.PEAKING, 2500.0, 3.25, 1.1)),
                ),
                bassBoostDb = 3.0,
                enabled = true,
            )
            store.write(EqStateCodec.encode(state))

            val restored = DspController()
            restored.restore(EqStateCodec.decode(DspSettingsStore(context).read()))
            assertEquals(state, restored.state.value)
        } finally {
            // Put back what was there. A fresh install has no value, so write the default state.
            store.write(before ?: EqStateCodec.encode(DspController.State()))
        }
    }
}
