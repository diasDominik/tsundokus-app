package uk.tsundokus.features.settings.presentation.reminders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel
import uk.tsundokus.core.domain.preferences.ReminderPreferences
import uk.tsundokus.core.domain.preferences.ReminderSettings
import kotlin.time.Duration.Companion.seconds

@KoinViewModel
class RemindersViewModel(
    private val reminderPreferences: ReminderPreferences,
) : ViewModel() {
    private val notificationsBlocked = MutableStateFlow(false)

    val state: StateFlow<RemindersState> =
        combine(reminderPreferences.settings(), notificationsBlocked, ::RemindersState)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5.seconds),
                initialValue = RemindersState(),
            )

    fun onAction(action: RemindersAction) {
        when (action) {
            is RemindersAction.SetEnabled -> update { it.copy(enabled = action.enabled) }
            RemindersAction.NotificationsBlocked -> notificationsBlocked.value = true
            is RemindersAction.SetCategory -> update { it.with(action.category, action.on) }
            is RemindersAction.SetTime -> update { it.copy(hour = action.hour, minute = action.minute) }
        }
    }

    private fun update(change: (ReminderSettings) -> ReminderSettings) {
        viewModelScope.launch {
            val updated = change(reminderPreferences.settings().first())
            // Reminders on means permission was just granted, so any earlier refusal is over.
            if (updated.enabled) notificationsBlocked.value = false
            reminderPreferences.update(updated)
        }
    }
}
