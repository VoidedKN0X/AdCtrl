package com.vknxworks.adctrl.ui.components

import androidx.compose.ui.Modifier
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.vknxworks.adctrl.R

/** A plain confirmation for destructive actions that don't need typing. */
@Composable
fun ConfirmDialog(
    title: String,
    body: String,
    confirmLabel: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    danger: Boolean = true,
    icon: ImageVector? = null,
    /** Only for the app lock's own dialogs ("Forgot PIN?"); see [shield]. */
    lockDialog: Boolean = false,
) {
    CtrlAlertDialog(
        onDismissRequest = onDismiss,
        icon = if (icon != null) {
            { Icon(icon, null, tint = if (danger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary) }
        } else {
            null
        },
        title = { Text(title) },
        text = {
            // No other app's floating window over a destructive confirmation.
            ShieldDialogWindow(sensitiveData = lockDialog)
            Text(body, Modifier.verticalScroll(rememberScrollState()), color = MaterialTheme.colorScheme.onSurfaceVariant)
        },
        confirmButton = {
            CtrlTextButton(onClick = onConfirm) {
                Text(confirmLabel, color = if (danger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
            }
        },
        dismissButton = { CtrlTextButton(onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}
