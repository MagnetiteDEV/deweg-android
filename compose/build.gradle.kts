plugins {
    // AGP 9.3.1 (min for compileSdk 37.1; needs Gradle 9.5.0 — see workflow).
    // Built-in Kotlin: org.jetbrains.kotlin.android must NOT be applied
    // under AGP 9 (duplicate-extension / ClassCastException). The Compose
    // compiler plugin is still required and must match AGP's bundled
    // KGP 2.2.10.
    id("com.android.application") version "9.3.1" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.2.10" apply false
}
