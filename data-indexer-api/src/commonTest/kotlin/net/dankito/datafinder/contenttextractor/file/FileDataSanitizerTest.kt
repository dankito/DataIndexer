package net.dankito.datafinder.contenttextractor.file

import assertk.assertThat
import assertk.assertions.isEqualTo
import kotlin.test.Test

class FileDataSanitizerTest {

    private val underTest = FileDataSanitizer()


    @Test
    fun fileExtension_WeiredNonAsciiExtension() {
        val result = underTest.validateFileExtension("search.php;;street=ABC street&city=New York&postalcode=81541&accept-language=de&format=jsonv")

        assertThat(result).isEqualTo(FileDataSanitizer.FileExtensionNotFound)
    }

    @Test
    fun fileExtension_LongCuriousAsciiCharacters() {
        val result = underTest.validateFileExtension("y7jqdbfaivbq4trn8algeq")

        assertThat(result).isEqualTo(FileDataSanitizer.FileExtensionNotFound)
    }

    @Test
    fun fileExtension_NumbersOnly_MultiVolumeCompressedArchive() {
        val result = underTest.validateFileExtension("002")

        assertThat(result).isEqualTo("002")
    }

    @Test
    fun fileExtension_NumbersOnly_ALotOfNumbers() {
        val result = underTest.validateFileExtension("5661907")

        assertThat(result).isEqualTo(FileDataSanitizer.FileExtensionNotFound)
    }

}