package app.messages.ui

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle

/** A conversation title with whoever started the group in bold ("**Paul Firby** +7"). */
fun starterTitle(
    title: String,
    starter: String?,
): AnnotatedString {
    if (starter.isNullOrEmpty() || !title.startsWith(starter)) return AnnotatedString(title)
    return buildAnnotatedString {
        withStyle(SpanStyle(fontWeight = FontWeight.ExtraBold)) { append(starter) }
        append(title.substring(starter.length))
    }
}
