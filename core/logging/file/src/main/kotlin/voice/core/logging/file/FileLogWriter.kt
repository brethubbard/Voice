package voice.core.logging.file

import java.io.File
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.concurrent.Executor
import java.util.concurrent.Executors
import voice.core.logging.api.LogWriter
import voice.core.logging.api.Logger

internal class FileLogWriter(
  private val directory: File,
  private val maxFileBytes: Long = 2 * 1024 * 1024,
  private val executor: Executor = Executors.newSingleThreadExecutor(),
) : LogWriter {

  private val current = directory.resolve("app.log")
  private val previous = directory.resolve("app.1.log")

  override fun log(
    severity: Logger.Severity,
    message: String?,
    throwable: Throwable?,
  ) {
    val time = LocalDateTime.now()
    val thread = Thread.currentThread().name
    executor.execute {
      val text =
        listOfNotNull(message?.ifEmpty { null }, throwable?.stackTraceToString())
          .joinToString(separator = "\n")
      write("${formatter.format(time)} ${severity.name.first()} [$thread] $text\n")
    }
  }

  private fun write(line: String) {
    try {
      directory.mkdirs()
      if (current.length() > maxFileBytes) {
        previous.delete()
        current.renameTo(previous)
      }
      current.appendText(line)
    } catch (_: Exception) {
      // logging must never crash the app
    }
  }
}

private val formatter = DateTimeFormatter.ofPattern("MM-dd HH:mm:ss.SSS")
