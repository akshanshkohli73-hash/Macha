package com.luna.core.playback

/**
 * Decides whether the saved speed is applied when the service starts. The saved speed is applied only if the user
 * has not chosen a speed in this run, so a late restore cannot overwrite a choice. Kept pure for JVM tests.
 */
object SpeedRestoreRule {
    /** The clamped speed to apply, or null when nothing should be applied. */
    fun speedToApply(saved: Float?, userChoseSpeed: Boolean): Float? {
        if (userChoseSpeed || saved == null) return null
        return PlaybackConnection.playbackParametersFor(saved).speed
    }
}
