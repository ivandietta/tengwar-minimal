package io.github.ivandietta.tengwarminimal.buildlogic

import app.cash.licensee.LicenseeExtension
import app.cash.licensee.SpdxId
import app.cash.licensee.UnusedAction
import app.cash.licensee.ViolationAction
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

/**
 * The license check of the app: Licensee checks the license of every library that each variant
 * of the app packages, its modules' libraries included, and `licensee`, which `check` runs,
 * fails on any license outside the allowlist below (ADR-0002). Its reports are in
 * `build/reports/licensee/<variant>`.
 *
 * A license or a dependency is added here only after the maintainer reviews it, with the reason
 * next to it: a comment above an `allow`, or the `because` of an `allowDependency` or `allowUrl`.
 */
internal fun Project.configureLicenseCheck() {
    pluginManager.apply("app.cash.licensee")
    extensions.configure<LicenseeExtension> {
        // Permissive licenses, which GPL-3.0 code can include.
        allow(SpdxId.Apache_20)
        allow(SpdxId.MIT)
        allow(SpdxId.BSD_2_Clause)
        allow(SpdxId.BSD_3_Clause)

        violationAction(ViolationAction.FAIL)
        // The licenses above are the policy, not a record of what the app uses today, so one that
        // no dependency uses yet is not worth a warning.
        unusedAction(UnusedAction.IGNORE)
    }
}
