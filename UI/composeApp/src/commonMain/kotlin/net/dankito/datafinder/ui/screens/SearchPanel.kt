package net.dankito.datafinder.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.launch
import net.dankito.datafinder.composeapp.generated.resources.Res
import net.dankito.datafinder.composeapp.generated.resources.search
import net.dankito.datafinder.index.IndexedItem
import net.dankito.datafinder.platform.IoOrDefault
import net.dankito.datafinder.ui.composables.ComposableOfMaxWidth
import net.dankito.datafinder.ui.composables.ListView
import net.dankito.datafinder.ui.composables.forms.Card
import net.dankito.datafinder.ui.composables.forms.OutlinedTextField
import net.dankito.datafinder.ui.composables.search.IndexSearchResultListItem
import net.dankito.datafinder.ui.service.DI
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import kotlin.time.Duration.Companion.milliseconds

@OptIn(FlowPreview::class)
@Composable
@Preview
fun SearchPanel() {
    
    var searchTerm by remember { mutableStateOf("") }

    var searchResult by remember { mutableStateOf(emptyList<IndexedItem>()) }

    val selectedItemIndex by DI.uiState.selectedItemIndex.collectAsState()

    val listState = rememberLazyListState()

    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(selectedItemIndex) {
        val index = selectedItemIndex
        if (index != null && index >= 0) {
            val visibleItems = listState.layoutInfo.visibleItemsInfo
            val firstVisible = visibleItems.firstOrNull()?.index ?: 0
            val lastVisible = visibleItems.lastOrNull()?.index ?: 0

            if (index < firstVisible) {
                // Item is above viewport -> scroll up to it
                listState.animateScrollToItem(index)
            } else if (index > lastVisible) {
                // Item is below viewport -> scroll down to it
                listState.animateScrollToItem(index)
            }
            // If it's already visible, do nothing
        }
    }


    fun setSelectedItem(itemIndex: Int) {
        DI.uiState.setSelectedItem(searchResult[itemIndex], itemIndex)
    }

    fun handleKeyEvent(event: KeyEvent): Boolean =
        if (event.type == KeyEventType.KeyDown) {
            when (event.key) {
                Key.DirectionUp -> {
                    setSelectedItem(((selectedItemIndex ?: 0) - 1).coerceAtLeast(0))
                    true
                }
                Key.DirectionDown -> {
                    setSelectedItem(((selectedItemIndex ?: 0) + 1).coerceAtMost(searchResult.lastIndex))
                    true
                }
                else -> false
            }
        } else {
            false
        }

    LaunchedEffect(Unit) {
        snapshotFlow { searchTerm }
            .debounce(300.milliseconds)
            .collectLatest {
                coroutineScope.launch(Dispatchers.IoOrDefault) {
                    searchResult = DI.service.search(searchTerm)
                }
            }
    }


    ComposableOfMaxWidth {
        Column(Modifier.fillMaxSize()) {
            Card {
                Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(Res.string.search), Modifier.padding(end = 6.dp))

                    OutlinedTextField(searchTerm, { searchTerm = it }, Modifier.fillMaxWidth().height(64.dp), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Search))
                }
            }

            Spacer(Modifier.height(12.dp))

            Card(Modifier.onKeyEvent { handleKeyEvent(it) }) {
                ListView(searchResult, { it.indexId + "_" + it.idInIndex }, true, true, listState) { index, item ->
                    IndexSearchResultListItem(item, index)
                }
            }
        }
    }
}