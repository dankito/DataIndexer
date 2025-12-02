package net.dankito.datafinder.ui

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import net.dankito.datafinder.composeapp.generated.resources.Res
import net.dankito.datafinder.composeapp.generated.resources.app_name
import net.dankito.datafinder.ui.dataaccess.WindowStateRepository
import net.dankito.datafinder.ui.model.WindowState
import net.dankito.datafinder.ui.platform.PlatformDependencies
import net.dankito.datafinder.ui.service.DI
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Duration.Companion.milliseconds

@OptIn(FlowPreview::class)
fun main() = application {
    val repository = WindowStateRepository(PlatformDependencies.applicationDataDirectory, DI.serializer)
    val persistedWindowState = repository.load() ?: WindowState(800, 600)

    val windowState = rememberWindowState(size = persistedWindowState.toSize(),
        position = persistedWindowState.toPosition() ?: WindowPosition(Alignment.Center))

    Window(
        onCloseRequest = ::exitApplication,
        title = stringResource(Res.string.app_name),
        state = windowState,
    ) {
        App()
    }


    LaunchedEffect(Unit) {
        snapshotFlow { windowState.size to windowState.position }
            .debounce(500.milliseconds)
            .collectLatest {
                repository.save(WindowState.from(windowState))
            }
    }
}