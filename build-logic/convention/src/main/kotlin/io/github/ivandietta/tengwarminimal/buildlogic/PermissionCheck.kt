package io.github.ivandietta.tengwarminimal.buildlogic

import com.android.build.api.artifact.SingleArtifact
import com.android.build.api.variant.AndroidComponentsExtension
import com.android.build.api.variant.ApplicationVariant
import com.android.build.api.variant.DeviceTest
import com.android.build.api.variant.HasDeviceTests
import com.android.build.api.variant.Variant
import java.io.File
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
import org.gradle.api.tasks.TaskProvider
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
        val requested = readMergedManifest(mergedManifest.get().asFile)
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
 * Checks the permissions that one test APK's merged manifest requests, libraries' included:
 * INTERNET and QUERY_ALL_PACKAGES fail, and any other permission passes, since a test APK never
 * reaches users.
 */
@DisableCachingByDefault(because = "It only checks its input and has no output to cache.")
abstract class TestApkPermissionCheck : DefaultTask() {
    /** The test APK's merged manifest. */
    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val mergedManifest: RegularFileProperty

    /** The test APK's name, such as debugAndroidTest, for the failure message. */
    @get:Internal
    abstract val apkName: Property<String>

    /** The path of the module that builds the test APK, for the failure message. */
    @get:Internal
    abstract val modulePath: Property<String>

    /** The path of the module's androidTest manifest from the root project, for the failure message. */
    @get:Internal
    abstract val testManifestPath: Property<String>

    @TaskAction
    fun check() {
        val requested = readMergedManifest(mergedManifest.get().asFile)
        val failure = testApkPermissionCheckFailure(
            apkName = apkName.get(),
            modulePath = modulePath.get(),
            testManifestPath = testManifestPath.get(),
            forbidden = findForbiddenPermissions(requested),
        )
        if (failure != null) throw GradleException(failure)
    }
}

/** The permissions that [manifest] requests. A manifest that cannot be read fails the task. */
private fun readMergedManifest(manifest: File): Set<String> = try {
    manifest.inputStream().use { readRequestedPermissions(it) }
} catch (exception: SAXException) {
    throw GradleException(
        "Could not read the merged manifest $manifest: ${exception.message}",
        exception,
    )
}

/**
 * Registers the permission checks of an Android module and `checkPermissions`, which runs them all
 * and which `check` depends on: a [PermissionCheck] for each variant of the app, against the
 * module's allowed-permissions.txt, and a [TestApkPermissionCheck] for each test APK, in the app
 * and in every library.
 *
 * The test APKs come from the public variant API (`deviceTests`). Its reference says that test
 * components have no merged manifest artifact, yet AGP 9.5.3 provides one: if an update drops it,
 * the functional tests fail in that update's pull request.
 */
internal fun <VariantT : Variant> Project.configurePermissionChecks(
    androidComponents: AndroidComponentsExtension<*, *, VariantT>,
) {
    val checkPermissions = tasks.register("checkPermissions") {
        group = LifecycleBasePlugin.VERIFICATION_GROUP
        description =
            "Checks the permissions that the merged manifest of each APK of the module requests."
    }
    tasks.named(LifecycleBasePlugin.CHECK_TASK_NAME) {
        dependsOn(checkPermissions)
    }
    androidComponents.onVariants { variant ->
        if (variant is ApplicationVariant) {
            val variantCheck = registerVariantPermissionCheck(variant)
            checkPermissions.configure { dependsOn(variantCheck) }
        }
        if (variant is HasDeviceTests) {
            variant.deviceTests.values.forEach { deviceTest ->
                val testApkCheck = registerTestApkPermissionCheck(deviceTest)
                checkPermissions.configure { dependsOn(testApkCheck) }
            }
        }
    }
}

private fun Project.registerVariantPermissionCheck(
    variant: ApplicationVariant,
): TaskProvider<PermissionCheck> {
    val rootDirectory = rootDir
    val allowlistFile = layout.projectDirectory.file(ALLOWLIST_FILE_NAME)
    val allowlistDisplayPath = displayPath(allowlistFile.asFile, rootDirectory)
    // Where AGP writes the report that names the manifest each permission comes from.
    val mergerReportDisplayPath = layout.buildDirectory
        .file("outputs/logs/manifest-merger-${variant.name}-report.txt")
        .map { displayPath(it.asFile, rootDirectory) }
    return tasks.register<PermissionCheck>(permissionCheckName(variant.name)) {
        group = LifecycleBasePlugin.VERIFICATION_GROUP
        description =
            "Checks the permissions that the ${variant.name} variant's merged manifest requests."
        mergedManifest.set(variant.artifacts.get(SingleArtifact.MERGED_MANIFEST))
        allowlist.set(allowlistFile)
        applicationId.set(variant.applicationId)
        variantName.set(variant.name)
        allowlistPath.set(allowlistDisplayPath)
        mergerReportPath.set(mergerReportDisplayPath)
    }
}

private fun Project.registerTestApkPermissionCheck(
    deviceTest: DeviceTest,
): TaskProvider<TestApkPermissionCheck> {
    // The manifest of the androidTest source set, which every build type's test APK merges.
    val testManifest = layout.projectDirectory.file("src/androidTest/AndroidManifest.xml").asFile
    val testManifestDisplayPath = displayPath(testManifest, rootDir)
    val projectPath = path
    return tasks.register<TestApkPermissionCheck>(permissionCheckName(deviceTest.name)) {
        group = LifecycleBasePlugin.VERIFICATION_GROUP
        description =
            "Checks the permissions that the ${deviceTest.name} APK's merged manifest requests."
        mergedManifest.set(deviceTest.artifacts.get(SingleArtifact.MERGED_MANIFEST))
        apkName.set(deviceTest.name)
        modulePath.set(projectPath)
        testManifestPath.set(testManifestDisplayPath)
    }
}

private fun permissionCheckName(componentName: String): String =
    "check${componentName.replaceFirstChar(Char::uppercaseChar)}Permissions"

/** [file]'s path from [rootDirectory], with forward slashes, as the failure messages show it. */
private fun displayPath(file: File, rootDirectory: File): String =
    file.relativeToOrSelf(rootDirectory).invariantSeparatorsPath
