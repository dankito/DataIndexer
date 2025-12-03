package net.dankito.datafinder.ui.composables.dataindex

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import net.dankito.datafinder.composeapp.generated.resources.*
import net.dankito.datafinder.index.statistics.FileStats
import net.dankito.datafinder.ui.service.DI
import org.jetbrains.compose.resources.stringResource

private val service = DI.service

@Composable
fun DataIndexFileStatsListItem(fileExtension: String?, fileStats: FileStats) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(fileExtension ?: "", fontWeight = FontWeight.SemiBold)

        Spacer(Modifier.weight(1f))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
            Text(service.formatFileSize(fileStats.size), textAlign = TextAlign.End)

            Text(stringResource(Res.string.count_files, fileStats.files.size),
                Modifier.padding(start = 4.dp).width(90.dp), textAlign = TextAlign.End, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}