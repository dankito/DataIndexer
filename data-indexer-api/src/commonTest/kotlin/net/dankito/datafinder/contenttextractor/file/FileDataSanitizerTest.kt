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


    @Test
    fun languageIsoCode_wrappedInQuotes() {
        val result = underTest.sanitizeLanguageIsoCode("\"en\"")

        assertThat(result).isEqualTo("en")
    }

    @Test
    fun languageIsoCode_wrappedInQuotesWithBackslashes() {
        val result = underTest.sanitizeLanguageIsoCode("\\\"de\\\"")

        assertThat(result).isEqualTo("de")
    }

    @Test
    fun languageIsoCode_underscoreInsteadOfDash() {
        val result = underTest.sanitizeLanguageIsoCode("de_DE")

        assertThat(result).isEqualTo("de-DE")
    }

    @Test
    fun languageIsoCode_languageCodeUppercase() {
        val result = underTest.sanitizeLanguageIsoCode("EN")

        assertThat(result).isEqualTo("en")
    }

    @Test
    fun languageIsoCode_countryCodeLowercase() {
        val result = underTest.sanitizeLanguageIsoCode("en-us")

        assertThat(result).isEqualTo("en-US")
    }

    @Test
    fun languageIsoCode_multipleCommaSeparatedValues() {
        val result = underTest.sanitizeLanguageIsoCode("en, en_US")

        assertThat(result).isEqualTo("en-US")
    }

}