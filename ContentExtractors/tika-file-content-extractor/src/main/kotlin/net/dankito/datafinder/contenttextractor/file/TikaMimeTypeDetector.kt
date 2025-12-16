package net.dankito.datafinder.contenttextractor.file

import net.codinux.log.logger
import net.dankito.datafinder.filesystem.FileInfo
import org.apache.tika.detect.DefaultDetector
import org.apache.tika.detect.Detector
import org.apache.tika.io.TikaInputStream
import org.apache.tika.metadata.Metadata
import org.apache.tika.metadata.TikaCoreProperties
import kotlin.io.path.Path

open class TikaMimeTypeDetector(
    protected val detector: Detector = DefaultDetector(),
) : MimeTypeDetector {

    protected val log by logger()


    override fun detectMimeType(file: FileInfo): String? =
        TikaInputStream.get(Path(file.absolutePath)).use { inputStream ->
            val metadata = Metadata().apply {
                this.set(TikaCoreProperties.RESOURCE_NAME_KEY, file.absolutePath)
            }

            detectMimeType(file, inputStream, metadata, null)
        }

    open fun detectMimeType(file: FileInfo, inputStream: TikaInputStream, metadata: Metadata, contentType: String?): String? {
        var mimeType = contentType?.substringBefore(';')?.lowercase()
        if (mimeType == null || mimeType == "text/plain" || mimeType == "application/octet-stream") {
            try {
                mimeType = detector.detect(inputStream, metadata)?.toString()?.substringBefore(';')?.lowercase()
            } catch (e: Throwable) {
                log.error(e) { "Detecting MimeType of file failed: ${file.absolutePath}" }
            }
        }

        return mimeType
    }

}