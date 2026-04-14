plugins {
    id("com.android.application")
    id("com.google.gms.google-services")   // ✅ REQUIRED
}

android {
    namespace = "com.example.smartjal"
    compileSdk = 34   // ⚠️ safer than 36

    defaultConfig {
        applicationId = "com.example.smartjal"
        minSdk = 24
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
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        viewBinding = true
    }
}

dependencies {

    // ✅ AndroidX
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("androidx.activity:activity:1.9.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("androidx.viewpager2:viewpager2:1.0.0")

    // ✅ Material Design
    implementation("com.google.android.material:material:1.12.0")

    // ✅ Circle ImageView
    implementation("de.hdodenhof:circleimageview:3.1.0")

    // 🔥 Firebase BOM (IMPORTANT)
    implementation(platform("com.google.firebase:firebase-bom:32.8.1"))

    // ✅ Google Play Services (REQUIRED FOR AUTH)
    implementation("com.google.android.gms:play-services-base:18.2.0")
    implementation("com.google.android.gms:play-services-auth:20.7.0")

    // ✅ Firebase Realtime Database (YOU WERE MISSING THIS)
    implementation("com.google.firebase:firebase-database")

    // ✅ Optional (you already added)
    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.firebase:firebase-firestore")
    implementation("com.google.firebase:firebase-storage")

    // ✅ Image loading
    implementation("com.squareup.picasso:picasso:2.8")

    // ✅ WorkManager for scheduled tasks
    implementation("androidx.work:work-runtime:2.8.1")

    // Testing
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
}