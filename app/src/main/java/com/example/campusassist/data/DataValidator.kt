package com.example.campusassist.data

import com.example.campusassist.util.isValidPhoneNumber

/**
 * Validates [CampusData] for data integrity at app startup:
 * 1. Unique IDs for offices, services, forms, and hotlines.
 * 2. Every referenced office/service exists.
 * 3. Every hotline has at least one valid phone number.
 * 4. No blank names or IDs.
 * 5. Every office with an opensAt has a closesAt that is strictly later.
 */
object DataValidator {

    /**
     * Runs all integrity checks on [CampusData].
     * Returns a list of human-readable problem descriptions (empty if valid).
     */
    fun validate(): List<String> {
        val problems = mutableListOf<String>()

        val officeIds = mutableSetOf<String>()
        val serviceIds = mutableSetOf<String>()
        val formCodes = mutableSetOf<String>()
        val hotlineIds = mutableSetOf<String>()

        // 1. Validate Offices
        CampusData.offices.forEach { office ->
            if (office.id.isBlank()) {
                problems.add("Office contains a blank ID")
            } else if (!officeIds.add(office.id)) {
                problems.add("Duplicate office ID: '${office.id}'")
            }

            if (office.name.isBlank()) {
                problems.add("Office '${office.id}' has a blank name")
            }

            office.rooms.forEach { room ->
                if (room.name.isBlank()) {
                    problems.add("Office '${office.id}' contains a room with a blank name")
                }
            }

            val hours = office.hours
            if (hours.opensAt != null) {
                if (hours.closesAt == null) {
                    problems.add("Office '${office.id}' has opensAt (${hours.opensAt}) but closesAt is null")
                } else if (!hours.closesAt.isAfter(hours.opensAt)) {
                    problems.add("Office '${office.id}' has closesAt (${hours.closesAt}) not after opensAt (${hours.opensAt})")
                }
            }
        }

        // 2. Validate Services
        CampusData.services.forEach { service ->
            if (service.id.isBlank()) {
                problems.add("Service contains a blank ID")
            } else if (!serviceIds.add(service.id)) {
                problems.add("Duplicate service ID: '${service.id}'")
            }

            if (service.title.isBlank()) {
                problems.add("Service '${service.id}' has a blank title")
            }

            if (service.officeId.isBlank()) {
                problems.add("Service '${service.id}' has a blank officeId")
            } else if (service.officeId !in officeIds) {
                problems.add("Service '${service.id}' references non-existent officeId '${service.officeId}'")
            }

            service.clearanceRoute.forEach { step ->
                if (step.officeId != null && step.officeId !in officeIds) {
                    problems.add("Service '${service.id}' clearance step references non-existent officeId '${step.officeId}'")
                }
            }
        }

        // 3. Validate Forms
        CampusData.forms.forEach { form ->
            if (form.code.isBlank()) {
                problems.add("Form contains a blank code")
            } else if (!formCodes.add(form.code)) {
                problems.add("Duplicate form code: '${form.code}'")
            }

            if (form.title.isBlank()) {
                problems.add("Form '${form.code}' has a blank title")
            }

            if (form.officeId.isBlank()) {
                problems.add("Form '${form.code}' has a blank officeId")
            } else if (form.officeId !in officeIds) {
                problems.add("Form '${form.code}' references non-existent officeId '${form.officeId}'")
            }
        }

        // 4. Validate Hotlines
        CampusData.hotlines.forEach { hotline ->
            if (hotline.id.isBlank()) {
                problems.add("Hotline contains a blank ID")
            } else if (!hotlineIds.add(hotline.id)) {
                problems.add("Duplicate hotline ID: '${hotline.id}'")
            }

            if (hotline.name.isBlank()) {
                problems.add("Hotline '${hotline.id}' has a blank name")
            }

            val validNumbers = hotline.numbers.filter { isValidPhoneNumber(it) }
            if (validNumbers.isEmpty()) {
                problems.add("Hotline '${hotline.id}' does not have at least one valid phone number")
            }
        }

        // 5. Validate Spotlights
        CampusData.spotlights.forEach { (persona, spotlight) ->
            if (spotlight.officeId.isBlank()) {
                problems.add("Spotlight for $persona has a blank officeId")
            } else if (spotlight.officeId !in officeIds) {
                problems.add("Spotlight for $persona references non-existent officeId '${spotlight.officeId}'")
            }
        }

        // 6. Validate Frequent Service IDs
        CampusData.frequentServiceIds.forEach { serviceId ->
            if (serviceId !in serviceIds) {
                problems.add("Frequent service ID '$serviceId' does not exist in services")
            }
        }

        return problems
    }
}
