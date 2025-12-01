package net.dankito.datafinder.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp
import net.codinux.log.LogLevel
import net.codinux.log.LoggerFactory
import net.dankito.datafinder.ui.config.Colors
import net.dankito.datafinder.ui.screens.MainScreen
import org.jetbrains.compose.ui.tooling.preview.Preview


private val typography = Typography(
    bodyMedium = TextStyle(fontSize = 14.sp, color = Colors.BodyTextColor)
)

@Composable
@Preview
fun App() {
    LoggerFactory.config.defaultLoggerName = "net.dankito.datafinder"
    LoggerFactory.debugConfig.useCallerMethodIfLoggerNameNotSet = true
    // disable PdfBox's "WARN  Using fallback font xyz for abc" messages
    LoggerFactory.getLogger("org.apache.pdfbox.pdmodel.font.PDTrueTypeFont").level = LogLevel.Error

    val colors = MaterialTheme.colorScheme.copy(primary = Colors.Primary, primaryContainer = Colors.PrimaryDark, onPrimary = Color.White,
        secondary = Colors.Accent, secondaryContainer = Colors.Accent, onSecondary = Color.White, surface = Color.White)

    MaterialTheme(colors, typography = typography) {
        MainScreen()
    }
}