#!/usr/bin/env bash
# Cold-start timing of the installed app on the connected emulator, using `am start -W`.
# TotalTime is the time from the launch request until the first frame is drawn, and includes the splash.
# Each run force-stops the app first, so every run is a cold start. Output is one line per run plus a
# summary. Nothing here is a pass/fail target: the numbers are evidence only.
set -uo pipefail
ADB="${1:?usage: measure-startup.sh <adb> <runs>}"
RUNS="${2:-10}"
PKG="com.luna.app"
ACT="com.luna.app.MainActivity"

"$ADB" wait-for-device
"$ADB" shell input keyevent KEYCODE_WAKEUP || true
"$ADB" shell wm dismiss-keyguard || true
echo "device api=$("$ADB" shell getprop ro.build.version.sdk | tr -d '\r') model=$("$ADB" shell getprop ro.product.model | tr -d '\r') runs=$RUNS"

totals=()
for i in $(seq 1 "$RUNS"); do
  "$ADB" shell am force-stop "$PKG"
  sleep 2
  out=$("$ADB" shell am start -W -n "$PKG/$ACT" | tr -d '\r')
  total=$(printf '%s\n' "$out" | awk -F': *' '/^TotalTime/{print $2}')
  wait=$(printf '%s\n' "$out" | awk -F': *' '/^WaitTime/{print $2}')
  status=$(printf '%s\n' "$out" | awk -F': *' '/^Status/{print $2}')
  echo "run $i status=${status:-?} TotalTime_ms=${total:-missing} WaitTime_ms=${wait:-missing}"
  if [ -n "${total:-}" ]; then totals+=("$total"); fi
  sleep 1
done

if [ "${#totals[@]}" -gt 0 ]; then
  printf '%s\n' "${totals[@]}" | sort -n | awk '
    { v[NR]=$1; s+=$1 }
    END { printf "summary n=%d min=%d median=%d max=%d mean=%.0f (ms, TotalTime)\n", NR, v[1], v[int((NR+1)/2)], v[NR], s/NR }'
else
  echo "summary n=0: no TotalTime lines were parsed"
fi
