package com.example.campusassist

import com.example.campusassist.data.CampusData
import com.example.campusassist.data.OfficeHours
import com.example.campusassist.ui.screens.SearchScope
import com.example.campusassist.ui.screens.searchCampus
import com.example.campusassist.ui.screens.servicesForChip
import com.example.campusassist.util.toggle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZonedDateTime

class CampusDataTest {

    @Test
    fun everyReferencedOfficeExists() {
        CampusData.services.forEach { service ->
            assertNotNull("Missing office ${service.officeId}", CampusData.office(service.officeId))
            service.clearanceRoute.mapNotNull { it.officeId }.forEach {
                assertNotNull("Missing route office $it", CampusData.office(it))
            }
        }
        CampusData.forms.forEach { assertNotNull(CampusData.office(it.officeId)) }
        CampusData.spotlights.values.forEach { assertNotNull(CampusData.office(it.officeId)) }
        CampusData.frequentServiceIds.forEach { assertNotNull(CampusData.service(it)) }
    }

    @Test
    fun searchTranscriptFindsServiceOfficeAndForm() {
        val results = searchCampus("transcript", SearchScope.ALL)
        assertTrue(results.services.any { it.id == "tor" })
        assertTrue(results.offices.any { it.id == "administration" })
        assertTrue(results.forms.any { it.code == "REG-01" })
    }

    @Test
    fun searchScopeLimitsResults() {
        val results = searchCampus("transcript", SearchScope.OFFICES)
        assertTrue(results.services.isEmpty())
        assertTrue(results.forms.isEmpty())
        assertTrue(results.offices.isNotEmpty())
    }

    @Test
    fun blankSearchReturnsNothing() {
        assertEquals(0, searchCampus("   ", SearchScope.ALL).total)
    }

    @Test
    fun officeHoursRespectWeekdaysAndTimeAndLunchBreak() {
        // Mon Oct 5, 2026 is a Monday
        val mondayDate = LocalDate.of(2026, 10, 5)
        val sundayDate = LocalDate.of(2026, 10, 4)

        val hoursWithLunch = OfficeHours(
            opensAt = LocalTime.of(8, 0),
            closesAt = LocalTime.of(17, 0),
            lunchStart = LocalTime.of(12, 0),
            lunchEnd = LocalTime.of(13, 0),
            weekdaysOnly = true
        )

        // 08:00 -> Open
        assertTrue(hoursWithLunch.isOpenAt(LocalDateTime.of(mondayDate, LocalTime.of(8, 0))))

        // 16:59 -> Open
        assertTrue(hoursWithLunch.isOpenAt(LocalDateTime.of(mondayDate, LocalTime.of(16, 59))))

        // 17:00 -> Closed
        assertFalse(hoursWithLunch.isOpenAt(LocalDateTime.of(mondayDate, LocalTime.of(17, 0))))

        // Lunch break (12:00 to 13:00) -> Closed
        assertFalse(hoursWithLunch.isOpenAt(LocalDateTime.of(mondayDate, LocalTime.of(12, 0))))
        assertFalse(hoursWithLunch.isOpenAt(LocalDateTime.of(mondayDate, LocalTime.of(12, 30))))
        assertTrue(hoursWithLunch.isOpenAt(LocalDateTime.of(mondayDate, LocalTime.of(13, 0))))

        // Weekend -> Closed
        assertFalse(hoursWithLunch.isOpenAt(LocalDateTime.of(sundayDate, LocalTime.of(10, 0))))

        // Manila timezone default
        val manilaTime = ZonedDateTime.now(OfficeHours.MANILA_ZONE).toLocalDateTime()
        assertNotNull(manilaTime)
        val defaultIsOpen = hoursWithLunch.isOpenAt()
        assertNotNull(defaultIsOpen)
    }

    @Test
    fun dashboardChipsFilterServices() {
        assertTrue(servicesForChip("Administration").all { it.officeId == "administration" })
        assertEquals(CampusData.frequentServiceIds.size, servicesForChip("All").size)
    }

    @Test
    fun toggleAddsAndRemoves() {
        val set = setOf("a")
        assertEquals(setOf("a", "b"), set.toggle("b"))
        assertEquals(emptySet<String>(), set.toggle("a"))
    }

    @Test
    fun everyRoomHasNonBlankName() {
        CampusData.offices.forEach { office ->
            office.rooms.forEach { room ->
                assertTrue("Room name must not be blank", room.name.isNotBlank())
            }
        }
    }

    @Test
    fun searchingRoomNameReturnsOffice() {
        val officeComp = CampusData.offices.find { it.matches("Computer Laboratory 2") }
        assertNotNull(officeComp)
        assertEquals("computing", officeComp?.id)

        val officeAgri = CampusData.offices.find { it.matches("CAT 106 (Agriculture Laboratory)") }
        assertNotNull(officeAgri)
        assertEquals("agriculture", officeAgri?.id)

        val officeCcjs = CampusData.offices.find { it.matches("Criminology Laboratory") }
        assertNotNull(officeCcjs)
        assertEquals("criminal_justice", officeCcjs?.id)

        val officeArmory = CampusData.offices.find { it.matches("Armory") }
        assertNotNull(officeArmory)
        assertEquals("agriculture", officeArmory?.id)
    }

    @Test
    fun businessDevelopmentOfficeExistsAndMatchesRoom() {
        val office = CampusData.office("business_development")
        assertNotNull(office)
        assertEquals("BUSINESS DEVELOPMENT CENTER", office?.name)
        assertTrue(office?.matches("Business Affairs Office") == true)
    }

    @Test
    fun searchIsCaseInsensitive() {
        val resultsLower = searchCampus("transcript", SearchScope.ALL)
        val resultsUpper = searchCampus("TRANSCRIPT", SearchScope.ALL)
        assertEquals(resultsLower.total, resultsUpper.total)
        assertTrue(resultsLower.total > 0)
    }

    @Test
    fun blankSearchReturnsZero() {
        assertEquals(0, searchCampus("", SearchScope.ALL).total)
        assertEquals(0, searchCampus("   ", SearchScope.ALL).total)
    }

    @Test
    fun hotlinesValidationAndSearch() {
        CampusData.hotlines.forEach { hotline ->
            assertTrue("Hotline ${hotline.name} must have at least one number", hotline.numbers.isNotEmpty())
            assertTrue("Hotline ${hotline.name} has duplicate numbers", hotline.numbers.size == hotline.numbers.distinct().size)
            hotline.numbers.forEach { number ->
                assertTrue("Number '$number' contains invalid characters", number.all { it.isDigit() || it == ' ' || it == '+' })
            }
        }
        val fireStation = CampusData.hotlines.find { it.matches("fire") }
        assertNotNull(fireStation)
        assertTrue(fireStation?.name?.contains("Fire Station", ignoreCase = true) == true)
    }

    @Test
    fun campusDataIntegrityCheck() {
        val problems = com.example.campusassist.data.DataValidator.validate()
        assertTrue("CampusData validation failed with problems:\n${problems.joinToString("\n")}", problems.isEmpty())
    }
}
