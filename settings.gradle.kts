pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "memLens"
include(":app")
include(":memlens-core")
include(":memlens-domain")
include(":memlens-monitor")
include(":memlens-recorder")
include(":memlens-dashboard")
include(":memlens-storage")
include(":memlens-protocol")
include(":memlens-desktop")
