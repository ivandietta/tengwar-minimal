// The SDK levels, Java version, Kotlin and Lint settings, the Compose and Hilt setup and the check
// of the permissions in allowed-permissions.txt come from the convention plugins in build-logic
// (ADR-0002).
plugins {
    id("tengwar.android.application")
    id("tengwar.android.compose")
    id("tengwar.android.hilt")
    // The navigation keys and the core's data are @Serializable.
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "io.github.ivandietta.tengwarminimal"

    defaultConfig {
        applicationId = "io.github.ivandietta.tengwarminimal"
        versionCode = 1
        versionName = "1.0"
    }

    buildFeatures {
        // For BuildConfig.DEBUG in TengwarApplication.
        buildConfig = true
    }

    buildTypes {
        release {
            // The debug key, so that the release build can be installed and tested. Published
            // releases are signed with the release key (brief, section 10).
            signingConfig = signingConfigs.getByName("debug")
            // R8 optimizes the whole app: no packageScope (ADR-0002).
            optimization {
                enable = true
            }
        }
    }
}

dependencies {
    implementation(project(":core:design-system"))
    implementation(project(":core:platform"))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.datastore)
    implementation(libs.androidx.hilt.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.kotlinx.serialization.core)
    implementation(libs.kotlinx.serialization.json)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(testFixtures(project(":core:platform")))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
