package net.dankito.datafinder.ui.model

import net.dankito.datafinder.index.IndexFilesProgression

data class IndexFilesProgressionModel(
    val countDiscoveredFiles: Int,
    val countIgnoredFiles: Int,
    val countFilesToIndex: Int,
    val countIndexedFiles: Int,
    val countFilesContentExtractionFailed: Int,
    val countEncryptedFiles: Int,
    val progressPercent: Float,
) {
    companion object {
        fun from(progression: IndexFilesProgression) = IndexFilesProgressionModel(
            progression.getCountDiscoveredFiles(), progression.getCountIgnoredFiles(),
            progression.getCountFilesToIndex(), progression.getCountIndexedFiles(),
            progression.countFilesContentExtractionFailed(), progression.countEncryptedFiles(), progression.progress()
        )
    }
}