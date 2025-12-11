package net.dankito.datafinder.contenttextractor.file

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNotNull
import org.apache.tika.metadata.Metadata
import kotlin.test.Test

class MetadataExtractorTest {

    private val underTest = MetadataCategorizer()


    @Test
    fun duration_AsDouble() {
        val result = underTest.getAudioMetadata(metadata("xmpDM:duration" to "273.21"))

        assertThat(result).isNotNull()
        assertThat(result!!.durationSeconds).isEqualTo(273)
    }

    @Test
    fun duration_AsString() {
        val result = underTest.getVideoMetadata(metadata("totalduration" to "01:19:15.63"))

        assertThat(result).isNotNull()
        assertThat(result!!.durationSeconds).isEqualTo(4755)
    }


    @Test
    fun stringAudioMetadata() {
        val result = underTest.getAudioMetadata(metadata("xmpDM:artist" to "Davie Bowie",
            "dc:title" to "Modern Love",
            "xmpDM:album" to "Let's Dance",
            "xmpDM:trackNumber" to "01",
            "xmpDM:genre" to "New Wave",
        ))

        assertThat(result).isNotNull()
        assertThat(result!!.artist).isEqualTo("Davie Bowie")
        assertThat(result.title).isEqualTo("Modern Love")
        assertThat(result.album).isEqualTo("Let's Dance")
        assertThat(result.trackNumber).isEqualTo("01")
        assertThat(result.genre).isEqualTo("New Wave")
    }


    private fun metadata(vararg nameAndValue: Pair<String, String>) = Metadata().apply {
        nameAndValue.forEach { (name, value) ->
            set(name, value)
        }
    }

}