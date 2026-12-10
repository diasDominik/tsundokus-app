package uk.tsundokus.core.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Room a scrolling screen leaves below its last item for a navigation bar that floats over it. Content
 * scrolls underneath the bar, so without this the end of every list would stay hidden behind it.
 */
val LocalBottomBarClearance = compositionLocalOf { 0.dp }

@Composable
fun bottomBarClearance(): Dp = LocalBottomBarClearance.current
