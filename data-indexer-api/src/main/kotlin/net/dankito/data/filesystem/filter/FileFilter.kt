package net.dankito.data.filesystem.filter

data class FileFilter(
    val includeExtensions: Set<String> = emptySet(),
    val excludeExtensions: Set<String> = emptySet(),
    val excludeDirectories: Set<String> = emptySet(),
) {
    companion object {
        val Empty = FileFilter()
    }
}