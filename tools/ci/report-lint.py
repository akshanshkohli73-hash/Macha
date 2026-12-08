#!/usr/bin/env python3
"""Summarises Android lint XML reports as annotations: counts per issue id and severity, and one
example location per issue id. Never fails the build by itself; the lint task decides that."""
import glob
import re
import xml.etree.ElementTree as ET
from collections import Counter, defaultdict

counts = Counter()
example = {}
for path in sorted(glob.glob("**/build/reports/lint-results-debug.xml", recursive=True)):
    module = re.sub(r"/build/.*", "", path)
    for issue in ET.parse(path).getroot().iter("issue"):
        key = (module, issue.get("id"), issue.get("severity"))
        counts[key] += 1
        if key not in example:
            loc = issue.find("location")
            where = f"{loc.get('file', '?')}:{loc.get('line', '?')}" if loc is not None else "?"
            example[key] = (issue.get("message") or "")[:160]
            example[key] = example[key] + " @ " + where

for (module, issue_id, severity), n in sorted(counts.items(), key=lambda kv: (-kv[1], kv[0])):
    text = example[(module, issue_id, severity)].replace("%", "%25").replace("\r", "").replace("\n", "%0A")
    print(f"::notice title=Lint {severity} {issue_id} ({module}) x{n}::{text}")
print(f"::notice title=Lint summary::{sum(counts.values())} issues across {len({k[0] for k in counts})} module(s)")

# When lint fails, publish the Gradle failure text too (the job log is not downloadable from outside).
try:
    log = open("gradle-lint.log", encoding="utf-8", errors="replace").read()
except OSError:
    log = ""
if "What went wrong" in log:
    block = log[log.index("What went wrong"):][:2500]
    payload = block.replace("%", "%25").replace("\r", "").replace("\n", "%0A")
    print(f"::error title=Lint Gradle failure::{payload}")
