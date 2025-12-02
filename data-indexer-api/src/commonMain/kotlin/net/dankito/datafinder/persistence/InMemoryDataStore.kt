package net.dankito.datafinder.persistence

import net.codinux.kotlin.concurrent.collections.ConcurrentMap

class InMemoryDataStore : DataStore {

    private val store = ConcurrentMap<String, String>()


    override fun store(key: String, value: String) {
        store[key] = value
    }

    override fun get(key: String): String? =
        store[key]

}