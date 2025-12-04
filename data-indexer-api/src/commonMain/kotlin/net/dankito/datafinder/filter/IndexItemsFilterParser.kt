package net.dankito.datafinder.filter

import net.codinux.log.logger
import net.dankito.datafinder.contenttextractor.file.ContentExtractionState
import net.dankito.datafinder.file.FileTypeCategory
import net.dankito.datafinder.index.IndexType
import net.dankito.datetime.Instant
import net.dankito.datetime.LocalDate
import net.dankito.datetime.LocalDateTime

/**
 *
 * To match a textual field value `=` = matches and `!=` = does not match can be used.
 * For numerical and date fields also `<` = lower than and `>` = greater then can be used.
 *
 * For most fields multiple values separated by comma can be specified like `ext=pdf,docx` to filter all files
 * that have the file extension 'pdf' or 'docs'.
 *
 * For fields that may not have a value like errorType, simply specifying the field name without a value means:
 * Items that have this field set with any value.
 *
 * The filterable categories are:
 *
 * - **i**, **index**: Index name. The name you gave the index (Prefix)
 * - **it**, **index_type**: Index Type. Currently only 'f' / 'File' is supported.
 *
 * - **ces**, **content_extraction_state**: Content Extraction State. If content extraction succeeded or not. One of
 *    - 'n' / 'not' / 'notyet' / 'NotTriedToExtractContentYet'
 *    - 'e' / 'failed' / 'ContentExtractionFailed'
 *    - 'p' / 'part' / 'partially' / 'ContentPartiallyExtracted'
 *    - 'f' / 'fully' / 'ContentFullyExtracted'
 * - **cl**, **content_length**: Content Length. A number to filter for size of extracted content.
 *
 * - **c**, **cat**: File type category. Like 'image', 'audio', 'document', 'office', ...
 * - **m**, **mime**: Mime type. Like 'image/png', 'text/plain', ... (Prefix)
 * - **l**, **lang**: Language ISO code. Like 'en', 'en-US', ... (Prefix)
 * - **enc**: Is encrypted. If the file is encrypted.
 *
 * - **e**, **ext**, **extension**: File extension. Like 'pdf', 'png', 'docx', ...
 * - **s**, **fs**: File size. A number to filter for size of indexed file. Supports suffixes like k (kilobyte), m (megabyte), g (gigabyte) like s>1m .
 * - **cr**, **created**: Created at. Filter for files that have been created at a certain timestamp.
 * - **lm**, **mod**, **modified**: Last modified at. Filter for files that have been last modified at a certain timestamp.
 *
 * - **e**, **et**, **error_type**: Error type. The type of the content extraction error. (Prefix)
 * - **em**, **error_messsage**: Error message. The message of the content extraction error. (Full text search)
 *
 * TODO: add filters name (n) and path (p) ?
 */
open class IndexItemsFilterParser {

    companion object {
        private val FilterTermsRegex = Regex("""\b(\w+)(!?=|<|>)([^\s]+)""")

        val Default = IndexItemsFilterParser()
    }

    protected val log by logger()


    open fun parse(filter: String): IndexItemsFilter {
        val filterTerms = FilterTermsRegex.findAll(filter).toList()

        if (filterTerms.isEmpty()) {
            if (filter.contains('=')) {
                log.warn { "Could not extract any filter term from index items filter '$filter'" }
            }
            return IndexItemsFilter(filter, emptyList())
        }

        val mappedTerms = mapFilterTerms(filterTerms)
        return mapToIndexItemsFilter(filter, mappedTerms)
    }

    protected open fun mapFilterTerms(filterTerms: List<MatchResult>): List<FilterTerm> = filterTerms.map { match ->
        val categoryString = match.groupValues[1]
        val categoryStringLowercase = categoryString.lowercase()
        val category = FilterCategory.entries.firstOrNull { categoryStringLowercase in it.filterNames } ?: FilterCategory.Unknown
        if (category == FilterCategory.Unknown) {
            log.warn { "Could not map category string '$categoryString' to a known FilterCategory" }
        }

        val operatorString = match.groupValues[2]
        val operator = FilterOperator.entries.first { it.operator == operatorString }

        val valueStrings = match.groupValues[3].split(',').map { it.trim() }.toSet()
        val values = mapValues(category, valueStrings)

        FilterTerm(category, operator, values, categoryString, match.value)
    }

