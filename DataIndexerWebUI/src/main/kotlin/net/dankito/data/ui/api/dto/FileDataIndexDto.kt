package net.dankito.data.ui.api.dto

data class FileDataIndexDto(
    val name: String,
    val path: String,
    val excludeDirectories: Set<String> = emptySet(),
)