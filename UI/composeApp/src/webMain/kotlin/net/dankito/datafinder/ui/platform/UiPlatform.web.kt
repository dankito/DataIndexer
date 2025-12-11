package net.dankito.datafinder.ui.platform

import androidx.compose.ui.graphics.ImageBitmap
import net.dankito.datafinder.contenttextractor.file.FileMetadata
import net.dankito.datafinder.filesystem.FileInfo
import net.dankito.datafinder.index.IndexedItem

actual object UiPlatform {
    actual fun openFileInSystemDefaultViewer(item: IndexedItem) {

    }

    actual fun getTextFilePreview(file: FileInfo, metadata: FileMetadata?): String? = null

    actual fun getImagePreview(file: FileInfo, targetSize: Int): ImageBitmap? = null

    actual fun getVideoPreview(file: FileInfo, frameTimeSeconds: Int, targetSize: Int): ImageBitmap? {
//        val video = document.createElement("video") as HTMLVideoElement
//        video.src = videoUrl
//        video.currentTime = timeSec
//        video.onloadeddata = {
//            val canvas = document.createElement("canvas") as org.w3c.dom.HTMLCanvasElement
//            canvas.width = video.videoWidth
//            canvas.height = video.videoHeight
//            val ctx = canvas.getContext("2d") as org.w3c.dom.CanvasRenderingContext2D
//            ctx.drawImage(video, 0.0, 0.0)
//            callback(canvas.toDataURL()) // Base64 image
//        }

        return null
    }
}