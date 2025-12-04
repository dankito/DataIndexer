package net.dankito.datafinder.filter

enum class FilterOperator(val operator: String) {
    Equals("="),

    NotEquals("!="),

    LowerThan("<"),

    GreaterThan(">"),
}