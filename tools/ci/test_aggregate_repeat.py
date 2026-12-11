#!/usr/bin/env python3
"""Tests for aggregate-repeat.py. Run with: python3 tools/ci/test_aggregate_repeat.py

Each case builds a fake evidence folder and checks the verdict. The failing cases must make the
aggregator exit 1, so a red result cannot be produced by accident or hidden by a green one.
"""
import os
import subprocess
import sys
import tempfile
import unittest

HERE = os.path.dirname(os.path.abspath(__file__))
AGG = os.path.join(HERE, "aggregate-repeat.py")

PASS_XML = """<?xml version="1.0"?><testsuite name="s" tests="2" failures="0" errors="0" skipped="0">
<testcase classname="com.luna.app.PlaybackDeviceTest" name="a"/>
<testcase classname="com.luna.app.PlaybackDeviceTest" name="b"/></testsuite>"""

ASSERT_XML = """<?xml version="1.0"?><testsuite name="s" tests="2" failures="1" errors="0" skipped="0">
<testcase classname="com.luna.app.PlaybackDeviceTest" name="a"/>
<testcase classname="com.luna.app.PlaybackDeviceTest" name="shade">
<failure message="shade must show a Previous button" type="java.lang.IllegalStateException">x</failure>
</testcase></testsuite>"""

ASSERT_ERR_XML = """<?xml version="1.0"?><testsuite name="s" tests="1" failures="1" errors="0" skipped="0">
<testcase classname="c" name="t"><failure message="java.lang.AssertionError: expected:&lt;1&gt; but was:&lt;0&gt;" type="java.lang.AssertionError">x</failure></testcase></testsuite>"""

INFRA_XML = """<?xml version="1.0"?><testsuite name="s" tests="1" failures="1" errors="0" skipped="0">
<testcase classname="c" name="t"><failure message="DeadSystemException: The system died" type="x">x</failure></testcase></testsuite>"""

EMPTY_MSG_XML = """<?xml version="1.0"?><testsuite name="s" tests="1" failures="1" errors="0" skipped="0">
<testcase classname="com.luna.app.PlaybackDeviceTest" name="shade"><failure message="" type="">java.lang.AssertionError: Timed out after 15000ms waiting for: queue moves back to track one from shade
at com.luna.app.PlaybackDeviceTest.waitFor(PlaybackDeviceTest.kt:412)</failure></testcase></testsuite>"""

SKIP_XML = """<?xml version="1.0"?><testsuite name="s" tests="2" failures="0" errors="0" skipped="1">
<testcase classname="c" name="a"/><testcase classname="c" name="b"><skipped/></testcase></testsuite>"""


CLEAN_LOG = """12-08 17:00:00.000   500   500 I ActivityManager: Start proc 2000:com.android.systemui/1000 for service
12-08 17:00:01.000   600   600 I ActivityManager: Displayed com.luna.app.test/com.luna.app.MainActivity
"""

SYSTEMUI_FATAL_LOG = """12-08 17:16:40.100  1500  1500 E AndroidRuntime: FATAL EXCEPTION: main
12-08 17:16:40.100  1500  1500 E AndroidRuntime: Process: com.android.systemui, PID: 1500
12-08 17:16:40.101  1500  1500 E AndroidRuntime: java.lang.IllegalStateException: sbn.notification.smallIcon.loadDrawable(context) must not be null
12-08 17:19:34.000   500   500 W ActivityManager: Process com.android.systemui has crashed too many times: killing!
"""

APP_CRASH_LOG = """12-08 17:30:00.100  2100  2100 E AndroidRuntime: FATAL EXCEPTION: main
12-08 17:30:00.100  2100  2100 E AndroidRuntime: Process: com.luna.app.test, PID: 2100
12-08 17:30:00.101  2100  2100 E AndroidRuntime: java.lang.NullPointerException: playlist is null
"""

LAUNCHER_ANR_LOG = """12-08 17:20:00.000   900   900 E ActivityManager: ANR in com.google.android.apps.nexuslauncher (com.google.android.apps.nexuslauncher/.Launcher)
"""

ENV_FOCUS_XML = """<?xml version="1.0"?><testsuite name="s" tests="1" failures="1" errors="0" skipped="0">
<testcase classname="com.luna.app.NotificationPermissionTest" name="libraryRequestsNotificationPermissionWhenMissing"><failure message="ENV_INFRA: before permission dialog: expected focus in [com.luna.app.test] but focused window is Focus(packageName=com.google.android.apps.nexuslauncher)" type="java.lang.AssertionError">x</failure></testcase></testsuite>"""


def build(root, runs):
    """runs: list of (xml or None, gradle_exit[, logcat]). logcat defaults to CLEAN_LOG; None means no logcat file."""
    os.makedirs(root, exist_ok=True)
    with open(os.path.join(root, "gradle-exits.txt"), "w") as f:
        for i, run in enumerate(runs, 1):
            f.write(f"run {i} exit {run[1]}\n")
    for i, run in enumerate(runs, 1):
        xml = run[0]
        logcat = run[2] if len(run) > 2 else CLEAN_LOG
        d = os.path.join(root, f"run-{i}")
        os.makedirs(d, exist_ok=True)
        if xml is not None:
            with open(os.path.join(d, "TEST-x.xml"), "w") as f:
                f.write(xml)
        if logcat is not None:
            with open(os.path.join(d, "logcat.txt"), "w") as f:
                f.write(logcat)


