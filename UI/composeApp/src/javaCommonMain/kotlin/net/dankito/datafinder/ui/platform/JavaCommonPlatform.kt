package net.dankito.datafinder.ui.platform

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import net.dankito.datafinder.contenttextractor.file.FileMetadata
import net.dankito.datafinder.filesystem.FileInfo
import java.awt.Image
import java.awt.image.BufferedImage
import java.io.File
import java.nio.charset.Charset
import javax.imageio.ImageIO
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

    fun getImagePreview(file: FileInfo, targetSize: Int = 256): ImageBitmap? {
        val original = ImageIO.read(File(file.absolutePath)) ?: return null

        val ratio = original.width.toDouble() / original.height.toDouble()
        val (newWidth, newHeight) = if (ratio >= 1.0) {
            targetSize to (targetSize / ratio).toInt()
        } else {
            (targetSize * ratio).toInt() to targetSize
        }

        val scaled: Image = original.getScaledInstance(newWidth, newHeight, Image.SCALE_SMOOTH)
        val thumbnail = BufferedImage(newWidth, newHeight, BufferedImage.TYPE_INT_ARGB)
        val g = thumbnail.createGraphics()
        g.drawImage(scaled, 0, 0, null)
        g.dispose()

        return thumbnail.toComposeImageBitmap()
    }

}