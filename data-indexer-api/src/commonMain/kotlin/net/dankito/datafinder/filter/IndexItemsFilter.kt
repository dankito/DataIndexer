package net.dankito.datafinder.filter

data class IndexItemsFilter(
    val query: String,

    val indexNameEquals: Set<String> = emptySet(),
    val indexNameNotEquals: Set<String> = emptySet(),

    val fileExtensionEquals: Set<String> = emptySet(),
    val fileExtensionNotEquals: Set<String> = emptySet(),

    val contentExtractionStateEquals: Set<String> = emptySet(),
    val contentExtractionStateNotEquals: Set<String> = emptySet(),

    val unknownFilterCategories: List<FilterTerm> = emptyList(),
)