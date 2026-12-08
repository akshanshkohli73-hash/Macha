// Root build configuration for Macha.
// Plugin versions are centralized in gradle/libs.versions.toml.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.serialization) apply false
}

// Shared configuration applied to every module.
subprojects {
    repositories {
        google()
        mavenCentral()
    }
}
