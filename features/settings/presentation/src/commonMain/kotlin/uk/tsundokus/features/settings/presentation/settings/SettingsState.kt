package uk.tsundokus.features.settings.presentation.settings

import uk.tsundokus.core.domain.preferences.AppCurrency
import uk.tsundokus.core.domain.preferences.ReminderSettings
import uk.tsundokus.core.domain.preferences.ThemeMode
import uk.tsundokus.core.presentation.notifications.areRemindersSupported

data class SettingsState(
    val accountName: String = "",
    val accountEmail: String = "",
    val theme: ThemeMode = ThemeMode.SYSTEM,
    val currency: AppCurrency = AppCurrency.EUR,
    val suggestedCurrencies: List<AppCurrency> = emptyList(),
    val reminders: ReminderSettings = ReminderSettings(),
    val remindersSupported: Boolean = areRemindersSupported(),
    val notificationsBlocked: Boolean = false,
)