    protected open fun mapToIndexItemsFilter(filter: String, filterTerms: List<FilterTerm>): IndexItemsFilter {
        var remainingQuery = filter
        filterTerms.forEach { filterTerm ->
            remainingQuery = remainingQuery.replace(filterTerm.matchedString, "")
        }

        val knownFilters = filterTerms.filter { it.category != FilterCategory.Unknown }
        val unknownFilters = filterTerms.filter { it.category == FilterCategory.Unknown }
        val erroneousValues = filterTerms.filter { it.values.erroneousValues.isNotEmpty() }

        return IndexItemsFilter(remainingQuery.trim(),
            knownFilters, unknownFilters, erroneousValues,)
    }


    protected open fun mapValues(category: FilterCategory, valueStrings: Set<String>): FilterValues = when (category) {
        FilterCategory.IndexType -> mapIndexTypeValues(valueStrings)
        FilterCategory.ContentExtractionState -> mapContentExtractStateValues(valueStrings)
        FilterCategory.FileTypeCategory -> mapFileTypeCategoryValues(valueStrings)
        FilterCategory.FileSize -> mapFileSizeValues(valueStrings)
        FilterCategory.ContentLength -> mapIntValues(valueStrings)
        FilterCategory.CreatedAt, FilterCategory.LastModifiedAt -> mapInstantValues(valueStrings)
        else -> FilterValues(valueStrings)
    }

    protected open fun mapFileSizeValues(valueStrings: Set<String>): FilterValues {
        val mapped = valueStrings.associateWith { value ->
            if (value.last().isLetter()) {
                val unit = value.last()
                val long = value.substringBeforeLast(unit).toLong()
                when (unit.lowercase()) {
                    "k" -> long * 1_024
                    "m" -> long * 1_024 * 1_024
                    "g" -> long * 1_024 * 1_024 * 1_024
                    else -> {
                        log.warn { "Unknown unit '$unit' for file size filter found: $value" }
                        long
                    }
                }
            } else {
                value.toLong()
            }
        }

        return mapLongValues(mapped)
    }

    protected open fun mapLongValues(valueStrings: Set<String>): FilterValues {
        val mapped = valueStrings.associateWith { it.toLongOrNull() }

        return mapLongValues(mapped)
    }

    protected open fun mapLongValues(mappedValues: Map<String, Long?>) =
        FilterValues(mappedValues.entries.filter { it.value != null }.map { it.key }.toSet(),
            mappedValues.entries.filter { it.value == null }.map { it.key },
            emptySet(), mappedValues.values.filterNotNull().toSet()
        )

    protected open fun mapIntValues(valueStrings: Set<String>): FilterValues {
        val mapped = valueStrings.associateWith { it.toIntOrNull() }

        return FilterValues(mapped.entries.filter { it.value != null }.map { it.key }.toSet(),
            mapped.entries.filter { it.value == null }.map { it.key },
            emptySet(), emptySet(), mapped.values.filterNotNull().toSet()
        )
    }

    protected open fun mapInstantValues(valueStrings: Set<String>): FilterValues {
        val mapped = valueStrings.associateWith { mapToInstant(it) }

        return FilterValues(mapped.entries.filter { it.value != null }.map { it.key }.toSet(),
            mapped.entries.filter { it.value == null }.map { it.key },
            emptySet(), emptySet(), emptySet(), mapped.values.filterNotNull().toSet()
        )
    }

    protected open fun mapToInstant(value: String): Instant? =
        Instant.parseOrNull(value)
            ?: LocalDateTime.parseOrNull(value)?.toInstantAtSystemTimeZone()
            ?: LocalDate.parseOrNull(value)?.atStartOfDay()?.toInstantAtSystemTimeZone()
            ?: parseCustomInstantFormat(value)

