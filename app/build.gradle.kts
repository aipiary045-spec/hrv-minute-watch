import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

// Samsung Health Sensor SDK.
// Download samsung-health-sensor-api.aar from https://developer.samsung.com/health/sensor
// (it sits behind a Samsung account sign-in) and drop it in app/libs/.
// Any samsung-health-sensor-api*.aar in app/libs is picked up, so both the plain name and
// Samsung's versioned name (samsung-health-sensor-api-1.4.1.aar) work.
// When the file is present it is used and the stand-in below is ignored.
val samsungSdkFile: File? = file("libs")
    .listFiles { candidate ->
        candidate.isFile && candidate.name.startsWith("samsung-health-sensor-api") && candidate.extension == "aar"
    }
    ?.minByOrNull { it.name }
val hasSamsungSdk: Boolean = samsungSdkFile != null

android {
    namespace = "com.hrvminute.watch"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.hrvminute.watch"
        minSdk = 30
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }

    if (!hasSamsungSdk) {
        // Compile-only stand-in for the Samsung SDK, so the project still builds before the
        // AAR is downloaded. At runtime the sensor reports "SDK missing" instead of crashing,
        // and the build ignores this folder entirely once app/libs/samsung-health-sensor-api.aar exists.
        sourceSets.getByName("main").java.srcDir("src/sdkstub")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }

    packaging {
        resources.excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    samsungSdkFile?.let { sdk -> implementation(files(sdk)) }

    val wearCompose = "1.4.0"
    implementation("androidx.wear.compose:compose-material:$wearCompose")
    implementation("androidx.wear.compose:compose-foundation:$wearCompose")
    implementation("androidx.compose.ui:ui:1.7.5")
    implementation("androidx.compose.foundation:foundation:1.7.5")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.datastore:datastore-preferences:1.1.1")

    testImplementation("junit:junit:4.13.2")
}
