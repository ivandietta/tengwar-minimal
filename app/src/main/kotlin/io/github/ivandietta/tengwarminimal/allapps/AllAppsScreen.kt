package io.github.ivandietta.tengwarminimal.allapps

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CollectionInfo
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.collectionInfo
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.ivandietta.tengwarminimal.R
import io.github.ivandietta.tengwarminimal.core.designsystem.theme.TengwarMinimalTheme
import io.github.ivandietta.tengwarminimal.core.platform.apps.AppId
import io.github.ivandietta.tengwarminimal.core.platform.apps.InstalledApp
import io.github.ivandietta.tengwarminimal.core.platform.apps.ProfileType
import kotlinx.coroutines.flow.filter

/** [AllAppsScreen] with its state from [AllAppsViewModel]. */
@Composable
fun AllAppsRoute(modifier: Modifier = Modifier, viewModel: AllAppsViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    AllAppsScreen(
        uiState = uiState,
        query = viewModel.query,
        onOpenApp = viewModel::open,
        onOpenBestMatch = viewModel::openBestMatch,
        modifier = modifier,
    )
}

/**
 * The list of every launchable app, and the field that searches it (design spec, section 4.2). A
 * tap opens an app, and the keyboard's Go key opens the best match of [query], the field's text.
 */
@Composable
fun AllAppsScreen(
    uiState: AllAppsUiState,
    query: TextFieldState,
    onOpenApp: (AppId) -> Unit,
    onOpenBestMatch: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val title = stringResource(R.string.all_apps_title)
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(TengwarMinimalTheme.colors.background)
            // These insets include the keyboard, so the field stays above it.
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .semantics { paneTitle = title },
    ) {
        AppList(uiState = uiState, onOpenApp = onOpenApp, modifier = Modifier.weight(1f))
        SearchField(
            state = query,
            onGo = onOpenBestMatch,
            modifier = Modifier.padding(8.dp),
        )
    }
}

/**
 * The apps of [uiState]. Every app goes from the top down. The results of a search go from the
 * bottom up, so the best match is always in the same place, next to the field and the keyboard.
 */
@Composable
private fun AppList(
    uiState: AllAppsUiState,
    onOpenApp: (AppId) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = TengwarMinimalTheme.colors
    val keyboard = LocalSoftwareKeyboardController.current
    // Each search starts from its best match.
    val listState = key(uiState.query) { rememberLazyListState() }
    SideEffect {
        // At its start, the list stays there when an app that goes first is installed. By itself,
        // it would stay on the app that was first, with the new one out of sight before it.
        if (listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset == 0) {
            listState.requestScrollToItem(0)
        }
    }
    LaunchedEffect(listState, keyboard) {
        snapshotFlow { listState.isScrollInProgress }
            .filter { it }
            .collect { keyboard?.hide() }
    }
    LazyColumn(
        modifier = modifier
            .fillMaxWidth()
            .fadeBottomEdge(listState, colors.background)
            // TalkBack says how many apps there are. By itself, the list would keep the number
            // that it had with the state before this one.
            .semantics { collectionInfo = CollectionInfo(uiState.apps.size, columnCount = 1) },
        state = listState,
        reverseLayout = uiState.isSearch,
    ) {
        itemsIndexed(items = uiState.apps, key = { _, app -> app.id.listKey() }) { index, app ->
            val isBestMatch = uiState.isSearch && index == 0
            AppRow(
                app = app,
                onClick = { onOpenApp(app.id) },
                color = if (uiState.isSearch && !isBestMatch) colors.muted else colors.onBackground,
                fontWeight = if (isBestMatch) FontWeight.SemiBold else null,
            )
        }
        if (uiState.isSearch && uiState.apps.isEmpty()) {
            item { NoAppsFound() }
        }
    }
}

/**
 * Fades the bottom edge of the list into the [background], where the field cuts a row short. The
 * fade goes away as the last row comes into view.
 */
private fun Modifier.fadeBottomEdge(listState: LazyListState, background: Color): Modifier =
    drawWithCache {
        val height = 40.dp.toPx()
        val top = size.height - height
        val brush = Brush.verticalGradient(
            colors = listOf(background.copy(alpha = 0f), background),
            startY = top,
            endY = size.height,
        )
        onDrawWithContent {
            drawContent()
            val hiddenBelow = listState.scrollIndicatorState
                ?.run { contentSize - viewportSize - scrollOffset } ?: 0
            drawRect(
                brush = brush,
                topLeft = Offset(0f, top),
                alpha = (hiddenBelow / height).coerceIn(0f, 1f),
            )
        }
    }

@Composable
private fun AppRow(
    app: InstalledApp,
    onClick: () -> Unit,
    color: Color,
    fontWeight: FontWeight?,
    modifier: Modifier = Modifier,
) {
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
            color = color,
            fontWeight = fontWeight,
            style = TengwarMinimalTheme.typography.appListItem,
        )
        when (app.profileType) {
            ProfileType.PERSONAL -> Unit
            ProfileType.CLONE -> ProfileTag(stringResource(R.string.all_apps_clone_tag))
            ProfileType.WORK -> ProfileTag(stringResource(R.string.all_apps_work_tag))
        }
    }
}

/** In place of the results. TalkBack says it as soon as it shows. */
@Composable
private fun NoAppsFound(modifier: Modifier = Modifier) {
    Text(
        text = stringResource(R.string.all_apps_no_results),
        modifier = modifier
            .padding(horizontal = 24.dp, vertical = 12.dp)
            .semantics { liveRegion = LiveRegionMode.Polite },
        color = TengwarMinimalTheme.colors.muted,
        style = TengwarMinimalTheme.typography.body,
    )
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

// Every app, and a search. The names are for the preview only and never reach users.
@PreviewLightDark
@Composable
private fun AllAppsScreenPreview(@PreviewParameter(QueryPreviewProvider::class) query: String) {
    val apps = listOf(
        "Calculator" to ProfileType.PERSONAL,
        "Calendar" to ProfileType.PERSONAL,
        "Calendar" to ProfileType.CLONE,
        "Calendar" to ProfileType.WORK,
        "Camera" to ProfileType.PERSONAL,
    ).map { (label, type) ->
        InstalledApp(AppId(label, "MainActivity", type.ordinal.toLong()), label, type)
    }
    TengwarMinimalTheme {
        AllAppsScreen(
            uiState = AllAppsUiState(apps, query),
            query = TextFieldState(query),
            onOpenApp = {},
            onOpenBestMatch = {},
        )
    }
}

private class QueryPreviewProvider : PreviewParameterProvider<String> {
    override val values = sequenceOf("", "ca")
}
