plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.kotlin.android)
  id("kotlin-kapt")
  alias(libs.plugins.hilt)
  id("com.google.gms.google-services")
}

android {
    namespace = "com.tumbuhkembang"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.tumbuhkembang"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
        
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        viewBinding = true
        compose = false
        aidl = false
        buildConfig = false
        shaders = false
    }

    packaging {
      resources {
        excludes += "/META-INF/{AL2.0,LGPL2.1}"
      }
    }
}

kotlin {
    jvmToolchain(17)
}

dependencies {
  // Core Android
  implementation(libs.androidx.appcompat)
  implementation(libs.material)
  implementation(libs.androidx.constraintlayout)

  // Jetpack Navigation Component (XML)
  implementation(libs.androidx.navigation.fragment)
  implementation(libs.androidx.navigation.ui)

  // Jetpack WorkManager
  implementation(libs.androidx.work.runtime)

  // Room Database
  implementation(libs.androidx.room.runtime)
  kapt(libs.androidx.room.compiler)

  // Database Encryption (SQLCipher)
  implementation(libs.sqlcipher)

  // Dagger Hilt (Dependency Injection)
  implementation(libs.hilt.android)
  kapt(libs.hilt.compiler)

  // MPAndroidChart for KMS graphs
  implementation(libs.mpandroidchart)

  // Glide for image loading & caching
  implementation(libs.glide)
  kapt(libs.glide.compiler)

  // Firebase Cloud Platform
  implementation(platform("com.google.firebase:firebase-bom:33.9.0"))
  implementation("com.google.firebase:firebase-auth")
  implementation("com.google.firebase:firebase-firestore")
  implementation("com.google.android.gms:play-services-auth:21.2.0")

  // Testing
  testImplementation(libs.junit)
  androidTestImplementation(libs.androidx.test.ext.junit)
  androidTestImplementation(libs.androidx.test.espresso.core)
}
