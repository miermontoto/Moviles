plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.ksp)
}

android {
    namespace = "es.uniovi.biblioteca_freetoplay"
    compileSdk = 35

    defaultConfig {
        applicationId = "es.uniovi.biblioteca_freetoplay"
        // API 26 (Android 8.0 Oreo) como mínimo: garantiza soporte nativo de Notification Channels
        // (usados en la notificación de bienvenida), Adaptive Icons (icono vectorial de la app)
        // y cumplimiento de las Background Execution Limits, gestionadas mediante WorkManager.
        minSdk = 26
        targetSdk = 35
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
    buildFeatures {
        viewBinding = true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    jvmToolchain(17)
}

/**
 * Justificación de dependencias externas:
 *
 * - Navigation Component: Navegación declarativa entre Fragmentos dentro de una Single Activity.
 * - Room: Persistencia local con abstracción sobre SQLite, garantiza Single Source of Truth.
 * - Retrofit + Gson: Cliente HTTP type-safe para consumir la API REST de FreeToGame.
 * - Coroutines + Lifecycle: Programación asíncrona estructurada integrada con el ciclo de vida.
 * - Glide: Carga eficiente de imágenes remotas con gestión automática de memoria y caché.
 * - WorkManager: Tareas diferidas fiables (sincronización periódica) respetando restricciones del SO.
 * - Mockito + Coroutines Test: Testing unitario con mocks y control de dispatchers.
 * - Espresso + Contrib: Testing de UI automatizado con interacciones sobre RecyclerView.
 */
dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    
    // Navigation
    implementation(libs.navigation.fragment.ktx)
    implementation(libs.navigation.ui.ktx)
    
    // Room
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)
    
    // Retrofit
    implementation(libs.retrofit)
    implementation(libs.converter.gson)
    
    // Coroutines & Lifecycle
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.lifecycle.viewmodel.ktx)
    implementation(libs.lifecycle.runtime.ktx)
    
    // Glide
    implementation(libs.glide)
    
    // WorkManager
    implementation("androidx.work:work-runtime-ktx:2.9.0")
    
    testImplementation(libs.junit)
    testImplementation("org.mockito:mockito-core:5.11.0")
    testImplementation("org.mockito.kotlin:mockito-kotlin:5.2.1")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.7.3")
    testImplementation("androidx.arch.core:core-testing:2.2.0")
    
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation("androidx.test.espresso:espresso-contrib:3.5.1")
}
