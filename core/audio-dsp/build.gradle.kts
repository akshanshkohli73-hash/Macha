plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
}

android {

    lint {
        // Media3 marks AudioProcessor, DefaultAudioSink and related APIs with @UnstableApi; they are the
        // supported extension points for this module. Opt-in is declared per file (@file:OptIn), but this
        // lint version does not honor file-level opt-ins, so the check is disabled here, and only here.
        disable += "UnsafeOptInUsageError"
    }
    namespace = "com.luna.core.audiodsp"
    compileSdk = 35

    defaultConfig {
        minSdk = 24
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    api(projects.core.dspCore)
    implementation(libs.media3.common)

    testImplementation(libs.junit)
}
