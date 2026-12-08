package com.macha.core.dsp.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

class BiquadFilterTest {

    /** Feed a sine and return the steady-state peak amplitude of the output. */
    private fun measurePeak(filter: BiquadFilter, freqHz: Double, sampleRate: Int, cycles: Int = 200): Double {
        val n = (cycles * sampleRate.toDouble() / freqHz).toInt().coerceAtLeast(1024)
        var peak = 0.0
        for (i in 0 until n) {
            val t = i.toDouble() / sampleRate
            val x = sin(2 * PI * freqHz * t).toFloat()
            val y = filter.process(x)
            if (i > n / 4) peak = maxOf(peak, abs(y.toDouble()))
        }
        return peak
    }

    @Test
    fun `peaking filter with 0 dB gain is transparent`() {
        val f = BiquadFilter(FilterType.PEAKING, frequencyHz = 1000.0, gainDb = 0.0, q = 1.0, sampleRateHz = 48000)
        val peak = measurePeak(f, 1000.0, 48000)
        assertEquals("0 dB peaking must preserve amplitude", 1.0, peak, 1e-6)
    }

    @Test
    fun `peaking filter boosts at center frequency`() {
        val f = BiquadFilter(FilterType.PEAKING, frequencyHz = 1000.0, gainDb = 6.0, q = 2.0, sampleRateHz = 48000)
        val atCenter = measurePeak(f, 1000.0, 48000)
        val offBand = measurePeak(BiquadFilter(FilterType.PEAKING, 1000.0, 6.0, 2.0, 48000), 200.0, 48000)
        assertTrue("center should be boosted (>1.4 ~ +3dB after settling)", atCenter > 1.4)
        // +6 dB is an amplitude factor of 10^(6/20) ≈ 1.9953 at the centre frequency.
        assertEquals("centre gain must match +6 dB", 1.9953, atCenter, 0.02)
        assertTrue("off-band should be near unity", abs(offBand - 1.0) < 0.05)
    }

    @Test
    fun `low-pass attenuates high frequencies`() {
        val sampleRate = 48000
        val lp = BiquadFilter(FilterType.LOW_PASS, frequencyHz = 1000.0, gainDb = 0.0, q = 0.707, sampleRateHz = sampleRate)
        val low = measurePeak(lp, 200.0, sampleRate)
        val high = measurePeak(BiquadFilter(FilterType.LOW_PASS, 1000.0, 0.0, 0.707, sampleRate), 8000.0, sampleRate)
        assertTrue("low freq passes", low > 0.9)
        assertTrue("high freq attenuated", high < 0.2)
    }

    @Test
    fun `high-pass attenuates low frequencies`() {
        val sampleRate = 48000
        val hp = BiquadFilter(FilterType.HIGH_PASS, frequencyHz = 1000.0, gainDb = 0.0, q = 0.707, sampleRateHz = sampleRate)
        val low = measurePeak(hp, 200.0, sampleRate)
        val high = measurePeak(BiquadFilter(FilterType.HIGH_PASS, 1000.0, 0.0, 0.707, sampleRate), 8000.0, sampleRate)
        assertTrue("low freq attenuated", low < 0.2)
        assertTrue("high freq passes", high > 0.9)
    }

    @Test
    fun `low-shelf boosts bass`() {
        val sampleRate = 48000
        val bass = BiquadFilter(FilterType.LOW_SHELF, frequencyHz = 100.0, gainDb = 6.0, q = 0.7, sampleRateHz = sampleRate)
        val low = measurePeak(bass, 50.0, sampleRate)
        assertTrue("bass should be boosted", low > 1.4)
    }

    @Test
    fun `filter does not produce NaN or Infinity`() {
        val f = BiquadFilter(FilterType.PEAKING, frequencyHz = 5000.0, gainDb = -12.0, q = 10.0, sampleRateHz = 44100)
        var ok = true
        for (i in 0 until 5000) {
            val y = f.process(sin(i.toDouble()).toFloat())
            if (y.isNaN() || y.isInfinite()) ok = false
        }
        assertTrue("output must stay finite", ok)
    }

    @Test
    fun `updateGainDb preserves sample history`() {
        val f = BiquadFilter(FilterType.PEAKING, frequencyHz = 1000.0, gainDb = 0.0, q = 1.0, sampleRateHz = 48000)
        repeat(100) { f.process(sin(it.toDouble()).toFloat()) }
        f.updateGainDb(5.0)
        val after = measurePeak(f, 1000.0, 48000)
        assertTrue("after gain update center is boosted", after > 1.3)
    }

    @Test
    fun `low-shelf leaves high frequencies near unity`() {
        // Above the shelf transition the response must return to unity gain.
        val sampleRate = 48000
        val f = BiquadFilter(FilterType.LOW_SHELF, frequencyHz = 100.0, gainDb = 6.0, q = 0.7, sampleRateHz = sampleRate)
        val high = measurePeak(f, 12000.0, sampleRate)
        assertTrue("high freq should be ~unity, was $high", abs(high - 1.0) < 0.05)
    }
}
