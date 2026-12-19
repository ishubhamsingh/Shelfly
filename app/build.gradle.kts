import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

// Release signing. Values come from keystore.properties at the repo root (local builds,
// never committed) or from environment variables (CI). Without them, release builds are
// left unsigned so the project still builds on any machine.
val signingProps = Properties().apply {
    val file = rootProject.file("keystore.properties")
    if (file.exists()) file.inputStream().use { load(it) }
}
fun signingValue(key: String, env: String): String? =
    signingProps.getProperty(key)?.takeIf { it.isNotBlank() }
        ?: System.getenv(env)?.takeIf { it.isNotBlank() }

val releaseStoreFile     = signingValue("storeFile", "SHELFLY_KEYSTORE_PATH")
val releaseStorePassword = signingValue("storePassword", "SHELFLY_KEYSTORE_PASSWORD")
val releaseKeyAlias      = signingValue("keyAlias", "SHELFLY_KEY_ALIAS")
val releaseKeyPassword   = signingValue("keyPassword", "SHELFLY_KEY_PASSWORD")
val hasReleaseSigning = listOf(releaseStoreFile, releaseStorePassword, releaseKeyAlias, releaseKeyPassword)
    .all { it != null }

android {
    namespace = "dev.ishubhamsingh.shelfly"
    compileSdk = 37

    defaultConfig {
        applicationId = "dev.ishubhamsingh.shelfly"
        minSdk = 33
        targetSdk = 36
        // CI passes -PversionCode=<run number> so every uploaded build is unique.
        versionCode = (project.findProperty("versionCode") as String?)?.toInt() ?: 1
        versionName = (project.findProperty("versionName") as String?) ?: "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile     = rootProject.file(releaseStoreFile!!)
                storePassword = releaseStorePassword
                keyAlias      = releaseKeyAlias
                keyPassword   = releaseKeyPassword
            }
        }
    }

    buildTypes {
        release {
            if (hasReleaseSigning) signingConfig = signingConfigs.getByName("release")
            // R8 shrinking + obfuscation (Play flags 0% obfuscation). Keep rules live in
            // proguard-rules.pro; test the AI assistant and label scan on a release build.
            isMinifyEnabled = true
            isShrinkResources = true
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

    buildFeatures {
        compose = true
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_11)
        // LiteRT-LM 0.11.0 is compiled with Kotlin 2.3.0; allow loading its metadata
        freeCompilerArgs.add("-Xskip-metadata-version-check")
    }
}

ksp {
    // AppFunctions: descriptions come from KDoc (isDescribedByKDoc), not predefined schemas
    arg("appfunctions:generateMetadataFromSchema", "false")
    // Room: write schema to disk for migration tracking
    arg("room.schemaLocation", "$projectDir/schemas")
    arg("room.incremental", "true")
}

dependencies {
    // AndroidX Core
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)

    // Compose
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons)
    debugImplementation(libs.androidx.compose.ui.tooling)

    // Navigation
    implementation(libs.androidx.navigation.compose)

    // Room
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)

    // Hilt
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    // LiteRT-LM 0.17+ is built with Kotlin 2.4. Hilt 2.59.2 bundles a kotlin-metadata-jvm
    // that reads metadata only up to 2.3 and fails in hiltJavaCompile; a newer one fixes it.
    // Drop this once the Kotlin toolchain or Hilt is upgraded past it.
    ksp(libs.kotlin.metadata.jvm)
    implementation(libs.hilt.navigation.compose)
    implementation(libs.hilt.work)
    ksp(libs.hilt.work.compiler)

    // WorkManager
    implementation(libs.work.runtime.ktx)

    // DataStore
    implementation(libs.datastore.preferences)

    // AppFunctions
    implementation(libs.appfunctions)
    ksp(libs.appfunctions.compiler)

    // MediaPipe Tasks GenAI — debug spike only
    debugImplementation(libs.mediapipe.tasks.genai)

    // ML Kit GenAI Prompt API — Gemini Nano via the AICore system service
    implementation(libs.mlkit.genai.prompt)

    // ML Kit Text Recognition — locates text so label photos can be tiled
    implementation(libs.mlkit.text.recognition)

    // LiteRT-LM — on-device LLM inference (main agent)
    implementation(libs.litertlm.android)

    // OkHttp — model download
    implementation(libs.okhttp)
}
