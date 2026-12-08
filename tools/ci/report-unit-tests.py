#!/usr/bin/env python3
"""Publishes JVM unit-test counts per module as GitHub annotations and fails when none ran or any failed."""
import glob
import re
import sys
import xml.etree.ElementTree as ET
from collections import defaultdict

per_module = defaultdict(lambda: [0, 0, 0, 0])  # tests, failures, errors, skipped
for path in glob.glob("**/build/test-results/**/TEST-*.xml", recursive=True):
    module = re.sub(r"/build/.*", "", path)
    root = ET.parse(path).getroot()
    for suite in ([root] if root.tag == "testsuite" else root.iter("testsuite")):
        counts = per_module[module]
        counts[0] += int(suite.get("tests", 0))
        counts[1] += int(suite.get("failures", 0))
        counts[2] += int(suite.get("errors", 0))
        counts[3] += int(suite.get("skipped", 0))
        for case in suite.iter("testcase"):
            for kind in ("failure", "error"):
                el = case.find(kind)
                if el is not None:
                    msg = ((el.get("message") or "") + " " + (el.text or "")).strip()[:300]
                    msg = msg.replace("%", "%25").replace("\r", "").replace("\n", "%0A")
                    print(f"::error title=FAILED {module} {case.get('classname')}.{case.get('name')}::{msg}")

total = [0, 0, 0, 0]
for module in sorted(per_module):
    t, f, e, s = per_module[module]
    print(f"::notice title=Unit tests {module}::{t} tests, {f} failures, {e} errors, {s} skipped")
    total = [a + b for a, b in zip(total, per_module[module])]
print(f"::notice title=Unit tests total::{total[0]} tests, {total[1]} failures, {total[2]} errors, {total[3]} skipped in {len(per_module)} module(s)")
sys.exit(1 if total[0] == 0 or total[1] or total[2] else 0)
