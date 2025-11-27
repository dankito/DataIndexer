package net.dankito.data.contenttextractor.file

import net.codinux.log.logger
import net.dankito.data.filesystem.FileInfo
import org.apache.tika.io.TikaInputStream
import org.apache.tika.metadata.Metadata
import org.apache.tika.metadata.TikaCoreProperties
import org.apache.tika.parser.AutoDetectParser
import org.apache.tika.parser.ParseContext
import org.apache.tika.parser.Parser
import org.apache.tika.parser.pdf.OCRPageCounter
import org.apache.tika.parser.pdf.PDFParserConfig
import org.apache.tika.sax.BodyContentHandler
import org.xml.sax.ContentHandler
import kotlin.io.path.Path
import kotlin.io.path.inputStream

open class TikaFileContentExtractor(
    protected val parser: Parser = AutoDetectParser(),
) : FileContentExtractor {

    companion object {
        fun defaultParseContext(): ParseContext {
            val config = PDFParserConfig()
            config.setOcrStrategy(PDFParserConfig.OCR_STRATEGY.AUTO)
            config.ocrDPI = 600
            config.ocrImageType = PDFParserConfig.TikaImageType.RGB

            return ParseContext().apply {
                this.set(PDFParserConfig::class.java, config)
                this.set(OCRPageCounter::class.java, OCRPageCounter())
            }
        }
    }


    protected val log by logger()


    override fun extractFileContent(file: FileInfo): FileContent? = try {
        val contentHandler: ContentHandler = BodyContentHandler(-1) // -1 = no limit on text length
        val metadata = Metadata().apply {
            this.set(TikaCoreProperties.RESOURCE_NAME_KEY, file.absolutePath)
        }
        val parseContext: ParseContext = createParseContext()

        TikaInputStream.get(Path(file.absolutePath)).use { inputStream ->
            parser.parse(inputStream, contentHandler, metadata, parseContext)
        }

        FileContent(contentHandler.toString())
    } catch (e: Throwable) {
        log.error(e) { "Could not extract content of file $file" }
        null
    }

    protected open fun createParseContext(): ParseContext = defaultParseContext()

}