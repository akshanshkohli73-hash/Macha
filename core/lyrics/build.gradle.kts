plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
    alias(libs.plugins.serialization)
}

android {
    namespace = "com.macha.core.lyrics"
    compileSdk = 34

    defaultConfig {
        minSdk = 24
        // Overridable per build type / flavour; see docs/COMPLIANCE.md before changing.
        buildConfigField("String", "LYRICS_API_BASE", "\"https://lrclib.net\"")
        buildConfigField("String", "LYRICS_USER_AGENT", "\"Macha/0.1 (https://github.com/akshanshkohli73-hash/Macha)\"")
    }

    buildFeatures {
        buildConfig = true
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
    api(projects.core.common)
    api(projects.core.domain)
    api(projects.core.lyricsCore)
    implementation(projects.core.data)

    implementation(libs.coroutines.android)
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.kotlinx.serialization.json)

    testImplementation(libs.junit)
    testImplementation(libs.coroutines.test)
}
