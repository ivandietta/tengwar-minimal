// Tokens, type and shared components (ADR-0001). The SDK levels, Java version, Kotlin and Lint
// settings and the Compose setup come from the convention plugins in build-logic (ADR-0002).
plugins {
    id("tengwar.android.library")
    id("tengwar.android.compose")
}

android {
    // A Kotlin package can't contain a hyphen, so the package drops the one in the module name.
    namespace = "io.github.ivandietta.tengwarminimal.core.designsystem"
}

dependencies {
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    testImplementation(libs.junit)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
