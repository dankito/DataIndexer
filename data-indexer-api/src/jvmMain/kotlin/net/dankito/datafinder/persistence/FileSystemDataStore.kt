package net.dankito.datafinder.persistence

import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.exists
import kotlin.io.path.readText
import kotlin.io.path.writeText

open class FileSystemDataStore(protected val storageDirectory: Path) : DataStore {

    init {
        storageDirectory.createDirectories()
    }


    override fun store(key: String, value: String) {
        getFileForKey(key).writeText(value)
    }

    override fun get(key: String): String? {
        val file = getFileForKey(key)

        return if (file.exists()) file.readText()
                else null
    }


    protected open fun getFileForKey(key: String): Path = storageDirectory.resolve(key)

}