package net.dankito.datafinder.ui.composables.search

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import net.dankito.datafinder.composeapp.generated.resources.Res
import net.dankito.datafinder.composeapp.generated.resources.preview
import net.dankito.datafinder.contenttextractor.file.FileMetadata
import net.dankito.datafinder.filesystem.FileInfo
import net.dankito.datafinder.platform.IoOrDefault
import net.dankito.datafinder.ui.composables.HeaderText
import net.dankito.datafinder.ui.composables.forms.Card
import net.dankito.datafinder.ui.config.Colors
import net.dankito.datafinder.ui.service.DI

private val previewService = DI.previewService

@Composable
fun FilePreview(file: FileInfo, fileMetadata: FileMetadata? = null) {

    val preview = remember(file) {
        mutableStateOf<Pair<String?, ImageBitmap?>>(null to null)
    }

    val (textPreview, imagePreview) = preview.value

    val coroutineScope = rememberCoroutineScope()


    if (textPreview != null || imagePreview != null) {
        Column(Modifier.padding(top = 8.dp)) {
            HeaderText(Res.string.preview)

            if (textPreview != null) {
                Card(Modifier.fillMaxWidth().padding(top = 2.dp).padding(horizontal = 1.dp), backgroundColor = Colors.Zinc100) {
                    Row(Modifier.padding(4.dp)) {
                        Text(textPreview, fontFamily = FontFamily.Monospace, fontSize = 12.sp, softWrap = false)
                    }
                }
            }

            if (imagePreview != null) {
                Image(imagePreview, "Preview of image file", Modifier.padding(top = 2.dp).padding(horizontal = 1.dp))
            }
        }
    }


    LaunchedEffect(file) {
        coroutineScope.launch(Dispatchers.IoOrDefault) {
            preview.value = previewService.getFilePreview(file, fileMetadata)
        }
    }

}