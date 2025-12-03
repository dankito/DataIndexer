package net.dankito.datafinder.filesystem

import net.dankito.datafinder.index.FileDataIndex
import net.dankito.datafinder.index.statistics.FileIndexFolderStats

interface FilesystemWalker {

    fun walk(index: FileDataIndex, directoryExcluded: ((Path) -> Unit)? = null, fileFound: (FileInfo) -> Unit) {
        walk(index.baseFolder, index.filter.excludeDirectories, index.filter.maxFolderDepth, directoryExcluded, fileFound)
    }

    fun walk(startFolder: Path, excludeDirectories: Set<String> = emptySet(), maxFolderDepth: Int = Int.MAX_VALUE,
             directoryExcluded: ((Path) -> Unit)? = null, fileFound: (FileInfo) -> Unit)

    fun getSubDirectories(folder: Path): List<Path>



    fun getFileIndexStats(index: FileDataIndex): FileIndexFolderStats {
        val files = mutableMapOf<Path, MutableList<FileInfo>>()
        val excludedDirectories = mutableMapOf<Path, MutableList<Path>>()

        walk(index, { ensureFolder(excludedDirectories, it.substringAfter(index.baseFolder + "/")).add(it.substringAfter(index.baseFolder + "/")) }) { file ->
            ensureFolder(files, file.pathRelativeToBaseFolder).add(file)
        }

        return FileIndexFolderStats("", files[""] ?: emptyList(), getSubFolders("", files, excludedDirectories), excludedDirectories[""] ?: emptyList())
    }

    private fun <T> ensureFolder(folderMap: MutableMap<Path, MutableList<T>>, folder: Path): MutableList<T> {
        var parent = folder.parent
        while (parent != "") {
            folderMap.getOrPut(parent) { mutableListOf() }
            parent = parent.parent
        }

        return folderMap.getOrPut(folder.parent) { mutableListOf() }
    }

    private fun getSubFolders(parentFolderPath: Path, files: MutableMap<Path, MutableList<FileInfo>>, excludedDirectories: MutableMap<Path, MutableList<Path>>): List<FileIndexFolderStats> {
        return files.entries.filter { it.key != "" && it.key.parent == parentFolderPath }.map { (folder, folderFiles) ->
            FileIndexFolderStats(folder, folderFiles, getSubFolders(folder, files, excludedDirectories), excludedDirectories[folder] ?: emptyList())
        }
    }

}