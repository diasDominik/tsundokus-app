package uk.tsundokus.features.settings.presentation.account

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import tsundokuapp.features.settings.presentation.generated.resources.Res
import tsundokuapp.features.settings.presentation.generated.resources.account_section_profile
import tsundokuapp.features.settings.presentation.generated.resources.account_section_sign_in
import tsundokuapp.features.settings.presentation.generated.resources.edit_profile_display_name
import tsundokuapp.features.settings.presentation.generated.resources.settings_account_fallback
import tsundokuapp.features.settings.presentation.generated.resources.settings_change_email
import tsundokuapp.features.settings.presentation.generated.resources.settings_change_email_caption
import tsundokuapp.features.settings.presentation.generated.resources.settings_change_password
import tsundokuapp.features.settings.presentation.generated.resources.settings_change_password_caption
import tsundokuapp.features.settings.presentation.generated.resources.settings_delete_account
import tsundokuapp.features.settings.presentation.generated.resources.settings_delete_account_caption
import tsundokuapp.features.settings.presentation.generated.resources.settings_passkeys
import tsundokuapp.features.settings.presentation.generated.resources.settings_passkeys_caption
import uk.tsundokus.core.designsystem.icon.TsundokuIcons
import uk.tsundokus.core.designsystem.preview.PreviewThemes
import uk.tsundokus.core.designsystem.spacer.VerticalSpacer
import uk.tsundokus.core.designsystem.theme.TsundokuTheme
import uk.tsundokus.features.settings.presentation.settings.SettingsGroup
import uk.tsundokus.features.settings.presentation.settings.SettingsPage
import uk.tsundokus.features.settings.presentation.settings.SettingsRow
import uk.tsundokus.features.settings.presentation.settings.SettingsRowDivider
import uk.tsundokus.features.settings.presentation.settings.SettingsSection

@Composable
fun AccountScreen(
    accountName: String,
    accountEmail: String,
    onEditProfile: () -> Unit,
    onChangeEmail: () -> Unit,
    onChangePassword: () -> Unit,
    onPasskeys: () -> Unit,
    onDeleteAccount: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SettingsPage(modifier = modifier) {
        SettingsSection(stringResource(Res.string.account_section_profile), top = 8.dp) {
            SettingsGroup {
                SettingsRow(
                    icon = TsundokuIcons.Edit,
                    title = stringResource(Res.string.edit_profile_display_name),
                    subtitle = accountName.ifBlank { stringResource(Res.string.settings_account_fallback) },
                    onClick = onEditProfile,
                )
            }
        }

        SettingsSection(stringResource(Res.string.account_section_sign_in)) {
            SettingsGroup {
                SettingsRow(
                    icon = TsundokuIcons.Email,
                    title = stringResource(Res.string.settings_change_email),
                    subtitle = accountEmail.ifBlank { stringResource(Res.string.settings_change_email_caption) },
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
            }
        }

        // Set apart, so the one irreversible action never sits in a run of routine ones.
        SettingsSection(title = null, top = 32.dp) {
            SettingsGroup {
                SettingsRow(
                    icon = TsundokuIcons.Delete,
                    title = stringResource(Res.string.settings_delete_account),
                    subtitle = stringResource(Res.string.settings_delete_account_caption),
                    onClick = onDeleteAccount,
                    destructive = true,
                )
            }
        }
        VerticalSpacer(24.dp)
    }
}

@PreviewThemes
@Composable
private fun AccountScreenPreview() {
    TsundokuTheme {
        Surface {
            AccountScreen(
                accountName = "Akira Toriyama",
                accountEmail = "akira@example.com",
                onEditProfile = {},
                onChangeEmail = {},
                onChangePassword = {},
                onPasskeys = {},
                onDeleteAccount = {},
            )
        }
    }
}
