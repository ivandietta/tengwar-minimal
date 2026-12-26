// The plugins that the convention plugins in build-logic apply. Declaring them here without
// applying them loads them once for the whole build, so every module uses the same copy
// (ADR-0002).
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.ktlint) apply false
    alias(libs.plugins.licensee) apply false
    // ktlint for the root project's own build scripts.
    id("tengwar.kotlin.format")
}
