package net.dankito.datafinder.contenttextractor.file

import net.dankito.datafinder.file.FileTypeCategory
import net.dankito.datafinder.filesystem.FileInfo

/**
 * Knows how to extract the metadata (and content) of some files like image files and PDFs (where it's also way faster than Tika).
 * The rest is delegated to [genericContentExtractor].
 */
open class SpecificFilesFileContentExtractor(
    protected val genericContentExtractor: FileContentExtractor,
    protected val pdfContentExtractor: FileContentExtractor? = PopplerPdfFileContentExtractor(),
    protected val imageContentExtractor: FileContentExtractor? = ImageMagickImageFileContentExtractor(),
    protected val audioFileContentExtractor: FileContentExtractor? = FFmpegAudioFileContentExtractor(),
    protected val videoFileContentExtractor: FileContentExtractor? = FFmpegVideoFileContentExtractor(),
) : FileContentExtractor {

    protected open val isPdfContentExtractorAvailable: Boolean by lazy {
        if (pdfContentExtractor is PopplerPdfFileContentExtractor) {
            pdfContentExtractor.isAvailable
        } else {
            pdfContentExtractor != null
        }
    }

    protected open val isImageContentExtractorAvailable: Boolean by lazy {
        if (imageContentExtractor is ImageMagickImageFileContentExtractor) {
            imageContentExtractor.isAvailable
        } else {
            imageContentExtractor != null
        }
    }

    protected open val isAudioContentExtractorAvailable: Boolean by lazy {
        if (imageContentExtractor is FFmpegAudioFileContentExtractor) {
            imageContentExtractor.isAvailable
        } else {
            imageContentExtractor != null
        }
    }

    protected open val isVideoContentExtractorAvailable: Boolean by lazy {
        if (imageContentExtractor is FFmpegVideoFileContentExtractor) {
            imageContentExtractor.isAvailable
        } else {
            imageContentExtractor != null
        }
    }

    override suspend fun extractFileContent(file: FileInfo, config: ExtractFileContentConfig): FileContentExtractionResult? {
        if (file.extension == "pdf" && isPdfContentExtractorAvailable) {
            pdfContentExtractor?.extractFileContent(file, config)?.let {
                return it
            }
        }

        if (file.category == FileTypeCategory.Image && isImageContentExtractorAvailable) {
            imageContentExtractor?.extractFileContent(file, config)?.let {
                return it
            }
        }

        if (file.category == FileTypeCategory.Audio && isAudioContentExtractorAvailable) {
            audioFileContentExtractor?.extractFileContent(file, config)?.let {
                return it
            }
        }

        if (file.category == FileTypeCategory.Video && isVideoContentExtractorAvailable) {
            videoFileContentExtractor?.extractFileContent(file, config)?.let {
                return it
            }
        }

        return genericContentExtractor.extractFileContent(file, config)
    }

}