plugins {
    id("com.android.application")
}

android {
    namespace = "com.cwa.xcj.fxsd"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.cwa.xcj.fxsd"
        minSdk = 23
        targetSdk = 34
        versionCode = 3
        versionName = "2.0-free"
    }

    sourceSets["main"].assets.srcDirs("../../assets_hd")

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

    packagingOptions {
        resources.excludes += setOf(
            "META-INF/*.SF",
            "META-INF/*.RSA",
            "META-INF/MANIFEST.MF"
        )
    }
}
