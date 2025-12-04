package net.dankito.datafinder.filter

import assertk.assertThat
import assertk.assertions.containsExactlyInAnyOrder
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

        assertThat(result.indexNameEquals).containsExactlyInAnyOrder("IndexName")
        assertThat(result.query).isEqualTo("invoice")
    }

    @Test
    fun indexNameNotEquals_i() {
        val result = underTest.parse("i!=IndexName invoice")

        assertThat(result.indexNameNotEquals).containsExactlyInAnyOrder("IndexName")
        assertThat(result.query).isEqualTo("invoice")
    }

    @Test
    fun indexTypeEquals_it() {
        val result = underTest.parse("it=f invoice")

        assertThat(result.indexTypeEquals).containsExactlyInAnyOrder(IndexType.File.name)
        assertThat(result.query).isEqualTo("invoice")
    }

    @Test
    fun indexTypeNotEquals_it() {
        val result = underTest.parse("it!=f invoice")

        assertThat(result.indexTypeNotEquals).containsExactlyInAnyOrder(IndexType.File.name)
        assertThat(result.query).isEqualTo("invoice")
    }


    // File

    @Test
    fun fileExtensionEquals_e() {
        val result = underTest.parse("e=pdf,odt invoice")

        assertThat(result.fileExtensionEquals).containsExactlyInAnyOrder("pdf", "odt")
        assertThat(result.query).isEqualTo("invoice")
    }

    @Test
    fun fileExtensionNotEquals_e() {
        val result = underTest.parse("e!=pdf,odt invoice")

        assertThat(result.fileExtensionNotEquals).containsExactlyInAnyOrder("pdf", "odt")
        assertThat(result.query).isEqualTo("invoice")
    }


    // Content

    @Test
    fun contentExtractionStateEquals_c_singleLetter() {
        val result = underTest.parse("c=n,e,p,f invoice")

        assertThat(result.contentExtractionStateEquals).containsExactlyInAnyOrder(
            ContentExtractionState.NotTriedToExtractContentYet.name, ContentExtractionState.ContentExtractionFailed.name,
            ContentExtractionState.ContentPartiallyExtracted.name, ContentExtractionState.ContentFullyExtracted.name)
        assertThat(result.query).isEqualTo("invoice")
    }

    @Test
    fun contentExtractionStateNotEquals_c_notyet() {
        val result = underTest.parse("c!=n,e,p,f invoice")

        assertThat(result.contentExtractionStateNotEquals).containsExactlyInAnyOrder(
            ContentExtractionState.NotTriedToExtractContentYet.name, ContentExtractionState.ContentExtractionFailed.name,
            ContentExtractionState.ContentPartiallyExtracted.name, ContentExtractionState.ContentFullyExtracted.name)
        assertThat(result.query).isEqualTo("invoice")
    }

    @Test
    fun contentExtractionStateEquals_c_notyet_failed() {
        val result = underTest.parse("c=notyet,failed invoice")

        assertThat(result.contentExtractionStateEquals).containsExactlyInAnyOrder(
            ContentExtractionState.NotTriedToExtractContentYet.name, ContentExtractionState.ContentExtractionFailed.name)
        assertThat(result.query).isEqualTo("invoice")
    }

    @Test
    fun contentExtractionStateNotEquals_c_notyet_failed() {
        val result = underTest.parse("c!=notyet,failed invoice")

        assertThat(result.contentExtractionStateNotEquals).containsExactlyInAnyOrder(
            ContentExtractionState.NotTriedToExtractContentYet.name, ContentExtractionState.ContentExtractionFailed.name)
        assertThat(result.query).isEqualTo("invoice")
    }


    // Metadata

    @Test
    fun fileTypeCategoryEquals_cat_singleLetter() {
        val result = underTest.parse("cat=i,a,v,d,o,e,z,t,l,s,u invoice")

        assertThat(result.fileTypeCategoryEquals).containsExactlyInAnyOrder(
            FileTypeCategory.Image.name, FileTypeCategory.Audio.name, FileTypeCategory.Video.name,
            FileTypeCategory.Document.name, FileTypeCategory.Office.name, FileTypeCategory.Email.name,
            FileTypeCategory.Archive.name, FileTypeCategory.Textfile.name, FileTypeCategory.Logfile.name,
            FileTypeCategory.SourceCode.name, FileTypeCategory.Unknown.name)
        assertThat(result.query).isEqualTo("invoice")
    }

    @Test
    fun fileTypeCategoryNotEquals_cat_singleLetter() {
        val result = underTest.parse("cat!=i,a,v,d,o,e,z,t,l,s,u invoice")

        assertThat(result.fileTypeCategoryNotEquals).containsExactlyInAnyOrder(
            FileTypeCategory.Image.name, FileTypeCategory.Audio.name, FileTypeCategory.Video.name,
            FileTypeCategory.Document.name, FileTypeCategory.Office.name, FileTypeCategory.Email.name,
            FileTypeCategory.Archive.name, FileTypeCategory.Textfile.name, FileTypeCategory.Logfile.name,
            FileTypeCategory.SourceCode.name, FileTypeCategory.Unknown.name)
        assertThat(result.query).isEqualTo("invoice")
    }

}