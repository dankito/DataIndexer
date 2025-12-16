package net.dankito.datafinder.contenttextractor.file

import net.dankito.datafinder.file.metadata.AudioMetadata
import net.dankito.datafinder.filesystem.FileInfo
import net.dankito.datafinder.process.CommandExecutor
import kotlin.math.roundToInt

open class FFmpegAudioFileContentExtractor(
    protected val mimeTypeDetector: MimeTypeDetector = MimeTypeByFileExtensionDetector.Default,
    protected val commandExecutor: CommandExecutor = CommandExecutor.Default,
) : FileContentExtractor {

    open val isAvailable: Boolean by lazy {
        commandExecutor.executeCommand("ffprobe", "-version").successful
    }


    override suspend fun extractFileContent(file: FileInfo, config: ExtractFileContentConfig): FileContentExtractionResult? {
        // MimeType:  file -b --mime-typ <file>
        //  ffprobe -v error -show_entries format=duration,format_name:format_tags=artist,title,album,track,genre,date -output_format compact
        val result = commandExecutor.executeCommandAsync("ffprobe", "-v", "error",
            "-show_entries", "format=duration,format_name:format_tags=artist,title,album,track,genre,date",
            "-output_format", "compact",
            file.absolutePath)

        return if (result.successful == false || result.commandOutput.isNullOrBlank()) {
            FileContentExtractionResult(null, ContentExtractionState.ContentExtractionFailed,
                FileMetadata(extractionError = result.toSerializableThrowable("ffprobe (FFmpeg)")))
        } else {
            val fields = result.commandOutput.split('|').drop(1) // skip first field, it only contains the word "format"
            val durationInSeconds = getField(fields, "duration")?.toDoubleOrNull()?.roundToInt()
            val artist = getField(fields, "tag:artist")
            val title = getField(fields, "tag:title")
            val album = getField(fields, "tag:album")

            val trackNumber = getField(fields, "tag:track")
            val releaseDate = getField(fields, "tag:date") // TODO: map to to LocalDate
            val genre = getField(fields, "tag:genre")

            // ffprobe already correctly detects file's real format, so we can safely derive the mime type from it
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
                audioMetadata = AudioMetadata(durationInSeconds, artist, title, album,
                    trackNumber, null, genre)
            )
        }
    }

    protected open fun getField(fields: List<String>, fieldName: String): String? =
        fields.firstOrNull { it.startsWith("$fieldName=", true) }
            ?.substringAfter('=')

}