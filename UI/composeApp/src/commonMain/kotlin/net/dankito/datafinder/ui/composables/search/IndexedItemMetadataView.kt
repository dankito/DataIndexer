package net.dankito.datafinder.ui.composables.search

import androidx.compose.runtime.Composable
import net.dankito.datafinder.composeapp.generated.resources.*
import net.dankito.datafinder.file.FileTypeCategory
import net.dankito.datafinder.index.IndexedItem
import net.dankito.datafinder.ui.composables.LabelledValue
import org.jetbrains.compose.resources.stringResource

@Composable
fun IndexedItemMetadataView(item: IndexedItem) {

    val file = item.file
    val metadata = item.fileMetadata

    if (file != null || metadata != null) {
        IndexedItemDetailsSections {
            if (file != null) {
                LabelledValue(Res.string.file_category, stringResource(resourceForEnum(file.category)))
            }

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