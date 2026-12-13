package com.luna.core.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PlaylistRulesTest {

    @Test
    fun blankNamesAreRejected() {
        assertNull(PlaylistName.normalize(""))
        assertNull(PlaylistName.normalize("   \t "))
    }

    @Test
    fun namesAreTrimmedAndCapped() {
        assertEquals("Road trip", PlaylistName.normalize("  Road trip  "))
        assertEquals(PlaylistName.MAX_LENGTH, PlaylistName.normalize("x".repeat(200))!!.length)
    }

    @Test
    fun moveReordersAndKeepsEveryItem() {
        assertEquals(listOf("b", "c", "a"), PlaylistOrdering.move(listOf("a", "b", "c"), 0, 2))
        assertEquals(listOf("c", "a", "b"), PlaylistOrdering.move(listOf("a", "b", "c"), 2, 0))
    }

    @Test
    fun invalidMovesChangeNothing() {
        assertNull(PlaylistOrdering.move(listOf("a", "b"), 0, 0))
        assertNull(PlaylistOrdering.move(listOf("a", "b"), -1, 1))
        assertNull(PlaylistOrdering.move(listOf("a", "b"), 0, 5))
    }

    @Test
    fun removeKeepsTheOthersInOrder() {
        assertEquals(listOf("a", "c"), PlaylistOrdering.remove(listOf("a", "b", "c"), "b"))
        assertEquals(listOf("a", "b"), PlaylistOrdering.remove(listOf("a", "b"), "z"))
    }

    @Test
    fun appendingADuplicateIsANoOp() {
        assertNull(PlaylistOrdering.append(listOf("a", "b"), "a"))
        assertEquals(listOf("a", "b", "c"), PlaylistOrdering.append(listOf("a", "b"), "c"))
    }
}
