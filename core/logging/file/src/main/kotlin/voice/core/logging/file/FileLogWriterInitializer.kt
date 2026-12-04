package voice.core.logging.file

import android.app.Application
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import voice.core.initializer.AppInitializer
import voice.core.logging.api.Logger

@ContributesIntoSet(AppScope::class)
class FileLogWriterInitializer : AppInitializer {

  override fun onAppStart(application: Application) {
    // external, so adb can pull it from a release build
    val directory = application.getExternalFilesDir(null) ?: application.filesDir
    Logger.install(FileLogWriter(directory.resolve("logs")))
    Logger.i("Process started")
  }
}
