package net.dankito.datafinder.ui.platform

import net.dankito.datafinder.contenttextractor.file.FileMetadata
import net.dankito.datafinder.filesystem.FileInfo
import java.nio.charset.Charset
import kotlin.io.path.Path
import kotlin.io.path.bufferedReader
import kotlin.io.path.exists

object JavaCommonPlatform {

    fun readTextFilePreview(file: FileInfo, metadata: FileMetadata? = null, maxLines: Int = 30): String? {
        val path = Path(file.absolutePath)

        return if (path.exists()) {
            val charset = metadata?.charset?.let { Charset.forName(it, Charsets.UTF_8) } ?: Charsets.UTF_8

            path.bufferedReader(charset).use { reader ->
                reader.lineSequence().take(maxLines).joinToString(System.lineSeparator())
            }
        } else {
            null
        }
    }

}