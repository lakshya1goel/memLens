plugins {
    id("com.android.library")
}

android {
    namespace = "com.example.memlens.domain"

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
}

dependencies {
    implementation(project(":memlens-core"))
    implementation(libs.kotlinx.coroutines.core)
    testImplementation(libs.junit)
    implementation("javax.inject:javax.inject:1")
}