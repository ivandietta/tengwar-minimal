package io.github.ivandietta.tengwarminimal.allapps

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.hintText
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import io.github.ivandietta.tengwarminimal.R
import io.github.ivandietta.tengwarminimal.core.designsystem.icon.TengwarIcons
import io.github.ivandietta.tengwarminimal.core.designsystem.theme.TengwarMinimalTheme

/**
 * The search field of All apps (design spec, section 4.2), with the text of [state]. Its keyboard
 * opens with the screen, and [onGo] is its Go key. When the user leaves, for an app or for Home, it
 * closes, and it is still closed when they come back.
 */
@Composable
internal fun SearchField(state: TextFieldState, onGo: () -> Unit, modifier: Modifier = Modifier) {
    val colors = TengwarMinimalTheme.colors
    val textStyle = TengwarMinimalTheme.typography.appListItem
    val hint = stringResource(R.string.all_apps_search_hint)
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val focusRequester = remember { FocusRequester() }
    var isNew by rememberSaveable { mutableStateOf(true) }
    LaunchedEffect(focusRequester) {
        if (isNew) focusRequester.requestFocus()
        isNew = false
    }
    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) { keyboard?.hide() }
    // Only now, out of sight: a keyboard that loses its field while it closes can change its layout
    // and cover this one.
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { focusManager.clearFocus() }
    BasicTextField(
        state = state,
        modifier = modifier
            .fillMaxWidth()
            .focusRequester(focusRequester)
            .semantics { hintText = hint },
        textStyle = textStyle.copy(color = colors.onBackground),
        // The name of an app is often a word that the keyboard would correct.
        keyboardOptions = KeyboardOptions(autoCorrectEnabled = false, imeAction = ImeAction.Go),
        onKeyboardAction = { onGo() },
        lineLimits = TextFieldLineLimits.SingleLine,
        cursorBrush = SolidColor(colors.onBackground),
        decorator = { innerTextField ->
            Row(
                modifier = Modifier
                    .background(colors.groupSurface, CircleShape)
                    .heightIn(min = 56.dp)
                    .padding(start = 16.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    if (state.text.isEmpty()) {
                        Text(
                            text = hint,
                            modifier = Modifier.semantics { hideFromAccessibility() },
                            color = colors.muted,
                            style = textStyle,
                        )
                    }
                    innerTextField()
                }
                if (state.text.isNotEmpty()) {
                    ClearButton(
                        onClick = {
                            state.clearText()
                            focusRequester.requestFocus()
                            // The focus opens the keyboard only if the field didn't have it yet.
                            keyboard?.show()
                        },
                    )
                }
            }
        },
    )
}

@Composable
private fun ClearButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    IconButton(onClick = onClick, modifier = modifier) {
        Icon(
            painter = TengwarIcons.clear,
            contentDescription = stringResource(R.string.all_apps_clear_search),
            tint = TengwarMinimalTheme.colors.muted,
        )
    }
}
