#!/usr/bin/env bash
# Runs the instrumented tests on the emulator that is already running, collects evidence,
# and exits with the Gradle test exit code. Evidence is collected even when tests fail.
# Kept as a script (not inline YAML) because the emulator runner runs each script line in a
# separate shell, which silently drops the exit code of an earlier `||` branch.
set -uo pipefail

mkdir -p evidence
./gradlew --no-daemon connectedDebugAndroidTest
TEST_EXIT=$?

adb shell dumpsys media_session > evidence/dumpsys-media_session.txt 2>&1 || true
adb shell dumpsys audio > evidence/dumpsys-audio.txt 2>&1 || true
adb shell dumpsys notification --noredact > evidence/dumpsys-notification.txt 2>&1 || true
adb logcat -d -v threadtime > evidence/logcat.txt 2>&1 || true
adb shell 'ls -la /sdcard/Android/data/com.luna.app/files/evidence' > evidence/evidence-listing.txt 2>&1 || true
adb pull /sdcard/Android/data/com.luna.app/files/evidence evidence/screens > /dev/null 2>&1 || true

echo "Gradle connectedDebugAndroidTest exit code: ${TEST_EXIT}"
exit "${TEST_EXIT}"
