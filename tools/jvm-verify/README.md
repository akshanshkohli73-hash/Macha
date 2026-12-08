# Pure-JVM verification (no Gradle)

`verify.sh` compiles the Android-free modules (`core:common`, `core:domain`, `core:dsp-core`,
`core:lyrics-core`, `core:recommendations`) and two pure files from the Android modules with the
Kotlin compiler, then runs their `@Test` methods through a small JUnit-compatible shim.

```bash
export JAVA_BIN=/path/to/java           # JDK or JRE 17+
export KOTLINC_LIB=/path/to/kotlinc/lib # Kotlin compiler distribution lib/ directory
tools/jvm-verify/verify.sh
```

Limitations: the shim implements only `@Test(expected=…)` and the `Assert` methods used by the
tests. Real JUnit 4 (run by Gradle in CI) remains the authoritative test run.
