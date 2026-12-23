import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
}

// Supabase + TURN config: pehle -P gradle property (CI secrets), warna local.properties file.
// Khali hone par app demo mode me chalti hai (Supabase) ya sirf STUN use karti hai (TURN).
val localProps = Properties().apply {
    val propsFile = rootProject.file("local.properties")
    if (propsFile.exists()) propsFile.inputStream().use { load(it) }
}
val supabaseUrl: String = (project.findProperty("SUPABASE_URL") as String?)
    ?: localProps.getProperty("SUPABASE_URL", "") ?: ""
val supabaseAnonKey: String = (project.findProperty("SUPABASE_ANON_KEY") as String?)
    ?: localProps.getProperty("SUPABASE_ANON_KEY", "") ?: ""
val turnUrl: String = (project.findProperty("TURN_URL") as String?)
    ?: localProps.getProperty("TURN_URL", "") ?: ""
val turnUsername: String = (project.findProperty("TURN_USERNAME") as String?)
    ?: localProps.getProperty("TURN_USERNAME", "") ?: ""
val turnCredential: String = (project.findProperty("TURN_CREDENTIAL") as String?)
    ?: localProps.getProperty("TURN_CREDENTIAL", "") ?: ""

android {
    namespace = "com.bibekgc09stack.socialshop"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.bibekgc09stack.socialshop"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField("String", "SUPABASE_URL", "\"$supabaseUrl\"")
        buildConfigField("String", "SUPABASE_ANON_KEY", "\"$supabaseAnonKey\"")
        buildConfigField("Boolean", "SUPABASE_CONFIGURED", "${supabaseUrl.isNotBlank() && supabaseAnonKey.isNotBlank()}")

        buildConfigField("String", "TURN_URL", "\"$turnUrl\"")
        buildConfigField("String", "TURN_USERNAME", "\"$turnUsername\"")
        buildConfigField("String", "TURN_CREDENTIAL", "\"$turnCredential\"")
        buildConfigField("Boolean", "TURN_CONFIGURED", "${turnUrl.isNotBlank() && turnUsername.isNotBlank() && turnCredential.isNotBlank()}")
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("debug")
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlin {
        compilerOptions {
            jvmTarget = JvmTarget.JVM_17
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation("org.jetbrains.kotlin:kotlin-stdlib:2.4.21")
    implementation(platform("androidx.compose:compose-bom:2024.09.03"))

    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.6")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.6")

    implementation("androidx.compose.animation:animation")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-core")
    implementation("androidx.compose.material:material-icons-extended")

    implementation("io.coil-kt:coil-compose:2.7.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0") // Cloudflare WebSocket signaling
    implementation("io.github.webrtc-sdk:android:150.7871.10") {
        exclude(group = "org.jetbrains.kotlin", module = "kotlin-stdlib")
    } // WebRTC audio/video engine

    // Supabase KT 3.9: database (PostgREST) + realtime broadcast + storage (photo/video)
    implementation("io.github.jan-tennert.supabase:postgrest-kt:3.9.0")
    implementation("io.github.jan-tennert.supabase:realtime-kt:3.9.0")
    implementation("io.github.jan-tennert.supabase:storage-kt:3.9.0")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")

    debugImplementation("androidx.compose.ui:ui-tooling")
}
