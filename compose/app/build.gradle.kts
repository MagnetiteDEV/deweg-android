plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "dev.magnetite.deweg"
    // Compose BOM 2026.11.01 / material3 1.5.0 floor: compileSdk 37.1
    // (37 + minorApiLevel 1), targetSdk 37, minSdk stays 26.
    compileSdk = 37
    compileSdkMinor = 1

    defaultConfig {
        applicationId = "dev.magnetite.deweg"
        minSdk = 26
        targetSdk = 37
        versionCode = 40101
        versionName = "4.1.1"
        ndk { abiFilters += "arm64-v8a" }
    }

    signingConfigs {
        getByName("debug") {
            storeFile = file("debug.keystore")
            storePassword = "android"
            keyAlias = "deweg"
            keyPassword = "android"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("debug")
        }
    }
    buildFeatures { compose = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    // No kotlinOptions / kotlin{} block: under AGP 9 built-in Kotlin the
    // JVM target defaults to compileOptions.targetCompatibility (17).
    packaging { jniLibs { useLegacyPackaging = false } }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2026.11.01")
    implementation(composeBom)
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.compose.material3:material3:1.5.0")
    // material-icons-core is NOT transitive from material3 1.4.0+:
    // declare it explicitly (extended stays for the full icon set).
    implementation("androidx.compose.material:material-icons-core")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("net.java.dev.jna:jna:5.14.0@aar")
    debugImplementation("androidx.compose.ui:ui-tooling")
}
