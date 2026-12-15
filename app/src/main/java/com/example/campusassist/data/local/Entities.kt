package com.example.campusassist.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity representing an office the user pinned ("Save Pin" / bookmark) in Room database.
 * Stored in Room to persist user data across app restarts.
 */
@Entity(tableName = "pinned_offices")
data class PinnedOfficeEntity(
    @PrimaryKey val officeId: String,
    val pinnedAt: Long = System.currentTimeMillis()
)

/**
 * Entity representing a requirement the user ticked in a service checklist.
 * Key format: "serviceId#index". Persisted in Room database.
 */
@Entity(tableName = "checked_requirements")
data class CheckedRequirementEntity(
    @PrimaryKey val requirementKey: String,
    val checkedAt: Long = System.currentTimeMillis()
)

/**
 * Entity representing a search query entered by the user, shown as "Recent Searches".
 * Persisted in Room database.
 */
@Entity(tableName = "recent_searches")
data class RecentSearchEntity(
    @PrimaryKey val query: String,
    val searchedAt: Long = System.currentTimeMillis()
)

/**
 * Staff override entity for office operating hours stored in Room database.
 */
@Entity(tableName = "office_hours_override")
data class OfficeHoursOverrideEntity(
    @PrimaryKey val officeId: String,
    val opensAt: String?,
    val closesAt: String?,
    val note: String? = null,
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * Staff override entity for hotline phone numbers stored in Room database.
 */
@Entity(tableName = "hotline_number_override")
data class HotlineOverrideEntity(
    @PrimaryKey val hotlineId: String,
    val numbers: String,
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * Audit log entity recording all staff edits, logins, failures, lockouts, and reverts in Room database.
 * Never stores raw PINs or secrets.
 */
@Entity(tableName = "audit_log")
data class AuditLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val action: String,
    val target: String,
    val oldValue: String,
    val newValue: String
)
