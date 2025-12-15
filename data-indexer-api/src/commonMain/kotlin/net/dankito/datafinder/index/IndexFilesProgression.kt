package net.dankito.datafinder.index

import net.codinux.kotlin.concurrent.collections.ConcurrentList
import net.codinux.util.stopwatch.Duration
import net.codinux.util.stopwatch.Stopwatch
import net.dankito.datafinder.contenttextractor.file.ContentExtractionState
import net.dankito.datafinder.contenttextractor.file.FileContentExtractionResult
import net.dankito.datafinder.filesystem.FileInfo
import net.dankito.datafinder.filesystem.Path
import kotlin.concurrent.atomics.AtomicBoolean
import kotlin.concurrent.atomics.AtomicInt
import kotlin.concurrent.atomics.AtomicLong
import kotlin.concurrent.atomics.AtomicReference
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.concurrent.atomics.minusAssign
import kotlin.math.floor
import kotlin.time.Duration.Companion.nanoseconds

@OptIn(ExperimentalAtomicApi::class)
open class IndexFilesProgression(
    protected val onProgress: ((IndexFilesProgression) -> Unit)? = null,
) {

    protected val stopwatch = Stopwatch()

    protected var indexingDuration: Duration? = null

    
    protected val discoveredFiles = ConcurrentList<FileInfo>()
    
    open fun getCountDiscoveredFiles(): Int = discoveredFiles.size

    open fun getDiscoveredFiles(): List<FileInfo> = discoveredFiles
    
    open fun addDiscoveredFile(file: FileInfo) {
        discoveredFiles.add(file)
        filesToIndexSize.addAndFetch(file.size)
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

    open fun addIgnoredFile(file: FileInfo) {
        ignoredFiles.add(file)
        filesToIndexSize.minusAssign(file.size)
        callProcessProgressed()
    }


    open fun getCountFilesToIndex(): Int = getCountDiscoveredFiles() - getCountIgnoredFiles()

    protected val filesToIndexSize = AtomicLong(0)

    open fun getFilesToIndexSize(): Long = filesToIndexSize.load()

    
    protected val indexedFiles = ConcurrentList<FileInfo>()
    
    open fun getCountIndexedFiles(): Int = indexedFiles.size

    open fun getIndexedFiles(): List<FileInfo> = indexedFiles.toList()

    protected val indexedFilesSize = AtomicLong(0)

    open fun getIndexedFilesSize(): Long = indexedFilesSize.load()

    protected val countFilesContentExtractionFailed = AtomicInt(0)

    open fun countFilesContentExtractionFailed(): Int = countFilesContentExtractionFailed.load()

    protected val countEncryptedFiles = AtomicInt(0)

    open fun countEncryptedFiles(): Int = countEncryptedFiles.load()
    
    open fun addIndexedFile(file: FileInfo, extractionResult: FileContentExtractionResult?) {
        indexedFiles.add(file)
        indexedFilesSize.addAndFetch(file.size)

        if (extractionResult?.contentExtractionState != ContentExtractionState.ContentPartiallyExtracted
            && extractionResult?.contentExtractionState != ContentExtractionState.ContentFullyExtracted) {
            countFilesContentExtractionFailed.addAndFetch(1)
        }
        if (extractionResult?.fileMetadata?.isEncrypted == true) {
            countEncryptedFiles.addAndFetch(1)
        }

        callProcessProgressed()
    }


    protected val indexingFinished: AtomicBoolean = AtomicBoolean(false)
    
    open fun isIndexingFinished(): Boolean = indexingFinished.load()
    
    open fun setAllFilesIndexed() {
        indexingFinished.store(true)
        indexingDuration = stopwatch.stop()
        callProcessProgressed()
    }


    protected val lastProgress = AtomicInt(0)

    protected val progress = AtomicReference(0f)

    protected val hasProgressChanged = AtomicBoolean(false)

    open fun progress(): Float = progress.load()

    open fun hasProgressChanged(): Boolean = hasProgressChanged.load()

    open fun getIndexingDuration(): kotlin.time.Duration =
        (indexingDuration ?: stopwatch.elapsed).inWholeNanoseconds.nanoseconds


    protected open fun callProcessProgressed() {
        val progress = getCountIndexedFiles() * 100f / getCountFilesToIndex()
        val progressInt = floor(progress).toInt() * 100
        if (progressInt != lastProgress.load()) {
            this.progress.store(floor(progress * 100) / 100f)
            lastProgress.store(progressInt)
            hasProgressChanged.store(true)
        } else {
            hasProgressChanged.store(false)
        }

        onProgress?.invoke(this)
    }

}
