plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "dev.magnetite.deweg"
    compileSdk = 35

    defaultConfig {
        applicationId = "dev.magnetite.deweg"
        minSdk = 26
        targetSdk = 35
        versionCode = 40400
        versionName = "4.4.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = JavaVersion.VERSION_17.toString()
    }

    // Same fixed debug keystore as the Compose/Flutter builds (CI copies
    // it from compose/) so this build installs in place and keeps the
    // app data: filesDir/progress.json and deweg_prefs.
    signingConfigs {
        getByName("debug") {
            storeFile = file("debug.keystore")
            storePassword = "android"
            keyAlias = "deweg"
            keyPassword = "android"
        }
        create("release") {
            storeFile = file("debug.keystore")
            storePassword = "android"
            keyAlias = "deweg"
            keyPassword = "android"
        }
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = false
            isShrinkResources = false
        }
    }
}
