// Archivo: build.gradle.kts (a nivel de PROYECTO)

plugins {
    //         AQUÍ ESTÁ EL CAMBIO ↓↓↓↓↓↓
    id("com.android.application") version "8.4.1" apply false
    id("org.jetbrains.kotlin.android") version "1.9.22" apply false // Este se queda igual
    id("com.google.devtools.ksp") version "1.9.22-1.0.17" apply false // Este también
}
    