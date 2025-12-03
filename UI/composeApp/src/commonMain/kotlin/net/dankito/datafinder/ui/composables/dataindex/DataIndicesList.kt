package net.dankito.datafinder.ui.composables.dataindex

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import net.dankito.datafinder.index.DataIndex
import net.dankito.datafinder.index.FileDataIndex
import net.dankito.datafinder.ui.composables.VerticalScrollbar
import net.dankito.datafinder.ui.composables.forms.Card
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun DataIndicesList(indices: List<DataIndex>) {

    val scrollState = rememberLazyListState()


    Box(Modifier.fillMaxSize()) {
        LazyColumn(Modifier, scrollState) {
            itemsIndexed(indices) { index, dataIndex ->
                key(dataIndex.id) {
                    DataIndexListItem(dataIndex)
                }
            }
        }

        VerticalScrollbar(scrollState, Modifier.align(Alignment.CenterEnd).fillMaxHeight())
    }

}


@Preview
@Composable
fun DataIndicesListPreview() {
    val indices = listOf(FileDataIndex("Docs", "~/Documents"), FileDataIndex("Code", "~/dev"))

    Card(Modifier.background(Color.White).padding(8.dp)) {
        DataIndicesList(indices)
    }
}