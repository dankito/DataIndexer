package net.dankito.datafinder.index

import net.dankito.datetime.Instant

open class DataIndex(
    val type: IndexType,
    var name: String,
    /**
     * So that name can be changed but we still have a fixed value that we can use for the DB.
     */
    val id: String = name,
    val created: Instant = Instant.now(),
) {
    override fun toString() = name
}