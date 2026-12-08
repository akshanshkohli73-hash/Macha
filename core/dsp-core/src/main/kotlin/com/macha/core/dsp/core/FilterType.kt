package com.macha.core.dsp.core

/** Supported biquad filter topologies (Audio EQ Cookbook / RBJ). */
enum class FilterType {
    PEAKING,      // bell/peaking EQ
    LOW_SHELF,
    HIGH_SHELF,
    LOW_PASS,
    HIGH_PASS,
    BAND_PASS;

    companion object {
        fun fromAutoEqName(name: String): FilterType? = when (name.trim().uppercase()) {
            "PK", "PEAKING", "PEAK" -> PEAKING
            "LSC", "LHS", "LS", "LOWSHELF", "LOW_SHELF" -> LOW_SHELF
            "HSC", "HHS", "HS", "HIGHSHELF", "HIGH_SHELF" -> HIGH_SHELF
            "LP", "LOWPASS", "LOW_PASS" -> LOW_PASS
            "HP", "HIGHPASS", "HIGH_PASS" -> HIGH_PASS
            "BP", "BANDPASS", "BAND_PASS" -> BAND_PASS
            else -> null
        }
    }
}
