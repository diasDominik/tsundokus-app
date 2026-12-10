package uk.tsundokus.composeapp.navigation

import androidx.compose.runtime.Composable

/**
 * Only web does something: it wires the browser's Back button to [onBack]. With [enabled] false it traps
 * Back and stays in the app instead of unloading it. Android's back is already handled by `NavDisplay`.
 */
@Composable
expect fun PlatformBackHandler(
    enabled: Boolean,
    onBack: () -> Unit,
)
