@file:OptIn(androidx.media3.common.util.UnstableApi::class)
package com.luna.core.playback

import androidx.media3.common.Player

/**
 * Decides whether a media item transition counts as a play.
 *
 * A play is counted only when the user asked for playback. Restoring a saved queue loads its items with
 * `playWhenReady = false`, and a repeat-one loop is the same play continuing, so neither counts. Kept
 * separate from the service so that the rule can be tested on the JVM.
 */
object PlayCountRule {
    fun shouldCount(transitionReason: Int, playWhenReady: Boolean): Boolean =
        playWhenReady && transitionReason != Player.MEDIA_ITEM_TRANSITION_REASON_REPEAT
}

/**
 * A track that was loaded without playing (a restored queue, or a load or skip while paused) is counted once,
 * on the first time the user starts it. Without this, pressing Play on a restored track never counted that play,
 * while the history log did record it.
 *
 * Rules (each play is counted at most once):
 *  - a transition that counts (see [PlayCountRule]) counts now and clears any pending track;
 *  - a paused transition (not counted) makes that track the pending one, replacing any earlier pending track;
 *  - repeat-one loops leave the pending track as it is;
 *  - when playback starts and the current track is the pending one, it is counted and cleared.
 */
class PendingPlayCount {
    private var pendingId: String? = null

    /** Returns the media id to count now, or null. */
    fun onTransition(mediaId: String, reason: Int, playWhenReady: Boolean): String? {
        if (PlayCountRule.shouldCount(reason, playWhenReady)) {
            pendingId = null
            return mediaId
        }
        if (reason != androidx.media3.common.Player.MEDIA_ITEM_TRANSITION_REASON_REPEAT) pendingId = mediaId
        return null
    }

    /** Called when playback starts; [currentId] is the current track. Returns the id to count now, or null. */
    fun onPlayStarted(currentId: String?): String? {
        val pending = pendingId ?: return null
        if (pending != currentId) return null
        pendingId = null
        return pending
    }

    val pending: String? get() = pendingId
}
