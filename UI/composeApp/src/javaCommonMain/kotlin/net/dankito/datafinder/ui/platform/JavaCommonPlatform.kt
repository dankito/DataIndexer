package net.dankito.datafinder.ui.platform

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import net.codinux.log.logger
import net.dankito.datafinder.contenttextractor.file.FileMetadata
import net.dankito.datafinder.filesystem.FileInfo
import org.jcodec.api.FrameGrab
import org.jcodec.common.io.NIOUtils
import org.jcodec.common.model.Picture
import org.jcodec.scale.AWTUtil
import java.awt.Image
import java.awt.image.BufferedImage
import java.io.File
import java.nio.charset.Charset
import javax.imageio.ImageIO
import kotlin.io.path.Path
import kotlin.io.path.bufferedReader
import kotlin.io.path.exists

object JavaCommonPlatform {

    val isFFmpegAvailable: Boolean by lazy {
        val exitCode = ProcessBuilder("ffmpeg", "-version").start().waitFor()
        exitCode == 0
    }

    private val log by logger()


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

    fun getImagePreview(file: FileInfo, targetSize: Int = 512): ImageBitmap? =
        getThumbnail(File(file.absolutePath), targetSize)

    fun getVideoPreview(file: FileInfo, frameTimeSeconds: Int = 1, targetSize: Int = 512): ImageBitmap? =
        if (isFFmpegAvailable) {
            getVideoPreviewWithFFmpeg(file, frameTimeSeconds, targetSize)
        } else {
            getVideoPreviewWithJCodec(file, frameTimeSeconds, targetSize)
        }

    private fun getVideoPreviewWithFFmpeg(file: FileInfo, frameTimeSeconds: Int, targetSize: Int): ImageBitmap? {
        val outputFile = File.createTempFile("VideoPreview", ".jpg")
        val command = listOf(
            "ffmpeg",
            "-y",
            "-i", file.absolutePath,
            "-ss", frameTimeSeconds.toString(),
            "-vframes", "1",
            outputFile.absolutePath
        )

        return if (ProcessBuilder(command).start().waitFor() == 0) {
            getThumbnail(outputFile, targetSize)
        } else {
            null
        }?.also { outputFile.delete() }
    }

    private fun getVideoPreviewWithJCodec(file: FileInfo, frameTimeSeconds: Int, targetSize: Int): ImageBitmap? = try {
        val grab = FrameGrab.createFrameGrab(NIOUtils.readableChannel(File(file.absolutePath)))
        grab.seekToSecondPrecise(frameTimeSeconds.toDouble())
        val picture: Picture = grab.nativeFrame
        val previewImage = AWTUtil.toBufferedImage(picture)
        getThumbnail(previewImage, targetSize)
    } catch (e: Throwable) {
        log.error(e) { "Could not get video preview with JCodec" }
        null
    }


    fun getThumbnail(file: File, targetSize: Int): ImageBitmap? {
        val original = ImageIO.read(File(file.absolutePath)) ?: return null

        return getThumbnail(original, targetSize)
    }

    fun getThumbnail(original: BufferedImage, targetSize: Int): ImageBitmap? {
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