package com.example.campusassist.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidationTest {

    @Test
    fun sanitizeQueryTrimsCollapsesAndCapsLength() {
        // Valid query
        assertEquals("Library Hours", sanitizeQuery("Library Hours"))

        // Leading/trailing spaces and multiple consecutive internal spaces
        assertEquals("Transcript of Records", sanitizeQuery("   Transcript   of    Records  "))

        // Control characters
        assertEquals("SearchText", sanitizeQuery("Search\u0000\u0007Text\u001F"))

        // Too long (> 60 characters)
        val longQuery = "A".repeat(80)
        val sanitizedLong = sanitizeQuery(longQuery)
        assertEquals(60, sanitizedLong.length)
        assertEquals("A".repeat(60), sanitizedLong)

        // Empty / blank / null cases
        assertEquals("", sanitizeQuery(""))
        assertEquals("", sanitizeQuery("   "))
        assertEquals("", sanitizeQuery(null))
    }

    @Test
    fun isValidPhoneNumberValidatesDigitsFormattingAndLength() {
        // "+63912..." cases
        assertTrue(isValidPhoneNumber("+639123456789"))
        assertTrue(isValidPhoneNumber("+63 912 345 6789"))

        // Valid short extension numbers (3..15 digits)
        assertTrue(isValidPhoneNumber("8888"))
        assertTrue(isValidPhoneNumber("7777"))

        // Valid formatted phone number with parentheses and hyphens
        assertTrue(isValidPhoneNumber("(055) 209-1234"))

        // Empty / blank / null cases
        assertFalse(isValidPhoneNumber(""))
        assertFalse(isValidPhoneNumber("   "))
        assertFalse(isValidPhoneNumber(null))

        // Too short (< 3 digits)
        assertFalse(isValidPhoneNumber("12"))
        assertFalse(isValidPhoneNumber("+1"))

        // Too long (> 15 digits)
        assertFalse(isValidPhoneNumber("1234567890123456"))

        // Letters in phone number
        assertFalse(isValidPhoneNumber("8888call"))
        assertFalse(isValidPhoneNumber("abc"))

        // Symbols not allowed
        assertFalse(isValidPhoneNumber("8888#123"))
        assertFalse(isValidPhoneNumber("8888*"))

        // '+' symbol in invalid position
        assertFalse(isValidPhoneNumber("63912+3456789"))
    }

    @Test
    fun isValidEmailValidatesFormatAndRejectsInvalid() {
        // Valid email addresses
        assertTrue(isValidEmail("registrar@nwssu.edu.ph"))
        assertTrue(isValidEmail("student.test@example.com"))

        // Empty / blank / null
        assertFalse(isValidEmail(""))
        assertFalse(isValidEmail("   "))
        assertFalse(isValidEmail(null))

        // Invalid formats
        assertFalse(isValidEmail("notanemail"))
        assertFalse(isValidEmail("user@"))
        assertFalse(isValidEmail("@domain.com"))
        assertFalse(isValidEmail("user@domain"))
    }
}
