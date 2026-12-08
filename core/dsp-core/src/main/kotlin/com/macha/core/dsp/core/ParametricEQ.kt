package com.macha.core.dsp.core

/** A single EQ band definition (frequency, gain, Q, topology). */
data class EqBand(
    val type: FilterType = FilterType.PEAKING,
    val frequencyHz: Double,
    val gainDb: Double = 0.0,
    val q: Double = 1.0,
)

/**
 * A complete parametric equalizer: a linear preamp (dB) followed by an ordered list of [EqBand]s.
 * This is the source-of-truth model consumed by the Media3 processor in `:core:audio-dsp`.
 */
data class ParametricEQ(
    val preampDb: Double = 0.0,
    val bands: List<EqBand> = emptyList(),
) {
    /** Number of biquad stages required to realize this EQ. */
    val stageCount: Int get() = bands.count { it.gainDb != 0.0 || it.type != FilterType.PEAKING }

    companion object {
        val FLAT = ParametricEQ(preampDb = 0.0, bands = emptyList())
    }
}

/** A named, persistable EQ profile shown in the Equalizer screen. */
data class SavedEQProfile(
    val id: String,
    val name: String,
    val eq: ParametricEQ,
    val isBuiltIn: Boolean = false,
)

/** Factory presets spanning common musical tastes. All are zero-preamp, gentle curves. */
object EqPresets {
    fun all(): List<SavedEQProfile> = listOf(
        builtIn("Flat", ParametricEQ.FLAT),
        builtIn(
            "Bass Boost",
            ParametricEQ(
                bands = listOf(
                    EqBand(FilterType.LOW_SHELF, 90.0, 6.0, 0.7),
                    EqBand(FilterType.PEAKING, 200.0, 3.0, 1.0),
                ),
            ),
        ),
        builtIn(
            "Vocal Clarity",
            ParametricEQ(
                bands = listOf(
                    EqBand(FilterType.PEAKING, 3000.0, 4.0, 1.2),
                    EqBand(FilterType.PEAKING, 5000.0, 2.5, 1.2),
                ),
            ),
        ),
        builtIn(
            "Treble Sparkle",
            ParametricEQ(bands = listOf(EqBand(FilterType.HIGH_SHELF, 10000.0, 5.0, 0.7))),
        ),
        builtIn(
            "Loudness (V)",
            ParametricEQ(
                bands = listOf(
                    EqBand(FilterType.LOW_SHELF, 80.0, 5.0, 0.7),
                    EqBand(FilterType.HIGH_SHELF, 12000.0, 4.0, 0.7),
                ),
            ),
        ),
        builtIn(
            "Podcast Voice",
            ParametricEQ(
                bands = listOf(
                    EqBand(FilterType.LOW_PASS, 16000.0, 0.0, 0.7),
                    EqBand(FilterType.PEAKING, 250.0, 2.0, 1.0),
                    EqBand(FilterType.PEAKING, 2500.0, 3.0, 1.1),
                ),
            ),
        ),
    )

    private fun builtIn(name: String, eq: ParametricEQ) =
        SavedEQProfile(id = name.lowercase().replace(" ", "_"), name = name, eq = eq, isBuiltIn = true)
}
