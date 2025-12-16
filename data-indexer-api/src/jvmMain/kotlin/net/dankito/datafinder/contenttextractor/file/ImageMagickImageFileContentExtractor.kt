package net.dankito.datafinder.contenttextractor.file

import net.dankito.datafinder.file.metadata.ColorType
import net.dankito.datafinder.file.metadata.ImageMetadata
import net.dankito.datafinder.filesystem.FileInfo
import net.dankito.datafinder.process.CommandExecutor

open class ImageMagickImageFileContentExtractor(
    protected val commandExecutor: CommandExecutor = CommandExecutor.Default
) : FileContentExtractor {

    open val isAvailable: Boolean by lazy {
        commandExecutor.executeCommand("identify", "-version").successful
    }


    override suspend fun extractFileContent(file: FileInfo, config: ExtractFileContentConfig): FileContentExtractionResult? {
        val result = commandExecutor.executeCommandAsync(
            "identify",
            "-ping",
            "-format",
            // %w = width, %h = height, %m = file extension, %[type] = color type (Grayscale, Bilevel, TrueColor or Palette)
            // for most but not all format specifiers see: https://imagemagick.org/script/escape.php
            """%w %h %m %[mime:type] %[colorspace] %[type] %[EXIF:GPSLatitude] %[EXIF:GPSLongitude] '%[EXIF:Make]' '%[EXIF:Model]'\n""",
            file.absolutePath
        )

        return if (result.successful == false || result.commandOutput.isNullOrBlank()) {
            FileContentExtractionResult(null, ContentExtractionState.ContentExtractionFailed,
                FileMetadata(extractionError = result.toSerializableThrowable("identify (ImageMagick)")))
        } else {
            val parts = result.commandOutput.split(' ', limit = 9)
            val width = parts[0].toInt()
            val height = parts[1].toInt()
            val mimeType = parts[3]

            // this is actually not fully correct as we're only taking the color space info from image
            // header instead of counting all colors of image file, but it fits for most images
            val colorSpace = parts[4]
            val type = parts[5]
            val colorType = if ("sRGB".equals(colorSpace, true)) ColorType.Color
            else if ("Grayscale".equals(type, true)) ColorType.Grayscale
            else if ("Bilevel".equals(type, true)) ColorType.BlackAndWhite
            else null

            var (make: String?, model: String?) = parts[8].split("' '")
            make = make?.substringAfter("'")?.takeUnless { it.isBlank() }
            model = model?.substringBeforeLast("'")?.takeUnless { it.isBlank() }

            FileContentExtractionResult(null,
                if (config.extractOnlyMetadata) ContentExtractionState.ContentFullyExtracted else ContentExtractionState.NotTriedToExtractContentYet,
                FileMetadata(mimeType),
                imageMetadata = ImageMetadata(height, width, colorType, make, model)
            )
        }
    }

}