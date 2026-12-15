package com.academymanager.domain.model

import com.academymanager.core.common.currentTimeMillis

data class Student(
    val id: String = "",
    val academyId: String = "",
    val name: String = "",
    val phone: String = "",
    val dob: String = "",
    val photoUrl: String = "",
    val batchIds: List<String> = emptyList(),
    /** Parent / guardian phone (backend `parentPhone`). */
    val emergencyContact: String = "",
    val residentialAddress: String = "",
    val joinDate: Long = currentTimeMillis(),
    val subAcademyId: String = "",
    val branchName: String = "",
    val admissionNumber: String = "",
    val email: String = "",
    val gender: String = "",
    val status: String = "",
    val monthlyFee: Double? = null,
    /** yyyy-MM-dd, as the backend sends it. */
    val nextFeeDueDate: String = "",
    /** dd/MM/yyyy. */
    val joiningDate: String = "",
    val bloodGroup: String = "",
    val medicalInfo: String = "",
    val additionalInfo: String = "",
    val parentName: String = "",
    val parentEmail: String = "",
    val alternatePhone: String = "",
    val rfidUid: String = "",
    val batchNames: List<String> = emptyList(),
    val pendingFeeAmount: Double = 0.0,
    val studentUsername: String = "",
    val parentUsername: String = ""
)

/** A newly created student with the sign-in details the backend generated. Passwords are shown only once. */
data class CreatedStudent(
    val id: String,
    val studentLogin: String = "",
    val studentPassword: String = "",
    val parentLogin: String = "",
    val parentPassword: String = ""
)
