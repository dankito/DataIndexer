package net.dankito.datafinder.ui.composables.dataindex

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import net.dankito.datafinder.composeapp.generated.resources.Res
import net.dankito.datafinder.composeapp.generated.resources.files
import net.dankito.datafinder.index.FileDataIndex
import net.dankito.datafinder.index.statistics.FileIndexStats
import net.dankito.datafinder.platform.IoOrDefault
import net.dankito.datafinder.ui.composables.CollapsiblePanel
import net.dankito.datafinder.ui.composables.HeaderText
import net.dankito.datafinder.ui.composables.ListView
import net.dankito.datafinder.ui.service.DI

@Composable
fun DataIndexPreview(index: FileDataIndex) {

    val indexStats by produceState<FileIndexStats?>(initialValue = null, key1 = index) {
        value = null
        if (index.baseFolder.isNotBlank()) { // do not calculate IndexState when no folder is selected yet
            // calculate IndexStats asynchronously to not block on indices with many files
            value = withContext(Dispatchers.IoOrDefault) {
                DI.service.getFileIndexStats(index)
            }
        }
    }

    val filesStats = indexStats?.filesStats


    Column(Modifier.fillMaxSize().padding(12.dp)) {
        HeaderText("Preview")

        CollapsiblePanel(Res.string.files, Modifier.fillMaxWidth().padding(top = 12.dp), true) {
            if (filesStats != null) {
                ListView(filesStats.filesByExtension.entries.sortedByDescending { it.value.size }, { it.key ?: "" }) { _, fileStats ->
                    DataIndexFileStatsListItem(fileStats.key, fileStats.value)
                }
            }
        }
    }
}