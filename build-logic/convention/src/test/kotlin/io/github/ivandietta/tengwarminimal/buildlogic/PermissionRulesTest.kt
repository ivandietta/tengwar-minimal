package io.github.ivandietta.tengwarminimal.buildlogic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.xml.sax.SAXParseException

class PermissionRulesTest {
    @Test
    fun findPermissionProblems_internetInUsesPermission_isForbidden() {
        val problems = problemsOf(usesPermission(INTERNET))

        assertEquals(listOf(forbidden(INTERNET)), problems)
    }

    @Test
    fun findPermissionProblems_internetInUsesPermissionSdk23_isForbidden() {
        val problems = problemsOf("""<uses-permission-sdk-23 android:name="$INTERNET"/>""")

        assertEquals(listOf(forbidden(INTERNET)), problems)
    }

    @Test
    fun findPermissionProblems_internetOnTheAllowlist_isStillForbidden() {
        val problems =
            problemsOf(usesPermission(INTERNET), allowlist = "# Listed anyway.\n$INTERNET")

        assertEquals(listOf(forbidden(INTERNET)), problems)
    }

    @Test
    fun findPermissionProblems_queryAllPackages_isForbidden() {
        val problems = problemsOf(usesPermission(QUERY_ALL_PACKAGES))

        assertEquals(listOf(forbidden(QUERY_ALL_PACKAGES)), problems)
    }

    @Test
    fun findPermissionProblems_unlistedPermission_isUnlisted() {
        val problems =
            problemsOf(usesPermission(CAMERA), allowlist = "# Habit reminders.\n$VIBRATE")

        assertEquals(listOf(PermissionProblem.Unlisted(CAMERA)), problems)
    }

    @Test
    fun findPermissionProblems_listedPermission_passes() {
        val problems = problemsOf(usesPermission(CAMERA), allowlist = "# The QR scanner.\n$CAMERA")

        assertEquals(emptyList<PermissionProblem>(), problems)
    }

    @Test
    fun findPermissionProblems_applicationIdPlaceholder_matchesTheVariantsApplicationId() {
        val problems = problemsOf(
            usesPermission("$APPLICATION_ID.OWN_PERMISSION"),
            allowlist = "# A library.\n$APPLICATION_ID_PLACEHOLDER.OWN_PERMISSION",
        )

        assertEquals(emptyList<PermissionProblem>(), problems)
    }

    @Test
    fun findPermissionProblems_applicationIdOfAnotherVariant_isUnlisted() {
        val problems = problemsOf(
            usesPermission("$APPLICATION_ID.OWN_PERMISSION"),
            allowlist = "# A library.\n$APPLICATION_ID_PLACEHOLDER.OWN_PERMISSION",
            applicationId = "$APPLICATION_ID.debug",
        )

        assertEquals(listOf(PermissionProblem.Unlisted("$APPLICATION_ID.OWN_PERMISSION")), problems)
    }

    @Test
    fun findPermissionProblems_severalProblems_areInAlphabeticalOrder() {
        val problems =
            problemsOf(usesPermission(VIBRATE) + usesPermission(INTERNET) + usesPermission(CAMERA))

        assertEquals(listOf(CAMERA, INTERNET, VIBRATE), problems.map { it.permission })
    }

    @Test
    fun findForbiddenPermissions_otherPermissionsToo_reportsOnlyTheForbidden() {
        val problems =
            findForbiddenPermissions(setOf(QUERY_ALL_PACKAGES, CAMERA, INTERNET, VIBRATE))

        assertEquals(listOf(forbidden(INTERNET), forbidden(QUERY_ALL_PACKAGES)), problems)
    }

    @Test
    fun findForbiddenPermissions_noForbiddenPermission_isEmpty() {
        val problems = findForbiddenPermissions(setOf(CAMERA, VIBRATE))

        assertEquals(emptyList<PermissionProblem>(), problems)
    }

    @Test
    fun readRequestedPermissions_declarationsAndComponentPermissions_areNotRequests() {
        val requested = readRequestedPermissions(
            manifest(
                """<permission android:name="$APPLICATION_ID.OWN" """ +
                    """android:protectionLevel="signature"/>""" +
                    """<application><receiver android:name=".Receiver" """ +
                    """android:permission="android.permission.DUMP"/></application>""",
            ).byteInputStream(),
        )

        assertEquals(emptySet<String>(), requested)
    }

