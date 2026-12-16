// SPDX-FileCopyrightText: 2026 m41z3
// SPDX-License-Identifier: GPL-3.0-or-later

// Baut die Texterkennung Tesseract samt Leptonica aus dem Quellcode von Tesseract4Android
// (Apache License 2.0). Der Code liegt als Git-Submodul in third_party/ und bleibt unverändert.
plugins {
    alias(libs.plugins.android.library)
}

val source = rootProject.file("third_party/Tesseract4Android/tesseract4android/src/main")

android {
    namespace = "cz.adaptech.tesseract4android"
    compileSdk {
        version = release(37) { minorApiLevel = 2 }
    }
    ndkVersion = "30.0.16248370"

    defaultConfig {
        minSdk = 30
        // Tesseract4Android fragt die Variante ab. Hier gibt es nur die einfache ohne OpenMP.
        buildConfigField("String", "FLAVOR", "\"standard\"")
        consumerProguardFiles("consumer-rules.pro")
        externalNativeBuild {
            cmake {
                // Auch Debug-Builds bekommen optimierten C++-Code, sonst ist die Erkennung sehr langsam.
                arguments += "-DCMAKE_BUILD_TYPE=Release"
            }
        }
        // Alle Prozessoren, auf denen Android 11 läuft. x86 und x86_64 vor allem für Emulatoren.
        ndk { abiFilters += listOf("arm64-v8a", "armeabi-v7a", "x86_64", "x86") }
    }

    sourceSets["main"].apply {
        manifest.srcFile(source.resolve("AndroidManifest.xml"))
        java.directories += source.resolve("java").path
    }

    externalNativeBuild {
        cmake {
            path = source.resolve("cpp/CMakeLists.txt")
            version = "3.31.6"
        }
    }

    buildFeatures { buildConfig = true }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation(libs.annotation)
}
