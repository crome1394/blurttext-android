package app.messages.ui

import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PersistableBundle
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Map
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.messages.data.MessageDetails
import app.messages.data.MessageDetails.Kind
import app.messages.data.MessageLinks

/** Most detail rows shown for one message; a longer list is what Select text is for. */
private const val MAX_DETAILS = 6

/**
 * One row per code, password, address, email, number, or link in [body]:
 * what it is, the value, a copy button, and a button to open it where that
 * makes sense (map, dialer, mail, browser).
 */
@Composable
fun MessageDetailRows(
    body: String,
    onCopy: (MessageDetails.Detail) -> Unit,
    onOpen: (MessageDetails.Detail) -> Unit,
) {
    val details = remember(body) { MessageDetails.find(body).take(MAX_DETAILS) }
    details.forEach { detail ->
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f).padding(vertical = 4.dp)) {
                Text(
                    detail.kind.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    detail.value,
                    style = MaterialTheme.typography.bodyMedium,
                    fontFamily = if (detail.kind.sensitive) FontFamily.Monospace else null,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(onClick = { onCopy(detail) }) {
                Icon(Icons.Filled.ContentCopy, "Copy ${detail.kind.label.lowercase()}")
            }
            openIcon(detail.kind)?.let { icon ->
                IconButton(onClick = { onOpen(detail) }) { Icon(icon, openLabel(detail.kind)) }
            }
        }
    }
}

private fun openIcon(kind: Kind): ImageVector? =
    when (kind) {
        Kind.ADDRESS -> Icons.Filled.Map
        Kind.PHONE -> Icons.Filled.Call
        Kind.EMAIL -> Icons.Filled.Email
        Kind.LINK -> Icons.AutoMirrored.Filled.OpenInNew
        Kind.CODE, Kind.PASSWORD -> null
    }

private fun openLabel(kind: Kind): String =
    when (kind) {
        Kind.ADDRESS -> "Open in maps"
        Kind.PHONE -> "Call"
        Kind.EMAIL -> "Send email"
        else -> "Open"
    }

/** The whole message as selectable text, for copying any part of it with the system handles. */
@Composable
fun SelectTextDialog(
    body: String,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Select text") },
        text = {
            Column {
                Text(
                    "Press and hold, drag the handles, then tap Copy.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                SelectionContainer(
                    Modifier
                        .padding(top = 12.dp)
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState()),
                ) {
                    Text(body, style = MaterialTheme.typography.bodyLarge)
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Done") } },
    )
}

/**
 * Puts [value] on the clipboard. Codes and passwords are marked sensitive, so
 * Android 13+ hides them in the paste preview and keyboard suggestions.
 */
fun copyToClipboard(
    context: Context,
    label: String,
    value: String,
    sensitive: Boolean,
): Boolean {
    val clipboard = context.getSystemService(ClipboardManager::class.java) ?: return false
    val clip = ClipData.newPlainText(label, value)
    if (sensitive && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        clip.description.extras = PersistableBundle().apply { putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true) }
    }
    return runCatching { clipboard.setPrimaryClip(clip) }.isSuccess
}

/** Opens an address in maps, a number in the dialer, an email in a mail app, or a link in the browser. */
fun openDetail(
    context: Context,
    detail: MessageDetails.Detail,
    onError: (String) -> Unit,
) {
    val uri =
        when (detail.kind) {
            Kind.ADDRESS -> {
                Uri.parse("geo:0,0?q=" + Uri.encode(detail.value))
            }

            Kind.PHONE -> {
                Uri.fromParts("tel", detail.value.filter { it.isDigit() || it == '+' }, null)
            }

            Kind.EMAIL -> {
                Uri.fromParts("mailto", detail.value, null)
            }

            Kind.LINK -> {
                val href = MessageLinks.href(detail.value)
                if (!href.startsWith("https://") && !href.startsWith("http://")) {
                    onError("That link cannot be opened")
                    return
                }
                Uri.parse(href)
            }

            Kind.CODE, Kind.PASSWORD -> {
                return
            }
        }
    val action = if (detail.kind == Kind.PHONE) Intent.ACTION_DIAL else Intent.ACTION_VIEW
    if (runCatching { context.startActivity(Intent(action, uri)) }.isFailure) onError("No app can open that")
}
