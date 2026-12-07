package com.academymanager.core.common

import kotlinx.datetime.Clock
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.toLocalDateTime
import platform.Foundation.NSDate
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSLocale
import platform.Foundation.NSNumber
import platform.Foundation.NSNumberFormatter
import platform.Foundation.NSNumberFormatterDecimalStyle
import platform.Foundation.NSUUID
import platform.Foundation.currentLocale
import platform.Foundation.dateWithTimeIntervalSince1970

actual fun currentTimeMillis(): Long = Clock.System.now().toEpochMilliseconds()

actual fun randomUuid(): String = NSUUID().UUIDString()

actual fun formatEpochMillis(millis: Long, pattern: String): String {
    val date = NSDate.dateWithTimeIntervalSince1970(millis / 1000.0)
    val formatter = NSDateFormatter().apply {
        dateFormat = pattern
        locale = NSLocale.currentLocale
    }
    return formatter.stringFromDate(date)
}

actual fun formatCurrencyInr(amount: Double): String {
    val formatter = NSNumberFormatter().apply {
        numberStyle = NSNumberFormatterDecimalStyle
        maximumFractionDigits = 0u
        locale = NSLocale(localeIdentifier = "en_IN")
    }
    val formatted = formatter.stringFromNumber(NSNumber(double = amount)) ?: amount.toLong().toString()
    return "₹$formatted"
}

actual fun isSameDay(millisA: Long, millisB: Long): Boolean {
    val tz = TimeZone.currentSystemDefault()
    val dateA = Instant.fromEpochMilliseconds(millisA).toLocalDateTime(tz).date
    val dateB = Instant.fromEpochMilliseconds(millisB).toLocalDateTime(tz).date
    return dateA == dateB
}

actual fun startOfCurrentMonthMillis(): Long {
    val tz = TimeZone.currentSystemDefault()
    val now = Clock.System.now().toLocalDateTime(tz)
    val daysElapsed = now.dayOfMonth - 1
    return Clock.System.now().minus(daysElapsed, DateTimeUnit.DAY, tz).toEpochMilliseconds()
}

actual fun daysAgoMillis(days: Int): Long {
    val tz = TimeZone.currentSystemDefault()
    return Clock.System.now().minus(days, DateTimeUnit.DAY, tz).toEpochMilliseconds()
}
