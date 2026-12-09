plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "in.nitin.jioglass"
    compileSdk = 35
    defaultConfig {
        applicationId = "in.nitin.jioglass"
        minSdk = 23
        targetSdk = 28
        versionCode = 1
        versionName = "1.0"
    }
}
