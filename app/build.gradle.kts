import org.gradle.api.provider.ValueSource
import org.gradle.api.provider.ValueSourceParameters
import kotlin.random.Random
import java.util.Properties // Add this line
import java.io.FileInputStream // Add this line

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("io.gitlab.arturbosch.detekt")
}

val keystorePropertiesFile = rootProject.file("keystore.properties")
val keystoreProperties = Properties() // Now this should resolve

if (keystorePropertiesFile.exists()) {
    FileInputStream(keystorePropertiesFile).use { fis ->
        keystoreProperties.load(fis)
    }
}

abstract class DebugVersionCode : ValueSource<Int, ValueSourceParameters.None> {
    override fun obtain(): Int = Random.nextInt(1, 2_100_000_001)
}

val releaseCode = providers.gradleProperty("playRunNumber").orElse("8").get().toInt()
require(releaseCode in 8..2_100_000_000) { "playRunNumber must be a valid code after production version 7." }
val releasePatch = 2 + (releaseCode - 7) // Production run 7 shipped version 1.0.2.


android {
    compileSdk = 36

    defaultConfig {
        applicationId = "pe.devpicon.android.clapapp"
        minSdk = 21
        targetSdk = 36
        versionCode = releaseCode
        versionName = "1.0.$releasePatch"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    namespace = "pe.devpicon.android.clapapp"

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        // work-runtime-ktx 2.1.0 and above now requires Java 8
        jvmTarget = "17"
    }

    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.14"
    }

    buildFeatures {
        viewBinding = true
        compose = true
    }

}

androidComponents.onVariants(androidComponents.selector().withBuildType("debug")) { variant ->
    val code = providers.of(DebugVersionCode::class) {}.get()
    variant.outputs.forEach { output ->
        output.versionCode.set(code)
        output.versionName.set("debug-$code")
    }
}

dependencies {
    implementation(fileTree(mapOf("dir" to "libs", "include" to listOf("*.jar"))))
    implementation(libs.appcompat)
    implementation(libs.core.ktx)
    implementation(libs.core.splashscreen)
    implementation(libs.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)

    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.jetbrains.kotlinx.coroutines.android)

    implementation(libs.compose.activity)
    implementation(platform(libs.compose.bom))
    implementation(libs.foundation.android)
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.graphics)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.compose.material3)
    androidTestImplementation(platform(libs.compose.bom))
    debugImplementation(libs.compose.ui.tooling)
}
