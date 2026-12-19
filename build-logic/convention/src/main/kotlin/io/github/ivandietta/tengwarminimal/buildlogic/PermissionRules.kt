package io.github.ivandietta.tengwarminimal.buildlogic

import java.io.InputStream
import javax.xml.XMLConstants
import javax.xml.parsers.DocumentBuilderFactory
import org.w3c.dom.Element
import org.xml.sax.ErrorHandler
import org.xml.sax.SAXParseException

/** The file, in the app module, that lists the permissions the app may request. */
internal const val ALLOWLIST_FILE_NAME = "allowed-permissions.txt"

/** The placeholder that an allowlist entry can use for the variant's application ID. */
internal const val APPLICATION_ID_PLACEHOLDER = "\${applicationId}"

/**
 * The permissions that Tengwar Minimal never requests, each with the reason the check gives. They
 * fail even when the allowlist lists them.
 */
internal val FORBIDDEN_PERMISSIONS: Map<String, String> = mapOf(
    "android.permission.INTERNET" to
        "Tengwar Minimal never has network access (brief, principle 1).",
    "android.permission.QUERY_ALL_PACKAGES" to
        "Tengwar Minimal finds the apps it lists through <queries> instead (brief, section 5).",
)

private const val ANDROID_NAMESPACE = "http://schemas.android.com/apk/res/android"
private val PERMISSION_REQUEST_TAGS = listOf("uses-permission", "uses-permission-sdk-23")
private val PLACEHOLDER = Regex("""\$\{[^}]*}""")
private val PERMISSION_NAME = Regex("""[A-Za-z][A-Za-z0-9_]*(\.[A-Za-z0-9_]+)+""")

/**
 * The permissions that [manifest] requests, in `<uses-permission>` and `<uses-permission-sdk-23>`.
 * The parser refuses a DOCTYPE: a manifest never has one, and without it no external entity can be
 * resolved from the manifest of a library. A manifest it cannot read throws [SAXParseException].
 */
internal fun readRequestedPermissions(manifest: InputStream): Set<String> {
    val builder = DocumentBuilderFactory.newDefaultInstance()
        .apply {
            isNamespaceAware = true
            setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true)
            setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
        }
        .newDocumentBuilder()
    builder.setErrorHandler(ThrowingErrorHandler)
    val document = builder.parse(manifest)
    return PERMISSION_REQUEST_TAGS.flatMapTo(mutableSetOf()) { tag ->
        val elements = document.getElementsByTagName(tag)
        (0 until elements.length).map { index ->
            (elements.item(index) as Element).getAttributeNS(ANDROID_NAMESPACE, "name")
        }
    }
}

/** Reports a parse error only through its exception, without the parser's own line on stderr. */
private object ThrowingErrorHandler : ErrorHandler {
    override fun warning(exception: SAXParseException) = Unit

    override fun error(exception: SAXParseException) {
        throw exception
    }

    override fun fatalError(exception: SAXParseException) {
        throw exception
    }
}

/** The entries of an allowlist, and what is wrong with it: one message per problem. */
internal class PermissionAllowlist(val entries: Set<String>, val problems: List<String>)

/**
 * Reads an allowlist: one permission per line, `#` at the start of a comment line, and blank lines
 * between groups. An entry, or the group of entries it belongs to, needs a comment right above it
 * that says who needs it. [APPLICATION_ID_PLACEHOLDER] is the only placeholder an entry can use.
 */
internal fun parseAllowlist(text: String): PermissionAllowlist {
    val firstLines = linkedMapOf<String, Int>()
    val problems = mutableListOf<String>()
    var explained = false
    text.lineSequence().forEachIndexed { index, rawLine ->
        val line = rawLine.trim()
        val lineNumber = index + 1
        when {
            line.isEmpty() -> explained = false
            line.startsWith("#") -> explained = true
            else -> {
                val firstLine = firstLines.putIfAbsent(line, lineNumber)
                val problem = if (firstLine != null) {
                    "$line is already listed on line $firstLine."
                } else {
                    entryProblem(line, explained)
                }
                if (problem != null) problems += "line $lineNumber: $problem"
            }
        }
    }
    return PermissionAllowlist(firstLines.keys, problems)
}

