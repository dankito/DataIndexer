package net.dankito.datafinder.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import net.dankito.datafinder.composeapp.generated.resources.Res
import net.dankito.datafinder.composeapp.generated.resources.add_data_index_content_description
import net.dankito.datafinder.composeapp.generated.resources.indices
import net.dankito.datafinder.ui.composables.IconButton
import net.dankito.datafinder.ui.composables.ListView
import net.dankito.datafinder.ui.composables.dataindex.DataIndexListItem
import net.dankito.datafinder.ui.composables.forms.Card
import net.dankito.datafinder.ui.dialogs.AddDataIndexDialog
import net.dankito.datafinder.ui.state.UiState
import org.jetbrains.compose.resources.stringResource

@Composable
fun DataIndicesPanel(uiState: UiState) {

    val indices = uiState.indices.collectAsState().value

    val showAddDataIndexDialog by uiState.showAddDataIndexDialog.collectAsState()

    fun showAddDataIndexDialog() {
        uiState.showAddDataIndexDialog.value = true
    }


    Card(Modifier.fillMaxHeight().fillMaxWidth()) {
        Column(Modifier.fillMaxSize().padding(8.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(Res.string.indices), style = MaterialTheme.typography.titleMedium)

                Spacer(Modifier.weight(1f))

                IconButton(Icons.Filled.Add, Res.string.add_data_index_content_description) { showAddDataIndexDialog() }
            }

            Row(Modifier.padding(top = 6.dp)) {
                ListView(indices, { it.id }) { dataIndex ->
                    DataIndexListItem(dataIndex, uiState)
                }
            }
        }
    }


    if (showAddDataIndexDialog) {
        AddDataIndexDialog()
    }

}