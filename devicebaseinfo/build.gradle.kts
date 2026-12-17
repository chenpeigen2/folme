plugins {
    id("com.android.library")
}

group = "org.miui.device"
version = "4.0.0-alpha17"

android {
    namespace = "org.miui.device"
    compileSdk = 37

    defaultConfig {
        minSdk = 21
        consumerProguardFiles("consumer-rules.pro")
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
