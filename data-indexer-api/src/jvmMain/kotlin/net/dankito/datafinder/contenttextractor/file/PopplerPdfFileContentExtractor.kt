package net.dankito.datafinder.contenttextractor.file

import net.codinux.log.logger
import net.codinux.log.stacktrace.SerializableThrowable
import net.dankito.datafinder.file.metadata.DocumentMetadata
import net.dankito.datafinder.filesystem.FileInfo
import net.dankito.datafinder.process.CommandExecutor
import net.dankito.datafinder.process.ProcessResult
import net.dankito.datetime.Instant
import net.dankito.datetime.toKmpInstant
import java.nio.file.Files
import java.time.OffsetDateTime
import kotlin.io.path.absolutePathString
import kotlin.io.path.bufferedReader
import kotlin.io.path.deleteExisting

open class PopplerPdfFileContentExtractor(
    protected val commandExecutor: CommandExecutor = CommandExecutor.Default
) : FileContentExtractor {

    open val isAvailable: Boolean by lazy {
        commandExecutor.executeCommand("pdftotext", "-v").successful
    }

    open val isPdfInfoAvailable: Boolean by lazy {
        commandExecutor.executeCommand("pdfinfo", "-v").successful
    }

    protected val log by logger()


    override fun extractFileContent(file: FileInfo, config: ExtractFileContentConfig): FileContentExtractionResult? =
        if (isAvailable == false) {
            null
        } else {
            extractContentAndMetadata(file, config)
        }

    protected open fun extractContentAndMetadata(file: FileInfo, config: ExtractFileContentConfig): FileContentExtractionResult {
        val documentMetadata = getDocumentMetadata(file)

        return if (config.extractOnlyMetadata) {
            FileContentExtractionResult(null, ContentExtractionState.ContentFullyExtracted, getFileMetadata(null, documentMetadata), documentMetadata)
        } else {
            val outputFile = Files.createTempFile("DataFinderPdfContentExtractionResult", ".txt")
            val result = commandExecutor.executeCommand(
                "pdftotext",
                "-layout",
                "-enc",
                "UTF-8",
                file.absolutePath,
                outputFile.absolutePathString()
            )

            if (result.successful) { // TODO: honour config.maxExtractedCharacters -> ContentExtractionState.ContentPartiallyExtracted
                val content = outputFile.bufferedReader().readText()
                FileContentExtractionResult(content, ContentExtractionState.ContentFullyExtracted, getFileMetadata(result, documentMetadata), documentMetadata)
            } else {
                FileContentExtractionResult(null, ContentExtractionState.ContentExtractionFailed, getFileMetadata(result, documentMetadata), documentMetadata)
            }.also { outputFile.deleteExisting() }
        }
    }


    protected open fun getFileMetadata(result: ProcessResult?, documentMetadata: DocumentMetadata?): FileMetadata? =
        if (documentMetadata == null) {
            null
        } else { // if reading PDF metadata succeeds then it's a PDF file
            // TODO:
            //   - may read language with Tike LanguageDetector
            //   - get isEncrypted from pdfinfo / pdftotext output: Command Line Error: Incorrect password
            FileMetadata("application/pdf", extractionError = result?.executionError?.let { SerializableThrowable(it) }
                ?: result?.errorOutput?.let { SerializableThrowable("pdftotext StdErr", it) })
        }


    protected open fun getDocumentMetadata(file: FileInfo): DocumentMetadata? =
        if (isPdfInfoAvailable == false) {
            null
        } else {
            val result = commandExecutor.executeCommand("pdfinfo", "-isodates", file.absolutePath)
            if (result.successful) {
                val lines = result.commandOutput?.lines().orEmpty()
                DocumentMetadata(
                    title = getMetadataField(lines, "Title"),
                    author = getMetadataField(lines, "Author"),
                    subject = getMetadataField(lines, "Subject"),
                    description = getMetadataField(lines, "Description"),
                    keywords = getMetadataField(lines, "Keywords")?.split(';').orEmpty().filter { it.isNotBlank() }.toSet(),
                    pageCount = getMetadataField(lines, "Pages")?.toIntOrNull(),
                    slideCount = null,
                    characterCount = null,
                    createdAt = getMetadataDateField(lines, "CreationDate", file),
                    modifiedAt = getMetadataDateField(lines, "ModDate", file),
                )
            } else {
                // TODO: when the file is encrypted then the StdErr output is:
                // Command Line Error: Incorrect password
                null
            }
        }

    protected open fun getMetadataDateField(metadataResultLines: List<String>, fieldName: String, file: FileInfo): Instant? = try {
        getMetadataField(metadataResultLines, "CreationDate")?.let { OffsetDateTime.parse(it).toInstant().toKmpInstant() }
    } catch (e: Throwable) {
        log.error(e) { "Could not parse PDF metadata data field '${getMetadataField(metadataResultLines, fieldName)}' of file ${file.absolutePath}" }
        null
    }

    protected open fun getMetadataField(metadataResultLines: List<String>, fieldName: String): String? =
        metadataResultLines
            .firstOrNull { it.startsWith("$fieldName:") }
            ?.replace("$fieldName:", "")
            ?.trim()
            ?.takeUnless { it.isBlank() }

}