package net.dankito.datafinder.contenttextractor.file

import net.dankito.datafinder.file.metadata.VideoMetadata
import net.dankito.datafinder.filesystem.FileInfo
import net.dankito.datafinder.process.CommandExecutor
import net.dankito.datetime.Instant
import kotlin.math.roundToInt

open class FFmpegVideoFileContentExtractor(
    protected val mimeTypeDetector: MimeTypeDetector = MimeTypeByFileExtensionDetector.Default,
    protected val commandExecutor: CommandExecutor = CommandExecutor.Default,
) : FileContentExtractor {

    open val isAvailable: Boolean by lazy {
        commandExecutor.executeCommand("ffprobe", "-version").successful
    }


    override suspend fun extractFileContent(file: FileInfo, config: ExtractFileContentConfig): FileContentExtractionResult? {
        // ffprobe -v quiet -of default=noprint_wrappers=1:nokey=0 -show_entries format_tags -show_entries format=duration,format_name -show_entries stream=index,codec_type,width,height
        val result = commandExecutor.executeCommandAsync("ffprobe", "-v", "error",
            "-show_entries", "format_tags",
            "-show_entries", "format=duration,format_name",
            "-show_entries", "stream=index,codec_type,width,height",
            "-output_format", "default=noprint_wrappers=1:nokey=0",
            file.absolutePath)

        if (result.successful == false || result.commandOutput == null) {
            FileContentExtractionResult(null, ContentExtractionState.ContentExtractionFailed,
                FileMetadata(extractionError = result.toSerializableThrowable("ffprobe (FFmpeg)")))
        } else {
            val fields = result.commandOutput.split('\n')

            val durationInSeconds = getField(fields, "duration")?.toDoubleOrNull()?.roundToInt()
            val width = getField(fields, "width")?.toIntOrNull()
            val height = getField(fields, "height")?.toIntOrNull()
            val createdAt = getField(fields, "TAG:creation_time")?.let { Instant.parseOrNull(it) }

            // metadata
            val title = getField(fields, "TAG:title")
            val subject = getField(fields, "TAG:subject")
            val genre = getField(fields, "TAG:Genre") ?: getField(fields, "TAG:Content_Type")
            val language = getField(fields, "TAG:language")?.takeUnless { it == "und" || it == "undefined" } // but contains actually 3-letter codes instead of 2-letter ISO codes
                // but IAS1 and -2 actually contain full language names like "English" or "Arabic", not language ISO code
                ?: getField(fields, "TAG:IAS1")?.takeUnless { it == "???" || it == "Unknown Language" }
                ?: getField(fields, "TAG:IAS2")
            val releaseDate = (getField(fields, "TAG:Date_Released") ?: getField(fields, "TAG:date")) // TODO: map to to LocalDate

            val mimeType: String? = if (mimeTypeDetector is MimeTypeByFileExtensionDetector) {
                val format = getField(fields, "format_name")
                val fileExtension = format?.substringAfterLast(',') ?: file.extension
                mimeTypeDetector.detectMimeTypeByFileExtension(fileExtension)
            } else {
                mimeTypeDetector.detectMimeType(file)
            }

            FileContentExtractionResult(null,
                if (config.extractOnlyMetadata) ContentExtractionState.ContentFullyExtracted else ContentExtractionState.NotTriedToExtractContentYet,
                mimeType?.let { FileMetadata(mimeType) },
                videoMetadata = VideoMetadata(durationInSeconds, height, width, createdAt, null,
                    title, subject, genre, language, null)
            )
        }
        return null
    }

    protected open fun getField(fields: List<String>, fieldName: String): String? =
        fields.firstOrNull { it.startsWith("$fieldName=", true) }
            ?.substringAfter('=')

}