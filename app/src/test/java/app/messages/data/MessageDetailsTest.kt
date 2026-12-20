package app.messages.data

import app.messages.data.MessageDetails.Kind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MessageDetailsTest {
    private fun found(text: String) = MessageDetails.find(text).map { it.kind to it.value }

    @Test
    fun findsLoginCodes() {
        assertEquals(listOf(Kind.CODE to "482913"), found("Your verification code is 482913. Do not share it."))
    }

    @Test
    fun findsPasswords() {
        assertEquals(listOf(Kind.PASSWORD to "Tr0ub4dor&3"), found("Wifi password: Tr0ub4dor&3"))
        assertEquals(listOf(Kind.PASSWORD to "hunter22"), found("the pw is hunter22."))
        assertEquals(emptyList<Pair<Kind, String>>(), found("Your password has been changed"))
    }

    @Test
    fun findsStreetAddresses() {
        assertEquals(
            listOf(Kind.ADDRESS to "1600 Amphitheatre Parkway, Mountain View, CA 94043"),
            found("See you at 1600 Amphitheatre Parkway, Mountain View, CA 94043"),
        )
        assertEquals(listOf(Kind.ADDRESS to "221B Baker St"), found("Meet at 221B Baker St tonight"))
        assertEquals(
            listOf(Kind.ADDRESS to "12 N Main Street, Apt 4"),
            found("Moved to 12 N Main Street, Apt 4 last week"),
        )
    }

    @Test
    fun findsEmailsPhonesAndLinks() {
        val text = "Mail jo.doe+x@example.co.uk or call (555) 123-4567, details at https://example.com/a."
        assertEquals(
            listOf(
                Kind.EMAIL to "jo.doe+x@example.co.uk",
                Kind.PHONE to "(555) 123-4567",
                Kind.LINK to "https://example.com/a",
            ),
            found(text),
        )
    }

    @Test
    fun aHouseNumberOrZipIsNotACode() {
        val text = "Wifi password is Tr0ub4dor&3 and see you at 1600 Amphitheatre Parkway, Mountain View, CA 94043."
        assertEquals(
            listOf(Kind.PASSWORD to "Tr0ub4dor&3", Kind.ADDRESS to "1600 Amphitheatre Parkway, Mountain View, CA 94043"),
            found(text),
        )
        assertEquals(listOf(Kind.CODE to "123456"), found("Your login code: 123-456"))
    }

    @Test
    fun leavesPlainChatAlone() {
        assertTrue(found("ok see you at 5, bring 2 chairs").isEmpty())
        assertTrue(found("It was 2024 and we had 3 dogs").isEmpty())
    }

    @Test
    fun codesAndPasswordsAreSensitive() {
        assertTrue(Kind.CODE.sensitive && Kind.PASSWORD.sensitive)
        assertTrue(!Kind.ADDRESS.sensitive && !Kind.PHONE.sensitive)
    }
}
