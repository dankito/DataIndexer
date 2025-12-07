package net.dankito.datafinder.ui.composables.dataindex

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import net.dankito.datafinder.index.FileDataIndex

class AddDataIndexViewModel : ViewModel() {

    private val _name = MutableStateFlow("")

    val name = _name.asStateFlow()

    fun updateName(name: String) {
        _name.value = name
    }


    private val _folder = MutableStateFlow("")

    val folder = _folder.asStateFlow()

    fun updateFolder(folder: String) {
        _folder.value = folder
    }


    val isValid = combine(_name, _folder) { name, folder ->
        name.isNotBlank() && folder.isNotBlank()
    }.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        false
    )

    val dataIndex = combine(_name, _folder) {
        createDataIndex()
    }.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        createDataIndex()
    )


    private fun createDataIndex() = FileDataIndex(name.value, folder.value)

}