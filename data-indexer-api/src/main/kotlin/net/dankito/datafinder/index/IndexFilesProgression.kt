package net.dankito.datafinder.index

import net.dankito.datafinder.filesystem.FileInfo
import java.nio.file.Path
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.atomic.AtomicBoolean

open class IndexFilesProgression(
    protected val onProgress: ((IndexFilesProgression) -> Unit)? = null,
) {
    
    protected val discoveredFiles = CopyOnWriteArrayList<FileInfo>()
    
    open fun getCountDiscoveredFiles(): Int = discoveredFiles.size

    open fun getDiscoveredFiles(): List<FileInfo> = discoveredFiles
    
    open fun addDiscoveredFile(file: FileInfo) {
        discoveredFiles.add(file)
        callProcessProgressed()
    }

    protected val haveAllFilesBeenTraversed: AtomicBoolean = AtomicBoolean(false)
    
    open fun haveAllFilesBeenTraversed(): Boolean = haveAllFilesBeenTraversed.get()
    
    open fun setAllFilesHaveBeenTraversedNow() {
        haveAllFilesBeenTraversed.set(true)
        callProcessProgressed()
    }


    protected val ignoredDirectories = CopyOnWriteArrayList<Path>()

    open fun getCountIgnoredDirectories(): Int = ignoredDirectories.size

    open fun getIgnoredDirectories(): List<Path> = ignoredDirectories.toList()

    open fun addIgnoredDirectory(directory: Path) {
        ignoredDirectories.add(directory)
        callProcessProgressed()
    }

    protected val ignoredFiles = CopyOnWriteArrayList<FileInfo>()

    open fun getCountIgnoredFiles(): Int = ignoredFiles.size

    open fun getIgnoredFiles(): List<FileInfo> = ignoredFiles.toList()

    open fun addIgnoredFile(path: FileInfo) {
        ignoredFiles.add(path)
        callProcessProgressed()
    }

    
    protected val indexedFiles = CopyOnWriteArrayList<FileInfo>()
    
    open fun getCountIndexedFiles(): Int = indexedFiles.size
    
    open fun addIndexedFile(file: FileInfo) {
        indexedFiles.add(file)
        callProcessProgressed()
    }


    protected val indexingFinished: AtomicBoolean = AtomicBoolean(false)
    
    open fun isIndexingFinished(): Boolean = indexingFinished.get()
    
    open fun setAllFilesIndexed() {
        indexingFinished.set(true)
        callProcessProgressed()
    }


    protected open fun callProcessProgressed() {
        onProgress?.invoke(this)
    }

}