    protected open fun parseCustomInstantFormat(value: String): Instant? {
        val dateComponents = parseDateComponents(value)
        return if (dateComponents != null) {
            LocalDate(dateComponents.first, dateComponents.second ?: 1, dateComponents.third ?: 1).atStartOfDay().toInstantAtSystemTimeZone()
        } else {
            null
        }
    }

    protected open fun parseDateComponents(value: String): Triple<Int, Int?, Int?>? =
        if (value.length == 2 && value.all { it.isDigit() }) {
            val year = value.toInt()
            if (year < (LocalDate.today().year - 2000)) {
                Triple(2000 + year, null, null)
            } else {
                Triple(1900 + year, null, null)
            }
        } else if (value.length == 4 && value.all { it.isDigit() }) {
            Triple(value.toInt(), null, null)
        } else if ((value.length == 4 || value.length == 5) && value[2] == '-'
            && value.substringBefore('-').toIntOrNull() != null && value.substringAfter('-').toIntOrNull() != null) {
          val year = value.substringBefore('-').toInt()
          val month = value.substringAfter('-').toInt()
          Triple(if (year < (LocalDate.today().year - 2000)) year + 2000 else year + 1900, month, null)
        } else if ((value.length == 6 || value.length == 7) && value[4] == '-'
            && value.substringBefore('-').toIntOrNull() != null && value.substringAfter('-').toIntOrNull() != null) {
            val year = value.substringBefore('-').toInt()
            val month = value.substringAfter('-').toInt()
            Triple(year, month, null)
        } else {
            null
        }

    protected fun mapIndexTypeValues(valueStrings: Set<String>): FilterValues {
        val mapped = valueStrings.associateWith { when (it.lowercase()) {
            "f" -> IndexType.File
            else -> IndexType.entries.first { type -> type.name.equals(it, ignoreCase = true) }
        } }

        return mapEnumValues(mapped)
    }

    protected fun mapContentExtractStateValues(valueStrings: Set<String>): FilterValues {
        val mapped = valueStrings.associateWith { when (it.lowercase()) {
            "n", "not", "notyet", ContentExtractionState.NotTriedToExtractContentYet.name.lowercase() -> ContentExtractionState.NotTriedToExtractContentYet
            "e", "fa", "failed", ContentExtractionState.ContentExtractionFailed.name.lowercase() -> ContentExtractionState.ContentExtractionFailed
            "p", "part", "partially", ContentExtractionState.ContentPartiallyExtracted.name.lowercase() -> ContentExtractionState.ContentPartiallyExtracted
            "f", "full", "fully", ContentExtractionState.ContentFullyExtracted.name.lowercase() -> ContentExtractionState.ContentFullyExtracted
            else -> null
        } }

        return mapEnumValues(mapped)
    }

    protected fun mapFileTypeCategoryValues(valueStrings: Set<String>): FilterValues {
        val mapped = valueStrings.associateWith { when (it.lowercase()) {
            "i", "img" -> FileTypeCategory.Image
            "a", "aud" -> FileTypeCategory.Audio
            "v", "vid" -> FileTypeCategory.Video
            "d", "doc" -> FileTypeCategory.Document
            "o", "off" -> FileTypeCategory.Office
            "e" -> FileTypeCategory.Email
            "z", "zip", "ar", "arch" -> FileTypeCategory.Archive
            "t", "txt" -> FileTypeCategory.Textfile
            "l", "log" -> FileTypeCategory.Logfile
            "s", "src" -> FileTypeCategory.SourceCode
            "u", "unk" -> FileTypeCategory.Unknown
            else -> FileTypeCategory.entries.firstOrNull { cat -> cat.name.equals(it, ignoreCase = true) }
        } }

        return mapEnumValues(mapped)
    }

    protected fun <E : Enum<E>> mapEnumValues(mappedValues: Map<String, Enum<E>?>) = FilterValues(
        mappedValues.entries.mapNotNull { it.value?.name }.toSet(),
        mappedValues.entries.filter { it.value == null }.map { it.key },
        mappedValues.entries.mapNotNull { it.value }.toSet())

}