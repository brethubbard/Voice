package voice.features.car

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.time.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.minutes
import org.junit.runner.RunWith
import voice.core.data.ChapterId
import voice.core.data.ListeningEvent.Source
import voice.core.data.ListeningEvent.Type
import voice.core.history.DayLabel
import voice.core.history.HistoryDay
import voice.core.history.HistoryEvent
import voice.core.history.HistoryInterruption
import voice.core.history.HistoryLocation
import voice.core.history.HistoryPlace
import voice.core.history.HistoryRow
import voice.core.history.HistorySession
import voice.core.history.HistorySkips
import voice.core.history.HistorySpot
import voice.core.history.HistoryViewState

@RunWith(AndroidJUnit4::class)
class CarHistoryRowsTest {

  private val context = ApplicationProvider.getApplicationContext<Context>()
  private val at = LocalTime.of(8, 14)

  private fun place(
    id: String,
    time: Long,
    number: Int,
    text: String,
  ) = HistoryPlace(HistorySpot(ChapterId("http://$id"), time), HistoryLocation(number, text))

  private fun rows(vararg rows: HistoryRow): List<CarHistoryRow> {
    val state =
      HistoryViewState(
        listOf(HistoryDay(DayLabel.Yesterday, listOf(HistorySession(rows.toList())))),
      )
    return carHistorySections(context, state).single().rows
  }

  @Test
  fun `an event shows its source and goes back to its place`() {
    val place = place("a", 5_000L, 3, "12:40")
    val row =
      rows(
          HistoryEvent(1L, at, false, Type.Pause, Source.Car, place),
        )
        .single()

    assertTrue(row.title.contains("Car"), row.title)
    assertEquals("Ch. 3 · 12:40", row.text)
    assertEquals(place.spot, row.spot)
  }

  @Test
  fun `a jump shows both places and goes back to where it came from`() {
    val from = place("a", 5_000L, 3, "12:40")
    val to = place("b", 0L, 4, "0:00")
    val row = rows(HistoryEvent(1L, at, true, Type.ChapterChange, Source.Car, from, to)).single()

    assertEquals("Ch. 3 · 12:40 → Ch. 4 · 0:00", row.text)
    assertEquals(from.spot, row.spot)
  }

  @Test
  fun `skips and interruptions are left out, and so is a day with only those`() {
    val event = HistoryEvent(3L, at, false, Type.Play, Source.Car, place("a", 0L, 1, "0:00"))
    val state =
      HistoryViewState(
        listOf(
          HistoryDay(
            DayLabel.ThisMorning,
            listOf(
              HistorySession(
                listOf(
                  HistorySkips(1L, at, true, count = 2, back = true),
                  event,
                  HistoryInterruption(2L, at, true, duration = 5.minutes),
                ),
              ),
            ),
          ),
          HistoryDay(
            DayLabel.Yesterday,
            listOf(HistorySession(listOf(HistorySkips(4L, at, true, count = 1, back = false)))),
          ),
        ),
      )

    val section = carHistorySections(context, state).single()

    assertEquals(listOf(event.place.spot), section.rows.map { it.spot })
  }
}
