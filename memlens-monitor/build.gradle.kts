plugins {
    alias(libs.plugins.android.library)
    id("maven-publish")
}

android {
    namespace = "dev.memlens.monitor"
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
    implementation(project(":memlens-domain"))
    implementation(project(":memlens-recorder"))
    implementation(project(":memlens-protocol"))

    implementation(libs.kotlinx.coroutines.core)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}

publishing {
    publications {
        register<MavenPublication>("release") {
            artifactId = "memlens-monitor"
            afterEvaluate {
                from(components["release"])
            }
            pom {
                name.set("MemLens Monitor")
                description.set("Android memory sampling engine and the MemLens entry point.")
                url.set("https://github.com/lakshya1goel/memLens")
            }
        }
    }
}
