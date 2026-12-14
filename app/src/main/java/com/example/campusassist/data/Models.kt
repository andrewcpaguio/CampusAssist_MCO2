package com.example.campusassist.data

import androidx.compose.ui.graphics.vector.ImageVector
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

/** Visual tone used to color badges, icon boxes, and hotline cards. */
enum class Tone { NEUTRAL, PRIMARY, SECONDARY, TERTIARY, ERROR }

/** A small labelled pill (e.g. "Admin Hall • Wing A", "Window 2"). */
data class Tag(
    val text: String,
    val icon: ImageVector? = null,
    val tone: Tone = Tone.NEUTRAL
)

/** One numbered step of a procedure, route, or emergency protocol. */
data class Step(
    val title: String,
    val description: String,
    val isWarning: Boolean = false,
    val officeId: String? = null
)

/** A room within a campus office/building. */
data class CampusRoom(
    val name: String,
    val floor: String?,
    val section: String? = null
)

enum class OfficeCategory(val label: String) {
    ACADEMIC("Academic"),
    STUDENT_AFFAIRS("Student Affairs"),
    ADMINISTRATIVE("Administrative"),
    HEALTH_SAFETY("Health & Safety"),
    FACILITIES("Facilities")
}

/** A service handled at an office, shown in the office details accordion. */
data class HandledService(
    val title: String,
    val icon: ImageVector,
    val description: String,
    val tags: List<Tag>
)

/** Office operating hours. A null [opensAt] means the office is open 24/7. */
data class OfficeHours(
    val note: String? = null,
    val opensAt: LocalTime? = null,
    val closesAt: LocalTime? = null,
    val lunchStart: LocalTime? = null,
    val lunchEnd: LocalTime? = null,
    val weekdaysOnly: Boolean = true,
    val closedDates: List<LocalDate> = emptyList(),
    val overrideLabel: String? = null
) {
    constructor(
        label: String,
        note: String? = null,
        opensAt: LocalTime? = null,
        closesAt: LocalTime? = null,
        weekdaysOnly: Boolean = true,
        lunchStart: LocalTime? = null,
        lunchEnd: LocalTime? = null,
        closedDates: List<LocalDate> = emptyList()
    ) : this(
        note = note,
        opensAt = opensAt,
        closesAt = closesAt,
        lunchStart = lunchStart,
        lunchEnd = lunchEnd,
        weekdaysOnly = weekdaysOnly,
        closedDates = closedDates,
        overrideLabel = if (opensAt == null && closesAt == null) label else null
    )

    val label: String
        get() {
            if (overrideLabel != null) return overrideLabel
            if (opensAt == null || closesAt == null) return "24/7"
            val days = if (weekdaysOnly) "Mon – Fri" else "Mon – Sun"
            val openStr = formatTime(opensAt)
            val closeStr = formatTime(closesAt)
            return "$days, $openStr – $closeStr"
        }

    fun isOpenAt(dateTime: LocalDateTime = LocalDateTime.now(MANILA_ZONE)): Boolean {
        if (closedDates.contains(dateTime.toLocalDate())) return false
        if (opensAt == null || closesAt == null) return true

        val isWeekend = dateTime.dayOfWeek == DayOfWeek.SATURDAY ||
            dateTime.dayOfWeek == DayOfWeek.SUNDAY
        if (weekdaysOnly && isWeekend) return false

        val time = dateTime.toLocalTime()
        if (time.isBefore(opensAt) || !time.isBefore(closesAt)) return false

        if (lunchStart != null && lunchEnd != null) {
            if (!time.isBefore(lunchStart) && time.isBefore(lunchEnd)) {
                return false
            }
        }

        return true
    }

    companion object {
        val MANILA_ZONE: ZoneId = ZoneId.of("Asia/Manila")

        private fun formatTime(time: LocalTime): String {
            val hour12 = when (val h = time.hour % 12) {
                0 -> 12
                else -> h
            }
            val minute = if (time.minute == 0) "" else ":${time.minute.toString().padStart(2, '0')}"
            val amPm = if (time.hour < 12) "AM" else "PM"
            return "$hour12$minute $amPm"
        }
    }
}

