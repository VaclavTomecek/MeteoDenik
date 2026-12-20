import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.room)
    alias(libs.plugins.hilt)
}

// Klíč z local.properties (není v Gitu). Bez souboru nebo bez klíče je hodnota prázdná.
val lokalniVlastnosti = Properties().apply {
    val soubor = rootProject.file("local.properties")
    if (soubor.exists()) soubor.inputStream().use { load(it) }
}
val meteoApiKlic: String = lokalniVlastnosti.getProperty("meteoApiKlic") ?: ""

android {
    namespace = "cz.utb.meteodenik"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "cz.utb.meteodenik"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField("String", "METEO_API_KLIC", "\"$meteoApiKlic\"")
    }

    buildTypes {
        release {
            optimization {
                enable = true   // AGP 9.3+: jediný přepínač – R8 pro kód i zdroje
            }
            signingConfig = signingConfigs.getByName("debug")   // jen pro dnešní cvičení!
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true      // bez toho neexistuje BuildConfig.DEBUG
    }
}

room { schemaDirectory("$projectDir/schemas") }     // JSON se schématem – patří do Gitu
ksp { arg("room.generateKotlin", "true") }          // Room generuje Kotlin

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
    implementation(libs.androidx.navigation.compose)              // NavHost, NavController
    implementation(libs.androidx.lifecycle.viewmodel.compose)     // funkce viewModel()
    implementation(libs.androidx.lifecycle.runtime.compose)       // collectAsStateWithLifecycle()
    implementation(libs.retrofit)                                  // HTTP klient z rozhraní s anotacemi
    implementation(libs.retrofit.kotlinx.serialization)           // konvertor JSON pro Retrofit
    implementation(libs.kotlinx.serialization.json)               // převod JSON <-> Kotlin
    implementation(platform(libs.okhttp.bom))                     // platform(), ne obyčejná závislost!
    implementation(libs.okhttp)                                    // spojení, šifrování, timeouty
    implementation(libs.okhttp.logging.interceptor)               // výpis provozu do Logcatu
    implementation(libs.androidx.room.runtime)
    ksp(libs.androidx.room.compiler)                              // ksp(), NE implementation()
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.hilt.android)
    ksp(libs.hilt.android.compiler)
    implementation(libs.androidx.hilt.lifecycle.viewmodel.compose)
    testImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(libs.androidx.room.testing)
    androidTestImplementation(libs.kotlinx.coroutines.test)
    implementation(libs.androidx.work.runtime.ktx)                // WorkManager + CoroutineWorker
    implementation(libs.androidx.hilt.work)                       // @HiltWorker, HiltWorkerFactory
    ksp(libs.androidx.hilt.compiler)                              // ksp(), NE implementation()
    implementation(libs.kotlinx.coroutines.android)               // volitelné
    androidTestImplementation(libs.androidx.work.testing)         // WorkManagerTestInitHelper
}