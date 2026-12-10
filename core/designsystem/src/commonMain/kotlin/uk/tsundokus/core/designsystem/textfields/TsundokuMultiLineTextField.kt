package uk.tsundokus.core.designsystem.textfields

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import uk.tsundokus.core.designsystem.preview.PreviewThemes
import uk.tsundokus.core.designsystem.theme.TsundokuTheme

@Composable
fun TsundokuMultiLineTextField(
    state: TextFieldState,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    enabled: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    onKeyboardAction: () -> Unit = {},
    maxHeightInLines: Int = 3,
    bottomContent: @Composable (RowScope.() -> Unit)? = null,
) {
    val textFieldFocusRequester =
        remember {
            FocusRequester()
        }
    Column(
        modifier =
            modifier
                .background(
                    color = Color.Unspecified,
                    shape = RoundedCornerShape(16.dp),
                ).border(
                    width = 1.dp,
                    color = Color.Unspecified,
                    shape = RoundedCornerShape(16.dp),
                ).clickable(
                    interactionSource = null,
                    indication = null,
                    onClick = {
                        textFieldFocusRequester.requestFocus()
                    },
                ).padding(
                    vertical = 12.dp,
                    horizontal = 16.dp,
                ),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OutlinedTextField(
            state = state,
            enabled = enabled,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .focusRequester(textFieldFocusRequester),
            lineLimits =
                TextFieldLineLimits.MultiLine(
                    minHeightInLines = 1,
                    maxHeightInLines = maxHeightInLines,
                ),
            keyboardOptions = keyboardOptions,
            onKeyboardAction = {
                onKeyboardAction()
            },
            placeholder =
                if (placeholder != null && state.text.isEmpty()) {
                    {
                        Text(
                            text = placeholder,
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                } else {
                    null
                },
        )
        bottomContent?.let {
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                bottomContent(this)
            }
        }
    }
}

@PreviewThemes
@Composable
private fun TsundokuMultiLineTextFieldEmptyPreview() {
    TsundokuTheme {
        Surface {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                TsundokuMultiLineTextField(
                    state = TextFieldState(),
                    placeholder = "Write something…",
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@PreviewThemes
@Composable
private fun TsundokuMultiLineTextFieldFilledPreview() {
    TsundokuTheme {
        Surface {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                TsundokuMultiLineTextField(
                    state =
                        TextFieldState(
                            "Hello, this is a multi-line text field with some content. Hello, this is a multi-line text field with some content.Hello, this is a multi-line text field with some content.",
                        ),
                    placeholder = "Write something…",
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@PreviewThemes
@Composable
private fun TsundokuMultiLineTextFieldDisabledPreview() {
    TsundokuTheme {
        Surface {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                TsundokuMultiLineTextField(
                    state = TextFieldState("Disabled content"),
                    enabled = false,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@PreviewThemes
@Composable
private fun TsundokuMultiLineTextFieldWithBottomContentPreview() {
    TsundokuTheme {
        Surface {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                TsundokuMultiLineTextField(
                    state = TextFieldState("Message with actions"),
                    placeholder = "Write something…",
                    modifier = Modifier.fillMaxWidth(),
                    bottomContent = {
                        Text(
                            text = "19/200",
                            style = MaterialTheme.typography.labelSmall,
                        )
                    },
                )
            }
        }
    }
}
