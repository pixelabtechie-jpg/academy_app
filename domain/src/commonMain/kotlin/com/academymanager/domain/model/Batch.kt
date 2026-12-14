package com.academymanager.domain.model

import kotlinx.datetime.DayOfWeek

enum class Sport(val emoji: String, val displayName: String) {
    CRICKET("🏏", "Cricket"),
    FOOTBALL("⚽", "Football"),
    BASKETBALL("🏀", "Basketball"),
    TENNIS("🎾", "Tennis"),
    BADMINTON("🏸", "Badminton"),
    SWIMMING("🏊", "Swimming"),
    ATHLETICS("🏃", "Athletics"),
    VOLLEYBALL("🏐", "Volleyball"),
    TABLE_TENNIS("🏓", "Table Tennis"),
    GYMNASTICS("🤸", "Gymnastics"),
    OTHER("🏅", "Other")
}

data class BatchSchedule(
    val days: List<DayOfWeek> = emptyList(),
    val startTime: String = "09:00",
    val endTime: String = "10:00"
)

data class Batch(
    val id: String = "",
    val academyId: String = "",
    val name: String = "",
    val sport: String = "",
    val coachId: String = "",
    val courtId: String = "",
    val branchName: String = "",
    val schedule: BatchSchedule = BatchSchedule(),
    val capacity: Int = 20,
    val feeAmount: Double = 0.0,
    val startDate: String = "",
    val endDate: String = "",
    val status: String = "ACTIVE"
)
