plugins {
    id("com.android.application")
}

android {
    namespace = "com.badfactory.dcshare"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.badfactory.dcshare"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.12.0")
}