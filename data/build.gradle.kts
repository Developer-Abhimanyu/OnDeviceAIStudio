plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt.android)
}

android {
    namespace = "com.ondeviceaistudio.data"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        minSdk = 29

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

}

dependencies {
    implementation(project(":domain"))
    implementation(project(":core:common"))
    implementation(project(":core:database"))

    implementation(libs.kotlinx.coroutines.play.services)

    implementation(libs.kotlinx.coroutines.guava)

    implementation(libs.androidx.core.ktx)
    implementation(libs.kotlinx.coroutines.core)

    // Hilt
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

    // ML Kit GenAI Summarization
    implementation(libs.mlkit.genai.summarization)

    // ML Kit GenAI Proofreading
    implementation(libs.mlkit.genai.proofreading)

    // ML Kit GenAI Rewriting
    implementation(libs.mlkit.genai.rewriting)

    // ML Kit GenAI Image Description
    implementation(libs.mlkit.genai.image.description)

    // ML Kit Translation
    implementation(libs.mlkit.translate)

    // Unit testing
    testImplementation(libs.junit)
}