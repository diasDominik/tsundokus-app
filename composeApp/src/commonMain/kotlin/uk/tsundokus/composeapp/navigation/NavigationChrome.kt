package uk.tsundokus.composeapp.navigation

import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.window.core.layout.WindowSizeClass

/** Which navigation the shell shows around the current screen. */
sealed interface NavigationChrome {
    /** No tabs: the keyboard owns the bottom of the screen, or a task screen is open. */
    data object Hidden : NavigationChrome

    /**
     * The bar that floats over the content. [fabBesideBar] puts the Add order button next to the bar
     * instead of above it.
     */
    data class Floating(val fabBesideBar: Boolean) : NavigationChrome

    /** The adaptive scaffold's own bar, rail or drawer. */
    data class Suite(val type: NavigationSuiteType) : NavigationChrome
}

/**
 * @param suiteType What the adaptive scaffold would show for this window.
 * @param floatingSupported Whether this platform uses the floating bar at all.
 * @param hidden Whether the current screen hides the tabs.
 */
fun navigationChrome(
    windowSizeClass: WindowSizeClass,
    suiteType: NavigationSuiteType,
    floatingSupported: Boolean,
    hidden: Boolean,
): NavigationChrome =
    when {
        hidden -> NavigationChrome.Hidden

        floatingSupported && windowSizeClass.isPhoneSized() ->
            // In a wide window the detail pane fills the right side, and a button above the bar would
            // cover its actions. Beside the bar it sits in the strip the content already leaves free.
            NavigationChrome.Floating(
                fabBesideBar = windowSizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND),
            )

        else -> NavigationChrome.Suite(suiteType)
    }

// Compact in either direction: a phone held upright or on its side. An open foldable is medium width
// and height, so it gets the rail like a tablet.
private fun WindowSizeClass.isPhoneSized(): Boolean =
    !isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND) ||
        !isHeightAtLeastBreakpoint(WindowSizeClass.HEIGHT_DP_MEDIUM_LOWER_BOUND)
