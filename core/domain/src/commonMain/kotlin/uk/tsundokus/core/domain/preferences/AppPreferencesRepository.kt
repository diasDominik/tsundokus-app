package uk.tsundokus.core.domain.preferences

import kotlinx.coroutines.flow.Flow

/**
 * Currency is owned by the server but mirrored here, so every feature can read it without depending on
 * settings, and it survives a restart.
 */
interface AppPreferencesRepository {
    fun themeMode(): Flow<ThemeMode>

    suspend fun setThemeMode(mode: ThemeMode)

    fun currency(): Flow<AppCurrency>

    suspend fun setCurrency(currency: AppCurrency)
}
