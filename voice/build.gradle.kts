plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
}

group = "com.kafkasl.phonewhisper"
version = "0.1.0"

android {
    namespace = "com.kafkasl.phonewhisper.voice"
    compileSdk = 34

    defaultConfig {
        minSdk = 30
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    @Suppress("DEPRECATION")
    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    implementation("com.squareup.okhttp3:okhttp:4.12.0")

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303")
}
