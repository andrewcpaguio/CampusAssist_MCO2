package com.example.campusassist.data

import com.example.campusassist.data.local.AuditLogEntity
import com.example.campusassist.data.local.CampusDao
import com.example.campusassist.data.local.CheckedRequirementEntity
import com.example.campusassist.data.local.HotlineOverrideEntity
import com.example.campusassist.data.local.OfficeHoursOverrideEntity
import com.example.campusassist.data.local.PinnedOfficeEntity
import com.example.campusassist.data.local.RecentSearchEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalTime

/**
 * Single source of truth for user data and persistence.
 * Read-only bundled content lives in [CampusData], while user changes (pins, checklists, searches, staff overrides) are persisted in Room.
 */
class CampusRepository(private val dao: CampusDao) {

    // [LOGIC] Room Flow query mapping valid pinned office IDs.
    val pinnedOfficeIds: Flow<Set<String>> = dao.observePinnedOfficeIds().map { ids ->
        val validIds = CampusData.offices.map { it.id }.toSet()
        ids.mapNotNull { if (it in validIds) it else null }.toCollection(LinkedHashSet())
    }

    // [LOGIC] Room Flow query mapping valid checked requirements.
    val checkedRequirements: Flow<Set<String>> = dao.observeCheckedRequirements().map { keys ->
        val validKeys = mutableSetOf<String>()
        CampusData.services.forEach { service ->
            service.requirements.forEach { req ->
                validKeys.add("${service.id}#${req.id}")
            }
        }
        keys.mapNotNull { if (it in validKeys) it else null }.toSet()
    }

    // [LOGIC] Room Flow query observing recent search queries.
    val recentSearches: Flow<List<String>> = dao.observeRecentSearches(MAX_RECENT_SEARCHES)

    // [LOGIC] Combines static CampusData offices with Room office hours overrides.
    val officesFlow: Flow<List<Office>> = dao.observeOfficeHoursOverrides().map { overrides ->
        val overrideMap = overrides.associateBy { it.officeId }
        CampusData.offices.map { office ->
            val override = overrideMap[office.id]
            if (override != null) {
                val opens = override.opensAt?.let { try { LocalTime.parse(it) } catch (e: Exception) { null } }
                val closes = override.closesAt?.let { try { LocalTime.parse(it) } catch (e: Exception) { null } }
                val overriddenHours = OfficeHours(
                    note = override.note ?: office.hours.note,
                    opensAt = opens,
                    closesAt = closes,
                    lunchStart = office.hours.lunchStart,
                    lunchEnd = office.hours.lunchEnd,
                    weekdaysOnly = office.hours.weekdaysOnly,
                    closedDates = office.hours.closedDates,
                    overrideLabel = if (opens == null && closes == null) override.note ?: office.hours.label else null
                )
                office.copy(hours = overriddenHours)
            } else {
                office
            }
        }
    }

    // [LOGIC] Combines static CampusData hotlines with Room hotline number overrides.
    val hotlinesFlow: Flow<List<Hotline>> = dao.observeHotlineOverrides().map { overrides ->
        val overrideMap = overrides.associateBy { it.hotlineId }
        CampusData.hotlines.map { hotline ->
            val override = overrideMap[hotline.id]
            if (override != null) {
                val parsedNumbers = override.numbers.split(",").map { it.trim() }.filter { it.isNotBlank() }
                if (parsedNumbers.isNotEmpty()) {
                    hotline.copy(numbers = parsedNumbers)
                } else {
                    hotline
                }
            } else {
                hotline
            }
        }
    }

    // [LOGIC] Room Flow query observing audit log entries.
    val auditLogsFlow: Flow<List<AuditLogEntity>> = dao.observeAuditLogs()

    suspend fun togglePin(officeId: String) = dao.togglePin(officeId)

    suspend fun toggleRequirement(key: String) = dao.toggleRequirement(key)

