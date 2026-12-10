package uk.tsundokus.features.settings.presentation.reminders

import uk.tsundokus.core.domain.preferences.ReminderSettings

data class RemindersState(
    val reminders: ReminderSettings = ReminderSettings(),
    val notificationsBlocked: Boolean = false,
)
