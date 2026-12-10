package com.academymanager.domain.model

enum class UserRole { OWNER, COACH, PARENT, STUDENT }

data class UserProfile(
    val uid: String = "",
    val role: UserRole = UserRole.PARENT,
    val academyId: String = "",
    val studentId: String? = null
)
