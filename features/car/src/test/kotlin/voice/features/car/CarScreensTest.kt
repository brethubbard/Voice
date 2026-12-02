package voice.features.car

import android.net.Uri
import android.os.Looper
import androidx.car.app.Screen
import androidx.car.app.media.model.MediaPlaybackTemplate
import androidx.car.app.model.RowSection
import androidx.car.app.model.SectionedItemTemplate
import androidx.car.app.model.Template
import androidx.car.app.testing.ScreenController
import androidx.car.app.testing.TestCarContext
import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.mockk.every
import io.mockk.mockk
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import voice.core.data.BookId
import voice.core.data.ChapterId
import voice.core.data.ListeningEvent.Source
import voice.core.data.ListeningEvent.Type
import voice.core.history.DayLabel
import voice.core.history.HistoryDay
import voice.core.history.HistoryEvent
import voice.core.history.HistoryLocation
import voice.core.history.HistoryPlace
import voice.core.history.HistorySession
import voice.core.history.HistorySpot
import voice.core.history.HistoryViewState

@RunWith(AndroidJUnit4::class)
class CarScreensTest {

  private val carContext =
    TestCarContext.createCarContext(ApplicationProvider.getApplicationContext())
  private val content = mockk<CarContent>()
  private val playback = mockk<CarPlayback>(relaxUnitFun = true)

  private fun started(screen: Screen): Template {
    ScreenController(screen).moveToState(Lifecycle.State.STARTED)
    shadowOf(Looper.getMainLooper()).idle()
    return screen.onGetTemplate()
  }

  @Test
  fun `the library lists books with their covers`() {
    every { content.library() } returns
      flowOf(
        listOf(
          CarBook(BookId("a"), "With cover", "Author", Uri.parse("content://voice/cover")),
          CarBook(BookId("b"), "Without cover", null, null),
        ),
      )

    val template = started(LibraryScreen(carContext, content, playback) { mockk() })

    val section = assertIs<SectionedItemTemplate>(template).sections.single()
    assertEquals(2, section.itemsDelegate.size)
  }

  @Test
  fun `an empty library still has a template`() {
    every { content.library() } returns flowOf(emptyList())

    val template = started(LibraryScreen(carContext, content, playback) { mockk() })

    assertIs<SectionedItemTemplate>(template)
  }

  @Test
  fun `playback waits for the token and then has queue and history`() {
    val token = MutableStateFlow(false)
    val screen = PlaybackScreen(carContext, token, content, playback)

    assertTrue(assertIs<SectionedItemTemplate>(started(screen)).isLoading)

    token.value = true
    shadowOf(Looper.getMainLooper()).idle()

    val header = assertIs<MediaPlaybackTemplate>(screen.onGetTemplate()).header
    assertEquals(2, header?.endHeaderActions?.size)
  }

  @Test
  fun `the queue selects the current chapter`() {
    val chapters = listOf(1, 2, 3).map { CarChapter(it, null, ChapterId("http://a"), 0L, 1_000L) }
    every { content.queue() } returns flowOf(CarQueue(chapters, currentIndex = 1))

    val template = started(QueueScreen(carContext, content, playback))

    val section = assertIs<RowSection>(assertIs<SectionedItemTemplate>(template).sections.single())
    assertEquals(1, section.initialSelectedIndex)
    assertEquals(3, section.itemsDelegate.size)
  }

  @Test
  fun `the queue without a book has a template`() {
    every { content.queue() } returns flowOf(null)

    assertIs<SectionedItemTemplate>(started(QueueScreen(carContext, content, playback)))
  }

  @Test
  fun `the history has a section per day`() {
    val place = HistoryPlace(HistorySpot(ChapterId("http://a"), 0L), HistoryLocation(null, "0:00"))
    val event = HistoryEvent(1L, java.time.LocalTime.NOON, false, Type.Play, Source.Car, place)
    val session = HistorySession(listOf(event))
    every { content.history() } returns
      flowOf(
        HistoryViewState(
          listOf(
            HistoryDay(DayLabel.ThisMorning, listOf(session)),
            HistoryDay(DayLabel.Yesterday, listOf(session)),
          ),
        ),
      )

    val template = started(HistoryScreen(carContext, content, playback))

    assertEquals(2, assertIs<SectionedItemTemplate>(template).sections.size)
  }

  @Test
  fun `an empty history has a template`() {
    every { content.history() } returns flowOf(HistoryViewState(emptyList()))

    assertIs<SectionedItemTemplate>(started(HistoryScreen(carContext, content, playback)))
  }
}
