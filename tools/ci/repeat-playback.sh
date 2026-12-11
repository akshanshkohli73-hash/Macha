#!/usr/bin/env bash
# D15: repeated playback verification on one emulator. Each run is a separate Gradle invocation, so the
# app is installed and its process starts fresh every time. Evidence per run:
#   evidence/repeat/run-N/            instrumented-test XML + playback-* listener timelines
#   evidence/repeat/gradle-exits.txt  "run N exit CODE" for every Gradle invocation
#   evidence/repeat/summary.txt       per-run table from aggregate-repeat.py
#   evidence/screens/                 the timelines and summary, published to the ci-evidence branch
#
# Exit status: the aggregator's status. It is non-zero when any Gradle invocation failed, any test failed,
# or a run wrote no report. Nothing here uses an unconditional exit 0, and no test assertion is changed.
# Each run keeps its raw Gradle log and its own logcat (run-N/logcat.txt), so SystemUI fatals, app crashes and
# launcher ANRs are classified per run by aggregate-repeat.py.
#
# REPEAT_SELFTEST=fail runs run 1 against a class that does not exist. That is a controlled infrastructure
# failure, used once to show that the workflow turns red.
set -uo pipefail
RUNS="${REPEAT_RUNS:-5}"
API_LEVEL="$(adb shell getprop ro.build.version.sdk | tr -d '\r')"
CLASS="com.luna.app.PlaybackDeviceTest"
EVIDENCE_DIR="/sdcard/Download/luna-evidence"
SELFTEST="${REPEAT_SELFTEST:-}"

exec > >(tee -a repeat-playback.log) 2>&1
echo "== repeat playback start: $(date -u), api=${API_LEVEL}, runs=${RUNS}, class=${CLASS}, selftest=${SELFTEST:-off}"

if [ -z "${TONES_DIR:-}" ] || [ ! -d "$TONES_DIR" ]; then
  echo "::error title=D15 infrastructure::TONES_DIR not set or missing"
  exit 1
fi
adb wait-for-device
adb shell mkdir -p /sdcard/Music || true
push_failed=0
for wav in "$TONES_DIR"/*.wav; do
  pushed=0
  for attempt in 1 2 3; do
    if adb push "$wav" /sdcard/Music/ > /dev/null 2>&1; then pushed=1; break; fi
    sleep 3
  done
  [ "$pushed" -eq 1 ] || push_failed=1
done
if [ "$push_failed" -eq 1 ]; then
  echo "::error title=D15 infrastructure::adb push of test tones failed"
  exit 1
fi

mkdir -p evidence/repeat evidence/screens
: > evidence/repeat/gradle-exits.txt
for i in $(seq 1 "$RUNS"); do
  # Clear the whole evidence folder so each run pulls only its own files (dumps, timelines, screenshots).
  adb shell "rm -f ${EVIDENCE_DIR}/*" > /dev/null 2>&1 || true
  target="$CLASS"
  if [ "$SELFTEST" = "fail" ] && [ "$i" -eq 1 ]; then target="com.luna.app.DoesNotExistSelfTest"; fi
  dir="evidence/repeat/run-$i"
  mkdir -p "$dir"
  # Logcat is cleared before each run, so each run's log holds only its own SystemUI and app events (D15).
  adb logcat -c > /dev/null 2>&1 || echo "::warning::could not clear logcat before run ${i}"
  ./gradlew --no-daemon --continue :app:connectedDebugAndroidTest \
    -Pandroid.testInstrumentationRunnerArguments.class="$target" > "repeat-gradle-$i.log" 2>&1
  code=$?
  echo "run $i exit $code" >> evidence/repeat/gradle-exits.txt
  adb logcat -d -v threadtime > "$dir/logcat.txt" 2>&1 || echo "::warning::could not dump logcat for run ${i}"
  cp "repeat-gradle-$i.log" "$dir/gradle-raw.log" 2>/dev/null || true
  find . -path '*/build/outputs/androidTest-results/*' -name '*.xml' -exec cp {} "$dir"/ \; 2>/dev/null || true
  for f in $(adb shell "ls ${EVIDENCE_DIR}" 2>/dev/null | tr -d '\r'); do
    adb pull "${EVIDENCE_DIR}/${f}" "$dir/" > /dev/null 2>&1 || echo "::warning::could not pull ${f} for run ${i}"
  done
  # Text evidence of every run goes to evidence/screens, which publish-evidence.sh pushes to ci-evidence/*.
  for f in "$dir"/*.txt; do
    [ -f "$f" ] && cp "$f" "evidence/screens/run-${i}-$(basename "$f")"
  done
  # Gradle failure lines per run, so an infrastructure failure is visible without the full log.
  grep -E "What went wrong|AssertionError|Exception:|Instrumentation run failed|DeadSystem" "repeat-gradle-$i.log" \
    | head -20 > "$dir/gradle-failure-lines.txt" || true
  echo "== run ${i} finished: gradle exit ${code}"
done

# Whole-session logcat, kept for context. Each run's own log is run-N/logcat.txt; the aggregator reads those.
adb logcat -d -v threadtime > evidence/repeat/logcat.txt 2>&1 || true
grep -A12 "FATAL EXCEPTION" evidence/repeat/logcat.txt | head -90 > evidence/repeat/crash-summary.txt || true
cp evidence/repeat/crash-summary.txt evidence/screens/repeat-crash-summary.txt 2>/dev/null || true

python3 tools/ci/aggregate-repeat.py evidence/repeat "$API_LEVEL" "$RUNS"
status=$?
cp evidence/repeat/summary.txt evidence/screens/repeat-summary.txt
cp evidence/repeat/gradle-exits.txt evidence/screens/repeat-gradle-exits.txt
exit "$status"
