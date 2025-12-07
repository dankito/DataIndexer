package net.dankito.datafinder.ui.composables.dataindex

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import net.dankito.datafinder.ui.composables.forms.Card

@Composable
fun AddDataIndexDialogContent(viewModel: AddDataIndexViewModel) {

    val dataIndex by viewModel.dataIndex.collectAsState()


    Column {
        Card(Modifier) {
            FileDataIndexConfigurationPanel(viewModel)
        }

        Spacer(Modifier.height(12.dp))

        Card(Modifier) {
            DataIndexPreview(dataIndex)
        }
    }
}