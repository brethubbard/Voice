package voice.features.car

import dev.zacsweers.metro.Inject
import voice.core.data.BookId
import voice.core.data.ChapterId
import voice.core.data.ListeningEvent
import voice.core.data.store.CurrentBookStore
import voice.core.history.HistorySpot
import voice.core.playback.PlayerController
import voice.core.playback.playstate.PlayStateManager

@Inject
class CarPlayback(
  private val playerController: PlayerController,
  private val currentBookStore: CurrentBookStore,
  private val playStateManager: PlayStateManager,
) {

  internal suspend fun playBook(id: BookId) {
    playerController.pauseIfCurrentBookDifferentFrom(id, ListeningEvent.Source.Car)
    currentBookStore.updateData { id }
    playerController.play(ListeningEvent.Source.Car)
  }

  internal fun goToChapter(
    chapterId: ChapterId,
    startMs: Long,
  ) {
    playerController.setPosition(
      time = startMs,
      id = chapterId,
      type = ListeningEvent.Type.ChapterChange,
      source = ListeningEvent.Source.Car,
    )
  }

  internal fun goTo(spot: HistorySpot) {
    val wasPlaying = playStateManager.playState is PlayStateManager.PlayState.Playing
    // a seek, so the player offers the way back
    playerController.setPosition(
      time = spot.time,
      id = spot.chapterId,
      type = ListeningEvent.Type.Seek,
      source = ListeningEvent.Source.Car,
    )
    if (wasPlaying) {
      playerController.play(ListeningEvent.Source.Car)
    }
  }
}
