package net.dankito.datafinder.index

import net.dankito.datafinder.contenttextractor.file.ContentExtractionState
import net.dankito.datafinder.contenttextractor.file.FileMetadata
import net.dankito.datafinder.file.metadata.AudioMetadata
import net.dankito.datafinder.file.metadata.DocumentMetadata
import net.dankito.datafinder.file.metadata.ImageMetadata
import net.dankito.datafinder.file.metadata.VideoMetadata
import net.dankito.datafinder.filesystem.FileInfo

data class IndexedItem(
    val indexId: String,
    val idInIndex: String,

    val contentExtractionState: ContentExtractionState,
    val contentLength: Int? = null,

    // in case of an item of a FileDataIndex
    val file: FileInfo? = null,
    val fileMetadata: FileMetadata? = null,

    val documentMetadata: DocumentMetadata? = null,
    val imageMetadata: ImageMetadata? = null,
    val audioMetadata: AudioMetadata? = null,
    val videoMetadata: VideoMetadata? = null,
) {
    val isAnyMetadataNonNull: Boolean by lazy {
        fileMetadata != null || documentMetadata != null || imageMetadata != null || audioMetadata != null || videoMetadata != null
    }

    override fun toString() = indexId + " " +
            // parent folder name and file name
            if (file != null) "${file.pathRelativeToBaseFolder.substringBeforeLast('/').substringAfterLast('/')}/${file.filename}"
            else idInIndex
}