package net.dankito.datafinder.filter

data class FilterValues(
    val valuesAsString: Set<String>,
    val erroneousValues: List<String> = emptyList(),
    val valuesAsEnum: Set<Any> = emptySet(),
    val valuesAsLong: Set<Long> = emptySet(),
    val valuesAsInt: Set<Int> = emptySet(),
)