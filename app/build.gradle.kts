plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.proyecto.cocinacapital"
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "com.proyecto.cocinacapital"
        minSdk = 31
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // Host donde corren los microservicios. 10.0.2.2 es el computador visto desde el emulador.
        // Para un celular físico: agregar apiHost=192.168.x.x en gradle.properties (IP del computador).
        val apiHost = providers.gradleProperty("apiHost").getOrElse("10.0.2.2")
        buildConfigField("String", "URL_USUARIOS", "\"http://$apiHost:8081/\"")
        buildConfigField("String", "URL_PROMOCIONES", "\"http://$apiHost:8082/\"")
        buildConfigField("String", "URL_TICKETS", "\"http://$apiHost:8083/\"")
        // API externa (pública, sin clave): búsqueda de direcciones de OpenStreetMap
        buildConfigField("String", "URL_NOMINATIM", "\"https://nominatim.openstreetmap.org/\"")
    }

    signingConfigs {
        create("release") {
            storeFile = file("cocina-capital.jks")
            storePassword = "cocinacapital2026"
            keyAlias = "cocinacapital"
            keyPassword = "cocinacapital2026"
        }
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("release")
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    val nav_version = "2.10.1"
    implementation("androidx.navigation:navigation-compose:$nav_version")
    implementation(platform(libs.androidx.compose.bom))
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.0-rc02")
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation("androidx.compose.material:material-icons-extended")
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp.logging.interceptor)
    implementation(libs.zxing.core)
    implementation(libs.play.services.code.scanner)
    implementation(libs.play.services.location)
    implementation(libs.androidx.work.runtime.ktx)
    implementation(libs.androidx.datastore.preferences)
    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}