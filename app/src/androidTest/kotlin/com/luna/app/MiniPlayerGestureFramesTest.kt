package com.luna.app

import android.os.Build
import android.os.SystemClock
import android.view.MotionEvent
import android.view.View
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.luna.core.designsystem.components.LunaMiniPlayer
import com.luna.core.designsystem.components.LunaMiniPlayerTestTag
import com.luna.core.designsystem.glass.GlassTierPolicy
import com.luna.core.designsystem.glass.LocalGlassTier
import com.luna.core.designsystem.glass.LocalHazeState
import com.luna.core.designsystem.theme.LunaTheme
import com.luna.core.designsystem.theme.LunaThemeConfig
import dev.chrisbanes.haze.HazeState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.Semaphore
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

/**
 * Swipe evidence for the mini player, with a real gesture and independent frame capture.
 *
 * The gesture is injected from a worker thread with Instrumentation.sendPointerSync, so the test
 * thread stays free to capture the screen. At each stage the worker waits until the test thread has
 * captured that frame, then continues. Stages are condition-based: the test waits until the bar has
 * really moved (or returned) before it captures, with a 5 s bound. No fixed sleep decides a frame.
 *
 * Each stage also writes its bar position (boundsInRoot) and two back-to-back frame hashes to a text
 * file. If the hashes match while the bar has moved, the capture is stale. If they differ and the bar
 * has not moved, the render is the problem. Both outcomes are then visible in the evidence.
 *
 * Playback is not involved here; the real playback path is covered by MiniPlayerDeviceTest.
 */
