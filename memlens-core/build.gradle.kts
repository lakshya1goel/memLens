plugins {
    alias(libs.plugins.android.library)
    id("maven-publish")
}

android {
    namespace = "dev.memlens.core"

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
    testImplementation(libs.junit)
}

publishing {
    publications {
        register<MavenPublication>("release") {
            artifactId = "memlens-core"
            afterEvaluate {
                from(components["release"])
            }
            pom {
                name.set("MemLens Core")
                description.set("Core memory snapshot and configuration types for MemLens.")
                url.set("https://github.com/lakshya1goel/memLens")
            }
        }
    }
}
