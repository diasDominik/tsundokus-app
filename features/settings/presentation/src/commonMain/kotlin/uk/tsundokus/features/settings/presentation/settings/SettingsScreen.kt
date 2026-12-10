package uk.tsundokus.features.settings.presentation.settings
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import tsundokuapp.features.settings.presentation.generated.resources.Res
import tsundokuapp.features.settings.presentation.generated.resources.nav_settings
import tsundokuapp.features.settings.presentation.generated.resources.settings_about
import tsundokuapp.features.settings.presentation.generated.resources.settings_about_caption
import tsundokuapp.features.settings.presentation.generated.resources.settings_account_fallback
import tsundokuapp.features.settings.presentation.generated.resources.settings_appearance
import tsundokuapp.features.settings.presentation.generated.resources.settings_change_email
import tsundokuapp.features.settings.presentation.generated.resources.settings_change_email_caption
import tsundokuapp.features.settings.presentation.generated.resources.settings_change_password
import tsundokuapp.features.settings.presentation.generated.resources.settings_change_password_caption
import tsundokuapp.features.settings.presentation.generated.resources.settings_currency
import tsundokuapp.features.settings.presentation.generated.resources.settings_delete_account
import tsundokuapp.features.settings.presentation.generated.resources.settings_delete_account_caption
import tsundokuapp.features.settings.presentation.generated.resources.settings_edit
import tsundokuapp.features.settings.presentation.generated.resources.settings_export
import tsundokuapp.features.settings.presentation.generated.resources.settings_export_caption
import tsundokuapp.features.settings.presentation.generated.resources.settings_footer
import tsundokuapp.features.settings.presentation.generated.resources.settings_oss_licenses
import tsundokuapp.features.settings.presentation.generated.resources.settings_oss_licenses_caption
import tsundokuapp.features.settings.presentation.generated.resources.settings_passkeys
import tsundokuapp.features.settings.presentation.generated.resources.settings_passkeys_caption
import tsundokuapp.features.settings.presentation.generated.resources.settings_privacy_policy
import tsundokuapp.features.settings.presentation.generated.resources.settings_privacy_policy_caption
import tsundokuapp.features.settings.presentation.generated.resources.settings_section_about
import tsundokuapp.features.settings.presentation.generated.resources.settings_section_account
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
import uk.tsundokus.core.designsystem.spacer.HorizontalSpacer
import uk.tsundokus.core.designsystem.spacer.VerticalSpacer
import uk.tsundokus.core.designsystem.theme.TsundokuTheme
import uk.tsundokus.core.domain.legal.LegalUrls
import uk.tsundokus.core.domain.preferences.AppCurrency
import uk.tsundokus.core.domain.preferences.ThemeMode
import uk.tsundokus.core.presentation.currency.CurrencyField
import uk.tsundokus.core.presentation.util.ObserveAsEvents
import uk.tsundokus.features.settings.presentation.AppInfo

