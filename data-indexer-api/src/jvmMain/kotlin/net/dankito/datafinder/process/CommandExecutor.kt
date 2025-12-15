package net.dankito.datafinder.process

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import net.codinux.log.logger
import java.io.BufferedReader

open class CommandExecutor {

    companion object {
        val Default = CommandExecutor()
    }

    protected val log by logger()


    open fun executeCommand(vararg command: String, maxChars: Int? = null, timeoutMillis: Long = 5_000) = runBlocking {
        executeCommandAsync(*command, maxChars = maxChars, timeoutMillis = timeoutMillis)
    }

    open suspend fun executeCommandAsync(vararg command: String, maxChars: Int? = null, timeoutMillis: Long = 30 * 1_000): ProcessResult = coroutineScope {
        val process = ProcessBuilder(*command)
            .start()

        try {
            val stdoutJob = async(Dispatchers.IO) {
                process.inputStream.bufferedReader().use { reader ->
                    if (maxChars == null || maxChars < 0 || maxChars == Int.MAX_VALUE) {
                        reader.readLines()
                    } else {
                        readWithLimit(reader, maxChars)
                    }
                }
            }

            val stderrJob = async(Dispatchers.IO) {
                process.errorStream.bufferedReader().use { it.readLines() }
            }

            withTimeout(timeoutMillis) {
                val exitCode = process.waitFor()
                val stdout = stdoutJob.await()
                val stderr = stderrJob.await()

                if (exitCode == 0) {
                    ProcessResult.successful(exitCode, stdout.joinToString(System.lineSeparator()))
                } else {
                    ProcessResult.errorOutput(exitCode, stderr.joinToString(System.lineSeparator()))
                }
            }
        } catch (e: Throwable) {
            log.error(e) { "Executing process failed: ${command.joinToString(" ")}" }

            if (e is TimeoutCancellationException) {
                process.destroyForcibly()
            }

            ProcessResult.executionError(e)
        }
    }


    protected open fun readWithLimit(reader: BufferedReader, maxChars: Int): List<String> {
        val lines = mutableListOf<String>()
        var countCharsRead = 0

        while (countCharsRead < maxChars) {
            val line = reader.readLine()
            if (line == null) {
                break
            }

            countCharsRead += line.length

            if (countCharsRead <= maxChars) {
                lines.add(line)
            } else {
                val remaining = maxChars - countCharsRead
                lines.add(line.take(remaining))

                reader.skip(Long.MAX_VALUE) // read to the end of the stream, otherwise process would block
            }
        }

        return lines
    }

}