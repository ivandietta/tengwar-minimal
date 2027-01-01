package io.github.ivandietta.tengwarminimal.allapps

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.ivandietta.tengwarminimal.R
import io.github.ivandietta.tengwarminimal.core.designsystem.theme.TengwarMinimalTheme
import io.github.ivandietta.tengwarminimal.core.platform.apps.AppId
import io.github.ivandietta.tengwarminimal.core.platform.apps.InstalledApp
import io.github.ivandietta.tengwarminimal.core.platform.apps.ProfileType

/** [AllAppsScreen] with its state from [AllAppsViewModel]. */
@Composable
fun AllAppsRoute(modifier: Modifier = Modifier, viewModel: AllAppsViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    AllAppsScreen(uiState = uiState, onOpenApp = viewModel::open, modifier = modifier)
}

/** The list of every launchable app (design spec, section 4.2). A tap opens the app. */
@Composable
fun AllAppsScreen(
    uiState: AllAppsUiState,
    onOpenApp: (AppId) -> Unit,
    modifier: Modifier = Modifier,
) {
    val title = stringResource(R.string.all_apps_title)
    val listState = rememberLazyListState()
    SideEffect {
        // At the top, the list stays at the top when an app that goes first is installed. By
        // itself, it would stay on the app that was first, with the new one out of sight above it.
        if (listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset == 0) {
            listState.requestScrollToItem(0)
        }
    }
    // The list scrolls behind the navigation bar, and stops below the status bar.
    val insets = WindowInsets.safeDrawing
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(TengwarMinimalTheme.colors.background)
            .windowInsetsPadding(insets.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
            .semantics { paneTitle = title },
        state = listState,
        contentPadding = insets.only(WindowInsetsSides.Bottom).asPaddingValues(),
    ) {
        items(items = uiState.apps, key = { it.id.listKey() }) { app ->
            AppRow(app = app, onClick = { onOpenApp(app.id) })
        }
    }
}

@Composable
private fun AppRow(app: InstalledApp, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .heightIn(min = 48.dp)
            .padding(horizontal = 24.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = app.label,
            modifier = Modifier.weight(1f, fill = false),
            color = TengwarMinimalTheme.colors.onBackground,
            style = TengwarMinimalTheme.typography.appListItem,
        )
        when (app.profileType) {
            ProfileType.PERSONAL -> Unit
            ProfileType.CLONE -> ProfileTag(stringResource(R.string.all_apps_clone_tag))
            ProfileType.WORK -> ProfileTag(stringResource(R.string.all_apps_work_tag))
        }
    }
}

/** Tells an app of another profile from the user's own app with the same name. */
@Composable
private fun ProfileTag(text: String, modifier: Modifier = Modifier) {
    val color = TengwarMinimalTheme.colors.muted
    Text(
        text = text,
        modifier = modifier
            .border(width = 1.dp, color = color, shape = RoundedCornerShape(4.dp))
            .padding(horizontal = 6.dp, vertical = 1.dp),
        color = color,
        style = TengwarMinimalTheme.typography.tag,
    )
}

/** This app's key in the list, as text: Android can only save simple types. */
private fun AppId.listKey(): String = "$packageName/$activityName/$profileSerialNumber"

// The names are for the preview only and never reach users.
@PreviewLightDark
@Composable
private fun AllAppsScreenPreview() {
    TengwarMinimalTheme {
        AllAppsScreen(
            uiState = AllAppsUiState(
                apps = listOf(
                    "Calculator" to ProfileType.PERSONAL,
                    "Calendar" to ProfileType.PERSONAL,
                    "Calendar" to ProfileType.CLONE,
                    "Calendar" to ProfileType.WORK,
                    "Camera" to ProfileType.PERSONAL,
                ).map { (label, type) ->
                    InstalledApp(AppId(label, "MainActivity", type.ordinal.toLong()), label, type)
                },
            ),
            onOpenApp = {},
        )
    }
}
