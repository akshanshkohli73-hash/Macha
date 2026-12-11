#!/usr/bin/env python3
"""Aggregates repeated instrumented-test runs (D15) into one truthful summary.

Input: a directory with run-N/ subfolders (JUnit XML copied from each Gradle invocation) and a
gradle-exits.txt file with one "run N exit CODE" line per invocation.

Output: summary.txt in that directory, GitHub ::notice / ::error annotations, and a non-zero exit when
any run has a non-zero Gradle exit, any failed or errored test, or no test report at all.

Classification of each failing test:
  assertion      - the test's own assertion (AssertionError) failed: the behaviour under test is wrong
  infrastructure - the run died (DeadSystemException, instrumentation crash), or no report was written
  exception      - any other exception escaped the test (e.g. IllegalStateException, RemoteException)
"""
import glob
import os
import sys
import xml.etree.ElementTree as ET

INFRA_MARKERS = ("DeadSystemException", "Instrumentation run failed", "INSTRUMENTATION_FAILED",
                 "Process crashed", "system died", "OutOfMemoryError")


def classify(message: str) -> str:
    if any(m in message for m in INFRA_MARKERS):
        return "infrastructure"
    if "AssertionError" in message:
        return "assertion"
    return "exception"


def read_run(run_dir: str):
    """Returns (passed, failed, skipped, failures) or None when no XML report exists."""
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
                failures.append((name, classify(text), summary))
            else:
                passed += 1
    return passed, failed, skipped, failures


def main() -> int:
    root = sys.argv[1]
    api = sys.argv[2]
    runs = int(sys.argv[3])
    exits = {}
    exit_file = os.path.join(root, "gradle-exits.txt")
    if os.path.exists(exit_file):
        for line in open(exit_file):
            parts = line.split()
            if len(parts) == 4 and parts[0] == "run":
                exits[int(parts[1])] = int(parts[3])

    lines = [f"# D15 repeated playback, API {api}", "",
             "| run | gradle exit | passed | failed | skipped | failing test (kind: message) |",
             "|---|---|---|---|---|---|"]
    any_bad = False
    for i in range(1, runs + 1):
        run_dir = os.path.join(root, f"run-{i}")
        gexit = exits.get(i, -1)
        result = read_run(run_dir) if os.path.isdir(run_dir) else None
        if result is None:
            any_bad = True
            lines.append(f"| {i} | {gexit} | - | - | - | no test report (infrastructure) |")
            print(f"::error title=D15 run {i} (API {api})::no test report; gradle exit {gexit} (infrastructure)")
            continue
        passed, failed, skipped, failures = result
        names = "; ".join(f"{n} ({k}: {m})" for n, k, m in failures) or "none"
        lines.append(f"| {i} | {gexit} | {passed} | {failed} | {skipped} | {names} |")
        bad = gexit != 0 or failed > 0
        any_bad = any_bad or bad
        level = "error" if bad else "notice"
        print(f"::{level} title=D15 run {i} (API {api})::gradle exit {gexit}, passed {passed}, "
              f"failed {failed}, skipped {skipped}")
        for n, k, m in failures:
            print(f"::error title=D15 failure (API {api}, run {i}, {k})::{n}: {m}")
    verdict = "FAILED" if any_bad else "PASSED"
    lines += ["", f"Overall: {verdict}. A non-zero Gradle exit, a failed test, or a missing report makes it FAILED."]
    with open(os.path.join(root, "summary.txt"), "w") as f:
        f.write("\n".join(lines) + "\n")
    print("\n".join(lines))
    return 1 if any_bad else 0


if __name__ == "__main__":
    sys.exit(main())
