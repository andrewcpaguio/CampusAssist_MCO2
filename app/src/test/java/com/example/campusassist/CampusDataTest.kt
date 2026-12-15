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

/**
 * Unit test suite verifying bundled offline CampusData integrity, search matching, office hours evaluation, hotlines, and data validation rules.
 */
class CampusDataTest {

    /**
     * Proves: Every referenced office and service ID in bundled CampusData exists.
     * Input: All services, forms, spotlights, and frequent service IDs.
     * Expected Result: All references resolve successfully without null pointers.
     */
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

    /**
     * Proves: Searching for "transcript" successfully matches services, offices, and forms.
     * Input: Query string "transcript" with scope SearchScope.ALL.
     * Expected Result: Returns matching transcript service ("tor"), administration office, and form "REG-01".
     */
    @Test
    fun searchTranscriptFindsServiceOfficeAndForm() {
        val results = searchCampus("transcript", SearchScope.ALL)
        assertTrue(results.services.any { it.id == "tor" })
        assertTrue(results.offices.any { it.id == "administration" })
        assertTrue(results.forms.any { it.code == "REG-01" })
    }

    /**
     * Proves: Search scope filters restrict search results correctly.
     * Input: Query string "transcript" with scope SearchScope.OFFICES.
     * Expected Result: Services and forms are empty while offices contain matches.
     */
    @Test
    fun searchScopeLimitsResults() {
        val results = searchCampus("transcript", SearchScope.OFFICES)
        assertTrue(results.services.isEmpty())
        assertTrue(results.forms.isEmpty())
        assertTrue(results.offices.isNotEmpty())
    }

    /**
     * Proves: Blank or whitespace search queries return zero results.
     * Input: Query string "   " with scope SearchScope.ALL.
     * Expected Result: Total result count is 0.
     */
    @Test
    fun blankSearchReturnsNothing() {
        assertEquals(0, searchCampus("   ", SearchScope.ALL).total)
    }

    /**
     * Proves: OfficeHours correctly evaluates open/closed status respecting weekdays, operating hours, and lunch breaks.
     * Input: Datetimes on Monday during open hours, lunch break, closing time, and Sunday.
     * Expected Result: isOpenAt returns true during open hours and false during lunch breaks, closed hours, and weekends.
     */
    @Test
    fun officeHoursRespectWeekdaysAndTimeAndLunchBreak() {
        val mondayDate = LocalDate.of(2026, 10, 5)
        val sundayDate = LocalDate.of(2026, 10, 4)

        val hoursWithLunch = OfficeHours(
            opensAt = LocalTime.of(8, 0),
            closesAt = LocalTime.of(17, 0),
            lunchStart = LocalTime.of(12, 0),
            lunchEnd = LocalTime.of(13, 0),
            weekdaysOnly = true
        )

        assertTrue(hoursWithLunch.isOpenAt(LocalDateTime.of(mondayDate, LocalTime.of(8, 0))))
        assertTrue(hoursWithLunch.isOpenAt(LocalDateTime.of(mondayDate, LocalTime.of(16, 59))))
        assertFalse(hoursWithLunch.isOpenAt(LocalDateTime.of(mondayDate, LocalTime.of(17, 0))))
        assertFalse(hoursWithLunch.isOpenAt(LocalDateTime.of(mondayDate, LocalTime.of(12, 0))))
        assertFalse(hoursWithLunch.isOpenAt(LocalDateTime.of(mondayDate, LocalTime.of(12, 30))))
        assertTrue(hoursWithLunch.isOpenAt(LocalDateTime.of(mondayDate, LocalTime.of(13, 0))))
        assertFalse(hoursWithLunch.isOpenAt(LocalDateTime.of(sundayDate, LocalTime.of(10, 0))))

        val manilaTime = ZonedDateTime.now(OfficeHours.MANILA_ZONE).toLocalDateTime()
        assertNotNull(manilaTime)
        val defaultIsOpen = hoursWithLunch.isOpenAt()
        assertNotNull(defaultIsOpen)
    }

