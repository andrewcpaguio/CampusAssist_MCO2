package com.example.campusassist.data

/**
 * Result data class holding restored backup statistics and parsed entity sets.
 */
data class BackupRestoreResult(
    val restoredPins: Set<String>,
    val restoredRequirements: Set<String>,
    val pinCount: Int,
    val reqCount: Int
)

/**
 * Manager handling offline JSON backup export and strict validation import (with 100 KB size limit and ID filtering).
 */
object BackupManager {

    private const val CURRENT_VERSION = 1
    const val MAX_FILE_SIZE_BYTES = 100 * 1024L // 100 KB

    /**
     * Exports backup data to JSON string format.
     */
    fun exportToJson(pinned: Set<String>, checked: Set<String>): String {
        val sb = StringBuilder()
        sb.append("{\n")
        sb.append("  \"version\": $CURRENT_VERSION,\n")
        sb.append("  \"pinnedOfficeIds\": [")
        sb.append(pinned.sorted().joinToString(", ") { "\"$it\"" })
        sb.append("],\n")
        sb.append("  \"checkedRequirements\": [")
        sb.append(checked.sorted().joinToString(", ") { "\"$it\"" })
        sb.append("]\n")
        sb.append("}")
        return sb.toString()
    }

    /**
     * Imports and strictly validates backup data from JSON string.
     * Throws IllegalArgumentException or IllegalStateException on validation failures (size, version, malformed JSON).
     */
    fun importFromJson(jsonString: String, maxSizeBytes: Long = MAX_FILE_SIZE_BYTES): BackupRestoreResult {
        val bytes = jsonString.toByteArray(Charsets.UTF_8)
        require(bytes.size <= maxSizeBytes) { "File size exceeds 100 KB limit." }

        val trimmed = jsonString.trim()
        require(trimmed.startsWith("{") && trimmed.endsWith("}")) { "Invalid JSON format." }

        // Extract version
        val versionMatch = Regex("\"version\"\\s*:\\s*(\\d+)").find(trimmed)
        val version = versionMatch?.groupValues?.get(1)?.toIntOrNull() ?: throw IllegalArgumentException("Missing or invalid backup version.")
        require(version == CURRENT_VERSION) { "Unsupported backup version: $version." }

        // Extract pinnedOfficeIds array
        val pins = mutableSetOf<String>()
        val pinsBlockMatch = Regex("\"pinnedOfficeIds\"\\s*:\\s*\\[(.*?)\\]", RegexOption.DOT_MATCHES_ALL).find(trimmed)
        if (pinsBlockMatch != null) {
            val content = pinsBlockMatch.groupValues[1]
            Regex("\"([^\"]+)\"").findAll(content).forEach {
                pins.add(it.groupValues[1])
            }
        }

        // Extract checkedRequirements array
        val reqs = mutableSetOf<String>()
        val reqsBlockMatch = Regex("\"checkedRequirements\"\\s*:\\s*\\[(.*?)\\]", RegexOption.DOT_MATCHES_ALL).find(trimmed)
        if (reqsBlockMatch != null) {
            val content = reqsBlockMatch.groupValues[1]
            Regex("\"([^\"]+)\"").findAll(content).forEach {
                reqs.add(it.groupValues[1])
            }
        }

        // Validate against CampusData
        val validOfficeIds = CampusData.offices.map { it.id }.toSet()
        val validReqKeys = mutableSetOf<String>()
        CampusData.services.forEach { service ->
            service.requirements.forEach { req ->
                validReqKeys.add("${service.id}#${req.id}")
            }
        }

        val filteredPins = pins.filter { it in validOfficeIds }.toSet()
        val filteredReqs = reqs.filter { it in validReqKeys }.toSet()

        return BackupRestoreResult(
            restoredPins = filteredPins,
            restoredRequirements = filteredReqs,
            pinCount = filteredPins.size,
            reqCount = filteredReqs.size
        )
    }
}
