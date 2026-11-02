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

/**
 * The current chapter comes first in [upNext], and [earlier] starts with the one before it, so long
 * books don't need scrolling to the current chapter while driving.
 */
internal data class CarQueue(
  val upNext: List<CarChapter>,
  val earlier: List<CarChapter>,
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
  return CarQueue(upNext = all.drop(current), earlier = all.take(current).asReversed())
}
