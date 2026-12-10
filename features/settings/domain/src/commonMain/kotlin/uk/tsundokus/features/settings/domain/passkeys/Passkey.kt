package uk.tsundokus.features.settings.domain.passkeys

data class Passkey(
    val credentialId: String,
    val label: String?,
    val createdAt: String,
    val lastUsedAt: String?,
)
