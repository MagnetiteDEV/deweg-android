plugins {
    id("com.android.application")
    id("kotlin-android")
    id("dev.flutter.flutter-gradle-plugin")
}

android {
    namespace = "dev.magnetite.deweg"
    compileSdk = flutter.compileSdkVersion
    // No ndkVersion pin: the app has no native code of its own, and
    // pinning flutter.ndkVersion forces CI to download that exact NDK.

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = JavaVersion.VERSION_17.toString()
    }

    defaultConfig {
        applicationId = "dev.magnetite.deweg"
        minSdk = 26
        targetSdk = flutter.targetSdkVersion
        versionCode = 40301
        versionName = "4.3.1"
    }

    // Same fixed debug keystore as the Compose build (copied from
    // deweg-compose/android/app/debug.keystore) so the Flutter build
    // installs in place over it and keeps app data / progress.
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

flutter {
    source = "../.."
}
