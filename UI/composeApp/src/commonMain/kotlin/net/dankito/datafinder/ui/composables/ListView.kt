package net.dankito.datafinder.ui.composables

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

@Composable
fun <T> ListView(items: List<T>, key: (T) -> Any, showDivider: Boolean = false, itemContent: @Composable (T) -> Unit) {

    val scrollState = rememberLazyListState()


    Box(Modifier.fillMaxSize()) {
        LazyColumn(Modifier, scrollState) {
            itemsIndexed(items) { index, item ->
                key(key(item)) {
                    itemContent(item)

                    if (showDivider && index < items.size - 1) {
                        ItemDivider()
                    }
                }
            }
        }

        VerticalScrollbar(scrollState, Modifier.align(Alignment.CenterEnd).fillMaxHeight())
    }
}