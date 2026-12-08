package com.macha.core.data.local

import org.junit.Assert.assertEquals
import org.junit.Test

class ConvertersTest {

    @Test
    fun `string list round trips preserving order`() {
        val original = listOf("b", "a", "c", "a")
        val encoded = Converters.fromStringList(original)
        assertEquals(original, Converters.toStringList(encoded))
    }

    @Test
    fun `empty list round trips to empty list`() {
        assertEquals(emptyList<String>(), Converters.toStringList(Converters.fromStringList(emptyList())))
    }
}
