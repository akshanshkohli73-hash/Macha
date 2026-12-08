plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
}

android {

    lint {
        // Media3 APIs used here are @UnstableApi (AudioProcessor, DefaultAudioSink). The only lint
        // suppression is the UnstableApi opt-in message, in lint.xml next to this file. See docs/VERIFICATION.md.
        lintConfig = file("lint.xml")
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
