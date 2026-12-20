plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    id("org.jetbrains.kotlin.plugin.serialization")
}

android {
    namespace = "com.example.a12026_12_18"
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "com.example.a12026_12_18"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    // Lifecycle
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.6.2")

// LiveData
    implementation("androidx.compose.runtime:runtime-livedata")

// Material Design e ícones
    implementation("androidx.compose.material:material")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.compose.material:material-navigation:1.8.3")

// Navigation
    implementation("androidx.navigation:navigation-compose:2.7.7")
    implementation(libs.androidx.compose.animation.core)

// JSON e Serialization
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.8.1")
    implementation("com.google.code.gson:gson:2.10.1")

// Retrofit e OkHttp
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.11.0")

// Ktor Client
    implementation("io.ktor:ktor-client-core:3.2.2")
    implementation("io.ktor:ktor-client-content-negotiation:3.2.2")
    implementation("io.ktor:ktor-serialization-kotlinx-json:3.2.2")
    implementation("io.ktor:ktor-client-android:3.2.2")
    implementation("io.ktor:ktor-client-cio:3.2.2")

// Coil 2
    implementation("io.coil-kt:coil-compose:2.4.0")

// Coil 3
    implementation("io.coil-kt.coil3:coil-compose:3.2.0")
    implementation("io.coil-kt.coil3:coil-network-okhttp:3.2.0")

// Google Maps
    implementation("com.google.maps.android:maps-compose:2.11.2")
    implementation("com.google.android.gms:play-services-maps:18.1.0")

// Biometria
    implementation("androidx.biometric:biometric:1.2.0-alpha05")

// Media3 e ExoPlayer
    implementation("androidx.media3:media3-exoplayer:1.7.1")
    implementation("androidx.media3:media3-exoplayer-dash:1.7.1")
    implementation("androidx.media3:media3-ui:1.7.1")
    implementation("androidx.media3:media3-ui-compose:1.7.1")

// DataStore
    implementation("androidx.datastore:datastore-preferences:1.1.1")

// Drawable Painter
    implementation("com.google.accompanist:accompanist-drawablepainter:0.37.3")

// Configurações
    implementation("com.github.alorma.compose-settings:ui-tiles:2.13.0")
    implementation("com.github.alorma.compose-settings:ui-tiles-extended:2.13.0")

// Reordenamento de listas
    implementation("sh.calvin.reorderable:reorderable:2.5.1")

// Zoom de imagens
    implementation("me.saket.telephoto:zoomable-image-coil3:0.16.0")

// Validação de telefone
    implementation("com.googlecode.libphonenumber:libphonenumber:8.2.0")

// UI Automator
    androidTestImplementation("androidx.test.uiautomator:uiautomator:2.3.0")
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
}