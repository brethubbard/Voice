package voice.features.car

import androidx.annotation.DrawableRes
import androidx.car.app.CarContext
import androidx.car.app.Screen
import androidx.car.app.model.CarIcon
import androidx.core.graphics.drawable.IconCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

internal fun <T> Screen.collectWhileStarted(
  flow: Flow<T>,
  onEach: (T) -> Unit,
) {
  lifecycleScope.launch {
    repeatOnLifecycle(Lifecycle.State.STARTED) {
      flow.collect { value ->
        onEach(value)
        invalidate()
      }
    }
  }
}

internal fun CarContext.icon(
  @DrawableRes icon: Int,
): CarIcon = CarIcon.Builder(IconCompat.createWithResource(this, icon)).build()
