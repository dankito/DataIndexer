package net.dankito.datafinder.ui.composables.search

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import net.dankito.datafinder.filesystem.FileInfo
import net.dankito.datafinder.ui.composables.ItemDivider
import net.dankito.datafinder.ui.composables.VerticalScrollbar

@Composable
fun IndexSearchResultList(searchResult: List<FileInfo>) {

    val scrollState = rememberLazyListState()


    Box(Modifier.fillMaxSize()) {
        LazyColumn(Modifier, scrollState) {
            itemsIndexed(searchResult) { index, item ->
                key(item.absolutePath) {
                    IndexSearchResultListItem(item)

                    if (index < searchResult.size - 1) {
                        ItemDivider()
                    }
                }
            }
        }

        VerticalScrollbar(scrollState, Modifier.align(Alignment.CenterEnd).fillMaxHeight())

    }

}