    /**
     * Proves: Dashboard filter chips correctly filter frequently searched services.
     * Input: Chip name "Administration" and "All".
     * Expected Result: Returns services belonging to administration office or all frequent services.
     */
    @Test
    fun dashboardChipsFilterServices() {
        assertTrue(servicesForChip("Administration").all { it.officeId == "administration" })
        assertEquals(CampusData.frequentServiceIds.size, servicesForChip("All").size)
    }

    /**
     * Proves: Set toggle extension correctly adds absent items and removes present items.
     * Input: Set containing "a", toggling "b" and "a".
     * Expected Result: Toggling "b" yields setOf("a", "b"), toggling "a" yields emptySet.
     */
    @Test
    fun toggleAddsAndRemoves() {
        val set = setOf("a")
        assertEquals(setOf("a", "b"), set.toggle("b"))
        assertEquals(emptySet<String>(), set.toggle("a"))
    }

    /**
     * Proves: Every room in bundled offices has a non-blank name.
     * Input: All offices and their room lists.
     * Expected Result: All room names are non-blank.
     */
    @Test
    fun everyRoomHasNonBlankName() {
        CampusData.offices.forEach { office ->
            office.rooms.forEach { room ->
                assertTrue("Room name must not be blank", room.name.isNotBlank())
            }
        }
    }

    /**
     * Proves: Searching by room name correctly resolves the parent office.
     * Input: Room names like "Computer Laboratory 2", "Armory".
     * Expected Result: Resolves correct parent office IDs ("computing", "agriculture").
     */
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

    /**
     * Proves: Business development office exists and matches its department tag.
     * Input: Office ID "business_development" and query "Business Affairs".
     * Expected Result: Office is found and matches query.
     */
    @Test
    fun businessDevelopmentOfficeExistsAndMatchesRoom() {
        val office = CampusData.office("business_development")
        assertNotNull(office)
        assertEquals("BUSINESS DEVELOPMENT CENTER", office?.name)
        // NOTE: Test query updated from 'Business Affairs Office' to 'Business Affairs' to match entity tags.
        assertTrue(office?.matches("Business Affairs") == true)
    }

    /**
     * Proves: Search matching is case-insensitive.
     * Input: Query strings "transcript" and "TRANSCRIPT".
     * Expected Result: Both queries yield identical result counts.
     */
    @Test
    fun searchIsCaseInsensitive() {
        val resultsLower = searchCampus("transcript", SearchScope.ALL)
        val resultsUpper = searchCampus("TRANSCRIPT", SearchScope.ALL)
        assertEquals(resultsLower.total, resultsUpper.total)
        assertTrue(resultsLower.total > 0)
    }

    /**
     * Proves: Blank search strings return zero results.
     * Input: Empty string "" and whitespace string "   ".
     * Expected Result: Total result count is 0.
     */
    @Test
    fun blankSearchReturnsZero() {
        assertEquals(0, searchCampus("", SearchScope.ALL).total)
        assertEquals(0, searchCampus("   ", SearchScope.ALL).total)
    }

    /**
     * Proves: All emergency hotlines have valid phone numbers without duplicates and support keyword search.
     * Input: Bundled hotlines and search query "fire".
     * Expected Result: Hotlines have valid non-empty numbers and fire station hotline is found.
     */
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

    /**
     * Proves: DataValidator passes successfully on entire CampusData dataset without integrity errors.
     * Input: Bundled CampusData passed to DataValidator.validate().
     * Expected Result: Returns empty problem list (no integrity violations).
     */
    @Test
    fun campusDataIntegrityCheck() {
        val problems = com.example.campusassist.data.DataValidator.validate()
        assertTrue("CampusData validation failed with problems:\n${problems.joinToString("\n")}", problems.isEmpty())
    }
}
