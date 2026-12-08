#!/usr/bin/env bash
# Compiles and runs the PURE-JVM Macha modules without Gradle or Android SDK.
#
# Use it when you cannot run Gradle (e.g. an offline sandbox). It is NOT a substitute for
# `gradle test` in CI: it only covers modules with no Android dependency, and it runs tests against
# a minimal JUnit-compatible shim (tools/jvm-verify/shim) instead of the real JUnit 4 library.
#
# Requirements:
#   JAVA_BIN     path to a java executable (JDK/JRE 17+)
#   KOTLINC_LIB  directory containing kotlin-compiler.jar, kotlin-stdlib.jar,
#                kotlinx-coroutines-core-jvm.jar (e.g. the lib/ folder of the Kotlin compiler zip)
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
: "${JAVA_BIN:?set JAVA_BIN to a java executable}"
: "${KOTLINC_LIB:?set KOTLINC_LIB to the Kotlin compiler lib/ directory}"
OUT="${OUT:-$ROOT/build/jvm-verify}"
MODULES="core/common core/domain core/dsp-core core/lyrics-core core/recommendations"
# Pure files from Android modules that have no Android imports.
EXTRA_MAIN="core/audio-dsp/src/main/kotlin/com/macha/core/audiodsp/EqComposer.kt core/playback/src/main/kotlin/com/macha/core/playback/SleepTimer.kt"
EXTRA_TEST="core/audio-dsp/src/test/kotlin/com/macha/core/audiodsp/EqComposerTest.kt core/playback/src/test/kotlin/com/macha/core/playback/SleepTimerTest.kt"

rm -rf "$OUT" && mkdir -p "$OUT/main" "$OUT/shim" "$OUT/test"
CP_ALL=$(ls "$KOTLINC_LIB"/*.jar | tr '\n' ':')
kc() {
  local out
  out=$("$JAVA_BIN" -cp "$CP_ALL" org.jetbrains.kotlin.cli.jvm.K2JVMCompiler -nowarn -no-stdlib -no-reflect -jvm-target 17 "$@" 2>&1 | grep -v "^WARNING" || true)
  if echo "$out" | grep -q ": error:"; then echo "$out"; echo "COMPILE FAILED"; exit 1; fi
}
STDLIB="$KOTLINC_LIB/kotlin-stdlib.jar:$KOTLINC_LIB/kotlinx-coroutines-core-jvm.jar"

MAIN=$(for m in $MODULES; do find "$ROOT/$m/src/main" -name "*.kt"; done)
TEST=$(for m in $MODULES; do find "$ROOT/$m/src/test" -name "*.kt" 2>/dev/null; done)
kc -classpath "$STDLIB" -d "$OUT/main" $MAIN $(for f in $EXTRA_MAIN; do echo "$ROOT/$f"; done)
kc -classpath "$STDLIB" -d "$OUT/shim" "$ROOT/tools/jvm-verify/shim/JUnitShim.kt" "$ROOT/tools/jvm-verify/shim/ShimRunner.kt"
kc -classpath "$OUT/main:$OUT/shim:$STDLIB" -Xfriend-paths="$OUT/main" -d "$OUT/test" $TEST $(for f in $EXTRA_TEST; do echo "$ROOT/$f"; done)
echo "COMPILE OK"

"$JAVA_BIN" -cp "$OUT/main:$OUT/shim:$OUT/test:$STDLIB" ShimRunnerKt "$OUT/test"
