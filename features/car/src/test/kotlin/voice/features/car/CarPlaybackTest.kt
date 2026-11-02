package voice.features.car

import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import io.mockk.verifyOrder
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import voice.core.data.BookId
import voice.core.data.ChapterId
import voice.core.data.ListeningEvent.Source
import voice.core.data.ListeningEvent.Type
import voice.core.data.store.CurrentBookStore
import voice.core.history.HistorySpot
import voice.core.playback.PlayerController
import voice.core.playback.playstate.PlayStateManager

class CarPlaybackTest {

  private val playerController = mockk<PlayerController>(relaxUnitFun = true)
  private val currentBookStore = CurrentBookStore(MemoryDataStore<BookId?>(null))
  private val playStateManager = mockk<PlayStateManager>()
  private val playback = CarPlayback(playerController, currentBookStore, playStateManager)
  private val spot = HistorySpot(ChapterId("http://chapter"), 5_000L)

  @Test
  fun `playing a book switches to it for the car`() = runTest {
    val id = BookId("book")

    playback.playBook(id)

    assertEquals(id, currentBookStore.data.first())
    verifyOrder {
      playerController.pauseIfCurrentBookDifferentFrom(id, Source.Car)
      playerController.play(Source.Car)
    }
  }

  @Test
  fun `going to a chapter records a chapter change from the car`() {
    playback.goToChapter(spot.chapterId, 5_000L)

    verify { playerController.setPosition(5_000L, spot.chapterId, Type.ChapterChange, Source.Car) }
  }

  @Test
  fun `going back keeps playing when it was playing`() {
    every { playStateManager.playState } returns PlayStateManager.PlayState.Playing(BookId("book"))

    playback.goTo(spot)

    verifyOrder {
      playerController.setPosition(5_000L, spot.chapterId, Type.Seek, Source.Car)
      playerController.play(Source.Car)
    }
  }

  @Test
  fun `going back stays paused when it was paused`() {
    every { playStateManager.playState } returns PlayStateManager.PlayState.Paused

    playback.goTo(spot)

    verify { playerController.setPosition(5_000L, spot.chapterId, Type.Seek, Source.Car) }
    verify(exactly = 0) { playerController.play(any()) }
  }
}
