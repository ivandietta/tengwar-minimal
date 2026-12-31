package io.github.ivandietta.tengwarminimal.home

import io.github.ivandietta.tengwarminimal.core.platform.time.ClockTime

/** What Home shows: the clock and the date, and the hint at the swipe that opens All apps. */
data class HomeUiState(val clockTime: ClockTime, val showSwipeUpHint: Boolean = false)
