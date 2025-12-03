package net.dankito.datafinder.ui.composables

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import net.dankito.datafinder.composeapp.generated.resources.Res
import net.dankito.datafinder.composeapp.generated.resources.collapse
import net.dankito.datafinder.composeapp.generated.resources.expand
import net.dankito.datafinder.ui.config.Colors
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun CollapsiblePanel(title: StringResource, modifier: Modifier = Modifier.fillMaxWidth(), defaultExpandedState: Boolean = false, content: @Composable () -> Unit) {
    CollapsiblePanel(stringResource(title), modifier, defaultExpandedState, content)
}

@Composable
fun CollapsiblePanel(title: String, modifier: Modifier = Modifier.fillMaxWidth(), defaultExpandedState: Boolean = false, content: @Composable () -> Unit) {

    var expanded by remember { mutableStateOf(defaultExpandedState) }

    Column(modifier) {
        Row(Modifier.fillMaxWidth().clickable { expanded = !expanded },
            verticalAlignment = Alignment.CenterVertically) {
            Icon(if (expanded) Icons.Default.Remove else Icons.Default.Add,
                stringResource(if (expanded) Res.string.collapse else Res.string.expand), tint = Colors.BodyTextColor)

            Text(title, Modifier.padding(start = 6.dp), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        }

        if (expanded) {
            Box(modifier = Modifier.fillMaxSize().padding(top = 6.dp).padding(start = 6.dp)) {
                content()
            }
        }
    }
}