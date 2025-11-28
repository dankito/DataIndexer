package net.dankito.data.index

import net.dankito.data.filesystem.FileInfo
import java.nio.file.Path
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.atomic.AtomicBoolean

open class IndexFilesProgression {
    
    protected val discoveredFiles = CopyOnWriteArrayList<FileInfo>()
    
    open fun getCountDiscoveredFiles(): Int = discoveredFiles.size
    
    open fun addDiscoveredFile(file: FileInfo) {
        discoveredFiles.add(file)
    }
    
    protected val haveAllFilesBeenTraversed: AtomicBoolean = AtomicBoolean(false)
    
    open fun haveAllFilesBeenTraversed(): Boolean = haveAllFilesBeenTraversed.get()
    
    open fun setAllFilesHaveBeenTraversedNow() {
        haveAllFilesBeenTraversed.set(true)
    }


    protected val ignoredDirectories = CopyOnWriteArrayList<Path>()

    open fun getCountIgnoredDirectories(): Int = ignoredDirectories.size

    open fun getIgnoredDirectories(): List<Path> = ignoredDirectories.toList()

    open fun addIgnoredDirectory(directory: Path) {
        ignoredDirectories.add(directory)
    }

    protected val ignoredFiles = CopyOnWriteArrayList<FileInfo>()

    open fun getCountIgnoredFiles(): Int = ignoredFiles.size

    open fun getIgnoredFiles(): List<FileInfo> = ignoredFiles.toList()

    open fun addIgnoredFile(path: FileInfo) {
        ignoredFiles.add(path)
    }

    
    protected val indexedFiles = CopyOnWriteArrayList<FileInfo>()
    
    open fun getCountIndexedFiles(): Int = indexedFiles.size
    
    open fun addIndexedFile(file: FileInfo) {
        indexedFiles.add(file)
    }


    protected val indexingFinished: AtomicBoolean = AtomicBoolean(false)
    
    open fun isIndexingFinished(): Boolean = indexingFinished.get()
    
    open fun setAllFilesIndexed() {
        indexingFinished.set(true)
    }

}
