package net.dankito.datafinder.filter

import assertk.assertThat
import assertk.assertions.containsExactlyInAnyOrder
import assertk.assertions.isEqualTo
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
    fun contentExtractionStateEquals_c() {
        val result = underTest.parse("c=notyet,failed invoice")

        assertThat(result.contentExtractionStateEquals).containsExactlyInAnyOrder("notyet", "failed")
        assertThat(result.query).isEqualTo("invoice")
    }

    @Test
    fun contentExtractionStateNotEquals_c() {
        val result = underTest.parse("c!=notyet,failed invoice")

        assertThat(result.contentExtractionStateNotEquals).containsExactlyInAnyOrder("notyet", "failed")
        assertThat(result.query).isEqualTo("invoice")
    }

}