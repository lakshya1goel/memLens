import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    androidLibrary {
        namespace = "dev.memlens.protocol"
        compileSdk = 37
        minSdk = 24
    }
    jvm("desktop") {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }

    sourceSets {
        val commonMain by getting {
            dependencies {
                implementation(project(":memlens-core"))
                implementation(libs.kotlinx.serialization.json)
            }
        }
        val jvmShared by creating {
            dependsOn(commonMain)
        }
        val androidMain by getting {
            dependsOn(jvmShared)
        }
        val desktopMain by getting {
            dependsOn(jvmShared)
        }
    }
}

group = "dev.memlens"
version = "0.1.0"
