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
  fun `all chapters stay in order with the current mark selected`() {
    val queue = carQueue(book(current = marked, position = 15_000L))

    assertEquals(listOf(1, 2, 3, 4, 5), queue.chapters.map { it.number })
    assertEquals(2, queue.currentIndex)
    assertEquals("Signal", queue.chapters[2].name)
    assertEquals(marked.id, queue.chapters[2].chapterId)
    assertEquals(10_000L, queue.chapters[2].startMs)
  }

  @Test
  fun `the first chapter is selected at the start of the book`() {
    val queue = carQueue(book(current = first, position = 0L))

    assertEquals(5, queue.chapters.size)
    assertEquals(0, queue.currentIndex)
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
