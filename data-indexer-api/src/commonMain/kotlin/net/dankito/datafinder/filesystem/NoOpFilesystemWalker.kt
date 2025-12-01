package net.dankito.datafinder.filesystem

class NoOpFilesystemWalker : FilesystemWalker {

    override fun walk(startFolder: Path, excludeDirectories: Set<String>, directoryExcluded: ((Path) -> Unit)?, fileFound: (FileInfo) -> Unit) {
    }

    override fun getSubDirectories(folder: Path): List<Path> = emptyList()

}