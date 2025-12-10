package net.dankito.datafinder.contenttextractor.file

import net.codinux.log.stacktrace.SerializableThrowable
import net.dankito.datafinder.file.FileTypeCategorizer
import net.dankito.datafinder.filesystem.FileInfo
import org.apache.tika.langdetect.optimaize.OptimaizeLangDetector
import org.apache.tika.language.detect.LanguageDetector
import org.apache.tika.metadata.HttpHeaders
import org.apache.tika.metadata.Metadata
import org.apache.tika.parser.ParseRecord

open class MetadataCategorizer(
    protected val fileTypeCategorizer: FileTypeCategorizer = FileTypeCategorizer.Default,
    protected val dataSanitizer: FileDataSanitizer = FileDataSanitizer.Default,
    protected val languageDetector: LanguageDetector = OptimaizeLangDetector().loadModels(),
) {

    open fun determineMetadata(file: FileInfo, content: String, metadata: Metadata, config: ExtractFileContentConfig,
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

}