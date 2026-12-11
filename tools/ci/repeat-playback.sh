#!/usr/bin/env bash
# D15: repeated playback verification on one emulator. Each run is a separate Gradle invocation, so the
# test APK is installed and the app process starts fresh every time. Per run it keeps:
#   evidence/repeat/run-N/   instrumented-test XML + the playback-* listener timelines
#   evidence/repeat/summary.txt  one line per run: Gradle exit code and the test counts
# The test assertions are unchanged; nothing here sleeps to make a test pass.
set -uo pipefail
RUNS="${REPEAT_RUNS:-5}"
CLASS="com.luna.app.PlaybackDeviceTest"
EVIDENCE_DIR="/sdcard/Download/luna-evidence"

exec > >(tee -a repeat-playback.log) 2>&1
echo "== repeat playback start: $(date -u), runs=${RUNS}, class=${CLASS}"
adb wait-for-device
adb shell getprop ro.build.version.sdk || true

if [ -z "${TONES_DIR:-}" ] || [ ! -d "$TONES_DIR" ]; then
  echo "TONES_DIR not set or missing"; exit 1
fi
adb shell mkdir -p /sdcard/Music || true
for wav in "$TONES_DIR"/*.wav; do
  for attempt in 1 2 3; do
    adb push "$wav" /sdcard/Music/ > /dev/null 2>&1 && break
    sleep 3
  done
done

mkdir -p evidence/repeat
: > evidence/repeat/summary.txt
for i in $(seq 1 "$RUNS"); do
  # Clear the previous run's timelines, because MediaStore would rename a duplicate.
  adb shell "rm -f ${EVIDENCE_DIR}/playback-*" > /dev/null 2>&1 || true
  ./gradlew --no-daemon --continue :app:connectedDebugAndroidTest \
    -Pandroid.testInstrumentationRunnerArguments.class="$CLASS" > "repeat-gradle-$i.log" 2>&1
  code=$?

  dir="evidence/repeat/run-$i"
  mkdir -p "$dir"
  find . -path '*/build/outputs/androidTest-results/*' -name '*.xml' -exec cp {} "$dir"/ \; 2>/dev/null || true
  for f in $(adb shell "ls ${EVIDENCE_DIR}" 2>/dev/null | tr -d '\r' | grep '^playback-'); do
    adb pull "${EVIDENCE_DIR}/${f}" "$dir/" > /dev/null 2>&1 || true
  done
  tests=$(grep -ho 'tests="[0-9]*"' "$dir"/*.xml 2>/dev/null | head -1)
  fails=$(grep -ho 'failures="[0-9]*"' "$dir"/*.xml 2>/dev/null | head -1)
  errs=$(grep -ho 'errors="[0-9]*"' "$dir"/*.xml 2>/dev/null | head -1)
  line="run ${i} gradle_exit=${code} ${tests} ${fails} ${errs}"
  echo "$line" >> evidence/repeat/summary.txt
  echo "::notice title=D15 ${i}/${RUNS}::${line}"
  # Keep the per-run timelines in evidence/screens, which publish-evidence.sh uploads to the ci-evidence branch.
  mkdir -p evidence/screens
  for f in "$dir"/playback-*.txt; do [ -f "$f" ] && cp "$f" "evidence/screens/run-${i}-$(basename "$f")"; done
  grep -E "What went wrong|AssertionError|Exception:" "repeat-gradle-$i.log" | head -5 >> "$dir/failure-lines.txt" 2>/dev/null || true
  echo "== run ${i} finished: gradle exit ${code}"
done

adb logcat -d -v threadtime > evidence/repeat/logcat.txt 2>&1 || true
grep -A12 "FATAL EXCEPTION" evidence/repeat/logcat.txt | head -90 > evidence/repeat/crash-summary.txt || true
cp evidence/repeat/summary.txt evidence/screens/repeat-summary.txt
cat evidence/repeat/summary.txt
exit 0
