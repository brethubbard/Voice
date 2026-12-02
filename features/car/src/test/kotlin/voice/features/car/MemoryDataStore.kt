package voice.features.car

import androidx.datastore.core.DataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class MemoryDataStore<T>(initial: T) : DataStore<T> {

  private val value = MutableStateFlow(initial)

  override val data: Flow<T> = value

  override suspend fun updateData(transform: suspend (t: T) -> T): T {
    value.value = transform(value.value)
    return value.value
  }
}
