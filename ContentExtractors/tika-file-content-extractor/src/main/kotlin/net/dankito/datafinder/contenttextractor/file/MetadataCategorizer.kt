package net.dankito.datafinder.contenttextractor.file

import net.codinux.log.stacktrace.SerializableThrowable
import net.dankito.datafinder.file.FileTypeCategorizer
import net.dankito.datafinder.file.FileTypeCategory
import net.dankito.datafinder.file.metadata.AudioMetadata
import net.dankito.datafinder.file.metadata.ColorType
import net.dankito.datafinder.file.metadata.DocumentMetadata
import net.dankito.datafinder.file.metadata.ImageMetadata
import net.dankito.datafinder.file.metadata.VideoMetadata
import net.dankito.datafinder.filesystem.FileInfo
import net.dankito.datetime.Instant
import net.dankito.datetime.LocalDate
import net.dankito.datetime.LocalDateTime
import net.dankito.datetime.OffsetDateTime
import org.apache.tika.langdetect.optimaize.OptimaizeLangDetector
import org.apache.tika.language.detect.LanguageDetector
import org.apache.tika.metadata.HttpHeaders
import org.apache.tika.metadata.Metadata
import org.apache.tika.metadata.Property
import org.apache.tika.metadata.TIFF
import org.apache.tika.parser.ParseRecord
import kotlin.math.roundToInt

