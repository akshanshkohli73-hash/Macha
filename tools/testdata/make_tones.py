#!/usr/bin/env python3
"""Generates two short synthetic sine-tone WAV files for on-device playback tests.

The output is generated locally, is not copyrighted, and is not committed to the repository.
Usage: make_tones.py <output-directory>
"""
import math
import struct
import sys
import wave
from pathlib import Path

SAMPLE_RATE = 44_100
DURATION_S = 20


def write_tone(path: Path, freq_hz: float, amplitude: float = 0.25) -> None:
    n = SAMPLE_RATE * DURATION_S
    fade = SAMPLE_RATE // 10  # 100 ms fade in/out to avoid clicks
    with wave.open(str(path), "wb") as w:
        w.setnchannels(1)
        w.setsampwidth(2)
        w.setframerate(SAMPLE_RATE)
        frames = bytearray()
        for i in range(n):
            env = min(1.0, i / fade, (n - i) / fade)
            v = amplitude * env * math.sin(2 * math.pi * freq_hz * i / SAMPLE_RATE)
            frames += struct.pack("<h", int(v * 32767))
        w.writeframes(bytes(frames))


if __name__ == "__main__":
    out = Path(sys.argv[1])
    out.mkdir(parents=True, exist_ok=True)
    write_tone(out / "luna-test-tone-a.wav", 440.0)
    write_tone(out / "luna-test-tone-b.wav", 660.0)
    print("wrote", sorted(p.name for p in out.glob("luna-test-tone-*.wav")))
