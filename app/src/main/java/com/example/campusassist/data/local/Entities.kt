package com.example.campusassist.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/** An office the user pinned ("Save Pin" / bookmark). */
@Entity(tableName = "pinned_offices")
data class PinnedOfficeEntity(
    @PrimaryKey val officeId: String,
    val pinnedAt: Long = System.currentTimeMillis()
)

/** A requirement the user ticked in a service checklist. Key format: "serviceId#index". */
@Entity(tableName = "checked_requirements")
data class CheckedRequirementEntity(
    @PrimaryKey val requirementKey: String,
    val checkedAt: Long = System.currentTimeMillis()
)

/** A query the user searched for, shown as "Recent Searches". */
@Entity(tableName = "recent_searches")
data class RecentSearchEntity(
    @PrimaryKey val query: String,
    val searchedAt: Long = System.currentTimeMillis()
)

/** Staff override for office operating hours. */
@Entity(tableName = "office_hours_override")
data class OfficeHoursOverrideEntity(
    @PrimaryKey val officeId: String,
    val opensAt: String?,
    val closesAt: String?,
    val note: String? = null,
    val updatedAt: Long = System.currentTimeMillis()
)

/** Staff override for hotline phone numbers. */
@Entity(tableName = "hotline_number_override")
data class HotlineOverrideEntity(
    @PrimaryKey val hotlineId: String,
    val numbers: String,
    val updatedAt: Long = System.currentTimeMillis()
)

/** Audit log recording all staff edits, logins, failures, lockouts, and reverts. */
@Entity(tableName = "audit_log")
data class AuditLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val action: String,
    val target: String,
    val oldValue: String,
    val newValue: String
)
