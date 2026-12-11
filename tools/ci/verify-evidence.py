#!/usr/bin/env python3
"""Checks the device-test screenshots before they are published.

Usage: verify-evidence.py <api-level> <evidence-dir>

Fails (exit 1) when a required screenshot is missing, is not a valid PNG, is below normal
device resolution, or is byte-identical to another required screenshot. The last check catches a
run where every capture shows the same screen, for example the launcher instead of the app.
"""
import hashlib
import os
import struct
import sys

PNG_SIGNATURE = b"\x89PNG\r\n\x1a\n"
MIN_WIDTH, MIN_HEIGHT = 720, 1280


def required_names(api):
    tier = "tonal" if api < 31 else "blur"
    n = api
    return [
        f"miniplayer-api{n}-01-playing",
        f"miniplayer-api{n}-02-after-next",
        f"notification-api{n}",
        f"appinfo-api{n}",
        f"glass-{tier}-dark-api{n}",
        f"glass-{tier}-light-api{n}",
        f"glass-opaque-dark-api{n}",
        f"mini-artwork-{tier}-dark-api{n}",
        f"swipe-api{n}-1-rest",
        f"swipe-api{n}-2-begin",
        f"swipe-api{n}-3-drag-held",
        f"swipe-api{n}-4-release",
        f"swipe-api{n}-5-settled",
        f"swipe-api{n}-6-right-held",
        f"swipe-api{n}-7-right-settled",
        f"nav-api{n}-threebutton-footer",
        f"nav-api{n}-gesture-footer",
    ]


def png_size(path):
    with open(path, "rb") as f:
        head = f.read(24)
    if len(head) < 24 or head[:8] != PNG_SIGNATURE or head[12:16] != b"IHDR":
        return None
    return struct.unpack(">II", head[16:24])


def main():
    api = int(sys.argv[1])
    root = sys.argv[2]
    problems = []
    digests = {}
    for name in required_names(api):
        path = os.path.join(root, name + ".png")
        if not os.path.isfile(path):
            problems.append(f"MISSING {name}.png")
            continue
        size = png_size(path)
        if size is None:
            problems.append(f"NOT A PNG {name}.png")
            continue
        w, h = size
        if w < MIN_WIDTH or h < MIN_HEIGHT:
            problems.append(f"TOO SMALL {name}.png {w}x{h}")
        with open(path, "rb") as f:
            digest = hashlib.sha256(f.read()).hexdigest()
        # A settled frame may legitimately match the rest frame (the bar has returned), so settled
        # frames are not compared. Every other required frame must differ from every other.
        # The release frame is captured as the spring returns the bar, so it may match the rest frame too
        # (the swipe test records it as "may still be moving"; it is not asserted as distinct).
        if name.endswith("-settled") or name.endswith("-release"):
            print(f"ok  {name}.png  {w}x{h}  sha256={digest[:12]}  (settled/release: not compared)")
            continue
        if digest in digests:
            problems.append(f"DUPLICATE {name}.png is identical to {digests[digest]}.png")
        else:
            digests[digest] = name
        print(f"ok  {name}.png  {w}x{h}  sha256={digest[:12]}")
    if problems:
        print(f"\nEvidence check FAILED for API {api}:")
        for p in problems:
            print("  " + p)
        sys.exit(1)
    print(f"\nEvidence check passed for API {api}: {len(required_names(api))} required screenshots.")


if __name__ == "__main__":
    main()
