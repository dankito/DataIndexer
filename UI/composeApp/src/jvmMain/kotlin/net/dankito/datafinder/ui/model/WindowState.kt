package net.dankito.datafinder.ui.model

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastRoundToInt
import androidx.compose.ui.window.WindowPosition

data class WindowState(
    val width: Int,
    val height: Int,

    val positionX: Int? = null,
    val positionY: Int? = null,

    val isMinimized: Boolean = false,
) {
    companion object {
        fun from(state: androidx.compose.ui.window.WindowState) =
            WindowState(state.size.width.value.fastRoundToInt(), state.size.height.value.fastRoundToInt(),
                state.position.x.value.fastRoundToInt(), state.position.y.value.fastRoundToInt(), state.isMinimized)
    }


    fun toSize(): DpSize = DpSize(width.dp, height.dp)

    fun toPosition(): WindowPosition? =
        if (positionX != null && positionY != null) {
            WindowPosition(positionX.dp, positionY.dp)
        } else {
            null
        }

    override fun toString() = "($positionX, $positionY) - $width x $height"
}