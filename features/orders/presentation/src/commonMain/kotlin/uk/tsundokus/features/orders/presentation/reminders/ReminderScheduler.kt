package uk.tsundokus.features.orders.presentation.reminders

data class Reminder(
    val id: String,
    val date: String,
    val title: String,
    val body: String,
    val deepLink: String,
)

interface ReminderScheduler {
    suspend fun replaceAll(
        reminders: List<Reminder>,
        hour: Int,
        minute: Int,
    )
}
