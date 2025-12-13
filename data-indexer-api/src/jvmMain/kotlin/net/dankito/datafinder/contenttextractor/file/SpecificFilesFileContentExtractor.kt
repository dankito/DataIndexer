package net.dankito.datafinder.contenttextractor.file

import net.dankito.datafinder.filesystem.FileInfo

/**
 * Knows how to extract the metadata (and content) of some files like image files and PDFs (where it's also way faster than Tika).
 * The rest is delegated to [genericContentExtractor].
 */
open class SpecificFilesFileContentExtractor(
    protected val genericContentExtractor: FileContentExtractor,
    protected val pdfContentExtractor: FileContentExtractor? = PopplerPdfFileContentExtractor(),
) : FileContentExtractor {

    protected open val isPdfContentExtractorAvailable: Boolean by lazy {
        if (pdfContentExtractor is PopplerPdfFileContentExtractor) {
            pdfContentExtractor.isAvailable
        } else {
            pdfContentExtractor != null
        }
    }

    override fun extractFileContent(file: FileInfo, config: ExtractFileContentConfig): FileContentExtractionResult? {
        if (file.extension == "pdf" && isPdfContentExtractorAvailable) {
            pdfContentExtractor?.extractFileContent(file, config)?.let {
                return it
            }
        }

        return genericContentExtractor.extractFileContent(file, config)
    }

}