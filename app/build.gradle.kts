plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.campuslostfound"
    compileSdk {
        version = release(34)
    }

    defaultConfig {
        applicationId = "com.example.campuslostfound"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.recyclerview)
}

