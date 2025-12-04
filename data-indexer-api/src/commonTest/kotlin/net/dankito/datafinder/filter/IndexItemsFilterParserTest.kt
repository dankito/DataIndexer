package net.dankito.datafinder.filter

import assertk.assertThat
import assertk.assertions.containsExactlyInAnyOrder
import assertk.assertions.hasSize
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import net.dankito.datafinder.contenttextractor.file.ContentExtractionState
import net.dankito.datafinder.file.FileTypeCategory
import net.dankito.datafinder.index.IndexType
import net.dankito.datetime.Instant
import net.dankito.datetime.LocalDate
import net.dankito.datetime.LocalDateTime
import kotlin.test.Test

class IndexItemsFilterParserTest {

    private val underTest = IndexItemsFilterParser()


    // Index

    @Test
    fun indexNameEquals_i() {
        val result = underTest.parse("i=IndexName invoice")

        assertContainsOnly(result, FilterCategory.IndexName, FilterOperator.Equals, "IndexName")
    }

    @Test
    fun indexNameNotEquals_i() {
        val result = underTest.parse("i!=IndexName invoice")

        assertContainsOnly(result, FilterCategory.IndexName, FilterOperator.NotEquals, "IndexName")
    }

    @Test
    fun indexTypeEquals_it() {
        val result = underTest.parse("it=f invoice")

        assertContainsOnly(result, FilterCategory.IndexType, FilterOperator.Equals, IndexType.File)
    }

    @Test
    fun indexTypeNotEquals_it() {
        val result = underTest.parse("it!=f invoice")

        assertContainsOnly(result, FilterCategory.IndexType, FilterOperator.NotEquals, IndexType.File)
    }


    // File

    @Test
    fun fileExtensionEquals_e() {
        val result = underTest.parse("e=pdf,odt invoice")

        assertContainsOnly(result, FilterCategory.FileExtension, FilterOperator.Equals, "pdf", "odt")
    }

    @Test
    fun fileExtensionNotEquals_e() {
        val result = underTest.parse("e!=pdf,odt invoice")

        assertContainsOnly(result, FilterCategory.FileExtension, FilterOperator.NotEquals, "pdf", "odt")
    }

    @Test
    fun fileSizeEquals_s_1g() {
        val result = underTest.parse("s=1g invoice")

        assertContainsOnly(result, FilterCategory.FileSize, FilterOperator.Equals, 1_024L * 1_024L * 1_024L)
    }

    @Test
    fun fileSizeNotEquals_s_1m() {
        val result = underTest.parse("s!=1m invoice")

        assertContainsOnly(result, FilterCategory.FileSize, FilterOperator.NotEquals, 1_024L * 1_024L)
    }

    @Test
    fun fileSizeLessThan_s_1k() {
        val result = underTest.parse("s<1k invoice")

        assertContainsOnly(result, FilterCategory.FileSize, FilterOperator.LessThan, 1_024L)
    }

    @Test
    fun fileSizeGreaterThan_s_1() {
        val result = underTest.parse("s>1 invoice")

        assertContainsOnly(result, FilterCategory.FileSize, FilterOperator.GreaterThan, 1L)
    }

    @Test
    fun createdAtEquals_cr() {
        val result = underTest.parse("cr=2015-10-21 invoice")

        assertContainsOnly(result, FilterCategory.CreatedAt, FilterOperator.Equals, LocalDate(2015, 10, 21).atStartOfDay().toInstantAtSystemTimeZone())
    }

    @Test
    fun createdAtNotEquals_cr() {
        val result = underTest.parse("cr!=2015-10 invoice")

        assertContainsOnly(result, FilterCategory.CreatedAt, FilterOperator.NotEquals, LocalDate(2015, 10, 1).atStartOfDay().toInstantAtSystemTimeZone())
    }

    @Test
    fun createdAtBefore_cr() {
        val result = underTest.parse("cr<2015 invoice")

        assertContainsOnly(result, FilterCategory.CreatedAt, FilterOperator.LessThan, LocalDate(2015, 1, 1).atStartOfDay().toInstantAtSystemTimeZone())
    }

    @Test
    fun createdAtAfter_cr() {
        val result = underTest.parse("cr>2015-10-21T12:34:00 invoice")

        assertContainsOnly(result, FilterCategory.CreatedAt, FilterOperator.GreaterThan, LocalDateTime(2015, 10, 21, 12, 34).toInstantAtSystemTimeZone())
    }

    @Test
    fun lastModifiedAtEquals_lm() {
        val result = underTest.parse("lm=2015-10-21 invoice")

        assertContainsOnly(result, FilterCategory.LastModifiedAt, FilterOperator.Equals, LocalDate(2015, 10, 21).atStartOfDay().toInstantAtSystemTimeZone())
    }

    @Test
    fun lastModifiedAtNotEquals_lm() {
        val result = underTest.parse("lm!=2015-10 invoice")

        assertContainsOnly(result, FilterCategory.LastModifiedAt, FilterOperator.NotEquals, LocalDate(2015, 10, 1).atStartOfDay().toInstantAtSystemTimeZone())
    }

    @Test
    fun lastModifiedAtBefore_lm() {
        val result = underTest.parse("lm<2015 invoice")

        assertContainsOnly(result, FilterCategory.LastModifiedAt, FilterOperator.LessThan, LocalDate(2015, 1, 1).atStartOfDay().toInstantAtSystemTimeZone())
    }

