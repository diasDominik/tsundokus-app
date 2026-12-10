package uk.tsundokus.core.domain.auth

import kotlinx.coroutines.flow.StateFlow

/** A set record is what tells an expired session from a deliberate sign-out: only the former keeps the cache. */
interface StaleSessionStore {
    val state: StateFlow<StaleSession?>

    fun get(): StaleSession?

    fun set(session: StaleSession?)

    fun clear()
}
