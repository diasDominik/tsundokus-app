package uk.tsundokus.features.settings.presentation.settings

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import tsundokuapp.features.settings.presentation.generated.resources.Res
import tsundokuapp.features.settings.presentation.generated.resources.nav_settings
import tsundokuapp.features.settings.presentation.generated.resources.settings_about
import tsundokuapp.features.settings.presentation.generated.resources.settings_about_caption
import tsundokuapp.features.settings.presentation.generated.resources.settings_appearance
import tsundokuapp.features.settings.presentation.generated.resources.settings_currency
import tsundokuapp.features.settings.presentation.generated.resources.settings_export
import tsundokuapp.features.settings.presentation.generated.resources.settings_export_caption
import tsundokuapp.features.settings.presentation.generated.resources.settings_footer
import tsundokuapp.features.settings.presentation.generated.resources.settings_oss_licenses
import tsundokuapp.features.settings.presentation.generated.resources.settings_oss_licenses_caption
import tsundokuapp.features.settings.presentation.generated.resources.settings_privacy_policy
import tsundokuapp.features.settings.presentation.generated.resources.settings_privacy_policy_caption
import tsundokuapp.features.settings.presentation.generated.resources.settings_reminders
import tsundokuapp.features.settings.presentation.generated.resources.settings_reminders_off
import tsundokuapp.features.settings.presentation.generated.resources.settings_reminders_on_at
import tsundokuapp.features.settings.presentation.generated.resources.settings_section_about
import tsundokuapp.features.settings.presentation.generated.resources.settings_section_preferences
import tsundokuapp.features.settings.presentation.generated.resources.settings_section_your_data
import tsundokuapp.features.settings.presentation.generated.resources.settings_sign_out
import tsundokuapp.features.settings.presentation.generated.resources.settings_theme_dark
import tsundokuapp.features.settings.presentation.generated.resources.settings_theme_light
import tsundokuapp.features.settings.presentation.generated.resources.settings_theme_system
import uk.tsundokus.core.designsystem.buttons.TsundokuButton
import uk.tsundokus.core.designsystem.buttons.TsundokuButtonStyle
import uk.tsundokus.core.designsystem.icon.TsundokuIcons
import uk.tsundokus.core.designsystem.preview.PreviewThemes
import uk.tsundokus.core.designsystem.spacer.VerticalSpacer
import uk.tsundokus.core.designsystem.theme.TsundokuTheme
import uk.tsundokus.core.domain.legal.LegalUrls
import uk.tsundokus.core.domain.preferences.AppCurrency
import uk.tsundokus.core.domain.preferences.ReminderSettings
import uk.tsundokus.core.domain.preferences.ThemeMode
import uk.tsundokus.core.presentation.currency.CurrencyField
import uk.tsundokus.core.presentation.util.ObserveAsEvents
import uk.tsundokus.features.settings.presentation.AppInfo

@Composable
fun SettingsRoot(
    onSignedOut: () -> Unit,
    accountName: String,
    accountEmail: String,
    onAccount: () -> Unit,
    onReminders: () -> Unit,
    onAbout: () -> Unit,
    onLicenses: () -> Unit,
    onExport: () -> Unit,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            SettingsEvent.SignedOut -> onSignedOut()
            is SettingsEvent.ShowMessage -> snackbarHostState.showSnackbar(event.message.asStringAsync())
        }
    }

    SettingsScreen(
        // Prefer the values supplied by the host (kept fresh from the session) and fall back to
        // whatever the ViewModel derived from SessionStorage.
        state =
            state.copy(
                accountName = accountName.ifBlank { state.accountName },
                accountEmail = accountEmail.ifBlank { state.accountEmail },
            ),
        onAction = viewModel::onAction,
        onAccount = onAccount,
        onReminders = onReminders,
        onAbout = onAbout,
        onLicenses = onLicenses,
        onExport = onExport,
        modifier = modifier,
    )
}

