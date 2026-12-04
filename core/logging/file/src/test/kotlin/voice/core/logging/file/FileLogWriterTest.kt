package voice.core.logging.file

import java.util.concurrent.Executor
import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import voice.core.logging.api.Logger

class FileLogWriterTest {

  private val directory = createTempDirectory().toFile()
  private val writer =
    FileLogWriter(directory, maxFileBytes = 100, executor = Executor { it.run() })

  @Test
  fun writesSeverityAndMessage() {
    writer.log(Logger.Severity.Warn, "No media session token", null)

    val line = directory.resolve("app.log").readText()
    assertTrue(line.endsWith(" W [${Thread.currentThread().name}] No media session token\n"))
  }

  @Test
  fun keepsOnlyOnePreviousFile() {
    repeat(10) { writer.log(Logger.Severity.Debug, "line $it".padEnd(40, '.'), null) }

    assertEquals(setOf("app.log", "app.1.log"), directory.list()!!.toSet())
    assertTrue(directory.resolve("app.log").readText().contains("line 9"))
    assertTrue(directory.resolve("app.1.log").readText().contains("line 6"))
  }
}
