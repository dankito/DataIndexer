package net.dankito.datafinder.ui.state

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import net.dankito.datafinder.index.DataIndex

class UiState(persistedIndices: List<DataIndex>) : ViewModel() {

    val indices = MutableStateFlow<List<DataIndex>>(persistedIndices)

}