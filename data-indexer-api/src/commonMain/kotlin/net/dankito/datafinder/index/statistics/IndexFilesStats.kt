package net.dankito.datafinder.index.statistics

data class IndexFilesStats(
    val filesByExtension: Map<String?, FileStats>
)