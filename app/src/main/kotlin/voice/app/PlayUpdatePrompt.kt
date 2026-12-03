package voice.app

import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.UpdateAvailability
import voice.core.logging.api.Logger

// Vocis is only on an internal testing track, where the Play Store rarely shows its updates by
// itself.
internal class PlayUpdatePrompt(private val activity: ComponentActivity) :
  DefaultLifecycleObserver {

  private val manager by lazy { AppUpdateManagerFactory.create(activity) }
  private val launcher =
    activity.registerForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) {}
  private var asked = false

  init {
    activity.lifecycle.addObserver(this)
  }

  override fun onResume(owner: LifecycleOwner) {
    manager.appUpdateInfo
      .addOnSuccessListener { info ->
        val availability = info.updateAvailability()
        // an update that was already started has to be offered again, or the app stays on the old
        // version
        val resume = availability == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS
        val offer =
          !asked &&
            availability == UpdateAvailability.UPDATE_AVAILABLE &&
            info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)
        if (resume || offer) {
          asked = true
          manager.startUpdateFlowForResult(
            info,
            launcher,
            AppUpdateOptions.newBuilder(AppUpdateType.IMMEDIATE).build(),
          )
        }
      }
      .addOnFailureListener { Logger.w(it, "Couldn't check for an update") }
  }
}