    suspend fun saveSearch(query: String) {
        val trimmedLower = query.trim().lowercase()
        if (trimmedLower.isNotEmpty()) {
            dao.saveSearch(RecentSearchEntity(trimmedLower))
            dao.pruneRecentSearches(MAX_RECENT_SEARCHES)
        }
    }

    suspend fun saveOfficeHoursOverride(officeId: String, opensAt: String?, closesAt: String?, note: String?) {
        val currentOffice = CampusData.office(officeId)
        val oldVal = currentOffice?.hours?.label ?: "Unknown"
        val entity = OfficeHoursOverrideEntity(officeId = officeId, opensAt = opensAt, closesAt = closesAt, note = note)
        dao.saveOfficeHoursOverride(entity)

        val opensStr = opensAt ?: "N/A"
        val closesStr = closesAt ?: "N/A"
        val newVal = "$opensStr - $closesStr" + (if (!note.isNullOrBlank()) " ($note)" else "")
        dao.insertAuditLog(AuditLogEntity(action = "HOURS_EDIT", target = officeId, oldValue = oldVal, newValue = newVal))
    }

    suspend fun revertOfficeHours(officeId: String) {
        val override = dao.getOfficeHoursOverride(officeId)
        val oldVal = if (override != null) "${override.opensAt} - ${override.closesAt}" else "Override"
        dao.deleteOfficeHoursOverride(officeId)
        dao.insertAuditLog(AuditLogEntity(action = "HOURS_REVERT", target = officeId, oldValue = oldVal, newValue = "DEFAULT"))
    }

    suspend fun saveHotlineOverride(hotlineId: String, numbers: List<String>) {
        val currentHotline = CampusData.hotlines.find { it.id == hotlineId }
        val oldVal = currentHotline?.numbers?.joinToString(", ") ?: "Unknown"
        val numbersStr = numbers.joinToString(", ")
        val entity = HotlineOverrideEntity(hotlineId = hotlineId, numbers = numbersStr)
        dao.saveHotlineOverride(entity)

        dao.insertAuditLog(AuditLogEntity(action = "HOTLINE_EDIT", target = hotlineId, oldValue = oldVal, newValue = numbersStr))
    }

    suspend fun revertHotline(hotlineId: String) {
        val override = dao.getHotlineOverride(hotlineId)
        val oldVal = override?.numbers ?: "Override"
        dao.deleteHotlineOverride(hotlineId)
        dao.insertAuditLog(AuditLogEntity(action = "HOTLINE_REVERT", target = hotlineId, oldValue = oldVal, newValue = "DEFAULT"))
    }

    suspend fun recordAuditLog(action: String, target: String, oldValue: String, newValue: String) {
        dao.insertAuditLog(AuditLogEntity(action = action, target = target, oldValue = oldValue, newValue = newValue))
    }

    suspend fun cleanStaleRows() {
        val validOfficeIds = CampusData.offices.map { it.id }
        dao.deleteStalePins(validOfficeIds)

        val validReqKeys = mutableListOf<String>()
        CampusData.services.forEach { service ->
            service.requirements.forEach { req ->
                validReqKeys.add("${service.id}#${req.id}")
            }
        }
        dao.deleteStaleRequirements(validReqKeys)
    }

    suspend fun clearRecentSearches() = dao.clearRecentSearches()

    suspend fun clearPinnedOffices() = dao.clearPinnedOffices()

    suspend fun clearCheckedRequirements() = dao.clearCheckedRequirements()

    suspend fun clearAllData() = dao.clearAllData()

    suspend fun restoreBackup(pins: Set<String>, requirements: Set<String>) {
        dao.clearPinnedOffices()
        dao.clearCheckedRequirements()
        dao.insertPinnedOffices(pins.map { PinnedOfficeEntity(it) })
        dao.insertCheckedRequirements(requirements.map { CheckedRequirementEntity(it) })
    }

    companion object {
        const val MAX_RECENT_SEARCHES = 5
    }
}
