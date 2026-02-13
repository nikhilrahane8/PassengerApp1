plugins {
    alias(libs.plugins.android.application)
    id("com.google.gms.google-services")

}

android {
    namespace = "com.smartbus.passengerapp"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.smartbus.passengerapp"
        minSdk = 24
        targetSdk = 36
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
}

dependencies {

    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)


// Firebase (For Live Tracking)

    implementation("com.google.firebase:firebase-database")
    implementation("com.google.firebase:firebase-auth")

    // Google Maps (To show the bus moving)
    implementation("com.google.android.gms:play-services-maps:18.1.0")
    implementation("com.google.android.gms:play-services-location:21.0.1")

    // Lottie Animations (For your Loading Screen)
    implementation("com.airbnb.android:lottie:6.0.0")
    implementation(platform("com.google.firebase:firebase-bom:34.8.0"))


    //OlaMap SDK
    implementation(files("libs/OlaMapSdk-1.8.4.aar"))

//Maplibre
    implementation ("org.maplibre.gl:android-sdk:11.13.1")
    implementation ("org.maplibre.gl:android-plugin-annotation-v9:3.0.2")
    implementation ("org.maplibre.gl:android-plugin-markerview-v9:3.0.2")
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation("com.squareup.okhttp3:okhttp:4.10.0")
    implementation("com.google.code.gson:gson:2.10.1")
}