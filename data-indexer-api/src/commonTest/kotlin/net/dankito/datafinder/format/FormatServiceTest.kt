package net.dankito.datafinder.format

import assertk.assertThat
import assertk.assertions.isEqualTo
import kotlin.test.Test

class FormatServiceTest {

    private val underTest = FormatService()


    @Test
    fun formatFileSize_Bytes() {
        val result = underTest.formatFileSize(42)

        assertThat(result).isEqualTo("42 B")
    }

    @Test
    fun formatFileSize_KiloBytes_NoDecimals() {
        val result = underTest.formatFileSize(42 * 1024, ',')

        assertThat(result).isEqualTo("42,00 KB")
    }

    @Test
    fun formatFileSize_KiloBytes_OneDecimal() {
        val result = underTest.formatFileSize(42 * 1024 + 717, ',')

        assertThat(result).isEqualTo("42,70 KB")
    }

    @Test
    fun formatFileSize_KiloBytes_TwoDecimals() {
        val result = underTest.formatFileSize(42 * 1024 + 768, ',')

        assertThat(result).isEqualTo("42,75 KB")
    }

}