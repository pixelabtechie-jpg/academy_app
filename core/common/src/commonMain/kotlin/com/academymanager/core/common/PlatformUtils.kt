package com.academymanager.core.common

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime

expect fun currentTimeMillis(): Long

expect fun randomUuid(): String

expect fun formatEpochMillis(millis: Long, pattern: String): String

expect fun formatCurrencyInr(amount: Double): String

expect fun isSameDay(millisA: Long, millisB: Long): Boolean

expect fun startOfCurrentMonthMillis(): Long

expect fun daysAgoMillis(days: Int): Long

fun Long.toFormattedDate(pattern: String = "dd MMM yyyy"): String =
    formatEpochMillis(this, pattern)

fun addDaysToMillis(millis: Long, days: Int): Long =
    millis + days * 24L * 60L * 60L * 1000L

fun yearOfMillis(millis: Long): Int =
    Instant.fromEpochMilliseconds(millis).toLocalDateTime(TimeZone.currentSystemDefault()).year

fun dayOfWeekOfMillis(millis: Long): DayOfWeek =
    Instant.fromEpochMilliseconds(millis).toLocalDateTime(TimeZone.currentSystemDefault()).dayOfWeek

fun hourOfMillis(millis: Long): Int =
    Instant.fromEpochMilliseconds(millis).toLocalDateTime(TimeZone.currentSystemDefault()).hour

fun epochMillisForDate(year: Int, month1Based: Int, day: Int): Long =
    LocalDate(year, month1Based, day)
        .atStartOfDayIn(TimeZone.currentSystemDefault())
        .toEpochMilliseconds()

fun daysBetweenMillis(fromMillis: Long, toMillis: Long): Long =
    (toMillis - fromMillis) / (24L * 60L * 60L * 1000L)
