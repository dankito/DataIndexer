package net.dankito.datafinder.ui.state

import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import net.dankito.datafinder.index.DataIndex

class UiState(persistedIndices: List<DataIndex>) : ViewModel() {

    val screenSize = MutableStateFlow(ScreenSizeInfo(0.dp, 0.dp)) // TODO

    val uiType = MutableStateFlow(UiType.Expanded) // TODO

    val isCompactScreen: Boolean
        get() = uiType.value.isCompactScreen

    val isKeyboardVisible = MutableStateFlow(false) // TODO


    val indices = MutableStateFlow<List<DataIndex>>(persistedIndices)

    val showAddDataIndexDialog = MutableStateFlow(false)

}