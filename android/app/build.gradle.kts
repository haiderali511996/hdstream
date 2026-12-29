plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.kestrel.tv"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.kestrel.tv"
        minSdk = 23
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"

        // Optional: a JSON file you host, used for in-app announcements and the
        // update prompt. Leave empty to use only the notices bundled in assets.
        buildConfigField("String", "NOTICES_URL", "\"\"")
        // Optional: {"versionCode": 2, "versionName": "0.2.0", "url": "https://.../app.apk"}
        buildConfigField("String", "UPDATE_URL", "\"\"")
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    // Demo HLS files are already compressed video; don't try to squeeze them.
    testOptions {
        unitTests {
            isIncludeAndroidResources = true
            all {
                // Screenshot tests write PNGs only when asked: ./gradlew testDebugUnitTest -Proborazzi.record=true
                it.systemProperty("roborazzi.test.record", project.findProperty("roborazzi.record") ?: "false")
                it.systemProperty("robolectric.graphicsMode", "NATIVE")
                // Optional: fetch Robolectric's Android jars from another Maven repository.
                project.findProperty("robolectric.repoUrl")?.let { url -> it.systemProperty("robolectric.dependency.repo.url", url) }
            }
        }
    }
    androidResources {
        noCompress += listOf("ts", "m3u8")
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.compose.material3)
    implementation(libs.compose.material.icons)
    implementation(libs.media3.exoplayer)
    implementation(libs.media3.exoplayer.hls)
    implementation(libs.media3.ui)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.okhttp)
    implementation(libs.coil.compose)
    debugImplementation(libs.compose.ui.tooling)
    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)
    testImplementation(platform(libs.compose.bom))
    testImplementation(libs.compose.ui.test.junit4)
    debugImplementation(libs.compose.ui.test.manifest)
}
