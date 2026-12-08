plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

android {

    lint {
        // Media3 marks AudioProcessor, DefaultAudioSink and related APIs with @UnstableApi; they are the
        // supported extension points for this module. Opt-in is declared per file (@file:OptIn), but this
        // lint version does not honor file-level opt-ins, so the check is disabled here, and only here.
        disable += "UnsafeOptInUsageError"
    }
    namespace = "com.luna.core.playback"
    compileSdk = 35

    defaultConfig {
        minSdk = 24
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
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
    api(projects.core.domain)
    implementation(projects.core.data)
    implementation(projects.core.audioDsp)

    implementation(libs.media3.exoplayer)
    implementation(libs.media3.session)
    implementation(libs.media3.common)
    implementation(libs.core.ktx)
    implementation(libs.coroutines.android)
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

    testImplementation(libs.junit)
}
