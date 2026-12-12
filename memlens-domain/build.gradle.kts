plugins {
    id("com.android.library")
    id("maven-publish")
}

android {
    namespace = "dev.memlens.domain"

    compileSdk {
        version = release(37)
    }

    defaultConfig {
        minSdk = 24

        testInstrumentationRunner =
            "androidx.test.runner.AndroidJUnitRunner"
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
    testImplementation(libs.junit)
    implementation("javax.inject:javax.inject:1")
}

publishing {
    publications {
        register<MavenPublication>("release") {
            artifactId = "memlens-domain"
            afterEvaluate {
                from(components["release"])
            }
            pom {
                name.set("MemLens Domain")
                description.set("Repository contract and use cases for observing MemLens snapshots.")
                url.set("https://github.com/lakshya1goel/memLens")
            }
        }
    }
}
