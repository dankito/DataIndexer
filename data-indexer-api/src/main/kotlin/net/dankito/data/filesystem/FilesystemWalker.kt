package net.dankito.data.filesystem

import java.nio.file.Path

interface FilesystemWalker {

    fun walk(startFolder: Path, fileFound: (FileInfo) -> Unit)

}