package net.dankito.datafinder.filesystem

import net.codinux.log.logger
import java.io.IOException
import java.nio.file.FileVisitResult
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.SimpleFileVisitor
import java.nio.file.attribute.BasicFileAttributes
import java.time.Instant
import kotlin.io.path.absolutePathString
import kotlin.io.path.extension
import kotlin.io.path.name
import kotlin.io.path.pathString

open class JavaNioFilesystemWalker : FilesystemWalker {

    private val log by logger()

    override fun walk(startFolder: Path, excludeDirectories: Set<String>, directoryExcluded: ((Path) -> Unit)?, fileFound: (FileInfo) -> Unit) {
        val excludeDirectoriesLc = excludeDirectories.map { it.lowercase() }.toHashSet()

        Files.walkFileTree(startFolder, object : SimpleFileVisitor<Path>() {
            override fun preVisitDirectory(dir: Path, attrs: BasicFileAttributes): FileVisitResult =
                if (excludeDirectoriesLc.contains(dir.name.lowercase())) {
                    directoryExcluded?.invoke(dir)
                    FileVisitResult.SKIP_SUBTREE
                } else {
                    FileVisitResult.CONTINUE
                }

            override fun visitFile(file: Path, attrs: BasicFileAttributes): FileVisitResult {
                fileFound(toFileInfo(file, attrs, startFolder))
                return FileVisitResult.CONTINUE
            }

            override fun visitFileFailed(file: Path, exc: IOException): FileVisitResult {
                log.warn(exc) { "Visiting file failed: $file" }
                return FileVisitResult.CONTINUE
            }
        })
    }

    private fun toFileInfo(path: Path, attributes: BasicFileAttributes, startFolder: Path) = FileInfo(
        absolutePath = path.absolutePathString(),
        pathRelativeToBaseFolder = startFolder.relativize(path).pathString,

        filename = path.name,
        extension = path.extension.lowercase(),
        size = attributes.size(),
        createdAt = attributes.creationTime().toInstant(),
        lastModifiedAt = attributes.lastModifiedTime().toInstant(),
        lastAccessedAt = attributes.lastAccessTime()?.toInstant()?.takeUnless { Instant.EPOCH.equals(it) },
    )


    override fun getSubDirectories(folder: Path): List<Path> {
        val folders = mutableListOf<Path>()

        Files.walkFileTree(folder, object : SimpleFileVisitor<Path>() {
            override fun preVisitDirectory(dir: Path, attrs: BasicFileAttributes): FileVisitResult {
                folders.add(dir)
                return FileVisitResult.CONTINUE
            }
        })

        return folders
    }

}