    @Test
    fun readRequestedPermissions_doctype_isRefused() {
        val manifest = """
            <?xml version="1.0" encoding="utf-8"?>
            <!DOCTYPE manifest [<!ENTITY name SYSTEM "file:///etc/hostname">]>
            <manifest xmlns:android="http://schemas.android.com/apk/res/android">
                <uses-permission android:name="&name;"/>
            </manifest>
        """.trimIndent()

        val exception = assertThrows(SAXParseException::class.java) {
            readRequestedPermissions(manifest.byteInputStream())
        }

        assertTrue(exception.message.orEmpty(), exception.message.orEmpty().contains("DOCTYPE"))
    }

    @Test
    fun parseAllowlist_entriesUnderTheirComments_haveNoProblems() {
        val allowlist = parseAllowlist(
            """
            # The QR scanner.
            $CAMERA

            # Habit reminders, both of them.
            $VIBRATE
            $POST_NOTIFICATIONS
            """.trimIndent(),
        )

        assertEquals(emptyList<String>(), allowlist.problems)
        assertEquals(setOf(CAMERA, VIBRATE, POST_NOTIFICATIONS), allowlist.entries)
    }

    @Test
    fun parseAllowlist_entryWithoutComment_isAProblem() {
        val allowlist = parseAllowlist(CAMERA)

        assertEquals(
            listOf(
                "line 1: $CAMERA needs a comment right above it, or above its group, that says who needs it.",
            ),
            allowlist.problems,
        )
    }

    @Test
    fun parseAllowlist_blankLineAfterTheComment_isAProblem() {
        val allowlist = parseAllowlist("# The QR scanner.\n\n$CAMERA")

        assertEquals(1, allowlist.problems.size)
        assertTrue(
            allowlist.problems.single(),
            allowlist.problems.single().startsWith("line 3: $CAMERA needs a comment"),
        )
    }

    @Test
    fun parseAllowlist_commentAfterTheEntry_isAProblem() {
        val allowlist = parseAllowlist("$CAMERA # The QR scanner.")

        assertEquals(
            listOf(
                "line 1: \"$CAMERA # The QR scanner.\" is not a permission name. A comment goes on a line of its own.",
            ),
            allowlist.problems,
        )
    }

    @Test
    fun parseAllowlist_otherPlaceholder_isAProblem() {
        val allowlist = parseAllowlist("# A library.\n\${packageName}.OWN_PERMISSION")

        assertEquals(
            listOf(
                "line 2: \${packageName}.OWN_PERMISSION uses \${packageName}, but " +
                    "\${applicationId} is the only placeholder.",
            ),
            allowlist.problems,
        )
    }

    @Test
    fun parseAllowlist_forbiddenPermission_isAProblem() {
        val allowlist = parseAllowlist("# A library.\n$QUERY_ALL_PACKAGES")

        assertEquals(
            listOf(
                "line 2: $QUERY_ALL_PACKAGES can never be allowed. " +
                    FORBIDDEN_PERMISSIONS.getValue(QUERY_ALL_PACKAGES),
            ),
            allowlist.problems,
        )
    }

    @Test
    fun parseAllowlist_duplicateEntry_isAProblem() {
        val allowlist = parseAllowlist("# The QR scanner.\n$CAMERA\n\n# Again.\n$CAMERA")

        assertEquals(listOf("line 5: $CAMERA is already listed on line 2."), allowlist.problems)
        assertEquals(setOf(CAMERA), allowlist.entries)
    }

    @Test
    fun permissionCheckFailure_noProblems_isNull() {
        val message =
            failureMessage(allowlistProblems = emptyList(), permissionProblems = emptyList())

        assertNull(message)
    }

