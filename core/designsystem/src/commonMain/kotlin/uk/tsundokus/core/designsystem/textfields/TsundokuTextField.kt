package uk.tsundokus.core.designsystem.textfields

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import uk.tsundokus.core.designsystem.preview.PreviewThemes
import uk.tsundokus.core.designsystem.theme.TsundokuTheme

@Composable
fun TsundokuTextField(
    state: TextFieldState,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    title: String? = null,
    supportingText: String? = null,
    isError: Boolean = false,
    singleLine: Boolean = false,
    enabled: Boolean = true,
    keyboardType: KeyboardType = KeyboardType.Text,
    contentType: ContentType? = null,
    onFocusChanged: (Boolean) -> Unit = {},
) {
    TsundokuTextFieldLayout(
        isError = isError,
        supportingText = supportingText,
        onFocusChanged = onFocusChanged,
        modifier = modifier,
    ) { interactionSource ->
        OutlinedTextField(
            state = state,
            enabled = enabled,
            label =
                if (title != null) {
                    { Text(text = title) }
                } else {
                    null
                },
            lineLimits =
                if (singleLine) {
                    TextFieldLineLimits.SingleLine
                } else {
                    TextFieldLineLimits.Default
                },
            textStyle =
                MaterialTheme.typography.bodyMedium.copy(
                    color =
                        if (enabled) {
                            MaterialTheme.colorScheme.onSurface
                        } else {
                            Color.Unspecified
                        },
                ),
            keyboardOptions =
                KeyboardOptions(
                    keyboardType = keyboardType,
                ),
            interactionSource = interactionSource,
            placeholder =
                if (state.text.isEmpty() && placeholder != null) {
                    {
                        Text(
                            text = placeholder,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                } else {
                    null
                },
            modifier =
                if (contentType != null) {
                    Modifier
                        .fillMaxWidth()
                        .semantics { this.contentType = contentType }
                } else {
                    Modifier.fillMaxWidth()
                },
        )
    }
}

@PreviewThemes
@Composable
private fun TsundokuTextFieldDefaultPreview() {
    TsundokuTheme {
        Surface {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                TsundokuTextField(
                    state = TextFieldState("user@example.com"),
                    title = "Email",
                    placeholder = "Enter your email",
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@PreviewThemes
@Composable
private fun TsundokuTextFieldPlaceholderPreview() {
    TsundokuTheme {
        Surface {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                TsundokuTextField(
                    state = TextFieldState(),
                    title = "Username",
                    placeholder = "Type here...",
                    supportingText = "Enter your username",
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@PreviewThemes
@Composable
private fun TsundokuTextFieldErrorPreview() {
    TsundokuTheme {
        Surface {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                TsundokuTextField(
                    state = TextFieldState("123"),
                    title = "Password",
                    isError = true,
                    supportingText = "Password must be at least 8 characters",
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@PreviewThemes
@Composable
private fun TsundokuTextFieldDisabledPreview() {
    TsundokuTheme {
        Surface {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                TsundokuTextField(
                    state = TextFieldState("Disabled content"),
                    title = "Read-only Field",
                    enabled = false,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@PreviewThemes
@Composable
private fun TsundokuTextFieldNoTitlePreview() {
    TsundokuTheme {
        Surface {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                TsundokuTextField(
                    state = TextFieldState("No title field"),
                    placeholder = "Placeholder",
                    supportingText = "Helper text without a title",
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
