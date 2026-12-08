package com.macha.core.dsp.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ParametricEQParserTest {

    private val sample = """
        # AutoEq profile for Test Headphones
        Preamp: -3.1 dB
        Filter 1: ON PK Fc 60 Hz Gain 5.0 dB Q 0.7
        Filter 2: ON LHS Fc 200 Hz Gain 2.0 dB Q 0.7
        Filter 3: ON HSC Fc 10000 Hz Gain -1.5 dB Q 0.7
    """.trimIndent()

    @Test
    fun `parses preamp and bands`() {
        val eq = ParametricEQParser.parse(sample)
        assertEquals(-3.1, eq.preampDb, 1e-9)
        assertEquals(3, eq.bands.size)
    }

    @Test
    fun `parses band parameters correctly`() {
        val eq = ParametricEQParser.parse(sample)
        val first = eq.bands[0]
        assertEquals(FilterType.PEAKING, first.type)
        assertEquals(60.0, first.frequencyHz, 1e-9)
        assertEquals(5.0, first.gainDb, 1e-9)
        assertEquals(0.7, first.q, 1e-9)

        val second = eq.bands[1]
        assertEquals(FilterType.LOW_SHELF, second.type)
        assertEquals(FilterType.HIGH_SHELF, eq.bands[2].type)
    }

    @Test
    fun `ignores comments and blank lines`() {
        val eq = ParametricEQParser.parse(sample)
        assertTrue(eq.bands.none { it.frequencyHz <= 0 })
    }

    @Test
    fun `returns flat EQ for empty input`() {
        val eq = ParametricEQParser.parse("nothing here")
        assertEquals(0.0, eq.preampDb, 1e-9)
        assertEquals(0, eq.bands.size)
    }

    @Test
    fun `serialize round-trips through parse`() {
        val original = ParametricEQParser.parse(sample)
        val text = ParametricEQParser.serialize(original)
        val reparsed = ParametricEQParser.parse(text)
        assertEquals(original.preampDb, reparsed.preampDb, 1e-9)
        assertEquals(original.bands.size, reparsed.bands.size)
        assertEquals(original.bands[1].type, reparsed.bands[1].type)
    }

    @Test
    fun `presets are well-formed`() {
        for (preset in EqPresets.all()) {
            assertTrue("preset ${preset.name} must have a non-empty id", preset.id.isNotBlank())
            assertTrue(preset.eq.bands.all { it.frequencyHz > 0 })
        }
    }
}
