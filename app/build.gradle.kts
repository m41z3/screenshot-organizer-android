import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

// Signaturdaten liegen bewusst nicht im Quellcode, sondern in keystore.properties.
val keystoreFile = rootProject.file("keystore.properties")
val keystore = Properties().apply {
    if (keystoreFile.exists()) keystoreFile.inputStream().use(::load)
}

android {
    namespace = "io.github.m41z3.screenshotorganizer"
    compileSdk {
        version = release(37) { minorApiLevel = 2 }
    }

    // Dieselbe NDK-Version wie im Modul tesseract, damit die C++-Bibliotheken ohne Debug-Symbole in die APK kommen.
    ndkVersion = "30.0.16248370"

    defaultConfig {
        applicationId = "io.github.m41z3.screenshotorganizer"
        minSdk = 30
        targetSdk = 36
        versionCode = 17
        versionName = "2.4.2"
    }

    androidResources {
        // Sprachen erscheinen dadurch auch in den Android-Einstellungen der App (ab Android 13).
        generateLocaleConfig = true
        // Indonesisch heißt in Android-Ressourcen aus historischen Gründen „in“ statt „id“.
        localeFilters += listOf("en", "de", "fr", "ru", "zh", "es", "pt", "in", "hi", "bn", "ar", "ur")
    }

    signingConfigs {
        if (keystoreFile.exists()) {
            create("release") {
                storeFile = rootProject.file(keystore.getProperty("storeFile"))
                storePassword = keystore.getProperty("storePassword")
                keyAlias = keystore.getProperty("keyAlias")
                keyPassword = keystore.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        // Test builds install next to the real app instead of clashing with its signature.
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
            signingConfig = signingConfigs.findByName("release")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures { compose = true }

    // Komprimierte C++-Bibliotheken halten die APK klein. Android entpackt sie bei der Installation.
    packaging { jniLibs { useLegacyPackaging = true } }

    testOptions { unitTests.isIncludeAndroidResources = true }
}

dependencies {
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.material3)
    implementation(libs.activity.compose)
    implementation(libs.appcompat)
    implementation(libs.lifecycle.viewmodel.compose)
    implementation(libs.lifecycle.runtime.compose)
    implementation(libs.core.ktx)
    implementation(libs.work.runtime)
    implementation(project(":tesseract"))

    debugImplementation(libs.compose.ui.test.manifest)
    testImplementation(platform(libs.compose.bom))
    testImplementation(libs.compose.ui.test.junit4)
    testImplementation(libs.coroutines.test)
    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
}
