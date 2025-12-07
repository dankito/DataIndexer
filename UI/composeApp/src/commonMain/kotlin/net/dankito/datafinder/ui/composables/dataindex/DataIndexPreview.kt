package net.dankito.datafinder.ui.composables.dataindex

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import net.dankito.datafinder.composeapp.generated.resources.*
import net.dankito.datafinder.index.FileDataIndex
import net.dankito.datafinder.index.statistics.FileIndexStats
import net.dankito.datafinder.platform.IoOrDefault
import net.dankito.datafinder.ui.composables.CollapsiblePanel
import net.dankito.datafinder.ui.composables.HeaderText
import net.dankito.datafinder.ui.composables.ListView
import net.dankito.datafinder.ui.config.Colors
import net.dankito.datafinder.ui.service.DI
import org.jetbrains.compose.resources.stringResource


private val service = DI.service

@Composable
fun DataIndexPreview(index: FileDataIndex) {

    val isFolderSet = index.baseFolder.isNotBlank()

    val indexStats by produceState<FileIndexStats?>(initialValue = null, key1 = index) {
        value = null
        if (isFolderSet) { // do not calculate IndexState when no folder is selected yet
            // calculate IndexStats asynchronously to not block on indices with many files
            value = withContext(Dispatchers.IoOrDefault) {
                service.getFileIndexStats(index)
            }
        }
    }

    val filesStats = indexStats?.filesStats


    Column(Modifier.fillMaxSize().padding(12.dp)) {
        HeaderText(Res.string.preview)

        CollapsiblePanel(Res.string.files, Modifier.fillMaxWidth().padding(top = 12.dp), true) {
            if (filesStats != null) {
                Column {
                    Row(Modifier.fillMaxWidth().padding(bottom = 6.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(Res.string.count_files, filesStats.filesByExtension.values.sumOf { it.count }), style = MaterialTheme.typography.titleMedium)

                        Text(service.formatFileSize(filesStats.filesByExtension.values.sumOf { it.size }), style = MaterialTheme.typography.titleMedium)
                    }

                    ListView(filesStats.filesByExtension.entries.sortedByDescending { it.value.size }, { it.key ?: "" }) { _, fileStats ->
                        DataIndexFileStatsListItem(fileStats.key, fileStats.value)
                    }
                }
            } else {
                val message = if (isFolderSet) Res.string.calculating else Res.string.select_folder_first
                Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    if (isFolderSet) {
                        CircularProgressIndicator(Modifier.padding(end = 8.dp).size(36.dp), color = Colors.HighlightedTextColor)
                    }

                    Text(stringResource(message), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}