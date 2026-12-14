package com.academymanager.shared.util

import com.academymanager.core.common.isoToLocalLabel
import kotlinx.datetime.Clock
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime

internal fun today(): LocalDate = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date

/** The first day of the month [offset] months from now; 0 is this month. */
internal fun monthStart(offset: Int = 0): LocalDate {
    val now = today()
    return LocalDate(now.year, now.monthNumber, 1).plus(offset, DateTimeUnit.MONTH)
}

internal fun LocalDate.lastDayOfMonth(): LocalDate =
    LocalDate(year, monthNumber, 1).plus(1, DateTimeUnit.MONTH).minus(1, DateTimeUnit.DAY)

/** "2026-12", the form the backend takes for months. */
internal fun LocalDate.toMonthKey(): String = toString().take(7)

/** "Dec 2026". */
internal fun LocalDate.toMonthLabel(): String = isoToLocalLabel(toString(), "MMM yyyy")

/** Every month from [startMonth] up to, but not including, [endMonth]; both "yyyy-MM". */
internal fun monthKeysBetween(startMonth: String, endMonth: String): List<String> {
    val start = runCatching { LocalDate.parse("$startMonth-01") }.getOrNull() ?: return emptyList()
    val end = runCatching { LocalDate.parse("$endMonth-01") }.getOrNull() ?: return listOf(startMonth)
    return generateSequence(start) { it.plus(1, DateTimeUnit.MONTH) }.takeWhile { it < end }.take(60).map { it.toMonthKey() }.toList()
}
