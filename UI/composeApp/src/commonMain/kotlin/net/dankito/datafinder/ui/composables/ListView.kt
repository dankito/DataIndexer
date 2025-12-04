package net.dankito.datafinder.ui.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import net.dankito.datafinder.ui.config.Colors

@Composable
fun <T> ListView(items: List<T>, key: (T) -> Any, showDivider: Boolean = false, zebraStripes: Boolean = false, itemContent: @Composable (T) -> Unit) {

    val scrollState = rememberLazyListState()


    Box(Modifier.fillMaxSize()) {
        LazyColumn(Modifier, scrollState) {
            itemsIndexed(items) { index, item ->
                key(key(item)) {
                    if (zebraStripes && index % 2 == 1) {
                        Row(Modifier.background(Colors.ZebraStripesColor)) {
                            itemContent(item)
                        }
                    } else {
                        itemContent(item)
                    }

                    if (showDivider && index < items.size - 1) {
                        ItemDivider()
                    }
                }
            }
        }

        VerticalScrollbar(scrollState, Modifier.align(Alignment.CenterEnd).fillMaxHeight())
    }
}