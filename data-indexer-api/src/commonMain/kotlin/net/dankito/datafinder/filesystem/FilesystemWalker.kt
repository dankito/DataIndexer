package net.dankito.datafinder.filesystem

interface FilesystemWalker {

    fun walk(startFolder: Path, excludeDirectories: Set<String> = emptySet(), maxFolderDepth: Int = Int.MAX_VALUE,
             directoryExcluded: ((Path) -> Unit)? = null, fileFound: (FileInfo) -> Unit)

    fun getSubDirectories(folder: Path): List<Path>

}