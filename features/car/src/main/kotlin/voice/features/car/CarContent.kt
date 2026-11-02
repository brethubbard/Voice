package voice.features.car

import android.net.Uri
import dev.zacsweers.metro.Inject
import java.time.ZoneId
import kotlin.time.Clock
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import voice.core.common.DispatcherProvider
import voice.core.data.BookComparator
import voice.core.data.BookId
import voice.core.data.repo.BookRepository
import voice.core.data.repo.ListeningHistoryRepo
import voice.core.data.store.CurrentBookStore
import voice.core.history.HistoryViewState
import voice.core.history.historyViewStates
import voice.core.playback.CoverUriProvider

internal data class CarBook(
  val id: BookId,
  val name: String,
  val author: String?,
  val cover: Uri?,
)

@Inject
class CarContent(
  private val bookRepository: BookRepository,
  private val currentBookStore: CurrentBookStore,
  private val listeningHistoryRepo: ListeningHistoryRepo,
  private val coverUriProvider: CoverUriProvider,
  private val clock: Clock,
  private val zone: () -> ZoneId,
  private val dispatcherProvider: DispatcherProvider,
) {

  // the position updates the books many times a second, but only what the rows show counts
  internal fun library(): Flow<List<CarBook>> {
    return bookRepository
      .flow()
      .map { books ->
        books
          .filterNot { it.custom.hidden }
          .sortedWith(BookComparator.ByLastPlayed)
          .map { book ->
            CarBook(
              id = book.id,
              name = book.name,
              author = book.author,
              cover = coverUriProvider.uri(book),
            )
          }
      }
      .distinctUntilChanged()
      .flowOn(dispatcherProvider.io)
  }

  internal fun queue(): Flow<CarQueue?> {
    return currentBookStore.data
      .flatMapLatest { id -> if (id == null) flowOf(null) else bookRepository.flow(id) }
      .map { book -> book?.let(::carQueue) }
      .distinctUntilChanged()
      .flowOn(dispatcherProvider.io)
  }

  internal fun history(): Flow<HistoryViewState?> {
    return currentBookStore.data.flatMapLatest { id ->
      if (id == null) {
        flowOf(null)
      } else {
        historyViewStates(
          bookId = id,
          bookRepository = bookRepository,
          listeningHistoryRepo = listeningHistoryRepo,
          clock = clock,
          zone = zone,
          dispatcherProvider = dispatcherProvider,
        )
      }
    }
  }
}
