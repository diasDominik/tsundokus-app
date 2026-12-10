package uk.tsundokus.features.settings.presentation.reminders

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import tsundokuapp.features.settings.presentation.generated.resources.Res
import tsundokuapp.features.settings.presentation.generated.resources.settings_reminders_blocked
import tsundokuapp.features.settings.presentation.generated.resources.settings_reminders_enabled
import tsundokuapp.features.settings.presentation.generated.resources.settings_reminders_open_settings
import tsundokuapp.features.settings.presentation.generated.resources.settings_reminders_section_categories
import tsundokuapp.features.settings.presentation.generated.resources.settings_reminders_sound_cd
import tsundokuapp.features.settings.presentation.generated.resources.settings_reminders_time
import tsundokuapp.features.settings.presentation.generated.resources.settings_reminders_time_cancel
import tsundokuapp.features.settings.presentation.generated.resources.settings_reminders_time_confirm
import uk.tsundokus.core.designsystem.icon.TsundokuIcons
import uk.tsundokus.core.designsystem.preview.PreviewThemes
import uk.tsundokus.core.designsystem.spacer.HorizontalSpacer
import uk.tsundokus.core.designsystem.spacer.VerticalSpacer
import uk.tsundokus.core.designsystem.theme.TsundokuTheme
import uk.tsundokus.core.domain.preferences.ReminderCategory
import uk.tsundokus.core.domain.preferences.ReminderSettings
import uk.tsundokus.core.presentation.notifications.NotificationPermissionRequester
import uk.tsundokus.core.presentation.notifications.captionRes
import uk.tsundokus.core.presentation.notifications.rememberNotificationPermissionRequester
import uk.tsundokus.core.presentation.notifications.titleRes
import uk.tsundokus.features.settings.presentation.settings.SETTINGS_ICON_SIZE
import uk.tsundokus.features.settings.presentation.settings.SettingsGroup
import uk.tsundokus.features.settings.presentation.settings.SettingsPage
import uk.tsundokus.features.settings.presentation.settings.SettingsRowDivider
import uk.tsundokus.features.settings.presentation.settings.SettingsSection

@Composable
fun RemindersRoot(
    modifier: Modifier = Modifier,
    viewModel: RemindersViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    RemindersScreen(
        state = state,
        permission = rememberNotificationPermissionRequester(),
        onAction = viewModel::onAction,
        modifier = modifier,
    )
}

// Notification permission is asked for when reminders are switched on here, never before.
@Composable
internal fun RemindersScreen(
    state: RemindersState,
    permission: NotificationPermissionRequester,
    onAction: (RemindersAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val reminders = state.reminders
    SettingsPage(modifier = modifier) {
        SettingsSection(title = null, top = 8.dp) {
            SettingsGroup {
                SwitchRow(
                    title = stringResource(Res.string.settings_reminders_enabled),
                    checked = reminders.enabled,
                    onCheckedChange = { enabled ->
                        if (enabled) {
                            permission.request { granted ->
                                onAction(
                                    if (granted) {
                                        RemindersAction.SetEnabled(
                                            true,
                                        )
                                    } else {
                                        RemindersAction.NotificationsBlocked
                                    },
                                )
                            }
                        } else {
                            onAction(RemindersAction.SetEnabled(false))
                        }
                    },
                )
                if (state.notificationsBlocked) {
                    Column(modifier = Modifier.padding(start = 4.dp, end = 4.dp, bottom = 4.dp)) {
                        Text(
                            text = stringResource(Res.string.settings_reminders_blocked),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(horizontal = 12.dp),
                        )
                        TextButton(onClick = permission::openSystemSettings) {
                            Text(stringResource(Res.string.settings_reminders_open_settings))
                        }
                    }
                }
                SettingsRowDivider(start = 16.dp)
                TimeRow(
                    hour = reminders.hour,
                    minute = reminders.minute,
                    enabled = reminders.enabled,
                    onTimeSelected = { hour, minute -> onAction(RemindersAction.SetTime(hour, minute)) },
                )
            }
        }

        SettingsSection(stringResource(Res.string.settings_reminders_section_categories)) {
            SettingsGroup {
                ReminderCategory.entries.forEachIndexed { index, category ->
                    if (index > 0) SettingsRowDivider(start = 16.dp)
                    SwitchRow(
                        title = stringResource(category.titleRes),
                        caption = stringResource(category.captionRes),
                        checked = reminders.isOn(category),
                        enabled = reminders.enabled,
                        onCheckedChange = { onAction(RemindersAction.SetCategory(category, it)) },
                        onOpenSettings =
                            if (permission.canOpenCategorySettings) {
                                { permission.openCategorySettings(category) }
                            } else {
                                null
                            },
                    )
                }
            }
        }

        VerticalSpacer(24.dp)
    }
}

@Composable
private fun SwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    caption: String? = null,
    enabled: Boolean = true,
    onOpenSettings: (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = if (enabled) 1f else DISABLED_ALPHA),
            )
            caption?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(
                            alpha = if (enabled) 1f else DISABLED_ALPHA,
                        ),
                )
            }
        }
        if (onOpenSettings != null) {
            IconButton(onClick = onOpenSettings, enabled = enabled) {
                Icon(
                    imageVector = TsundokuIcons.Settings,
                    contentDescription = stringResource(Res.string.settings_reminders_sound_cd, title),
                    tint =
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(
                            alpha = if (enabled) 1f else DISABLED_ALPHA,
                        ),
                    modifier = Modifier.size(SETTINGS_ICON_SIZE),
                )
            }
            HorizontalSpacer(4.dp)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange, enabled = enabled)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimeRow(
    hour: Int,
    minute: Int,
    enabled: Boolean,
    onTimeSelected: (hour: Int, minute: Int) -> Unit,
) {
    var picking by rememberSaveable { mutableStateOf(false) }
    val alpha = if (enabled) 1f else DISABLED_ALPHA
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable(enabled = enabled) { picking = true }
                .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(Res.string.settings_reminders_time),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = alpha),
            modifier = Modifier.weight(1f),
        )
        Text(
            text = "${hour.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.primary.copy(alpha = alpha),
        )
    }
    if (picking) {
        // The picker follows the device's 12/24-hour setting on its own.
        val pickerState = rememberTimePickerState(initialHour = hour, initialMinute = minute)
        AlertDialog(
            onDismissRequest = { picking = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        picking = false
                        onTimeSelected(pickerState.hour, pickerState.minute)
                    },
                ) { Text(stringResource(Res.string.settings_reminders_time_confirm)) }
            },
            dismissButton = {
                TextButton(
                    onClick = { picking = false },
                ) { Text(stringResource(Res.string.settings_reminders_time_cancel)) }
            },
            text = { TimePicker(state = pickerState) },
        )
    }
}

// Material's own alpha for disabled content.
private const val DISABLED_ALPHA = 0.38f

@PreviewThemes
@Composable
private fun RemindersScreenPreview() {
    TsundokuTheme {
        Surface {
            RemindersScreen(
                state = RemindersState(reminders = ReminderSettings(enabled = true, outThisMonth = false)),
                permission =
                    object : NotificationPermissionRequester {
                        override fun request(onResult: (granted: Boolean) -> Unit) = onResult(true)

                        override fun openSystemSettings() = Unit

                        override val canOpenCategorySettings = true
                    },
                onAction = {},
            )
        }
    }
}
