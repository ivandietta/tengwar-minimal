package io.github.ivandietta.tengwarminimal.buildlogic

import app.cash.licensee.LicenseeExtension
import app.cash.licensee.SpdxId
import app.cash.licensee.UnusedAction
import app.cash.licensee.ViolationAction
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

/**
 * The license check (ADR-0002): `licensee`, which `check` runs, fails when a library that the app
 * packages declares no license, or one outside the license allowlist below. Licensee checks the
 * runtime classpath of each variant of the app, its modules' libraries included, and writes its
 * reports, `artifacts.json` and `validation.txt`, to `build/reports/licensee/android<Variant>`,
 * such as `androidDebug`.
 *
 * A license, or an exception for one library, is added here only after the maintainer reviews it,
 * with the reason next to it: a comment above its `allow`, or the `because` of its
 * `allowDependency` or `allowUrl`.
 *
 * Licensee 1.14.1, from October 2025, declares Gradle 8.12 as its minimum and passes on this
 * build's Gradle 9 and AGP 9; its next release will require Gradle 9. If a Gradle or AGP update
 * breaks it, the functional tests of the license check fail in that update's pull request.
 */
internal fun Project.configureLicenseCheck() {
    pluginManager.apply("app.cash.licensee")
    extensions.configure<LicenseeExtension> {
        // Permissive licenses that GPL-3.0 code can include.
        allow(SpdxId.Apache_20)
        allow(SpdxId.MIT)
        allow(SpdxId.BSD_2_Clause)
        allow(SpdxId.BSD_3_Clause)

        violationAction(ViolationAction.FAIL)
        // The licenses above are the policy, not a record of what the app uses today, so one that
        // no library uses yet is not worth a warning.
        unusedAction(UnusedAction.IGNORE)
    }
}
