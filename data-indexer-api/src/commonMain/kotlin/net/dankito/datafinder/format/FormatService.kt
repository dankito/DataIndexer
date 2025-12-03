package net.dankito.datafinder.format

open class FormatService {

    companion object {
        private const val unit = 1024.0

        private val units = listOf("KB", "MB", "GB", "TB", "PB", "EB")

        val Default = FormatService()
    }


    open fun formatFileSize(sizeInBytes: Long): String {
        if (sizeInBytes < 1024) {
            return "$sizeInBytes B"
        }

        var value = sizeInBytes.toDouble()
        var index = 0

        while (value >= unit && index < units.lastIndex) {
            value /= unit
            index++
        }

        return formatWithTwoDecimals(value) + " " + units[index - 1]
    }


    open fun formatPercentage(percent: Float): String =
        formatWithTwoDecimals(percent.toDouble()) + " %"


    protected open fun formatWithTwoDecimals(value: Double): String {
        val rounded = kotlin.math.round(value * 100.0) / 100.0
        var text = rounded.toString()

        val dotIndex = text.indexOf('.')
        if (dotIndex == -1) {
            text += ".00"
        } else {
            val decimals = text.length - dotIndex - 1
            when (decimals) {
                0 -> text += "00"
                1 -> text += "0"
            }
        }

        return text
    }

}