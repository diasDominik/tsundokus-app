package uk.tsundokus.features.authentication.presentation.login

import uk.tsundokus.core.presentation.util.UiText

sealed interface LoginEvent {
    data object LoginSuccess : LoginEvent

    /** The authenticator is reached through a composable-scoped client, so the ceremony belongs to the screen. */
    data class RunPasskeyCeremony(val optionsJson: String) : LoginEvent

    data class LoginFailure(val error: UiText) : LoginEvent
}
