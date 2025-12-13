package net.dankito.datafinder.process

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

    override fun toString() =
        if (successful) "Success:\n$commandOutput"
        else "Error $exitCode: ${errorOutput ?: executionError}"
}