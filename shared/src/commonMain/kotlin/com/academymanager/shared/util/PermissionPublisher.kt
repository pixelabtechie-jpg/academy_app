package com.academymanager.shared.util

import com.academymanager.domain.repository.OperationsRepository

internal val APP_SECTION_TO_RESOURCES: Map<String, List<String>> = mapOf(
    "Students" to listOf("STUDENTS", "PARENTS"),
    "Batches" to listOf("BATCHES", "ATTENDANCE", "TRAINING_SCHEDULES"),
    "Fees" to listOf("FEES", "BILLING", "PAYMENTS"),
    "Tournament Fees" to listOf("FEES", "TOURNAMENTS"),
    "Enquiries" to listOf("ENQUIRIES"),
    "Accounts" to listOf("ACCOUNTS", "EXPENSES", "INCOME", "INVOICES"),
    "Reports" to listOf("REPORTS", "ANALYTICS"),
    "Team" to listOf("COACHES", "MANAGERS", "USERS"),
    "Settings" to listOf("SETTINGS", "PROFILE"),
    "Dropout Pool" to listOf("STUDENTS"),
    "Communicator" to listOf("OUTREACH", "NOTIFICATIONS"),
    "Tournaments" to listOf("TOURNAMENTS", "COURSES"),
    "Assessments" to listOf("EXAMS"),
    "Holidays" to listOf("HOLIDAYS"),
    "Staff Attendance" to listOf("STAFF_ATTENDANCE"),
    "Academy Updates" to listOf("ACADEMY_UPDATES")
)

internal suspend fun loadPermissionTemplates(
    operationsRepository: OperationsRepository
): Result<List<Map<*, *>>> =
    operationsRepository.getPath("/api/v1/permission-templates").map { res ->
        res.rows("items").ifEmpty { res.rows("content") }.ifEmpty { res.rows("data") }
    }

internal suspend fun loadPublishedSectionsForUser(
    operationsRepository: OperationsRepository,
    userId: String
): Result<Pair<Set<String>, Boolean>> {
    if (userId.isBlank()) return Result.failure(IllegalArgumentException("User ID not available"))
    return operationsRepository.getPath("/api/v1/permissions/users/$userId").map { profile ->
        val effective = profile.rows("publishedEffective")
        val allowedResources = effective
            .filter { it["allowed"] as? Boolean == true }
            .map { it.text("resource").uppercase() }
            .toSet()
        val resolvedSections = APP_SECTION_TO_RESOURCES
            .filterValues { resources -> resources.any { it in allowedResources } }
            .keys
        val hasAllLocations = "SUB_ACADEMIES" in allowedResources ||
            effective.any { it["allowed"] as? Boolean == true && it.text("scope").equals("ACADEMY", ignoreCase = true) }
        resolvedSections to hasAllLocations
    }
}

internal suspend fun publishSectionsForUser(
    operationsRepository: OperationsRepository,
    userId: String,
    sections: Set<String>,
    allLocations: Boolean,
    reason: String
): Result<Unit> {
    if (userId.isBlank()) return Result.failure(IllegalArgumentException("User ID not available"))
    val myPerms = operationsRepository.getCollectionItems("default_academy", "auth/me/permissions")
        .getOrDefault(emptyList())
    val delegableByResource = linkedMapOf<String, MutableSet<String>>()
    myPerms.forEach { p ->
        if (p["allowed"] as? Boolean == true) {
            val res = p.text("resource").uppercase()
            val act = p.text("action").uppercase()
            if (res.isNotBlank() && act.isNotBlank()) {
                delegableByResource.getOrPut(res) { linkedSetOf() }.add(act)
            }
        }
    }

    val allowedResources = linkedSetOf("DASHBOARD")
    sections.forEach { section ->
        APP_SECTION_TO_RESOURCES[section]?.let { allowedResources.addAll(it) }
    }
    if (allLocations) {
        allowedResources.add("SUB_ACADEMIES")
    }

    val assignments = mutableListOf<Map<String, Any>>()
    allowedResources.forEach { resource ->
        val actions = delegableByResource[resource]?.toList()
            ?: if (resource == "DASHBOARD") listOf("VIEW") else listOf("VIEW", "CREATE", "UPDATE", "DELETE")
        actions.forEach { action ->
            assignments.add(
                mapOf(
                    "resource" to resource,
                    "action" to action,
                    "effect" to "ALLOW",
                    "scopeType" to "ACADEMY",
                    "branchIds" to emptyList<String>()
                )
            )
        }
    }

    val allMappedResources = APP_SECTION_TO_RESOURCES.values.flatten().toSet()
    (allMappedResources - allowedResources).forEach { resource ->
        if ("VIEW" in (delegableByResource[resource].orEmpty())) {
            assignments.add(
                mapOf(
                    "resource" to resource,
                    "action" to "VIEW",
                    "effect" to "DENY",
                    "scopeType" to "ACADEMY",
                    "branchIds" to emptyList<String>()
                )
            )
        }
    }

    return operationsRepository.postPath(
        "/api/v1/permissions/users/$userId/publish",
        mapOf(
            "reason" to reason,
            "assignments" to assignments
        )
    ).map { Unit }
}
