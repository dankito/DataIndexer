package net.dankito.datafinder.ui.composables.dataindex

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import net.dankito.datafinder.filesystem.filter.FileFilter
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


    private val _excludeDirectories = MutableStateFlow("")

    val excludeDirectories = _excludeDirectories.asStateFlow()

    fun updateExcludeDirectories(excludeDirectories: String) {
        _excludeDirectories.value = excludeDirectories
    }


    private val _areFileExtensionsIncluded = MutableStateFlow(false)

    val areFileExtensionsIncluded = _areFileExtensionsIncluded.asStateFlow()

    fun updateAreFileExtensionsIncluded(extensionsAreIncluded: Boolean) {
        _areFileExtensionsIncluded.value = extensionsAreIncluded
    }


    private val _includedOrExcludeExtensions = MutableStateFlow("")

    val includedOrExcludeExtensions = _includedOrExcludeExtensions.asStateFlow()

    fun updateIncludedOrExcludeExtensions(includedOrExcludeExtensions: String) {
        _includedOrExcludeExtensions.value = includedOrExcludeExtensions
    }


    val isValid = combine(_name, _folder) { name, folder ->
        name.isNotBlank() && folder.isNotBlank()
    }.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        false
    )

    val dataIndex = combine(_name, _folder, _excludeDirectories, _areFileExtensionsIncluded, _includedOrExcludeExtensions) {
        createDataIndex()
    }.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        createDataIndex()
    )


    private fun createDataIndex() = FileDataIndex(name.value, folder.value, createFileFilter())

    private fun createFileFilter(): FileFilter =
        if (excludeDirectories.value.isBlank() && includedOrExcludeExtensions.value.isBlank()) {
            FileFilter.Empty
        } else {
            val fileExtensions = includedOrExcludeExtensions.value.split(',').map { it.trim().lowercase() }
                .filterNot { it.isBlank() }.map { if (it.first() == '.') it.substringAfter('.') else it }.toSet()

            FileFilter(
                includeExtensions = if (areFileExtensionsIncluded.value) fileExtensions else emptySet(),
                excludeExtensions = if (areFileExtensionsIncluded.value) emptySet() else fileExtensions,
                excludeDirectories = excludeDirectories.value.split(',').map { it.trim().lowercase() }.filterNot { it.isBlank() }.toSet(),
            )
        }

}