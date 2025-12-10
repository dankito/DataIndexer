package net.dankito.datafinder.contenttextractor.file

import net.dankito.datafinder.file.metadata.AudioMetadata
import net.dankito.datafinder.file.metadata.DocumentMetadata
import net.dankito.datafinder.file.metadata.ImageMetadata
import net.dankito.datafinder.file.metadata.VideoMetadata

data class FileContentExtractionResult(
    val content: String?,
    val contentExtractionState: ContentExtractionState,
    val fileMetadata: FileMetadata? = null,

    val imageMetadata: ImageMetadata? = null,
    val audioMetadata: AudioMetadata? = null,
    val videoMetadata: VideoMetadata? = null,
    val documentMetadata: DocumentMetadata? = null,
) {
    companion object {
        val NoContent = FileContentExtractionResult(null, ContentExtractionState.NotTriedToExtractContentYet, null)
    }

    override fun toString() = content ?: "<No content found>"
}