data class Office(
    val id: String,
    val name: String,
    val department: String,
    val icon: ImageVector,
    val categories: Set<OfficeCategory>,
    // Directory card
    val locationTag: Tag,
    val highlightTag: Tag,
    val address: String,
    val hours: OfficeHours,
    val contactSummary: String,
    val emergencyLine: String? = null,
    val tagsTitle: String,
    val tags: List<String>,
    val servicesTitle: String,
    val servicesProvided: List<String>,
    // Bottom sheet / details
    val floor: String,
    val wayfindingNote: String,
    val head: String,
    val headTitle: String,
    val phoneLabel: String,
    val phoneNumber: String,
    val email: String,
    val landmarkNote: String,
    val walkNote: String,
    val landmarks: List<Tag>,
    val handledServices: List<HandledService>,
    val requirementsNote: String,
    val tip: String,
    val routeLabel: String,
    val routeSteps: List<Step>,
    val keywords: String,
    val rooms: List<CampusRoom> = emptyList()
) {
    private val searchTerms: List<String> by lazy {
        listOf(name, department, address, floor, contactSummary, keywords)
            .plus(tags)
            .plus(rooms.map { it.name })
            .plus(rooms.mapNotNull { it.floor })
            .plus(rooms.mapNotNull { it.section })
            .map { it.lowercase() }
    }

    fun matches(query: String): Boolean {
        val term = query.trim().lowercase()
        if (term.isEmpty()) return true
        return searchTerms.any { it.contains(term) }
    }
}

enum class ServiceCategory(val label: String) {
    ID_CLEARANCE("ID & Clearance"),
    ACADEMIC("Academic Records"),
    HEALTH("Health Services"),
    FINANCIAL("Financial / Cashier")
}

data class Requirement(
    val id: String,
    val text: String
)

data class CampusService(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val category: ServiceCategory,
    val durationTag: Tag,
    val officeId: String,
    val officeName: String,
    val officeIcon: ImageVector,
    val locationNote: String,
    val fee: String,
    val requirements: List<Requirement> = emptyList(),
    val steps: List<Step> = emptyList(),
    val involvedOffices: List<Tag> = emptyList(),
    val clearanceRoute: List<Step> = emptyList(),
    val quickLabel: String,
    val quickBadge: Tag,
    val keywords: String
) {
    val isMultiOffice: Boolean get() = clearanceRoute.isNotEmpty()

    private val searchTerms: List<String> by lazy {
        listOf(title, subtitle, officeName, keywords, category.label)
            .plus(requirements.map { it.text })
            .plus(steps.map { it.title })
            .map { it.lowercase() }
    }

    fun matches(query: String): Boolean {
        val term = query.trim().lowercase()
        if (term.isEmpty()) return true
        return searchTerms.any { it.contains(term) }
    }
}

/** A downloadable/offline requirement form, e.g. "REG-01 TOR Application Form". */
data class CampusForm(
    val code: String,
    val title: String,
    val description: String,
    val officeId: String,
    val availability: String,
    val fee: String,
    val sizeKb: Int,
    val sampleGuide: List<String>,
    val keywords: String
) {
    private val searchTerms: List<String> by lazy {
        listOf(code, title, description, keywords).map { it.lowercase() }
    }

    fun matches(query: String): Boolean {
        val term = query.trim().lowercase()
        if (term.isEmpty()) return true
        return searchTerms.any { it.contains(term) }
    }
}

enum class HotlineGroup(val label: String) {
    NWSSU("NWSSU Emergency Hotlines"),
    CALBAYOG_CITY("Calbayog City Emergency Hotlines")
}

data class Hotline(
    val id: String,
    val name: String,
    val badge: String?,
    val location: String,
    val numbers: List<String>,
    val icon: ImageVector,
    val actionIcon: ImageVector,
    val actionLabel: String,
    val tone: Tone,
    val keywords: String,
    val group: HotlineGroup
) {
    private val searchTerms: List<String> by lazy {
        listOf(name, location, keywords)
            .plus(numbers)
            .map { it.lowercase() }
    }

    fun matches(query: String): Boolean {
        val term = query.trim().lowercase()
        if (term.isEmpty()) return true
        return searchTerms.any { it.contains(term) }
    }
}

data class EmergencyProtocol(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val tone: Tone,
    val steps: List<Step>
)

data class GuideTopic(
    val title: String,
    val icon: ImageVector,
    val description: String
)

/** Audience persona selected on the dashboard. */
enum class Persona(val label: String) {
    STUDENTS("Students"),
    FACULTY("Faculty & Staff"),
    VISITORS("Visitors")
}

data class Spotlight(
    val location: String,
    val title: String,
    val description: String,
    val walkTime: String,
    val officeId: String
)
