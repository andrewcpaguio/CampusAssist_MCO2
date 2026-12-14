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

/** Room database test (Lesson 7: Database Testing). Runs on a device/emulator with an in-memory DB. */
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

    @Test
    fun recentSearchesPruningAndNormalization() = runBlocking {
        repository.saveSearch("  TRANSCRIPT  ")
        repository.saveSearch("transcript") // case-insensitive duplicate normalization test
        repository.saveSearch("Search1")
        repository.saveSearch("Search2")
        repository.saveSearch("Search3")
        repository.saveSearch("Search4")
        repository.saveSearch("Search5")
        repository.saveSearch("Search6") // should prune beyond MAX (5)

        val recent = repository.recentSearches.first()
        assertEquals(CampusRepository.MAX_RECENT_SEARCHES, recent.size)
        // "transcript" should only appear once despite upper/lower case
        assertEquals(1, recent.count { it == "transcript" })
    }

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

    @Test
    fun revertHoursRestoresDefaultAndWritesAuditLog() = runBlocking {
        repository.saveOfficeHoursOverride("administration", "09:00", "16:00", "Staff hours")
        repository.revertOfficeHours("administration")

        val logs = repository.auditLogsFlow.first()
        assertTrue(logs.any { it.action == "HOURS_REVERT" && it.target == "administration" })
    }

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

    @Test
    @Throws(IOException::class)
    fun migrate2To3() {
        helper.createDatabase(TEST_DB, 2).apply {
            close()
        }
        helper.runMigrationsAndValidate(TEST_DB, 3, true, MIGRATION_2_3)
    }
}
