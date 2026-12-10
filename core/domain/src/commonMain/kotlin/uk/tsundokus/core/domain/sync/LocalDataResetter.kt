package uk.tsundokus.core.domain.sync

/**
 * Lives in `core.domain` because settings and sign-in both need it, and neither may depend on
 * `:features:orders:*`.
 */
interface LocalDataResetter {
    suspend fun resetLocalData()
}
