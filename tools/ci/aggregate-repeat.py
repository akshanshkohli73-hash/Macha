#!/usr/bin/env python3
"""Aggregates repeated instrumented-test runs (D15) into one truthful summary.

Input: a directory with run-N/ subfolders, each holding the JUnit XML of one Gradle invocation
(TEST-*.xml), the per-run logcat (logcat.txt, cleared before the run), and the raw Gradle log copy.
gradle-exits.txt has one "run N exit CODE" line per invocation.

Output: summary.txt, GitHub annotations, and exit 0 only when the verdict is PASSED.

Verdicts (per run, then overall: FAILED > ENVIRONMENTAL > PASSED):
  FAILED         - a confirmed Luna-side cause: a SystemUI fatal exception, an app (com.luna.*) crash or ANR,
                   a test assertion or exception that is not an environment marker, or a non-zero Gradle exit
                   with no environmental cause.
  ENVIRONMENTAL  - the run could not show Luna's behaviour: no JUnit report, no logcat, a DeadSystemException or
                   other infrastructure failure, or a test marked ENV_INFRA (focus held by the launcher or a system
                   package). Never counted as a pass.
  PASSED         - tests passed, no Luna-side cause. Launcher and other system ANRs are recorded, not failures.

Test failure kinds:
  assertion      - the test's own assertion (AssertionError) failed
  infrastructure - the run died (DeadSystemException, instrumentation crash)
  exception      - any other exception escaped the test
"""
import glob
import os
import re
import sys
import xml.etree.ElementTree as ET

INFRA_MARKERS = ("DeadSystemException", "Instrumentation run failed", "INSTRUMENTATION_FAILED",
                 "Process crashed", "system died", "OutOfMemoryError")
ENV_MARKER = "ENV_INFRA:"
SYSTEMUI = "com.android.systemui"
FATAL_RE = re.compile(r"FATAL EXCEPTION")
PROCESS_RE = re.compile(r"Process: ([\w.]+),")
ANR_RE = re.compile(r"ANR in ([\w.]+)")
SYSTEMUI_START_RE = re.compile(r"Start proc \d+:com\.android\.systemui/")
SYSTEMUI_KILLED_RE = re.compile(r"Process com\.android\.systemui has crashed too many times")


def classify(message: str) -> str:
    if any(m in message for m in INFRA_MARKERS):
        return "infrastructure"
    if "AssertionError" in message:
        return "assertion"
    return "exception"


def read_run(run_dir: str):
    """Returns (passed, failed, skipped, failures) or None when no XML report exists.

    failures: list of (test name, kind, summary, env_marked)."""
    files = sorted(glob.glob(os.path.join(run_dir, "*.xml")))
    if not files:
        return None
    passed = failed = skipped = 0
    failures = []
    for path in files:
        root = ET.parse(path).getroot()
        for case in root.iter("testcase"):
            name = f"{case.get('classname', '')}.{case.get('name', '')}".strip(".")
            bad = case.find("failure")
            if bad is None:
                bad = case.find("error")
            if case.find("skipped") is not None:
                skipped += 1
            elif bad is not None:
                failed += 1
                text = (bad.get("message") or "") + "\n" + (bad.get("type") or "") + "\n" + (bad.text or "")
                summary = (bad.get("message") or bad.get("type") or "").strip()
                if not summary:
                    # Some reports carry the failure only in the stack text; its first line is the message.
                    summary = next((ln.strip() for ln in (bad.text or "").splitlines() if ln.strip()), "")
                summary = summary[:300] or "no message in report"
                failures.append((name, classify(text), summary, ENV_MARKER in text))
            else:
                passed += 1
    return passed, failed, skipped, failures


def read_logcat(run_dir: str):
    """Returns None when logcat.txt is missing, else a dict of observed events."""
    path = os.path.join(run_dir, "logcat.txt")
    if not os.path.isfile(path):
        return None
    lines = open(path, errors="replace").read().splitlines()
    events = {"systemui_fatal": 0, "app_crash": [], "other_fatal": [], "launcher_anr": [],
              "app_anr": [], "other_anr": [], "systemui_starts": 0, "systemui_killed": 0}
    for i, line in enumerate(lines):
        if FATAL_RE.search(line):
            pkg = None
            for follow in lines[i + 1:i + 12]:
                m = PROCESS_RE.search(follow)
                if m:
                    pkg = m.group(1)
                    break
            if pkg == SYSTEMUI:
                events["systemui_fatal"] += 1
            elif pkg and pkg.startswith("com.luna."):
                events["app_crash"].append(pkg)
            else:
                events["other_fatal"].append(pkg or "unknown")
        m = ANR_RE.search(line)
        if m:
            pkg = m.group(1)
            if "launcher" in pkg:
                events["launcher_anr"].append(pkg)
            elif pkg.startswith("com.luna."):
                events["app_anr"].append(pkg)
            else:
                events["other_anr"].append(pkg)
        if SYSTEMUI_START_RE.search(line):
            events["systemui_starts"] += 1
        if SYSTEMUI_KILLED_RE.search(line):
            events["systemui_killed"] += 1
    return events


