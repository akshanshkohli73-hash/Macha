/*
 * Adapted from Vivi's AppleMiniPlayer (vivizzz007/vivi-music, GPL-3.0):
 *   app/src/main/kotlin/com/music/vivi/ui/player/AppleMiniPlayer.kt
 * Original header, kept as published:
 *   vivimusic Project (C) 2026
 *   Licensed under GPL-3.0 | See git history for contributors
 *
 * Adaptation (Luna): the layout idea, a glass pill with a horizontal swipe that skips and a
 * spring-back offset, is kept. Luna changes: no Cast, Listen Together, crossfade or Vivi
 * preferences; state comes in as plain parameters from Luna playback; the swipe uses the drag
 * velocity; the glass is Luna's tiered LunaGlassSurface. Modifications: docs/SOURCE_MANIFEST.md.
 */
package com.luna.core.designsystem.components

import androidx.compose.animation.core.animate
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Job
import com.luna.core.designsystem.glass.GlassTier
import com.luna.core.designsystem.glass.LocalGlassTier
import com.luna.core.designsystem.glass.LunaGlassSurface
import com.luna.core.designsystem.theme.LocalLunaSpacing
import com.luna.core.designsystem.theme.LocalReduceMotion
import com.luna.core.designsystem.theme.LunaRadius
import kotlinx.coroutines.launch

/** Test tag on the mini player's root, so device tests can find and swipe it. */
const val LunaMiniPlayerTestTag: String = "luna-mini-player"

/** Height of the bar. The app adds outer margins around it. */
val LunaMiniPlayerHeight = 64.dp

/** Widest the bar gets on tablets and landscape. */
private val MaxBarWidth = 560.dp

/** Speed, in dp per second, at which a drag counts as a fling. */
private val FlingVelocityDp = 600f

/**
 * Glass mini player. Shows the current track and its progress, and offers play/pause and next.
 * A horizontal swipe skips to the previous or next track when there is one.
 *
 * Every value comes from the caller. Nothing here reads a player, so the component can run in
 * previews and tests without playback. Tapping the bar does nothing yet: the full-screen player
 * arrives in Milestone F, and no control is shown before its action exists.
 */
@Composable
fun LunaMiniPlayer(
    title: String,
    artist: String,
    artwork: Any?,
    isPlaying: Boolean,
    progress: Float,
    canSkipPrevious: Boolean,
    canSkipNext: Boolean,
    onPlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
    /** Opens Now Playing when the bar itself is tapped. Null leaves the bar non-tappable. */
    onOpen: (() -> Unit)? = null,
    tier: GlassTier = LocalGlassTier.current,
) {
    val spacing = LocalLunaSpacing.current
    val reduceMotion = LocalReduceMotion.current
    val scope = rememberCoroutineScope()
    val scheme = MaterialTheme.colorScheme
    val density = LocalDensity.current

    // The drag offset is plain state, changed synchronously by every drag delta. It used to be an
    // Animatable written from one coroutine launched per delta: those coroutines read the old offset
    // and wrote it back in an interleaved order, so about half of the drag was lost.
    var offsetPx by remember { mutableFloatStateOf(0f) }
    val settleJob = remember { mutableStateOf<Job?>(null) }
    var widthPx by remember { mutableFloatStateOf(0f) }
    val springBack = remember {
        spring<Float>(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow)
    }
    val flingPx = with(density) { FlingVelocityDp.dp.toPx() }

    val dragState = rememberDraggableState { delta ->
        // A new drag cancels any spring-back still running, so the two never fight over the offset.
        settleJob.value?.cancel()
        offsetPx += MiniPlayerSwipe.dampedStep(
            delta = delta,
            currentOffsetPx = offsetPx,
            canSkipNext = canSkipNext,
            canSkipPrevious = canSkipPrevious,
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .semantics {
                // Swipe is a gesture, so TalkBack users get the same two actions as named buttons.
                customActions = listOf(
                    CustomAccessibilityAction("Previous track") {
                        if (canSkipPrevious) onPrevious()
                        canSkipPrevious
                    },
                    CustomAccessibilityAction("Next track") {
                        if (canSkipNext) onNext()
                        canSkipNext
                    },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        LunaGlassSurface(
            shape = RoundedCornerShape(LunaRadius.Md),
            elevated = true,
            tier = tier,
            modifier = Modifier
                .widthIn(max = MaxBarWidth)
                .fillMaxWidth()
                .height(LunaMiniPlayerHeight)
                .onSizeChanged { widthPx = it.width.toFloat() }
                // Translation is a draw-time transform: the drag never relayouts the bar.
                .graphicsLayer { translationX = offsetPx }
                .draggable(
                    state = dragState,
                    orientation = Orientation.Horizontal,
                    onDragStopped = { velocity ->
                        val outcome = MiniPlayerSwipe.decide(
                            offsetPx = offsetPx,
                            velocityPxPerSecond = velocity,
                            widthPx = widthPx,
                            canSkipNext = canSkipNext,
                            canSkipPrevious = canSkipPrevious,
                            velocityThresholdPxPerSecond = flingPx,
                        )
                        when (outcome) {
                            SwipeOutcome.NEXT -> onNext()
                            SwipeOutcome.PREVIOUS -> onPrevious()
                            SwipeOutcome.NONE -> Unit
                        }
                        if (reduceMotion) {
                            offsetPx = 0f
                        } else {
                            settleJob.value = scope.launch {
                                animate(initialValue = offsetPx, targetValue = 0f, animationSpec = springBack) { value, _ ->
                                    offsetPx = value
                                }
                            }
                        }
                    },
                )
                .clickable(enabled = onOpen != null) { onOpen?.invoke() }
                .testTag(LunaMiniPlayerTestTag),
        ) {
            // Artwork-derived tint behind the content. Nothing is drawn while there is no artwork, so
            // the glass shows its plain tonal body.
            val tint = rememberArtworkTint(artwork)
            val accent = animatedTintColor(tint?.accent, scheme.surface)
            val base = animatedTintColor(tint?.base, scheme.surface)
            val layerAlpha = if (tint != null) ArtworkTintPolicy.layerAlpha(scheme.surface.luminance() < 0.5f) else 0f
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(accent, base)), alpha = layerAlpha),
            )

            // Progress runs along the top edge: a faint track, then the filled part.
            val fraction = progress.coerceIn(0f, 1f)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(scheme.onSurface.copy(alpha = 0.12f)),
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .height(2.dp)
                    .background(scheme.primary),
            )

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = spacing.s, end = spacing.xs, top = spacing.xs, bottom = spacing.xs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LunaArtwork(
                    model = artwork,
                    contentDescription = null,
                    size = 44.dp,
                    radius = LunaRadius.Sm,
                    fallbackIcon = Icons.Filled.MusicNote,
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = spacing.m),
                    verticalArrangement = Arrangement.Center,
                ) {
                    val titleModifier = if (reduceMotion) {
                        Modifier
                    } else {
                        // basicMarquee only scrolls when the title does not fit.
                        Modifier.basicMarquee(iterations = 1, initialDelayMillis = 3_000, velocity = 30.dp)
                    }
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = scheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = titleModifier,
                    )
                    Text(
                        text = artist,
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                IconButton(onClick = onPlayPause, modifier = Modifier.size(48.dp)) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        tint = scheme.onSurface,
                    )
                }
                IconButton(
                    onClick = onNext,
                    enabled = canSkipNext,
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.SkipNext,
                        contentDescription = "Next track",
                        tint = if (canSkipNext) scheme.onSurface else scheme.onSurface.copy(alpha = 0.38f),
                    )
                }
            }
        }
    }
}
