package net.dankito.data.filesystem

import java.nio.file.Path

interface FilesystemWalker {

    fun walk(startFolder: Path, excludeDirectories: Set<String> = emptySet(), fileFound: (FileInfo) -> Unit)

    fun getSubDirectories(folder: Path): List<Path>

}