plugins {
    alias(libs.plugins.android.application)
    id("org.jetbrains.kotlin.android")
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "mx.utng.festivaltrack.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "mx.utng.festivaltrack.app"
        minSdk = 30
        targetSdk = 35
        versionCode = 45
        versionName = "4.5.0"
    }

    buildFeatures { compose = true }

    // Dos variantes de la misma app: "movil" (teléfono + Android Auto, la de siempre) y
    // "automotive" (Android Automotive OS: corre directo en la pantalla del auto, sin teléfono).
    flavorDimensions += "plataforma"
    productFlavors {
        create("movil") {
            dimension = "plataforma"
            isDefault = true
        }
        create("automotive") {
            dimension = "plataforma"
            versionNameSuffix = "-automotive"
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
        freeCompilerArgs += listOf("-Xskip-metadata-version-check")
    }
}

dependencies {
    implementation(project(":shared"))
    implementation("androidx.core:core-ktx:1.12.0")
    
    // Compose
    implementation("androidx.compose.ui:ui:1.6.1")
    implementation("androidx.compose.material3:material3:1.2.0")
    implementation("androidx.compose.material:material-icons-extended:1.7.8")
    implementation("androidx.activity:activity-compose:1.8.2")
    implementation("androidx.compose.ui:ui-tooling-preview:1.6.1")
    debugImplementation("androidx.compose.ui:ui-tooling:1.6.1")
    
    // Navigation & ViewModel
    implementation("androidx.navigation:navigation-compose:2.7.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.7.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.7.0")
    
    // Image Loading (Coil)
    implementation("io.coil-kt:coil-compose:2.7.0")
    
    // Room
    implementation("androidx.room:room-runtime:2.8.5")
    implementation("androidx.room:room-ktx:2.8.5")
    
    // Maps & Location (OSMDroid & Google Play Location)
    implementation(libs.osmdroid.android)
    implementation("com.google.android.gms:play-services-location:21.3.0")

    // Media3 (ExoPlayer & RTSP for Live Stream)
    val media3_version = "1.3.1"
    implementation("androidx.media3:media3-exoplayer:$media3_version")
    implementation("androidx.media3:media3-exoplayer-rtsp:$media3_version")
    implementation("androidx.media3:media3-ui:$media3_version")
    implementation("androidx.media3:media3-session:$media3_version")

    // Retrofit + Gson
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")

    // Live Streaming (RootEncoder & RTSP Server) & Permissions
    implementation("com.github.pedroSG94.RootEncoder:library:2.5.0")
    implementation("com.github.pedroSG94:RTSP-Server:1.4.1")
    implementation("com.google.accompanist:accompanist-permissions:0.34.0")

    // Módulo AR: CameraX para la vista previa y captura de la foto del monumento
    val camerax_version = "1.3.4"
    implementation("androidx.camera:camera-core:$camerax_version")
    implementation("androidx.camera:camera-camera2:$camerax_version")
    implementation("androidx.camera:camera-lifecycle:$camerax_version")
    implementation("androidx.camera:camera-view:$camerax_version")

    // Android Auto (Car App Library)
    implementation("androidx.car.app:app:1.4.0")
    // Host de plantillas para Android Automotive OS (solo en la variante automotive)
    "automotiveImplementation"("androidx.car.app:app-automotive:1.4.0")

    testImplementation("junit:junit:4.13.2")
}