private fun entryProblem(entry: String, explained: Boolean): String? {
    val otherPlaceholder = PLACEHOLDER.findAll(entry).map { it.value }
        .firstOrNull { it != APPLICATION_ID_PLACEHOLDER }
    // An application ID is itself a valid permission name, so a stand-in for it checks the rest.
    val name = entry.replace(APPLICATION_ID_PLACEHOLDER, "applicationid")
    val forbiddenReason = FORBIDDEN_PERMISSIONS[entry]
    return when {
        otherPlaceholder != null ->
            "$entry uses $otherPlaceholder, but $APPLICATION_ID_PLACEHOLDER is the only placeholder."
        !PERMISSION_NAME.matches(name) ->
            "\"$entry\" is not a permission name. A comment goes on a line of its own."
        forbiddenReason != null -> "$entry can never be allowed. $forbiddenReason"
        !explained ->
            "$entry needs a comment right above it, or above its group, that says who needs it."
        else -> null
    }
}

/** A permission that a merged manifest requests but must not. */
internal sealed interface PermissionProblem {
    val permission: String

    /** One of [FORBIDDEN_PERMISSIONS], which no allowlist can allow. */
    data class Forbidden(override val permission: String, val reason: String) : PermissionProblem

    /** A permission that the allowlist does not list. */
    data class Unlisted(override val permission: String) : PermissionProblem
}

/**
 * The permissions in [requested] that a variant must not request, in alphabetical order: the
 * forbidden ones, and any that [allowlist] does not list. [applicationId], the variant's, stands
 * in for [APPLICATION_ID_PLACEHOLDER].
 */
internal fun findPermissionProblems(
    requested: Set<String>,
    allowlist: Set<String>,
    applicationId: String,
): List<PermissionProblem> {
    val allowed = allowlist.mapTo(mutableSetOf()) { entry ->
        entry.replace(APPLICATION_ID_PLACEHOLDER, applicationId)
    }
    return requested.sorted().mapNotNull { permission ->
        val forbiddenReason = FORBIDDEN_PERMISSIONS[permission]
        when {
            forbiddenReason != null -> PermissionProblem.Forbidden(permission, forbiddenReason)
            permission !in allowed -> PermissionProblem.Unlisted(permission)
            else -> null
        }
    }
}

/**
 * The permissions in [requested] that a test APK must not request, in alphabetical order: only the
 * forbidden ones, since a test APK never reaches users.
 */
internal fun findForbiddenPermissions(requested: Set<String>): List<PermissionProblem.Forbidden> =
    requested.sorted().mapNotNull { permission ->
        FORBIDDEN_PERMISSIONS[permission]?.let { reason ->
            PermissionProblem.Forbidden(permission, reason)
        }
    }

/**
 * The message that the check of [variantName] fails with, or null when [allowlistProblems] and
 * [permissionProblems] are both empty. [allowlistPath] and [mergerReportPath] are shown as given.
 */
internal fun permissionCheckFailure(
    variantName: String,
    allowlistPath: String,
    mergerReportPath: String,
    allowlistProblems: List<String>,
    permissionProblems: List<PermissionProblem>,
): String? {
    val sections = mutableListOf<String>()
    if (allowlistProblems.isNotEmpty()) {
        sections += bulletList("$allowlistPath has problems:", allowlistProblems)
    }
    if (permissionProblems.isNotEmpty()) {
        val lines = permissionProblems.map { problem ->
            when (problem) {
                is PermissionProblem.Forbidden -> "${problem.permission}: ${problem.reason}"
                is PermissionProblem.Unlisted ->
                    "${problem.permission} is not in $allowlistPath. If the app needs it, list it " +
                        "there under a comment that says who needs it."
            }
        }
        sections += bulletList(
            "The merged manifest of the $variantName variant requests permissions it must not:",
            lines,
        )
        sections += "$mergerReportPath shows which manifest adds each permission. To drop one " +
            "that a library adds, declare it in the app's manifest with tools:node=\"remove\"."
    }
    return sections.joinToString("\n\n").ifEmpty { null }
}

/**
 * The message that the check of the test APK [apkName] of the module [modulePath] fails with, or
 * null when [forbidden] is empty. [testManifestPath], the module's androidTest manifest, is shown
 * as given.
 */
internal fun testApkPermissionCheckFailure(
    apkName: String,
    modulePath: String,
    testManifestPath: String,
    forbidden: List<PermissionProblem.Forbidden>,
): String? {
    if (forbidden.isEmpty()) return null
    val requests = bulletList(
        "The merged manifest of the $apkName APK of $modulePath requests permissions it must not:",
        forbidden.map { problem -> "${problem.permission}: ${problem.reason}" },
    )
    return "$requests\n\nTo drop one that a library adds, declare it in $testManifestPath with " +
        "tools:node=\"remove\"."
}

private fun bulletList(title: String, items: List<String>): String =
    (listOf(title) + items.map { "- $it" }).joinToString("\n")
