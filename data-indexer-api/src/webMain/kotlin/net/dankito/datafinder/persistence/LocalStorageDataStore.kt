package net.dankito.datafinder.persistence

import kotlinx.browser.localStorage

class LocalStorageDataStore : DataStore {

    override fun store(key: String, value: String) {
        localStorage.setItem(key, value)
    }

    override fun get(key: String): String? =
        localStorage.getItem(key)

}