package com.luna.core.audiodsp

import com.luna.core.audiodsp.DspController.State
import com.luna.core.dsp.core.EqBand
import com.luna.core.dsp.core.FilterType
import com.luna.core.dsp.core.ParametricEQ
import org.junit.Assert.assertEquals
import org.junit.Test

class EqStateCodecTest {

    private val sample = State(
        baseEq = ParametricEQ(
            preampDb = -3.1234567891234,
            bands = listOf(
                EqBand(FilterType.LOW_SHELF, 90.0, 6.0, 0.7),
                EqBand(FilterType.PEAKING, 3000.5, -2.25, 1.2345678),
                EqBand(FilterType.BAND_PASS, 1000.0, 0.0, 0.1),
            ),
        ),
        bassBoostDb = 4.5,
        enabled = false,
    )

    @Test
    fun roundTripIsExact() {
        // Exact, not approximate: AutoEQ text would round these values and change the sound.
        assertEquals(sample, EqStateCodec.decode(EqStateCodec.encode(sample)))
    }

    @Test
    fun defaultStateRoundTrips() {
        assertEquals(State(), EqStateCodec.decode(EqStateCodec.encode(State())))
    }

    @Test
    fun emptyOrMissingInputDecodesToDefault() {
        assertEquals(State(), EqStateCodec.decode(null))
        assertEquals(State(), EqStateCodec.decode(""))
        assertEquals(State(), EqStateCodec.decode("   \n  "))
    }

    @Test
    fun unknownVersionDecodesToDefault() {
        val text = EqStateCodec.encode(sample).replace("version=1", "version=2")
        assertEquals(State(), EqStateCodec.decode(text))
    }

    @Test
    fun malformedBandsAreDroppedAndTheRestKept() {
        val text = """
            version=1
            band=NOT_A_TYPE,100.0,1.0,1.0
            band=PEAKING,nan,1.0,1.0
            band=PEAKING,100.0,1.0,0.0
            band=PEAKING,100.0,1.0
            band=PEAKING,-5.0,1.0,1.0
            band=PEAKING,500.0,2.0,1.0
        """.trimIndent()
        val decoded = EqStateCodec.decode(text)
        assertEquals(listOf(EqBand(FilterType.PEAKING, 500.0, 2.0, 1.0)), decoded.baseEq.bands)
    }

    @Test
    fun badScalarsFallBackAndBassIsClamped() {
        val text = """
            version=1
            enabled=maybe
            bassBoostDb=99
            preampDb=infinity
        """.trimIndent()
        val decoded = EqStateCodec.decode(text)
        assertEquals(true, decoded.enabled)
        assertEquals(EqComposer.BASS_MAX_DB, decoded.bassBoostDb, 0.0)
        assertEquals(0.0, decoded.baseEq.preampDb, 0.0)
    }

    @Test
    fun bandCountIsCapped() {
        val bands = (1..(EqStateCodec.MAX_BANDS + 10)).joinToString("\n") { "band=PEAKING,${100 + it}.0,1.0,1.0" }
        val decoded = EqStateCodec.decode("version=1\n$bands")
        assertEquals(EqStateCodec.MAX_BANDS, decoded.baseEq.bands.size)
    }
}
