package net.dankito.data.filesystem

import net.codinux.log.logger
import net.dankito.data.test.TestConstants
import kotlin.test.Test

class JavaNioFilesystemWalkerTest {

    private val underTest = JavaNioFilesystemWalker()

    private val log by logger()


    @Test
    fun walk() {
        underTest.walk(TestConstants.IndexBasePath) { file ->
            log.info(file.toString())
        }
    }

}