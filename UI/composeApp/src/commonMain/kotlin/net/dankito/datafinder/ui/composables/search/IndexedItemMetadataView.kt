package net.dankito.datafinder.ui.composables.search

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import net.dankito.datafinder.composeapp.generated.resources.*
import net.dankito.datafinder.file.FileTypeCategory
import net.dankito.datafinder.index.IndexedItem
import net.dankito.datafinder.ui.composables.LabelledValue
import net.dankito.datafinder.ui.composables.MediumHeader
import net.dankito.datafinder.ui.service.DI
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private val service = DI.service

@Composable
fun IndexedItemMetadataView(item: IndexedItem) {

    val file = item.file

    if (file != null || item.isAnyMetadataNonNull) {
        IndexedItemDetailsSections {
            if (file != null) {
                LabelledValue(Res.string.file_category, stringResource(resourceForEnum(file.category)))
            }

            item.fileMetadata?.let { metadata ->
                LabelledValue(Res.string.mime_type, metadata.mimeType)
                LabelledValue(Res.string.charset, metadata.charset)
                LabelledValue(Res.string.language_iso_code, metadata.languageIsoCode)

                if (metadata.isEncrypted) {
                    LabelledValue(Res.string.is_encrypted, stringResource(Res.string.yes))
                }
            }

            item.documentMetadata?.let { docMeta ->
                FileSpecificMetadataView(Res.string.file_type_category_document,
                    Res.string.author to docMeta.author,
                    Res.string.title to docMeta.title,
                    Res.string.subject to docMeta.subject,
                    Res.string.description to docMeta.description,
                    Res.string.keywords to docMeta.keywords.filterNot { it.isBlank() }.takeUnless { it.isEmpty() }?.joinToString(", "),
                    if (docMeta.slideCount != null) Res.string.count_slides to docMeta.slideCount?.toString() else  Res.string.count_pages to docMeta.pageCount?.toString(),
                    Res.string.count_characters to docMeta.characterCount?.toString(),
                )
            }

            item.imageMetadata?.let { imageMeta ->
                FileSpecificMetadataView(Res.string.file_type_category_image,
                    Res.string.width to imageMeta.width?.toString(),
                    Res.string.height to imageMeta.height?.toString(),
                )
            }

            item.audioMetadata?.let { audioMeta ->
                FileSpecificMetadataView(Res.string.file_type_category_audio,
                    Res.string.duration to service.formatDuration(audioMeta.durationSeconds),
                    Res.string.artist to audioMeta.artist,
                    Res.string.title to audioMeta.title,
                    Res.string.album to audioMeta.album,
                )
            }

            item.videoMetadata?.let { videoMeta ->
                FileSpecificMetadataView(Res.string.file_type_category_video,
                    Res.string.duration to service.formatDuration(videoMeta.durationSeconds),
                    Res.string.width to videoMeta.imageWidth?.toString(),
                    Res.string.height to videoMeta.imageHeight?.toString(),
                )
            }
        }
    }
}

@Composable
private fun FileSpecificMetadataView(fileType: StringResource, vararg metadata: Pair<StringResource, String?>) {
    MediumHeader(fileType, Modifier.padding(top = 8.dp, bottom = 2.dp))

    metadata.forEach { (name, value) ->
        LabelledValue(name, value)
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