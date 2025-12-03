package net.dankito.datafinder.ui.composables

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun LabelledValue(label: StringResource, value: String?, maxLines: Int = 1, overflow: TextOverflow = TextOverflow.Ellipsis) {
    LabelledValue(stringResource(label), value, maxLines, overflow)
}

@Composable
fun LabelledValue(label: String, value: String?, maxLines: Int = 1, overflow: TextOverflow = TextOverflow.Ellipsis) {

    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.padding(end = 4.dp), fontWeight = FontWeight.SemiBold, maxLines = maxLines, overflow = overflow)

        Spacer(Modifier.weight(1f))

        Text(value ?: "", textAlign = TextAlign.End, maxLines = maxLines, overflow = overflow)
    }
}