def verdict(runs):
    with tempfile.TemporaryDirectory() as tmp:
        root = os.path.join(tmp, "repeat")
        build(root, runs)
        proc = subprocess.run([sys.executable, AGG, root, "29", str(len(runs))], capture_output=True, text=True)
        with open(os.path.join(root, "summary.txt")) as f:
            summary = f.read()
        return proc.returncode, proc.stdout, summary


class AggregateTests(unittest.TestCase):
    def test_all_pass_is_green(self):
        code, out, _ = verdict([(PASS_XML, 0)] * 5)
        self.assertEqual(0, code, out)
        self.assertIn("Overall: PASSED", out)

    def test_assertion_failure_turns_red_and_is_named(self):
        code, out, summary = verdict([(PASS_XML, 0), (ASSERT_XML, 1)])
        self.assertEqual(1, code)
        self.assertIn("shade", summary)
        self.assertIn("(exception: shade must show a Previous button)", summary)
        self.assertIn("Overall: FAILED", summary)

    def test_gradle_nonzero_with_passing_xml_still_red(self):
        code, _, summary = verdict([(PASS_XML, 0), (PASS_XML, 1)])
        self.assertEqual(1, code)
        self.assertIn("| 2 | 1 |", summary)

    def test_missing_report_is_red_and_called_infrastructure(self):
        code, out, summary = verdict([(PASS_XML, 0), (None, 1)])
        self.assertEqual(1, code)
        self.assertIn("infrastructure", summary)

    def test_exception_kind_for_non_assertion_failure(self):
        code, _, summary = verdict([(ASSERT_XML, 1)])
        self.assertEqual(1, code)
        self.assertIn("exception", summary)

    def test_assertion_error_text_is_classified_assertion(self):
        code, _, summary = verdict([(ASSERT_ERR_XML, 1)])
        self.assertEqual(1, code)
        self.assertIn("(assertion:", summary)

    def test_dead_system_is_infrastructure(self):
        code, _, summary = verdict([(INFRA_XML, 1)])
        self.assertEqual(1, code)
        self.assertIn("(infrastructure:", summary)

    def test_empty_message_uses_first_stack_line(self):
        code, _, summary = verdict([(EMPTY_MSG_XML, 1)])
        self.assertEqual(1, code)
        self.assertIn("Timed out after 15000ms waiting for: queue moves back", summary)
        self.assertNotIn("(exception: )", summary)

    def test_skipped_counted_but_not_red(self):
        code, _, summary = verdict([(SKIP_XML, 0)])
        self.assertEqual(0, code)
        self.assertIn("| 1 | 0 | 1 | 0 | 1 |", summary)


    def test_clean_run_with_clean_logcat_passes(self):
        code, out, summary = verdict([(PASS_XML, 0, CLEAN_LOG)] * 2)
        self.assertEqual(0, code, out)
        self.assertIn("Overall: PASSED", summary)

    def test_systemui_fatal_fails_even_when_tests_pass(self):
        code, out, summary = verdict([(PASS_XML, 0, SYSTEMUI_FATAL_LOG)])
        self.assertEqual(1, code, out)
        self.assertIn("SystemUI fatal exception x1", summary)
        self.assertIn("SystemUI killed for repeated crashes", summary)
        self.assertIn("Overall: FAILED", summary)

    def test_app_crash_is_a_luna_failure(self):
        code, out, summary = verdict([(PASS_XML, 0, APP_CRASH_LOG)])
        self.assertEqual(1, code, out)
        self.assertIn("app crash in com.luna.app.test", summary)
        self.assertIn("Overall: FAILED", summary)

    def test_launcher_anr_is_recorded_not_a_luna_failure(self):
        code, out, summary = verdict([(PASS_XML, 0, LAUNCHER_ANR_LOG)])
        self.assertEqual(0, code, out)
        self.assertIn("launcher ANR recorded", out)
        self.assertIn("Overall: PASSED", summary)

    def test_missing_logcat_is_environmental_not_a_pass(self):
        code, out, summary = verdict([(PASS_XML, 0, None)])
        self.assertEqual(1, code, out)
        self.assertIn("logcat missing", summary)
        self.assertIn("Overall: ENVIRONMENTAL", summary)

    def test_focus_held_outside_luna_is_environmental(self):
        code, out, summary = verdict([(ENV_FOCUS_XML, 1, CLEAN_LOG)])
        self.assertEqual(1, code, out)
        self.assertIn("environment: focus held outside Luna", summary)
        self.assertIn("Overall: ENVIRONMENTAL", summary)

    def test_fatal_outranks_environmental(self):
        code, _, summary = verdict([(None, 1, SYSTEMUI_FATAL_LOG)])
        self.assertEqual(1, code)
        self.assertIn("Overall: FAILED", summary)

    def test_non_zero_gradle_exit_without_cause_is_failed(self):
        code, _, summary = verdict([(PASS_XML, 3, CLEAN_LOG)])
        self.assertEqual(1, code)
        self.assertIn("gradle exit 3 with no classified cause", summary)
        self.assertIn("Overall: FAILED", summary)


if __name__ == "__main__":
    unittest.main(verbosity=2)