def judge(gexit, result, logcat):
    """Returns (status, luna_reasons, env_reasons)."""
    luna, env = [], []
    if result is None:
        env.append("no test report (infrastructure)")
    else:
        passed, failed, skipped, failures = result
        for name, kind, summary, env_marked in failures:
            if env_marked:
                env.append(f"{name} (environment: focus held outside Luna)")
            elif kind == "infrastructure":
                env.append(f"{name} (infrastructure: {summary})")
            else:
                luna.append(f"{name} ({kind}: {summary})")
    if logcat is None:
        env.append("logcat missing: SystemUI and app health cannot be verified")
    else:
        if logcat["systemui_fatal"]:
            luna.append(f"SystemUI fatal exception x{logcat['systemui_fatal']}")
        if logcat["systemui_killed"]:
            luna.append("SystemUI killed for repeated crashes")
        if logcat["app_crash"]:
            luna.append(f"app crash in {', '.join(sorted(set(logcat['app_crash'])))}")
        if logcat["app_anr"]:
            luna.append(f"app ANR in {', '.join(sorted(set(logcat['app_anr'])))}")
    if gexit != 0 and not luna and not env:
        luna.append(f"gradle exit {gexit} with no classified cause")
    if luna:
        return "FAILED", luna, env
    if env:
        return "ENVIRONMENTAL", luna, env
    return "PASSED", luna, env


def read_exits(root: str):
    exits = {}
    exit_file = os.path.join(root, "gradle-exits.txt")
    if os.path.exists(exit_file):
        for line in open(exit_file):
            parts = line.split()
            if len(parts) == 4 and parts[0] == "run":
                exits[int(parts[1])] = int(parts[3])
    return exits


def main() -> int:
    root = sys.argv[1]
    api = sys.argv[2]
    runs = int(sys.argv[3])
    exits = read_exits(root)

    lines = [f"# D15 repeated playback, API {api}", "",
             "| run | gradle exit | passed | failed | skipped | status | SystemUI fatal | SystemUI starts | "
             "app crash | launcher ANR | failing test or reason |",
             "|---|---|---|---|---|---|---|---|---|---|---|"]
    statuses = []
    for i in range(1, runs + 1):
        run_dir = os.path.join(root, f"run-{i}")
        gexit = exits.get(i, -1)
        result = read_run(run_dir) if os.path.isdir(run_dir) else None
        logcat = read_logcat(run_dir) if os.path.isdir(run_dir) else None
        status, luna, env = judge(gexit, result, logcat)
        statuses.append(status)
        if result is None:
            passed = failed = skipped = "-"
        else:
            passed, failed, skipped, _ = result
        if logcat is None:
            sf = sst = ac = la = "no log"
        else:
            sf = str(logcat["systemui_fatal"])
            sst = str(logcat["systemui_starts"])
            ac = str(len(logcat["app_crash"]))
            la = str(len(logcat["launcher_anr"]))
        reasons = "; ".join(luna + env) or "none"
        lines.append(f"| {i} | {gexit} | {passed} | {failed} | {skipped} | {status} | {sf} | {sst} | {ac} | {la} | {reasons} |")
        level = "notice" if status == "PASSED" else "error"
        print(f"::{level} title=D15 run {i} (API {api})::{status}; gradle exit {gexit}; passed {passed}, "
              f"failed {failed}, skipped {skipped}")
        for r in luna:
            print(f"::error title=D15 Luna failure (API {api}, run {i})::{r}")
        for r in env:
            print(f"::warning title=D15 environmental (API {api}, run {i})::{r}")
        if logcat is not None and logcat["launcher_anr"]:
            print(f"::notice title=D15 launcher ANR recorded (API {api}, run {i})::"
                  f"{', '.join(sorted(set(logcat['launcher_anr'])))} (not a Luna failure)")

    if "FAILED" in statuses:
        verdict = "FAILED"
    elif "ENVIRONMENTAL" in statuses:
        verdict = "ENVIRONMENTAL"
    else:
        verdict = "PASSED"
    lines += ["", f"Overall: {verdict}. FAILED = Luna-side cause (SystemUI fatal, app crash, test failure). "
              "ENVIRONMENTAL = the run could not show Luna's behaviour (missing report or log, "
              "infrastructure, or focus held outside Luna); it is never a pass. Launcher ANRs are recorded only."]
    with open(os.path.join(root, "summary.txt"), "w") as f:
        f.write("\n".join(lines) + "\n")
    print("\n".join(lines))
    return 0 if verdict == "PASSED" else 1


if __name__ == "__main__":
    sys.exit(main())
