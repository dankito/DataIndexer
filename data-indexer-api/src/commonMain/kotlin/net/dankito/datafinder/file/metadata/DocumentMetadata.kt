package net.dankito.datafinder.file.metadata

import net.dankito.datetime.Instant

data class DocumentMetadata(
    /**
     * Document's title.
     */
    val title: String? = null,

    val author: String? = null,

    /**
     * Main topic of the document. More generic than the title
     */
    val subject: String? = null,

    /**
     * Summary explaining what the document contains.
     */
    val description: String? = null,

    val keywords: Set<String> = emptySet(),

    val pageCount: Int? = null,
    val slideCount: Int? = null,
    val characterCount: Int? = null,

    val createdAt: Instant? = null,
    val modifiedAt: Instant? = null,
)