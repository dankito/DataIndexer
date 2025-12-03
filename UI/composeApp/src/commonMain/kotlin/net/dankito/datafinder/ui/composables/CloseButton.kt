package net.dankito.datafinder.ui.composables

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import net.dankito.datafinder.composeapp.generated.resources.*
import net.dankito.datafinder.ui.config.Style
import org.jetbrains.compose.resources.StringResource

@Composable
fun CloseButton(contentDescription: StringResource = Res.string.close_dialog_content_description, color: Color = Style.DialogTitleTextColor, size: Dp = 32.dp, onClick: () -> Unit) {
    IconButton(Icons.Filled.Close, contentDescription, color, size, onClick)
}