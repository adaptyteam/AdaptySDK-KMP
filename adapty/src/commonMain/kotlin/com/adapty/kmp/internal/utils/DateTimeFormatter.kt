package com.adapty.kmp.internal.utils

import com.adapty.kmp.internal.logger
import kotlinx.datetime.LocalDateTime

internal fun Map<String, LocalDateTime>.asAdaptyValidDateTimeFormat(): Map<String, String> {
    return this.mapValues { (_, localDateTime) -> localDateTime.asAdaptyValidDateTimeFormat() }
}

//LocalDateTime should be in UTC format
internal fun LocalDateTime.asAdaptyValidDateTimeFormat(): String {
    // Milliseconds (3 digits)
    val ms = (this.nanosecond / 1_000_000).toString().padStart(3, '0')
    val offset = "Z" // UTC offset for UTC

    return "${this.year}-${this.monthNumber.toString().padStart(2, '0')}-" +
            "${this.dayOfMonth.toString().padStart(2, '0')}T" +
            "${this.hour.toString().padStart(2, '0')}:" +
            "${this.minute.toString().padStart(2, '0')}:" +
            "${this.second.toString().padStart(2, '0')}.$ms$offset"

}

private val UTC_OFFSET_SUFFIXES = listOf("Z", "+00:00", "+0000")

// The contract's Date is an ISO 8601 UTC timestamp: fractional seconds are optional and the
// UTC designator may be written as an offset. Non-UTC offsets still fail.
internal fun String.parseAdaptyDateTimeToLocalDateTime(): LocalDateTime {
    return try {
        LocalDateTime.parse(UTC_OFFSET_SUFFIXES.fold(this) { value, suffix -> value.removeSuffix(suffix) })
    } catch (e: IllegalArgumentException) {
        logger.log("Error while parsing date time: $e")
        throw e
    }
}