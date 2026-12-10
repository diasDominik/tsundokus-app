package uk.tsundokus.features.settings.presentation.passkeys

import uk.tsundokus.features.settings.domain.passkeys.Passkey

data class PasskeysState(
    val passkeys: List<Passkey> = emptyList(),
    val isLoading: Boolean = true,
    val isEnrolling: Boolean = false,
    val removing: Passkey? = null,
)
