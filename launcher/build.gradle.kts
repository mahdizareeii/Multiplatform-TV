plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.androidtvtest.launcher"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.example.androidtvtest.launcher"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        aidl = true
    }
    sourceSets["main"].aidl.directories.add("../shared-aidl")
}
