package net.dankito.datafinder.ui.composables

import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import net.dankito.datafinder.ui.config.Colors
import net.dankito.datafinder.ui.config.Style

@Composable
fun ItemDivider(color: Color = Colors.ItemDividerColor, thickness: Dp = Style.DividerThickness, modifier: Modifier = Modifier) {
    HorizontalDivider(color = color, thickness = thickness, modifier = modifier)
}