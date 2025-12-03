package net.dankito.datafinder.contenttextractor.file

open class FileDataSanitizer {

    companion object {
        private val alphanumericCharactersOnly = Regex("^[a-zA-Z0-9]+\$")

        val FileExtensionNotFound = ""

        val Default = FileDataSanitizer()
    }


    open fun validateFileExtension(extension: String): String {
        if (extension.matches(alphanumericCharactersOnly)) {
            // the longest file extension known to me is .xcworkspacedata (from content.xcworkspacedata),
            // so everything longer is really unlikely
            if (extension.length > 16) {
                return FileExtensionNotFound
            }

            // also number only file extensions are very unlikely, may for multi-volume compressed files like .001, .002, ...
            // -> filter out all number only file extensions that alre longer than 3 digits
            val numbersOnly = extension.all { it.isDigit() }
            if (numbersOnly && extension.length > 3) {
                return FileExtensionNotFound
            }

            return extension
        }

        return FileExtensionNotFound
    }


    open fun sanitizeLanguageIsoCode(isoCode: String): String? {
        var sanitized = isoCode.replace('_', '-').replace("\"", "").replace("\\", "") // sometimes language is wrapped in quotes like '"en"'

        if (sanitized.contains(',')) {
            val singleValues = sanitized.split(',').map { it.trim() }
            sanitized = singleValues.firstOrNull { it.contains('-') } ?: singleValues.first()
        }

        return if (sanitized.contains('-') == false) { // only language code which is lowercase
            sanitized.lowercase().takeUnless { it.isBlank() }
        } else { // language code (lowercase) and country code (uppercase)
            val (languageCode, countryCode) = sanitized.split('-', limit = 2)
            "${languageCode.lowercase()}-${countryCode.uppercase()}"
        }
    }

}