package net.dankito.datafinder.persistence

interface DataStore {

    fun store(key: String, value: String)

    fun get(key: String): String?

}