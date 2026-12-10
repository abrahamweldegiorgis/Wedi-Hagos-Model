plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.ksp)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.compose.compiler)
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
    arg("room.incremental", "true")
    arg("room.generateKotlin", "true")
}

android {
    namespace = "com.example.wedihagosbusinessmodel1"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.example.wedihagosbusinessmodel1"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "3.1"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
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
        isCoreLibraryDesugaringEnabled = true
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }

    androidResources {
        generateLocaleConfig = true
    }

}

androidComponents {
    onVariants { variant ->
        variant.outputs.forEach { output ->
            val versionName = output.versionName.get()
            output.outputFileName.set("WediHagosApp-v$versionName.apk")
        }
    }
}


dependencies {

    // Compose BOM first to control versions
    implementation(platform(libs.androidx.compose.bom))

    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)

    // Compose UI stack
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation (libs.androidx.material)
    implementation (libs.androidx.foundation)
    implementation (libs.androidx.runtime)
    implementation(libs.androidx.material.icons.extended.android)  // More icons

    // Test
    testImplementation(libs.junit)
    testImplementation(libs.truth)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)


    // Room + Ksp
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.room.compiler)

    // Navigation
    implementation(libs.androidx.navigation.compose)

    // ViewModel utilities for Compose
    implementation(libs.androidx.lifecycle.viewmodel.compose)

    // Serialization JSON
    implementation(libs.kotlinx.serialization.json)


    // Date and time picker
    implementation (libs.datetime)
    // when your min sdk is below 26 for a date picker
    coreLibraryDesugaring(libs.desugar.jdk.libs)

    // wheel date time picker
    implementation(libs.kmp.date.time.picker)

    // converter complex data types
    implementation (libs.gson)

    // biometric security
    implementation(libs.androidx.biometric)

    // Zipping
    implementation (libs.zip4j)

    //work manager
    implementation (libs.androidx.work.runtime)

    //dataStore
    implementation (libs.datastore.preferences)

    //pdf rendering
    implementation (libs.itext7.core)

    // coil
    implementation(libs.coil.compose)
    implementation(libs.coil.gif)

    //splash screen
    implementation(libs.androidx.core.splashscreen)


}