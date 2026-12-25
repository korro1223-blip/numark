plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "pl.numark.ledoff"
    compileSdk = 35

    defaultConfig {
        applicationId = "pl.numark.ledoff"
        minSdk = 23
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }
}
