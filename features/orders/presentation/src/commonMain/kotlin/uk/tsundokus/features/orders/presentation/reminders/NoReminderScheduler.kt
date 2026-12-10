package uk.tsundokus.features.orders.presentation.reminders

internal object NoReminderScheduler : ReminderScheduler {
    override suspend fun replaceAll(
        reminders: List<Reminder>,
        hour: Int,
        minute: Int,
    ) = Unit
}
