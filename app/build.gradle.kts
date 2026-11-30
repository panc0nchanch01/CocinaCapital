import java.net.URI

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    jacoco
}

android {
    namespace = "com.example.cocinacapital"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.cocinacapital"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
        val catalogoUrl = providers.gradleProperty("catalogoUrl").orElse("http://127.0.0.1:8080/").get()
        require(catalogoUrl == "http://127.0.0.1:8080/" || (URI(catalogoUrl).let { it.scheme == "https" && it.host != null && it.userInfo == null } && catalogoUrl.endsWith("/")))
        buildConfigField("String", "CATALOGO_URL", "\"" + catalogoUrl + "\"")

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        if (rootProject.file("firma-privada/cocina.jks").isFile) {
            create("academica") {
                storeFile = rootProject.file("firma-privada/cocina.jks")
                storePassword = providers.fileContents(rootProject.layout.projectDirectory.file("firma-privada/firma.pass")).asText.get().trim()
                keyAlias = "cocina"
                keyPassword = storePassword
            }
        }
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.findByName("academica")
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
    kotlinOptions {
        jvmTarget = "11"
    }
    buildTypes.getByName("debug") {
        applicationIdSuffix = ".debug"
        enableUnitTestCoverage = true
    }
    buildFeatures {
        buildConfig = true
        compose = true
    }
}

dependencies {
    // Retrofit & Gson (Consumo API REST)
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("com.google.code.gson:gson:2.10.1")

    // Mapa Interactivo OSMdroid (Sin API Key ni Google Cloud)
    implementation("org.osmdroid:osmdroid-android:6.1.18")

    // Room (persistencia local)
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")

    // DataStore
    implementation("androidx.datastore:datastore-preferences:1.1.1")

    // Servicios de Geolocalización Native GPS
    implementation("com.google.android.gms:play-services-location:21.3.0")

    // Jetpack Compose y Material 3
    implementation(platform("androidx.compose:compose-bom:2024.04.01"))
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.navigation:navigation-compose:2.8.3")
    implementation("androidx.compose.material:material-icons-extended")

    // Core y Lifecycle
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")

    // Carga de imágenes asíncronas en Jetpack Compose
    implementation("io.coil-kt:coil-compose:2.6.0")

    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")

    // Testing
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.8.1")
    androidTestImplementation(platform("androidx.compose:compose-bom:2024.04.01"))
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.7.0")
    androidTestImplementation("androidx.test.ext:junit:1.3.0")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
    debugImplementation("androidx.compose.ui:ui-tooling")
}
