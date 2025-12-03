package net.dankito.datafinder.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import net.dankito.datafinder.composeapp.generated.resources.Res
import net.dankito.datafinder.composeapp.generated.resources.indices
import net.dankito.datafinder.ui.composables.dataindex.DataIndicesList
import net.dankito.datafinder.ui.composables.forms.Card
import net.dankito.datafinder.ui.service.DI
import org.jetbrains.compose.resources.stringResource

@Composable
fun DataIndicesPanel() {

    val indices = DI.uiState.indices.collectAsState().value


    Card(Modifier.fillMaxHeight().fillMaxWidth()) {
        Column(Modifier.fillMaxSize().padding(8.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(Res.string.indices), style = MaterialTheme.typography.titleMedium)
            }

            Row(Modifier.padding(top = 6.dp)) {
                DataIndicesList(indices)
            }
        }
    }

}