package net.dankito.datafinder.filesystem

import assertk.assertThat
import assertk.assertions.containsExactlyInAnyOrder
import assertk.assertions.hasSize
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isNotEmpty
import net.codinux.log.logger
import net.dankito.datafinder.filesystem.filter.FileFilter
import net.dankito.datafinder.index.FileDataIndex
import net.dankito.datafinder.test.TestConstants
import org.junit.AfterClass
import org.junit.BeforeClass
import java.nio.file.Files
import kotlin.io.path.ExperimentalPathApi
import kotlin.io.path.Path
import kotlin.io.path.absolutePathString
import kotlin.io.path.createDirectories
import kotlin.io.path.createFile
import kotlin.io.path.deleteRecursively
import kotlin.io.path.pathString
import kotlin.io.path.relativeTo
import kotlin.io.path.writeText
import kotlin.test.Test

class JavaNioFilesystemWalkerTest {

    companion object {
        private val TempFolder = Files.createTempDirectory("JavaNioFilesystemWalkerTest")
        private val ExcludeDirectoriesTestFolder = TempFolder.resolve("ExcludeDirectoriesTestFolder").also { it.createDirectories() }

        @BeforeClass
        @JvmStatic
        fun setUpTestFolders() {
            val gitDir = ExcludeDirectoriesTestFolder.resolve(".git").also { it.createDirectories() }
            val nodeModulesDir = ExcludeDirectoriesTestFolder.resolve("node_modules").also { it.createDirectories() }
            (1..20).forEach { index ->
                gitDir.resolve("filtered_out_$index.tmp").writeText(index.toString().padStart(2, '0'))
                nodeModulesDir.resolve("filtered_out_$index.tmp").writeText(index.toString().padStart(2, '0'))
            }

            ExcludeDirectoriesTestFolder.resolve("settings.gradle.kts").createFile()
            ExcludeDirectoriesTestFolder.resolve("build.gradle.kts").createFile()

            val sourceFolder = ExcludeDirectoriesTestFolder.resolve("src/main/kotlin").also { it.createDirectories() }
            sourceFolder.resolve("Main.kt").createFile()
        }

        @AfterClass
        @JvmStatic
        @OptIn(ExperimentalPathApi::class)
        fun tearDownTestFolders() {
            TempFolder.deleteRecursively()
        }
    }


    private val underTest = JavaNioFilesystemWalker()

    private val log by logger()


    @Test
    fun walk() {
        underTest.walk(TestConstants.IndexBasePath.absolutePathString()) { file ->
            log.info(file.toString())
        }
    }

    @Test
    fun excludeDirectories() {
        val retrievedFiles = mutableListOf<FileInfo>()

        underTest.walk(ExcludeDirectoriesTestFolder.absolutePathString(), setOf(".git", "node_modules")) { file ->
            retrievedFiles.add(file)
        }

        assertThat(retrievedFiles).hasSize(3)

        val relativePaths = retrievedFiles.map { it.pathRelativeToBaseFolder }
        assertThat(relativePaths).containsExactlyInAnyOrder("settings.gradle.kts", "build.gradle.kts", "src/main/kotlin/Main.kt")
    }


    @Test
    fun maxFolderDepth_0() {
        val excludedFolders = mutableListOf<net.dankito.datafinder.filesystem.Path>()

        underTest.walk(ExcludeDirectoriesTestFolder.absolutePathString(), emptySet(), 0, { excludedFolders.add(it) }) { }

        assertThat(excludedFolders).hasSize(3)
        assertThat(excludedFolders.map { Path(it).relativeTo(ExcludeDirectoriesTestFolder).pathString })
            .containsExactlyInAnyOrder(".git", "node_modules", "src")
    }

    @Test
    fun maxFolderDepth_1() {
        val excludedFolders = mutableListOf<net.dankito.datafinder.filesystem.Path>()

        underTest.walk(ExcludeDirectoriesTestFolder.absolutePathString(), emptySet(), 1, { excludedFolders.add(it) }) { }

        assertThat(excludedFolders).hasSize(1)
        assertThat(excludedFolders.map { Path(it).relativeTo(ExcludeDirectoriesTestFolder).pathString })
            .containsExactlyInAnyOrder("src/main")
    }

    @Test
    fun maxFolderDepth_2() {
        val excludedFolders = mutableListOf<net.dankito.datafinder.filesystem.Path>()

        underTest.walk(ExcludeDirectoriesTestFolder.absolutePathString(), emptySet(), 2, { excludedFolders.add(it) }) { }

        assertThat(excludedFolders).hasSize(1)
        assertThat(excludedFolders.map { Path(it).relativeTo(ExcludeDirectoriesTestFolder).pathString })
            .containsExactlyInAnyOrder("src/main/kotlin")
    }


    @Test
    fun getSubDirectories() {
        val subDirectories = underTest.getSubDirectories(TestConstants.IndexBasePath.absolutePathString())

        assertThat(subDirectories).isNotEmpty()
    }


    @Test
    fun getFileIndexStats() {
        val stats = underTest.getFileIndexStats(FileDataIndex("", ExcludeDirectoriesTestFolder.absolutePathString(),
            FileFilter(excludeDirectories = setOf("node_modules"))))

        assertThat(stats.files).hasSize(2)
        assertThat(stats.files.map { it.filename }).containsExactlyInAnyOrder("settings.gradle.kts", "build.gradle.kts")

        assertThat(stats.subFolders).hasSize(2)
        assertThat(stats.subFolders.map { it.pathRelativeToBaseFolder }).containsExactlyInAnyOrder(".git", "src")
        assertThat(stats.subFolders.first { it.pathRelativeToBaseFolder == ".git" }.files).hasSize(20)
        assertThat(stats.excludedDirectories).containsExactlyInAnyOrder("node_modules")

        val srcFolder = stats.subFolders.first { it.pathRelativeToBaseFolder == "src" }
        assertThat(srcFolder.files).isEmpty()
        assertThat(srcFolder.subFolders).hasSize(1)
        assertThat(srcFolder.subFolders.map { it.pathRelativeToBaseFolder }).containsExactlyInAnyOrder("src/main")

        val srcMainFolder = srcFolder.subFolders.first { it.pathRelativeToBaseFolder == "src/main" }
        assertThat(srcMainFolder.files).isEmpty()
        assertThat(srcMainFolder.subFolders).hasSize(1)
        assertThat(srcMainFolder.subFolders.map { it.pathRelativeToBaseFolder }).containsExactlyInAnyOrder("src/main/kotlin")

        val srcMainKotlinFolder = srcMainFolder.subFolders.first { it.pathRelativeToBaseFolder == "src/main/kotlin" }
        assertThat(srcMainKotlinFolder.files).hasSize(1)
        assertThat(srcMainKotlinFolder.subFolders).isEmpty()
        assertThat(srcMainKotlinFolder.files.map { it.filename }).containsExactlyInAnyOrder("Main.kt")


        // file stats
        assertThat(stats.filesStats.filesByExtension.entries).hasSize(3)
        assertThat(stats.filesStats.filesByExtension.keys).containsExactlyInAnyOrder("kt", "kts", "tmp")
        assertThat(stats.filesStats.filesByExtension["kt"]!!.files).hasSize(1)
        assertThat(stats.filesStats.filesByExtension["kts"]!!.files).hasSize(2)
        assertThat(stats.filesStats.filesByExtension["tmp"]!!.files).hasSize(20)
        assertThat(stats.filesStats.filesByExtension["tmp"]!!.size).isEqualTo(40)
    }

}