plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    id("dagger.hilt.android.plugin")
    id("kotlin-kapt")
    id("com.squareup.wire")
    id("com.google.devtools.ksp")
    id("org.jetbrains.kotlin.plugin.serialization")
}

android {
    namespace = "com.anafthdev.wordle.data"
    compileSdk = 36

    defaultConfig {
        minSdk = 28

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")
    }

    buildTypes {
        release {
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
    kotlinOptions {
        jvmTarget = "17"
    }
}

// Add this to fix ksp debug error when using wire and ksp
//androidComponents {
//    onVariants { variant ->
//        // https://github.com/square/wire/issues/2335
//        val buildType = variant.buildType.toString()
//        val flavor = variant.flavorName.toString()
//        tasks.withType<KspTaskJvm> {
//            if (name.contains(buildType, ignoreCase = true) && name.contains(flavor, ignoreCase = true)) {
//                dependsOn("generate${flavor.capitalize()}${buildType.capitalize()}Protos")
//            }
//        }
//    }
//}

// Atur task dependencies
afterEvaluate {
    tasks.filter { task ->
        task.name.startsWith("ksp") || task.name.startsWith("kapt")
    }.forEach { task ->
        task.dependsOn("generateProtos") // Generate Wire terlebih dahulu
    }
}

kapt {
    correctErrorTypes = true
}

wire {
    kotlin {
        android = true
    }
}

dependencies {

    // Room
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    // DataStore
    implementation(libs.androidx.datastore)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.datastore.core)

    // Coroutines & Serialization (kalau dipakai di repository)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.gson) // kalau dipakai buat parsing API lama
    implementation(libs.wire.runtime) // kalau ada protobuff/gRPC

    // Dependency Injection
    implementation(libs.hilt.android)
    kapt(libs.hilt.android.compiler)

    implementation(libs.timber)

    // --- Unit test ---
    testImplementation(libs.junit)

    // --- Instrumentation test (androidTest) ---
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}
