package uk.tsundokus.core.presentation.notifications

import androidx.compose.runtime.Composable
import uk.tsundokus.core.domain.preferences.ReminderCategory

/**
 * Whether this platform can show a notification at a set time while the app is closed. Android and
 * iOS can; desktop and the web can only while the app is open, so they don't offer reminders.
 */
expect fun areRemindersSupported(): Boolean

interface NotificationPermissionRequester {
    fun request(onResult: (granted: Boolean) -> Unit)

    fun openSystemSettings()

    // Android only: elsewhere a category has no settings of its own.
    val canOpenCategorySettings: Boolean get() = false

    fun openCategorySettings(category: ReminderCategory) = openSystemSettings()
}

@Composable
expect fun rememberNotificationPermissionRequester(): NotificationPermissionRequester
