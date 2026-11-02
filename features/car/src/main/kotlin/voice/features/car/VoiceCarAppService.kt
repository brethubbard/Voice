package voice.features.car

import android.content.pm.ApplicationInfo
import androidx.car.app.CarAppService
import androidx.car.app.Session
import androidx.car.app.SessionInfo
import androidx.car.app.validation.HostValidator

class VoiceCarAppService : CarAppService() {

  override fun createHostValidator(): HostValidator {
    val debuggable = applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0
    return if (debuggable) {
      HostValidator.ALLOW_ALL_HOSTS_VALIDATOR
    } else {
      HostValidator.Builder(applicationContext).addAllowedHosts(R.array.car_allowed_hosts).build()
    }
  }

  override fun onCreateSession(sessionInfo: SessionInfo): Session = VoiceCarSession()
}