@Composable
internal fun SettingsScreen(
    state: SettingsState,
    onAction: (SettingsAction) -> Unit,
    onAccount: () -> Unit,
    onReminders: () -> Unit,
    onAbout: () -> Unit,
    onLicenses: () -> Unit,
    onExport: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SettingsPage(modifier = modifier) {
        Text(
            text = stringResource(Res.string.nav_settings),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(top = 12.dp),
        )
        VerticalSpacer(16.dp)
        AccountHeader(name = state.accountName, email = state.accountEmail, onClick = onAccount)

        SettingsSection(stringResource(Res.string.settings_section_preferences)) {
            AppearanceCard(theme = state.theme, onThemeSelected = { onAction(SettingsAction.ChangeTheme(it)) })
            CurrencyCard(
                currency = state.currency,
                suggested = state.suggestedCurrencies,
                onCurrencySelected = { onAction(SettingsAction.ChangeCurrency(it)) },
            )
            if (state.remindersSupported) {
                SettingsGroup {
                    SettingsRow(
                        icon = TsundokuIcons.Notifications,
                        title = stringResource(Res.string.settings_reminders),
                        subtitle = state.reminders.summary(),
                        onClick = onReminders,
                    )
                }
            }
        }

        SettingsSection(stringResource(Res.string.settings_section_your_data)) {
            SettingsGroup {
                SettingsRow(
                    icon = TsundokuIcons.Download,
                    title = stringResource(Res.string.settings_export),
                    subtitle = stringResource(Res.string.settings_export_caption),
                    onClick = onExport,
                )
            }
        }

        SettingsSection(stringResource(Res.string.settings_section_about)) {
            SettingsGroup {
                SettingsRow(
                    icon = TsundokuIcons.Info,
                    title = stringResource(Res.string.settings_about),
                    subtitle = stringResource(Res.string.settings_about_caption),
                    onClick = onAbout,
                )
                SettingsRowDivider()
                PrivacyPolicyRow()
                SettingsRowDivider()
                SettingsRow(
                    icon = TsundokuIcons.Description,
                    title = stringResource(Res.string.settings_oss_licenses),
                    subtitle = stringResource(Res.string.settings_oss_licenses_caption),
                    onClick = onLicenses,
                )
            }
        }

        VerticalSpacer(32.dp)
        TsundokuButton(
            text = stringResource(Res.string.settings_sign_out),
            onClick = { onAction(SettingsAction.SignOut) },
            style = TsundokuButtonStyle.DestructiveSecondary,
            leadingIcon = {
                Icon(
                    imageVector = TsundokuIcons.ExitToApp,
                    contentDescription = null,
                    modifier = Modifier.size(SETTINGS_ICON_SIZE),
                )
            },
            modifier = Modifier.fillMaxWidth(),
        )
        VerticalSpacer(16.dp)
        Text(
            text = stringResource(Res.string.settings_footer, AppInfo.NAME, AppInfo.VERSION),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        VerticalSpacer(24.dp)
    }
}

@Composable
private fun ReminderSettings.summary(): String =
    if (enabled) {
        stringResource(
            Res.string.settings_reminders_on_at,
            "${hour.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}",
        )
    } else {
        stringResource(Res.string.settings_reminders_off)
    }

/**
 * The policy is a document hosted outside the app, so this row leaves it — which the chevron alone
 * cannot say. The subtitle names the destination, so the row still reads like its siblings without
 * misleading about where it goes.
 */
@Composable
private fun PrivacyPolicyRow() {
    val uriHandler = LocalUriHandler.current
    SettingsRow(
        icon = TsundokuIcons.Shield,
        title = stringResource(Res.string.settings_privacy_policy),
        subtitle = stringResource(Res.string.settings_privacy_policy_caption),
        onClick = { uriHandler.openUri(LegalUrls.PRIVACY_POLICY) },
    )
}

@Composable
private fun AppearanceCard(
    theme: ThemeMode,
    onThemeSelected: (ThemeMode) -> Unit,
) {
    val options = listOf(ThemeMode.SYSTEM, ThemeMode.LIGHT, ThemeMode.DARK)
    PreferenceCard(title = stringResource(Res.string.settings_appearance)) {
        SegmentedControl(
            options =
                listOf(
                    stringResource(Res.string.settings_theme_system),
                    stringResource(Res.string.settings_theme_light),
                    stringResource(Res.string.settings_theme_dark),
                ),
            selectedIndex = options.indexOf(theme).coerceAtLeast(0),
            onSelect = { index -> onThemeSelected(options[index]) },
        )
    }
}

@Composable
private fun CurrencyCard(
    currency: AppCurrency,
    suggested: List<AppCurrency>,
    onCurrencySelected: (AppCurrency) -> Unit,
) {
    PreferenceCard(title = stringResource(Res.string.settings_currency)) {
        CurrencyField(currency = currency, onSelect = onCurrencySelected, suggested = suggested)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    SingleChoiceSegmentedButtonRow(modifier = modifier.fillMaxWidth()) {
        options.forEachIndexed { index, label ->
            SegmentedButton(
                selected = index == selectedIndex,
                onClick = { onSelect(index) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size),
            ) {
                Text(text = label, maxLines = 1)
            }
        }
    }
}

@PreviewThemes
@Composable
private fun SettingsScreenPreview() {
    TsundokuTheme {
        Surface {
            SettingsScreen(
                state =
                    SettingsState(
                        accountName = "Akira Toriyama",
                        accountEmail = "akira@example.com",
                        theme = ThemeMode.DARK,
                        currency = AppCurrency.USD,
                    ),
                onAction = {},
                onAccount = {},
                onReminders = {},
                onAbout = {},
                onLicenses = {},
                onExport = {},
            )
        }
    }
}
