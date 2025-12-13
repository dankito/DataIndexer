package net.dankito.datafinder.process

class CommandExecutor {

    companion object {
        val Default = CommandExecutor()
    }


    fun executeCommand(vararg command: String): ProcessResult = try {
        val process = ProcessBuilder(*command)
            .start()

        val stderr = process.errorStream.bufferedReader().readText()
        val stdout = process.inputStream.bufferedReader().readText()
        val exitCode = process.waitFor()

        if (exitCode == 0) {
            ProcessResult.successful(exitCode, stdout)
        } else {
            ProcessResult.errorOutput(exitCode, stderr)
        }
    } catch (e: Throwable) {
        ProcessResult.executionError(e)
    }

}