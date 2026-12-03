package io.github.hafzalbz

import java.io.IOException
import java.nio.file.Path

fun decryptPdf(file: Path, password: String): ByteArray {
    require(password.none { it == '\r' || it == '\n' || it == '\u0000' })
    BundledEngine.extract().use { engine ->
        val process = ProcessBuilder(engine.executable.toString(), "--warning-exit-0", "--password-file=-", "--decrypt",
            file.toAbsolutePath().toString(), "-")
            .redirectError(ProcessBuilder.Redirect.DISCARD).start()
        try {
            process.outputStream.use { it.write((password + "\n").toByteArray()) }
            val output = process.inputStream.use { it.readBytes() }
            if (process.waitFor() != 0) throw IOException("Unable to unlock PDF")
            return output
        } finally {
            if (process.isAlive) {
                process.destroyForcibly()
                process.waitFor()
            }
        }
    }
}

object Smoke {
    @JvmStatic fun main(args: Array<String>) {
        System.out.write(decryptPdf(Path.of(args[0]), args[1]))
    }
}
