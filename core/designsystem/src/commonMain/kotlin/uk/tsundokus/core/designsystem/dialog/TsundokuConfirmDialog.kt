package uk.tsundokus.core.designsystem.dialog

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import uk.tsundokus.core.designsystem.buttons.TsundokuButton
import uk.tsundokus.core.designsystem.buttons.TsundokuButtonStyle

// Copy is passed in: `:core:designsystem` carries no strings, so the calling feature owns its wording.
@Composable
fun TsundokuConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    dismissText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    isDestructive: Boolean = false,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = title, style = MaterialTheme.typography.titleMedium) },
        text = { Text(text = message, style = MaterialTheme.typography.bodyMedium) },
        confirmButton = {
            TsundokuButton(
                text = confirmText,
                onClick = onConfirm,
                style =
                    if (isDestructive) {
                        TsundokuButtonStyle.DestructivePrimary
                    } else {
                        TsundokuButtonStyle.Primary
                    },
            )
        },
        dismissButton = {
            TsundokuButton(
                text = dismissText,
                onClick = onDismiss,
                style = TsundokuButtonStyle.Text,
            )
        },
        shape = MaterialTheme.shapes.medium,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    )
}
