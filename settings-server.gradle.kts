// Server-only settings file for Docker builds.
// Excludes the composeApp KMP module so Docker only compiles what's needed.
rootProject.name = "queens"
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        mavenCentral()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

include(":shared-domain")
include(":shared-protocol")
include(":data-access")
include(":environment-service")
include(":queen-agent-service")
