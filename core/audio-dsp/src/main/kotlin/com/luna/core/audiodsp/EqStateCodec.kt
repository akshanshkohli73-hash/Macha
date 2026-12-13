package com.luna.core.audiodsp

import com.luna.core.audiodsp.DspController.State
import com.luna.core.dsp.core.EqBand
import com.luna.core.dsp.core.FilterType
import com.luna.core.dsp.core.ParametricEQ

/**
 * Text form of the EQ state for storage. Exact round trip: numbers are written with Kotlin's shortest
 * round-trippable form, so a saved state decodes to an equal value. AutoEQ text (ParametricEQParser) is
 * deliberately not used here because it rounds gains, Q and frequency, which would change the sound.
 *
 * Format (one item per line):
 *   version=1
 *   enabled=true
 *   bassBoostDb=0.0
 *   preampDb=-3.0
 *   band=PEAKING,1000.0,4.0,1.2
 *
 * Decoding is tolerant: unknown keys, malformed lines and out-of-range values are dropped, so a damaged
 * value cannot stop playback. An unknown version or empty input decodes to the default state.
 */
object EqStateCodec {
    private const val VERSION = "1"
    const val MAX_BANDS = 32

    fun encode(state: State): String = buildString {
        appendLine("version=$VERSION")
        appendLine("enabled=${state.enabled}")
        appendLine("bassBoostDb=${state.bassBoostDb}")
        appendLine("preampDb=${state.baseEq.preampDb}")
        state.baseEq.bands.forEach { b ->
            appendLine("band=${b.type.name},${b.frequencyHz},${b.gainDb},${b.q}")
        }
    }

    fun decode(text: String?): State {
        if (text.isNullOrBlank()) return State()
        val entries = text.lineSequence()
            .map { it.trim() }
            .filter { it.contains('=') }
            .map { line -> line.substringBefore('=') to line.substringAfter('=') }
            .toList()
        if (entries.firstOrNull { it.first == "version" }?.second != VERSION) return State()

        var enabled = true
        var bassBoostDb = 0.0
        var preampDb = 0.0
        val bands = mutableListOf<EqBand>()
        for ((key, value) in entries) {
            when (key) {
                "enabled" -> value.toBooleanStrictOrNull()?.let { enabled = it }
                "bassBoostDb" -> finite(value)?.let { bassBoostDb = it.coerceIn(0.0, EqComposer.BASS_MAX_DB) }
                "preampDb" -> finite(value)?.let { preampDb = it }
                "band" -> if (bands.size < MAX_BANDS) parseBand(value)?.let { bands += it }
            }
        }
        return State(
            baseEq = ParametricEQ(preampDb = preampDb, bands = bands),
            bassBoostDb = bassBoostDb,
            enabled = enabled,
        )
    }

    private fun parseBand(value: String): EqBand? {
        val parts = value.split(',')
        if (parts.size != 4) return null
        val type = FilterType.entries.firstOrNull { it.name == parts[0] } ?: return null
        val frequency = finite(parts[1]) ?: return null
        val gain = finite(parts[2]) ?: return null
        val q = finite(parts[3]) ?: return null
        if (frequency <= 0.0 || q <= 0.0) return null
        return EqBand(type = type, frequencyHz = frequency, gainDb = gain, q = q)
    }

    private fun finite(text: String): Double? = text.toDoubleOrNull()?.takeIf { it.isFinite() }
}