    @Test
    fun permissionCheckFailure_permissionProblems_pointToTheMergerReportAndToolsNodeRemove() {
        val message = checkNotNull(
            failureMessage(
                allowlistProblems = emptyList(),
                permissionProblems = listOf(
                    forbidden(INTERNET),
                    PermissionProblem.Unlisted(CAMERA),
                ),
            ),
        )

        assertEquals(
            """
            The merged manifest of the debug variant requests permissions it must not:
            - $INTERNET: ${FORBIDDEN_PERMISSIONS.getValue(INTERNET)}
            - $CAMERA is not in app/allowed-permissions.txt. If the app needs it, list it there under a comment that says who needs it.

            app/build/outputs/logs/manifest-merger-debug-report.txt shows which manifest adds each permission. To drop one that a library adds, declare it in the app's manifest with tools:node="remove".
            """.trimIndent(),
            message,
        )
    }

    @Test
    fun permissionCheckFailure_allowlistProblems_comeFirst() {
        val message = checkNotNull(
            failureMessage(
                allowlistProblems = listOf("line 1: a problem."),
                permissionProblems = listOf(PermissionProblem.Unlisted(CAMERA)),
            ),
        )

        assertTrue(
            message,
            message.startsWith(
                "app/allowed-permissions.txt has problems:\n- line 1: a problem.\n\n",
            ),
        )
    }

    @Test
    fun testApkPermissionCheckFailure_noForbiddenPermission_isNull() {
        val message = testApkFailureMessage(forbidden = emptyList())

        assertNull(message)
    }

    @Test
    fun testApkPermissionCheckFailure_forbiddenPermissions_pointToTheTestManifest() {
        val message =
            testApkFailureMessage(
                forbidden = listOf(forbidden(INTERNET), forbidden(QUERY_ALL_PACKAGES)),
            )

        assertEquals(
            """
            The merged manifest of the debugAndroidTest APK of :core:ui requests permissions it must not:
            - $INTERNET: ${FORBIDDEN_PERMISSIONS.getValue(INTERNET)}
            - $QUERY_ALL_PACKAGES: ${FORBIDDEN_PERMISSIONS.getValue(QUERY_ALL_PACKAGES)}

            To drop one that a library adds, declare it in core/ui/src/androidTest/AndroidManifest.xml with tools:node="remove".
            """.trimIndent(),
            message,
        )
    }

    private fun problemsOf(
        manifestElements: String,
        allowlist: String = "",
        applicationId: String = APPLICATION_ID,
    ): List<PermissionProblem> {
        val requested = readRequestedPermissions(manifest(manifestElements).byteInputStream())
        return findPermissionProblems(requested, parseAllowlist(allowlist).entries, applicationId)
    }

    private fun failureMessage(
        allowlistProblems: List<String>,
        permissionProblems: List<PermissionProblem>,
    ): String? = permissionCheckFailure(
        variantName = "debug",
        allowlistPath = "app/allowed-permissions.txt",
        mergerReportPath = "app/build/outputs/logs/manifest-merger-debug-report.txt",
        allowlistProblems = allowlistProblems,
        permissionProblems = permissionProblems,
    )

    private fun testApkFailureMessage(forbidden: List<PermissionProblem.Forbidden>): String? =
        testApkPermissionCheckFailure(
            apkName = "debugAndroidTest",
            modulePath = ":core:ui",
            testManifestPath = "core/ui/src/androidTest/AndroidManifest.xml",
            forbidden = forbidden,
        )

    private fun manifest(elements: String): String =
        """<manifest xmlns:android="http://schemas.android.com/apk/res/android">$elements</manifest>"""

    private fun usesPermission(permission: String): String =
        """<uses-permission android:name="$permission"/>"""

    private fun forbidden(permission: String): PermissionProblem.Forbidden =
        PermissionProblem.Forbidden(permission, FORBIDDEN_PERMISSIONS.getValue(permission))

    private companion object {
        const val APPLICATION_ID = "com.example.app"
        const val CAMERA = "android.permission.CAMERA"
        const val INTERNET = "android.permission.INTERNET"
        const val POST_NOTIFICATIONS = "android.permission.POST_NOTIFICATIONS"
        const val QUERY_ALL_PACKAGES = "android.permission.QUERY_ALL_PACKAGES"
        const val VIBRATE = "android.permission.VIBRATE"
    }
}
