package net.dankito.datafinder.filter

import assertk.assertThat
import assertk.assertions.containsExactlyInAnyOrder
import assertk.assertions.hasSize
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import net.dankito.datafinder.contenttextractor.file.ContentExtractionState
import net.dankito.datafinder.file.FileTypeCategory
import net.dankito.datafinder.index.IndexType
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

        assertThat(filter.values.valuesAsString).containsExactlyInAnyOrder(*values.map { it.toString() }.toTypedArray())
        if (values.all { it is Enum<*> }) {
            assertThat(filter.values.valuesAsEnum).containsExactlyInAnyOrder(*values)
        }

        assertThat(result.unknownFilterCategories).isEmpty()
        assertThat(result.erroneousValues).isEmpty()
    }

}