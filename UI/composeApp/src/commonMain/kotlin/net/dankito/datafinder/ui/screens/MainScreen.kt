package net.dankito.datafinder.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import net.dankito.datafinder.ui.composables.search.IndexedItemDetailsPanel
import net.dankito.datafinder.ui.config.Colors
import net.dankito.datafinder.ui.service.DI

@Composable
fun MainScreen() {

    val selectedItem = DI.uiState.selectedItem.collectAsState().value

    val isKeyboardVisible = false // TODO

    Scaffold(
        containerColor = Colors.MainBackgroundColor
    ) { scaffoldPadding ->

        Row(Modifier.fillMaxSize().paddingForKeyboardState(isKeyboardVisible, scaffoldPadding).padding(10.dp)) {
            Column(Modifier.width(300.dp)) {
                DataIndicesPanel(DI.uiState)
            }

            Column(Modifier.fillMaxSize().weight(1f).padding(start = 12.dp)) {
                SearchPanel()
            }

            if (selectedItem != null) {
                Column(Modifier.width(350.dp).padding(start = 12.dp)) {
                    IndexedItemDetailsPanel(selectedItem)
                }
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