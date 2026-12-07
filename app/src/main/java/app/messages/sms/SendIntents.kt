package app.messages.sms

import android.content.Intent
import android.net.Uri
import android.os.Build

data class Outbound(
    val addresses: List<String>,
    val body: String,
    val attachment: Uri?,
)

object SendIntents {
    private const val ESCAPE_LENGTH = 3 // "%41"
    private const val HEX_RADIX = 16

    private val blockedShareAuthorities =
        setOf(
            "sms",
            "mms",
            "mms-sms",
            "com.android.contacts",
            "contacts",
        )

    fun parse(intent: Intent): Outbound? {
        val action = intent.action ?: return null
        if (action != Intent.ACTION_SEND && action != Intent.ACTION_SENDTO && action != Intent.ACTION_VIEW) {
            return null
        }
        val addresses = addresses(intent.data)
        val body =
            intent.getStringExtra(Intent.EXTRA_TEXT)
                ?: intent.getStringExtra("sms_body")
                ?: intent.data?.let(::queryBody)
                ?: ""
        val attachment = intent.parcelUri(Intent.EXTRA_STREAM)
        if (addresses.isEmpty() && body.isBlank() && attachment == null) return null
        return Outbound(addresses, body, attachment)
    }

    /** A share may attach another app's content URI. It may not attach this app's files, or the message and contact stores. */
    fun shareAttachmentAllowed(
        scheme: String?,
        authority: String?,
        packageName: String,
    ): Boolean {
        if (!scheme.equals("content", ignoreCase = true)) return false
        // content://0@mms/part/1 is the mms provider. Android drops the user prefix before the lookup.
        val owner = authority.orEmpty().substringAfterLast('@')
        if (owner.equals("$packageName.files", ignoreCase = true)) return false
        if (owner.equals("$packageName.MmsFileProvider", ignoreCase = true)) return false
        return blockedShareAuthorities.none { owner.equals(it, ignoreCase = true) }
    }

    // smsto:5550100 is an opaque URI, where getQueryParameter() throws instead of returning null.
    private fun queryBody(uri: Uri): String? =
        if (uri.isHierarchical) uri.getQueryParameter("body") else bodyParam(uri.encodedSchemeSpecificPart)

    /** The body of an sms:/smsto: link's query, as in smsto:5550100?body=Hi%20there (RFC 5724). */
    fun bodyParam(encodedSchemePart: String?): String? {
        val query = encodedSchemePart?.substringAfter('?', "").orEmpty()
        val value =
            query
                .split('&')
                .firstOrNull { it.substringBefore('=').equals("body", ignoreCase = true) }
                ?.substringAfter('=', "")
                ?: return null
        return percentDecode(value)
    }

    private fun percentDecode(text: String): String {
        val bytes = java.io.ByteArrayOutputStream()
        var i = 0
        while (i < text.length) {
            val escape = text[i] == '%' && i + ESCAPE_LENGTH <= text.length
            val hex = if (escape) text.substring(i + 1, i + ESCAPE_LENGTH).toIntOrNull(HEX_RADIX) else null
            if (hex != null) {
                bytes.write(hex)
                i += ESCAPE_LENGTH
            } else {
                bytes.write(text[i].toString().toByteArray(Charsets.UTF_8))
                i++
            }
        }
        return bytes.toString(Charsets.UTF_8.name())
    }

    private fun addresses(uri: Uri?): List<String> {
        if (uri == null) return emptyList()
        val scheme = uri.scheme?.lowercase() ?: return emptyList()
        if (scheme !in setOf("sms", "smsto", "mms", "mmsto")) return emptyList()
        val raw = Uri.decode(uri.schemeSpecificPart.substringBefore('?').removePrefix("//"))
        return raw.split(',', ';').map { it.trim() }.filter { it.isNotEmpty() }
    }

    private fun Intent.parcelUri(name: String): Uri? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            getParcelableExtra(name, Uri::class.java)
        } else {
            @Suppress("DEPRECATION")
            getParcelableExtra(name)
        }
}
