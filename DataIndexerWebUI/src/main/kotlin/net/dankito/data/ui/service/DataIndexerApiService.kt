package net.dankito.data.ui.service

import jakarta.inject.Singleton
import net.dankito.data.contenttextractor.file.TikaFileContentExtractor
import net.dankito.data.filesystem.JavaNioFilesystemWalker
import net.dankito.data.filesystem.filter.FileFilter
import net.dankito.data.index.FileDataIndex
import net.dankito.data.service.DataIndexerService
import net.dankito.data.ui.api.dto.FileDataIndexDto
import kotlin.io.path.Path

@Singleton
class DataIndexerApiService(
    private val indexerService: DataIndexerService = DataIndexerService(JavaNioFilesystemWalker(), TikaFileContentExtractor()),
) {

    fun indexAsync(dto: FileDataIndexDto) {
        indexerService.indexFiles(FileDataIndex(dto.name, Path(dto.path),
            FileFilter(excludeDirectories = dto.excludeDirectories)))
    }

}