package app.messages.data

/**
 * Pieces of a message worth copying on their own: a login code, a password,
 * a street address, an email, a phone number, or a link. Found in text order,
 * without overlaps.
 */
object MessageDetails {
    enum class Kind(
        val label: String,
        /** Hidden from clipboard previews and keyboard suggestions. */
        val sensitive: Boolean = false,
    ) {
        CODE("Code", sensitive = true),
        PASSWORD("Password", sensitive = true),
        ADDRESS("Address"),
        EMAIL("Email"),
        PHONE("Phone"),
        LINK("Link"),
    }

    data class Detail(
        val kind: Kind,
        val value: String,
        val start: Int,
        val end: Int,
    )

    /** "password: x", "wifi pw is x", "passcode - x": a keyword, a separator, then one token. */
    private val password =
        Regex(
            """(?i)(?<![A-Za-z])(?:passwords?|passcodes?|passphrases?|pwd|pw|wi-?fi\s+key|network\s+key)""" +
                """(?:\s*[:=]|\s+(?:is|was)\s*:?|\s+-)\s*(\S{4,64})""",
        )

    /** House number, street name, and a street type, then optionally a unit, city, state, and ZIP. */
    private val address =
        Regex(
            """(?i)(?<![\w#])\d{1,6}[A-Za-z]?\s+(?:[NSEW]\.?\s+|(?:North|South|East|West)\s+)?(?:[A-Za-z0-9'.-]+\s+){0,4}""" +
                """(?:Street|St|Avenue|Ave|Road|Rd|Boulevard|Blvd|Drive|Dr|Lane|Ln|Way|Court|Ct|Place|Pl|Parkway|Pkwy|Terrace|Ter|""" +
                """Circle|Cir|Highway|Hwy|Square|Sq|Trail|Trl|Loop|Alley|Crescent|Close|Plaza|Row)\b\.?""" +
                """(?:,?\s+(?:Apt|Apartment|Suite|Ste|Unit|#)\.?\s*[A-Za-z0-9-]+)?""" +
                """(?:,\s*[A-Za-z][A-Za-z .'-]{1,30}(?:,\s*[A-Za-z]{2}(?:\s+\d{5}(?:-\d{4})?)?|\s+[A-Z]{2}\s+\d{5}(?:-\d{4})?)?)?""",
        )

    private val email = Regex("""(?i)(?<![\w.+-])[\w.+-]+@[A-Za-z0-9-]+(?:\.[A-Za-z0-9-]+)*\.[A-Za-z]{2,}""")

    /** 7 to 15 digits, with the usual separators. Short codes and bare years stay out. */
    private val phone = Regex("""(?<![\w+])\+?\(?\d[\d\s().-]{5,18}\d(?![\w])""")

    fun find(text: String): List<Detail> {
        if (text.isBlank()) return emptyList()
        val out = Found()
        // Order is priority: a code inside an address or a link (a ZIP, a house number) is not a code.
        passwords(text, out)
        for (link in MessageLinks.find(text)) out.add(Kind.LINK, link.url, link.start, link.end)
        for (match in email.findAll(text)) out.add(Kind.EMAIL, match.value, match.range.first, match.range.last + 1)
        addresses(text, out)
        codes(text, out)
        phones(text, out)
        return out.sorted()
    }

    /** Keeps the first claim on each stretch of text. */
    private class Found {
        private val items = ArrayList<Detail>()

        fun add(
            kind: Kind,
            value: String,
            start: Int,
            end: Int,
        ) {
            if (value.isBlank() || items.any { it.start < end && start < it.end }) return
            items.add(Detail(kind, value, start, end))
        }

        fun sorted(): List<Detail> = items.sortedBy { it.start }
    }

    private fun codes(
        text: String,
        out: Found,
    ) {
        val code = VerificationCodes.find(text) ?: return
        // A split code ("123-456") comes back joined; its span is the digits with the hyphen.
        val at = text.indexOf(code)
        val split = Regex(code.toList().joinToString("-?")).find(text)
        when {
            at >= 0 -> out.add(Kind.CODE, code, at, at + code.length)
            split != null -> out.add(Kind.CODE, code, split.range.first, split.range.last + 1)
        }
    }

    private fun passwords(
        text: String,
        out: Found,
    ) {
        for (match in password.findAll(text)) {
            val group = match.groups[1] ?: continue
            val value = group.value.trimEnd('.', ',', ';', '!', '?', ')')
            out.add(Kind.PASSWORD, value, group.range.first, group.range.first + value.length)
        }
    }

    private fun addresses(
        text: String,
        out: Found,
    ) {
        for (match in address.findAll(text)) {
            val value = match.value.trimEnd(',', ' ')
            out.add(Kind.ADDRESS, value, match.range.first, match.range.first + value.length)
        }
    }

    private fun phones(
        text: String,
        out: Found,
    ) {
        for (match in phone.findAll(text)) {
            if (match.value.count { it.isDigit() } !in PHONE_DIGITS) continue
            out.add(Kind.PHONE, match.value.trim(), match.range.first, match.range.last + 1)
        }
    }

    private val PHONE_DIGITS = 7..15
}
