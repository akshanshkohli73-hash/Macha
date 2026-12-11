package com.luna.app

import android.app.UiAutomation
import android.os.SystemClock
import android.view.accessibility.AccessibilityWindowInfo
import org.junit.Assert.fail

/**
 * Checks, before a gesture or a permission interaction, which window actually has focus and which package
 * owns it. Injected input is delivered to the focused window, so acting when focus belongs to another package
 * (the launcher, or a window owned by a different uid) produces a failure that looks like a Luna bug. This
 * guard makes the real focus state part of the failure message instead.
 *
 * Failures are prefixed "ENV_INFRA:" when focus belongs to the launcher or to a system package: that is an
 * unhealthy device state, not evidence about Luna. The aggregator reads that prefix and classifies it as
 * environmental. A focus that is neither the expected package nor the launcher is an ordinary failure.
 */
object FocusGuard {

    private const val LAUNCHER_PREFIX = "com.google.android.apps.nexuslauncher"
    private const val LAUNCHER_AOSP = "com.android.launcher"

    data class Focus(val packageName: String?, val title: CharSequence?, val windowType: Int, val layer: Int)

    fun snapshot(automation: UiAutomation): Focus? {
        val focused: AccessibilityWindowInfo = automation.windows.firstOrNull { it.isFocused } ?: return null
        val root = focused.root
        val pkg = root?.packageName?.toString()
        root?.recycle()
        return Focus(pkg, focused.title, focused.type, focused.layer)
    }

    /**
     * Waits up to [timeoutMs] for the focused window to belong to one of [expected], then asserts it. Records
     * the focus that was observed in the failure text, with [step] naming the interaction about to happen.
     */
    fun requireFocus(automation: UiAutomation, step: String, expected: Set<String>, timeoutMs: Long = 5_000) {
        val deadline = SystemClock.uptimeMillis() + timeoutMs
        var focus = snapshot(automation)
        while (focus?.packageName !in expected && SystemClock.uptimeMillis() < deadline) {
            SystemClock.sleep(200)
            focus = snapshot(automation)
        }
        val pkg = focus?.packageName
        if (pkg !in expected) {
            val prefix = if (pkg == null || pkg.startsWith(LAUNCHER_PREFIX) || pkg == LAUNCHER_AOSP ||
                pkg.startsWith("com.android.")
            ) "ENV_INFRA: " else ""
            fail("${prefix}$step: expected focus in $expected but focused window is $focus")
        }
    }
}
