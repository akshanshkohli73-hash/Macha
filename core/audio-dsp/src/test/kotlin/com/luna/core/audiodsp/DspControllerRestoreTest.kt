package com.luna.core.audiodsp

import com.luna.core.audiodsp.DspController.State
import com.luna.core.dsp.core.EqBand
import com.luna.core.dsp.core.FilterType
import com.luna.core.dsp.core.ParametricEQ
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DspControllerRestoreTest {

    private val saved = State(
        baseEq = ParametricEQ(preampDb = -2.0, bands = listOf(EqBand(FilterType.HIGH_SHELF, 8000.0, 3.0, 0.7))),
        bassBoostDb = 2.0,
        enabled = true,
    )

    @Test
    fun restoreSetsStateWithoutWritingBack() {
        val dsp = DspController()
        var writes = 0
        dsp.onChange = { writes++ }
        dsp.restore(saved)
        assertEquals(saved, dsp.state.value)
        assertEquals("a restore must not call onChange", 0, writes)
    }

    @Test
    fun userChangeIsPersistedThroughOnChange() {
        val dsp = DspController()
        val written = mutableListOf<State>()
        dsp.onChange = { written += it }
        dsp.setBassBoostDb(4.0)
        assertEquals(listOf(State(bassBoostDb = 4.0)), written)
        assertEquals(4.0, dsp.state.value.bassBoostDb, 0.0)
    }

    @Test
    fun restoreAfterUserChangeIsIgnored() {
        val dsp = DspController()
        dsp.setEnabled(false)
        dsp.restore(saved)
        assertEquals(false, dsp.state.value.enabled)
        assertTrue(dsp.state.value.baseEq.bands.isEmpty())
    }

    @Test
    fun savedStateSurvivesAFullCodecRoundTripIntoTheController() {
        val first = DspController()
        val stored = mutableListOf<String>()
        first.onChange = { stored += EqStateCodec.encode(it) }
        first.setBaseEq(saved.baseEq)
        first.setBassBoostDb(saved.bassBoostDb)

        val afterRestart = DspController()
        afterRestart.restore(EqStateCodec.decode(stored.last()))
        assertEquals(first.state.value, afterRestart.state.value)
    }
}
