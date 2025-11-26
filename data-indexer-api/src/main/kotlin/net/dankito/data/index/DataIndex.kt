package net.dankito.data.index

open class DataIndex(
    var name: String,
    /**
     * So that name can be changed but we still have a fixed value that we can use for the DB.
     */
    val id: String = name,
) {
    override fun toString() = name
}