import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    kotlin("jvm")
    id("org.jetbrains.compose")
    id("org.jetbrains.kotlin.plugin.compose")
    kotlin("plugin.serialization")
}

kotlin {
    jvmToolchain(21)
}

dependencies {
    implementation(compose.desktop.currentOs)
    implementation(compose.material3)
    implementation(compose.materialIconsExtended)

    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.10.1")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.8.1")

    implementation("io.ktor:ktor-client-core:3.1.1")
    implementation("io.ktor:ktor-client-cio:3.1.1")
    implementation("io.ktor:ktor-client-content-negotiation:3.1.1")
    implementation("io.ktor:ktor-serialization-kotlinx-json:3.1.1")

    implementation("net.java.dev.jna:jna:5.17.0")
    implementation("net.java.dev.jna:jna-platform:5.17.0")

    val javafxClassifier = when {
        System.getProperty("os.name").contains("win", ignoreCase = true) -> "win"
        System.getProperty("os.name").contains("mac", ignoreCase = true) -> "mac"
        else -> "linux"
    }
    implementation("org.openjfx:javafx-base:21.0.7:$javafxClassifier")
    implementation("org.openjfx:javafx-graphics:21.0.7:$javafxClassifier")
    implementation("org.openjfx:javafx-media:21.0.7:$javafxClassifier")

    implementation("io.coil-kt.coil3:coil-compose:3.1.0")
    implementation("io.coil-kt.coil3:coil-network-ktor3:3.1.0")
}

compose.desktop {
    application {
        mainClass = "MainKt"
        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Exe, TargetFormat.Deb)
            packageName = "NOCTY"
            packageVersion = "1.0.0"

            windows {
                iconFile.set(project.file("src/main/resources/icons/icon.ico"))
                menuGroup = "NOCTY"
                shortcut = true
            }
        }
    }
}