open class MetadataCategorizer(
    protected val fileTypeCategorizer: FileTypeCategorizer = FileTypeCategorizer.Default,
    protected val dataSanitizer: FileDataSanitizer = FileDataSanitizer.Default,
    protected val languageDetector: LanguageDetector = OptimaizeLangDetector().loadModels(),
) {

    open fun getFileMetadata(file: FileInfo, content: String, metadata: Metadata, config: ExtractFileContentConfig,
                             mimeType: String?, charset: String?, isEncrypted: Boolean, extractionError: Throwable?, parseRecord: ParseRecord): FileMetadata {
        val language = detectLanguage(content, metadata, config)
        val category = fileTypeCategorizer.categorize(file.extension, mimeType)
        file.category = category
        val extractionError = (extractionError ?: parseRecord.exceptions?.firstOrNull())?.let { SerializableThrowable(it) }

        return FileMetadata(mimeType, charset, language, isEncrypted, extractionError)
    }

    protected open fun detectLanguage(content: String, metadata: Metadata, config: ExtractFileContentConfig): String? {
        if (config.detectLanguage && content.isNotBlank()) {
            val languageDetectResult = languageDetector.detect(content)
            if (languageDetectResult != null && languageDetectResult.isReasonablyCertain) {
                return dataSanitizer.sanitizeLanguageIsoCode(languageDetectResult.language)
            }
        }

        // unify values like these: en, "en", en-US, 'en, en_US', en-au, EN
        return (metadata[HttpHeaders.CONTENT_LANGUAGE] ?: metadata["dc:language"])
            ?.let { dataSanitizer.sanitizeLanguageIsoCode(it) }
    }


    open fun getDocumentMetadata(file: FileInfo, metadata: Metadata): DocumentMetadata? =
        if (file.category == FileTypeCategory.Document) {
            getDocumentMetadata(metadata)
        } else {
            null
        }

    open fun getDocumentMetadata(metadata: Metadata): DocumentMetadata? {
        // prefer XMP over Dublin Core (dc:) over outdated PDF doc info (pdf:docinfo)
        val title = parseString(metadata, "xmp:dc:title", "dc:title", "pdf:docinfo:title")
        val author = parseString(metadata, "meta:last-author", "dc:creator")
        val subject = parseString(metadata, "xmp:dc:subject", "dc:subject", "pdf:docinfo:subject")
        val description = parseString(metadata, "xmp:dc:description", "dc:description")
        val keywords = parseString(metadata, "xmp:pdf:Keywords", "meta:keyword", "pdf:docinfo:keywords", "keywords", "label")?.split(';')?.toSet()

        val pageCount = parseInt(metadata, "xmpTPg:NPages", "meta:page-count")
        val slideCount = parseInt(metadata, "meta:slide-count")
        val characterCount = parseInt(metadata, "meta:character-count")
        val createdAt: Instant? = parseInstant(metadata, "dcterms:created", "pdf:docinfo:created")
        val modifiedAt: Instant? = parseInstant(metadata, "dcterms:modified", "pdf:docinfo:modified")

        return if (anyNotNull(title, author, subject, description, keywords, pageCount, slideCount, characterCount, createdAt, modifiedAt)) {
            DocumentMetadata(title, author, subject, description, keywords ?: emptySet(), pageCount, slideCount, characterCount, createdAt, modifiedAt)
        } else {
            null
        }
    }

    open fun getImageMetadata(file: FileInfo, metadata: Metadata): ImageMetadata? =
        if (file.category == FileTypeCategory.Image) {
            getImageMetadata(metadata)
        } else {
            null
        }

    open fun getImageMetadata(metadata: Metadata): ImageMetadata? {
        val imageHeight = parseInt(metadata, Metadata.IMAGE_LENGTH.name, "height", "Image Height")
        val imageWidth = parseInt(metadata, Metadata.IMAGE_WIDTH.name, "width", "Image Width")

        val bitsPerSample = parseInt(metadata, Metadata.BITS_PER_SAMPLE)
        val samplesPerBit = parseInt(metadata, Metadata.SAMPLES_PER_PIXEL)

        val make = parseString(metadata, TIFF.EQUIPMENT_MAKE.name, "Exif IFD0:Make")
        val model = parseString(metadata, TIFF.EQUIPMENT_MODEL.name, "Exif IFD0:Model")

        val colorType = if (bitsPerSample == null || samplesPerBit == null) {
            null
        } else if (samplesPerBit == 1) {
            if (bitsPerSample == 1) {
                ColorType.BlackAndWhite
            } else {
                ColorType.Grayscale
            }
        } else {
            ColorType.Color
        }

        return if (anyNotNull(imageHeight, imageWidth, colorType)) {
            ImageMetadata(imageHeight, imageWidth, colorType, make, model)
        } else {
            null
        }
    }

    open fun getAudioMetadata(file: FileInfo, metadata: Metadata): AudioMetadata? =
        if (file.category == FileTypeCategory.Audio) {
            getAudioMetadata(metadata)
        } else {
            null
        }

    open fun getAudioMetadata(metadata: Metadata): AudioMetadata? {
        val durationInSeconds = parseDuration(metadata, "xmpDM:duration")
        val artist = parseString(metadata, "xmpDM:artist")
        val title = parseString(metadata, "dc:title")
        val album = parseString(metadata, "xmpDM:album")
        val trackNumber = parseString(metadata, "xmpDM:trackNumber")
        val releaseDate: LocalDate? = null // TODO xmpDM:releaseDate
        val genre = parseString(metadata, "xmpDM:genre")

        return if (anyNotNull(durationInSeconds, artist, title, album, trackNumber, releaseDate, genre)) {
            AudioMetadata(durationInSeconds, artist, title, album, trackNumber, releaseDate, genre)
        } else {
            null
        }
    }

    open fun getVideoMetadata(file: FileInfo, metadata: Metadata): VideoMetadata? =
        if (file.category == FileTypeCategory.Video) {
            getVideoMetadata(metadata)
        } else {
            null
        }

    open fun getVideoMetadata(metadata: Metadata): VideoMetadata? {
        val durationInSeconds = parseDuration(metadata, "xmpDM:duration", "totalduration", "duration")
        // TODO: parse videoResolution like "368x208"
        val imageHeight = parseInt(metadata, "tiff:ImageLength", "height", "Image Height")
        val imageWidth = parseInt(metadata, "tiff:ImageWidth", "width", "Image Width")
        val createdAt: Instant? = parseInstant(metadata, "dcterms:created")
        val modifiedAt: Instant? = parseInstant(metadata, "dcterms:modified")

        val title = parseString(metadata, "dc:title")

        return if (anyNotNull(durationInSeconds, imageHeight, imageWidth, createdAt, modifiedAt)) {
            VideoMetadata(durationInSeconds, imageHeight, imageWidth, createdAt, modifiedAt,
                title)
        } else {
            null
        }
    }


    protected open fun parseString(metadata: Metadata, vararg keys: String): String? =
        keys.firstNotNullOfOrNull { metadata.get(it)?.trim()?.takeUnless { it.isBlank() } }

    protected open fun parseInt(metadata: Metadata, vararg keys: Property): Int? =
        parseInt(metadata, *keys.map { it.name }.toTypedArray())

    protected open fun parseInt(metadata: Metadata, vararg keys: String): Int? =
        parseString(metadata, *keys)?.let {
            it.toIntOrNull() ?: it.toDoubleOrNull()?.roundToInt() // height and width are sometimes stated as Double
        }

    protected open fun parseDuration(metadata: Metadata, vararg keys: String): Int? =
        parseString(metadata, *keys)?.let { parseDuration(it) }

    protected open fun parseDuration(durationString: String): Int? =
        durationString.toDoubleOrNull()?.roundToInt()
        // for e.g. mpg and avi also this duration format has been encountered: "01:19:15.63", "01:08:56.67"
            ?: run {
                if (durationString.count { it == ':' } == 2) {
                    val parts = durationString.split(':')
                    return parts[0].toInt() * 3_600 + parts[1].toInt() * 60 + parts[2].toDouble().roundToInt()
                } else {
                    null
                }
            }

    protected open fun parseInstant(metadata: Metadata, vararg keys: String): Instant? =
        parseString(metadata, *keys)?.let { parseInstant(it) }

    protected open fun parseInstant(instantString: String): Instant? =
        Instant.parseOrNull(instantString)
            ?: LocalDateTime.parseOrNull(instantString)?.toInstantAtSystemTimeZone() // system timezone ore UTC?
            ?: OffsetDateTime.parseOrNull(instantString)?.toInstant()


    protected open fun anyNotNull(vararg values: Any?): Boolean =
        values.any { it != null }

}