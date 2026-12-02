package voice.features.car

import android.content.Context
import android.text.format.DateFormat
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import voice.core.data.ListeningEvent
import voice.core.history.DayLabel
import voice.core.history.HistoryEvent
import voice.core.history.HistoryLocation
import voice.core.history.HistorySpot
import voice.core.history.HistoryViewState
import voice.core.history.labelRes
import voice.core.history.textRes
import voice.core.strings.R as StringsR

internal data class CarHistorySection(
  val title: String,
  val rows: List<CarHistoryRow>,
)

internal data class CarHistoryRow(
  val title: String,
  val text: String,
  val spot: HistorySpot,
)

internal fun carHistorySections(
  context: Context,
  state: HistoryViewState,
): List<CarHistorySection> {
  // rows that can't be tapped only use up the little scrolling the car allows while driving
  return state.days.mapNotNull { day ->
    val rows = day.sessions.flatMap { it.rows }.filterIsInstance<HistoryEvent>()
    if (rows.isEmpty()) return@mapNotNull null
    CarHistorySection(
      title = dayText(context, day.label),
      rows = rows.map { event -> carHistoryRow(context, event) },
    )
  }
}

private fun carHistoryRow(
  context: Context,
  event: HistoryEvent,
): CarHistoryRow {
  return CarHistoryRow(
    title =
      context.getString(
        R.string.car_history_row,
        timeText(context, event.at),
        eventText(context, event),
      ),
    text = placesText(context, event),
    spot = event.place.spot,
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
