plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.example.memlens.monitor"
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
}

dependencies {
    implementation(project(":memlens-core"))
    implementation(project(":memlens-domain"))
    implementation(project(":memlens-recorder"))

    implementation(libs.kotlinx.coroutines.core)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}