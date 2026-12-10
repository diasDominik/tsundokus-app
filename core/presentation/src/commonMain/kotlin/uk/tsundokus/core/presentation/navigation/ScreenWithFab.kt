package uk.tsundokus.core.presentation.navigation

interface ScreenWithFab {
    val fabAction: FabAction
}

sealed interface FabAction {
    data object AddOrder : FabAction
}
