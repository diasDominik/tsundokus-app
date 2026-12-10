package uk.tsundokus.core.domain.auth

import kotlinx.coroutines.flow.StateFlow

interface SessionStorage {
    val authState: StateFlow<AuthInfo?>

    fun get(): AuthInfo?

    fun set(info: AuthInfo?)

    /**
     * Awaits the secure store's cache, which warms asynchronously on web, before reading: [get] can return
     * null until then, which would drop a logged-in user back to sign-in.
     */
    suspend fun load(): AuthInfo?
}
