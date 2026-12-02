package voice.features.car

import voice.core.data.Book
import voice.core.data.ChapterId
import voice.core.data.displayName
import voice.core.data.durationMs

internal data class CarChapter(
  val number: Int,
  val name: String?,
  val chapterId: ChapterId,
  val startMs: Long,
  val durationMs: Long,
)

internal data class CarQueue(
  val chapters: List<CarChapter>,
  val currentIndex: Int,
)

internal fun carQueue(book: Book): CarQueue {
  val chapters =
    book.chapters.flatMap { chapter ->
      chapter.chapterMarks.map { mark -> chapter.id to mark }
    }
  val current = chapters.indexOfFirst { (id, mark) ->
    id == book.currentChapter.id && mark == book.currentMark
  }
  val all = chapters.mapIndexed { index, (id, mark) ->
    CarChapter(
      number = index + 1,
      name = mark.displayName(index + 1, chapters.size),
      chapterId = id,
      startMs = mark.startMs,
      durationMs = mark.durationMs,
    )
  }
  return CarQueue(chapters = all, currentIndex = current.coerceAtLeast(0))
}
