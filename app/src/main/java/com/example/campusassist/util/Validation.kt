package com.example.campusassist.util

/** Maximum allowed character length for search queries and user inputs. */
const val MAX_QUERY_LENGTH = 60

/**
 * Sanitizes a search query string:
 * - Trims leading and trailing whitespace
 * - Removes ISO and ASCII control characters
 * - Collapses repeated whitespace into a single space
 * - Limits length to a maximum of [MAX_QUERY_LENGTH] characters
 */
fun sanitizeQuery(input: String?): String {
    if (input.isNullOrEmpty()) return ""
    val cleaned = input
        .filterNot { it.isISOControl() || (it.code in 0x0000..0x001F) || (it.code in 0x007F..0x009F) }
        .replace(Regex("\\s+"), " ")
        .trim()
    return if (cleaned.length > MAX_QUERY_LENGTH) cleaned.substring(0, MAX_QUERY_LENGTH) else cleaned
}

/**
 * Sanitizes interactive text field input while typing:
 * - Removes control characters
 * - Collapses consecutive spaces
 * - Trims leading spaces
 * - Limits length to [MAX_QUERY_LENGTH] characters without stripping single trailing space
 */
fun sanitizeQueryForInput(input: String?): String {
    if (input.isNullOrEmpty()) return ""
    val noControl = input.filterNot { it.isISOControl() || (it.code in 0x0000..0x001F) || (it.code in 0x007F..0x009F) }
    val collapsed = noControl.replace(Regex("\\s+"), " ")
    val trimmed = if (collapsed.startsWith(" ")) collapsed.trimStart() else collapsed
    return if (trimmed.length > MAX_QUERY_LENGTH) trimmed.substring(0, MAX_QUERY_LENGTH) else trimmed
}

/**
 * Validates phone numbers:
 * - Allows only digits, spaces, "-", "(", ")", and an optional leading "+" at start (index 0).
 * - Requires total digit count to be between 3 and 15 inclusive.
 */
fun isValidPhoneNumber(input: String?): Boolean {
    if (input.isNullOrBlank()) return false
    val str = input.trim()

    val startIndex = if (str.startsWith("+")) 1 else 0

    var digitCount = 0
    for (i in startIndex until str.length) {
        val ch = str[i]
        when {
            ch.isDigit() -> digitCount++
            ch == ' ' || ch == '-' || ch == '(' || ch == ')' -> { /* Allowed format characters */ }
            else -> return false // Invalid character or '+' in invalid position
        }
    }

    return digitCount in 3..15
}

/**
 * Validates email addresses:
 * - Ensures non-blank input matching standard localPart@domain.tld format.
 */
fun isValidEmail(input: String?): Boolean {
    if (input.isNullOrBlank()) return false
    val trimmed = input.trim()
    val emailRegex = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    return emailRegex.matches(trimmed)
}
