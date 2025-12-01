package net.dankito.datafinder.ui.api.dto

data class FileDataIndexDto(
    val name: String,
    val path: String,
    val excludeDirectories: Set<String> = emptySet(),
)