package net.dankito.datafinder.file.metadata

data class ImageMetadata(
    val height: Int? = null,
    val width: Int? = null,
    val colorType: ColorType? = null,
    val make: String? = null,
    val model: String? = null,
)