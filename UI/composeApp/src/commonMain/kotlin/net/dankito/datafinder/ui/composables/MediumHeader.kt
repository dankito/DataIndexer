package net.dankito.datafinder.ui.composables

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun MediumHeader(header: StringResource, modifier: Modifier = Modifier) {
    MediumHeader(stringResource(header), modifier)
}

@Composable
fun MediumHeader(header: String, modifier: Modifier = Modifier) {
    Text(header, modifier, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
}