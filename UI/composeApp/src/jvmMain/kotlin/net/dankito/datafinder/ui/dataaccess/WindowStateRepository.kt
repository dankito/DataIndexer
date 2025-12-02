package net.dankito.datafinder.ui.dataaccess

import net.codinux.log.logger
import net.dankito.datafinder.persistence.DataStore
import net.dankito.datafinder.serialization.Serializer
import net.dankito.datafinder.ui.model.WindowState

class WindowStateRepository(
    private val dataStore: DataStore,
    private val serializer: Serializer,
) {
    companion object {
        const val WindowStateKey = "WindowState.json"
    }

    private val log by logger()


    fun load(): WindowState? = try {
        dataStore.get(WindowStateKey)?.let { json ->
            serializer.deserialize(json, WindowState::class)
        }
    } catch (e: Throwable) {
        log.error(e) { "Could not load persisted WindowState" }
        null
    }

    fun save(windowState: WindowState): Boolean = try {
        dataStore.store(WindowStateKey, serializer.serialize(windowState))
        true
    } catch (e: Throwable) {
        log.error(e) { "Could not persist WindowState to file" }
        false
    }

}