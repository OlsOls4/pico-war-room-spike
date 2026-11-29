plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "com.pico.warroom"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.pico.warroom"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
        ndk { abiFilters.add("arm64-v8a") }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions { jvmTarget = "11" }
}

dependencies {
    // SpatialSDK libraries ONLY — no com.pico.spatial.tools plugin,
    // no :editor-asset module, no .spatialproject, no editor assets.
    // This is the whole point of the spike: do these plain Maven
    // artifacts build on Linux?
    implementation(platform(libs.spatial.bom))
    implementation(libs.spatial.core)
    implementation(libs.spatial.foundation)
    implementation(libs.spatial.ui.foundation)
    implementation(libs.spatial.ui.platform)
    implementation(libs.spatial.ui.design)
    // tracking + sense were NOT in the w2-spike subset. W2 proves them
    // the same way (plain AAR resolution on Linux); the collapse UI does
    // not call them yet — W3's grab and W4's room need them.
    implementation(libs.spatial.tracking)
    implementation(libs.spatial.sense)

    implementation(libs.androidx.core.ktx)

    testImplementation(libs.junit)
}
