package voice.core.history

import androidx.annotation.StringRes
import voice.core.data.ListeningEvent.Source
import voice.core.data.ListeningEvent.Type
import voice.core.strings.R

@StringRes
public fun Type.textRes(): Int =
  when (this) {
    Type.Play -> R.string.history_event_played
    Type.Pause -> R.string.history_event_paused
    Type.SleepTimerSet,
    Type.SleepTimerStarted -> R.string.history_event_sleep_timer_on
    Type.SleepTimerEnded -> R.string.history_event_sleep_timer_ended
    Type.SleepTimerExtended -> R.string.history_event_shook
    Type.ChapterChange -> R.string.history_event_chapter_change
    Type.BookmarkJump -> R.string.history_event_bookmark_jump
    Type.JumpBack -> R.string.history_event_jump_back
    Type.Seek,
    Type.SkipBack,
    Type.SkipForward -> R.string.history_event_moved
  }

@StringRes
public fun Source.labelRes(): Int? =
  when (this) {
    Source.App,
    Source.Unknown,
    Source.SleepTimer -> null
    Source.Widget -> R.string.history_source_widget
    Source.Notification -> R.string.history_source_notification
    Source.Headset -> R.string.history_source_headset
    Source.Bluetooth -> R.string.history_source_bluetooth
    Source.Car -> R.string.history_source_car
    Source.Watch -> R.string.history_source_watch
    Source.OtherApp -> R.string.history_source_other_app
    Source.AudioFocus -> R.string.history_source_audio_focus
    Source.Unplugged -> R.string.history_source_unplugged
    Source.OtherDevice -> R.string.history_source_other_device
  }
