package uk.tsundokus.features.orders.presentation.reminders

import uk.tsundokus.core.domain.preferences.ReminderCategory

data class Reminder(
    val id: String,
    val date: String,
    val title: String,
    val body: String,
    val deepLink: String,
    val category: ReminderCategory,
)

interface ReminderScheduler {
    suspend fun replaceAll(
        reminders: List<Reminder>,
        hour: Int,
        minute: Int,
    )
}
