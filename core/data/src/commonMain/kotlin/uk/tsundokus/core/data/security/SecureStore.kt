package uk.tsundokus.core.data.security

import eu.anifantakis.lib.ksafe.KSafe
import eu.anifantakis.lib.ksafe.invoke
import org.koin.core.annotation.Named
import org.koin.core.annotation.Single

// Owns the vault wiring so storage classes don't each reference `@Named("vault")`.
@Single
class SecureStore(
    @Named("vault") @PublishedApi internal val vault: KSafe,
) {
    inline operator fun <reified T> invoke(
        default: T,
        key: String,
    ) = vault(default, key)

    /**
     * Cache-aware suspend read for [key]. Unlike the synchronous property delegate,
     * this awaits KSafe's cache (which warms asynchronously on web) before reading,
     * so a freshly-launched app reliably sees a previously persisted value.
     */
    suspend inline fun <reified T> load(
        default: T,
        key: String,
    ): T = vault.get(key, default)
}
