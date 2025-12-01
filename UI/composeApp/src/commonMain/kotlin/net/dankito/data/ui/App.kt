package net.dankito.data.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.ui.tooling.preview.Preview

import net.dankito.data.composeapp.generated.resources.Res
import net.dankito.data.composeapp.generated.resources.compose_multiplatform
import net.dankito.data.ui.config.Colors


private val typography = Typography(
    bodyMedium = TextStyle(fontSize = 14.sp, color = Colors.BodyTextColor)
)

@Composable
@Preview
fun App() {

    val colors = MaterialTheme.colorScheme.copy(primary = Colors.Primary, primaryContainer = Colors.PrimaryDark, onPrimary = Color.White,
        secondary = Colors.Accent, secondaryContainer = Colors.Accent, onSecondary = Color.White)

    MaterialTheme(colors, typography = typography) {
        var showContent by remember { mutableStateOf(false) }
        Column(
            modifier = Modifier
                .background(Colors.MainBackgroundColor)
                .safeContentPadding()
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Button(onClick = { showContent = !showContent }) {
                Text("Click me!")
            }
            AnimatedVisibility(showContent) {
                val greeting = remember { Greeting().greet() }
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Image(painterResource(Res.drawable.compose_multiplatform), null)
                    Text("Compose: $greeting")
                }
            }
        }
    }
}