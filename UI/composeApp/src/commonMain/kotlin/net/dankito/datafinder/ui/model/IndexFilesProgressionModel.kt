package net.dankito.datafinder.ui.model

import net.dankito.datafinder.index.IndexFilesProgression

data class IndexFilesProgressionModel(
    val countDiscoveredFiles: Int,
    val countIndexedFiles: Int,
    val progressPercent: Float,
) {
    companion object {
        fun from(progression: IndexFilesProgression) = IndexFilesProgressionModel(
            progression.getCountDiscoveredFiles(), progression.getCountIndexedFiles(), progression.progress()
        )
    }
}