@RunWith(AndroidJUnit4::class)
class MiniPlayerGestureFramesTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private val instrumentation = DeviceTestSupport.instrumentation
    private val tier = GlassTierPolicy.tierFor(Build.VERSION.SDK_INT, reduceTransparency = false)
    private val nextCalls = AtomicInteger(0)
    private val previousCalls = AtomicInteger(0)

    /** Written in finally, so a failing run still leaves its per-step timeline in the evidence. */
    private val log = mutableListOf<String>()

    @Test
    fun swipeFrames() {
        try {
            swipeFramesBody()
        } finally {
            DeviceTestSupport.writeText("swipe-api${Build.VERSION.SDK_INT}-timeline", log.joinToString("\n", postfix = "\n"))
        }
    }

    private fun swipeFramesBody() {
        val hazeState = HazeState()
        val sdk = Build.VERSION.SDK_INT
        rule.setContent {
            LunaTheme(config = LunaThemeConfig(darkTheme = true, useDynamicColor = false)) {
                CompositionLocalProvider(LocalGlassTier provides tier, LocalHazeState provides hazeState) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background),
                    ) {
                        // The haze source and the glass bar must be siblings: Haze rejects a
                        // hazeChild that is a descendant of a haze source.
                        SceneBands(hazeState)
                        LunaMiniPlayer(
                            title = "Swipe test track",
                            artist = "Luna",
                            artwork = DeviceTestSupport.testArtworkUri(),
                            isPlaying = true,
                            progress = 0.4f,
                            canSkipPrevious = true,
                            canSkipNext = true,
                            onPlayPause = {},
                            onPrevious = { previousCalls.incrementAndGet() },
                            onNext = { nextCalls.incrementAndGet() },
                            tier = tier,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(12.dp),
                        )
                    }
                }
            }
        }
        rule.waitForIdle()
        // Artwork tint decode and cross-fade: wait for the real tint to be applied, bounded.
        Thread.sleep(900L)
        rule.waitForIdle()

        val rest = barBounds()
        DeviceTestSupport.screenshot("swipe-api$sdk-1-rest")
        log += "rest left=${rest.left} width=${rest.width} hash=${DeviceTestSupport.captureHash()}"

        // Leftward drag: the bar moves left and one next is requested.
        runSwipe(
            direction = -1,
            restLeft = rest.left,
            width = rest.width,
            names = listOf("begin" to "swipe-api$sdk-2-begin", "held" to "swipe-api$sdk-3-drag-held", "release" to "swipe-api$sdk-4-release"),
            settledName = "swipe-api$sdk-5-settled",
            log = log,
        )
        assertEquals("a leftward drag past the threshold must commit exactly one next", 1, nextCalls.get())
        assertEquals("a leftward drag must not request previous", 0, previousCalls.get())

        // Rightward drag from rest: the bar moves right and one previous is requested.
        runSwipe(
            direction = +1,
            restLeft = rest.left,
            width = rest.width,
            names = listOf("held" to "swipe-api$sdk-6-right-held"),
            settledName = "swipe-api$sdk-7-right-settled",
            log = log,
        )
        assertEquals("the rightward drag must commit exactly one previous", 1, previousCalls.get())
        assertEquals("the rightward drag must not add a next", 1, nextCalls.get())

    }

    /**
     * One gesture: down, drag to the "begin" stage (about 8%), drag to the "held" stage (about 45%),
     * release. Each named stage is captured by the test thread, which also asserts the bar moved.
     */
    private fun runSwipe(
        direction: Int,
        restLeft: Float,
        width: Float,
        names: List<Pair<String, String>>,
        settledName: String,
        log: MutableList<String>,
    ) {
        // Injected input goes to the focused window. Confirm the focus is this test's activity before the
        // gesture; otherwise the swipe would be rejected by another owner and the failure would look like a Luna bug.
        FocusGuard.requireFocus(
            DeviceTestSupport.instrumentation.uiAutomation,
            "before swipe gesture",
            setOf(DeviceTestSupport.context.packageName, DeviceTestSupport.instrumentation.context.packageName),
        )
        val origin = IntArray(2)
        rule.activity.findViewById<View>(android.R.id.content).getLocationOnScreen(origin)
        val centre = barBounds()
        val x0 = origin[0] + centre.left + centre.width / 2f
        val y = origin[1] + centre.top + centre.height / 2f

        val stages = LinkedBlockingQueue<String>()
        val captured = Semaphore(0)
        val workerError = java.util.concurrent.atomic.AtomicReference<Throwable?>(null)
        val worker = Thread {
          try {
            val downTime = SystemClock.uptimeMillis()
            fun send(action: Int, x: Float) {
                val e = MotionEvent.obtain(downTime, SystemClock.uptimeMillis(), action, x, y, 0)
                instrumentation.sendPointerSync(e)
                e.recycle()
            }
            fun glide(from: Float, to: Float, steps: Int, probe: String) {
                for (i in 1..steps) {
                    val fingerX = from + (to - from) * i / steps
                    send(MotionEvent.ACTION_MOVE, fingerX)
                    Thread.sleep(16L) // input pacing between MOVE events
                    // Probe stage: records the finger and bar position for every MOVE, without a screenshot.
                    stages.put("$probe$i fingerPx=${fingerX - x0}")
                    captured.acquire()
                }
            }
            fun stage(name: String) {
                stages.put(name)
                captured.acquire()
            }
            send(MotionEvent.ACTION_DOWN, x0)
            glide(x0, x0 + direction * 0.08f * width, 8, probe = "begin-step")
            stage("begin")
            // The finger keeps going to 70% of the bar's width. Measured on the emulator, the bar follows only
            // part of the finger (see the probe lines), so 45% of the finger did not reach the 25% bar threshold.
            // The held stage is still judged on the bar: it must be past the production threshold.
            glide(x0 + direction * 0.08f * width, x0 + direction * 0.70f * width, 28, probe = "held-step")
            stage("held")
            send(MotionEvent.ACTION_UP, x0 + direction * 0.70f * width)
            stage("release")
            stages.put("end")
          } catch (t: Throwable) {
            // An exception on a worker thread would kill the whole instrumentation process, so the failure is
            // handed to the test thread and reported as this test's failure.
            workerError.set(t)
            stages.put("worker-failed")
          }
        }
        worker.start()

        val nameFor = names.toMap()
        while (true) {
            val stage = stages.poll(30, TimeUnit.SECONDS) ?: error("gesture stalled")
            if (stage == "end") break
            if (stage == "worker-failed") {
                throw AssertionError("gesture worker failed (injected input was rejected): ${workerError.get()}", workerError.get())
            }
            if (stage.contains(" fingerPx=")) {
                // Probe: capture the state without the threshold assertions below.
                val bounds = barBounds()
                log += "probe $stage barMoved=${(bounds.left - restLeft) * direction}"
                captured.release()
                continue
            }
            when (stage) {
                // Touch slop is consumed before the bar follows, so the first stage needs only a small move.
                "begin" -> requireMoved(restLeft, direction, 0.02f * width, stage)
                "held" -> requireMoved(restLeft, direction, 0.25f * width, stage)
                "release" -> Unit // capture during the spring: the bar may still be moving
            }
            if (stage == "held") {
                // Settle probe: the same finger position, read again after the frames have drawn. If the bar
                // catches up, the earlier read was stale. If it does not, the drag itself is short.
                Thread.sleep(600L)
                rule.waitForIdle()
                log += "settle-held barMoved=${(barBounds().left - restLeft) * direction}"
            }
            val bounds = barBounds()
            val first = DeviceTestSupport.captureHash()
            val second = DeviceTestSupport.captureHash()
            val name = nameFor[stage]
            if (name != null) DeviceTestSupport.screenshot(name)
            log += "$stage left=${bounds.left} moved=${(bounds.left - restLeft) * direction} " +
                "hash1=$first hash2=$second frame=$name"
            captured.release()
        }
        worker.join(10_000)

        // Settled: the bar returns to its rest position. Bounded wait on the real position.
        waitMoved(restLeft, direction, 1f, expectMoved = false)
        val settled = barBounds()
        DeviceTestSupport.screenshot(settledName)
        log += "settled left=${settled.left} returnedToRest=${kotlin.math.abs(settled.left - restLeft) <= 2f}"
        assertTrue(
            "the bar should return to rest (rest=$restLeft, settled=${settled.left})",
            kotlin.math.abs(settled.left - restLeft) <= 2f,
        )
    }

    /** Fails the test unless the bar has really moved [minPx] in [direction] within the bound. */
    private fun requireMoved(restLeft: Float, direction: Int, minPx: Float, stage: String) {
        waitMoved(restLeft, direction, minPx, expectMoved = true)
        val moved = (barBounds().left - restLeft) * direction
        assertTrue("bar did not move at stage '$stage' (moved=$moved px, needed $minPx px)", moved >= minPx)
    }

    /**
     * Waits (bounded) until the bar has moved at least [minPx] in the swipe direction, or, when
     * [expectMoved] is false, until it is back at rest.
     */
    private fun waitMoved(restLeft: Float, direction: Int, minPx: Float, expectMoved: Boolean) {
        val deadline = System.currentTimeMillis() + 5_000L
        while (System.currentTimeMillis() < deadline) {
            val moved = (barBounds().left - restLeft) * direction
            val done = if (expectMoved) moved >= minPx else kotlin.math.abs(barBounds().left - restLeft) <= 2f
            if (done) return
            Thread.sleep(16L)
        }
    }

    private fun barBounds() = rule.onNodeWithTag(LunaMiniPlayerTestTag).fetchSemanticsNode().boundsInRoot
}
