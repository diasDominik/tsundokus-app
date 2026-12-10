package uk.tsundokus.core.presentation.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import org.jetbrains.compose.resources.getString
import uk.tsundokus.core.domain.preferences.ReminderCategory

val ReminderCategory.channelId: String
    get() =
        when (this) {
            ReminderCategory.OVERDUE -> "reminders_overdue"
            ReminderCategory.DELAYED_DATE_REACHED -> "reminders_delayed"
            ReminderCategory.NEW_VOLUME_ANNOUNCED -> "reminders_new_volume"
            ReminderCategory.OUT_THIS_MONTH -> "reminders_out_this_month"
        }

// The one channel every reminder used before they had categories.
private const val LEGACY_CHANNEL_ID = "reminders"

/**
 * One channel per category, so sound, importance and pop-ups can be set for each in the system settings.
 * Idempotent: creating an existing channel only updates its name and description, which keeps them in the
 * device's current language.
 */
suspend fun ensureReminderChannels(context: Context) {
    val manager = context.getSystemService(NotificationManager::class.java)
    manager.deleteNotificationChannel(LEGACY_CHANNEL_ID)
    manager.createNotificationChannels(
        ReminderCategory.entries.map { category ->
            NotificationChannel(
                category.channelId,
                getString(category.titleRes),
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply { description = getString(category.captionRes) }
        },
    )
}
