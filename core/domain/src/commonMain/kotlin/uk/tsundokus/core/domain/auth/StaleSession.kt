package uk.tsundokus.core.domain.auth

import kotlinx.serialization.Serializable

/**
 * Recorded before [SessionStorage] is cleared: the local cache is only safe to keep if this same account
 * ([userId]) signs in again.
 */
@Serializable
data class StaleSession(
    val userId: String,
    val email: String,
    val username: String,
    val userType: UserType,
)
