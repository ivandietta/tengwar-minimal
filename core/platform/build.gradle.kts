// Wrappers for the platform, such as the clock and the time zone (ADR-0001). The SDK levels, Java
// version, Kotlin and Lint settings, Hilt, and Robolectric for the tests of the wrappers themselves
// come from the convention plugins in build-logic (ADR-0002).
plugins {
    id("tengwar.android.library")
    id("tengwar.android.hilt")
    id("tengwar.android.robolectric")
}

android {
    namespace = "io.github.ivandietta.tengwarminimal.core.platform"

    // Fakes of the wrappers, for the tests of every module that uses them.
    testFixtures {
        enable = true
    }
}

dependencies {
    // The wrappers report changes as Flows.
    api(libs.kotlinx.coroutines.core)
    implementation(libs.androidx.core.ktx)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    // The fakes follow the virtual time of a test's coroutine scheduler.
    testFixturesApi(libs.kotlinx.coroutines.test)
}
