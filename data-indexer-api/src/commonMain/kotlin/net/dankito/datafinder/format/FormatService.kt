package net.dankito.datafinder.format

import net.dankito.datetime.Instant
import net.dankito.datetime.LocalDateTime
import net.dankito.datetime.format.pattern.DateTimeComponentFormatter
import net.dankito.datetime.format.pattern.DateTimeFormatPatternParser

open class FormatService {

    companion object {
        private const val unit = 1024.0

        private val units = listOf("KB", "MB", "GB", "TB", "PB", "EB")

        // TODO: localize
        private val DecimalSeparator = ','

        private val dateTimeFormat = DateTimeFormatPatternParser.Default.parse("dd.MM.yy HH:mm:ss")

        val Default = FormatService()
    }


    open fun formatFileSize(sizeInBytes: Long, decimalSeparator: Char = DecimalSeparator): String {
        if (sizeInBytes < 1024) {
            return "$sizeInBytes B"
        }

        var value = sizeInBytes.toDouble()
        var index = 0

        while (value >= unit && index < units.lastIndex) {
            value /= unit
            index++
        }

        return formatWithTwoDecimals(value, decimalSeparator) + " " + units[index - 1]
    }


    open fun formatPercentage(percent: Float, decimalSeparator: Char = DecimalSeparator): String =
        formatWithTwoDecimals(percent.toDouble(), decimalSeparator) + " %"

    open fun formatDateTime(instant: Instant): String =
        formatDateTime(instant.toLocalDateTimeAtSystemTimeZone())

    open fun formatDateTime(dateTime: LocalDateTime): String =
        DateTimeComponentFormatter.Default.format(dateTime, dateTimeFormat)


    open fun formatDuration(durationInSeconds: Int?): String? =
        if (durationInSeconds == null) {
            null
        } else {
            val hours = durationInSeconds / 3_600
            val minutes = (durationInSeconds / 60) % 60
            val seconds = durationInSeconds % 60

            if (hours > 0) {
                twoDecimalPlaces(hours) + ":" + twoDecimalPlaces(minutes) + ":" + twoDecimalPlaces(seconds) + " h"
            } else {
                twoDecimalPlaces(minutes) + ":" + twoDecimalPlaces(seconds) + " min"
            }
        }


    protected open fun twoDecimalPlaces(value: Int): String =
        value.toString().padStart(2, '0')

    protected open fun formatWithTwoDecimals(value: Double, decimalSeparator: Char = DecimalSeparator): String {
        val rounded = kotlin.math.round(value * 100.0) / 100.0
        val text = rounded.toString()

        val dotIndex = text.indexOf('.')
        return if (dotIndex == -1) {
            text + decimalSeparator + "00"
        } else {
            val decimals = text.substringAfter('.')
            text.substringBefore('.') + decimalSeparator + decimals.padEnd(2, '0')
        }
    }

}