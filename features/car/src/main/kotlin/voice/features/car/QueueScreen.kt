package voice.features.car

import androidx.annotation.StringRes
import androidx.car.app.CarContext
import androidx.car.app.Screen
import androidx.car.app.ScreenManager
import androidx.car.app.model.Action
import androidx.car.app.model.Header
import androidx.car.app.model.Row
import androidx.car.app.model.RowSection
import androidx.car.app.model.SectionedItemTemplate
import androidx.car.app.model.Template
import voice.core.strings.R as StringsR
import voice.core.ui.formatTime

internal class QueueScreen(
  carContext: CarContext,
  content: CarContent,
  private val playback: CarPlayback,
) : Screen(carContext) {

  private var loaded = false
  private var queue: CarQueue? = null

  // going somewhere leaves the screen, so a second tap must not leave the screen below it too
  private var leaving = false

  init {
    collectWhileStarted(content.queue()) {
      queue = it
      loaded = true
    }
  }

  override fun onGetTemplate(): Template {
    val builder =
      SectionedItemTemplate.Builder()
        .setHeader(
          Header.Builder()
            .setStartHeaderAction(Action.BACK)
            .setTitle(carContext.getString(R.string.car_queue))
            .build(),
        )
    if (!loaded) return builder.setLoading(true).build()
    val queue = queue
    if (queue == null) {
      return builder
        .addSection(
          RowSection.Builder()
            .setNoItemsMessage(carContext.getString(R.string.car_queue_empty))
            .build(),
        )
        .build()
    }
    builder.addSection(section(R.string.car_up_next, queue.upNext, current = queue.upNext.first()))
    if (queue.earlier.isNotEmpty()) {
      builder.addSection(section(R.string.car_earlier, queue.earlier, current = null))
    }
    return builder.build()
  }

  private fun section(
    @StringRes title: Int,
    chapters: List<CarChapter>,
    current: CarChapter?,
  ): RowSection {
    val section = RowSection.Builder().setTitle(carContext.getString(title))
    chapters.forEach { chapter -> section.addItem(row(chapter, chapter == current)) }
    return section.build()
  }

  private fun row(
    chapter: CarChapter,
    current: Boolean,
  ): Row {
    val duration = formatTime(chapter.durationMs)
    return Row.Builder()
      .setTitle(
        chapter.name
          ?: carContext.getString(StringsR.string.playback_chapter_unnamed, chapter.number),
      )
      .addText(
        if (current) carContext.getString(R.string.car_now_playing_duration, duration)
        else duration,
      )
      .setOnClickListener {
        if (!leaving) {
          leaving = true
          playback.goToChapter(chapter.chapterId, chapter.startMs)
          carContext.getCarService(ScreenManager::class.java).pop()
        }
      }
      .build()
  }
}
