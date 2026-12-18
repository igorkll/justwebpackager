plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "!{{%% PACKAGE_ID %%}}!"
    compileSdk {
        version = release(19)
    }

    defaultConfig {
        applicationId = "!{{%% PACKAGE_ID %%}}!"
        minSdk = 19
        targetSdk = 19
        versionCode = !{{%% PACKAGE_VERSION_CODE %%}}!
        versionName = "!{{%% PACKAGE_VERSION %%}}!"
    }

    enableKotlin = false

    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("debug")

            optimization {
                enable = true
                packageScope = setOf("androidx.**")
            }
        }
        debug {
            signingConfig = signingConfigs.getByName("debug")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }

    lint {
        disable += "ExpiredTargetSdkVersion"
        disable += "OldTargetApi"
    }
}

dependencies {
    testImplementation(libs.junit)
}