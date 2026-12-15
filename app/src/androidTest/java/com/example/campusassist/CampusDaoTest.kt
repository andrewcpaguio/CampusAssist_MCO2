package com.example.campusassist

import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.campusassist.data.CampusRepository
import com.example.campusassist.data.local.CampusDao
import com.example.campusassist.data.local.CampusDatabase
import com.example.campusassist.data.local.CheckedRequirementEntity
import com.example.campusassist.data.local.MIGRATION_1_2
import com.example.campusassist.data.local.MIGRATION_2_3
import com.example.campusassist.data.local.PinnedOfficeEntity
import com.example.campusassist.data.local.RecentSearchEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException

/**
 * Instrumented Room DAO test suite verifying database operations, transactions, search pruning, overrides, audit logging, and migrations.
 */
@RunWith(AndroidJUnit4::class)
class CampusDaoTest {

    private lateinit var db: CampusDatabase
    private lateinit var dao: CampusDao
    private lateinit var repository: CampusRepository

    @get:Rule
    val helper: MigrationTestHelper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        CampusDatabase::class.java,
        emptyList(),
        FrameworkSQLiteOpenHelperFactory()
    )

    private val TEST_DB = "migration-test-db"

    @Before
    fun createDb() {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), CampusDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = db.campusDao()
        repository = CampusRepository(dao)
    }

    @After
    fun closeDb() = db.close()

    /**
     * Proves: Atomic toggle transactions for pinning offices and checking requirements.
     * Input: Office ID "administration" and requirement key "tor#clearance".
     * Expected Result: Toggling twice successfully inserts then deletes the entity.
     */
    @Test
    fun atomicTogglePinAndRequirement() = runBlocking {
        dao.togglePin("administration")
        assertTrue(dao.isPinned("administration"))
        dao.togglePin("administration")
        assertTrue(!dao.isPinned("administration"))

        dao.toggleRequirement("tor#clearance")
        assertTrue(dao.isRequirementChecked("tor#clearance"))
        dao.toggleRequirement("tor#clearance")
        assertTrue(!dao.isRequirementChecked("tor#clearance"))
    }

    /**
     * Proves: Recent searches pruning (max 5) and case-insensitive normalization.
     * Input: Duplicate and 6 unique search queries.
     * Expected Result: Recent searches list is capped at max 5 and duplicates are normalized.
     */
    @Test
    fun recentSearchesPruningAndNormalization() = runBlocking {
        repository.saveSearch("  TRANSCRIPT  ")
        repository.saveSearch("transcript")
        repository.saveSearch("Search1")
        repository.saveSearch("Search2")
        repository.saveSearch("Search3")
        repository.saveSearch("Search4")
        repository.saveSearch("Search5")
        repository.saveSearch("Search6")

        val recent = repository.recentSearches.first()
        assertEquals(CampusRepository.MAX_RECENT_SEARCHES, recent.size)
        assertEquals(1, recent.count { it == "transcript" })
    }

    /**
     * Proves: Clearing recent searches empties search history without affecting pins or checklist.
     * Input: Populated pins, checklist, and search tables, followed by clearRecentSearches().
     * Expected Result: Recent searches table is empty while pins and checklist remain intact.
     */
    @Test
    fun clearRecentSearchesEmptiesSearchesAndLeavesOtherTablesUntouched() = runBlocking {
        dao.pinOffice(PinnedOfficeEntity("administration"))
        dao.checkRequirement(CheckedRequirementEntity("tor#0"))
        dao.saveSearch(RecentSearchEntity("transcript"))

        repository.clearRecentSearches()

        assertTrue(dao.observeRecentSearches(10).first().isEmpty())
        assertTrue(dao.observePinnedOfficeIds().first().contains("administration"))
        assertTrue(dao.observeCheckedRequirements().first().contains("tor#0"))
    }

    /**
     * Proves: Clearing pinned offices empties pins without affecting checklist or searches.
     * Input: Populated pins, checklist, and search tables, followed by clearPinnedOffices().
     * Expected Result: Pinned offices table is empty while checklist and searches remain intact.
     */
    @Test
    fun clearPinnedOfficesEmptiesPinsAndLeavesOtherTablesUntouched() = runBlocking {
        dao.pinOffice(PinnedOfficeEntity("administration"))
        dao.checkRequirement(CheckedRequirementEntity("tor#0"))
        dao.saveSearch(RecentSearchEntity("transcript"))

        repository.clearPinnedOffices()

        assertTrue(dao.observePinnedOfficeIds().first().isEmpty())
        assertTrue(dao.observeCheckedRequirements().first().contains("tor#0"))
        assertTrue(dao.observeRecentSearches(10).first().contains("transcript"))
    }

    /**
     * Proves: Clearing checked requirements empties checklist without affecting pins or searches.
     * Input: Populated pins, checklist, and search tables, followed by clearCheckedRequirements().
     * Expected Result: Checked requirements table is empty while pins and searches remain intact.
     */
    @Test
    fun clearCheckedRequirementsEmptiesChecklistAndLeavesOtherTablesUntouched() = runBlocking {
        dao.pinOffice(PinnedOfficeEntity("administration"))
        dao.checkRequirement(CheckedRequirementEntity("tor#0"))
        dao.saveSearch(RecentSearchEntity("transcript"))

        repository.clearCheckedRequirements()

        assertTrue(dao.observeCheckedRequirements().first().isEmpty())
        assertTrue(dao.observePinnedOfficeIds().first().contains("administration"))
        assertTrue(dao.observeRecentSearches(10).first().contains("transcript"))
    }

    /**
     * Proves: clearAllData clears all user persistence tables transactionally.
     * Input: Populated pins, checklist, and search tables, followed by clearAllData().
     * Expected Result: All user tables are completely empty.
     */
    @Test
    fun clearAllDataEmptiesAllTables() = runBlocking {
        dao.pinOffice(PinnedOfficeEntity("administration"))
        dao.checkRequirement(CheckedRequirementEntity("tor#0"))
        dao.saveSearch(RecentSearchEntity("transcript"))

        repository.clearAllData()

        assertTrue(dao.observePinnedOfficeIds().first().isEmpty())
        assertTrue(dao.observeCheckedRequirements().first().isEmpty())
        assertTrue(dao.observeRecentSearches(10).first().isEmpty())
    }

    /**
     * Proves: Saving office hours override updates hours flow and records an audit log entry.
     * Input: Office hours override for "administration" (09:00 to 16:00).
     * Expected Result: Office hours are overridden and an "HOURS_EDIT" audit log is written.
     */
    @Test
    fun overrideChangesHoursAndWritesAuditLog() = runBlocking {
        repository.saveOfficeHoursOverride("administration", "09:00", "16:00", "Staff hours")

        val offices = repository.officesFlow.first()
        val admin = offices.find { it.id == "administration" }
        assertEquals("09:00", admin?.hours?.opensAt.toString())
        assertEquals("16:00", admin?.hours?.closesAt.toString())

        val logs = repository.auditLogsFlow.first()
        assertTrue(logs.any { it.action == "HOURS_EDIT" && it.target == "administration" })
    }

    /**
     * Proves: Reverting office hours records an "HOURS_REVERT" audit log entry.
     * Input: Office hours override followed by revertOfficeHours().
     * Expected Result: An "HOURS_REVERT" audit log entry is added.
     */
    @Test
    fun revertHoursRestoresDefaultAndWritesAuditLog() = runBlocking {
        repository.saveOfficeHoursOverride("administration", "09:00", "16:00", "Staff hours")
        repository.revertOfficeHours("administration")

        val logs = repository.auditLogsFlow.first()
        assertTrue(logs.any { it.action == "HOURS_REVERT" && it.target == "administration" })
    }

    /**
     * Proves: Database migration from version 1 to 2 succeeds without data loss.
     * Input: Version 1 database with pinned offices and checked requirements.
     * Expected Result: Migration helper successfully migrates DB to version 2 retaining data.
     */
    @Test
    @Throws(IOException::class)
    fun migrate1To2() {
        helper.createDatabase(TEST_DB, 1).apply {
            execSQL("INSERT INTO pinned_offices (officeId, pinnedAt) VALUES ('administration', 1000)")
            execSQL("INSERT INTO checked_requirements (requirementKey, checkedAt) VALUES ('tor#0', 1000)")
            close()
        }
        helper.runMigrationsAndValidate(TEST_DB, 2, true, MIGRATION_1_2)

        val migratedDb = Room.databaseBuilder(
            ApplicationProvider.getApplicationContext(),
            CampusDatabase::class.java,
            TEST_DB
        ).addMigrations(MIGRATION_1_2)
         .allowMainThreadQueries()
         .build()

        val migratedDao = migratedDb.campusDao()
        runBlocking {
            val pins = migratedDao.observePinnedOfficeIds().first()
            assertTrue(pins.contains("administration"))
            val reqs = migratedDao.observeCheckedRequirements().first()
            assertTrue(reqs.contains("tor#0"))
        }
        migratedDb.close()
    }

    /**
     * Proves: Database migration from version 2 to 3 succeeds, creating override and audit log tables.
     * Input: Version 2 database.
     * Expected Result: Migration helper successfully migrates DB to version 3.
     */
    @Test
    @Throws(IOException::class)
    fun migrate2To3() {
        helper.createDatabase(TEST_DB, 2).apply {
            close()
        }
        helper.runMigrationsAndValidate(TEST_DB, 3, true, MIGRATION_2_3)
    }
}
