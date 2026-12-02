package voice.features.bookmark.history

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import java.time.ZoneId
import kotlin.time.Clock
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import voice.core.common.DispatcherProvider
import voice.core.common.MainScope
import voice.core.data.BookId
import voice.core.data.ListeningEvent
import voice.core.data.repo.BookRepository
import voice.core.data.repo.ListeningHistoryRepo
import voice.core.data.store.CurrentBookStore
import voice.core.history.HistorySpot
import voice.core.history.HistoryViewState
import voice.core.history.historyViewStates
import voice.core.kioskmode.KioskModeFeatureFlag
import voice.core.playback.PlayerController
import voice.core.playback.playstate.PlayStateManager
import voice.features.bookmark.kioskModeHistoryViewState
import voice.navigation.Navigator

@AssistedInject
class HistoryViewModel(
  private val currentBookStore: CurrentBookStore,
  private val bookRepository: BookRepository,
  private val listeningHistoryRepo: ListeningHistoryRepo,
  private val playStateManager: PlayStateManager,
  private val playerController: PlayerController,
  private val navigator: Navigator,
  private val clock: Clock,
  private val zone: () -> ZoneId,
  private val dispatcherProvider: DispatcherProvider,
  private val kioskModeFeatureFlag: KioskModeFeatureFlag,
  @Assisted private val bookId: BookId,
) {

  private val scope = MainScope(dispatcherProvider)

  // going somewhere leaves the screen, so a second tap must not go back once more
  private var leaving = false

  @Composable
  internal fun viewState(): HistoryViewState? {
    val kioskMode = remember { kioskModeFeatureFlag.get() }
    if (kioskMode) return kioskModeHistoryViewState()
    return remember { viewStates() }.collectAsState(initial = null).value
  }

  private fun viewStates(): Flow<HistoryViewState> {
    return historyViewStates(
      bookId = bookId,
      bookRepository = bookRepository,
      listeningHistoryRepo = listeningHistoryRepo,
      clock = clock,
      zone = zone,
      dispatcherProvider = dispatcherProvider,
    )
  }

  internal fun onGoTo(spot: HistorySpot) {
    if (leaving) return
    leaving = true
    val wasPlaying = playStateManager.playState == PlayStateManager.PlayState.Playing(bookId)
    scope.launch {
      playerController.pauseIfCurrentBookDifferentFrom(bookId)
      currentBookStore.updateData { bookId }
      // a seek, so the player offers the way back
      playerController.setPosition(spot.time, spot.chapterId, ListeningEvent.Type.Seek)
      if (wasPlaying) {
        playerController.play()
      }
      navigator.goBack()
    }
  }

  @AssistedFactory
  interface Factory {
    fun create(bookId: BookId): HistoryViewModel
  }
}
