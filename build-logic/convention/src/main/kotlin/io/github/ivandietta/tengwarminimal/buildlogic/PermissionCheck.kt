package io.github.ivandietta.tengwarminimal.buildlogic

import com.android.build.api.artifact.SingleArtifact
import com.android.build.api.variant.ApplicationAndroidComponentsExtension
import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.Project
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.register
import org.gradle.language.base.plugins.LifecycleBasePlugin
import org.gradle.work.DisableCachingByDefault
import org.xml.sax.SAXException

/**
 * Checks the permissions that one variant's merged manifest requests, libraries' included:
 * INTERNET and QUERY_ALL_PACKAGES always fail, and any other permission must be in the app's
 * allowlist.
 */
@DisableCachingByDefault(because = "It only checks its inputs and has no output to cache.")
abstract class PermissionCheck : DefaultTask() {
    /** The variant's merged manifest. */
    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val mergedManifest: RegularFileProperty

    /** The app module's allowed-permissions.txt. */
    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val allowlist: RegularFileProperty

    /** The variant's application ID, which stands in for `${applicationId}` in the allowlist. */
    @get:Input
    abstract val applicationId: Property<String>

    /** The variant's name, for the failure message. */
    @get:Internal
    abstract val variantName: Property<String>

    /** The allowlist's path from the root project, for the failure message. */
    @get:Internal
    abstract val allowlistPath: Property<String>

    /** The path of the variant's manifest merger report from the root project, for the failure message. */
    @get:Internal
    abstract val mergerReportPath: Property<String>

    @TaskAction
    fun check() {
        val manifest = mergedManifest.get().asFile
        val requested = try {
            manifest.inputStream().use { readRequestedPermissions(it) }
        } catch (exception: SAXException) {
            throw GradleException("Could not read the merged manifest $manifest: ${exception.message}", exception)
        }
        val parsedAllowlist = parseAllowlist(allowlist.get().asFile.readText())
        val failure = permissionCheckFailure(
            variantName = variantName.get(),
            allowlistPath = allowlistPath.get(),
            mergerReportPath = mergerReportPath.get(),
            allowlistProblems = parsedAllowlist.problems,
            permissionProblems =
                findPermissionProblems(requested, parsedAllowlist.entries, applicationId.get()),
        )
        if (failure != null) throw GradleException(failure)
    }
}

/**
 * Registers a [PermissionCheck] for each variant of the app, against the module's
 * allowed-permissions.txt, and `checkPermissions`, which runs them all and which `check` depends on.
 */
internal fun Project.configurePermissionCheck() {
    val allowlistFile = layout.projectDirectory.file(ALLOWLIST_FILE_NAME)
    val rootDirectory = rootDir
    val allowlistDisplayPath = allowlistFile.asFile.relativeToOrSelf(rootDirectory).invariantSeparatorsPath
    val checkPermissions = tasks.register("checkPermissions") {
        group = LifecycleBasePlugin.VERIFICATION_GROUP
        description = "Checks the permissions that every variant's merged manifest requests."
    }
    tasks.named(LifecycleBasePlugin.CHECK_TASK_NAME) {
        dependsOn(checkPermissions)
    }
    extensions.getByType<ApplicationAndroidComponentsExtension>().onVariants { variant ->
        // Where AGP writes the report that names the manifest each permission comes from.
        val mergerReportDisplayPath = layout.buildDirectory
            .file("outputs/logs/manifest-merger-${variant.name}-report.txt")
            .map { it.asFile.relativeToOrSelf(rootDirectory).invariantSeparatorsPath }
        val variantCheck = tasks.register<PermissionCheck>(
            "check${variant.name.replaceFirstChar(Char::uppercaseChar)}Permissions",
        ) {
            group = LifecycleBasePlugin.VERIFICATION_GROUP
            description = "Checks the permissions that the ${variant.name} variant's merged manifest requests."
            mergedManifest.set(variant.artifacts.get(SingleArtifact.MERGED_MANIFEST))
            allowlist.set(allowlistFile)
            applicationId.set(variant.applicationId)
            variantName.set(variant.name)
            allowlistPath.set(allowlistDisplayPath)
            mergerReportPath.set(mergerReportDisplayPath)
        }
        checkPermissions.configure { dependsOn(variantCheck) }
    }
}
