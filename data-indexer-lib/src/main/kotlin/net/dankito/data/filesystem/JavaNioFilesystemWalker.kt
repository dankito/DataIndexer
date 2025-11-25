package net.dankito.data.filesystem

import java.nio.file.FileVisitResult
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.SimpleFileVisitor
import java.nio.file.attribute.BasicFileAttributes
import kotlin.io.path.absolutePathString
import kotlin.io.path.extension
import kotlin.io.path.fileSize
import kotlin.io.path.name
import kotlin.io.path.pathString

open class JavaNioFilesystemWalker : FilesystemWalker {

    override fun walk(startFolder: Path, fileFound: (FileInfo) -> Unit) {
        Files.walkFileTree(startFolder, object : SimpleFileVisitor<Path>() {
            override fun preVisitDirectory(dir: Path, attrs: BasicFileAttributes): FileVisitResult {
                return FileVisitResult.CONTINUE
            }

            override fun visitFile(file: Path, attrs: BasicFileAttributes): FileVisitResult {
                fileFound(toFileInfo(file, attrs, startFolder))
                return FileVisitResult.CONTINUE
            }
        })
    }

    private fun toFileInfo(path: Path, attributes: BasicFileAttributes, startFolder: Path) = FileInfo(
        absolutePath = path.absolutePathString(),
        pathRelativeToBaseFolder = startFolder.relativize(path).pathString,

        filename = path.name,
        fileExtension = path.extension,
        fileSize = path.fileSize(),
        createdAt = attributes.creationTime().toInstant(),
        lastModifiedAt = attributes.lastModifiedTime().toInstant(),
    )

}