package com.luna.core.playback

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlayHistoryTrackerTest {

    private val written = mutableListOf<PlayRecord>()
    private var clock = 1_000L
    private val tracker = PlayHistoryTracker(nowMs = { clock }, write = { written += it })

    @Test
    fun naturalEndWritesFullDurationAndCompleted() {
        tracker.begin("a", durationMs = 200_000)
        tracker.update(200_000)
        assertTrue(tracker.end("a", positionMs = 200_000, naturalEnd = true))
        assertEquals(listOf(PlayRecord("a", 1_000, 200_000, completed = true)), written)
    }

    @Test
    fun durationIsListenedTimeNotZero() {
        // Regression: history rows were always written with duration_ms = 0.
        tracker.begin("a", durationMs = 200_000)
        tracker.end("a", positionMs = 45_000, naturalEnd = false)
        assertEquals(45_000L, written.single().listenedMs)
    }

    @Test
    fun skipEarlyIsNotCompleted() {
        tracker.begin("a", durationMs = 200_000)
        tracker.end("a", positionMs = 3_000, naturalEnd = false)
        assertFalse(written.single().completed)
    }

    @Test
    fun stoppingWithinToleranceOfTheEndIsCompleted() {
        tracker.begin("a", durationMs = 200_000)
        tracker.end("a", positionMs = 199_500, naturalEnd = false)
        assertTrue(written.single().completed)
    }

    @Test
    fun listenedTimeIsClampedToTrackLength() {
        tracker.begin("a", durationMs = 10_000)
        tracker.end("a", positionMs = 12_345, naturalEnd = true)
        assertEquals(10_000L, written.single().listenedMs)
    }

    @Test
    fun unknownDurationRecordsPositionAndIsCompletedOnlyWhenNaturalEnd() {
        tracker.begin("a", durationMs = 0)
        tracker.end("a", positionMs = 30_000, naturalEnd = false)
        assertEquals(30_000L, written.single().listenedMs)
        assertFalse(written.single().completed)

        tracker.begin("b", durationMs = 0)
        tracker.end("b", positionMs = 30_000, naturalEnd = true)
        assertTrue(written.last().completed)
    }

    @Test
    fun startedAtIsTheBeginTime() {
        clock = 5_000
        tracker.begin("a", durationMs = 1_000)
        clock = 9_000
        tracker.end("a", positionMs = 1_000, naturalEnd = true)
        assertEquals(5_000L, written.single().startedAtMs)
    }

    @Test
    fun endForAnotherSongDoesNotCloseTheOpenPlay() {
        tracker.begin("a", durationMs = 1_000)
        assertFalse(tracker.end("b", positionMs = 500, naturalEnd = false))
        assertTrue(tracker.isOpen)
        assertTrue(written.isEmpty())
    }

    @Test
    fun beginWhileOpenIsIgnored() {
        tracker.begin("a", durationMs = 1_000)
        tracker.begin("b", durationMs = 2_000)
        tracker.endActive(naturalEnd = false, positionMs = 400)
        assertEquals("a", written.single().songId)
    }

    @Test
    fun endActiveUsesLastKnownPositionWhenNoneGiven() {
        tracker.begin("a", durationMs = 200_000)
        tracker.update(61_000)
        tracker.endActive(naturalEnd = false)
        assertEquals(61_000L, written.single().listenedMs)
    }

    @Test
    fun endWithoutOpenPlayWritesNothing() {
        assertFalse(tracker.endActive(naturalEnd = true))
        assertFalse(tracker.end("a", 0, naturalEnd = true))
        assertTrue(written.isEmpty())
    }

    @Test
    fun negativePositionsAreTreatedAsZero() {
        tracker.begin("a", durationMs = 1_000)
        tracker.end("a", positionMs = -50, naturalEnd = false)
        assertEquals(0L, written.single().listenedMs)
    }
}
