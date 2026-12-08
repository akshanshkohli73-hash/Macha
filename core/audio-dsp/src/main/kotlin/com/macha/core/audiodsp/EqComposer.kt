package com.macha.core.audiodsp

import com.macha.core.dsp.core.EqBand
import com.macha.core.dsp.core.FilterType
import com.macha.core.dsp.core.ParametricEQ

/**
 * Pure composition of the user's EQ with the bass-boost control. Bass boost is implemented as an
 * ordinary low-shelf band so it is visible, inspectable and exportable like any other band; it is
 * not a hidden gain stage. Gain is clamped to a safe range.
 */
object EqComposer {
    const val BASS_FREQUENCY_HZ = 100.0
    const val BASS_MAX_DB = 9.0

    fun compose(base: ParametricEQ, bassBoostDb: Double): ParametricEQ {
        val bass = bassBoostDb.coerceIn(0.0, BASS_MAX_DB)
        if (bass == 0.0) return base
        val shelf = EqBand(
            type = FilterType.LOW_SHELF,
            frequencyHz = BASS_FREQUENCY_HZ,
            gainDb = bass,
            q = 0.7,
        )
        return base.copy(bands = base.bands + shelf)
    }
}
