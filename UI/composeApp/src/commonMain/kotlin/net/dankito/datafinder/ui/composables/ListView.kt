package net.dankito.datafinder.ui.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import net.dankito.datafinder.ui.config.Colors

@Composable
fun <T> ListView(items: List<T>, key: (T) -> Any, showDivider: Boolean = false, zebraStripes: Boolean = false,
                 listState: LazyListState = rememberLazyListState(), itemContent: @Composable (Int, T) -> Unit) {


    Box(Modifier.fillMaxSize()) {
        LazyColumn(Modifier, listState) {
            itemsIndexed(items) { index, item ->
                key(key(item)) {
                    if (zebraStripes && index % 2 == 1) {
                        Row(Modifier.background(Colors.ZebraStripesColor)) {
                            itemContent(index, item)
                        }
                    } else {
                        itemContent(index, item)
                    }

                    if (showDivider && index < items.size - 1) {
                        ItemDivider()
                    }
                }
            }
        }

        VerticalScrollbar(listState, Modifier.align(Alignment.CenterEnd).fillMaxHeight())
    }
}