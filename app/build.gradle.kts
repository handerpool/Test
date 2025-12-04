plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.p1"
    compileSdk = 36  // Updated from 34 to 36

    defaultConfig {
        applicationId = "com.example.p1"
        minSdk = 24
        targetSdk = 36  // Updated from 34 to 36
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
}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)

    // For charts
    implementation("com.github.PhilJay:MPAndroidChart:v3.1.0")

    // For PDF export - Use Apache PDFBox (lightweight and reliable)
    implementation("com.tom-roush:pdfbox-android:2.0.27.0")
}