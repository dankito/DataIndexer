package net.dankito.datafinder.filesystem

import net.codinux.log.logger
import net.dankito.datafinder.contenttextractor.file.FileDataSanitizer
import net.dankito.datetime.toKmpInstant
import java.io.IOException
import java.nio.file.FileVisitResult
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.SimpleFileVisitor
import java.nio.file.attribute.BasicFileAttributes
import kotlin.io.path.Path
import kotlin.io.path.absolutePathString
import kotlin.io.path.extension
import kotlin.io.path.name
import kotlin.io.path.pathString

open class JavaNioFilesystemWalker(
    protected val dataSanitizer: FileDataSanitizer = FileDataSanitizer.Default,
) : FilesystemWalker {

    private val log by logger()

    override fun walk(startFolder: net.dankito.datafinder.filesystem.Path, excludeDirectories: Set<String>, maxFolderDepth: Int,
                      directoryExcluded: ((net.dankito.datafinder.filesystem.Path) -> Unit)?, fileFound: (FileInfo) -> Unit) =
        walk(Path(startFolder), excludeDirectories, maxFolderDepth, directoryExcluded, fileFound)

    private fun walk(startFolder: Path, excludeDirectories: Set<String>, maxFolderDepth: Int,
                     directoryExcluded: ((net.dankito.datafinder.filesystem.Path) -> Unit)?, fileFound: (FileInfo) -> Unit) {
        val excludeDirectoriesLc = excludeDirectories.map { it.lowercase() }.toHashSet()

        Files.walkFileTree(startFolder, object : SimpleFileVisitor<Path>() {
            override fun preVisitDirectory(dir: Path, attrs: BasicFileAttributes): FileVisitResult =
                if (excludeDirectoriesLc.contains(dir.name.lowercase()) || exceedsMaxFolderDepth(startFolder, dir, maxFolderDepth)) {
                    directoryExcluded?.invoke(dir.absolutePathString())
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
        extension = dataSanitizer.validateFileExtension(path.extension.lowercase()),
        size = attributes.size(),
        createdAt = attributes.creationTime().toInstant().toKmpInstant(),
        lastModifiedAt = attributes.lastModifiedTime().toInstant().toKmpInstant(),
        lastAccessedAt = attributes.lastAccessTime()?.toInstant()?.takeUnless { java.time.Instant.EPOCH.equals(it) }?.toKmpInstant(),
    )


    override fun getSubDirectories(folder: net.dankito.datafinder.filesystem.Path): List<net.dankito.datafinder.filesystem.Path> =
        getSubDirectories(Path(folder)).map { it.absolutePathString() }

    private fun getSubDirectories(folder: Path): List<Path> {
        val folders = mutableListOf<Path>()

        Files.walkFileTree(folder, object : SimpleFileVisitor<Path>() {
            override fun preVisitDirectory(dir: Path, attrs: BasicFileAttributes): FileVisitResult {
                folders.add(dir)
                return FileVisitResult.CONTINUE
            }
        })

        return folders
    }


    private fun exceedsMaxFolderDepth(startFolder: Path, directory: Path, maxFolderDepth: Int): Boolean =
        if (maxFolderDepth < 0 || maxFolderDepth == Int.MAX_VALUE) {
            false
        } else {
            val folderDepth = directory.nameCount - startFolder.nameCount

            folderDepth > maxFolderDepth
        }

}