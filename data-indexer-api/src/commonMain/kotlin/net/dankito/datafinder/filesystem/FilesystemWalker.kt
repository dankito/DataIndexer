package net.dankito.datafinder.filesystem

interface FilesystemWalker {

    fun walk(startFolder: Path, excludeDirectories: Set<String> = emptySet(), directoryExcluded: ((Path) -> Unit)? = null, fileFound: (FileInfo) -> Unit)

    fun getSubDirectories(folder: Path): List<Path>

}