package uk.tsundokus.core.domain.preferences

import kotlinx.coroutines.flow.Flow

/** Kept on the device, not the account: notifications are a per-phone choice. */
data class ReminderSettings(
    val enabled: Boolean = false,
    val overdue: Boolean = true,
    val delayedDateReached: Boolean = true,
    val newVolumes: Boolean = true,
    val outThisMonth: Boolean = true,
    val hour: Int = 9,
    val minute: Int = 0,
)

interface ReminderPreferences {
    fun settings(): Flow<ReminderSettings>

    suspend fun update(settings: ReminderSettings)
}
