package net.dankito.datafinder.process

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout

class CommandExecutor {

    companion object {
        val Default = CommandExecutor()
    }


    fun executeCommand(vararg command: String, timeoutMillis: Long = 5_000) = runBlocking {
        executeCommandAsync(*command, timeoutMillis = timeoutMillis)
    }

    suspend fun executeCommandAsync(vararg command: String, timeoutMillis: Long = 30 * 1_000): ProcessResult = coroutineScope {
        val process = ProcessBuilder(*command)
            .start()

        try {
            val stdoutJob = async(Dispatchers.IO) {
                process.inputStream.bufferedReader().use { it.readLines() }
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
            if (e is TimeoutCancellationException) {
                process.destroyForcibly()
            }

            ProcessResult.executionError(e)
        }
    }

}