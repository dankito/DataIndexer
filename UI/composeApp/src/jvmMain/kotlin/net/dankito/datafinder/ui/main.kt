package net.dankito.datafinder.ui

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import net.dankito.datafinder.composeapp.generated.resources.Res
import net.dankito.datafinder.composeapp.generated.resources.app_name
import org.jetbrains.compose.resources.stringResource

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = stringResource(Res.string.app_name)
    ) {
        App()
    }
}