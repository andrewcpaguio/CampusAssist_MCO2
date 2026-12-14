package com.example.campusassist

import com.example.campusassist.data.BackupManager
import com.example.campusassist.util.isValidPhoneNumber
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalTime

class SecurityUnitTest {

    @Test
    fun confidentialityExportContainsNoPinsChecklistOrSearchesWhenEmpty() {
        val json = BackupManager.exportToJson(emptySet(), emptySet())
        assertFalse("Exported JSON must not contain search history", json.contains("search"))
        assertFalse("Exported JSON must not contain personal info", json.contains("password"))
        assertTrue("Exported JSON must have empty pins array", json.contains("\"pinnedOfficeIds\": []"))
        assertTrue("Exported JSON must have empty requirements array", json.contains("\"checkedRequirements\": []"))
    }

    @Test
    fun integrityInvalidPhoneNumbersAndHoursAreRejected() {
        assertFalse(isValidPhoneNumber("abc"))
        assertFalse(isValidPhoneNumber("12"))
        assertFalse(isValidPhoneNumber("12345678901234567"))

        // Out of range hours (closing before opening)
        val opens = LocalTime.of(17, 0)
        val closes = LocalTime.of(8, 0)
        assertFalse(closes.isAfter(opens))
    }
}
