plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    // PENYESUAIAN 1: Tambahkan plugin Google Services (WAJIB untuk Firebase)
    id("com.google.gms.google-services")
}

android {
    namespace = "com.example.reski"
    // PENYESUAIAN 3: Gunakan versi SDK stabil terbaru (saat ini 34)
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.reski"
        minSdk = 24
        // Samakan targetSdk dengan compileSdk
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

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
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }

    kotlinOptions {
        jvmTarget = "1.8"
    }

    buildFeatures {
        viewBinding = true
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")

    // Firebase BOM
    implementation(platform("com.google.firebase:firebase-bom:33.1.2"))

    // Library Firebase
    implementation("com.google.firebase:firebase-auth-ktx")
    implementation("com.google.firebase:firebase-database-ktx")

    // Library Google Sign-In (versi diatur oleh BOM)
    implementation("com.google.android.gms:play-services-auth")

    // Testing
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.6.1")
}
