import kotlin.random.Random
import org.gradle.api.provider.ValueSource
import org.gradle.api.provider.ValueSourceParameters

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("io.gitlab.arturbosch.detekt")
}

abstract class DebugVersionCode : ValueSource<Int, ValueSourceParameters.None> {
    override fun obtain(): Int = Random.nextInt(10_000_000, 100_000_000)
}

val releaseCode = providers.gradleProperty(
    "playRunNumber"
).orElse(providers.gradleProperty("playSeriesFirstRun")).get().toInt()
require(releaseCode in 8..2_100_000_000) { "playRunNumber must be a valid code after production version 7." }
// Set the first run and base version together when starting a new minor or major series.
val firstRun = providers.gradleProperty("playSeriesFirstRun").get().toInt()
val series = providers.gradleProperty("playSeriesVersion").get()
require(Regex("""(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)""").matches(series))
require(releaseCode >= firstRun)
val patch = Math.addExact(series.substringAfterLast('.').toInt(), releaseCode - firstRun)
val releaseVersion = "${series.substringBeforeLast('.')}.$patch"

android {
    compileSdk = 36

    defaultConfig {
        applicationId = "pe.devpicon.android.clapapp"
        minSdk = 21
        targetSdk = 36
        versionCode = releaseCode
        versionName = releaseVersion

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
        output.versionName.set("$releaseVersion-debug.$code")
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
