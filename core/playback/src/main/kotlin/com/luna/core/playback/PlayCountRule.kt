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
