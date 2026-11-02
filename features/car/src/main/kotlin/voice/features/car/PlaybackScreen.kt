package voice.features.car

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.car.app.CarContext
import androidx.car.app.Screen
import androidx.car.app.ScreenManager
import androidx.car.app.media.model.MediaPlaybackTemplate
import androidx.car.app.model.Action
import androidx.car.app.model.Header
import androidx.car.app.model.SectionedItemTemplate
import androidx.car.app.model.Template
import kotlinx.coroutines.flow.StateFlow

internal class PlaybackScreen(
  carContext: CarContext,
  private val tokenRegistered: StateFlow<Boolean>,
  private val content: CarContent,
  private val playback: CarPlayback,
) : Screen(carContext) {

  init {
    collectWhileStarted(tokenRegistered) {}
  }

  // the host shows an error when it gets the playback template before the token
  override fun onGetTemplate(): Template {
    if (!tokenRegistered.value) return SectionedItemTemplate.Builder().setLoading(true).build()
    return MediaPlaybackTemplate.Builder()
      .setHeader(
        Header.Builder()
          .setStartHeaderAction(Action.BACK)
          .setTitle(carContext.getString(R.string.car_now_playing))
          .addEndHeaderAction(
            action(R.string.car_queue, R.drawable.ic_car_queue) {
              QueueScreen(carContext, content, playback)
            },
          )
          .addEndHeaderAction(
            action(R.string.car_history, R.drawable.ic_car_history) {
              HistoryScreen(carContext, content, playback)
            },
          )
          .build(),
      )
      .build()
  }

  private fun action(
    @StringRes title: Int,
    @DrawableRes icon: Int,
    screen: () -> Screen,
  ): Action {
    return Action.Builder()
      .setTitle(carContext.getString(title))
      .setIcon(carContext.icon(icon))
      .setOnClickListener {
        carContext.getCarService(ScreenManager::class.java).push(screen())
      }
      .build()
  }
}
