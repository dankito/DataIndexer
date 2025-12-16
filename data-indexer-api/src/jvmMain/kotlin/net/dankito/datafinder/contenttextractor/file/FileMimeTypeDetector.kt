package net.dankito.datafinder.contenttextractor.file

import net.dankito.datafinder.filesystem.FileInfo
import net.dankito.datafinder.process.CommandExecutor

/**
 * Uses `file` command-line utility that identifies the type of a file by inspecting its contents.
 *
 * `file` is part of the Unix “file(1)” utility.
 * Internally, it uses a database called `magic` that contains rules describing byte patterns for thousands of file formats.
 *
 * Be aware, this slows down file indexing process tremendously for large file hierarchies
 */
open class FileMimeTypeDetector(
    protected val commandExecutor: CommandExecutor = CommandExecutor.Default,
) : MimeTypeDetector {

    companion object {
        val Default = FileMimeTypeDetector()
    }


    open val isAvailable: Boolean by lazy {
        commandExecutor.executeCommand("file", "-v").successful
    }


    override fun detectMimeType(file: FileInfo): String? {
        val result = commandExecutor.executeCommand("file", "--brief", "--mime-type", file.absolutePath)

        return if (result.successful) {
            result.commandOutput
        } else {
            null
        }
    }

}