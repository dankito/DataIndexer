package net.dankito.datafinder.ui.composables.dataindex

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import net.dankito.datafinder.composeapp.generated.resources.*
import net.dankito.datafinder.index.DataIndex
import net.dankito.datafinder.index.FileDataIndex
import net.dankito.datafinder.platform.IoOrDefault
import net.dankito.datafinder.ui.composables.IconButton
import net.dankito.datafinder.ui.composables.LabelledValue
import net.dankito.datafinder.ui.composables.forms.Card
import net.dankito.datafinder.ui.config.Colors
import net.dankito.datafinder.ui.config.Style
import net.dankito.datafinder.ui.service.DI
import net.dankito.datafinder.ui.state.UiState

private val service = DI.service

@Composable
fun DataIndexListItem(index: DataIndex, uiState: UiState) {

    val progression = uiState.indexingProgression.collectAsState().value[index]

    val coroutineScope = rememberCoroutineScope()

    fun deleteIndex() {
        coroutineScope.launch(Dispatchers.IoOrDefault) {
            // TODO: show a confirm dialog first
            service.deleteIndex(index)
        }
    }


    Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Column(Modifier.fillMaxWidth().background(Colors.ListItemOnWhiteBackground).padding(horizontal = 6.dp, vertical = 6.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text(index.name, color = Style.ListItemHeaderTextColor, fontSize = Style.ListItemFontSize,
                    fontWeight = Style.ListItemHeaderWeight, maxLines = 1, overflow = TextOverflow.Ellipsis)

                IconButton(Icons.Outlined.Delete, "Delete index", Colors.DestructiveColor) {
                    deleteIndex()
                }
            }

            Row(Modifier.fillMaxWidth().height(24.dp), verticalAlignment = Alignment.CenterVertically) {
                if (index is FileDataIndex) {
                    Text(index.baseFolder, fontSize = Style.ListItemFontSize, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }

            if (progression != null) {
                Column(Modifier.padding(top = 6.dp).fillMaxWidth()) {
                    LabelledValue(Res.string.discovered_files, progression.countDiscoveredFiles.toString())

                    if (index is FileDataIndex && (index.filter.excludeExtensions.isNotEmpty() || index.filter.includeExtensions.isNotEmpty())) {
                        LabelledValue(Res.string.ignored_files, progression.countIgnoredFiles.toString())

                        LabelledValue(Res.string.files_to_index, progression.countFilesToIndex.toString())
                    }

                    LabelledValue(Res.string.indexed_files, progression.countIndexedFiles.toString())

                    LabelledValue(Res.string.indexed_files_size, "${service.formatFileSize(progression.indexedFilesSize)} / ${service.formatFileSize(progression.filesToIndexSize)}")

                    LabelledValue(Res.string.progress, service.formatPercentage(progression.progressPercent))

                    LabelledValue(Res.string.files_content_extraction_failed, progression.countFilesContentExtractionFailed.toString())

                    LabelledValue(Res.string.encrypted_files, progression.countEncryptedFiles.toString())

                    LabelledValue(Res.string.indexing_duration, service.formatDuration(progression.indexingDuration))
                }
            }
        }
    }

}