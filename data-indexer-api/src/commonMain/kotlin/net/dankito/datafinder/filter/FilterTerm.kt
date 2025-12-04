package net.dankito.datafinder.filter

data class FilterTerm(
    val category: FilterCategory,
    val operator: FilterOperator,
    val values: Set<String>,
    val categoryString: String,
    val matchedString: String,
) {
    override fun toString() = "$categoryString$operator${values.joinToString(",")}"
}