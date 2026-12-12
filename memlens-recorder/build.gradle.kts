plugins {
    alias(libs.plugins.android.library)
    id("maven-publish")
}

android {
    namespace = "dev.memlens.recorder"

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

    testImplementation(libs.junit)
}

publishing {
    publications {
        register<MavenPublication>("release") {
            artifactId = "memlens-recorder"
            afterEvaluate {
                from(components["release"])
            }
            pom {
                name.set("MemLens Recorder")
                description.set("Bounded, synchronized in-memory snapshot history for MemLens.")
                url.set("https://github.com/lakshya1goel/memLens")
            }
        }
    }
}
