package net.dankito.datafinder.ui.model

import net.dankito.datafinder.index.IndexFilesProgression
import kotlin.time.Duration

data class IndexFilesProgressionModel(
    val countDiscoveredFiles: Int,
    val countIgnoredFiles: Int,
    val countFilesToIndex: Int,
    val filesToIndexSize: Long,
    val countIndexedFiles: Int,
    val indexedFilesSize: Long,
    val countFilesContentExtractionFailed: Int,
    val countEncryptedFiles: Int,
    val progressPercent: Float,
    val indexingDuration: Duration,
) {
    companion object {
        fun from(progression: IndexFilesProgression) = IndexFilesProgressionModel(
            progression.getCountDiscoveredFiles(), progression.getCountIgnoredFiles(),
            progression.getCountFilesToIndex(), progression.getFilesToIndexSize(),
            progression.getCountIndexedFiles(), progression.getIndexedFilesSize(),
            progression.countFilesContentExtractionFailed(), progression.countEncryptedFiles(),
            progression.progress(), progression.getIndexingDuration(),
        )
    }
}