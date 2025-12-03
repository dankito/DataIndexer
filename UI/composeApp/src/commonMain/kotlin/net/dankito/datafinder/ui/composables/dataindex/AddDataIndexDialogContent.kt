package net.dankito.datafinder.ui.composables.dataindex

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import net.dankito.datafinder.composeapp.generated.resources.*
import net.dankito.datafinder.ui.composables.forms.Card
import net.dankito.datafinder.ui.composables.forms.OutlinedTextField
import net.dankito.datafinder.ui.extensions.ImeNext
import org.jetbrains.compose.resources.StringResource

@Composable
fun AddDataIndexDialogContent(viewModel: AddDataIndexViewModel) {

    val name by viewModel.name.collectAsState()

    val folder by viewModel.folder.collectAsState()


    Column {
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth().padding(4.dp)) {
                Row(Modifier.fillMaxWidth()) {
                    AddDataIndexTextField(name, Res.string.name) { viewModel.updateName(it) }
                }

                Row(Modifier.fillMaxWidth().padding(top = 6.dp)) {
                    AddDataIndexTextField(folder, Res.string.folder) { viewModel.updateFolder(it) }
                }
            }
        }
    }
}


@Composable
fun AddDataIndexTextField(value: String, label: StringResource, modifier: Modifier = Modifier.fillMaxWidth(), onValueChanged: (String) -> Unit) {
    OutlinedTextField(
        value,
        onValueChanged,
        modifier,
        label = label,
        required = true,
        keyboardOptions = KeyboardOptions.ImeNext,
    )
}