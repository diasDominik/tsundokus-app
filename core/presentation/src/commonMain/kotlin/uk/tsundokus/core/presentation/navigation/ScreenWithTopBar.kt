package uk.tsundokus.core.presentation.navigation

import uk.tsundokus.core.presentation.util.UiText

interface ScreenWithTopBar {
    val topBarTitle: UiText
    val topBarAction: TopBarAction get() = TopBarAction.Back
}

enum class TopBarAction {
    Back,
    Close,
}
