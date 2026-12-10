package com.luna.core.designsystem.glass

import org.junit.Assert.assertEquals
import org.junit.Test

class GlassTierPolicyTest {

    @Test
    fun `blur needs API 31`() {
        assertEquals(31, GlassTierPolicy.BLUR_MIN_SDK)
        assertEquals(GlassTier.TONAL, GlassTierPolicy.tierFor(30, reduceTransparency = false))
        assertEquals(GlassTier.BLUR, GlassTierPolicy.tierFor(31, reduceTransparency = false))
        assertEquals(GlassTier.BLUR, GlassTierPolicy.tierFor(34, reduceTransparency = false))
    }

    @Test
    fun `Android 10 (API 29) uses the tonal fallback, not blur`() {
        assertEquals(GlassTier.TONAL, GlassTierPolicy.tierFor(29, reduceTransparency = false))
    }

    @Test
    fun `reduce transparency wins on every API level`() {
        for (sdk in listOf(24, 29, 31, 35)) {
            assertEquals(GlassTier.OPAQUE, GlassTierPolicy.tierFor(sdk, reduceTransparency = true))
        }
    }
}
