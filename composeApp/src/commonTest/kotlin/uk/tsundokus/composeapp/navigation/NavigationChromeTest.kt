package uk.tsundokus.composeapp.navigation

import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.window.core.layout.WindowSizeClass
import kotlin.test.Test
import kotlin.test.assertEquals

class NavigationChromeTest {
    private fun chrome(
        widthDp: Int,
        heightDp: Int,
        suiteType: NavigationSuiteType = NavigationSuiteType.NavigationRail,
        floatingSupported: Boolean = true,
        hidden: Boolean = false,
    ) = navigationChrome(WindowSizeClass(widthDp, heightDp), suiteType, floatingSupported, hidden)

    @Test
    fun phoneUprightFloatsWithButtonAboveTheBar() {
        assertEquals(NavigationChrome.Floating(fabBesideBar = false), chrome(PHONE_SHORT, PHONE_LONG))
    }

    @Test
    fun phoneOnItsSideFloatsWithButtonBesideTheBar() {
        assertEquals(NavigationChrome.Floating(fabBesideBar = true), chrome(PHONE_LONG, PHONE_SHORT))
    }

    @Test
    fun openFoldableGetsTheRail() {
        assertEquals(NavigationChrome.Suite(NavigationSuiteType.NavigationRail), chrome(FOLD_OPEN_WIDTH, FOLD_OPEN_HEIGHT))
    }

    @Test
    fun tabletGetsTheRailInBothOrientations() {
        assertEquals(NavigationChrome.Suite(NavigationSuiteType.NavigationRail), chrome(TABLET_LONG, TABLET_SHORT))
        assertEquals(NavigationChrome.Suite(NavigationSuiteType.NavigationRail), chrome(TABLET_SHORT, TABLET_LONG))
    }

    @Test
    fun platformWithoutFloatingKeepsTheSuiteOnAPhoneSizedWindow() {
        val suite = NavigationSuiteType.ShortNavigationBarCompact
        assertEquals(
            NavigationChrome.Suite(suite),
            chrome(PHONE_SHORT, PHONE_LONG, suiteType = suite, floatingSupported = false),
        )
    }

    @Test
    fun hiddenWinsOverEveryWindowSize() {
        assertEquals(NavigationChrome.Hidden, chrome(PHONE_SHORT, PHONE_LONG, hidden = true))
        assertEquals(NavigationChrome.Hidden, chrome(TABLET_LONG, TABLET_SHORT, hidden = true))
    }

    private companion object {
        const val PHONE_SHORT = 412
        const val PHONE_LONG = 915
        const val FOLD_OPEN_WIDTH = 840
        const val FOLD_OPEN_HEIGHT = 900
        const val TABLET_LONG = 1280
        const val TABLET_SHORT = 800
    }
}
