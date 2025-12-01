package net.dankito.data.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import net.dankito.data.composeapp.generated.resources.Res
import net.dankito.data.composeapp.generated.resources.search
import net.dankito.data.ui.config.Colors
import org.jetbrains.compose.resources.stringResource

@Composable
fun MainScreen() {

    val isKeyboardVisible = false // TODO

    Scaffold(
        containerColor = Colors.MainBackgroundColor
    ) { scaffoldPadding ->

        Column(Modifier.fillMaxSize().paddingForKeyboardState(isKeyboardVisible, scaffoldPadding)) {
            Row(Modifier.fillMaxWidth()) {
                Text(stringResource(Res.string.search))
            }
        }
    }
}

@Composable
private fun Modifier.paddingForKeyboardState(isKeyboardVisible: Boolean, scaffoldPadding: PaddingValues): Modifier =
    if (isKeyboardVisible) {
        this.imePadding()
    }
    else {
        this.padding(scaffoldPadding) // if we want to display BottomToolbar also when keyboard is visible, apply scaffoldPadding in all states (not only when keyboard is hidden)
    }