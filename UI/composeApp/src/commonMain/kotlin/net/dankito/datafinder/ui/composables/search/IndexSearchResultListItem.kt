package net.dankito.datafinder.ui.composables.search

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import net.dankito.datafinder.index.IndexedItem
import net.dankito.datafinder.ui.config.Style
import net.dankito.datafinder.ui.platform.UiPlatform
import net.dankito.datafinder.ui.service.DI

private val service = DI.service

@Composable
fun IndexSearchResultListItem(item: IndexedItem) {

    Column(Modifier.fillMaxWidth().combinedClickable(onDoubleClick = { UiPlatform.openFileInSystemDefaultViewer(item) }) { DI.uiState.selectedItem.value = item }.padding(horizontal = 6.dp, vertical = 6.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(item.file?.filename ?: "", color = Style.ListItemHeaderTextColor, fontSize = Style.ListItemFontSize,
                fontWeight = Style.ListItemHeaderWeight, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }

        Spacer(Modifier.height(6.dp))

        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(service.getIndexForItem(item).name, Modifier.padding(end = 4.dp), color = Style.ListItemHeaderTextColor, fontSize = Style.ListItemFontSize,
                fontWeight = Style.ListItemHeaderWeight, maxLines = 1, overflow = TextOverflow.Ellipsis)

            Text(item.file?.pathRelativeToBaseFolder ?: "", fontSize = Style.ListItemFontSize, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }

}