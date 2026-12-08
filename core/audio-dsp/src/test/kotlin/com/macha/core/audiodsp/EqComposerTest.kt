package com.macha.core.audiodsp

import com.macha.core.dsp.core.EqBand
import com.macha.core.dsp.core.FilterType
import com.macha.core.dsp.core.ParametricEQ
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class EqComposerTest {

    @Test
    fun `zero bass boost returns the base EQ unchanged`() {
        val base = ParametricEQ(preampDb = -2.0, bands = listOf(EqBand(frequencyHz = 1000.0, gainDb = 3.0)))
        assertSame(base, EqComposer.compose(base, 0.0))
    }

    @Test
    fun `bass boost appends a low shelf at the bass frequency`() {
        val base = ParametricEQ(bands = listOf(EqBand(frequencyHz = 1000.0, gainDb = 3.0)))
        val composed = EqComposer.compose(base, 4.0)
        assertEquals(2, composed.bands.size)
        val shelf = composed.bands.last()
        assertEquals(FilterType.LOW_SHELF, shelf.type)
        assertEquals(EqComposer.BASS_FREQUENCY_HZ, shelf.frequencyHz, 0.0)
        assertEquals(4.0, shelf.gainDb, 0.0)
    }

    @Test
    fun `bass boost is clamped to the safe maximum`() {
        val composed = EqComposer.compose(ParametricEQ.FLAT, 50.0)
        assertEquals(EqComposer.BASS_MAX_DB, composed.bands.single().gainDb, 0.0)
    }
}
