import com.android.build.gradle.internal.cxx.configure.gradleLocalProperties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "com.bryanguerra.dynamiccoverartlockscreen"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.bryanguerra.dynamiccoverartlockscreen"
        minSdk = 31
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
        manifestPlaceholders.putAll(
            mapOf(
                "redirectSchemeName" to "myapp",
                "redirectHostName" to "callback"
            )
        )
        vectorDrawables.useSupportLibrary = true

        buildFeatures {
            buildConfig = true
        }

        val spotifyClientId: String = gradleLocalProperties(rootDir, providers).getProperty("SPOTIFY_CLIENT_ID") ?: ""
        val spotifyClientSecret: String = gradleLocalProperties(rootDir, providers).getProperty("SPOTIFY_CLIENT_SECRET") ?: ""

        buildConfigField("String", "SPOTIFY_CLIENT_ID", "\"$spotifyClientId\"")
        buildConfigField("String", "SPOTIFY_CLIENT_SECRET", "\"$spotifyClientSecret\"")

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
}

dependencies {

    implementation(libs.converter.gson)
    implementation(libs.gson)
    implementation(libs.retrofit)
    implementation(libs.auth)
    implementation(libs.androidx.browser)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.palette.ktx)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}