package com.macha.core.dsp.core

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.pow

/**
 * A direct-form-I biquad filter. Pure, allocation-free per-sample math so it can be exhaustively
 * unit-tested on the JVM and reused by the Media3 [androidx.media3.common.audio.AudioProcessor]
 * integration in `:core:audio-dsp`.
 *
 * Coefficients follow the RBJ Audio EQ Cookbook, normalized so a0 = 1.
 */
class BiquadFilter(
    type: FilterType = FilterType.PEAKING,
    frequencyHz: Double = 1000.0,
    gainDb: Double = 0.0,
    q: Double = 1.0,
    sampleRateHz: Int = 48000,
) {
    var type: FilterType = type
        private set
    var frequencyHz: Double = frequencyHz
        private set
    var gainDb: Double = gainDb
        private set
    var q: Double = q
        private set
    var sampleRateHz: Int = sampleRateHz
        private set

    // Normalized coefficients (a0 folded in).
    private var b0 = 1.0
    private var b1 = 0.0
    private var b2 = 0.0
    private var a1 = 0.0
    private var a2 = 0.0

    // Sample history (direct form I).
    private var x1 = 0.0
    private var x2 = 0.0
    private var y1 = 0.0
    private var y2 = 0.0

    init {
        recompute()
    }

    /** Recompute coefficients from the current parameters. Resets filter state. */
    fun configure(
        type: FilterType = this.type,
        frequencyHz: Double = this.frequencyHz,
        gainDb: Double = this.gainDb,
        q: Double = this.q,
        sampleRateHz: Int = this.sampleRateHz,
    ) {
        this.type = type
        this.frequencyHz = frequencyHz
        this.gainDb = gainDb
        this.q = if (q <= 0.0) 0.0001 else q
        this.sampleRateHz = sampleRateHz
        recompute()
        reset()
    }

    /** Update only the gain of a peaking/shelf filter, preserving history (zipper-noise-free). */
    fun updateGainDb(gainDb: Double) {
        this.gainDb = gainDb
        recompute()
    }

    /** Replace coefficients in place (used by the controller to morph a band without clicks). */
    fun setCoefficients(b0: Double, b1: Double, b2: Double, a1: Double, a2: Double) {
        this.b0 = b0
        this.b1 = b1
        this.b2 = b2
        this.a1 = a1
        this.a2 = a2
    }

    private fun recompute() {
        val fs = maxOf(sampleRateHz, 1).toDouble()
        val f0 = frequencyHz.coerceIn(1.0, fs / 2.0)
        val w0 = 2.0 * PI * f0 / fs
        val cw = cos(w0)
        val sw = sin(w0)
        val A = 10.0.pow(gainDb / 40.0)

        var nb0 = 1.0; var nb1 = 0.0; var nb2 = 0.0; var na0 = 1.0; var na1 = 0.0; var na2 = 0.0

        when (type) {
            FilterType.PEAKING -> {
                val alpha = sw / (2.0 * q)
                na0 = 1.0 + alpha / A
                nb0 = 1.0 + alpha * A
                nb1 = -2.0 * cw
                nb2 = 1.0 - alpha * A
                na1 = -2.0 * cw
                na2 = 1.0 - alpha / A
            }
            FilterType.LOW_SHELF -> {
                // RBJ shelf alpha with shelf slope S = 1: sin(w0)/2 * sqrt((A + 1/A)(1/S - 1) + 2) = sin(w0)/sqrt(2)
                val alpha = sw / sqrt(2.0)
                val saa = 2.0 * sqrt(A) * alpha
                na0 = (A + 1) + (A - 1) * cw + saa
                nb0 = A * ((A + 1) - (A - 1) * cw + saa)
                nb1 = 2 * A * ((A - 1) - (A + 1) * cw)
                nb2 = A * ((A + 1) - (A - 1) * cw - saa)
                na1 = -2 * ((A - 1) + (A + 1) * cw)
                na2 = (A + 1) + (A - 1) * cw - saa
            }
            FilterType.HIGH_SHELF -> {
                // RBJ shelf alpha with shelf slope S = 1: sin(w0)/2 * sqrt((A + 1/A)(1/S - 1) + 2) = sin(w0)/sqrt(2)
                val alpha = sw / sqrt(2.0)
                val saa = 2.0 * sqrt(A) * alpha
                na0 = (A + 1) - (A - 1) * cw + saa
                nb0 = A * ((A + 1) + (A - 1) * cw + saa)
                nb1 = -2 * A * ((A - 1) + (A + 1) * cw)
                nb2 = A * ((A + 1) + (A - 1) * cw - saa)
                na1 = 2 * ((A - 1) - (A + 1) * cw)
                na2 = (A + 1) - (A - 1) * cw - saa
            }
            FilterType.LOW_PASS -> {
                val alpha = sw / (2.0 * q)
                na0 = 1.0 + alpha
                nb0 = (1.0 - cw) / 2.0
                nb1 = 1.0 - cw
                nb2 = (1.0 - cw) / 2.0
                na1 = -2.0 * cw
                na2 = 1.0 - alpha
            }
            FilterType.HIGH_PASS -> {
                val alpha = sw / (2.0 * q)
                na0 = 1.0 + alpha
                nb0 = (1.0 + cw) / 2.0
                nb1 = -(1.0 + cw)
                nb2 = (1.0 + cw) / 2.0
                na1 = -2.0 * cw
                na2 = 1.0 - alpha
            }
            FilterType.BAND_PASS -> {
                val alpha = sw / (2.0 * q)
                na0 = 1.0 + alpha
                nb0 = alpha
                nb1 = 0.0
                nb2 = -alpha
                na1 = -2.0 * cw
                na2 = 1.0 - alpha
            }
        }

        // Normalize by a0 so the difference equation uses a single denominator.
        val inv = 1.0 / na0
        b0 = nb0 * inv
        b1 = nb1 * inv
        b2 = nb2 * inv
        a1 = na1 * inv
        a2 = na2 * inv
    }

    /** Process a single sample. */
    fun process(input: Float): Float {
        val x0 = input.toDouble()
        val y0 = b0 * x0 + b1 * x1 + b2 * x2 - a1 * y1 - a2 * y2
        x2 = x1
        x1 = x0
        y2 = y1
        y1 = y0
        // No clamping here: boosts may exceed full scale. Output clipping is the caller's job
        // (ParametricEqProcessor clamps to the PCM range), so filter state stays exact.
        return y0.toFloat()
    }

    /** Process an entire buffer in place (mono). */
    fun process(buffer: FloatArray) {
        for (i in buffer.indices) buffer[i] = process(buffer[i])
    }

    fun reset() {
        x1 = 0.0; x2 = 0.0; y1 = 0.0; y2 = 0.0
    }

    /** Linear gain (multiplier) applied by this filter at DC/nyquist is 1; expose current params. */
    fun snapshot(): BiquadSnapshot = BiquadSnapshot(type, frequencyHz, gainDb, q, sampleRateHz)
}

data class BiquadSnapshot(
    val type: FilterType,
    val frequencyHz: Double,
    val gainDb: Double,
    val q: Double,
    val sampleRateHz: Int,
)
