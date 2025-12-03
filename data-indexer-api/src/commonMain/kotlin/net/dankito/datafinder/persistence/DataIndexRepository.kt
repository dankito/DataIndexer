package net.dankito.datafinder.persistence

import net.codinux.log.logger
import net.dankito.datafinder.index.DataIndex
import net.dankito.datafinder.serialization.Serializer

open class DataIndexRepository(
    protected val store: DataStore,
    protected val serializer: Serializer,
) {

    companion object {
        private const val DataIndicesStorageKey = "DataIndices.json"
    }


    protected var dataIndices: MutableList<DataIndex> = mutableListOf()

    protected val log by logger()

    init {
        try {
            fetchAllFromStorage()?.let {
                dataIndices = it.toMutableList()
            }
        } catch (e: Throwable) {
            log.error(e) { "Could not load DataIndices from data store $store" }
        }
    }


    open fun getAll(): List<DataIndex> = dataIndices.toList()

    open fun add(index: DataIndex) {
        dataIndices.add(index)

        save(dataIndices)
    }

    open fun delete(index: DataIndex) {
        dataIndices.remove(index)

        save(dataIndices)
    }


    protected open fun save(indices: List<DataIndex>) {
        store.store(DataIndicesStorageKey, serializer.serialize(indices))
    }

    protected open fun fetchAllFromStorage(): List<DataIndex>? =
        store.get(DataIndicesStorageKey)?.let {
            @Suppress("UNCHECKED_CAST")
            serializer.deserialize(it, List::class, DataIndex::class) as List<DataIndex>
        }

}