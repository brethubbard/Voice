package voice.core.history

import java.time.ZoneId
import kotlin.time.Clock
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.withContext
import voice.core.common.DispatcherProvider
import voice.core.data.BookId
import voice.core.data.repo.BookRepository
import voice.core.data.repo.ListeningHistoryRepo

/**
 * The position changes many times a second while playing, but the history only depends on the
 * chapters, so it's built off the main thread only when something it shows changes.
 */
public fun historyViewStates(
  bookId: BookId,
  bookRepository: BookRepository,
  listeningHistoryRepo: ListeningHistoryRepo,
  clock: Clock,
  zone: () -> ZoneId,
  dispatcherProvider: DispatcherProvider,
): Flow<HistoryViewState> {
  return bookRepository
    .flow(bookId)
    .filterNotNull()
    .distinctUntilChanged { old, new -> old.chapters == new.chapters }
    .mapLatest { book -> withContext(dispatcherProvider.io) { BookIndex(book) } }
    .flatMapLatest { index ->
      listeningHistoryRepo.events(bookId).map { events ->
        withContext(dispatcherProvider.io) {
          historyViewState(
            events = events,
            index = index,
            now = clock.now(),
            zone = zone(),
          )
        }
      }
    }
}