    @Test
    fun lastModifiedAtAfter_lm() {
        val result = underTest.parse("lm>2015-10-21T12:34:00 invoice")

        assertContainsOnly(result, FilterCategory.LastModifiedAt, FilterOperator.GreaterThan, LocalDateTime(2015, 10, 21, 12, 34).toInstantAtSystemTimeZone())
    }


    // Content

    @Test
    fun contentExtractionStateEquals_c_singleLetter() {
        val result = underTest.parse("c=n,e,p,f invoice")

        assertContainsOnly(result, FilterCategory.ContentExtractionState, FilterOperator.Equals,
            ContentExtractionState.NotTriedToExtractContentYet, ContentExtractionState.ContentExtractionFailed,
            ContentExtractionState.ContentPartiallyExtracted, ContentExtractionState.ContentFullyExtracted)
    }

    @Test
    fun contentExtractionStateNotEquals_c_notyet() {
        val result = underTest.parse("c!=n,e,p,f invoice")

        assertContainsOnly(result, FilterCategory.ContentExtractionState, FilterOperator.NotEquals,
            ContentExtractionState.NotTriedToExtractContentYet, ContentExtractionState.ContentExtractionFailed,
            ContentExtractionState.ContentPartiallyExtracted, ContentExtractionState.ContentFullyExtracted)
    }

    @Test
    fun contentExtractionStateEquals_c_notyet_failed() {
        val result = underTest.parse("c=notyet,failed invoice")

        assertContainsOnly(result, FilterCategory.ContentExtractionState, FilterOperator.Equals,
            ContentExtractionState.NotTriedToExtractContentYet, ContentExtractionState.ContentExtractionFailed)
    }

    @Test
    fun contentExtractionStateNotEquals_c_notyet_failed() {
        val result = underTest.parse("c!=notyet,failed invoice")

        assertContainsOnly(result, FilterCategory.ContentExtractionState, FilterOperator.NotEquals,
            ContentExtractionState.NotTriedToExtractContentYet, ContentExtractionState.ContentExtractionFailed)
    }

    @Test
    fun contentLengthEquals_cl() {
        val result = underTest.parse("cl=1234 invoice")

        assertContainsOnly(result, FilterCategory.ContentLength, FilterOperator.Equals, 1234)
    }

    @Test
    fun contentLengthNotEquals_cl() {
        val result = underTest.parse("cl!=1234 invoice")

        assertContainsOnly(result, FilterCategory.ContentLength, FilterOperator.NotEquals, 1234)
    }

    @Test
    fun contentLengthLessThan_cl() {
        val result = underTest.parse("cl<1234 invoice")

        assertContainsOnly(result, FilterCategory.ContentLength, FilterOperator.LessThan, 1234)
    }

    @Test
    fun contentLengthGreaterThan_cl() {
        val result = underTest.parse("cl>1234 invoice")

        assertContainsOnly(result, FilterCategory.ContentLength, FilterOperator.GreaterThan, 1234)
    }


    // Metadata

    @Test
    fun fileTypeCategoryEquals_cat_singleLetter() {
        val result = underTest.parse("cat=i,a,v,d,o,e,z,t,l,s,u invoice")

        assertContainsOnly(result, FilterCategory.FileTypeCategory, FilterOperator.Equals,
            FileTypeCategory.Image, FileTypeCategory.Audio, FileTypeCategory.Video,
            FileTypeCategory.Document, FileTypeCategory.Office, FileTypeCategory.Email,
            FileTypeCategory.Archive, FileTypeCategory.Textfile, FileTypeCategory.Logfile,
            FileTypeCategory.SourceCode, FileTypeCategory.Unknown)
    }

    @Test
    fun fileTypeCategoryNotEquals_cat_singleLetter() {
        val result = underTest.parse("cat!=i,a,v,d,o,e,z,t,l,s,u invoice")

        assertContainsOnly(result, FilterCategory.FileTypeCategory, FilterOperator.NotEquals,
            FileTypeCategory.Image, FileTypeCategory.Audio, FileTypeCategory.Video,
            FileTypeCategory.Document, FileTypeCategory.Office, FileTypeCategory.Email,
            FileTypeCategory.Archive, FileTypeCategory.Textfile, FileTypeCategory.Logfile,
            FileTypeCategory.SourceCode, FileTypeCategory.Unknown)
    }


    private fun assertContainsOnly(result: IndexItemsFilter, category: FilterCategory, operator: FilterOperator, vararg values: Any) {
        assertThat(result.query).isEqualTo("invoice")

        assertThat(result.filters).hasSize(1)
        val filter = result.filters[0]
        assertThat(filter.category).isEqualTo(category)
        assertThat(filter.operator).isEqualTo(operator)

        if (values.all { it is Enum<*> }) {
            assertThat(filter.values.valuesAsEnum).containsExactlyInAnyOrder(*values)
        } else if (values.all { it is Long }) {
            assertThat(filter.values.valuesAsLong).containsExactlyInAnyOrder(*values)
        } else if (values.all { it is Int }) {
            assertThat(filter.values.valuesAsInt).containsExactlyInAnyOrder(*values)
        } else if (values.all { it is Instant }) {
            assertThat(filter.values.valuesAsInstant).containsExactlyInAnyOrder(*values)
        } else {
            assertThat(filter.values.valuesAsString).containsExactlyInAnyOrder(*values.map { it.toString() }.toTypedArray())
        }

        assertThat(result.unknownFilterCategories).isEmpty()
        assertThat(result.erroneousValues).isEmpty()
    }

}