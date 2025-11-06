// Archivo: app/build.gradle.kts

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    // El plugin de kapt ya no es necesario para Room si solo lo usabas para eso.
    // Si ninguna otra librería lo necesita, puedes eliminarlo.


    id("com.google.devtools.ksp")
}

android {
    // Esta es la fuente de verdad para el paquete de tu código fuente.
    namespace = "com.example.exap2robert"
    compileSdk = 34

    defaultConfig {
        // ESTA es la fuente de verdad para el ID único de tu app en el dispositivo.
        // DEBE ser idéntico al namespace para evitar este tipo de errores.
        applicationId = "com.example.exap2robert"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // ... (el resto del archivo es correcto)
    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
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
    implementation(libs.play.services.location)


        implementation("com.squareup.retrofit2:retrofit:2.11.0")
        implementation("com.squareup.retrofit2:converter-gson:2.11.0")
        implementation("com.squareup.okhttp3:okhttp:4.12.0")


    // Core KTX
    implementation(libs.androidx.core.ktx)

    // UI
    implementation(libs.androidx.appcompat)
    implementation(libs.material) // <-- Add this line
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.activity)
    //implementation(libs.activity)

    // Testing
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    // Arquitectura
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.lifecycle.livedata.ktx)
    implementation(libs.androidx.room.runtime)
    ksp(libs.androidx.room.compiler)
    implementation(libs.androidx.room.ktx)
    implementation(libs.androidx.work.runtime.ktx)

    // Red
   // implementation(libs.retrofit.core)
    //implementation(libs.retrofit.converter.gson)

    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1") // Para usar corrutinas con Room
    // ↓↓↓ AÑADE ESTA LÍNEA (la más importante) ↓↓↓
    ksp("androidx.room:room-compiler:2.6.1") // El compilador de Room

}
