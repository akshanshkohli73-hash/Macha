package com.macha.core.dsp.core

/**
 * Parses AutoEQ-style text profiles into a [ParametricEQ]. Format example:
 *
 * ```
 * Preamp: -3.1 dB
 * Filter 1: ON PK Fc 60 Hz Gain 5.0 dB Q 0.7
 * Filter 2: ON LHS Fc 200 Hz Gain 2.0 dB Q 0.7
 * ```
 *
 * Tolerant of ordering, comments (`#`/`//`), blank lines, and unit-less numbers. Returns
 * [ParametricEQ.FLAT] when nothing parseable is found.
 */
object ParametricEQParser {

    private val PREAMP = Regex("""preamp\s*[:=]\s*(-?\d+(?:\.\d+)?)\s*dB""", RegexOption.IGNORE_CASE)
    private val FILTER = Regex(
        """filter\s*\d+\s*:\s*(?:ON|OFF)?\s*([A-Za-z]+)\s+Fc\s+(-?\d+(?:\.\d+)?)\s*Hz\s+Gain\s+(-?\d+(?:\.\d+)?)\s*dB\s+Q\s+(\d+(?:\.\d+)?)""",
        RegexOption.IGNORE_CASE,
    )

    fun parse(text: String): ParametricEQ {
        var preamp = 0.0
        val bands = mutableListOf<EqBand>()

        for (rawLine in text.lineSequence()) {
            val line = rawLine.takeWhile { it != '#' && it != '/' || rawLine.startsWith("//") }
                .substringBefore("//").trim()
            if (line.isEmpty()) continue

            PREAMP.find(line)?.let { preamp = it.groupValues[1].toDoubleOrNull() ?: preamp }

            val m = FILTER.find(line) ?: continue
            val typeName = m.groupValues[1]
            val type = FilterType.fromAutoEqName(typeName) ?: continue
            val fc = m.groupValues[2].toDoubleOrNull() ?: continue
            val gain = m.groupValues[3].toDoubleOrNull() ?: 0.0
            val q = m.groupValues[4].toDoubleOrNull() ?: 1.0
            if (fc <= 0) continue
            bands += EqBand(type = type, frequencyHz = fc, gainDb = gain, q = q)
        }

        return ParametricEQ(preampDb = preamp, bands = bands)
    }

    /** Serialize back to AutoEQ text (used for export / sharing). */
    fun serialize(eq: ParametricEQ): String = buildString {
        appendLine("Preamp: ${"%.1f".format(eq.preampDb)} dB")
        eq.bands.forEachIndexed { i, b ->
            val typeName = when (b.type) {
                FilterType.PEAKING -> "PK"
                FilterType.LOW_SHELF -> "LSC"
                FilterType.HIGH_SHELF -> "HSC"
                FilterType.LOW_PASS -> "LP"
                FilterType.HIGH_PASS -> "HP"
                FilterType.BAND_PASS -> "BP"
            }
            appendLine(
                "Filter ${i + 1}: ON $typeName Fc ${b.frequencyHz.toInt()} Hz " +
                    "Gain ${"%.1f".format(b.gainDb)} dB Q ${"%.2f".format(b.q)}",
            )
        }
    }
}
