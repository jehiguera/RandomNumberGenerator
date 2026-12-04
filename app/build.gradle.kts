plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.jehiguera.randomnumbergenerator"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.jehiguera.randomnumbergenerator"
        minSdk = 24
        targetSdk = 36
        versionCode = 6
        versionName = "0.3.2-beta.1"
        manifestPlaceholders["randomizerLabel"] = "Randomizer"
    }

    // A classroom demo installs alongside any existing Randomizer APK.
    buildTypes {
        debug {
            applicationIdSuffix = ".cesatest"
            manifestPlaceholders["randomizerLabel"] = "Randomizer CESA"
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    testImplementation("junit:junit:4.13.2")
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.activity:activity-compose:1.10.0")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    debugImplementation("androidx.compose.ui:ui-tooling")
}
