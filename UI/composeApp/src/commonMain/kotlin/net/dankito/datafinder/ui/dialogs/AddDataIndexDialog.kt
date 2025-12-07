package net.dankito.datafinder.ui.dialogs

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import net.dankito.datafinder.composeapp.generated.resources.*
import net.dankito.datafinder.platform.IoOrDefault
import net.dankito.datafinder.ui.composables.dataindex.AddDataIndexDialogContent
import net.dankito.datafinder.ui.composables.dataindex.AddDataIndexViewModel
import net.dankito.datafinder.ui.service.DI
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

@Preview
@Composable
fun AddDataIndexDialog() {

    val viewModel: AddDataIndexViewModel = viewModel()

    val validDataEntered = viewModel.isValid.collectAsState().value

    var isAddingDataIndex by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()


    fun dismiss() {
        DI.uiState.showAddDataIndexDialog.value = false
    }

    fun addDataIndex() {
        isAddingDataIndex = true

        coroutineScope.launch(Dispatchers.IoOrDefault) {
            DI.service.addIndex(viewModel.dataIndex.value)
            isAddingDataIndex = false

            // reset name (but keep path), so the next time the dialog gets displayed an empty name field gets displayed
            viewModel.updateName("")
        }
    }


    BaseDialog(
        stringResource(Res.string.add_data_index_dialog_title),
        confirmButtonTitle = stringResource(Res.string.add),
        confirmButtonEnabled = validDataEntered,
        showProgressIndicatorOnConfirmButton = isAddingDataIndex,
        onConfirm = { addDataIndex() },
        onDismiss = { dismiss() },
    ) {
        AddDataIndexDialogContent(viewModel)
    }
}