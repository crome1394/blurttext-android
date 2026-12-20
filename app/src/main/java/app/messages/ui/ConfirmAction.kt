package app.messages.ui

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable

/** An action waiting for "are you sure": delete, archive or block. */
data class PendingConfirm(
    val title: String,
    val text: String,
    val action: String,
    val destructive: Boolean = false,
    val onConfirm: () -> Unit,
)

fun confirmDelete(
    count: Int,
    onConfirm: () -> Unit,
) = PendingConfirm(
    title = if (count == 1) "Delete this conversation?" else "Delete $count conversations?",
    text = "They move to Trash. You can restore them from Trash in the menu.",
    action = "Delete",
    destructive = true,
    onConfirm = onConfirm,
)

fun confirmArchive(
    count: Int,
    onConfirm: () -> Unit,
) = PendingConfirm(
    title = if (count == 1) "Archive this conversation?" else "Archive $count conversations?",
    text = "They move to Archived. You can find them under Archived in the menu.",
    action = "Archive",
    onConfirm = onConfirm,
)

fun confirmBlock(
    who: String,
    onConfirm: () -> Unit,
) = PendingConfirm(
    title = "Block $who?",
    text = "New texts from them are archived and not notified. You can unblock them later.",
    action = "Block",
    destructive = true,
    onConfirm = onConfirm,
)

@Composable
fun ConfirmActionDialog(
    pending: PendingConfirm?,
    onDismiss: () -> Unit,
) {
    val item = pending ?: return
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(item.title) },
        text = { Text(item.text) },
        confirmButton = {
            TextButton(onClick = {
                onDismiss()
                item.onConfirm()
            }) {
                Text(
                    item.action,
                    color = if (item.destructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                )
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
