@file:Suppress("UnstableApiUsage")

pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "Macha"

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

include(":app")
include(":core:common")
include(":core:domain")
include(":core:design-system")
include(":core:data")
include(":core:playback")
include(":core:dsp-core")
include(":core:audio-dsp")
include(":core:lyrics-core")
include(":core:lyrics")
include(":core:recommendations")
