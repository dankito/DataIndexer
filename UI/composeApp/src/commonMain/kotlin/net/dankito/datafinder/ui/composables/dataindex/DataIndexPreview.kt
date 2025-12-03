package net.dankito.datafinder.ui.composables.dataindex

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import net.dankito.datafinder.index.FileDataIndex
import net.dankito.datafinder.ui.composables.HeaderText
import net.dankito.datafinder.ui.composables.VerticalScrollbar
import net.dankito.datafinder.ui.service.DI

@Composable
fun DataIndexPreview(index: FileDataIndex) {

    val indexStats = remember(index) { DI.service.getFileIndexStats(index) }

    val scrollState = rememberLazyListState()


    Column(Modifier.fillMaxSize().padding(8.dp)) {
        HeaderText("Preview")

        Box(Modifier.padding(top = 6.dp).fillMaxSize()) {
            LazyColumn(Modifier, scrollState) {
                items(indexStats.filesStats.filesByExtension.entries.sortedByDescending { it.value.size }) { fileStats ->
                    key(fileStats.key) {
                        DataIndexFileStatsListItem(fileStats.key, fileStats.value)
                    }
                }
            }

            VerticalScrollbar(scrollState, Modifier.align(Alignment.CenterEnd).fillMaxHeight())
        }
    }
}