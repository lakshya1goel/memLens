plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.serialization)
    id("maven-publish")
}

android {
    namespace = "dev.memlens.storage"

    compileSdk {
        version = release(37)
    }

    defaultConfig {
        minSdk = 24
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    publishing {
        singleVariant("release") {
            withSourcesJar()
        }
    }
}

group = "dev.memlens"
version = "0.1.0"

dependencies {
    implementation(project(":memlens-core"))

    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.serialization.json)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}

publishing {
    publications {
        register<MavenPublication>("release") {
            artifactId = "memlens-storage"
            afterEvaluate {
                from(components["release"])
            }
            pom {
                name.set("MemLens Storage")
                description.set("Session persistence and CSV/JSON export for MemLens snapshots.")
                url.set("https://github.com/lakshya1goel/memLens")
            }
        }
    }
}
