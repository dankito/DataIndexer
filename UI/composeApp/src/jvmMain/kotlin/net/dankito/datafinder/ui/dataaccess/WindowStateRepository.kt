package net.dankito.datafinder.ui.dataaccess

import net.codinux.log.logger
import net.dankito.datafinder.serialization.Serializer
import net.dankito.datafinder.ui.model.WindowState
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.exists
import kotlin.io.path.readText
import kotlin.io.path.writeText

class WindowStateRepository(
    applicationDataDirectory: Path,
    private val serializer: Serializer,
) {
    private val jsonDataDirectory = applicationDataDirectory.resolve("data").also { it.createDirectories() }

    private val persistedWindowStateFile = jsonDataDirectory.resolve("WindowState.json")

    private val log by logger()


    fun load(): WindowState? = try {
        if (persistedWindowStateFile.exists()) {
            serializer.deserialize(persistedWindowStateFile.readText(), WindowState::class)
        } else {
            null
        }
    } catch (e: Throwable) {
        log.error(e) { "Could not load persisted WindowState from '$persistedWindowStateFile'" }
        null
    }

    fun save(windowState: WindowState): Boolean = try {
        persistedWindowStateFile.writeText(serializer.serialize(windowState))
        true
    } catch (e: Throwable) {
        log.error(e) { "Could not persist WindowState to file '$persistedWindowStateFile'" }
        false
    }

}