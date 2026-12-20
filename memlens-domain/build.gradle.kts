plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
}

kotlin {
    androidLibrary {
        namespace = "dev.memlens.domain"
        compileSdk = 37
        minSdk = 24
    }
    jvm("desktop")

    sourceSets {
        val commonMain by getting {
            dependencies {
                implementation(project(":memlens-core"))
                implementation(libs.kotlinx.coroutines.core)
            }
        }
        val jvmShared by creating {
            dependsOn(commonMain)
            dependencies {
                implementation("javax.inject:javax.inject:1")
            }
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
