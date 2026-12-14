#!/usr/bin/env python3
"""Print skipped tests (with reasons) and a total pass count from surefire XML reports."""
import glob
import os
import sys
import xml.etree.ElementTree as ET

report_dir = sys.argv[1] if len(sys.argv) > 1 else "target/surefire-reports"
total = failures = errors = skipped = 0
skips = []
for path in sorted(glob.glob(os.path.join(report_dir, "TEST-*.xml"))):
    root = ET.parse(path).getroot()
    for case in root.iter("testcase"):
        total += 1
        name = "%s.%s" % (case.get("classname"), case.get("name"))
        if case.find("failure") is not None:
            failures += 1
        elif case.find("error") is not None:
            errors += 1
        else:
            sk = case.find("skipped")
            if sk is not None:
                skipped += 1
                skips.append((name, sk.get("message") or "no reason given (@Ignore)"))
for name, reason in skips:
    print("SKIPPED: %s -- %s" % (name, reason))
passed = total - failures - errors - skipped
print("TOTAL: Tests run: %d, Passed: %d, Failures: %d, Errors: %d, Skipped: %d"
      % (total, passed, failures, errors, skipped))
sys.exit(1 if (failures or errors or total == 0) else 0)
