package net.dankito.datafinder.ui.composables.dataindex

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import net.dankito.datafinder.composeapp.generated.resources.*
import net.dankito.datafinder.index.FileDataIndex
import net.dankito.datafinder.ui.composables.CollapsiblePanel
import net.dankito.datafinder.ui.composables.HeaderText
import net.dankito.datafinder.ui.composables.ListView
import net.dankito.datafinder.ui.service.DI

@Composable
fun DataIndexPreview(index: FileDataIndex) {

    val indexStats = remember(index) { DI.service.getFileIndexStats(index) }


    Column(Modifier.fillMaxSize().padding(12.dp)) {
        HeaderText("Preview")

        CollapsiblePanel(Res.string.files, Modifier.fillMaxWidth().padding(top = 12.dp), true) {
            ListView(indexStats.filesStats.filesByExtension.entries.sortedByDescending { it.value.size }, { it.key ?: "" }) { _, fileStats ->
                DataIndexFileStatsListItem(fileStats.key, fileStats.value)
            }
        }
    }
}