@Composable
fun SettingsRoot(
    onSignedOut: () -> Unit,
    accountName: String,
    accountEmail: String,
    onEditProfile: () -> Unit,
    onChangeEmail: () -> Unit,
    onChangePassword: () -> Unit,
    onPasskeys: () -> Unit,
    onDeleteAccount: () -> Unit,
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
        onEditProfile = onEditProfile,
        onChangeEmail = onChangeEmail,
        onChangePassword = onChangePassword,
        onPasskeys = onPasskeys,
        onDeleteAccount = onDeleteAccount,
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
    onEditProfile: () -> Unit,
    onChangeEmail: () -> Unit,
    onChangePassword: () -> Unit,
    onPasskeys: () -> Unit,
    onDeleteAccount: () -> Unit,
    onAbout: () -> Unit,
    onLicenses: () -> Unit,
    onExport: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier =
                Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
        ) {
            Text(
                text = stringResource(Res.string.nav_settings),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = 12.dp),
            )
            VerticalSpacer(16.dp)
            AccountHeaderCard(
                name = state.accountName,
                email = state.accountEmail,
                onEdit = onEditProfile,
            )

            SettingsSection(stringResource(Res.string.settings_section_account)) {
                SettingsGroup {
                    SettingsRow(
                        icon = TsundokuIcons.Email,
                        title = stringResource(Res.string.settings_change_email),
                        subtitle =
                            state.accountEmail.ifBlank {
                                stringResource(Res.string.settings_change_email_caption)
                            },
                        onClick = onChangeEmail,
                    )
                    SettingsRowDivider()
                    SettingsRow(
                        icon = TsundokuIcons.Lock,
                        title = stringResource(Res.string.settings_change_password),
                        subtitle = stringResource(Res.string.settings_change_password_caption),
                        onClick = onChangePassword,
                    )
                    SettingsRowDivider()
                    SettingsRow(
                        icon = TsundokuIcons.Key,
                        title = stringResource(Res.string.settings_passkeys),
                        subtitle = stringResource(Res.string.settings_passkeys_caption),
                        onClick = onPasskeys,
                    )
                    SettingsRowDivider()
                    SettingsRow(
                        icon = TsundokuIcons.Delete,
                        title = stringResource(Res.string.settings_delete_account),
                        subtitle = stringResource(Res.string.settings_delete_account_caption),
                        onClick = onDeleteAccount,
                        destructive = true,
                    )
                }
            }

            SettingsSection(stringResource(Res.string.settings_section_preferences)) {
                AppearanceCard(theme = state.theme, onThemeSelected = { onAction(SettingsAction.ChangeTheme(it)) })
                CurrencyCard(
                    currency = state.currency,
                    suggested = state.suggestedCurrencies,
                    onCurrencySelected = { onAction(SettingsAction.ChangeCurrency(it)) },
                )
                if (state.remindersSupported) {
                    RemindersCard(
                        reminders = state.reminders,
                        notificationsBlocked = state.notificationsBlocked,
                        onAction = onAction,
                    )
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
}

/** One icon size for every row, chevron and button on this screen. */
private val SETTINGS_ICON_SIZE = 20.dp

/**
 * A labelled block of settings. The label sits closer to its own block (8) than to the block above
 * it (24), so each section reads as one group.
 */
@Composable
private fun SettingsSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    VerticalSpacer(24.dp)
    SectionLabel(title)
    VerticalSpacer(8.dp)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp), content = content)
}

/** Rows of one section share a single surface, split by hairlines, instead of a card each. */
@Composable
private fun SettingsGroup(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(content = content)
    }
}

/** Hairline between rows, inset so it starts under the row titles rather than the icons. */
@Composable
private fun SettingsRowDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(start = 16.dp + SETTINGS_ICON_SIZE + 12.dp),
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
    )
}

@Composable
private fun AccountHeaderCard(
    name: String,
    email: String,
    onEdit: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SettingsAvatar(name = name)
            HorizontalSpacer(16.dp)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = name.ifBlank { stringResource(Res.string.settings_account_fallback) },
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (email.isNotBlank()) {
                    VerticalSpacer(2.dp)
                    Text(
                        text = email,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            TextButton(onClick = onEdit) {
                Text(text = stringResource(Res.string.settings_edit))
            }
        }
    }
}

@Composable
private fun SettingsAvatar(
    name: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.size(56.dp).background(MaterialTheme.colorScheme.surface, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = name.toInitials(),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontWeight = FontWeight.Medium,
    )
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
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    destructive: Boolean = false,
) {
    val accent = if (destructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(SETTINGS_ICON_SIZE),
        )
        HorizontalSpacer(12.dp)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color =
                    if (destructive) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        HorizontalSpacer(8.dp)
        Icon(
            imageVector = TsundokuIcons.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(SETTINGS_ICON_SIZE),
        )
    }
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

@Composable
internal fun PreferenceCard(
    title: String,
    content: @Composable () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
            )
            VerticalSpacer(12.dp)
            content()
        }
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

private fun String.toInitials(): String {
    val parts = trim().split(" ").filter { it.isNotBlank() }
    return when {
        parts.isEmpty() -> "?"
        parts.size == 1 -> parts[0].take(2).uppercase()
        else -> (parts[0].first().toString() + parts[1].first().toString()).uppercase()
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
                onEditProfile = {},
                onChangeEmail = {},
                onChangePassword = {},
                onPasskeys = {},
                onDeleteAccount = {},
                onAbout = {},
                onLicenses = {},
                onExport = {},
            )
        }
    }
}
