package net.dankito.datafinder.ui.platform

import net.dankito.datafinder.index.IndexedItem

expect object UiPlatform {
    fun openFileInSystemDefaultViewer(item: IndexedItem)
}