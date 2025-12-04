package net.dankito.datafinder.filter

data class FilterTerm(
    val category: FilterCategory,
    val operator: FilterOperator,
    val values: FilterValues,
    val categoryString: String,
    val matchedString: String,
) {
    override fun toString() = "$categoryString$operator${values.valuesAsString.joinToString(",")}"
}