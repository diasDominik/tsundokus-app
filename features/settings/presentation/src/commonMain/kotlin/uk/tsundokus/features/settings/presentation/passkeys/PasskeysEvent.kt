package uk.tsundokus.features.settings.presentation.passkeys

import uk.tsundokus.core.presentation.util.UiText

sealed interface PasskeysEvent {
    /** The authenticator is reached through a composable-scoped client, so the ceremony belongs to the screen. */
    data class RunEnrolmentCeremony(val optionsJson: String) : PasskeysEvent

    data class ShowMessage(val message: UiText) : PasskeysEvent
}
