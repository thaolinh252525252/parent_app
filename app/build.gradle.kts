plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.example.parentapp"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.parentapp"
        minSdk = 29
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        // 🟢 URL backend của bạn – NHỚ kết thúc bằng dấu /
        // ví dụ: "http://thaolinh-001-site1.qtempurl.com/"
        // build.gradle.kts
//        buildConfigField("String", "API_BASE_URL", "\"http://thaolinh-001-site1.qtempurl.com/\"")
//        buildConfigField("String", "API_BASE_URL", "\"http://204.188.228.33/\"")
        buildConfigField("String","API_BASE_URL","\"http://159.223.73.53/\"")
        buildConfigField("String", "PARENT_KEY", "\"parent-portal-456\"")

    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
    composeOptions { kotlinCompilerExtensionVersion = "1.5.14" }
    kotlinOptions { jvmTarget = "11" }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildTypes {
        debug {
            buildConfigField("boolean", "SHOW_SWAGGER", "false")
        }
        release {
            buildConfigField("boolean", "SHOW_SWAGGER", "false") // ẩn trên bản phát hành
        }
    }
}

dependencies {
    // Compose
    implementation(platform("androidx.compose:compose-bom:2024.09.02"))
    implementation("androidx.activity:activity-compose:1.9.2")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    debugImplementation("androidx.compose.ui:ui-tooling")

    // 🟢 Networking
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-moshi:2.11.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.moshi:moshi-kotlin:1.15.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    // Navigation for Compose
    implementation("androidx.navigation:navigation-compose:2.8.1")

// ViewModel for Compose
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.6")

// (Nếu dùng Icon Material)
    implementation("androidx.compose.material:material-icons-extended")

    implementation("com.squareup.okhttp3:okhttp-dnsoverhttps:4.12.0")
    // 🟢 Phát video (ExoPlayer)
    implementation("androidx.media3:media3-exoplayer:1.3.1")
    implementation("androidx.media3:media3-ui:1.3.1")
    implementation("androidx.media3:media3-datasource-okhttp:1.3.1")

    implementation("androidx.media3:media3-extractor:1.3.1")

}
