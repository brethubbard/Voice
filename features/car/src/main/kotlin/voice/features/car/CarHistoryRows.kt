package voice.features.car

import android.content.Context
import android.text.format.DateFormat
import android.text.format.DateUtils
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import voice.core.data.ListeningEvent
import voice.core.history.DayLabel
import voice.core.history.HistoryEvent
import voice.core.history.HistoryInterruption
import voice.core.history.HistoryLocation
import voice.core.history.HistoryRow
import voice.core.history.HistorySkips
import voice.core.history.HistorySpot
import voice.core.history.HistoryViewState
import voice.core.history.labelRes
import voice.core.history.textRes
import voice.core.strings.R as StringsR

internal data class CarHistorySection(
  val title: String,
  val rows: List<CarHistoryRow>,
)

/** A row without a [spot] only tells what happened, as there is nowhere to go back to. */
internal data class CarHistoryRow(
  val title: String,
  val text: String?,
  val spot: HistorySpot?,
)

internal fun carHistorySections(
  context: Context,
  state: HistoryViewState,
): List<CarHistorySection> {
  return state.days.map { day ->
    CarHistorySection(
      title = dayText(context, day.label),
      rows = day.sessions.flatMap { it.rows }.map { row -> carHistoryRow(context, row) },
    )
  }
}

private fun carHistoryRow(
  context: Context,
  row: HistoryRow,
): CarHistoryRow {
  val time = timeText(context, row.at)
  val (what, text, spot) =
    when (row) {
      is HistoryEvent -> Triple(eventText(context, row), placesText(context, row), row.place.spot)
      is HistorySkips ->
        Triple(
          context.resources.getQuantityString(
            if (row.back) StringsR.plurals.history_event_rewound
            else StringsR.plurals.history_event_skipped_ahead,
            row.count,
            row.count,
          ),
          null,
          null,
        )
      is HistoryInterruption ->
        Triple(
          context.getString(
            StringsR.string.history_event_interrupted,
            DateUtils.formatElapsedTime(row.duration.inWholeSeconds),
          ),
          null,
          null,
        )
    }
  return CarHistoryRow(
    title = context.getString(R.string.car_history_row, time, what),
    text = text,
    spot = spot,
  )
}

private fun eventText(
  context: Context,
  event: HistoryEvent,
): String {
  val text = context.getString(event.type.textRes())
  // playing on after a call isn't an interruption, it's the end of one
  val source =
    event.source
      .takeUnless {
        it == ListeningEvent.Source.AudioFocus && event.type == ListeningEvent.Type.Play
      }
      ?.labelRes()
      ?.let(context::getString)
  return if (source != null) context.getString(R.string.car_history_row, text, source) else text
}

private fun placesText(
  context: Context,
  event: HistoryEvent,
): String {
  val place = locationText(context, event.place.location)
  val to = event.to ?: return place
  return context.getString(R.string.car_history_jump, place, locationText(context, to.location))
}

private fun locationText(
  context: Context,
  location: HistoryLocation,
): String {
  val chapterNumber = location.chapterNumber ?: return location.time
  return context.getString(StringsR.string.history_location_chapter, chapterNumber, location.time)
}

private fun timeText(
  context: Context,
  time: LocalTime,
): String {
  val pattern = if (DateFormat.is24HourFormat(context)) "Hm" else "hm"
  val locale = context.resources.configuration.locales[0]
  return DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, pattern), locale)
    .format(time)
}

private fun dayText(
  context: Context,
  label: DayLabel,
): String {
  val locale = context.resources.configuration.locales[0]
  return when (label) {
    DayLabel.JustNow -> context.getString(StringsR.string.bookmark_created_just_now)
    is DayLabel.Today -> timeText(context, label.time)
    DayLabel.ThisMorning -> context.getString(StringsR.string.time_relative_this_morning)
    DayLabel.ThisAfternoon -> context.getString(StringsR.string.time_relative_this_afternoon)
    DayLabel.ThisEvening -> context.getString(StringsR.string.time_relative_this_evening)
    DayLabel.LastNight -> context.getString(StringsR.string.time_relative_last_night)
    DayLabel.Yesterday -> context.getString(StringsR.string.time_relative_yesterday)
    is DayLabel.Weekday -> label.day.getDisplayName(TextStyle.FULL, locale)
    is DayLabel.Date -> {
      val pattern = if (label.withYear) "d MMM yyyy" else "d MMM"
      DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, pattern), locale)
        .format(label.date)
    }
  }
}
