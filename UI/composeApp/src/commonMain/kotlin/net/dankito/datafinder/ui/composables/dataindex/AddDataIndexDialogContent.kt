package net.dankito.datafinder.ui.composables.dataindex

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.vinceglb.filekit.compose.rememberDirectoryPickerLauncher
import net.dankito.datafinder.composeapp.generated.resources.*
import net.dankito.datafinder.ui.composables.IconButton
import net.dankito.datafinder.ui.composables.forms.Card
import net.dankito.datafinder.ui.composables.forms.OutlinedTextField
import net.dankito.datafinder.ui.config.Colors
import net.dankito.datafinder.ui.extensions.ImeNext
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun AddDataIndexDialogContent(viewModel: AddDataIndexViewModel) {


    Column {
        Card(Modifier) {
            FileDataIndexConfigurationPanel(viewModel)
        }

        Spacer(Modifier.height(12.dp))

        Card(Modifier) {
            DataIndexPreview(viewModel.toDataIndex())
        }
    }
}