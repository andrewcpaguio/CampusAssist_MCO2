package com.example.campusassist.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object (DAO) providing asynchronous [Flow] queries and suspend functions
 * for Room database operations (pins, checklist progress, recent searches, overrides, audit logs).
 */
@Dao
interface CampusDao {

    // Pinned offices
    // [LOGIC] Room Flow query observing pinned office IDs reactively.
    @Query("SELECT officeId FROM pinned_offices ORDER BY pinnedAt DESC")
    fun observePinnedOfficeIds(): Flow<List<String>>

    @Query("SELECT EXISTS(SELECT 1 FROM pinned_offices WHERE officeId = :officeId)")
    suspend fun isPinned(officeId: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun pinOffice(entity: PinnedOfficeEntity)

    @Query("DELETE FROM pinned_offices WHERE officeId = :officeId")
    suspend fun unpinOffice(officeId: String)

    // [LOGIC] Transaction ensures atomic check-and-toggle operation.
    @Transaction
    suspend fun togglePin(officeId: String) {
        if (isPinned(officeId)) {
            unpinOffice(officeId)
        } else {
            pinOffice(PinnedOfficeEntity(officeId))
        }
    }

    @Query("DELETE FROM pinned_offices WHERE officeId NOT IN (:validIds)")
    suspend fun deleteStalePins(validIds: List<String>)

    @Query("DELETE FROM pinned_offices")
    suspend fun clearPinnedOffices()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPinnedOffices(entities: List<PinnedOfficeEntity>)

    // Requirement checklist
    // [LOGIC] Room Flow query observing checked requirements reactively.
    @Query("SELECT requirementKey FROM checked_requirements")
    fun observeCheckedRequirements(): Flow<List<String>>

    @Query("SELECT EXISTS(SELECT 1 FROM checked_requirements WHERE requirementKey = :key)")
    suspend fun isRequirementChecked(key: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun checkRequirement(entity: CheckedRequirementEntity)

    @Query("DELETE FROM checked_requirements WHERE requirementKey = :key")
    suspend fun uncheckRequirement(key: String)

    // [LOGIC] Transaction ensures atomic check-and-toggle operation.
    @Transaction
    suspend fun toggleRequirement(key: String) {
        if (isRequirementChecked(key)) {
            uncheckRequirement(key)
        } else {
            checkRequirement(CheckedRequirementEntity(key))
        }
    }

    @Query("DELETE FROM checked_requirements WHERE requirementKey NOT IN (:validKeys)")
    suspend fun deleteStaleRequirements(validKeys: List<String>)

    @Query("DELETE FROM checked_requirements")
    suspend fun clearCheckedRequirements()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCheckedRequirements(entities: List<CheckedRequirementEntity>)

    // Recent searches
    // [LOGIC] Room Flow query observing recent search queries reactively.
    @Query("SELECT `query` FROM recent_searches ORDER BY searchedAt DESC LIMIT :limit")
    fun observeRecentSearches(limit: Int): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSearch(entity: RecentSearchEntity)

    @Query("DELETE FROM recent_searches WHERE `query` NOT IN (SELECT `query` FROM recent_searches ORDER BY searchedAt DESC LIMIT :max)")
    suspend fun pruneRecentSearches(max: Int)

    @Query("DELETE FROM recent_searches")
    suspend fun clearRecentSearches()

    // Office Hours Overrides
    @Query("SELECT * FROM office_hours_override")
    fun observeOfficeHoursOverrides(): Flow<List<OfficeHoursOverrideEntity>>

    @Query("SELECT * FROM office_hours_override WHERE officeId = :officeId")
    suspend fun getOfficeHoursOverride(officeId: String): OfficeHoursOverrideEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveOfficeHoursOverride(entity: OfficeHoursOverrideEntity)

    @Query("DELETE FROM office_hours_override WHERE officeId = :officeId")
    suspend fun deleteOfficeHoursOverride(officeId: String)

    // Hotline Overrides
    @Query("SELECT * FROM hotline_number_override")
    fun observeHotlineOverrides(): Flow<List<HotlineOverrideEntity>>

    @Query("SELECT * FROM hotline_number_override WHERE hotlineId = :hotlineId")
    suspend fun getHotlineOverride(hotlineId: String): HotlineOverrideEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveHotlineOverride(entity: HotlineOverrideEntity)

    @Query("DELETE FROM hotline_number_override WHERE hotlineId = :hotlineId")
    suspend fun deleteHotlineOverride(hotlineId: String)

    // Audit Log
    @Query("SELECT * FROM audit_log ORDER BY timestamp DESC")
    fun observeAuditLogs(): Flow<List<AuditLogEntity>>

    @Insert
    suspend fun insertAuditLog(entity: AuditLogEntity)

    // Clear all data
    // [LOGIC] Transaction ensures atomic clearing of all user persistence tables.
    @Transaction
    suspend fun clearAllData() {
        clearPinnedOffices()
        clearCheckedRequirements()
        clearRecentSearches()
        clearOfficeHoursOverrides()
        clearHotlineOverrides()
    }

    @Query("DELETE FROM office_hours_override")
    suspend fun clearOfficeHoursOverrides()

    @Query("DELETE FROM hotline_number_override")
    suspend fun clearHotlineOverrides()
}
