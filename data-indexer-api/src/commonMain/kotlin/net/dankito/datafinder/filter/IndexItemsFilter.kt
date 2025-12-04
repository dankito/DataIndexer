package net.dankito.datafinder.filter

data class IndexItemsFilter(
    val query: String,

    // Index
    val indexNameEquals: Set<String> = emptySet(),
    val indexNameNotEquals: Set<String> = emptySet(),

    val indexTypeEquals: Set<String> = emptySet(),
    val indexTypeNotEquals: Set<String> = emptySet(),


    // File
    val fileExtensionEquals: Set<String> = emptySet(),
    val fileExtensionNotEquals: Set<String> = emptySet(),


    // Content
    val contentExtractionStateEquals: Set<String> = emptySet(),
    val contentExtractionStateNotEquals: Set<String> = emptySet(),


    // Metadata
    val fileTypeCategoryEquals: Set<String> = emptySet(),
    val fileTypeCategoryNotEquals: Set<String> = emptySet(),


    // erroneous input
    val unknownFilterCategories: List<FilterTerm> = emptyList(),
    val erroneousValues: List<FilterTerm> = emptyList(),
)