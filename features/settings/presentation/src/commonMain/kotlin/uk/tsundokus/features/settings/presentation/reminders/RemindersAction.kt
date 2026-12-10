package uk.tsundokus.features.settings.presentation.reminders

import uk.tsundokus.core.domain.preferences.ReminderCategory

sealed interface RemindersAction {
    /** Switching on only arrives once notification permission is granted. */
    data class SetEnabled(val enabled: Boolean) : RemindersAction

    data object NotificationsBlocked : RemindersAction

    data class SetCategory(
        val category: ReminderCategory,
        val on: Boolean,
    ) : RemindersAction

    data class SetTime(
        val hour: Int,
        val minute: Int,
    ) : RemindersAction
}
