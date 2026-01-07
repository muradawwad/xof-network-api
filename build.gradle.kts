plugins {
    id("maven-publish")
    kotlin("multiplatform") version "2.1.20"
    id("com.android.library") version "8.6.1"
}

group = "com.xof"
version = "0.1.0"

kotlin {
    androidTarget {
        publishLibraryVariants("release")
    }
    iosX64()
    iosArm64()
    iosSimulatorArm64()

    sourceSets {
        val commonMain by getting
        val commonTest by getting {
            dependencies { implementation(kotlin("test")) }
        }
    }
}

android {
    namespace = "com.xof.network.api"
    compileSdk = 35

    defaultConfig {
        minSdk = 26
    }

    publishing {
        singleVariant("release") {
            withSourcesJar()
        }
    }
}
