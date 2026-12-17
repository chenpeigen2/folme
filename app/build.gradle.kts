plugins {
    id("com.android.application")
}

android {
    namespace = "org.miui.folme.demo"
    compileSdk = 37

    defaultConfig {
        applicationId = "org.miui.folme.demo"
        minSdk = 33
        targetSdk = 37
        versionCode = 1
        versionName = "4.0.0-alpha17"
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
}

dependencies {
    implementation(project(":folme"))
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
}
