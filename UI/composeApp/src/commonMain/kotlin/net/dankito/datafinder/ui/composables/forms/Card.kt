package net.dankito.datafinder.ui.composables.forms

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun Card(modifier: Modifier = Modifier, cornerSize: Dp = 12.dp, shadowElevation: Dp = 2.dp, backgroundColor: Color = MaterialTheme.colorScheme.surface, content: @Composable () -> Unit) {
    Card(
        modifier,
        shape = RoundedCornerShape(cornerSize), // Rounded corners
        elevation = CardDefaults.cardElevation(shadowElevation), // Shadow elevation
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
    ) {
        content()
    }
}