#!/usr/bin/env bash
# Runs the instrumented tests on the emulator that is already running, collects evidence,
# and exits with the Gradle test exit code. Evidence is collected even when tests fail.
# Kept as a script (not inline YAML) because the emulator runner runs each script line in a
# separate shell, which silently drops the exit code of an earlier `||` branch.
set -uo pipefail

mkdir -p evidence
./gradlew --no-daemon --stacktrace connectedDebugAndroidTest 2>&1 | tee gradle-device.log
TEST_EXIT=${PIPESTATUS[0]}

if [ "${TEST_EXIT}" -ne 0 ]; then
  # Make the failure reason readable through the check-run annotations API (job logs are not downloadable).
  sed -n '/What went wrong/,$p' gradle-device.log | head -30 | sed 's/%/%25/g; s/$/%0A/' | tr -d '\r\n' > gradle-device-error.txt
  echo "::error title=Device test Gradle failure::$(head -c 3500 gradle-device-error.txt)"
fi

adb shell dumpsys media_session > evidence/dumpsys-media_session.txt 2>&1 || true
adb shell dumpsys audio > evidence/dumpsys-audio.txt 2>&1 || true
adb shell dumpsys notification --noredact > evidence/dumpsys-notification.txt 2>&1 || true
adb logcat -d -v threadtime > evidence/logcat.txt 2>&1 || true
adb shell 'ls -la /sdcard/Android/data/com.luna.app/files/evidence' > evidence/evidence-listing.txt 2>&1 || true
adb pull /sdcard/Android/data/com.luna.app/files/evidence evidence/screens > /dev/null 2>&1 || true

echo "Gradle connectedDebugAndroidTest exit code: ${TEST_EXIT}"
exit "${TEST_EXIT}"
