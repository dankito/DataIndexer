package net.dankito.datafinder.ui.composables.dataindex

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import net.dankito.datafinder.index.DataIndex
import net.dankito.datafinder.index.FileDataIndex
import net.dankito.datafinder.ui.composables.forms.Card
import net.dankito.datafinder.ui.config.Colors
import net.dankito.datafinder.ui.config.Style

@Composable
fun DataIndexListItem(index: DataIndex) {

    Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Column(Modifier.fillMaxWidth().background(Colors.ListItemOnWhiteBackground).padding(horizontal = 6.dp, vertical = 6.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(index.name, color = Style.ListItemHeaderTextColor, fontSize = Style.ListItemFontSize,
                    fontWeight = Style.ListItemHeaderWeight, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }

            Row(Modifier.fillMaxWidth().height(24.dp), verticalAlignment = Alignment.CenterVertically) {
                if (index is FileDataIndex) {
                    Text(index.baseFolder, fontSize = Style.ListItemFontSize, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }

}