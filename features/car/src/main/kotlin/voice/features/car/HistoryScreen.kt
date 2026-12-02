package voice.features.car

import androidx.car.app.CarContext
import androidx.car.app.Screen
import androidx.car.app.ScreenManager
import androidx.car.app.model.Action
import androidx.car.app.model.Header
import androidx.car.app.model.Row
import androidx.car.app.model.RowSection
import androidx.car.app.model.SectionedItemTemplate
import androidx.car.app.model.Template
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import voice.core.history.HistoryViewState

internal class HistoryScreen(
  carContext: CarContext,
  content: CarContent,
  private val playback: CarPlayback,
) : Screen(carContext) {

  private var loaded = false
  private var history: HistoryViewState? = null

  // going somewhere leaves the screen, so a second tap must not leave the screen below it too
  private var leaving = false

  // loaded once, as every new template of the list starts again at the top
  init {
    lifecycleScope.launch {
      history = content.history().first()
      loaded = true
      invalidate()
    }
  }

  override fun onGetTemplate(): Template {
    val builder =
      SectionedItemTemplate.Builder()
        .setHeader(
          Header.Builder()
            .setStartHeaderAction(Action.BACK)
            .setTitle(carContext.getString(R.string.car_history))
            .build(),
        )
    if (!loaded) return builder.setLoading(true).build()
    val sections = history?.let { carHistorySections(carContext, it) }.orEmpty()
    if (sections.isEmpty()) {
      return builder
        .addSection(
          RowSection.Builder()
            .setNoItemsMessage(carContext.getString(R.string.car_history_empty))
            .build(),
        )
        .build()
    }
    sections.forEach { section ->
      val rows = RowSection.Builder().setTitle(section.title)
      section.rows.forEach { rows.addItem(row(it)) }
      builder.addSection(rows.build())
    }
    return builder.build()
  }

  private fun row(row: CarHistoryRow): Row {
    val builder = Row.Builder().setTitle(row.title)
    row.text?.let(builder::addText)
    val spot = row.spot ?: return builder.build()
    return builder
      .setOnClickListener {
        if (!leaving) {
          leaving = true
          playback.goTo(spot)
          carContext.getCarService(ScreenManager::class.java).pop()
        }
      }
      .build()
  }
}
