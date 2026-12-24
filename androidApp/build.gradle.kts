import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeCompiler)
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_11
    }
}

android {
    namespace = "com.yourcompany.loyalty.android"
    compileSdk {
        version = release(libs.versions.android.compileSdk.get().toInt()) {
            minorApiLevel = libs.versions.android.compileSdkMinor.get().toInt()
        }
    }

    defaultConfig {
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 1
        versionName = "1.0"
    }

    flavorDimensions += "brand"
    productFlavors {
        create("coffee") {
            dimension = "brand"
            applicationId = "com.beanhouse.loyalty"
            resValue("string", "app_name", "Bean House")
        }
        create("restaurant") {
            dimension = "brand"
            applicationId = "com.olivetable.rewards"
            resValue("string", "app_name", "Olive Table")
        }
        create("barber") {
            dimension = "brand"
            applicationId = "com.sharpcuts.loyalty"
            resValue("string", "app_name", "Sharp Cuts")
        }
    }

    signingConfigs {
        // TODO: release signing. One keystore per brand is typical; values come from the CI environment,
        //  never from the repository. Example:
        // create("release") {
        //     storeFile = System.getenv("LOYALTY_KEYSTORE_PATH")?.let(::file)
        //     storePassword = System.getenv("LOYALTY_KEYSTORE_PASSWORD")
        //     keyAlias = System.getenv("LOYALTY_KEY_ALIAS")
        //     keyPassword = System.getenv("LOYALTY_KEY_PASSWORD")
        // }
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            // TODO: signingConfig = signingConfigs.getByName("release") once the env-based config above is enabled.
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        buildConfig = true
        compose = true
        resValues = true
    }
}

dependencies {
    implementation(projects.shared.app)
    // Each flavor only links its own brand.
    "coffeeImplementation"(projects.brand.coffee)
    "restaurantImplementation"(projects.brand.restaurant)
    "barberImplementation"(projects.brand.barber)

    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core.splashscreen)

    implementation(libs.compose.uiToolingPreview)
    debugImplementation(libs.compose.uiTooling)
}
