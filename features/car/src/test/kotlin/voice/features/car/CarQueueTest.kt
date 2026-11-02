package voice.features.car

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant
import voice.core.data.Book
import voice.core.data.BookContent
import voice.core.data.BookId
import voice.core.data.BookMetadata
import voice.core.data.Chapter
import voice.core.data.ChapterId
import voice.core.data.CustomMetadata
import voice.core.data.MarkData

class CarQueueTest {

  private val first = chapter("first", 10_000L)
  private val marked =
    chapter(
      "marked",
      30_000L,
      marks =
        listOf(MarkData(0L, "Arrival"), MarkData(10_000L, "Signal"), MarkData(20_000L, "End")),
    )
  private val last = chapter("last", 10_000L)

  @Test
  fun `the current chapter mark comes first and earlier ones start with the closest`() {
    val queue = carQueue(book(current = marked, position = 15_000L))

    assertEquals(listOf(3, 4, 5), queue.upNext.map { it.number })
    assertEquals(listOf(2, 1), queue.earlier.map { it.number })
    assertEquals("Signal", queue.upNext.first().name)
    assertEquals(marked.id, queue.upNext.first().chapterId)
    assertEquals(10_000L, queue.upNext.first().startMs)
  }

  @Test
  fun `nothing is earlier at the start of the book`() {
    val queue = carQueue(book(current = first, position = 0L))

    assertEquals(5, queue.upNext.size)
    assertEquals(emptyList(), queue.earlier)
  }

  private fun chapter(
    id: String,
    duration: Long,
    marks: List<MarkData> = emptyList(),
  ) =
    Chapter(
      id = ChapterId("http://$id"),
      name = null,
      duration = duration,
      fileLastModified = Instant.fromEpochMilliseconds(0),
      fileSize = 0,
      markData = marks,
    )

  private fun book(
    current: Chapter,
    position: Long,
  ): Book {
    val chapters = listOf(first, marked, last)
    return Book(
      content =
        BookContent(
          positionInChapter = position,
          playbackSpeed = 1F,
          addedAt = Instant.fromEpochMilliseconds(0),
          chapters = chapters.map { it.id },
          currentChapter = current.id,
          isActive = true,
          lastPlayedAt = Instant.fromEpochMilliseconds(0),
          skipSilence = false,
          id = BookId("book"),
          gain = 0F,
          metadata =
            BookMetadata(
              name = "Book",
              author = null,
              album = null,
              title = null,
              genre = null,
              narrator = null,
              series = null,
              part = null,
              cover = null,
              fileLastModified = null,
            ),
        ),
      chapters = chapters,
      custom = CustomMetadata(BookId("book")),
    )
  }
}
