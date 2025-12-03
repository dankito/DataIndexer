package net.dankito.datafinder.ui.composables

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import net.dankito.datafinder.ui.config.Colors
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun IconButton(icon: ImageVector, contentDescription: StringResource, color: Color = Colors.HighlightedTextColor, size: Dp = 28.dp, onClick: () -> Unit) {
    IconButton(icon, stringResource(contentDescription), color, size, onClick)
}

@Composable
fun IconButton(icon: ImageVector, contentDescription: String, color: Color = Colors.HighlightedTextColor, size: Dp = 28.dp, onClick: () -> Unit) {
    TextButton(onClick, colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent), contentPadding = PaddingValues(0.dp), modifier = Modifier.size(size)) {
        Icon(icon, contentDescription, Modifier.size(size), tint = color)
    }
}