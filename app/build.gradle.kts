import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
}

// Supabase config: pehle -P gradle property (CI secrets), warna local.properties file.
// Dono blank hon to app demo mode me chalti hai (koi crash nahi).
val localProps = Properties().apply {
    val propsFile = rootProject.file("local.properties")
    if (propsFile.exists()) propsFile.inputStream().use { load(it) }
}
val supabaseUrl: String = (project.findProperty("SUPABASE_URL") as String?)
    ?: localProps.getProperty("SUPABASE_URL", "") ?: ""
val supabaseAnonKey: String = (project.findProperty("SUPABASE_ANON_KEY") as String?)
    ?: localProps.getProperty("SUPABASE_ANON_KEY", "") ?: ""

android {
    namespace = "com.bibekgc09stack.socialshop"
    compileSdk = 36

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

    // Supabase: database (PostgREST) + realtime broadcast + storage (photo/video)
    implementation(platform("io.github.jan-tennert.supabase:supabase-bom:3.0.0"))
    implementation("io.github.jan-tennert.supabase:postgrest")
    implementation("io.github.jan-tennert.supabase:realtime")
    implementation("io.github.jan-tennert.supabase:storage")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")

    debugImplementation("androidx.compose.ui:ui-tooling")
}
