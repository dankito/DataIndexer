package net.dankito.datafinder.ui.composables.search

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import net.dankito.datafinder.composeapp.generated.resources.*
import net.dankito.datafinder.contenttextractor.file.ContentExtractionState
import net.dankito.datafinder.file.FileTypeCategory
import net.dankito.datafinder.filesystem.Path
import net.dankito.datafinder.filesystem.parent
import net.dankito.datafinder.index.IndexedItem
import net.dankito.datafinder.ui.composables.CloseButton
import net.dankito.datafinder.ui.composables.LabelledValue
import net.dankito.datafinder.ui.composables.forms.Card
import net.dankito.datafinder.ui.service.DI
import org.jetbrains.compose.resources.stringResource

private val service = DI.service

@Composable
fun IndexedItemDetailsPanel(item: IndexedItem) {

    val file = item.file
    val metadata = item.fileMetadata

    Card {
        Column(Modifier.fillMaxSize().padding(8.dp)) {
            Row(Modifier.fillMaxWidth().padding(bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(Res.string.details), style = MaterialTheme.typography.titleMedium)

                Spacer(Modifier.weight(1f))

                CloseButton { DI.uiState.selectedItem.value = null }
            }

            DetailsSections {
                LabelledValue(Res.string.index, service.getIndexForItem(item).name)
            }

            if (file != null) {
                DetailsSections {
                    LabelledValue(Res.string.name, file.filename, overflow = TextOverflow.MiddleEllipsis)
                    LabelledValue(Res.string.folder, (file.pathRelativeToBaseFolder as Path).parent, maxLines = 2, TextOverflow.MiddleEllipsis)
                }
            }

            DetailsSections {
                LabelledValue(Res.string.content, stringResource(resourceForEnum(item.contentExtractionState)))
                item.contentLength?.let { contentLength ->
                    LabelledValue(Res.string.content_length, contentLength.toString())
                }
                item.fileMetadata?.extractionError?.let { error ->
                    LabelledValue(Res.string.content_extraction_error, "${error.type}: ${error.message}")
                }
            }

            if (file != null) {
                DetailsSections {
                    LabelledValue(Res.string.size, service.formatFileSize(file.size))
                    LabelledValue(Res.string.created_at, service.formatDateTime(file.createdAt))
                    LabelledValue(Res.string.last_modified_at, service.formatDateTime(file.lastModifiedAt))
                }
            }

            if (file != null) {
                DetailsSections {
                    LabelledValue(Res.string.file_category, stringResource(resourceForEnum(file.category)))

                    if (metadata != null) {
                        LabelledValue(Res.string.mime_type, metadata.mimeType)
                        LabelledValue(Res.string.charset, metadata.charset)
                        LabelledValue(Res.string.language_iso_code, metadata.languageIsoCode)

                        if (metadata.isEncrypted) {
                            LabelledValue(Res.string.is_encrypted, stringResource(Res.string.yes))
                        }
                    }
                }
            }
        }
    }
}


@Composable
private fun DetailsSections(content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        content()
    }
}

private fun resourceForEnum(state: ContentExtractionState) = when (state) {
    ContentExtractionState.NotTriedToExtractContentYet -> Res.string.content_not_extracted_yet
    ContentExtractionState.ContentExtractionFailed -> Res.string.content_extraction_failed
    ContentExtractionState.ContentPartiallyExtracted -> Res.string.content_partially_extracted
    ContentExtractionState.ContentFullyExtracted -> Res.string.content_fully_extracted
}

private fun resourceForEnum(category: FileTypeCategory) = when (category) {
    FileTypeCategory.Image -> Res.string.file_type_category_image
    FileTypeCategory.Audio -> Res.string.file_type_category_audio
    FileTypeCategory.Video -> Res.string.file_type_category_video
    FileTypeCategory.Document -> Res.string.file_type_category_document
    FileTypeCategory.Office -> Res.string.file_type_category_office
    FileTypeCategory.Ebook -> Res.string.file_type_category_ebook
    FileTypeCategory.Email -> Res.string.file_type_category_email
    FileTypeCategory.Archive -> Res.string.file_type_category_archive
    FileTypeCategory.Textfile -> Res.string.file_type_category_textfile
    FileTypeCategory.Logfile -> Res.string.file_type_category_logfile
    FileTypeCategory.StructuredTextFile -> Res.string.file_type_category_structured_text_file
    FileTypeCategory.SourceCode -> Res.string.file_type_category_sourcecode
    FileTypeCategory.Unknown -> Res.string.file_type_category_unknown
}