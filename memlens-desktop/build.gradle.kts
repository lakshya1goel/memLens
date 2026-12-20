import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.jetbrains.compose)
}

kotlin {
    jvmToolchain(17)
}

dependencies {
    implementation(compose.desktop.currentOs)
    implementation(compose.material3)
    implementation(libs.kotlinx.coroutines.core)
    implementation(project(":memlens-core"))
    implementation(project(":memlens-recorder"))
    implementation(project(":memlens-protocol"))

    testImplementation(libs.junit)
}

compose.desktop {
    application {
        mainClass = "dev.memlens.desktop.MainKt"

        jvmArgs("-Dskiko.renderApi=SOFTWARE")

        javaHome = javaToolchains.launcherFor {
            languageVersion.set(JavaLanguageVersion.of(17))
        }.get().metadata.installationPath.asFile.absolutePath

        nativeDistributions {
            targetFormats(TargetFormat.Deb, TargetFormat.Rpm, TargetFormat.Msi, TargetFormat.Dmg)
            packageName = "MemLens"
            packageVersion = "1.0.0"
            description = "Live memory companion for the MemLens Android app"
            vendor = "MemLens"
            includeAllModules = true

            linux {
                iconFile.set(project.file("icons/memlens.png"))
            }
            windows {
                iconFile.set(project.file("icons/memlens.ico"))
                menuGroup = "MemLens"
                upgradeUuid = "6f2b4a1e-9c3d-4e7a-9b1f-2a5c8d0e4b73"
            }
            macOS {
                bundleID = "dev.memlens.desktop"
            }
        }
    }
}

group = "dev.memlens"
version = "0.1.0"
