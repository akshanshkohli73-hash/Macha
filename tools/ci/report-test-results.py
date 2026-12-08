#!/usr/bin/env python3
"""Turns instrumented-test XML results into GitHub annotations (readable through the checks API).

Prints one notice per test case, an error per failing case or suite, and a summary. Exits 1 when no
test case ran or any case failed. Kept as a file (not inline YAML) so that the escaping is testable.
"""
import glob
import sys
import xml.etree.ElementTree as ET


def escape(text: str, limit: int = 1500) -> str:
    return text.strip().replace("%", "%25").replace("\r", "").replace("\n", "%0A")[:limit]


def failure_text(el) -> str:
    text = escape((el.get("message") or "") + "\n" + (el.text or ""))
    # An empty annotation is silently dropped by GitHub, which hid failures before. Always say something.
    return text or f"(no message in the report; failure type: {el.get('type', 'unknown')})"


# Stage 1 (fresh-install notification test) is copied aside by run-device-tests.sh, because stage 2
# overwrites the build results directory.
files = sorted(set(glob.glob("**/build/outputs/androidTest-results/**/*.xml", recursive=True))
               | set(glob.glob("first-install-results/*.xml")))
total = failed = skipped = 0
for path in files:
    root = ET.parse(path).getroot()
    suites = [root] if root.tag == "testsuite" else list(root.iter("testsuite"))
    for suite in suites:
        name = suite.get("name", "?")
        print(f"::notice title=Suite {name}::{suite.get('tests', '0')} tests, "
              f"{suite.get('failures', '0')} failures, {suite.get('errors', '0')} errors")
        for case in suite.iter("testcase"):
            total += 1
            label = f"{case.get('classname')}.{case.get('name')}"
            bad = case.find("failure")
            if bad is None:
                bad = case.find("error")
            if bad is not None:
                failed += 1
                print(f"::error title=FAILED {label}::{failure_text(bad)}")
            elif case.find("skipped") is not None:
                skipped += 1
                print(f"::notice title=SKIPPED {label}::not run on this device (assumption not met)")
            else:
                print(f"::notice title=PASSED {label}::{case.get('time', '?')}s")
        if int(suite.get("errors", 0)) or int(suite.get("failures", 0)):
            el = suite.find("failure")
            if el is None:
                el = suite.find("error")
            if el is not None:
                print(f"::error title=Suite {name}::{failure_text(el)}")

print(f"::notice title=Instrumented tests::executed {total} test cases ({skipped} skipped) in {len(files)} result file(s); failed {failed}")
if total == 0:
    print("::error title=Instrumented tests::no instrumented test cases were executed")
    sys.exit(1)
sys.exit(1 if failed else 0)
