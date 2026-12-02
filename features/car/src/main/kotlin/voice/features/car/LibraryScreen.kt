package voice.features.car

import androidx.car.app.CarContext
import androidx.car.app.Screen
import androidx.car.app.ScreenManager
import androidx.car.app.model.Action
import androidx.car.app.model.CarIcon
import androidx.car.app.model.Header
import androidx.car.app.model.Row
import androidx.car.app.model.RowSection
import androidx.car.app.model.SectionedItemTemplate
import androidx.car.app.model.Template
import androidx.core.graphics.drawable.IconCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

internal class LibraryScreen(
  carContext: CarContext,
  content: CarContent,
  private val playback: CarPlayback,
  private val playbackScreen: () -> Screen,
) : Screen(carContext) {

  private var books: List<CarBook>? = null

  init {
    collectWhileStarted(content.library()) { books = it }
  }

  override fun onGetTemplate(): Template {
    val builder =
      SectionedItemTemplate.Builder()
        .setHeader(
          Header.Builder()
            .setStartHeaderAction(Action.APP_ICON)
            .setTitle(carContext.getString(R.string.car_library))
            .build(),
        )
        .addAction(
          Action.Builder(Action.MEDIA_PLAYBACK).setOnClickListener(::openPlayback).build(),
        )
    val books = books ?: return builder.setLoading(true).build()
    val section =
      RowSection.Builder().setNoItemsMessage(carContext.getString(R.string.car_library_empty))
    books.forEach { book -> section.addItem(row(book)) }
    return builder.addSection(section.build()).build()
  }

  private fun row(book: CarBook): Row {
    val row =
      Row.Builder().setTitle(book.name).setOnClickListener {
        lifecycleScope.launch { playback.playBook(book.id) }
        openPlayback()
      }
    book.author?.let(row::addText)
    book.cover?.let { cover ->
      row.setImage(
        CarIcon.Builder(IconCompat.createWithContentUri(cover)).build(),
        Row.IMAGE_TYPE_LARGE,
      )
    }
    return row.build()
  }

  private fun openPlayback() {
    carContext.getCarService(ScreenManager::class.java).push(playbackScreen())
  }
}
