package net.dankito.datafinder.filesystem

import net.dankito.datafinder.index.FileDataIndex

interface FilesystemWalker {

    fun walk(index: FileDataIndex, directoryExcluded: ((Path) -> Unit)? = null, fileFound: (FileInfo) -> Unit) {
        walk(index.baseFolder, index.filter.excludeDirectories, index.filter.maxFolderDepth, directoryExcluded, fileFound)
    }

    fun walk(startFolder: Path, excludeDirectories: Set<String> = emptySet(), maxFolderDepth: Int = Int.MAX_VALUE,
             directoryExcluded: ((Path) -> Unit)? = null, fileFound: (FileInfo) -> Unit)

    fun getSubDirectories(folder: Path): List<Path>

}