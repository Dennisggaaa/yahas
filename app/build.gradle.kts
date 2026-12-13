import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

val versionProperties = Properties().apply {
    rootProject.file("version.properties").inputStream().use(::load)
}
val major = versionProperties.getProperty("major", "1").toInt()
val minor = versionProperties.getProperty("minor", "0").toInt()
val versionOffset = versionProperties.getProperty("versionCodeOffset", "0").toInt()
val githubRunNumber = providers.environmentVariable("GITHUB_RUN_NUMBER").orNull?.toIntOrNull()
val buildNumber = githubRunNumber ?: 1
val computedVersionCode = buildNumber + versionOffset
require(computedVersionCode in 1..2_100_000_000) { "versionCode is outside Android's supported range" }
val computedVersionName = if (githubRunNumber == null) "$major.$minor-local" else "$major.$minor.$buildNumber"
val gitSha = providers.environmentVariable("GITHUB_SHA").orNull?.take(7) ?: "local"

android {
    namespace = "com.heyyo.swing"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.heyyo.swing"
        minSdk = 26
        targetSdk = 35
        versionCode = computedVersionCode
        versionName = computedVersionName
        buildConfigField("String", "GIT_SHA", "\"$gitSha\"")
        buildConfigField("int", "PROTOCOL_VERSION", "1")
    }
    buildFeatures { buildConfig = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildTypes {
        debug { applicationIdSuffix = ".debug" }
        release {
            isDebuggable = false
            isMinifyEnabled = true
            isShrinkResources = true
            // Test-only signing. Replace with a dedicated private release keystore before public distribution.
            signingConfig = signingConfigs.getByName("debug")
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    lint {
        checkReleaseBuilds = true
        abortOnError = true
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.appcompat:appcompat:1.8.0")
    testImplementation("junit:junit:4.13.2")
}