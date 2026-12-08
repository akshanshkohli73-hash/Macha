package com.macha.core.playback

/**
 * Pure sleep-timer arithmetic. The service owns the actual scheduling (coroutine delay) and calls
 * [remainingMs] to report progress; keeping the math here makes it deterministic to test.
 */
class SleepTimer {
    private var endsAtMs: Long? = null

    val isActive: Boolean get() = endsAtMs != null

    fun start(durationMs: Long, nowMs: Long) {
        require(durationMs > 0) { "Sleep duration must be positive" }
        endsAtMs = nowMs + durationMs
    }

    fun cancel() {
        endsAtMs = null
    }

    /** Milliseconds left, or null when no timer is set. Never negative. */
    fun remainingMs(nowMs: Long): Long? = endsAtMs?.let { (it - nowMs).coerceAtLeast(0L) }

    /** True once the deadline has been reached. */
    fun isExpired(nowMs: Long): Boolean = endsAtMs?.let { nowMs >= it } ?: false

    companion object {
        /** Preset durations offered in the UI, in minutes. */
        val PRESET_MINUTES = listOf(5, 10, 15, 30, 45, 60)
    }
}
