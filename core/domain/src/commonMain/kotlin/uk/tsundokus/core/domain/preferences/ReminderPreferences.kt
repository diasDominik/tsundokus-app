package uk.tsundokus.core.domain.preferences

import kotlinx.coroutines.flow.Flow

enum class ReminderCategory {
    OVERDUE,
    DELAYED_DATE_REACHED,
    NEW_VOLUME_ANNOUNCED,
    OUT_THIS_MONTH,
}

/** Kept on the device, not the account: notifications are a per-phone choice. */
data class ReminderSettings(
    val enabled: Boolean = false,
    val overdue: Boolean = true,
    val delayedDateReached: Boolean = true,
    val newVolumes: Boolean = true,
    val outThisMonth: Boolean = true,
    val hour: Int = 9,
    val minute: Int = 0,
) {
    fun isOn(category: ReminderCategory): Boolean =
        when (category) {
            ReminderCategory.OVERDUE -> overdue
            ReminderCategory.DELAYED_DATE_REACHED -> delayedDateReached
            ReminderCategory.NEW_VOLUME_ANNOUNCED -> newVolumes
            ReminderCategory.OUT_THIS_MONTH -> outThisMonth
        }

    fun with(
        category: ReminderCategory,
        on: Boolean,
    ): ReminderSettings =
        when (category) {
            ReminderCategory.OVERDUE -> copy(overdue = on)
            ReminderCategory.DELAYED_DATE_REACHED -> copy(delayedDateReached = on)
            ReminderCategory.NEW_VOLUME_ANNOUNCED -> copy(newVolumes = on)
            ReminderCategory.OUT_THIS_MONTH -> copy(outThisMonth = on)
        }
}

interface ReminderPreferences {
    fun settings(): Flow<ReminderSettings>

    suspend fun update(settings: ReminderSettings)
}
