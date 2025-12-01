package net.dankito.datafinder.index

import net.codinux.kotlin.concurrent.collections.ConcurrentList
import net.dankito.datafinder.filesystem.FileInfo
import net.dankito.datafinder.filesystem.Path
import kotlin.concurrent.atomics.AtomicBoolean
import kotlin.concurrent.atomics.ExperimentalAtomicApi

@OptIn(ExperimentalAtomicApi::class)
open class IndexFilesProgression(
    protected val onProgress: ((IndexFilesProgression) -> Unit)? = null,
) {
    
    protected val discoveredFiles = ConcurrentList<FileInfo>()
    
    open fun getCountDiscoveredFiles(): Int = discoveredFiles.size

    open fun getDiscoveredFiles(): List<FileInfo> = discoveredFiles
    
    open fun addDiscoveredFile(file: FileInfo) {
        discoveredFiles.add(file)
        callProcessProgressed()
    }

    protected val haveAllFilesBeenTraversed: AtomicBoolean = AtomicBoolean(false)
    
    open fun haveAllFilesBeenTraversed(): Boolean = haveAllFilesBeenTraversed.load()
    
    open fun setAllFilesHaveBeenTraversedNow() {
        haveAllFilesBeenTraversed.store(true)
        callProcessProgressed()
    }


    protected val ignoredDirectories = ConcurrentList<Path>()

    open fun getCountIgnoredDirectories(): Int = ignoredDirectories.size

    open fun getIgnoredDirectories(): List<Path> = ignoredDirectories.toList()

    open fun addIgnoredDirectory(directory: Path) {
        ignoredDirectories.add(directory)
        callProcessProgressed()
    }

    protected val ignoredFiles = ConcurrentList<FileInfo>()

    open fun getCountIgnoredFiles(): Int = ignoredFiles.size

    open fun getIgnoredFiles(): List<FileInfo> = ignoredFiles.toList()

    open fun addIgnoredFile(path: FileInfo) {
        ignoredFiles.add(path)
        callProcessProgressed()
    }

    
    protected val indexedFiles = ConcurrentList<FileInfo>()
    
    open fun getCountIndexedFiles(): Int = indexedFiles.size
    
    open fun addIndexedFile(file: FileInfo) {
        indexedFiles.add(file)
        callProcessProgressed()
    }


    protected val indexingFinished: AtomicBoolean = AtomicBoolean(false)
    
    open fun isIndexingFinished(): Boolean = indexingFinished.load()
    
    open fun setAllFilesIndexed() {
        indexingFinished.store(true)
        callProcessProgressed()
    }


    protected open fun callProcessProgressed() {
        onProgress?.invoke(this)
    }

}
