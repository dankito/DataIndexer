package net.dankito.datafinder.contenttextractor.file

import net.codinux.log.logger
import net.codinux.log.stacktrace.SerializableThrowable
import net.codinux.util.stopwatch.Stopwatch
import net.dankito.datafinder.file.FileTypeCategorizer
import net.dankito.datafinder.filesystem.FileInfo
import org.apache.tika.detect.DefaultDetector
import org.apache.tika.detect.Detector
import org.apache.tika.exception.EncryptedDocumentException
import org.apache.tika.exception.WriteLimitReachedException
import org.apache.tika.io.TikaInputStream
import org.apache.tika.langdetect.optimaize.OptimaizeLangDetector
import org.apache.tika.language.detect.LanguageDetector
import org.apache.tika.metadata.HttpHeaders
import org.apache.tika.metadata.Metadata
import org.apache.tika.metadata.TikaCoreProperties
import org.apache.tika.parser.AutoDetectParser
import org.apache.tika.parser.ParseContext
import org.apache.tika.parser.ParseRecord
import org.apache.tika.parser.Parser
import org.apache.tika.parser.ocr.TesseractOCRConfig
import org.apache.tika.parser.pdf.OCRPageCounter
import org.apache.tika.parser.pdf.PDFParserConfig
import org.apache.tika.sax.BodyContentHandler
import org.xml.sax.ContentHandler
import kotlin.io.path.Path

open class TikaFileContentExtractor(
    protected val parser: Parser = AutoDetectParser(),
    protected val detector: Detector = DefaultDetector(),
    protected val fileTypeCategorizer: FileTypeCategorizer = FileTypeCategorizer.Default,
    protected val dataSanitizer: FileDataSanitizer = FileDataSanitizer.Default,
    protected val languageDetector: LanguageDetector = OptimaizeLangDetector().loadModels(),
) : FileContentExtractor {

    companion object {
        fun defaultParseContext(enableOcr: Boolean): ParseContext {
            val config = PDFParserConfig()
            if (enableOcr) {
                config.setOcrStrategy(PDFParserConfig.OCR_STRATEGY.AUTO)
                config.ocrDPI = 300
                config.ocrImageType = PDFParserConfig.TikaImageType.GRAY
            } else {
                config.setOcrStrategy(PDFParserConfig.OCR_STRATEGY.NO_OCR)
                config.imageStrategy = PDFParserConfig.IMAGE_STRATEGY.NONE
            }

            val ocrConfig = TesseractOCRConfig().apply {
                isSkipOcr = !!!enableOcr
            }

            return ParseContext().apply {
                this.set(PDFParserConfig::class.java, config)
                this.set(OCRPageCounter::class.java, OCRPageCounter())
                this.set(TesseractOCRConfig::class.java, ocrConfig)
                this.set(ParseRecord::class.java, ParseRecord())
            }
        }
    }


    protected val log by logger()


    override fun extractFileContent(file: FileInfo, config: ExtractFileContentConfig): FileContentExtractionResult? = Stopwatch.measureAndToStatistics("Extract ${file.extension}") { try {
        val contentHandler: ContentHandler = BodyContentHandler(if (config.extractOnlyMetadata) 0
                                            else if (config.maxExtractedCharacters < 0) -1 // -1 = Tika's value for: no limit on text length
                                            else config.maxExtractedCharacters)
        val metadata = Metadata().apply {
            this.set(TikaCoreProperties.RESOURCE_NAME_KEY, file.absolutePath)
        }
        val parseContext: ParseContext = createParseContext(config.applyOcrIfApplicable)
        val parseRecord = parseContext.get(ParseRecord::class.java)


        var mimeType: String? = null
        var charset: String? = null
        var isEncrypted = false
        var hasMoreContent = false
        var extractionError: Throwable? = null

        TikaInputStream.get(Path(file.absolutePath)).use { inputStream ->
            try {
                parser.parse(inputStream, contentHandler, metadata, parseContext)
            } catch (_: EncryptedDocumentException) {
                isEncrypted = true
            } catch (_: WriteLimitReachedException) {
                // no-op, this is what we expect to happen when we set a write limit (WriteLimitReachedException = Tika's way to tell write limit reached)
                if (config.extractOnlyMetadata == false) {
                    hasMoreContent = true
                }
            } catch (e: Throwable) {
                extractionError = e
                log.error(e) { "Could not extract content of file ${file.absolutePath}" }
            }

            val contentType = metadata.get(HttpHeaders.CONTENT_TYPE)
            mimeType = detectMimeType(file, inputStream, metadata, contentType)

            charset = detectCharset(metadata, contentType)
        }

        val content = contentHandler.toString()
        val extractionState = determineContentExtractionState(config, hasMoreContent, extractionError)

        FileContentExtractionResult(content, extractionState,
            determineMetadata(file, content, metadata, config, mimeType, charset, isEncrypted, extractionError, parseRecord))
    } catch (e: Throwable) {
        log.error(e) { "Could not extract content of file $file" }
        null
    } }


    protected open fun determineContentExtractionState(config: ExtractFileContentConfig, hasMoreContent: Boolean, extractionError: Throwable?): ContentExtractionState = when {
        config.extractOnlyMetadata -> ContentExtractionState.NotTriedToExtractContentYet
        extractionError != null -> ContentExtractionState.ContentExtractionFailed
        hasMoreContent -> ContentExtractionState.ContentPartiallyExtracted
        else -> ContentExtractionState.ContentFullyExtracted
    }

    protected open fun detectMimeType(file: FileInfo, inputStream: TikaInputStream, metadata: Metadata, contentType: String?): String? {
        var mimeType = contentType?.substringBefore(';')?.lowercase()
        if (mimeType == null || mimeType == "text/plain" || mimeType == "application/octet-stream") {
            try {
                mimeType = detector.detect(inputStream, metadata)?.toString()?.lowercase()?.substringBefore(';')
            } catch (e: Throwable) {
                log.error(e) { "Detecting MimeType of file failed: ${file.absolutePath}" }
            }
        }

        return mimeType
    }

    protected open fun detectCharset(metadata: Metadata, contentType: String?): String? =
        (metadata.get(TikaCoreProperties.DETECTED_ENCODING) ?: metadata.get(Metadata.CONTENT_ENCODING)
            ?: contentType?.split(';')?.firstOrNull { it.lowercase().startsWith("charset=") }?.substringAfter("charset="))

    protected open fun determineMetadata(file: FileInfo, content: String, metadata: Metadata, config: ExtractFileContentConfig,
        mimeType: String?, charset: String?, isEncrypted: Boolean, extractionError: Throwable?, parseRecord: ParseRecord): FileMetadata {
        val language = detectLanguage(content, metadata, config)
        val category = fileTypeCategorizer.categorize(file.extension, mimeType)
        val extractionError = (extractionError ?: parseRecord.exceptions?.firstOrNull())?.let { SerializableThrowable(it) }

        return FileMetadata(mimeType, category, charset, language, isEncrypted, extractionError)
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


    protected open fun createParseContext(enableOcr: Boolean): ParseContext = defaultParseContext(enableOcr)

}