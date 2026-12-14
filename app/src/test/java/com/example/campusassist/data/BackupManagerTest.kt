package com.example.campusassist.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupManagerTest {

    @Test
    fun exportThenImportRestoresSameData() {
        val pins = setOf("administration", "computing")
        val requirements = setOf("tor#clearance", "id-replacement#photo")

        val json = BackupManager.exportToJson(pins, requirements)
        val result = BackupManager.importFromJson(json)

        assertEquals(pins, result.restoredPins)
        assertEquals(requirements, result.restoredRequirements)
        assertEquals(2, result.pinCount)
        assertEquals(2, result.reqCount)
    }

    @Test
    fun unknownIdsAreIgnored() {
        val json = """
            {
              "version": 1,
              "pinnedOfficeIds": ["administration", "fake_office_id"],
              "checkedRequirements": ["tor#clearance", "fake#req"]
            }
        """.trimIndent()

        val result = BackupManager.importFromJson(json)
        assertTrue(result.restoredPins.contains("administration"))
        assertFalse(result.restoredPins.contains("fake_office_id"))
        assertTrue(result.restoredRequirements.contains("tor#clearance"))
        assertFalse(result.restoredRequirements.contains("fake#req"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun hugeFileIsRejected() {
        val hugeJson = "{" + "\"pinnedOfficeIds\": " + "[\"a\"], ".repeat(20000) + "\"version\": 1}"
        BackupManager.importFromJson(hugeJson, maxSizeBytes = 1000L)
    }

    @Test(expected = IllegalArgumentException::class)
    fun corruptedFileIsRejected() {
        val corruptedJson = "not a valid json format{"
        BackupManager.importFromJson(corruptedJson)
    }
}
