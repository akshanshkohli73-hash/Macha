package com.luna.app

import android.os.Build
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.uiautomator.UiDevice
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.test.core.app.ActivityScenario
import org.junit.Test
import org.junit.runner.RunWith

/**
 * D2 DIAGNOSTIC, not a pass/fail gate. It records what the emulator's navigation configuration is, and whether
 * each way of switching modes changes the bottom inset that the window really receives. The evidence files
 * (navdiag-api<N>-*.txt) are the input to the D2 root-cause write-up. NavigationInsetDeviceTest stays the gate.
 *
 * Ways tried, each recorded before and after a settle wait and after an activity recreate:
 *  1. settings put secure navigation_mode 0 / 2 (what NavigationInsetDeviceTest does)
 *  2. cmd overlay enable-exclusive of the navbar overlay that matches each mode
 */
@RunWith(AndroidJUnit4::class)
class NavModeDiagnosticTest {

    private val instrumentation = DeviceTestSupport.instrumentation
    private val device = UiDevice.getInstance(instrumentation)
    private val sdk = Build.VERSION.SDK_INT

    @Test
    fun recordNavigationModeEvidence() {
        val report = StringBuilder()
        fun sh(cmd: String): String = device.executeShellCommand(cmd).trim()
        fun line(label: String, value: String) { report.append(label).append(": ").append(value).append('\n') }

        line("sdk", sdk.toString())
        line("model", sh("getprop ro.product.model"))
        line("fingerprint", sh("getprop ro.build.fingerprint"))
        line("wm size", sh("wm size"))
        line("wm density", sh("wm density"))
        line("settings secure navigation_mode", sh("settings get secure navigation_mode"))
        line("navbar packages", sh("pm list packages | grep -i navbar | sort").ifEmpty { "(none)" })
        line("overlay list (navbar lines)", sh("cmd overlay list --user 0 | grep -i -A1 navbar").ifEmpty { "(none)" })
        line("overlay list error", sh("cmd overlay list 2>&1 | head -3").take(300))

        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            fun inset(): String {
                var out = ""
                scenario.onActivity { activity ->
                    val root = ViewCompat.getRootWindowInsets(activity.window.decorView)
                    val nav = root?.getInsets(WindowInsetsCompat.Type.navigationBars())
                    val gest = root?.getInsets(WindowInsetsCompat.Type.systemGestures())
                    val dec = activity.window.decorView
                    out = "navBars=${nav?.bottom} systemGestures=${gest?.bottom} decorHeight=${dec.height} " +
                        "rootInsetsNull=${root == null}"
                }
                return out
            }
            fun settle() {
                instrumentation.waitForIdleSync()
                Thread.sleep(8_000)
            }

            line("baseline inset", inset())
            // 1) setting only, the method used by NavigationInsetDeviceTest
            for (value in listOf("0", "2")) {
                sh("settings put secure navigation_mode $value")
                settle()
                line("setting=$value after 8s, no recreate", "navmode=${sh("settings get secure navigation_mode")} ${inset()}")
                scenario.recreate()
                settle()
                line("setting=$value after recreate", inset())
            }
            // 2) overlay switch
            val gestural = "com.android.internal.systemui.navbar.gestural"
            val threeButton = "com.android.internal.systemui.navbar.threebutton"
            for ((name, pkg) in listOf("overlay-gestural" to gestural, "overlay-threebutton" to threeButton)) {
                line("$name enable output", sh("cmd overlay enable-exclusive --user 0 $pkg 2>&1").take(300))
                settle()
                line("$name no recreate", inset())
                scenario.recreate()
                settle()
                line("$name after recreate", inset())
                line("$name overlay state", sh("cmd overlay list --user 0 | grep -i navbar").take(400))
            }
        }
        // Restore the original setting so later tests see the default configuration.
        sh("settings put secure navigation_mode 0")
        DeviceTestSupport.writeText("navdiag-api$sdk", report.toString())
    }
}
