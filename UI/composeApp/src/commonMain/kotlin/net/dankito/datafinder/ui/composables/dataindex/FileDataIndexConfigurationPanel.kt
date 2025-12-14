package net.dankito.datafinder.ui.composables.dataindex

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.vinceglb.filekit.compose.rememberDirectoryPickerLauncher
import net.dankito.datafinder.composeapp.generated.resources.*
import net.dankito.datafinder.ui.composables.IconButton
import net.dankito.datafinder.ui.composables.Select
import net.dankito.datafinder.ui.composables.forms.OutlinedTextField
import net.dankito.datafinder.ui.config.Colors
import net.dankito.datafinder.ui.extensions.ImeNext
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun FileDataIndexConfigurationPanel(viewModel: AddDataIndexViewModel) {

    val name by viewModel.name.collectAsState()

    val folder by viewModel.folder.collectAsState()

    val excludeDirectories by viewModel.excludeDirectories.collectAsState()

    val areFileExtensionsIncluded by viewModel.areFileExtensionsIncluded.collectAsState()

    val includedOrExcludeExtensions by viewModel.includedOrExcludeExtensions.collectAsState()

    val openDirectoryLauncher = rememberDirectoryPickerLauncher(stringResource(Res.string.select_folder_to_index_content_description), folder.takeUnless { it.isBlank() }) { selectedFolder ->
        selectedFolder?.path?.let {
            viewModel.updateFolder(it)

            if (name.isBlank()) {
                viewModel.updateName(it.substringAfterLast('/').substringAfterLast('\\'))
            }
        }
    }


    Column(Modifier.padding(4.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            AddDataIndexTextField(name, Res.string.name) { viewModel.updateName(it) }
        }

        Row(Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            AddDataIndexTextField(folder, Res.string.folder, modifier = Modifier.weight(1f).padding(end = 6.dp)) { viewModel.updateFolder(it) }

            IconButton(Icons.Filled.MoreHoriz, Res.string.select_folder_to_index_content_description, Colors.Zinc500, 36.dp) {
                openDirectoryLauncher.launch()
            }
        }

        Row(Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            AddDataIndexTextField(excludeDirectories, Res.string.exclude_directories, false, Res.string.exclude_directories_placeholder) {
                viewModel.updateExcludeDirectories(it)
            }
        }

        Row(Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Select(null, listOf(true, false), areFileExtensionsIncluded, { viewModel.updateAreFileExtensionsIncluded(it) }, {
                stringResource(if (it) Res.string.select_include_file_extensions else Res.string.select_exclude_file_extensions)
            }, Modifier.padding(end = 6.dp).widthIn(125.dp, 200.dp)) // for English texts 125.dp are sufficient, German texts need 200.dp (actually 225)

            AddDataIndexTextField(includedOrExcludeExtensions,
                if (areFileExtensionsIncluded) Res.string.include_file_extensions else Res.string.exclude_file_extensions, false,
                if (areFileExtensionsIncluded) Res.string.include_file_extensions_placeholder else Res.string.exclude_file_extensions_placeholder,
                Modifier.weight(1f)) {
                viewModel.updateIncludedOrExcludeExtensions(it)
            }
        }
    }
}


@Composable
private fun AddDataIndexTextField(value: String, label: StringResource, required: Boolean = true, placeholder: StringResource? = null,
                                  modifier: Modifier = Modifier.fillMaxWidth(), onValueChanged: (String) -> Unit) {
    OutlinedTextField(
        value,
        onValueChanged,
        modifier,
        label = label,
        placeholder = placeholder?.let { { Text(stringResource(placeholder)) } },
        required = required,
        keyboardOptions = KeyboardOptions.ImeNext,
    )
}