package net.dankito.datafinder.ui.state

import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import net.codinux.kotlin.concurrent.collections.ConcurrentMap
import net.dankito.datafinder.index.DataIndex
import net.dankito.datafinder.index.IndexedItem
import net.dankito.datafinder.ui.model.IndexFilesProgressionModel

class UiState(persistedIndices: List<DataIndex>) : ViewModel() {

    val screenSize = MutableStateFlow(ScreenSizeInfo(0.dp, 0.dp)) // TODO

    val uiType = MutableStateFlow(UiType.Expanded) // TODO

    val isCompactScreen: Boolean
        get() = uiType.value.isCompactScreen

    val isKeyboardVisible = MutableStateFlow(false) // TODO


    val indices = MutableStateFlow<List<DataIndex>>(persistedIndices)

    val indicesById = MutableStateFlow<Map<String, DataIndex>>(persistedIndices.associateBy { it.id })

    val indexingProgression = MutableStateFlow<MutableMap<DataIndex, IndexFilesProgressionModel>>(ConcurrentMap())

    val showAddDataIndexDialog = MutableStateFlow(false)


    val searchResult = MutableStateFlow<List<IndexedItem>>(emptyList())

    val selectedItemIndex = MutableStateFlow<Int?>(null)

    val selectedItem = MutableStateFlow<IndexedItem?>(null)

    fun setSelectedItem(item: IndexedItem, itemIndex: Int) {
        selectedItemIndex.value = itemIndex
        selectedItem.value = item
    }

}