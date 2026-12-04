package voice.features.car

import android.content.Intent
import android.support.v4.media.session.MediaSessionCompat
import androidx.car.app.Screen
import androidx.car.app.ScreenManager
import androidx.car.app.Session
import androidx.car.app.media.MediaConstants
import androidx.car.app.media.MediaPlaybackManager
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import voice.core.logging.api.Logger

internal class VoiceCarSession : Session() {

  private val tokenRegistered = MutableStateFlow(false)

  init {
    // again on every start, as the system can kill the service, and its new session has a new token
    lifecycle.addObserver(
      object : DefaultLifecycleObserver {
        override fun onCreate(owner: LifecycleOwner) {
          Logger.d("Car session created")
        }

        override fun onStart(owner: LifecycleOwner) {
          Logger.d("Car session started")
          registerToken()
        }

        override fun onStop(owner: LifecycleOwner) {
          Logger.d("Car session stopped")
        }
      },
    )
  }

  private fun registerToken() {
    lifecycleScope.launch {
      val token = carGraph.playerController.platformToken()
      if (token == null) {
        Logger.w("No media session token for the car")
        return@launch
      }
      carContext
        .getCarService(MediaPlaybackManager::class.java)
        .registerMediaPlaybackToken(MediaSessionCompat.Token.fromToken(token))
      // the host connects through the platform token, so LibrarySessionCallback never prepares for
      // it
      carGraph.playerController.prepare()
      Logger.d("Registered the media session token for the car")
      tokenRegistered.value = true
    }
  }

  override fun onCreateScreen(intent: Intent): Screen {
    Logger.d("Car screen created for action ${intent.action}")
    val library =
      LibraryScreen(
        carContext = carContext,
        content = carGraph.carContent,
        playback = carGraph.carPlayback,
        playbackScreen = ::playbackScreen,
      )
    if (intent.action != MediaConstants.ACTION_SHOW_MEDIA_PLAYBACK) return library
    carContext.getCarService(ScreenManager::class.java).push(library)
    return playbackScreen()
  }

  override fun onNewIntent(intent: Intent) {
    if (intent.action != MediaConstants.ACTION_SHOW_MEDIA_PLAYBACK) return
    val screenManager = carContext.getCarService(ScreenManager::class.java)
    if (screenManager.top !is PlaybackScreen) {
      screenManager.push(playbackScreen())
    }
  }

  private fun playbackScreen(): Screen =
    PlaybackScreen(
      carContext = carContext,
      tokenRegistered = tokenRegistered,
      content = carGraph.carContent,
      playback = carGraph.carPlayback,
    )
}
