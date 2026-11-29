import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

val localProperties = Properties().apply {
    val propsFile = rootProject.file("gradle.properties")
    if (propsFile.exists()) propsFile.inputStream().use { load(it) }
}
fun configValue(key: String): String =
    (localProperties.getProperty(key) ?: "").trim()

fun quotedBuildConfig(value: String): String =
    "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"") + "\""

android {
    namespace = "com.snapbridge.app"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.snapbridge.app"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"

        manifestPlaceholders["cameraKitApiToken"] =
            configValue("CAMERA_KIT_API_TOKEN").ifBlank { "MISSING_API_TOKEN" }

        buildConfigField("String", "CAMERA_KIT_API_TOKEN",
            quotedBuildConfig(configValue("CAMERA_KIT_API_TOKEN")))
        buildConfigField("String", "LENS_GROUP_ID",
            quotedBuildConfig(configValue("CAMERA_KIT_LENS_GROUP_ID")))
        buildConfigField("String", "LENS_IDS",
            quotedBuildConfig(configValue("CAMERA_KIT_LENS_IDS")))
    }

    buildFeatures {
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }

    kotlinOptions {
        jvmTarget = "1.8"
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.17.0")
    implementation("androidx.appcompat:appcompat:1.7.1")
    implementation("com.google.android.material:material:1.13.0")

    // Official Snap Camera Kit SDK.
    implementation("com.snap.camerakit:camerakit:1.48.0")
    implementation("com.snap.camerakit:camerakit-kotlin:1.48.0")
    implementation("com.snap.camerakit:support-camerax:1.48.0")
    implementation("com.snap.camerakit:lenses-bundle:1.48.0")
}
