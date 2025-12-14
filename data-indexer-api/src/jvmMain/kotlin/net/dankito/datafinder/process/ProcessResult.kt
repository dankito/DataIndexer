package net.dankito.datafinder.process

import net.codinux.log.stacktrace.SerializableThrowable

data class ProcessResult(
    val successful: Boolean,
    val exitCode: Int?,
    val executionError: Throwable?,
    /**
     * Text printed to StdErr.
     */
    val errorOutput: String?,
    /**
     * Text printed to StdOut.
     */
    val commandOutput: String?,
) {
    companion object {
        fun successful(exitCode: Int, commandOutput: String) = ProcessResult(true, exitCode, null, null, commandOutput)

        fun executionError(executionError: Throwable) = ProcessResult(false, null, executionError, null, null)

        fun errorOutput(exitCode: Int?, errorOutput: String) = ProcessResult(false, exitCode, null, errorOutput, null)
    }


    fun toSerializableThrowable(executedCommand: String): SerializableThrowable? =
        executionError?.let { SerializableThrowable(it) }
            ?: errorOutput?.let { SerializableThrowable("$executedCommand StdErr", it) }

    override fun toString() =
        if (successful) "Success:\n$commandOutput"
        else "Error $exitCode: ${errorOutput ?: executionError}"

}