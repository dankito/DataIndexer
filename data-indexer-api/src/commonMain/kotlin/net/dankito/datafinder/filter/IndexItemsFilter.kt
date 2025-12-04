package net.dankito.datafinder.filter

data class IndexItemsFilter(
    val query: String,

    val filters: List<FilterTerm>,

    // erroneous input
    val unknownFilterCategories: List<FilterTerm> = emptyList(),
    val erroneousValues: List<FilterTerm> = emptyList(),
)